import Foundation
import CoreBluetooth
import Combine

struct LedDeviceItem: Identifiable, Equatable {
    let id: UUID
    let peripheral: CBPeripheral
    let name: String
    let rssi: Int
    let sku: String?
    let spec: LedModelSpec
    var advEncrypted: Bool = false

    static func == (lhs: LedDeviceItem, rhs: LedDeviceItem) -> Bool {
        lhs.id == rhs.id && lhs.name == rhs.name && lhs.rssi == rhs.rssi && lhs.advEncrypted == rhs.advEncrypted
    }
}

final class BleLedManager: NSObject, ObservableObject {
    @Published private(set) var devices: [LedDeviceItem] = []
    @Published private(set) var logs: [String] = []
    @Published private(set) var isScanning = false
    @Published private(set) var bluetoothReady = false
    @Published private(set) var statuses: [UUID: String] = [:]
    @Published private(set) var failureReasons: [UUID: String] = [:]
    @Published private(set) var observations: [UUID: LightObservation] = [:]

    private struct Job {
        let id: Int
        let device: LedDeviceItem
        let packets: [Data]
        let key: String?
        let queryOnly: Bool
    }
    private var central: CBCentralManager!
    private var foundMap: [UUID: LedDeviceItem] = [:]
    private var cachedEncryptedMap: [UUID: Bool] = [:]
    private var lastDisconnectAt: [UUID: TimeInterval] = [:]
    private var scanStopWork: DispatchWorkItem?
    private var queue: [Job] = []
    private var latestJob: [UUID: Int] = [:]
    private var nextJobID = 0
    private var active = true
    private var busy = false
    private var generation = 0
    private var currentJob: Job?
    private var attempt = 1
    private var activePeripheral: CBPeripheral?
    private var disconnecting: Set<UUID> = []
    private var inspectedServices: [CBService] = []
    private var pendingServiceReads: Set<ObjectIdentifier> = []
    private var targetChar: CBCharacteristic?
    private var playbulbEffectChar: CBCharacteristic?
    private var notifyChar: CBCharacteristic?
    private var bgcChar: CBCharacteristic?
    private var isGoveeChannel = false
    private var encrypted = false
    private var sessionKey: [UInt8]?
    // 0: discovery, 1: session response, 2: session acknowledgement, 3: commands.
    private var phase = 0
    private var handshakeAckSent = false
    private var queueWrite: (data: Data, characteristic: CBCharacteristic, control: Bool)?
    private var waitingForWrite: CBCharacteristic?
    private var packets: [Data] = []
    private var packetIndex = 0
    private var sendScheduled = false
    private var completionScheduled = false
    private var submittedControls = 0
    private var timeoutWork: DispatchWorkItem?
    private var parser = StateReadback()
    private var receivedState = false

    private let goveeSvcUuid = CBUUID(string: LedPackets.GOVEE_SERVICE_UUID)
    private let mohuanSvcUuid = CBUUID(string: LedPackets.MOHUAN_SERVICE_UUID)
    private let lotusSvcUuid = CBUUID(string: LedPackets.LOTUS_SERVICE_UUID)
    private let ffe0SvcUuid = CBUUID(string: LedPackets.FFE0_SERVICE_UUID)
    private let e0ffSvcUuid = CBUUID(string: LedPackets.E0FF_SERVICE_UUID)
    private let playbulbSvcUuid = CBUUID(string: LedPackets.PLAYBULB_SERVICE_UUID)
    private let trionesSvcUuids = LedPackets.TRIONES_SERVICE_UUIDS.map { CBUUID(string: $0) }

    private let nameTokens = [
        "govee", "ihoment", "minger", "gbk_", "h70", "h61", "h60", "h1a",
        "b708", "r14", "r16", "r17", "r2a", "r61", "r68", "r70",
        "bj_led", "mohuan",
        "elk-", "elk~", "elk_", "melk", "elbu", "led light strip",
        "shy-lampl", "byc-", "cs-fanled", "helk", "glx-", "mhrs-",
        "sxy-", "yd-bledw", "oy-rgbw", "el#", "jackyled",
        "ks03", "bledom", "hilight", "duoco", "lotus",
        "hx6-", "hcw-", "jsy-bt5v", "azumi", "merkury", "thunderobot", "led constellation",
        "triones", "ledblue", "ledble", "dream~", "qhm-", "lednet", "happylighting",
        "zengge", "surplife", "magichue", "led_dmx", "dmx-", "idl-", "isp-", "ideal",
        "sp110e", "sp105e", "sp107e", "sp108e",
        "sp611e", "sp601e", "sp602e", "sp608e", "sp617e", "sp620e", "sp630e", "sp511e", "sp621e", "banlanx",
        "playbulb", "mipow"
    ]


