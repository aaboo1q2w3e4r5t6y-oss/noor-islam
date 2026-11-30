import Foundation

/// تخزين مشترك بين التطبيق والويدجت عبر App Group.
struct PrayerItem: Codable, Hashable {
    let at: Double          // milliseconds since 1970
    let name: String
    var date: Date { Date(timeIntervalSince1970: at / 1000) }
}

enum SharedStore {
    static let group = "group.com.noor.islam"
    private static var defaults: UserDefaults { UserDefaults(suiteName: group) ?? .standard }

    /// json = [{"at":<ms>,"name":"الفجر","sound":"..."}]
    static func saveWidget(json: String) { defaults.set(json, forKey: "widget_json") }

    static func items() -> [PrayerItem] {
        guard let s = defaults.string(forKey: "widget_json"), let d = s.data(using: .utf8),
              let arr = try? JSONDecoder().decode([PrayerItem].self, from: d) else { return [] }
        return arr.sorted { $0.at < $1.at }
    }
    static func upcoming(after now: Date = Date()) -> [PrayerItem] { items().filter { $0.date > now } }
}
