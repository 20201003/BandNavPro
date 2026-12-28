import Foundation

final class BandNavStore: ObservableObject {
    private let storageKey = "bandnav_pro_ios_settings_v1"

    @Published var settings: BandNavSettings {
        didSet { save() }
    }

    init() {
        if let data = UserDefaults.standard.data(forKey: storageKey),
           let decoded = try? JSONDecoder().decode(BandNavSettings.self, from: data) {
            self.settings = decoded
        } else {
            self.settings = BandNavSettings()
        }
    }

    private func save() {
        if let encoded = try? JSONEncoder().encode(settings) {
            UserDefaults.standard.set(encoded, forKey: storageKey)
        }
    }
}
