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

    static func == (lhs: LedDeviceItem, rhs: LedDeviceItem) -> Bool {
        lhs.id == rhs.id && lhs.name == rhs.name && lhs.rssi == rhs.rssi && lhs.advEncrypted == rhs.advEncrypted
    }
}

final class BleLedManager: NSObject, ObservableObject {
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
    }

    private var queue: [WriteJob] = []
    private var busy = false
    private var currentJob: WriteJob?
    private var currentAttempt = 1
    private var activePeripheral: CBPeripheral?
    private var inspectedServices: [CBService] = []
    private var targetChar: CBCharacteristic?
    private var playbulbEffectChar: CBCharacteristic?
    private var pktIndex = 0
    private var jobDone = false
    private var timeoutWork: DispatchWorkItem?

    // Govee AES session state
    private var isGoveeChannel = false
    private var encrypted = false
    private var bgcHandled = false
    private var sessionKey: [UInt8]?
    private var ackReceived = false
    private var notifyChar: CBCharacteristic?
    private var bgcChar: CBCharacteristic?
    /// 0 = setup, 1 = waiting e7 01 reply, 2 = waiting e7 02 ack, 3 = sending app frames
    private var phase = 0
    private var handshakeFallback: DispatchWorkItem?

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
        guard !isScanning else { return }

        foundMap.removeAll()
        devices = []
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

    func enqueuePackets(device: LedDeviceItem, packets: [Data]) {
        guard !packets.isEmpty else { return }
        queue.append(WriteJob(device: device, packets: packets))
        processNext()
    }

    private func processNext() {
        guard !busy, !queue.isEmpty else { return }
        let job = queue.removeFirst()
        busy = true

        let minGap: TimeInterval = 1.15
        let now = Date().timeIntervalSince1970
        let lastDisc = lastDisconnectAt[job.device.id] ?? 0
        let elapsed = now - lastDisc
        let gapDelay = (lastDisc > 0 && elapsed < minGap) ? (minGap - elapsed) : 0

        if isScanning {
            stopScan()
            DispatchQueue.main.asyncAfter(deadline: .now() + max(0.18, gapDelay)) { [weak self] in
                self?.connectAndSend(job: job, attempt: 1)
            }
        } else if gapDelay > 0 {
            DispatchQueue.main.asyncAfter(deadline: .now() + gapDelay) { [weak self] in
                self?.connectAndSend(job: job, attempt: 1)
            }
        } else {
            connectAndSend(job: job, attempt: 1)
        }
    }

    private func connectAndSend(job: WriteJob, attempt: Int) {
        guard central.state == .poweredOn else {
            appendLog(L10n.tr("enable_bt"))
            busy = false
            processNext()
            return
        }

        currentJob = job
        currentAttempt = attempt
        pktIndex = 0
        inspectedServices = []
        targetChar = nil
        playbulbEffectChar = nil
        jobDone = false
        isGoveeChannel = false
        encrypted = false
        bgcHandled = false
        sessionKey = nil
        ackReceived = false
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
            self.handshakeFallback?.cancel()
            self.handshakeFallback = nil
            self.central.cancelPeripheralConnection(p)
            self.lastDisconnectAt[job.device.id] = Date().timeIntervalSince1970
            if attempt < 3 {
                self.appendLog(String(format: L10n.tr("timeout_retry"), job.device.name))
                DispatchQueue.main.asyncAfter(deadline: .now() + 1.15) {
                    self.connectAndSend(job: job, attempt: attempt + 1)
                }
            } else {
                self.appendLog(String(format: L10n.tr("timeout_failed"), job.device.name))
                self.busy = false
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                    self.processNext()
                }
            }
        }
        timeoutWork = tw
        DispatchQueue.main.asyncAfter(deadline: .now() + 15.0, execute: tw)

        central.connect(p, options: nil)
    }

    private func finishConnection(peripheral: CBPeripheral, retryable: Bool = false, statusCode: Int = 0) {
        guard !jobDone else { return }
        jobDone = true
        timeoutWork?.cancel()
        timeoutWork = nil
        handshakeFallback?.cancel()
        handshakeFallback = nil
        central.cancelPeripheralConnection(peripheral)
        lastDisconnectAt[peripheral.identifier] = Date().timeIntervalSince1970

        if retryable, let job = currentJob, currentAttempt < 3 {
            appendLog(String(format: L10n.tr("retry_status_fmt"), job.device.name, statusCode, currentAttempt + 1))
            let nextAttempt = currentAttempt + 1
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.15) { [weak self] in
                self?.connectAndSend(job: job, attempt: nextAttempt)
            }
        } else {
            busy = false
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) { [weak self] in
                self?.processNext()
            }
        }
    }

    private func sendNextPacket(peripheral: CBPeripheral) {
        guard !jobDone, phase == 3 else { return }
        guard let job = currentJob, let baseChar = targetChar else {
            finishConnection(peripheral: peripheral)
            return
        }
        if pktIndex >= job.packets.count {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.55) { [weak self] in
                guard let self = self, !self.jobDone else { return }
                let tag: String
                if self.sessionKey != nil && self.ackReceived {
                    tag = " [AES✓]"
                } else if self.sessionKey != nil {
                    tag = " [AES]"
                } else {
                    tag = ""
                }
                self.appendLog(String(format: L10n.tr("ok_packets"), job.device.name, job.packets.count) + tag)
                self.finishConnection(peripheral: peripheral)
            }
            return
        }

        let plain = job.packets[pktIndex]
        pktIndex += 1
        let data: Data
        if isGoveeChannel, let key = sessionKey, plain.count == 20 {
            data = GoveeCrypto.encrypt(plain, key: key)
        } else {
            data = plain
        }

        let ch: CBCharacteristic
        if job.device.spec.scheme == "playbulb", data.count == 8, let fxChar = playbulbEffectChar {
            ch = fxChar
        } else {
            ch = baseChar
        }

        let writeType = writeTypeFor(ch, scheme: job.device.spec.scheme)
        peripheral.writeValue(data, for: ch, type: writeType)
        if writeType == .withoutResponse {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.22) { [weak self] in
                self?.sendNextPacket(peripheral: peripheral)
            }
        }
    }

    private func writeTypeFor(_ ch: CBCharacteristic, scheme: String = "") -> CBCharacteristicWriteType {
        let preferNoResp = isGoveeChannel || [
            "mohuan", "mohuan_m", "banlanx", "banlanx601", "banlanx60x", "banlanx630", "sp110e"
        ].contains(scheme)
        if preferNoResp && ch.properties.contains(.writeWithoutResponse) {
            return .withoutResponse
        }
        return ch.properties.contains(.write) ? .withResponse : .withoutResponse
    }

    private func writeRaw(peripheral: CBPeripheral, data: Data) {
        guard let ch = targetChar else { return }
        peripheral.writeValue(data, for: ch, type: writeTypeFor(ch))
    }

    fileprivate func enableNotify(peripheral: CBPeripheral) {
        guard !jobDone else { return }
        if let nc = notifyChar, nc.properties.contains(.notify) || nc.properties.contains(.indicate) {
            peripheral.setNotifyValue(true, for: nc)
        } else {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.12) { [weak self] in
                self?.afterNotifyReady(peripheral: peripheral)
            }
        }
    }

    fileprivate func afterNotifyReady(peripheral: CBPeripheral) {
        guard !jobDone, phase == 0 else { return }
        if isGoveeChannel && encrypted {
            phase = 1
            writeRaw(peripheral: peripheral, data: GoveeCrypto.handshakeStep1())
            let fb = DispatchWorkItem { [weak self] in
                guard let self = self, self.phase == 1, let job = self.currentJob else { return }
                self.appendLog("\(job.device.name): no e7 handshake reply, sending plaintext")
                self.encrypted = false
                self.startSending(peripheral: peripheral)
            }
            handshakeFallback = fb
            DispatchQueue.main.asyncAfter(deadline: .now() + 4.0, execute: fb)
        } else {
            startSending(peripheral: peripheral)
        }
    }

    fileprivate func startSending(peripheral: CBPeripheral) {
        guard !jobDone, phase != 3 else { return }
        handshakeFallback?.cancel()
        handshakeFallback = nil
        phase = 3
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) { [weak self] in
            self?.sendNextPacket(peripheral: peripheral)
        }
    }

    fileprivate func handleBgc(peripheral: CBPeripheral, value: Data?, error: Error?) {
        guard !jobDone, phase == 0, !bgcHandled else { return }
        bgcHandled = true
        if error == nil {
            switch GoveeCrypto.bgcEncryptVersion(value) {
            case 1:
                encrypted = true
                cachedEncryptedMap[peripheral.identifier] = true
            case 2:
                if let job = currentJob {
                    appendLog("\(job.device.name): AES-GCM (v2) not supported, trying plaintext")
                }
                encrypted = false
            default:
                break
            }
        }
        enableNotify(peripheral: peripheral)
    }

    fileprivate func handleNotify(peripheral: CBPeripheral, value: Data?) {
        guard !jobDone, let value = value else { return }
        switch phase {
        case 1:
            guard let key = GoveeCrypto.parseSessionKey(value) else { return }
            sessionKey = key
            handshakeFallback?.cancel()
            phase = 2
            writeRaw(peripheral: peripheral, data: GoveeCrypto.handshakeStep2())
            let fb = DispatchWorkItem { [weak self] in
                self?.startSending(peripheral: peripheral)
            }
            handshakeFallback = fb
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.0, execute: fb)
        case 2:
            if GoveeCrypto.isStep2Ack(value) {
                startSending(peripheral: peripheral)
            }
        case 3:
            if let key = sessionKey, value.count >= 20 {
                let plain = GoveeCrypto.decrypt(value, key: key)
                if plain[0] == 0x33 || plain[0] == 0xA3 {
                    ackReceived = true
                }
            }
        default:
            break
        }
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
        guard !jobDone else { return }
        peripheral.discoverServices(nil)
    }

    func centralManager(_ central: CBCentralManager, didFailToConnect peripheral: CBPeripheral, error: Error?) {
        guard !jobDone else { return }
        finishConnection(peripheral: peripheral, retryable: true, statusCode: (error as NSError?)?.code ?? -1)
    }

    func centralManager(_ central: CBCentralManager, didDisconnectPeripheral peripheral: CBPeripheral, error: Error?) {
        guard !jobDone else { return }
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
    func peripheral(_ peripheral: CBPeripheral, didDiscoverServices error: Error?) {
        guard !jobDone else { return }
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
        if let firstGovee = services.first(where: { $0.uuid == goveeSvcUuid }) {
            inspectedServices = [firstGovee]
        } else {
            inspectedServices = services
        }
        for svc in inspectedServices {
            peripheral.discoverCharacteristics(nil, for: svc)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didDiscoverCharacteristicsFor service: CBService, error: Error?) {
        guard !jobDone, targetChar == nil, let job = currentJob else { return }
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

        let goveeNotify = CBUUID(string: LedPackets.GOVEE_NOTIFY_UUID)
        let lotusNotify = CBUUID(string: LedPackets.LOTUS_NOTIFY_UUID)
        let scopedChars = foundChar.service?.characteristics ?? allChars
        notifyChar = scopedChars.first(where: { $0.uuid == goveeNotify })
            ?? allChars.first(where: { $0.uuid == lotusNotify })

        if isGoveeChannel {
            encrypted = job.device.advEncrypted || (cachedEncryptedMap[peripheral.identifier] ?? false)
            let bgcUuid = CBUUID(string: GoveeCrypto.BGC_INFO_UUID)
            if let bgc = scopedChars.first(where: { $0.uuid == bgcUuid }), bgc.properties.contains(.read) {
                bgcChar = bgc
                peripheral.readValue(for: bgc)
                return
            }
        }
        enableNotify(peripheral: peripheral)
    }

    func peripheral(_ peripheral: CBPeripheral, didUpdateNotificationStateFor characteristic: CBCharacteristic, error: Error?) {
        guard !jobDone else { return }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.18) { [weak self] in
            self?.afterNotifyReady(peripheral: peripheral)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didUpdateValueFor characteristic: CBCharacteristic, error: Error?) {
        guard !jobDone else { return }
        if let bgc = bgcChar, characteristic.uuid == bgc.uuid, phase == 0 {
            handleBgc(peripheral: peripheral, value: characteristic.value, error: error)
            return
        }
        if let nc = notifyChar, characteristic.uuid == nc.uuid {
            handleNotify(peripheral: peripheral, value: characteristic.value)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didWriteValueFor characteristic: CBCharacteristic, error: Error?) {
        guard !jobDone, let job = currentJob else { return }
        if let err = error as NSError? {
            appendLog(String(format: L10n.tr("write_status_fmt"), job.device.name, err.code))
        }
        guard phase == 3 else { return }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.22) { [weak self] in
            self?.sendNextPacket(peripheral: peripheral)
        }
    }
}