    override init() {
        super.init()
        central = CBCentralManager(delegate: self, queue: .main)
        appendLog(L10n.tr("status_ready"))
    }

    func appendLog(_ message: String) {
        logs.insert(message, at: 0)
        if logs.count > 40 { logs.removeLast() }
    }

    func resume() { active = true }

    func suspend() {
        active = false
        stopScan()
        for job in queue { setStatus(job, "state_cancelled") }
        queue.removeAll()
        finish(reason: "reason_cancelled")
    }

    func startScan(durationSec: Double = 6) {
        guard active, !busy, !isScanning else { return }
        guard central.state == .poweredOn else { appendLog(L10n.tr("enable_bt")); return }
        foundMap.removeAll(); devices = []
        cachedEncryptedMap.removeAll(); lastDisconnectAt.removeAll()
        isScanning = true
        appendLog(String(format: L10n.tr("scanning_start"), Int(durationSec)))
        central.scanForPeripherals(withServices: nil, options: [CBCentralManagerScanOptionAllowDuplicatesKey: false])
        let work = DispatchWorkItem { [weak self] in self?.stopScan() }
        scanStopWork = work
        DispatchQueue.main.asyncAfter(deadline: .now() + durationSec, execute: work)
    }

    func stopScan() {
        scanStopWork?.cancel(); scanStopWork = nil
        guard isScanning else { return }
        isScanning = false
        central.stopScan()
        appendLog(String(format: L10n.tr("scanning_done"), foundMap.count))
    }

    func refreshState(_ device: LedDeviceItem) {
        guard StateReadback.supports(device.sku) else { return }
        enqueuePackets(device: device, packets: StateReadback.queries, coalesceKey: "readback", queryOnly: true)
    }

    func enqueuePackets(device: LedDeviceItem, packets: [Data], coalesceKey: String? = nil, queryOnly: Bool = false) {
        guard active, !packets.isEmpty else { return }
        guard let live = foundMap[device.id], live.sku == device.sku else { appendLog(L10n.tr("device_offline")); return }
        guard central.state == .poweredOn else { appendLog(L10n.tr("enable_bt")); return }
        guard packets.count <= 96, packets.allSatisfy({ !$0.isEmpty && $0.count <= 20 }) else {
            appendLog(L10n.tr("reason_packet")); return
        }
        nextJobID += 1
        let job = Job(id: nextJobID, device: device, packets: packets, key: coalesceKey, queryOnly: queryOnly)
        if let key = coalesceKey, let last = queue.lastIndex(where: { $0.device.id == device.id }), queue[last].key == key {
            queue.remove(at: last)
        }
        latestJob[device.id] = job.id
        guard queue.count < 64 else {
            setStatus(job, "state_failed", reason: "reason_queue"); appendLog(L10n.tr("reason_queue")); return
        }
        queue.append(job)
        setStatus(job, "state_pending")
        processNext()
    }

    private func setStatus(_ job: Job, _ key: String, reason: String? = nil) {
        guard latestJob[job.device.id] == job.id else { return }
        statuses[job.device.id] = key
        failureReasons[job.device.id] = reason
    }

    private func later(_ seconds: TimeInterval, _ action: @escaping (BleLedManager) -> Void) {
        let epoch = generation
        DispatchQueue.main.asyncAfter(deadline: .now() + seconds) { [weak self] in
            guard let self = self, self.active, self.generation == epoch else { return }
            action(self)
        }
    }

    private func processNext() {
        guard active, !busy, !queue.isEmpty, central.state == .poweredOn else { return }
        let job = queue.removeFirst()
        busy = true
        currentJob = job
        attempt = 1; submittedControls = 0; generation += 1
        stopScan()
        let elapsed = ProcessInfo.processInfo.systemUptime - (lastDisconnectAt[job.device.id] ?? 0)
        later(max(0.18, 1.15 - elapsed)) { $0.connect() }
    }

    private func deadline(_ seconds: TimeInterval = 15) {
        timeoutWork?.cancel()
        let epoch = generation
        let work = DispatchWorkItem { [weak self] in
            guard let self = self, self.generation == epoch else { return }
            self.finish(reason: "reason_timeout", retry: true)
        }
        timeoutWork = work
        DispatchQueue.main.asyncAfter(deadline: .now() + seconds, execute: work)
    }

