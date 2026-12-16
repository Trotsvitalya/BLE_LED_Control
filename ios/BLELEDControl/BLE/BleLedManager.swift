import Foundation
import CoreBluetooth

struct LedDeviceItem: Identifiable, Equatable {
    let id: UUID
    let peripheral: CBPeripheral
    let name: String
    let rssi: Int
    let sku: String?
    let spec: LedModelSpec
    var advEncrypted: Bool = false
    var support: DeviceSupport { DeviceSupport.forName(name) }

    static func == (lhs: LedDeviceItem, rhs: LedDeviceItem) -> Bool {
        lhs.id == rhs.id && lhs.name == rhs.name && lhs.rssi == rhs.rssi && lhs.advEncrypted == rhs.advEncrypted
    }
}

final class BleLedManager: NSObject, ObservableObject {
    @Published var authorized: Set<UUID> = []
    @Published var devices: [LedDeviceItem] = []
    @Published var logs: [String] = []
    @Published var isScanning: Bool = false
    @Published var bluetoothReady: Bool = false

    private var central: CBCentralManager!
    private var foundMap: [UUID: LedDeviceItem] = [:]
    private var cachedEncryptedMap: [UUID: Bool] = [:]
    private var lastDisconnectAt: [UUID: TimeInterval] = [:]
    private var scanStopWork: DispatchWorkItem?

    private struct WriteJob {
        let device: LedDeviceItem
        let packets: [Data]
        let coalesceKey: String?
    }

    private var queue: [WriteJob] = []
    private var busy = false
    private var currentJob: WriteJob?
    private var currentAttempt = 1
    private var sessionGeneration = 0
    private var scheduledDevice: UUID?
    private var rawWrites: [(Data, CBCharacteristic)] = []
    private var writeInFlight = false
    private var withoutResponseInFlight = false
    private var sendScheduled = false

    private func later(_ seconds: TimeInterval, action: @escaping () -> Void) {
        let generation = sessionGeneration
        DispatchQueue.main.asyncAfter(deadline: .now() + seconds) { [weak self] in
            guard let self = self, self.sessionGeneration == generation else { return }
            action()
        }
    }

    private func cancelWork() {
        sessionGeneration += 1
        timeoutWork?.cancel(); handshakeFallback?.cancel()
        timeoutWork = nil; handshakeFallback = nil
        jobDone = true
        rawWrites.removeAll(); writeInFlight = false; sendScheduled = false
        if let peripheral = activePeripheral { central.cancelPeripheralConnection(peripheral) }
        activePeripheral = nil; scheduledDevice = nil; currentJob = nil; busy = false
    }

    deinit {
        timeoutWork?.cancel(); handshakeFallback?.cancel(); scanStopWork?.cancel()
        central.stopScan()
        if let peripheral = activePeripheral { central.cancelPeripheralConnection(peripheral) }
    }
    private var activePeripheral: CBPeripheral?
    private var inspectedServices: [CBService] = []
    private var targetChar: CBCharacteristic?
    private var pktIndex = 0
    private var jobDone = false
    private var timeoutWork: DispatchWorkItem?

    // Govee AES session state
    private var isGoveeChannel = false
    private var encrypted = false
    private var bgcHandled = false
    private var notifyChar: CBCharacteristic?
    private var bgcChar: CBCharacteristic?
    /// 0 = setup, 1 = waiting e7 01 reply, 2 = waiting e7 02 ack, 3 = sending app frames
    private var phase = 0
    private var handshakeFallback: DispatchWorkItem?

    private let goveeSvcUuid = CBUUID(string: LedPackets.GOVEE_SERVICE_UUID)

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

    func appendLog(_ msg: String) {
        DispatchQueue.main.async {
            self.logs.insert(msg, at: 0)
            if self.logs.count > 40 {
                self.logs = Array(self.logs.prefix(40))
            }
        }
    }

    func startScan(durationSec: Double = 6.0) {
        guard central.state == .poweredOn else {
            appendLog(L10n.tr("enable_bt"))
            return
        }
        guard !isScanning, !busy else { return }

        foundMap = foundMap.filter { authorized.contains($0.key) }
        cachedEncryptedMap = cachedEncryptedMap.filter { foundMap[$0.key] != nil }
        lastDisconnectAt = lastDisconnectAt.filter { foundMap[$0.key] != nil }
        devices = foundMap.values.sorted { $0.rssi > $1.rssi }
        isScanning = true
        appendLog(String(format: L10n.tr("scanning_start"), Int(durationSec)))
        central.scanForPeripherals(withServices: nil, options: [CBCentralManagerScanOptionAllowDuplicatesKey: false])

        let work = DispatchWorkItem { [weak self] in
            self?.stopScan()
        }
        scanStopWork = work
        DispatchQueue.main.asyncAfter(deadline: .now() + durationSec, execute: work)
    }

