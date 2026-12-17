import SwiftUI

struct SavedLight: Identifiable, Codable {
    let id: UUID
    var nickname: String
    private static let key = "saved-lights-v1"

    static func load() -> [SavedLight] {
        guard let data = UserDefaults.standard.data(forKey: key), data.count <= 65536,
              let rows = try? JSONDecoder().decode([SavedLight].self, from: data) else { return [] }
        var ids = Set<UUID>()
        return rows.prefix(256).filter { isValid($0.nickname) && ids.insert($0.id).inserted }
    }

    static func store(_ rows: [SavedLight]) {
        if let data = try? JSONEncoder().encode(rows) { UserDefaults.standard.set(data, forKey: key) }
    }

    static func isValid(_ name: String) -> Bool {
        !name.isEmpty && name.count <= 40 && name.unicodeScalars.allSatisfy { !CharacterSet.controlCharacters.contains($0) }
    }
}

struct DeviceNameSheet: View {
    let device: SavedLight
    let canSave: Bool
    let canRemove: Bool
    let onChange: (SavedLight?) -> Void
    @State private var nickname = ""
    @Environment(\.dismiss) private var dismiss
    @ObservedObject private var l10n = LocalizationManager.shared

    private var trimmed: String { nickname.trimmingCharacters(in: .whitespacesAndNewlines) }

    var body: some View {
        NavigationView {
            Form {
                TextField(l10n.tr("device_name"), text: $nickname)
                if !canSave || !SavedLight.isValid(trimmed) { Text(l10n.tr("name_invalid")).font(.footnote) }
                if canRemove {
                    Button(l10n.tr("remove_device"), role: .destructive) { onChange(nil); dismiss() }
                }
            }
            .navigationTitle(l10n.tr("device_name"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button(l10n.tr("cancel")) { dismiss() } }
                ToolbarItem(placement: .confirmationAction) {
                    Button(l10n.tr("apply")) { onChange(SavedLight(id: device.id, nickname: trimmed)); dismiss() }
                        .disabled(!canSave || !SavedLight.isValid(trimmed))
                }
            }
        }
        .onAppear { nickname = device.nickname }
    }
}