    private func connect() {
        guard let job = currentJob, active, activePeripheral == nil else { return }
        guard central.state == .poweredOn else { finish(reason: "enable_bt"); return }
        let peripheral = job.device.peripheral
        // CoreBluetooth reuses CBPeripheral objects across connections. Fence reconnects until teardown.
        guard !disconnecting.contains(peripheral.identifier), peripheral.state == .disconnected else {
            deadline(); return
        }
        activePeripheral = peripheral
        peripheral.delegate = self
        inspectedServices = []; pendingServiceReads.removeAll()
        targetChar = nil; playbulbEffectChar = nil; bgcChar = nil; notifyChar = nil
        encrypted = job.device.advEncrypted || cachedEncryptedMap[job.device.id] == true
        isGoveeChannel = false; sessionKey = nil; phase = 0; handshakeAckSent = false
        queueWrite = nil; waitingForWrite = nil; packets = job.packets; packetIndex = 0
        sendScheduled = false; completionScheduled = false
        parser = StateReadback(); receivedState = false
        setStatus(job, "state_connecting")
        let label = attempt == 1 ? "" : String(format: L10n.tr("attempt_fmt"), attempt)
        appendLog(String(format: L10n.tr("connecting_fmt"), job.device.name, label))
        deadline()
        central.connect(peripheral, options: nil)
    }

    private func finish(reason: String? = nil, retry: Bool = false, completed: Bool = false) {
        generation += 1
        timeoutWork?.cancel(); timeoutWork = nil
        if let peripheral = activePeripheral {
            activePeripheral = nil; peripheral.delegate = nil
            lastDisconnectAt[peripheral.identifier] = ProcessInfo.processInfo.systemUptime
            if peripheral.state != .disconnected {
                disconnecting.insert(peripheral.identifier)
                central.cancelPeripheralConnection(peripheral)
            }
        }
        sessionKey = nil; queueWrite = nil; waitingForWrite = nil
        guard let job = currentJob else { busy = false; return }
        if let reason = reason { appendLog("\(job.device.name): \(L10n.tr(reason))") }
        if retry && submittedControls == 0 && attempt < 3 && active {
            attempt += 1
            setStatus(job, "state_retrying")
            later(1.15) { $0.connect() }
            return
        }
        let result: String
        if completed { result = job.queryOnly ? (receivedState ? "state_queried" : "state_no_reply") : "state_sent" }
        else if submittedControls > 0 { result = "state_uncertain" }
        else { result = reason == "reason_cancelled" ? "state_cancelled" : "state_failed" }
        setStatus(job, result, reason: reason)
        if result == "state_uncertain" { appendLog("\(job.device.name): \(L10n.tr(result))") }
        currentJob = nil; busy = false
        if active { later(0.25) { $0.processNext() } }
    }

    private func owns(_ peripheral: CBPeripheral) -> Bool { active && activePeripheral === peripheral }

    private func scheduleSend(after delay: TimeInterval) {
        guard !sendScheduled else { return }
        sendScheduled = true
        later(delay) {
            $0.sendScheduled = false
            $0.sendNext()
        }
    }

    private func sendNext() {
        guard let peripheral = activePeripheral, phase == 3, queueWrite == nil, waitingForWrite == nil else { return }
        if packetIndex == packets.count {
            guard !completionScheduled else { return }
            completionScheduled = true
            later(currentJob?.queryOnly == true ? 1.2 : 0.55) { $0.finish(completed: true) }
            return
        }
        let plain = packets[packetIndex]
        let characteristic = currentJob?.device.spec.scheme == "playbulb" && plain.count == 8
            ? playbulbEffectChar : targetChar
        guard let characteristic = characteristic else { finish(reason: "reason_characteristic"); return }
        let data = isGoveeChannel && plain.count == 20 ? sessionKey.map { GoveeCrypto.encrypt(plain, key: $0) } ?? plain : plain
        packetIndex += 1
        queueWrite = (data, characteristic, currentJob?.queryOnly != true)
        flushWrite(peripheral)
    }

