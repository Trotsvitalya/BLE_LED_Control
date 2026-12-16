import Foundation

enum LedCapability: Hashable { case power, brightness, rgb, temperature, scenes, speed, readback }
enum CompatibilityStatus: String {
    case hardwareTested, communityVerified, protocolVerified, experimental, catalogOnly, unsupported
}
struct DeviceSupport {
    let status: CompatibilityStatus
    let capabilities: Set<LedCapability>
    var controllable: Bool { capabilities.contains(.power) }
    static func forName(_ name: String) -> DeviceSupport {
        let sku = DeviceCatalog.extractSku(name: name) ?? ""
        let basic: Set<LedCapability> = [.power, .brightness, .rgb]
        if ["H6104", "H6127", "H6159", "H617A", "H6199"].contains(sku) {
            return DeviceSupport(status: .protocolVerified, capabilities: basic)
        }
        return DeviceSupport(status: DeviceCatalog.specs[sku] == nil ? .unsupported : .catalogOnly, capabilities: [])
    }
}
