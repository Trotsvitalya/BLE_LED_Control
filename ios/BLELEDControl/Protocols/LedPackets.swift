import Foundation

struct RgbColor: Equatable { let r: Int; let g: Int; let b: Int }

/// Independent public plaintext framing; no inherited vendor tables or encryption material.
enum LedPackets {
    static let GOVEE_SERVICE_UUID = "00010203-0405-0607-0809-0a0b0c0d1910"
    static let GOVEE_WRITE_UUID = "00010203-0405-0607-0809-0a0b0c0d2b11"
    static let GOVEE_NOTIFY_UUID = "00010203-0405-0607-0809-0a0b0c0d2b10"
    static let FFE0_SERVICE_UUID = "0000ffe0-0000-1000-8000-00805f9b34fb"
    static let FFE1_WRITE_UUID = "0000ffe1-0000-1000-8000-00805f9b34fb"
    static func frame(_ header: Int, _ command: Int, _ payload: [Int] = []) -> Data {
        precondition((0...255).contains(header) && (0...255).contains(command) && payload.count <= 17 && payload.allSatisfy { (0...255).contains($0) })
        var result = [UInt8](repeating: 0, count: 20)
        result[0] = UInt8(header); result[1] = UInt8(command)
        for (index, value) in payload.enumerated() { result[index + 2] = UInt8(value) }
        result[19] = result.prefix(19).reduce(0, ^)
        return Data(result)
    }
    static func power(on: Bool, spec: LedModelSpec) -> Data {
        precondition(["legacy_02", "h60a6"].contains(spec.scheme))
        return frame(0x33, 1, [on ? 1 : 0])
    }
    static func brightness(percent: Int, spec: LedModelSpec) -> Data {
        precondition(["legacy_02", "h60a6"].contains(spec.scheme))
        return frame(0x33, 4, [max(1, min(spec.brightnessMax, Int((Double(max(1, min(100, percent))) * Double(spec.brightnessMax) / 100).rounded())))])
    }
    static func colorFramesForSpec(r: Int, g: Int, b: Int, spec: LedModelSpec) -> [Data] {
        precondition(["legacy_02", "h60a6"].contains(spec.scheme))
        let rgb = [r, g, b].map { max(0, min(255, $0)) }
        let payload = spec.scheme == "legacy_02" ? [2] + rgb + [0] : [0x15, 1] + rgb + [0, 0, 0, 0, 0, 0xFF, 0x7F]
        return [frame(0x33, 5, payload)]
    }
    static func hsvToRgb(h: Double, s: Double, v: Double) -> RgbColor {
        precondition(h.isFinite && s.isFinite && v.isFinite)
        let hue = ((h.truncatingRemainder(dividingBy: 360) + 360).truncatingRemainder(dividingBy: 360)) / 60
        let value = max(0, min(1, v)); let chroma = value * max(0, min(1, s))
        let x = chroma * (1 - abs(hue.truncatingRemainder(dividingBy: 2) - 1)); let m = value - chroma
        let components: [Double]
        switch Int(floor(hue)) {
        case 0: components = [chroma, x, 0]; case 1: components = [x, chroma, 0]
        case 2: components = [0, chroma, x]; case 3: components = [0, x, chroma]
        case 4: components = [x, 0, chroma]; default: components = [chroma, 0, x]
        }
        let rgb = components.map { max(0, min(255, Int((($0 + m) * 255).rounded()))) }
        return RgbColor(r: rgb[0], g: rgb[1], b: rgb[2])
    }
}