    func stopScan() {
        scanStopWork?.cancel()
        scanStopWork = nil
        guard isScanning else { return }
        isScanning = false
        central.stopScan()
        appendLog(String(format: L10n.tr("scanning_done"), foundMap.count))
    }

    func authorize(device: LedDeviceItem, allow: Bool) {
        guard foundMap[device.id]?.peripheral === device.peripheral else { return }
        if allow && device.support.controllable { authorized.insert(device.id) }
        else {
            authorized.remove(device.id)
            queue.removeAll { $0.device.id == device.id }
            if activePeripheral === device.peripheral || scheduledDevice == device.id { cancelWork(); processNext() }
        }
    }

    func enqueuePackets(device: LedDeviceItem, packets: [Data], coalesceKey: String? = nil) {
        guard !packets.isEmpty else { return }
        guard authorized.contains(device.id), device.support.controllable else {
            appendLog(L10n.tr("select_device_first")); return
        }
        guard packets.count <= 64, packets.allSatisfy({ !$0.isEmpty && $0.count <= 20 }) else {
            appendLog(L10n.tr("invalid_packet")); return
        }
        if let key = coalesceKey { queue.removeAll { $0.device.id == device.id && $0.coalesceKey == key } }
        guard queue.count < 64 else { appendLog(L10n.tr("queue_full")); return }
        queue.append(WriteJob(device: device, packets: packets, coalesceKey: coalesceKey))
        processNext()
    }

    private func processNext() {
        guard !busy, !queue.isEmpty else { return }
        let job = queue.removeFirst()
        sessionGeneration += 1
        scheduledDevice = job.device.id
        busy = true

        let minGap: TimeInterval = 1.15
        let now = Date().timeIntervalSince1970
        let lastDisc = lastDisconnectAt[job.device.id] ?? 0
        let elapsed = now - lastDisc
        let gapDelay = (lastDisc > 0 && elapsed < minGap) ? (minGap - elapsed) : 0

        if isScanning {
            stopScan()
            later(max(0.18, gapDelay)) { [weak self] in
                self?.connectAndSend(job: job, attempt: 1)
            }
        } else if gapDelay > 0 {
            later(gapDelay) { [weak self] in
                self?.connectAndSend(job: job, attempt: 1)
            }
        } else {
            connectAndSend(job: job, attempt: 1)
        }
    }

    private func connectAndSend(job: WriteJob, attempt: Int) {
        guard authorized.contains(job.device.id), central.state == .poweredOn else {
            appendLog(L10n.tr("enable_bt"))
            busy = false
            processNext()
            return
        }

        currentJob = job
        scheduledDevice = nil
        rawWrites.removeAll(); writeInFlight = false; sendScheduled = false
        currentAttempt = attempt
        pktIndex = 0
        inspectedServices = []
        targetChar = nil
        jobDone = false
        isGoveeChannel = false
        encrypted = false
        bgcHandled = false
        notifyChar = nil
        bgcChar = nil
        phase = 0
        handshakeFallback?.cancel()
        handshakeFallback = nil

        let label = attempt == 1 ? "" : String(format: L10n.tr("attempt_fmt"), attempt)
        appendLog(String(format: L10n.tr("connecting_fmt"), job.device.name, label))

        let p = job.device.peripheral
        activePeripheral = p
        p.delegate = self

        timeoutWork?.cancel()
        let tw = DispatchWorkItem { [weak self] in
            guard let self = self, !self.jobDone else { return }
            self.jobDone = true
            self.sessionGeneration += 1
            self.rawWrites.removeAll(); self.writeInFlight = false; self.sendScheduled = false
            self.handshakeFallback?.cancel()
            self.handshakeFallback = nil
            self.central.cancelPeripheralConnection(p)
            self.lastDisconnectAt[job.device.id] = Date().timeIntervalSince1970
            if attempt < 3 && self.pktIndex == 0 {
                self.appendLog(String(format: L10n.tr("timeout_retry"), job.device.name))
                self.later(1.15) {
                    self.connectAndSend(job: job, attempt: attempt + 1)
                }
            } else {
                self.appendLog(String(format: L10n.tr("timeout_failed"), job.device.name))
                self.busy = false
                self.later(0.25) {
                    self.processNext()
                }
            }
        }
        timeoutWork = tw
        DispatchQueue.main.asyncAfter(deadline: .now() + 15.0, execute: tw)

        central.connect(p, options: nil)
    }

