import Foundation
import SwiftUI

struct AppLanguageOption: Identifiable, Equatable {
    let code: String
    let badge: String
    let nativeName: String
    var id: String { code }
}

final class LocalizationManager: ObservableObject {
    static let shared = LocalizationManager()
    private static let storageKey = "app_language"

    static let options: [AppLanguageOption] = [
        AppLanguageOption(code: "system", badge: "AUTO", nativeName: ""),
        AppLanguageOption(code: "en", badge: "EN", nativeName: "English"),
        AppLanguageOption(code: "uk", badge: "UK", nativeName: "Українська"),
        AppLanguageOption(code: "de", badge: "DE", nativeName: "Deutsch"),
        AppLanguageOption(code: "es", badge: "ES", nativeName: "Español"),
        AppLanguageOption(code: "fr", badge: "FR", nativeName: "Français"),
        AppLanguageOption(code: "pl", badge: "PL", nativeName: "Polski"),
        AppLanguageOption(code: "pt", badge: "PT", nativeName: "Português"),
        AppLanguageOption(code: "zh-Hans", badge: "ZH", nativeName: "中文")
    ]

    @Published var selectedCode: String {
        didSet {
            UserDefaults.standard.set(selectedCode, forKey: Self.storageKey)
        }
    }

    private init() {
        let saved = UserDefaults.standard.string(forKey: Self.storageKey) ?? "system"
        if Self.options.contains(where: { $0.code == saved }) {
            self.selectedCode = saved
        } else {
            self.selectedCode = "system"
        }
    }

    var currentBadge: String {
        if selectedCode == "system" {
            let sys = Locale.preferredLanguages.first?.lowercased() ?? "en"
            if sys.hasPrefix("uk") { return "UK" }
            if sys.hasPrefix("de") { return "DE" }
            if sys.hasPrefix("es") { return "ES" }
            if sys.hasPrefix("fr") { return "FR" }
            if sys.hasPrefix("pl") { return "PL" }
            if sys.hasPrefix("pt") { return "PT" }
            if sys.hasPrefix("zh") { return "ZH" }
            return "EN"
        }
        return Self.options.first(where: { $0.code == selectedCode })?.badge ?? "EN"
    }

    private var activeBundle: Bundle {
        if selectedCode != "system" {
            if let path = Bundle.main.path(forResource: selectedCode, ofType: "lproj"),
               let bundle = Bundle(path: path) {
                return bundle
            }
            if let path = Bundle.main.path(forResource: selectedCode, ofType: "lproj", inDirectory: "Resources"),
               let bundle = Bundle(path: path) {
                return bundle
            }
        }
        return Bundle.main
    }

    func tr(_ key: String) -> String {
        activeBundle.localizedString(forKey: key, value: nil, table: nil)
    }

    func displayName(for option: AppLanguageOption) -> String {
        option.code == "system" ? tr("lang_system") : option.nativeName
    }
}

enum L10n {
    static func tr(_ key: String) -> String {
        LocalizationManager.shared.tr(key)
    }
}
