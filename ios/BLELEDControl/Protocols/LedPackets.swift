import Foundation

struct RgbColor: Equatable {
    let r: Int
    let g: Int
    let b: Int
}

struct SceneItem: Identifiable {
    let id: Int
    let title: String
}

enum LedPackets {
    static let GOVEE_SERVICE_UUID = "00010203-0405-0607-0809-0a0b0c0d1910"
    static let GOVEE_WRITE_UUID   = "00010203-0405-0607-0809-0a0b0c0d2b11"
    static let GOVEE_NOTIFY_UUID  = "00010203-0405-0607-0809-0a0b0c0d2b10"

    static let FFE0_SERVICE_UUID   = "0000ffe0-0000-1000-8000-00805f9b34fb"
    static let FFE1_WRITE_UUID     = "0000ffe1-0000-1000-8000-00805f9b34fb"

    static let MOHUAN_SERVICE_UUID = "0000eea0-0000-1000-8000-00805f9b34fb"
    static let MOHUAN_WRITE_UUID   = "0000ee01-0000-1000-8000-00805f9b34fb"

    static let LOTUS_SERVICE_UUID  = "0000fff0-0000-1000-8000-00805f9b34fb"
    static let LOTUS_WRITE_UUID    = "0000fff3-0000-1000-8000-00805f9b34fb"
    static let LOTUS_NOTIFY_UUID   = "0000fff4-0000-1000-8000-00805f9b34fb"
    static let PLAYBULB_WRITE_UUID = "0000fffc-0000-1000-8000-00805f9b34fb"

    static let TRIONES_WRITE_UUIDS = [
        "0000ff01-0000-1000-8000-00805f9b34fb",
        "0000ffd5-0000-1000-8000-00805f9b34fb",
        "0000ffd9-0000-1000-8000-00805f9b34fb",
        "0000ffe9-0000-1000-8000-00805f9b34fb",
        "0000ffe5-0000-1000-8000-00805f9b34fb"
    ]

    static let TRIONES_SCENES: [(String, Int)] = [
        ("7-Color Cross Fade", 0x25),
        ("Red Gradual", 0x26),
        ("Green Gradual", 0x27),
        ("Blue Gradual", 0x28),
        ("Yellow Gradual", 0x29),
        ("Cyan Gradual", 0x2A),
        ("Purple Gradual", 0x2B),
        ("White Gradual", 0x2C),
        ("Red-Green Cross Fade", 0x2D),
        ("Red-Blue Cross Fade", 0x2E),
        ("Green-Blue Cross Fade", 0x2F),
        ("7-Color Strobe", 0x30),
        ("Red Strobe", 0x31),
        ("Green Strobe", 0x32),
        ("Blue Strobe", 0x33),
        ("Yellow Strobe", 0x34),
        ("Cyan Strobe", 0x35),
        ("Purple Strobe", 0x36),
        ("White Strobe", 0x37),
        ("7-Color Jump", 0x38)
    ]

    static let SP110E_SCENES: [(String, Int)] = [
        ("Автоцикл (всі ефекти)", 0xFC),
        ("Веселка", 0x01),
        ("Хвиля веселки", 0x02),
        ("Перелив 7 кольорів", 0x07),
        ("Вогник", 0x0A),
        ("Метеор", 0x14),
        ("Дихання", 0x1E)
    ]

    static let MELK_MODES: [(String, Int)] = [
        ("Magic Forward", 1),
        ("Magic Back", 2),
        ("7-Color Transition Forward", 3),
        ("7-Color Transition Back", 4),
        ("RGB Light & Shade", 5),
        ("Colorful Tail Forward", 23),
        ("Colorful Tail Back", 24),
        ("Colorful Water Forward", 39),
        ("Colorful Water Back", 40),
        ("Colorful Closing", 57),
        ("Colorful Curtain", 58),
        ("Colorful Pursuit", 77),
        ("Fluttering in Colors", 83),
        ("Running in 7 Colors", 103),
        ("White-Blue-White Flow", 147),
        ("Red-White-Red Flow", 155),
        ("Colorful Brush", 181),
        ("Colorful Painting Closing", 187),
        ("RGB Salad Screen", 190),
        ("7-Color Gradient", 199),
        ("Colorful Energy", 212)
    ]

