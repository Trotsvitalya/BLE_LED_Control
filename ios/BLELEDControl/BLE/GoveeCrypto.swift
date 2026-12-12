import Foundation
import CommonCrypto

/// Govee BLE frame encryption (port of govee_ble_local crypto.py / com.govee.encryp.ble.Safe).
/// AES-ECB (no padding) on whole 16-byte blocks + RC4 on the trailing remainder.
/// Handshake: enc_psk(e7 01 ...) -> device returns session key; enc_psk(e7 02 ...) -> ack.
enum GoveeCrypto {
    static let PSK: [UInt8] = Array("MakingLifeSmarte".utf8)
    static let BGC_INFO_UUID = "00010203-0405-0607-0809-0a0b0c0d2b12"

    private static func aesBlock(_ key: [UInt8], _ block: [UInt8], encrypt: Bool) -> [UInt8] {
        var out = [UInt8](repeating: 0, count: 16 + kCCBlockSizeAES128)
        var moved = 0
        let status = CCCrypt(
            CCOperation(encrypt ? kCCEncrypt : kCCDecrypt),
            CCAlgorithm(kCCAlgorithmAES),
            CCOptions(kCCOptionECBMode),
            key, key.count,
            nil,
            block, block.count,
            &out, out.count,
            &moved
        )
        guard status == kCCSuccess else { return block }
        return Array(out.prefix(16))
    }

    private static func rc4(_ key: [UInt8], _ data: [UInt8]) -> [UInt8] {
        var s = [Int](0..<256)
        var j = 0
        for i in 0..<256 {
            j = (j + s[i] + Int(key[i % key.count])) & 0xFF
            s.swapAt(i, j)
        }
        var out = [UInt8](repeating: 0, count: data.count)
        var i = 0
        j = 0
        for k in 0..<data.count {
            i = (i + 1) & 0xFF
            j = (j + s[i]) & 0xFF
            s.swapAt(i, j)
            out[k] = data[k] ^ UInt8(s[(s[i] + s[j]) & 0xFF])
        }
        return out
    }

    private static func transform(_ data: [UInt8], _ key: [UInt8], encrypt: Bool) -> [UInt8] {
        let blocks = data.count / 16
        var out: [UInt8] = []
        for b in 0..<blocks {
            out += aesBlock(key, Array(data[(b * 16)..<(b * 16 + 16)]), encrypt: encrypt)
        }
        if data.count % 16 > 0 {
            out += rc4(key, Array(data[(blocks * 16)...]))
        }
        return out
    }

    static func encrypt(_ plain: Data, key: [UInt8]) -> Data {
        Data(transform([UInt8](plain), key, encrypt: true))
    }

    static func decrypt(_ cipher: Data, key: [UInt8]) -> [UInt8] {
        transform([UInt8](cipher), key, encrypt: false)
    }

    private static func handshakePlain(step: UInt8) -> Data {
        var f = [UInt8](repeating: 0, count: 20)
        f[0] = 0xE7
        f[1] = step
        for i in 2..<19 { f[i] = UInt8.random(in: 0...255) }
        var x: UInt8 = 0
        for i in 0..<19 { x ^= f[i] }
        f[19] = x
        return Data(f)
    }

    static func handshakeStep1() -> Data { encrypt(handshakePlain(step: 0x01), key: PSK) }
    static func handshakeStep2() -> Data { encrypt(handshakePlain(step: 0x02), key: PSK) }

    static func parseSessionKey(_ reply: Data) -> [UInt8]? {
        guard reply.count >= 18 else { return nil }
        let p = decrypt(reply, key: PSK)
        guard p[0] == 0xE7, p[1] == 0x01 else { return nil }
        return Array(p[2..<18])
    }

    static func isStep2Ack(_ reply: Data) -> Bool {
        guard reply.count >= 2 else { return false }
        let p = decrypt(reply, key: PSK)
        return p[0] == 0xE7 && p[1] == 0x02
    }

    /// BGC-info (2b12) value -> encryptVersion: 0 none/unknown, 1 AES-RC4-PSK, 2 AES-GCM.
    static func bgcEncryptVersion(_ data: Data?) -> Int {
        guard let d = data, d.count >= 2 else { return 0 }
        let bytes = [UInt8](d)
        return (bytes[0] == 1 || bytes[0] == 2) ? Int(bytes[1]) : 0
    }

    /// Govee manufacturer id 0x88xx with bit 0x40 set in the header byte = encrypted.
    static func isEncryptedManufacturerId(_ id: UInt16) -> Bool {
        (id >> 8) == 0x88 && (id & 0x40) != 0
    }
}