    private func finishConnection(peripheral: CBPeripheral, retryable: Bool = false, statusCode: Int = 0) {
        guard !jobDone, activePeripheral === peripheral else { return }
        jobDone = true
        sessionGeneration += 1
        rawWrites.removeAll(); writeInFlight = false; sendScheduled = false
        timeoutWork?.cancel()
        timeoutWork = nil
        handshakeFallback?.cancel()
        handshakeFallback = nil
        central.cancelPeripheralConnection(peripheral)
        lastDisconnectAt[peripheral.identifier] = Date().timeIntervalSince1970

        if retryable, pktIndex == 0, let job = currentJob, currentAttempt < 3 {
            appendLog(String(format: L10n.tr("retry_status_fmt"), job.device.name, statusCode, currentAttempt + 1))
            let nextAttempt = currentAttempt + 1
            later(1.15) { [weak self] in
                self?.connectAndSend(job: job, attempt: nextAttempt)
            }
        } else {
            busy = false
            later(0.25) { [weak self] in
                self?.processNext()
            }
        }
    }

    private func sendNextPacket(peripheral: CBPeripheral) {
        guard !jobDone, activePeripheral === peripheral, phase == 3, !writeInFlight, rawWrites.isEmpty else { return }
        guard let job = currentJob, let baseChar = targetChar else {
            finishConnection(peripheral: peripheral)
            return
        }
        if pktIndex >= job.packets.count {
            later(0.55) { [weak self] in
                guard let self = self, !self.jobDone else { return }
                self.appendLog(String(format: L10n.tr("sent_unverified"), job.device.name, job.packets.count))
                self.finishConnection(peripheral: peripheral)
            }
            return
        }

        let plain = job.packets[pktIndex]
        pktIndex += 1
        let data = plain
        let ch = baseChar

        guard !data.isEmpty, ch.properties.contains(.write) || ch.properties.contains(.writeWithoutResponse) else { finishConnection(peripheral: peripheral); return }
        rawWrites.append((data, ch))
        drainRawWrites(peripheral)
    }

    private func writeTypeFor(_ ch: CBCharacteristic, scheme: String = "") -> CBCharacteristicWriteType {
        return ch.properties.contains(.write) ? .withResponse : .withoutResponse
    }

    private func writeRaw(peripheral: CBPeripheral, data: Data) {
        guard let ch = targetChar, !data.isEmpty else { finishConnection(peripheral: peripheral); return }
        rawWrites.append((data, ch))
        drainRawWrites(peripheral)
    }

    private func scheduleSend(_ peripheral: CBPeripheral) {
        guard !sendScheduled, !jobDone else { return }
        sendScheduled = true
        later(0.22) { [weak self] in
            guard let self = self else { return }
            self.sendScheduled = false
            if !self.writeInFlight && self.rawWrites.isEmpty { self.sendNextPacket(peripheral: peripheral) }
        }
    }

    private func drainRawWrites(_ peripheral: CBPeripheral) {
        guard !jobDone, activePeripheral === peripheral, !writeInFlight, let next = rawWrites.first else { return }
        let type = writeTypeFor(next.1)
        guard next.1.properties.contains(.write) || next.1.properties.contains(.writeWithoutResponse) else {
            finishConnection(peripheral: peripheral); return
        }
        if type == .withoutResponse && !peripheral.canSendWriteWithoutResponse { return }
        rawWrites.removeFirst()
        writeInFlight = true
        withoutResponseInFlight = type == .withoutResponse
        peripheral.writeValue(next.0, for: next.1, type: type)
        if type == .withoutResponse {
            later(0.22) { [weak self] in self?.completeWrite(peripheral) }
        }
    }

    fileprivate func completeWrite(_ peripheral: CBPeripheral) {
        guard !jobDone, activePeripheral === peripheral, writeInFlight else { return }
        writeInFlight = false
        if !rawWrites.isEmpty { drainRawWrites(peripheral) }
        else if phase == 3 { scheduleSend(peripheral) }
    }

    fileprivate func resumeWrites(_ peripheral: CBPeripheral) { drainRawWrites(peripheral) }

    fileprivate func enableNotify(peripheral: CBPeripheral) {
        guard !jobDone, activePeripheral === peripheral else { return }
        if let nc = notifyChar, nc.properties.contains(.notify) || nc.properties.contains(.indicate) {
            peripheral.setNotifyValue(true, for: nc)
        } else {
            if encrypted { finishConnection(peripheral: peripheral); return }
            later(0.12) { [weak self] in
                self?.afterNotifyReady(peripheral: peripheral)
            }
        }
    }