    static let MELK_SCENES: [(String, Int)] = [
        ("Scene: Sunrise", 1),
        ("Scene: Sunset", 2),
        ("Scene: Fireworks", 5),
        ("Scene: Party", 6),
        ("Scene: Starry Sky", 8),
        ("Scene: Disco", 10),
        ("Scene: Rainbow", 11),
        ("Scene: Christmas", 13),
        ("Scene: Ocean", 16),
        ("Scene: Fire", 24),
        ("Scene: Lightning", 25),
        ("Scene: Meteor", 154)
    ]

    static let LOTUS_SCENES: [(String, Int)] = [
        ("7-Color Gradient", 0x8A),
        ("3-Color Gradient", 0x89),
        ("7-Color Jump", 0x88),
        ("3-Color Jump", 0x87),
        ("7-Color Breathe", 0xA2),
        ("7-Color Strobe", 0x95),
        ("3-Color Strobe", 0xA1),
        ("Red Gradient", 0x8B),
        ("Green Gradient", 0x8C),
        ("Blue Gradient", 0x8D),
        ("Yellow Gradient", 0x8E),
        ("Cyan Gradient", 0x8F),
        ("Purple Gradient", 0x90),
        ("White Gradient", 0x91),
        ("Red-Green Gradient", 0x92),
        ("Red-Blue Gradient", 0x93),
        ("Green-Blue Gradient", 0x94),
        ("Red Strobe", 0x96),
        ("Green Strobe", 0x97),
        ("Blue Strobe", 0x98),
        ("Yellow Strobe", 0x99),
        ("Cyan Strobe", 0x9A),
        ("Purple Strobe", 0x9B),
        ("White Strobe", 0x9C),
        ("Sunrise Effect", 0x9D),
        ("Sunset Effect", 0x9E),
        ("Current Color Gradient", 0xAD),
        ("Current Color Strobe", 0x9F),
        ("Random Rhythm", 0xAF),
        ("Working", 0xE1),
        ("Reading", 0xE2),
        ("Cool & Warm Gradient", 0xE3),
        ("Cool & Warm Jump", 0xE4)
    ]

    static let MOHUAN_SCENES: [(String, Int)] = [
        ("Плавний перелив (7 кольорів)", 0x00),
        ("Пульсація (RGB)", 0x01),
        ("Стробоскоп (7 кольорів)", 0x02),
        ("Плавне згасання", 0x03),
        ("Різка веселка", 0x04),
        ("Плавна веселка", 0x05),
        ("Червоний строб", 0x06),
        ("Зелений строб", 0x07),
        ("Синій строб", 0x08)
    ]

    static let LEGACY_SCENES: [(String, Int)] = [
        ("Схід сонця", 0x00),
        ("Захід сонця", 0x01),
        ("Кіно", 0x04),
        ("Романтика", 0x07),
        ("Мерехтіння", 0x08),
        ("Свічка", 0x09),
        ("Сніжинка", 0x0F),
        ("Веселка", 0x11)
    ]

    static func clamp(_ v: Int, _ lo: Int, _ hi: Int) -> Int {
        min(max(v, lo), hi)
    }

    static func buildPacket(cmd: Int, _ payload: Int...) -> Data {
        buildPacketArray(cmd: cmd, payload: payload)
    }

    static func buildPacketArray(cmd: Int, payload: [Int]) -> Data {
        var buf = [UInt8](repeating: 0, count: 20)
        buf[0] = 0x33
        buf[1] = UInt8(cmd & 0xFF)
        for i in payload.indices {
            if 2 + i >= 19 { break }
            buf[2 + i] = UInt8(payload[i] & 0xFF)
        }
        var xor: UInt8 = 0
        for i in 0..<19 {
            xor ^= buf[i]
        }
        buf[19] = xor
        return Data(buf)
    }

    static func power(on: Bool) -> Data {
        buildPacket(cmd: 0x01, on ? 0x01 : 0x00)
    }

