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
    static let GOVEE_SERVICE_UUID    = "00010203-0405-0607-0809-0a0b0c0d1910"
    static let GOVEE_WRITE_UUID      = "00010203-0405-0607-0809-0a0b0c0d2b11"
    static let GOVEE_NOTIFY_UUID     = "00010203-0405-0607-0809-0a0b0c0d2b10"

    static let FFE0_SERVICE_UUID     = "0000ffe0-0000-1000-8000-00805f9b34fb"
    static let E0FF_SERVICE_UUID     = "0000e0ff-0000-1000-8000-00805f9b34fb"
    static let FFE1_WRITE_UUID       = "0000ffe1-0000-1000-8000-00805f9b34fb"

    static let MOHUAN_SERVICE_UUID   = "0000eea0-0000-1000-8000-00805f9b34fb"
    static let MOHUAN_WRITE_UUID     = "0000ee01-0000-1000-8000-00805f9b34fb"

    static let LOTUS_SERVICE_UUID    = "0000fff0-0000-1000-8000-00805f9b34fb"
    static let LOTUS_WRITE_UUID      = "0000fff3-0000-1000-8000-00805f9b34fb"
    static let LOTUS_NOTIFY_UUID     = "0000fff4-0000-1000-8000-00805f9b34fb"

    static let PLAYBULB_SERVICE_UUID = "0000ff02-0000-1000-8000-00805f9b34fb"
    static let PLAYBULB_WRITE_UUID   = "0000fffc-0000-1000-8000-00805f9b34fb"
    static let PLAYBULB_EFFECT_UUID  = "0000fffb-0000-1000-8000-00805f9b34fb"

    static let TRIONES_SERVICE_UUIDS = [
        "0000ffd5-0000-1000-8000-00805f9b34fb",
        "0000ffe5-0000-1000-8000-00805f9b34fb"
    ]

    static let TRIONES_WRITE_UUIDS = [
        "0000ffd9-0000-1000-8000-00805f9b34fb",
        "0000ffe9-0000-1000-8000-00805f9b34fb",
        "0000ff01-0000-1000-8000-00805f9b34fb",
        "0000ffd5-0000-1000-8000-00805f9b34fb",
        "0000ffe5-0000-1000-8000-00805f9b34fb"
    ]

    private static let kelvinTints: [Int] = [
        0xFF8D0B, 0xFF921D, 0xFF9829, 0xFF9D33, 0xFFA23C, 0xFFA645, 0xFFAA4D, 0xFFAE54,
        0xFFB25B, 0xFFB662, 0xFFB969, 0xFFBD6F, 0xFFC076, 0xFFC37C, 0xFFC682, 0xFFC987,
        0xFFCB8D, 0xFFCE92, 0xFFD097, 0xFFD39C, 0xFFD5A1, 0xFFD7A6, 0xFFD9AB, 0xFFDBAF,
        0xFFDDB4, 0xFFDFB8, 0xFFE1BC, 0xFFE2C0, 0xFFE4C4, 0xFFE5C8, 0xFFE7CC, 0xFFE8D0,
        0xFFEAD3, 0xFFEBD7, 0xFFEDDA, 0xFFEEDE, 0xFFEFE1, 0xFFF0E4, 0xFFF1E7, 0xFFF3EA,
        0xFFF4ED, 0xFFF5F0, 0xFFF6F3, 0xFFF7F7, 0xFFF8F8, 0xFFF9FB, 0xFFF9FD, 0xFEFAFF,
        0xFCF8FF, 0xFAF7FF, 0xF7F5FF, 0xF5F4FF, 0xF3F3FF, 0xF1F1FF, 0xEFF0FF, 0xEEEFFF,
        0xECEEFF, 0xEAEDFF, 0xE9ECFF, 0xE7EAFF, 0xE5E9FF, 0xE4E9FF, 0xE3E8FF, 0xE1E7FF,
        0xE0E6FF, 0xDFE5FF, 0xDDE4FF, 0xDCE3FF, 0xDBE2FF, 0xDAE2FF, 0xD9E1FF
    ]

    static func tintForKelvin(_ kelvin: Int) -> RgbColor {
        let snapped = clamp(((clamp(kelvin, 2000, 9000) + 50) / 100) * 100, 2000, 9000)
        let rgb = kelvinTints[(snapped - 2000) / 100]
        return RgbColor(r: (rgb >> 16) & 0xFF, g: (rgb >> 8) & 0xFF, b: rgb & 0xFF)
    }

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
        ("Auto-Cycle (All Effects)", -1),
        ("Rainbow", 0x01),
        ("Rainbow Wave", 0x02),
        ("7-Color Flow", 0x07),
        ("Chasing", 0x0A),
        ("Meteor", 0x14),
        ("Breathing", 0x1E),
        ("Comet Trail", 0x32),
        ("Starlight", 0x4B),
        ("Aurora", 0x64)
    ]

    static let BANLANX_SCENES: [(String, Int)] = [
        ("Rainbow", 0x01),
        ("Rainbow Meteor", 0x02),
        ("Rainbow Stars", 0x03),
        ("Rainbow Spin", 0x04),
        ("Fire Red-Yellow", 0x05),
        ("Fire Green-Yellow", 0x07),
        ("Fire Blue-Purple", 0x09),
        ("Comet Red", 0x0B),
        ("Comet Green", 0x0C),
        ("Comet Blue", 0x0D),
        ("Meteor Red", 0x12),
        ("Wave Red", 0x2E),
        ("Music / Sound Reactive", 0xC9)
    ]

    static let PLAYBULB_SCENES: [(String, Int)] = [
        ("Rainbow Fade", 0x03),
        ("Rainbow Jump", 0x02),
        ("Candle Flicker", 0x04),
        ("Color Pulse", 0x01),
        ("Color Flash", 0x00)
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
        ("Color Loop", 0x00),
        ("Red Fade", 0x01),
        ("Green Fade", 0x02),
        ("Blue Fade", 0x03),
        ("Yellow Fade", 0x04),
        ("Cyan Fade", 0x05),
        ("Magenta Fade", 0x06),
        ("White Fade", 0x07),
        ("Red-Green Cross Fade", 0x08),
        ("Red-Blue Cross Fade", 0x09),
        ("Green-Blue Cross Fade", 0x0A),
        ("Rainbow Fade", 0x0B),
        ("7-Color Strobe", 0x0C),
        ("Red Strobe", 0x0D),
        ("Green Strobe", 0x0E),
        ("Blue Strobe", 0x0F),
        ("Yellow Strobe", 0x10),
        ("Cyan Strobe", 0x11),
        ("Magenta Strobe", 0x12),
        ("White Strobe", 0x13),
        ("7-Color Jump", 0x14),
        ("RGB Jump", 0x15)
    ]

    static let LEGACY_SCENES: [(String, Int)] = [
        ("Sunrise", 0x00),
        ("Sunset", 0x01),
        ("Movie", 0x04),
        ("Romantic", 0x07),
        ("Twinkle", 0x08),
        ("Candlelight", 0x09),
        ("Snowflake", 0x0F),
        ("Rainbow", 0x11)
    ]

    static func clamp(_ v: Int, _ lo: Int, _ hi: Int) -> Int {
        min(max(v, lo), hi)
    }

    static func buildFrame(header: Int, cmd: Int, _ payload: Int...) -> Data {
        var buf = [UInt8](repeating: 0, count: 20)
        buf[0] = UInt8(header & 0xFF)
        buf[1] = UInt8(cmd & 0xFF)
        for i in payload.indices {
            if 2 + i >= 19 { break }
            buf[2 + i] = UInt8(payload[i] & 0xFF)
        }
        var xor: UInt8 = 0
        for i in 0..<19 { xor ^= buf[i] }
        buf[19] = xor
        return Data(buf)
    }

    static func buildPacket(cmd: Int, _ payload: Int...) -> Data {
        var buf = [UInt8](repeating: 0, count: 20)
        buf[0] = 0x33
        buf[1] = UInt8(cmd & 0xFF)
        for i in payload.indices {
            if 2 + i >= 19 { break }
            buf[2 + i] = UInt8(payload[i] & 0xFF)
        }
        var xor: UInt8 = 0
        for i in 0..<19 { xor ^= buf[i] }
        buf[19] = xor
        return Data(buf)
    }

    static func power(on: Bool) -> Data {
        buildPacket(cmd: 0x01, on ? 0x01 : 0x00)
    }

    static func power(on: Bool, spec: LedModelSpec) -> Data {
        switch spec.scheme {
        case "mohuan":
            return Data([0x69, 0x96, 0x02, 0x01, on ? 0x01 : 0x00])
        case "mohuan_m":
            return on
                ? Data([0x69, 0x96, 0x06, 0x01, 0x01])
                : Data([0x69, 0x96, 0x02, 0x01, 0x00])
        case "lotus", "lotus_wct", "melk":
            return on
                ? lotusPacket(len: 0x07, cmd: 0x04, b3: 0xFF, b4: 0x00, b5: 0x01, b6: 0x02, b7: 0x01)
                : lotusPacket(len: 0x07, cmd: 0x04, b3: 0x00, b4: 0x00, b5: 0x00, b6: 0x02, b7: 0x01)
        case "triones":
            return Data([0xCC, on ? 0x23 : 0x24, 0x33])
        case "sp110e":
            return Data([0x00, 0x00, 0x00, on ? 0xAA : 0xAB])
        case "banlanx":
            return Data([0xA0, 0x62, 0x01, on ? 0x01 : 0x00])
        case "banlanx601":
            return Data([0xAA, 0x22, 0x02, 0x01, on ? 0x01 : 0x00])
        case "banlanx60x":
            return Data([0x88, 0x82, 0x02, 0xFF, on ? 0x01 : 0x00])
        case "banlanx630":
            return banlanx630Packet(cmd: 0x50, on ? 0x01 : 0x00)
        case "playbulb":
            return on ? Data([0xFF, 0x00, 0x00, 0x00]) : Data([0x00, 0x00, 0x00, 0x00])
        default:
            switch spec.powerMode {
            case "relay_outlet0": return buildPacket(cmd: 0x01, on ? 0x11 : 0x10)
            case "relay_all": return buildPacket(cmd: 0x01, on ? 0xFF : 0xF0)
            case "total_switch": return buildPacket(cmd: 0x02, on ? 0x01 : 0x00)
            case "light_switch": return buildPacket(cmd: 0x30, on ? 0x01 : 0x00)
            default: return power(on: on)
            }
        }
    }

    static func banlanx630Packet(cmd: Int, _ payload: Int...) -> Data {
        var out = [UInt8](repeating: 0, count: 6 + payload.count)
        out[0] = 0x53
        out[1] = UInt8(cmd & 0xFF)
        out[2] = 0x00
        out[3] = 0x01
        out[4] = 0x00
        out[5] = UInt8(payload.count & 0xFF)
        for i in payload.indices { out[6 + i] = UInt8(payload[i] & 0xFF) }
        return Data(out)
    }

    static func banlanxScene(effectId: Int, spec: LedModelSpec) -> Data {
        let fx = UInt8(clamp(effectId, 0, 255))
        switch spec.scheme {
        case "banlanx601": return Data([0xAA, 0x23, 0x02, 0x01, fx])
        case "banlanx60x": return Data([0x88, 0x83, 0x02, 0xFF, fx])
        case "banlanx630": return banlanx630Packet(cmd: 0x53, Int(fx))
        default: return Data([0xA0, 0x63, 0x01, fx])
        }
    }

    static func supportsSpeed(_ spec: LedModelSpec) -> Bool {
        [
            "mohuan", "mohuan_m", "lotus", "lotus_wct", "melk",
            "triones", "sp110e", "playbulb", "banlanx", "banlanx601", "banlanx60x"
        ].contains(spec.scheme)
    }

    static func speedForSpec(
        percent: Int,
        spec: LedModelSpec,
        lastMode: Int? = nil,
        lastRgb: RgbColor = RgbColor(r: 255, g: 0, b: 0)
    ) -> Data? {
        let p = clamp(percent, 1, 100)
        switch spec.scheme {
        case "lotus", "lotus_wct", "melk":
            return lotusPacket(len: 0x07, cmd: 0x02, b3: p, b4: 0xFF, b5: 0xFF, b6: 0xFF, b7: 0x00)
        case "sp110e":
            return Data([UInt8(clamp(p * 255 / 100, 1, 255)), 0x00, 0x00, 0x03])
        case "mohuan", "mohuan_m":
            return mohuanScene(modeId: lastMode ?? 0x0B, speed: clamp(10 - (p * 9 / 100), 1, 10))
        case "triones":
            return trionesScene(modeId: lastMode ?? 0x25, speed: clamp(31 - (p * 30 / 100), 1, 31))
        case "banlanx":
            return Data([0xA0, 0x67, 0x01, UInt8(clamp((p * 9 / 100) + 1, 1, 10))])
        case "banlanx601":
            return Data([0xAA, 0x26, 0x02, 0x01, UInt8(clamp((p * 9 / 100) + 1, 1, 10))])
        case "banlanx60x":
            return Data([0x88, 0x86, 0x02, 0xFF, UInt8(clamp((p * 9 / 100) + 1, 1, 10))])
        case "playbulb":
            return playbulbEffect(
                r: lastRgb.r,
                g: lastRgb.g,
                b: lastRgb.b,
                effect: lastMode ?? 0x03,
                speed: clamp(100 - p, 1, 100)
            )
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

    static func playbulbColor(r: Int, g: Int, b: Int, w: Int = 0) -> Data {
        Data([UInt8(clamp(w, 0, 255)), UInt8(clamp(r, 0, 255)), UInt8(clamp(g, 0, 255)), UInt8(clamp(b, 0, 255))])
    }

    static func playbulbEffect(r: Int, g: Int, b: Int, effect: Int = 0x03, speed: Int = 0x0A) -> Data {
        Data([
            0x00,
            UInt8(clamp(r, 0, 255)),
            UInt8(clamp(g, 0, 255)),
            UInt8(clamp(b, 0, 255)),
            UInt8(clamp(effect, 0, 4)),
            0x00,
            UInt8(clamp(speed, 1, 255)),
            0x00
        ])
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

    static func sp110eAutoMode() -> Data {
        Data([0x00, 0x00, 0x00, 0x06])
    }

    static func sp110eScene(modeId: Int) -> Data {
        modeId < 0 ? sp110eAutoMode() : Data([UInt8(clamp(modeId, 1, 120)), 0x00, 0x00, 0x2C])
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

    static func lotusWarmCold(warm: Int, cold: Int) -> Data {
        lotusPacket(len: 0x07, cmd: 0x05, b3: 0x02, b4: clamp(warm, 0, 100), b5: clamp(cold, 0, 100), b6: 0x02, b7: 0x01)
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

    // Verified 7-byte BJ_LED / MohuanLED RGB command: 69 96 05 02 R G B
    static func mohuanColor(r: Int, g: Int, b: Int) -> Data {
        Data([0x69, 0x96, 0x05, 0x02, UInt8(clamp(r, 0, 255)), UInt8(clamp(g, 0, 255)), UInt8(clamp(b, 0, 255))])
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
        let bri255 = UInt8(clamp(p * 255 / 100, 1, 255))
        switch spec.scheme {
        case "banlanx":
            return Data([0xA0, 0x66, 0x01, bri255])
        case "banlanx601":
            return Data([0xAA, 0x25, 0x02, 0x01, bri255])
        case "banlanx60x":
            return Data([0x88, 0x85, 0x02, 0xFF, bri255])
        case "banlanx630":
            return banlanx630Packet(cmd: 0x51, 0x00, Int(bri255))
        case "playbulb":
            let scale = Double(p) / 100.0
            return playbulbColor(r: Int(Double(lastRgb.r) * scale), g: Int(Double(lastRgb.g) * scale), b: Int(Double(lastRgb.b) * scale))
        case "sp110e":
            return Data([bri255, 0x00, 0x00, 0x2A])
        case "triones":
            let scale = Double(p) / 100.0
            return trionesColor(r: Int(Double(lastRgb.r) * scale), g: Int(Double(lastRgb.g) * scale), b: Int(Double(lastRgb.b) * scale))
        case "lotus", "lotus_wct", "melk":
            return lotusPacket(len: 0x04, cmd: 0x01, b3: p, b4: 0xFF, b5: 0xFF, b6: 0xFF, b7: 0x00)
        case "mohuan", "mohuan_m":
            let scale = Double(p) / 100.0
            return mohuanColor(r: Int(Double(lastRgb.r) * scale), g: Int(Double(lastRgb.g) * scale), b: Int(Double(lastRgb.b) * scale))
        default:
            let raw: Int
            if spec.brightnessMin == 1 && spec.brightnessMax <= 100 {
                raw = p
            } else if spec.brightnessMin > 1 {
                let step = Float((spec.brightnessMax - spec.brightnessMin) + 3) / 100.0
                raw = clamp(Int(Float(spec.brightnessMin) + Float(p - 1) * step), spec.brightnessMin, spec.brightnessMax)
            } else {
                raw = clamp(p * spec.brightnessMax / 100, 1, spec.brightnessMax)
            }
            return buildPacket(cmd: 0x04, raw)
        }
    }

    static func colorStandard(r: Int, g: Int, b: Int) -> Data {
        buildPacket(cmd: 0x05, 0x02, r, g, b)
    }

    static func colorBulb0d(r: Int, g: Int, b: Int) -> Data {
        buildPacket(cmd: 0x05, 0x0D, r, g, b)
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

    static func colorH6061Mask(r: Int, g: Int, b: Int, mask: UInt64) -> Data {
        buildPacket(
            cmd: 0x05, 0x15, 0x01,
            r, g, b,
            0x00, 0x00,
            Int(mask & 0xFF),
            Int((mask >> 8) & 0xFF),
            Int((mask >> 16) & 0xFF),
            Int((mask >> 24) & 0xFF)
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

    static func colorH3010Frames(r: Int, g: Int, b: Int, mask: Int) -> [Data] {
        [
            buildFrame(
                header: 0xA3, cmd: 0x00, 0x01, 0x02, 0x6E, 0x01,
                r, g, b,
                0x00, 0x00, 0x00, 0x00, 0x00,
                mask & 0xFF,
                (mask >> 8) & 0xFF,
                (mask >> 16) & 0xFF
            ),
            buildFrame(header: 0xA3, cmd: 0xFF),
            buildPacket(cmd: 0x05, 0x15, 0x00)
        ]
    }

    static func segmentWidth(_ scheme: String) -> Int {
        switch scheme {
        case "h61a8": return 16
        case "h60a6", "h3010": return 24
        case "h6061": return 32
        default: return 0
        }
    }

    static func addressable(_ spec: LedModelSpec) -> Bool {
        spec.segments > 0 && spec.segments <= segmentWidth(spec.scheme)
    }

    static func colorFramesForSpec(r: Int, g: Int, b: Int, spec: LedModelSpec, maskOverride: Int? = nil) -> [Data] {
        if let mask = maskOverride {
            guard addressable(spec), mask > 0, mask < (1 << spec.segments) else { return [] }
        }
        let rc = clamp(r, 0, 255)
        let gc = clamp(g, 0, 255)
        let bc = clamp(b, 0, 255)
        switch spec.scheme {
        case "banlanx":
            return [Data([0xA0, 0x69, 0x04, UInt8(rc), UInt8(gc), UInt8(bc), 0xFF])]
        case "banlanx601":
            return [Data([0xAA, 0x29, 0x05, 0x01, UInt8(rc), UInt8(gc), UInt8(bc), 0xFF])]
        case "banlanx60x":
            return [Data([0x88, 0x89, 0x05, 0xFF, UInt8(rc), UInt8(gc), UInt8(bc), 0xFF])]
        case "banlanx630":
            return [banlanx630Packet(cmd: 0x52, rc, gc, bc, 0xFF)]
        case "playbulb":
            return [playbulbColor(r: rc, g: gc, b: bc)]
        case "sp110e":
            return [sp110eColor(r: rc, g: gc, b: bc)]
        case "triones":
            return [trionesColor(r: rc, g: gc, b: bc)]
        case "lotus", "lotus_wct", "melk":
            return [lotusColor(r: rc, g: gc, b: bc)]
        case "mohuan", "mohuan_m":
            return [mohuanColor(r: rc, g: gc, b: bc)]
        case "h6006", "h6188":
            return [colorBulb0d(r: rc, g: gc, b: bc)]
        case "kelvin_v9":
            let approxK = ((clamp(5500 + (bc - rc) * 14, 2000, 9000) + 50) / 100) * 100
            return colorTempFramesForSpec(kelvin: approxK, spec: spec)
        case "h6061":
            let segs = spec.segments > 0 ? min(spec.segments, 32) : 20
            let fullMask: UInt64 = segs >= 32 ? 0xFFFFFFFF : ((1 << UInt64(segs)) - 1)
            let mask = maskOverride.map { UInt64($0) } ?? fullMask
            return [colorH6061Mask(r: rc, g: gc, b: bc, mask: mask)]
        case "h3010":
            let segs = spec.segments > 0 ? spec.segments : 15
            let fullMask = segs >= 24 ? 0xFFFFFF : ((1 << segs) - 1)
            return colorH3010Frames(r: rc, g: gc, b: bc, mask: maskOverride ?? fullMask)
        case "h60a6":
            let segs = spec.segments > 0 ? spec.segments : 10
            let fullMask = segs >= 24 ? 0xFFFFFF : ((1 << segs) - 1)
            return [colorRgbicMask(r: rc, g: gc, b: bc, mask: maskOverride ?? fullMask)]
        case "h61a8":
            let segs = spec.segments > 0 ? spec.segments : 15
            let fullMask = segs >= 16 ? 0xFFFF : ((1 << segs) - 1)
            return [colorRgbic0b(r: rc, g: gc, b: bc, mask: maskOverride ?? fullMask)]
        default:
            return [colorStandard(r: rc, g: gc, b: bc)]
        }
    }

    static func colorForSpec(r: Int, g: Int, b: Int, spec: LedModelSpec, maskOverride: Int? = nil) -> Data {
        colorFramesForSpec(r: r, g: g, b: b, spec: spec, maskOverride: maskOverride).first ?? Data()
    }

    static func rainbowForSpec(_ spec: LedModelSpec) -> [Data] {
        switch spec.scheme {
        case "playbulb":
            return [playbulbEffect(r: 255, g: 0, b: 0, effect: 0x03, speed: 0x0A)]
        case "sp110e":
            return [sp110eScene(modeId: 0x01)]
        case "triones":
            return [trionesScene(modeId: 0x25, speed: 0x08)]
        case "banlanx", "banlanx601", "banlanx60x", "banlanx630":
            return [banlanxScene(effectId: 0x01, spec: spec)]
        case "melk":
            return [melkMode(modeId: 1)]
        case "lotus", "lotus_wct":
            return [lotusScene(modeId: 0x8A)]
        case "mohuan", "mohuan_m":
            return [mohuanScene(modeId: 0x0B, speed: 0x04)]
        case "kelvin_v9":
            return colorTempFramesForSpec(kelvin: 3000, spec: spec)
        default:
            if spec.segments <= 1 || !["h60a6", "h61a8", "h3010", "h6061"].contains(spec.scheme) {
                return [sceneLegacy(sceneId: 0x11)]
            }
            guard addressable(spec) else { return [] }
            let n = spec.segments
            var out: [Data] = []
            for idx in 0..<n {
                let rgb = hsvToRgb(h: Double(idx) * 360.0 / Double(n), s: 1.0, v: 1.0)
                out.append(contentsOf: colorFramesForSpec(r: rgb.r, g: rgb.g, b: rgb.b, spec: spec, maskOverride: 1 << idx))
            }
            return out
        }
    }

    static func colorTempFramesForSpec(kelvin: Int, spec: LedModelSpec) -> [Data] {
        let k = clamp(((clamp(kelvin, 2000, 9000) + 50) / 100) * 100, 2000, 9000)
        let tint = tintForKelvin(k)
        let kHi = (k >> 8) & 0xFF
        let kLo = k & 0xFF

        switch spec.scheme {
        case "lotus_wct":
            let cold = clamp((k - 2000) * 100 / 7000, 0, 100)
            let warm = 100 - cold
            return [lotusWarmCold(warm: warm, cold: cold)]
        case "banlanx", "banlanx601", "banlanx60x", "banlanx630",
             "playbulb", "sp110e", "triones", "lotus", "melk", "mohuan", "mohuan_m":
            return colorFramesForSpec(r: tint.r, g: tint.g, b: tint.b, spec: spec)
        case "h60a6":
            let segs = spec.segments > 0 ? spec.segments : 10
            let fullMask = segs >= 24 ? 0xFFFFFF : ((1 << segs) - 1)
            return [buildPacket(
                cmd: 0x05, 0x15, 0x01,
                0xFF, 0xFF, 0xFF,
                kHi, kLo,
                tint.r, tint.g, tint.b,
                fullMask & 0xFF,
                (fullMask >> 8) & 0xFF,
                (fullMask >> 16) & 0xFF
            )]
        case "h6061":
            let segs = spec.segments > 0 ? min(spec.segments, 32) : 20
            let fullMask: UInt64 = segs >= 32 ? 0xFFFFFFFF : ((1 << UInt64(segs)) - 1)
            return [buildPacket(
                cmd: 0x05, 0x15, 0x01,
                tint.r, tint.g, tint.b,
                kHi, kLo,
                Int(fullMask & 0xFF),
                Int((fullMask >> 8) & 0xFF),
                Int((fullMask >> 16) & 0xFF),
                Int((fullMask >> 24) & 0xFF)
            )]
        case "h3010":
            let segs = spec.segments > 0 ? spec.segments : 15
            let fullMask = segs >= 24 ? 0xFFFFFF : ((1 << segs) - 1)
            return [
                buildFrame(
                    header: 0xA3, cmd: 0x00, 0x01, 0x02, 0x6E, 0x01,
                    0xFF, 0xFF, 0xFF,
                    kHi, kLo,
                    tint.r, tint.g, tint.b,
                    fullMask & 0xFF,
                    (fullMask >> 8) & 0xFF,
                    (fullMask >> 16) & 0xFF
                ),
                buildFrame(header: 0xA3, cmd: 0xFF),
                buildPacket(cmd: 0x05, 0x15, 0x00)
            ]
        case "h6006":
            return [buildPacket(cmd: 0x05, 0x0D, tint.r, tint.g, tint.b, kHi, kLo, tint.r, tint.g, tint.b)]
        case "h6188":
            return [buildPacket(cmd: 0x05, 0x0D, 0xFF, 0xFF, 0xFF, kHi, kLo, tint.r, tint.g, tint.b)]
        case "kelvin_v9":
            return [buildPacket(cmd: 0x05, 0x15, 0x04, kHi, kLo)]
        case "h61a8":
            return colorFramesForSpec(r: tint.r, g: tint.g, b: tint.b, spec: spec)
        default:
            return [buildPacket(cmd: 0x05, 0x02, 0xFF, 0xFF, 0xFF, 0x01, tint.r, tint.g, tint.b)]
        }
    }

    static func colorTempForSpec(kelvin: Int, spec: LedModelSpec) -> Data {
        colorTempFramesForSpec(kelvin: kelvin, spec: spec).first!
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