    fileprivate func afterNotifyReady(peripheral: CBPeripheral) {
        guard !jobDone, activePeripheral === peripheral, phase == 0 else { return }
        guard !encrypted else { finishConnection(peripheral: peripheral); return }
        startSending(peripheral: peripheral)
    }

    fileprivate func startSending(peripheral: CBPeripheral) {
        guard !jobDone, activePeripheral === peripheral, phase != 3 else { return }
        handshakeFallback?.cancel()
        handshakeFallback = nil
        phase = 3
        scheduleSend(peripheral)
    }

    fileprivate func handleBgc(peripheral: CBPeripheral, value: Data?, error: Error?) {
        guard !jobDone, phase == 0, !bgcHandled else { return }
        bgcHandled = true
        guard error == nil else { finishConnection(peripheral: peripheral); return }
        guard !encrypted, GoveeEncryptionPolicy.permitsPlaintext(value) else { finishConnection(peripheral: peripheral); return }
        enableNotify(peripheral: peripheral)
    }

    fileprivate func handleNotify(peripheral: CBPeripheral, value: Data?) {
        guard !jobDone, let value = value else { return }
        // No app-write echo is promoted to confirmation; iOS readback remains unavailable.
    }

}

extension BleLedManager: CBCentralManagerDelegate {
    func centralManagerDidUpdateState(_ central: CBCentralManager) {
        bluetoothReady = (central.state == .poweredOn)
        if central.state == .poweredOn {
            if devices.isEmpty && !isScanning {
                startScan()
            }
        } else {
            stopScan()
            queue.removeAll()
            cancelWork()
            appendLog(L10n.tr("enable_bt"))
        }
    }

    func centralManager(
        _ central: CBCentralManager,
        didDiscover peripheral: CBPeripheral,
        advertisementData: [String: Any],
        rssi RSSI: NSNumber
    ) {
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
                advEncrypted = GoveeEncryptionPolicy.isEncryptedManufacturerId(idLE)
            }
        }

        let svcUuids = (advertisementData[CBAdvertisementDataServiceUUIDsKey] as? [CBUUID]) ?? []
        let hasKnownUuid = svcUuids.contains(goveeSvcUuid) || svcUuids.contains(CBUUID(string: LedPackets.FFE0_SERVICE_UUID))

        let nameMatch = nameTokens.contains { low.contains($0) }
        guard isScanning, hasGoveeMfg || hasKnownUuid || nameMatch else { return }
        guard foundMap.count < 256 || foundMap[peripheral.identifier] != nil else { return }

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
        if let old = foundMap[peripheral.identifier], old.sku != item.sku || old.spec != item.spec || old.advEncrypted != item.advEncrypted {
            authorized.remove(peripheral.identifier)
        }
        if advEncrypted { cachedEncryptedMap[peripheral.identifier] = true }
        foundMap[peripheral.identifier] = item
        devices = foundMap.values.sorted { $0.rssi > $1.rssi }
    }

    func centralManager(_ central: CBCentralManager, didConnect peripheral: CBPeripheral) {
        guard !jobDone, activePeripheral === peripheral else { return }
        peripheral.discoverServices(nil)
    }

    func centralManager(_ central: CBCentralManager, didFailToConnect peripheral: CBPeripheral, error: Error?) {
        guard !jobDone, activePeripheral === peripheral else { return }
        finishConnection(peripheral: peripheral, retryable: true, statusCode: (error as NSError?)?.code ?? -1)
    }

    func centralManager(_ central: CBCentralManager, didDisconnectPeripheral peripheral: CBPeripheral, error: Error?) {
        guard !jobDone, activePeripheral === peripheral else { return }
        if pktIndex == 0, let err = error as NSError? {
            finishConnection(peripheral: peripheral, retryable: true, statusCode: err.code)
        } else if let job = currentJob {
            let code = (error as NSError?)?.code ?? 0
            appendLog(String(format: L10n.tr("disconnected_fmt"), job.device.name, code))
            finishConnection(peripheral: peripheral)
        }
    }
}

extension BleLedManager: CBPeripheralDelegate {
    func peripheralIsReady(toSendWriteWithoutResponse peripheral: CBPeripheral) { resumeWrites(peripheral) }