    static func power(on: Bool, spec: LedModelSpec) -> Data {
        switch spec.scheme {
        case "mohuan":
            return on
                ? Data([0x69, 0x96, 0x06, 0x01, 0x01])
                : Data([0x69, 0x96, 0x02, 0x01, 0x00])
        case "lotus", "melk":
            return lotusPacket(len: 0x07, cmd: 0x04, b3: on ? 0x01 : 0x00, b4: 0xFF, b5: 0xFF, b6: 0xFF, b7: 0x00)
        case "triones":
            return Data([0xCC, on ? 0x23 : 0x24, 0x33])
        case "sp110e":
            return Data([0x00, 0x00, 0x00, on ? 0xAA : 0xAB])
        case "banlanx":
            return banlanxPacket(cmd: 0x11, len: 0x04, on ? 0x01 : 0x00)
        case "playbulb":
            return on
                ? Data([0xFF, 0x00, 0x00, 0x00])
                : Data([0x00, 0x00, 0x00, 0x00])
        default:
            return power(on: on)
        }
    }

    static func banlanxPacket(cmd: Int, len: Int, _ payload: Int...) -> Data {
        var raw = [UInt8](repeating: 0, count: 3 + payload.count)
        raw[0] = 0xA0
        raw[1] = UInt8(cmd & 0xFF)
        raw[2] = UInt8(len & 0xFF)
        for i in payload.indices {
            raw[3 + i] = UInt8(payload[i] & 0xFF)
        }
        var crc: UInt16 = 0xFFFF
        for b in raw {
            crc ^= UInt16(b)
            for _ in 0..<8 {
                if (crc & 1) != 0 {
                    crc = (crc >> 1) ^ 0xA001
                } else {
                    crc >>= 1
                }
            }
        }
        raw.append(UInt8(crc & 0xFF))
        raw.append(UInt8((crc >> 8) & 0xFF))
        return Data(raw)
    }

    static func supportsSpeed(_ spec: LedModelSpec) -> Bool {
        ["mohuan", "lotus", "melk", "triones", "sp110e", "playbulb"].contains(spec.scheme)
    }

    static func speedForSpec(
        percent: Int,
        spec: LedModelSpec,
        lastMode: Int? = nil,
        lastRgb: RgbColor = RgbColor(r: 255, g: 0, b: 0)
    ) -> Data? {
        let p = clamp(percent, 1, 100)
        switch spec.scheme {
        case "lotus", "melk":
            return lotusPacket(len: 0x04, cmd: 0x02, b3: p, b4: 0xFF, b5: 0xFF, b6: 0xFF, b7: 0x00)
        case "sp110e":
            return Data([UInt8(clamp(p * 255 / 100, 1, 255)), 0x00, 0x00, 0x03])
        case "mohuan":
            return mohuanScene(modeId: lastMode ?? 0x05, speed: clamp(10 - (p * 9 / 100), 1, 10))
        case "triones":
            return trionesScene(modeId: lastMode ?? 0x25, speed: clamp(31 - (p * 30 / 100), 1, 31))
        case "playbulb":
            return Data([
                0x00,
                UInt8(clamp(lastRgb.r, 0, 255)),
                UInt8(clamp(lastRgb.g, 0, 255)),
                UInt8(clamp(lastRgb.b, 0, 255)),
                0x03, 0x00,
                UInt8(clamp(100 - p, 1, 100)),
                0x00
            ])
        default:
            return nil
        }
    }

    static func tvCameraPickerMode() -> Data {
        Data([0x7E, 0x05, 0x31, 0x01, 0x07, 0xFF, 0xFF, 0x01, 0xEF])
    }

    static func tvCameraRequestSync() -> Data {
        Data([0xAA, 0xBB, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0xFF, 0xFF, 0xCC, 0xDD])
    }

    static func tvLedDirection(clockwise: Bool) -> Data {
        Data([0x7E, 0x04, 0xC0, clockwise ? 0x00 : 0x01, 0xFF, 0xFF, 0xFF, 0xFF, 0xEF])
    }

    static func playbulbColor(r: Int, g: Int, b: Int) -> Data {
        Data([0x00, UInt8(clamp(r, 0, 255)), UInt8(clamp(g, 0, 255)), UInt8(clamp(b, 0, 255))])
    }

    static func trionesColor(r: Int, g: Int, b: Int) -> Data {
        Data([0x56, UInt8(clamp(r, 0, 255)), UInt8(clamp(g, 0, 255)), UInt8(clamp(b, 0, 255)), 0x00, 0xF0, 0xAA])
    }

