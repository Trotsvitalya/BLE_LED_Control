import Foundation

struct LedModelSpec: Equatable {
    let scheme: String
    let segments: Int
    let brightnessMax: Int
}
enum DeviceCatalog {
    static let specs: [String: LedModelSpec] = [
        "H6104": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 255),
        "H6127": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 255),
        "H6159": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 255),
        "H617A": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6199": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100)
    ]
    static func extractSku(name: String) -> String? {
        let up = name.uppercased()
        if let regex = try? NSRegularExpression(pattern: "(?:^|[^A-Z0-9])([BHR][0-9][0-9A-Z]{2,4})(?=$|[^A-Z0-9])"),
           let match = regex.firstMatch(in: up, range: NSRange(up.startIndex..., in: up)),
           let range = Range(match.range(at: 1), in: up) { return String(up[range]) }
        return nil
    }
    static func specFor(name: String) -> LedModelSpec {
        specs[extractSku(name: name) ?? ""] ?? LedModelSpec(scheme: "unknown", segments: 0, brightnessMax: 100)
    }
}
