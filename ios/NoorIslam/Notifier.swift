import Foundation
import UserNotifications

/// يجدول إشعارات محلية للأذان (iOS يسمح بحد أقصى 64 إشعاراً معلّقاً).
/// لصوت الأذان: أضف ملفاً قصيراً (≤ 30 ثانية) باسم adhan.caf إلى الحزمة ليُستخدم تلقائياً.
enum Notifier {
    static func schedule(json: String) {
        guard let data = json.data(using: .utf8),
              let arr = try? JSONSerialization.jsonObject(with: data) as? [[String: Any]] else { return }
        let c = UNUserNotificationCenter.current()
        c.removeAllPendingNotificationRequests()
        let now = Date().timeIntervalSince1970 * 1000
        for o in arr.sorted(by: { ($0["at"] as? Double ?? 0) < ($1["at"] as? Double ?? 0) }).prefix(60) {
            guard let at = o["at"] as? Double, at > now else { continue }
            let name = o["name"] as? String ?? ""
            add(title: "نور الإسلام", body: "حان الآن وقت صلاة \(name)", fireAt: Date(timeIntervalSince1970: at / 1000), id: "adhan-\(Int(at))")
        }
    }
    static func scheduleTest() { add(title: "نور الإسلام", body: "تجربة الأذان", fireAt: Date().addingTimeInterval(10), id: "adhan-test") }

    private static func add(title: String, body: String, fireAt: Date, id: String) {
        let content = UNMutableNotificationContent()
        content.title = title; content.body = body
        content.sound = Bundle.main.url(forResource: "adhan", withExtension: "caf") != nil
            ? UNNotificationSound(named: UNNotificationSoundName("adhan.caf")) : .default
        content.interruptionLevel = .timeSensitive
        let comps = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute, .second], from: fireAt)
        let trigger = UNCalendarNotificationTrigger(dateMatching: comps, repeats: false)
        UNUserNotificationCenter.current().add(UNNotificationRequest(identifier: id, content: content, trigger: trigger))
    }
}