    static func trionesScene(modeId: Int, speed: Int = 0x08) -> Data {
        Data([0xBB, UInt8(clamp(modeId, 0, 255)), UInt8(clamp(speed, 1, 31)), 0x44])
    }

    static func sp110eColor(r: Int, g: Int, b: Int) -> Data {
        Data([UInt8(clamp(r, 0, 255)), UInt8(clamp(g, 0, 255)), UInt8(clamp(b, 0, 255)), 0x1E])
    }

    static func sp110eScene(modeId: Int) -> Data {
        Data([UInt8(clamp(modeId, 1, 255)), 0x00, 0x00, 0x2C])
    }

    static func lotusPacket(
        len: Int,
        cmd: Int,
        b3: Int = 0xFF,
        b4: Int = 0xFF,
        b5: Int = 0xFF,
        b6: Int = 0xFF,
        b7: Int = 0x00
    ) -> Data {
        Data([
            0x7E,
            UInt8(len & 0xFF),
            UInt8(cmd & 0xFF),
            UInt8(b3 & 0xFF),
            UInt8(b4 & 0xFF),
            UInt8(b5 & 0xFF),
            UInt8(b6 & 0xFF),
            UInt8(b7 & 0xFF),
            0xEF
        ])
    }

    static func lotusColor(r: Int, g: Int, b: Int) -> Data {
        lotusPacket(len: 0x07, cmd: 0x05, b3: 0x03, b4: clamp(r, 0, 255), b5: clamp(g, 0, 255), b6: clamp(b, 0, 255), b7: 0x10)
    }

    static func lotusScene(modeId: Int) -> Data {
        lotusPacket(len: 0x07, cmd: 0x03, b3: modeId, b4: 0x03, b5: 0xFF, b6: 0xFF, b7: 0x00)
    }

    static func melkMode(modeId: Int) -> Data {
        lotusPacket(len: 0x07, cmd: 0x03, b3: modeId, b4: 0x06, b5: 0xFF, b6: 0xFF, b7: 0x00)
    }

    static func melkScene(sceneId: Int) -> Data {
        lotusPacket(len: 0x07, cmd: 0x31, b3: sceneId, b4: 0x07, b5: 0xFF, b6: 0xFF, b7: 0x00)
    }

    static func mohuanColor(r: Int, g: Int, b: Int) -> Data {
        Data([0x69, 0x96, 0x05, 0x02, UInt8(clamp(r, 0, 255)), UInt8(clamp(g, 0, 255)), UInt8(clamp(b, 0, 255)), 0x7F])
    }

    static func mohuanScene(modeId: Int, speed: Int = 0x04) -> Data {
        Data([0x69, 0x96, 0x03, 0x03, UInt8(clamp(modeId, 0, 255)), UInt8(clamp(speed, 1, 10))])
    }

    static func brightness(
        percent: Int,
        spec: LedModelSpec,
        lastRgb: RgbColor = RgbColor(r: 255, g: 255, b: 255)
    ) -> Data {
        let p = clamp(percent, 1, 100)
        switch spec.scheme {
        case "banlanx":
            return banlanxPacket(cmd: 0x13, len: 0x04, p)
        case "playbulb":
            let scale = Double(p) / 100.0
            return playbulbColor(r: Int(Double(lastRgb.r) * scale), g: Int(Double(lastRgb.g) * scale), b: Int(Double(lastRgb.b) * scale))
        case "sp110e":
            let bri = clamp(p * 255 / 100, 1, 255)
            return Data([UInt8(bri), 0x00, 0x00, 0x2A])
        case "triones":
            let scale = Double(p) / 100.0
            return trionesColor(r: Int(Double(lastRgb.r) * scale), g: Int(Double(lastRgb.g) * scale), b: Int(Double(lastRgb.b) * scale))
        case "lotus", "melk":
            return lotusPacket(len: 0x04, cmd: 0x01, b3: p, b4: 0xFF, b5: 0xFF, b6: 0xFF, b7: 0x00)
        case "mohuan":
            let scale = Double(p) / 100.0
            return mohuanColor(r: Int(Double(lastRgb.r) * scale), g: Int(Double(lastRgb.g) * scale), b: Int(Double(lastRgb.b) * scale))
        default:
            let raw = spec.brightnessMax <= 100 ? p : (p * spec.brightnessMax / 100)
            return buildPacket(cmd: 0x04, raw)
        }
    }