    private func flushWrite(_ peripheral: CBPeripheral) {
        guard owns(peripheral), waitingForWrite == nil, let write = queueWrite else { return }
        let type: CBCharacteristicWriteType
        let fastSchemes = ["mohuan", "mohuan_m", "banlanx", "banlanx601", "banlanx60x", "banlanx630", "sp110e"]
        let prefersNoResponse = currentJob?.queryOnly != true && (isGoveeChannel || fastSchemes.contains(currentJob?.device.spec.scheme ?? ""))
        if prefersNoResponse && write.characteristic.properties.contains(.writeWithoutResponse) { type = .withoutResponse }
        else if write.characteristic.properties.contains(.write) { type = .withResponse }
        else if write.characteristic.properties.contains(.writeWithoutResponse) { type = .withoutResponse }
        else { finish(reason: "reason_characteristic"); return }
        guard write.data.count <= peripheral.maximumWriteValueLength(for: type) else { finish(reason: "reason_packet"); return }
        if type == .withoutResponse && !peripheral.canSendWriteWithoutResponse { return }
        queueWrite = nil
        if type == .withResponse { waitingForWrite = write.characteristic }
        if write.control { submittedControls += 1 }
        peripheral.writeValue(write.data, for: write.characteristic, type: type)
        deadline()
        if type == .withoutResponse && phase == 3 { scheduleSend(after: 0.22) }
    }

    private func queueSetup(_ data: Data, on peripheral: CBPeripheral) {
        guard let characteristic = targetChar, queueWrite == nil else { finish(reason: "reason_characteristic"); return }
        queueWrite = (data, characteristic, false)
        flushWrite(peripheral)
    }

    private func handshakeAck(_ peripheral: CBPeripheral) {
        guard phase == 2, !handshakeAckSent, waitingForWrite == nil, queueWrite == nil else { return }
        handshakeAckSent = true
        queueSetup(GoveeCrypto.handshakeStep2(), on: peripheral)
    }

    private func beginSending() {
        phase = 3
        scheduleSend(after: 0.15)
    }

    private func enableNotify(_ peripheral: CBPeripheral) {
        if let characteristic = notifyChar, characteristic.properties.contains(.notify) || characteristic.properties.contains(.indicate) {
            peripheral.setNotifyValue(true, for: characteristic)
        } else if encrypted || currentJob?.queryOnly == true {
            finish(reason: "reason_notify")
        } else {
            beginSending()
        }
    }

    private func handleMetadata(_ peripheral: CBPeripheral, data: Data?) {
        guard let data = data, data.count >= 2 else { finish(reason: "reason_metadata"); return }
        let bytes = [UInt8](data)
        guard (1...2).contains(bytes[0]) else { finish(reason: "reason_metadata"); return }
        switch bytes[1] {
        case 0: if encrypted { finish(reason: "reason_metadata"); return }
        case 1: encrypted = true
        case 2: finish(reason: "reason_encryption_v2"); return
        default: finish(reason: "reason_encryption"); return
        }
        enableNotify(peripheral)
    }

    private func handleNotify(_ peripheral: CBPeripheral, data: Data) {
        switch phase {
        case 1:
            guard data.count == 20, let key = GoveeCrypto.parseSessionKey(data) else { return }
            sessionKey = key; phase = 2
            handshakeAck(peripheral)
            later(4) { if $0.phase == 2 { $0.finish(reason: "reason_handshake") } }
        case 2:
            if handshakeAckSent && data.count == 20 && GoveeCrypto.isStep2Ack(data) { beginSending() }
        case 3:
            if currentJob?.queryOnly == true, sessionKey == nil, let state = parser.accept(data) {
                receivedState = true
                observations[peripheral.identifier] = state
            }
        default: break
        }
    }
}

extension BleLedManager: CBCentralManagerDelegate {
    func centralManagerDidUpdateState(_ central: CBCentralManager) {
        bluetoothReady = central.state == .poweredOn
        if bluetoothReady && active && devices.isEmpty { startScan() }
        if !bluetoothReady {
            stopScan()
            for job in queue { setStatus(job, "state_cancelled") }
            queue.removeAll(); finish(reason: currentJob == nil ? nil : "enable_bt")
            disconnecting.removeAll()
            foundMap.removeAll(); devices = []
        }
    }

