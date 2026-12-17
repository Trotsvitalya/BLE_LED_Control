import Foundation

struct LightObservation {
    var power: Bool?
    var brightness: Int?
    var rgb: RgbColor?
    var mode: Int?
    var firmware: String?
    var observedAt: Date
}

/// The plaintext H6159 layout is model-specific. Other formats are not inferred.
struct StateReadback {
    private var powerEvidence = false
    private var snapshot = LightObservation(observedAt: .distantPast)
    static func supports(_ model: String?) -> Bool { model == "H6159" }
    static let queries = [LedPackets.buildFrame(header: 0xAA, cmd: 1),
                          LedPackets.buildFrame(header: 0xAA, cmd: 4),
                          LedPackets.buildFrame(header: 0xAA, cmd: 5, 1),
                          LedPackets.buildFrame(header: 0xAA, cmd: 6)]

    mutating func accept(_ data: Data, at date: Date = Date()) -> LightObservation? {
        let bytes = [UInt8](data)
        guard bytes.count == 20, bytes[0] == 0xAA, bytes.reduce(0, { $0 ^ $1 }) == 0 else { return nil }
        if Self.queries.contains(data), !(bytes[1] == 1 && powerEvidence) { return nil }
        switch bytes[1] {
        case 1:
            guard bytes[2] == 1 || (bytes[2] == 0 && powerEvidence) else { return nil }
            if bytes[2] == 1 { powerEvidence = true }
            snapshot.power = bytes[2] == 1
        case 4:
            guard bytes[2] > 0 else { return nil }
            snapshot.brightness = Int(bytes[2])
        case 5:
            guard bytes[2] != 2 || bytes[6] <= 1 else { return nil }
            snapshot.mode = Int(bytes[2])
            snapshot.rgb = bytes[2] == 2 && bytes[6] == 0
                ? RgbColor(r: Int(bytes[3]), g: Int(bytes[4]), b: Int(bytes[5])) : nil
        case 6:
            let version = bytes[2..<19].prefix(while: { $0 != 0 })
            guard !version.isEmpty, version.allSatisfy({ (32...126).contains($0) }) else { return nil }
            snapshot.firmware = String(bytes: version, encoding: .ascii)
        default: return nil
        }
        snapshot.observedAt = date
        return snapshot
    }
}