    static func colorStandard(r: Int, g: Int, b: Int) -> Data {
        buildPacket(cmd: 0x05, 0x02, r, g, b)
    }

    static func colorRgbicMask(r: Int, g: Int, b: Int, mask: Int) -> Data {
        buildPacket(
            cmd: 0x05, 0x15, 0x01,
            r, g, b,
            0x00, 0x00, 0x00, 0x00, 0x00,
            mask & 0xFF,
            (mask >> 8) & 0xFF,
            (mask >> 16) & 0xFF
        )
    }

    static func colorRgbic0b(r: Int, g: Int, b: Int, mask: Int) -> Data {
        buildPacket(
            cmd: 0x05, 0x0B,
            r, g, b,
            mask & 0xFF,
            (mask >> 8) & 0xFF
        )
    }

    static func colorForSpec(r: Int, g: Int, b: Int, spec: LedModelSpec, maskOverride: Int? = nil) -> Data {
        switch spec.scheme {
        case "banlanx":
            return banlanxPacket(cmd: 0x15, len: 0x06, clamp(r, 0, 255), clamp(g, 0, 255), clamp(b, 0, 255))
        case "playbulb":
            return playbulbColor(r: r, g: g, b: b)
        case "sp110e":
            return sp110eColor(r: r, g: g, b: b)
        case "triones":
            return trionesColor(r: r, g: g, b: b)
        case "lotus", "melk":
            return lotusColor(r: r, g: g, b: b)
        case "mohuan":
            return mohuanColor(r: r, g: g, b: b)
        default:
            let segs = spec.segments > 0 ? spec.segments : 10
            let fullMask = segs >= 24 ? 0xFFFFFF : ((1 << segs) - 1)
            let mask = maskOverride ?? fullMask
            switch spec.scheme {
            case "h60a6", "h3010", "h6061":
                return colorRgbicMask(r: r, g: g, b: b, mask: mask)
            case "h61a8":
                return colorRgbic0b(r: r, g: g, b: b, mask: mask)
            default:
                return colorStandard(r: r, g: g, b: b)
            }
        }
    }

    static func rainbowForSpec(_ spec: LedModelSpec) -> [Data] {
        switch spec.scheme {
        case "playbulb":
            return [Data([0x00, 0xFF, 0x00, 0x00, 0x03, 0x00, 0x0A, 0x00])]
        case "sp110e":
            return [sp110eScene(modeId: 0x01)]
        case "triones":
            return [trionesScene(modeId: 0x25, speed: 0x08)]
        case "melk":
            return [melkMode(modeId: 1)]
        case "lotus":
            return [lotusScene(modeId: 0x8A)]
        case "mohuan":
            return [mohuanScene(modeId: 0x05, speed: 0x04)]
        default:
            if spec.segments <= 1 || !["h60a6", "h61a8", "h3010", "h6061"].contains(spec.scheme) {
                return [sceneLegacy(sceneId: 0x11)]
            }
            let n = min(spec.segments, 24)
            var out: [Data] = []
            for idx in 0..<n {
                let rgb = hsvToRgb(h: Double(idx) * 360.0 / Double(n), s: 1.0, v: 1.0)
                let pkt = spec.scheme == "h61a8"
                    ? colorRgbic0b(r: rgb.r, g: rgb.g, b: rgb.b, mask: 1 << idx)
                    : colorRgbicMask(r: rgb.r, g: rgb.g, b: rgb.b, mask: 1 << idx)
                out.append(pkt)
            }
            return out
        }
    }