    func centralManager(_ central: CBCentralManager, didDiscover peripheral: CBPeripheral,
                        advertisementData: [String: Any], rssi RSSI: NSNumber) {
        guard active, isScanning, foundMap.count < 256 || foundMap[peripheral.identifier] != nil else { return }
        let advName = (advertisementData[CBAdvertisementDataLocalNameKey] as? String) ?? peripheral.name ?? ""
        let low = advName.lowercased()

        let mfgData = advertisementData[CBAdvertisementDataManufacturerDataKey] as? Data
        var hasGoveeMfg = false
        var advEncrypted = false
        if let d = mfgData, d.count >= 2 {
            let bytes = [UInt8](d)
            let idLE = UInt16(bytes[0]) | (UInt16(bytes[1]) << 8)
            if (idLE >> 8) == 0x88 {
                hasGoveeMfg = true
                advEncrypted = GoveeCrypto.isEncryptedManufacturerId(idLE)
            }
        }
        if advEncrypted {
            cachedEncryptedMap[peripheral.identifier] = true
        }

        let svcUuids = (advertisementData[CBAdvertisementDataServiceUUIDsKey] as? [CBUUID]) ?? []
        let hasKnownUuid = svcUuids.contains(goveeSvcUuid)
            || svcUuids.contains(mohuanSvcUuid)
            || svcUuids.contains(lotusSvcUuid)
            || svcUuids.contains(ffe0SvcUuid)
            || svcUuids.contains(e0ffSvcUuid)
            || svcUuids.contains(playbulbSvcUuid)
            || svcUuids.contains(where: { trionesSvcUuids.contains($0) })

        let nameMatch = nameTokens.contains { low.contains($0) }
        guard hasGoveeMfg || hasKnownUuid || nameMatch else { return }

        let displayName = advName.isEmpty ? "LED (\(String(peripheral.identifier.uuidString.prefix(8))))" : advName
        let sku = DeviceCatalog.extractSku(name: displayName)
        let spec = DeviceCatalog.specFor(name: displayName)
        let isEnc = advEncrypted
            || (foundMap[peripheral.identifier]?.advEncrypted ?? false)
            || (cachedEncryptedMap[peripheral.identifier] ?? false)
        let item = LedDeviceItem(
            id: peripheral.identifier,
            peripheral: peripheral,
            name: displayName,
            rssi: RSSI.intValue,
            sku: sku,
            spec: spec,
            advEncrypted: isEnc
        )
        foundMap[peripheral.identifier] = item
        devices = foundMap.values.sorted { $0.rssi > $1.rssi }
    }

    func centralManager(_ central: CBCentralManager, didConnect peripheral: CBPeripheral) {
        guard owns(peripheral) else {
            if disconnecting.contains(peripheral.identifier) { central.cancelPeripheralConnection(peripheral) }
            return
        }
        deadline()
        peripheral.discoverServices(nil)
    }

    func centralManager(_ central: CBCentralManager, didFailToConnect peripheral: CBPeripheral, error: Error?) {
        disconnected(peripheral)
    }

    func centralManager(_ central: CBCentralManager, didDisconnectPeripheral peripheral: CBPeripheral, error: Error?) {
        disconnected(peripheral)
    }

    private func disconnected(_ peripheral: CBPeripheral) {
        if disconnecting.remove(peripheral.identifier) != nil {
            if activePeripheral == nil, currentJob?.device.id == peripheral.identifier {
                timeoutWork?.cancel()
                later(1.15) { if $0.activePeripheral == nil { $0.connect() } }
            }
        } else if owns(peripheral) {
            finish(reason: "reason_connection", retry: true)
        }
    }
}

extension BleLedManager: CBPeripheralDelegate {
    func peripheral(_ peripheral: CBPeripheral, didDiscoverServices error: Error?) {
        guard owns(peripheral) else { return }
        guard error == nil, let services = peripheral.services, !services.isEmpty else {
            finish(reason: "reason_services", retry: true); return
        }
        inspectedServices = services.first(where: { $0.uuid == goveeSvcUuid }).map { [$0] } ?? services
        pendingServiceReads = Set(inspectedServices.map { ObjectIdentifier($0) })
        for service in inspectedServices { peripheral.discoverCharacteristics(nil, for: service) }
    }