    func peripheral(_ peripheral: CBPeripheral, didDiscoverServices error: Error?) {
        guard !jobDone, activePeripheral === peripheral else { return }
        if let err = error as NSError?, let job = currentJob {
            appendLog(String(format: L10n.tr("services_err_fmt"), job.device.name, err.code))
            finishConnection(peripheral: peripheral, retryable: true, statusCode: err.code)
            return
        }
        guard let services = peripheral.services, !services.isEmpty else {
            finishConnection(peripheral: peripheral)
            return
        }
        // Scope to Govee 1910 service when present so CoreBluetooth avoids OTA 1912 (duplicate 2b12) & restricted services
        if currentJob?.device.sku != "H6104", let firstGovee = services.first(where: { $0.uuid == goveeSvcUuid }) {
            inspectedServices = [firstGovee]
        } else {
            inspectedServices = services
        }
        for svc in inspectedServices {
            peripheral.discoverCharacteristics(nil, for: svc)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didDiscoverCharacteristicsFor service: CBService, error: Error?) {
        guard !jobDone, activePeripheral === peripheral, targetChar == nil, let job = currentJob else { return }
        let servicesToScan = inspectedServices.isEmpty ? (peripheral.services ?? []) : inspectedServices
        let allChars = servicesToScan.flatMap { $0.characteristics ?? [] }

        func find(_ service: String, _ characteristic: String) -> CBCharacteristic? {
            servicesToScan.first { $0.uuid == CBUUID(string: service) }?.characteristics?.first { $0.uuid == CBUUID(string: characteristic) }
        }
        let ch: CBCharacteristic?
        if job.device.sku == "H6104" {
            ch = find(LedPackets.FFE0_SERVICE_UUID, LedPackets.FFE1_WRITE_UUID) ?? find(LedPackets.GOVEE_SERVICE_UUID, LedPackets.GOVEE_WRITE_UUID)
        } else { ch = find(LedPackets.GOVEE_SERVICE_UUID, LedPackets.GOVEE_WRITE_UUID) }

        guard let foundChar = ch else {
            let allDiscovered = servicesToScan.allSatisfy { $0.characteristics != nil }
            if allDiscovered {
                let svcs = (peripheral.services ?? []).map { $0.uuid.uuidString }.joined(separator: ",")
                appendLog("\(String(format: L10n.tr("char_not_found"), job.device.name)) [\(svcs)]")
                finishConnection(peripheral: peripheral)
            }
            return
        }

        targetChar = foundChar
        isGoveeChannel = foundChar.uuid == CBUUID(string: LedPackets.GOVEE_WRITE_UUID)
        if job.device.advEncrypted && !isGoveeChannel { finishConnection(peripheral: peripheral); return }

        let goveeNotify = CBUUID(string: LedPackets.GOVEE_NOTIFY_UUID)
        let scopedChars = foundChar.service?.characteristics ?? allChars
        notifyChar = scopedChars.first(where: { $0.uuid == goveeNotify })

        if isGoveeChannel {
            encrypted = job.device.advEncrypted || (cachedEncryptedMap[peripheral.identifier] ?? false)
            let bgcUuid = CBUUID(string: GoveeEncryptionPolicy.BGC_INFO_UUID)
            if let bgc = scopedChars.first(where: { $0.uuid == bgcUuid }), bgc.properties.contains(.read) {
                bgcChar = bgc
                peripheral.readValue(for: bgc)
                return
            }
        }
        enableNotify(peripheral: peripheral)
    }

    func peripheral(_ peripheral: CBPeripheral, didUpdateNotificationStateFor characteristic: CBCharacteristic, error: Error?) {
        guard !jobDone, activePeripheral === peripheral else { return }
        guard error == nil, characteristic.isNotifying else { finishConnection(peripheral: peripheral); return }
        later(0.18) { [weak self] in
            self?.afterNotifyReady(peripheral: peripheral)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didUpdateValueFor characteristic: CBCharacteristic, error: Error?) {
        guard !jobDone, activePeripheral === peripheral else { return }
        if let bgc = bgcChar, characteristic.uuid == bgc.uuid, phase == 0 {
            handleBgc(peripheral: peripheral, value: characteristic.value, error: error)
            return
        }
        if let nc = notifyChar, characteristic.uuid == nc.uuid {
            handleNotify(peripheral: peripheral, value: characteristic.value)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didWriteValueFor characteristic: CBCharacteristic, error: Error?) {
        guard !jobDone, activePeripheral === peripheral, let job = currentJob else { return }
        if let err = error as NSError? {
            appendLog(String(format: L10n.tr("write_status_fmt"), job.device.name, err.code))
            finishConnection(peripheral: peripheral)
            return
        }
        guard !withoutResponseInFlight else { return }
        completeWrite(peripheral)
    }
}
