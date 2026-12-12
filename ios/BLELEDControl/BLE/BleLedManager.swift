import Foundation
import CoreBluetooth

struct LedDeviceItem: Identifiable, Equatable {
    let id: UUID
    let peripheral: CBPeripheral
    let name: String
    let rssi: Int
    let sku: String?
    let spec: LedModelSpec

    static func == (lhs: LedDeviceItem, rhs: LedDeviceItem) -> Bool {
        lhs.id == rhs.id && lhs.name == rhs.name && lhs.rssi == rhs.rssi
    }
}

final class BleLedManager: NSObject, ObservableObject {
    @Published var devices: [LedDeviceItem] = []
    @Published var logs: [String] = []
    @Published var isScanning: Bool = false
    @Published var bluetoothReady: Bool = false

    private var central: CBCentralManager!
    private var foundMap: [UUID: LedDeviceItem] = [:]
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
    private var targetChar: CBCharacteristic?
    private var pktIndex = 0
    private var jobDone = false
    private var timeoutWork: DispatchWorkItem?

    private let goveeSvcUuid = CBUUID(string: LedPackets.GOVEE_SERVICE_UUID)
    private let mohuanSvcUuid = CBUUID(string: LedPackets.MOHUAN_SERVICE_UUID)
    private let lotusSvcUuid = CBUUID(string: LedPackets.LOTUS_SERVICE_UUID)
    private let ffe0SvcUuid = CBUUID(string: LedPackets.FFE0_SERVICE_UUID)

    private let nameTokens = [
        "govee", "ihoment", "minger", "gbk_", "h70", "h61", "h60", "h1a",
        "bj_led", "mohuan",
        "elk-", "elk~", "elk_", "melk", "elbu", "led light strip",
        "shy-lampl", "byc-", "cs-fanled", "helk", "glx-", "mhrs-",
        "sxy-", "yd-bledw", "oy-rgbw", "el#", "jackyled",
        "ks03", "bledom", "hilight", "duoco", "lotus",
        "triones", "ledblue", "ledble", "dream~", "qhm-", "lednet", "happylighting",
        "zengge", "surplife", "magichue", "led_dmx", "dmx-", "idl-", "isp-", "ideal",
        "sp110e", "sp105e", "sp107e", "sp108e",
        "sp611e", "sp601e", "sp630e", "sp511e", "sp621e", "banlanx",
        "playbulb"
    ]

    override init() {
        super.init()
        central = CBCentralManager(delegate: self, queue: .main)
        appendLog(NSLocalizedString("status_ready", comment: ""))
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
            appendLog(NSLocalizedString("enable_bt", comment: ""))
            return
        }
        guard !isScanning else { return }

        foundMap.removeAll()
        devices = []
        isScanning = true
        appendLog(String(format: NSLocalizedString("scanning_start", comment: ""), Int(durationSec)))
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
        appendLog(String(format: NSLocalizedString("scanning_done", comment: ""), foundMap.count))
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
        if isScanning {
            stopScan()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.18) { [weak self] in
                self?.connectAndSend(job: job, attempt: 1)
            }
        } else {
            connectAndSend(job: job, attempt: 1)
        }
    }

    private func connectAndSend(job: WriteJob, attempt: Int) {
        guard central.state == .poweredOn else {
            appendLog(NSLocalizedString("enable_bt", comment: ""))
            busy = false
            processNext()
            return
        }

        currentJob = job
        currentAttempt = attempt
        pktIndex = 0
        targetChar = nil
        jobDone = false

        let label = attempt == 1 ? "" : String(format: NSLocalizedString("attempt_fmt", comment: ""), attempt)
        appendLog(String(format: NSLocalizedString("connecting_fmt", comment: ""), job.device.name, label))

        let p = job.device.peripheral
        activePeripheral = p
        p.delegate = self

        timeoutWork?.cancel()
        let tw = DispatchWorkItem { [weak self] in
            guard let self = self, !self.jobDone else { return }
            self.jobDone = true
            self.central.cancelPeripheralConnection(p)
            if attempt < 3 {
                self.appendLog(String(format: NSLocalizedString("timeout_retry", comment: ""), job.device.name))
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.45) {
                    self.connectAndSend(job: job, attempt: attempt + 1)
                }
            } else {
                self.appendLog(String(format: NSLocalizedString("timeout_failed", comment: ""), job.device.name))
                self.busy = false
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                    self.processNext()
                }
            }
        }
        timeoutWork = tw
        DispatchQueue.main.asyncAfter(deadline: .now() + 10.0, execute: tw)

        central.connect(p, options: nil)
    }

    private func finishConnection(peripheral: CBPeripheral, retryable: Bool = false, statusCode: Int = 0) {
        guard !jobDone else { return }
        jobDone = true
        timeoutWork?.cancel()
        timeoutWork = nil
        central.cancelPeripheralConnection(peripheral)

        if retryable, let job = currentJob, currentAttempt < 3 {
            appendLog(String(format: NSLocalizedString("retry_status_fmt", comment: ""), job.device.name, statusCode, currentAttempt + 1))
            let nextAttempt = currentAttempt + 1
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.45) { [weak self] in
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
        guard !jobDone, let job = currentJob, let ch = targetChar else {
            finishConnection(peripheral: peripheral)
            return
        }
        if pktIndex >= job.packets.count {
            appendLog(String(format: NSLocalizedString("ok_packets", comment: ""), job.device.name, job.packets.count))
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.55) { [weak self] in
                self?.finishConnection(peripheral: peripheral)
            }
            return
        }

        let data = job.packets[pktIndex]
        pktIndex += 1

        let writeType: CBCharacteristicWriteType = ch.properties.contains(.write) ? .withResponse : .withoutResponse
        peripheral.writeValue(data, for: ch, type: writeType)
        if writeType == .withoutResponse {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.22) { [weak self] in
                self?.sendNextPacket(peripheral: peripheral)
            }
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
            appendLog(NSLocalizedString("enable_bt", comment: ""))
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
        let hasGoveeMfg: Bool = {
            guard let d = mfgData, d.count >= 2 else { return false }
            let idLE = UInt16(d[0]) | (UInt16(d[1]) << 8)
            let idBE = (UInt16(d[0]) << 8) | UInt16(d[1])
            return idLE == 0x8843 || idBE == 0x8843
        }()

        let svcUuids = (advertisementData[CBAdvertisementDataServiceUUIDsKey] as? [CBUUID]) ?? []
        let hasKnownUuid = svcUuids.contains(goveeSvcUuid)
            || svcUuids.contains(mohuanSvcUuid)
            || svcUuids.contains(lotusSvcUuid)
            || svcUuids.contains(ffe0SvcUuid)

        let nameMatch = nameTokens.contains { low.contains($0) }
        guard hasGoveeMfg || hasKnownUuid || nameMatch else { return }

        let displayName = advName.isEmpty ? "LED (\(String(peripheral.identifier.uuidString.prefix(8))))" : advName
        let sku = DeviceCatalog.extractSku(name: displayName)
        let spec = DeviceCatalog.specFor(name: displayName)
        let item = LedDeviceItem(
            id: peripheral.identifier,
            peripheral: peripheral,
            name: displayName,
            rssi: RSSI.intValue,
            sku: sku,
            spec: spec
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
            appendLog(String(format: NSLocalizedString("disconnected_fmt", comment: ""), job.device.name, code))
            finishConnection(peripheral: peripheral)
        }
    }
}