    func peripheral(_ peripheral: CBPeripheral, didDiscoverCharacteristicsFor service: CBService, error: Error?) {
        guard owns(peripheral), targetChar == nil, let job = currentJob,
              pendingServiceReads.remove(ObjectIdentifier(service)) != nil else { return }
        guard pendingServiceReads.isEmpty else { return }
        let servicesToScan = inspectedServices.isEmpty ? (peripheral.services ?? []) : inspectedServices
        let allChars = servicesToScan.flatMap { $0.characteristics ?? [] }

        var ch: CBCharacteristic?

        if job.device.spec.scheme == "playbulb" {
            let uuid = CBUUID(string: LedPackets.PLAYBULB_WRITE_UUID)
            let fxUuid = CBUUID(string: LedPackets.PLAYBULB_EFFECT_UUID)
            ch = allChars.first { $0.uuid == uuid }
            playbulbEffectChar = allChars.first { $0.uuid == fxUuid }
        }
        if ch == nil && job.device.spec.scheme == "triones" {
            for u in LedPackets.TRIONES_WRITE_UUIDS {
                let uuid = CBUUID(string: u)
                if let found = allChars.first(where: { $0.uuid == uuid }) {
                    ch = found
                    break
                }
            }
        }
        if ch == nil && ["mohuan", "mohuan_m"].contains(job.device.spec.scheme) {
            let ee01 = CBUUID(string: LedPackets.MOHUAN_WRITE_UUID)
            ch = allChars.first { $0.uuid == ee01 }
                ?? servicesToScan.first(where: { $0.uuid == mohuanSvcUuid })?.characteristics?.first(where: {
                    $0.properties.contains(.write) || $0.properties.contains(.writeWithoutResponse)
                })
        }
        if ch == nil {
            let goveeWrite = CBUUID(string: LedPackets.GOVEE_WRITE_UUID)
            let ffe1Write = CBUUID(string: LedPackets.FFE1_WRITE_UUID)
            let mohuanWrite = CBUUID(string: LedPackets.MOHUAN_WRITE_UUID)
            let lotusWrite = CBUUID(string: LedPackets.LOTUS_WRITE_UUID)
            ch = allChars.first { $0.uuid == goveeWrite }
                ?? allChars.first { $0.uuid == ffe1Write }
                ?? allChars.first { $0.uuid == mohuanWrite }
                ?? allChars.first { $0.uuid == lotusWrite }
        }

        guard let found = ch else { finish(reason: "reason_characteristic"); return }
        targetChar = found
        isGoveeChannel = found.uuid == CBUUID(string: LedPackets.GOVEE_WRITE_UUID)
        if job.queryOnly && !isGoveeChannel { finish(reason: "reason_characteristic"); return }
        if encrypted && !isGoveeChannel { finish(reason: "reason_encryption"); return }
        let scoped = found.service?.characteristics ?? []
        let notifyUUID = CBUUID(string: isGoveeChannel ? LedPackets.GOVEE_NOTIFY_UUID : LedPackets.LOTUS_NOTIFY_UUID)
        notifyChar = scoped.first { $0.uuid == notifyUUID }
        if isGoveeChannel, let metadata = scoped.first(where: { $0.uuid == CBUUID(string: GoveeCrypto.BGC_INFO_UUID) }) {
            guard metadata.properties.contains(.read) else { finish(reason: "reason_metadata"); return }
            bgcChar = metadata; peripheral.readValue(for: metadata); return
        }
        enableNotify(peripheral)
    }

    func peripheral(_ peripheral: CBPeripheral, didUpdateNotificationStateFor characteristic: CBCharacteristic, error: Error?) {
        guard owns(peripheral), characteristic === notifyChar, phase == 0 else { return }
        guard error == nil, characteristic.isNotifying else { finish(reason: "reason_cccd"); return }
        if currentJob?.queryOnly == true && encrypted { finish(reason: "reason_encryption"); return }
        if encrypted {
            phase = 1
            queueSetup(GoveeCrypto.handshakeStep1(), on: peripheral)
            later(4) { if $0.phase == 1 { $0.finish(reason: "reason_handshake") } }
        } else { beginSending() }
    }

    func peripheral(_ peripheral: CBPeripheral, didUpdateValueFor characteristic: CBCharacteristic, error: Error?) {
        guard owns(peripheral) else { return }
        if characteristic === bgcChar && phase == 0 {
            bgcChar = nil
            handleMetadata(peripheral, data: error == nil ? characteristic.value : nil)
        } else if characteristic === notifyChar, error == nil, let data = characteristic.value {
            handleNotify(peripheral, data: data)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didWriteValueFor characteristic: CBCharacteristic, error: Error?) {
        guard owns(peripheral), characteristic === waitingForWrite else { return }
        waitingForWrite = nil
        guard error == nil else { finish(reason: "reason_write"); return }
        if phase == 2 { handshakeAck(peripheral) }
        if phase == 3 { scheduleSend(after: 0.22) }
    }

    func peripheralIsReady(toSendWriteWithoutResponse peripheral: CBPeripheral) { flushWrite(peripheral) }
}
