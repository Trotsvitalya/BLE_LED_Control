import Foundation

/// Metadata only: encrypted or unrecognized requirements stop without a cipher fallback.
enum GoveeEncryptionPolicy {
    static let BGC_INFO_UUID = "00010203-0405-0607-0809-0a0b0c0d2b12"
    static func isEncryptedManufacturerId(_ id: UInt16) -> Bool { (id >> 8) == 0x88 && (id & 0x40) != 0 }
    static func permitsPlaintext(_ data: Data?) -> Bool {
        guard let data = data, data.count >= 2 else { return false }
        let bytes = [UInt8](data)
        return (1...2).contains(bytes[0]) && bytes[1] == 0
    }
}