    static func colorTempForSpec(kelvin: Int, spec: LedModelSpec) -> Data {
        let k = clamp(kelvin, 2000, 9000)
        let ratio = Double(k - 2000) / 7000.0
        let r = 255
        let g = clamp(Int(140.0 + 115.0 * ratio), 0, 255)
        let b = clamp(Int(40.0 + 215.0 * ratio), 0, 255)

        switch spec.scheme {
        case "banlanx":
            return banlanxPacket(cmd: 0x15, len: 0x06, r, g, b)
        case "playbulb":
            return playbulbColor(r: r, g: g, b: b)
        case "sp110e":
            return sp110eColor(r: r, g: g, b: b)
        case "triones":
            return trionesColor(r: r, g: g, b: b)
        case "lotus", "melk":
            return lotusColor(r: r, g: g, b: b)
        case "mohuan":
            return mohuanColor(r: r, g: g, b: b)
        default:
            let kHi = (k >> 8) & 0xFF
            let kLo = k & 0xFF
            let segs = spec.segments > 0 ? spec.segments : 10
            let fullMask = segs >= 24 ? 0xFFFFFF : ((1 << segs) - 1)
            if ["h60a6", "h61a8", "h3010", "h6061"].contains(spec.scheme) {
                return buildPacket(
                    cmd: 0x05, 0x15, 0x01,
                    0xFF, 0xFF, 0xFF,
                    kHi, kLo,
                    0x00, 0x00, 0x00,
                    fullMask & 0xFF,
                    (fullMask >> 8) & 0xFF,
                    (fullMask >> 16) & 0xFF
                )
            } else {
                return colorStandard(r: r, g: g, b: b)
            }
        }
    }

    static func sceneLegacy(sceneId: Int) -> Data {
        buildPacket(cmd: 0x05, 0x04, sceneId)
    }

    static func goveeVideoMode(game: Bool = false, part: Bool = false) -> Data {
        buildPacket(cmd: 0x05, 0x00, game ? 0x01 : 0x00, part ? 0x01 : 0x00)
    }

    static func goveeMusicClassic(mode: Int = 0x01) -> Data {
        buildPacket(cmd: 0x05, 0x01, mode)
    }

    static func goveeMusicMic(mode: Int = 0x01, sens: Int = 0x50) -> Data {
        buildPacket(cmd: 0x05, 0x05, mode, sens)
    }

    static func goveeMusicNew(mode: Int = 0x01, sens: Int = 0x50) -> Data {
        buildPacket(cmd: 0x05, 0x13, mode, sens)
    }

    static func hsvToRgb(h: Double, s: Double, v: Double) -> RgbColor {
        let hue = ((h.truncatingRemainder(dividingBy: 360)) + 360).truncatingRemainder(dividingBy: 360)
        let sat = min(max(s, 0), 1)
        let val = min(max(v, 0), 1)
        let c = val * sat
        let x = c * (1 - abs((hue / 60.0).truncatingRemainder(dividingBy: 2) - 1))
        let m = val - c
        let (rp, gp, bp): (Double, Double, Double)
        switch hue {
        case 0..<60: (rp, gp, bp) = (c, x, 0)
        case 60..<120: (rp, gp, bp) = (x, c, 0)
        case 120..<180: (rp, gp, bp) = (0, c, x)
        case 180..<240: (rp, gp, bp) = (0, x, c)
        case 240..<300: (rp, gp, bp) = (x, 0, c)
        default: (rp, gp, bp) = (c, 0, x)
        }
        return RgbColor(
            r: clamp(Int(round((rp + m) * 255)), 0, 255),
            g: clamp(Int(round((gp + m) * 255)), 0, 255),
            b: clamp(Int(round((bp + m) * 255)), 0, 255)
        )
    }

    static func rgbToHsv(r: Int, g: Int, b: Int) -> (h: Double, s: Double, v: Double) {
        let rf = Double(clamp(r, 0, 255)) / 255.0
        let gf = Double(clamp(g, 0, 255)) / 255.0
        let bf = Double(clamp(b, 0, 255)) / 255.0
        let maxC = max(rf, gf, bf)
        let minC = min(rf, gf, bf)
        let delta = maxC - minC

        var h: Double = 0
        if delta > 0 {
            if maxC == rf {
                h = 60.0 * (((gf - bf) / delta).truncatingRemainder(dividingBy: 6))
            } else if maxC == gf {
                h = 60.0 * (((bf - rf) / delta) + 2.0)
            } else {
                h = 60.0 * (((rf - gf) / delta) + 4.0)
            }
            if h < 0 { h += 360 }
        }
        let s = maxC == 0 ? 0 : (delta / maxC)
        return (h, s, maxC)
    }
}