extension BleLedManager: CBPeripheralDelegate {
    func peripheral(_ peripheral: CBPeripheral, didDiscoverServices error: Error?) {
        guard !jobDone else { return }
        if let err = error as NSError?, let job = currentJob {
            appendLog(String(format: NSLocalizedString("services_err_fmt", comment: ""), job.device.name, err.code))
            finishConnection(peripheral: peripheral, retryable: true, statusCode: err.code)
            return
        }
        guard let services = peripheral.services, !services.isEmpty else {
            finishConnection(peripheral: peripheral)
            return
        }
        for svc in services {
            peripheral.discoverCharacteristics(nil, for: svc)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didDiscoverCharacteristicsFor service: CBService, error: Error?) {
        guard !jobDone, targetChar == nil, let job = currentJob else { return }
        let services = peripheral.services ?? []
        let allChars = services.flatMap { $0.characteristics ?? [] }

        // Wait until all discovered services have characteristics populated if possible,
        // or match immediately as soon as the target characteristic is found.
        var ch: CBCharacteristic?

        if job.device.spec.scheme == "playbulb" {
            let uuid = CBUUID(string: LedPackets.PLAYBULB_WRITE_UUID)
            ch = allChars.first { $0.uuid == uuid }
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
        if ch == nil && job.device.spec.scheme == "mohuan" {
            let ee01 = CBUUID(string: LedPackets.MOHUAN_WRITE_UUID)
            ch = allChars.first { $0.uuid == ee01 }
                ?? services.first(where: { $0.uuid == mohuanSvcUuid })?.characteristics?.first(where: {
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
            let allDiscovered = services.allSatisfy { $0.characteristics != nil }
            if allDiscovered {
                let svcs = services.map { $0.uuid.uuidString }.joined(separator: ",")
                appendLog("\(String(format: NSLocalizedString("char_not_found", comment: ""), job.device.name)) [\(svcs)]")
                finishConnection(peripheral: peripheral)
            }
            return
        }

        targetChar = foundChar

        let goveeNotify = CBUUID(string: LedPackets.GOVEE_NOTIFY_UUID)
        let lotusNotify = CBUUID(string: LedPackets.LOTUS_NOTIFY_UUID)
        if let notifyChar = allChars.first(where: { $0.uuid == goveeNotify || $0.uuid == lotusNotify }),
           notifyChar.properties.contains(.notify) {
            peripheral.setNotifyValue(true, for: notifyChar)
        } else {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.12) { [weak self] in
                self?.sendNextPacket(peripheral: peripheral)
            }
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didUpdateNotificationStateFor characteristic: CBCharacteristic, error: Error?) {
        guard !jobDone else { return }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.20) { [weak self] in
            self?.sendNextPacket(peripheral: peripheral)
        }
    }

    func peripheral(_ peripheral: CBPeripheral, didUpdateValueFor characteristic: CBCharacteristic, error: Error?) {
        // Consume incoming 2b10 / fff4 notifications cleanly
    }

    func peripheral(_ peripheral: CBPeripheral, didWriteValueFor characteristic: CBCharacteristic, error: Error?) {
        guard !jobDone, let job = currentJob else { return }
        if let err = error as NSError? {
            appendLog(String(format: NSLocalizedString("write_status_fmt", comment: ""), job.device.name, err.code))
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.22) { [weak self] in
            self?.sendNextPacket(peripheral: peripheral)
        }
    }
}
