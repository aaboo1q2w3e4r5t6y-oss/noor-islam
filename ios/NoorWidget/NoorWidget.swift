import WidgetKit
import SwiftUI

struct PrayerEntry: TimelineEntry {
    let date: Date
    let next: PrayerItem?
    let following: [PrayerItem]
}

struct Provider: TimelineProvider {
    func placeholder(in context: Context) -> PrayerEntry {
        PrayerEntry(date: Date(), next: PrayerItem(at: Date().addingTimeInterval(3600).timeIntervalSince1970 * 1000, name: "الظهر"), following: [])
    }
    func getSnapshot(in context: Context, completion: @escaping (PrayerEntry) -> Void) { completion(entry(at: Date())) }
    func getTimeline(in context: Context, completion: @escaping (Timeline<PrayerEntry>) -> Void) {
        let items = SharedStore.upcoming()
        var entries = [entry(at: Date())]
        for it in items.prefix(8) { entries.append(entry(at: it.date.addingTimeInterval(1))) }
        completion(Timeline(entries: entries, policy: .after(Date().addingTimeInterval(30 * 60))))
    }
    private func entry(at d: Date) -> PrayerEntry {
        let up = SharedStore.upcoming(after: d)
        return PrayerEntry(date: d, next: up.first, following: Array(up.dropFirst().prefix(3)))
    }
}

extension View {
    @ViewBuilder
    func noorWidgetBackground() -> some View {
        let bg = Color(red: 0.008, green: 0.173, blue: 0.133)
        if #available(iOS 17.0, macOS 14.0, *) {
            self.containerBackground(bg, for: .widget)
        } else {
            self.background(bg)
        }
    }
}

struct NoorWidgetView: View {
    let e: PrayerEntry
    @Environment(\.widgetFamily) var family
    private static let f: DateFormatter = { let f = DateFormatter(); f.locale = Locale(identifier: "ar"); f.dateFormat = "h:mm a"; return f }()

    var body: some View {
        VStack(spacing: 4) {
            Text("الصلاة القادمة").font(.caption2.bold()).foregroundColor(Color(red: 0.99, green: 0.88, blue: 0.28))
            if let n = e.next {
                Text(n.name).font(.system(size: family == .systemSmall ? 26 : 32, weight: .bold)).foregroundColor(.white)
                Text(Self.f.string(from: n.date)).font(.title3).foregroundColor(Color(red: 0.99, green: 0.88, blue: 0.28))
                Text(n.date, style: .relative).font(.caption2).foregroundColor(.gray)
                if family != .systemSmall {
                    Text(e.following.map { "\($0.name) \(Self.f.string(from: $0.date))" }.joined(separator: "   "))
                        .font(.caption2).foregroundColor(.gray)
                }
            } else {
                Text("افتح التطبيق").font(.headline).foregroundColor(.white)
                Text("لتحديث المواقيت").font(.caption).foregroundColor(.gray)
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .noorWidgetBackground()
    }
}

@main
struct NoorWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "NoorPrayerWidget", provider: Provider()) { NoorWidgetView(e: $0) }
            .configurationDisplayName("مواقيت الصلاة")
            .description("الصلاة القادمة وموعدها")
            .supportedFamilies([.systemSmall, .systemMedium])
    }
}
