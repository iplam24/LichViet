import Combine
import Foundation
import UserNotifications

@MainActor
final class PersonalEventStore: ObservableObject {
    @Published var events: [PersonalEventModel] = []
    @Published var showFolkCalendar: Bool {
        didSet { UserDefaults.standard.set(showFolkCalendar, forKey: Keys.showFolkCalendar) }
    }
    @Published var showAuspiciousHours: Bool {
        didSet { UserDefaults.standard.set(showAuspiciousHours, forKey: Keys.showAuspiciousHours) }
    }
    @Published var dailyReminderEnabled: Bool {
        didSet {
            UserDefaults.standard.set(dailyReminderEnabled, forKey: Keys.dailyReminderEnabled)
            syncDailyNotification()
        }
    }
    @Published var dailyReminderHour: Int {
        didSet {
            UserDefaults.standard.set(dailyReminderHour, forKey: Keys.dailyReminderHour)
            syncDailyNotification()
        }
    }
    @Published var dailyReminderMinute: Int {
        didSet {
            UserDefaults.standard.set(dailyReminderMinute, forKey: Keys.dailyReminderMinute)
            syncDailyNotification()
        }
    }

    private enum Keys {
        static let showFolkCalendar = "lichviet_show_folk_calendar"
        static let showAuspiciousHours = "lichviet_show_auspicious_hours"
        static let dailyReminderEnabled = "lichviet_daily_reminder_enabled"
        static let dailyReminderHour = "lichviet_daily_reminder_hour"
        static let dailyReminderMinute = "lichviet_daily_reminder_minute"
        static let dailyNotificationId = "lichviet_daily_notification"
    }

    private var storageURL: URL {
        let dir = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first
            ?? FileManager.default.temporaryDirectory
        return dir.appendingPathComponent("personal_events.json")
    }

    init() {
        let defaults = UserDefaults.standard
        if defaults.object(forKey: Keys.showFolkCalendar) == nil {
            defaults.set(true, forKey: Keys.showFolkCalendar)
        }
        if defaults.object(forKey: Keys.showAuspiciousHours) == nil {
            defaults.set(true, forKey: Keys.showAuspiciousHours)
        }
        self.showFolkCalendar = defaults.bool(forKey: Keys.showFolkCalendar)
        self.showAuspiciousHours = defaults.bool(forKey: Keys.showAuspiciousHours)
        self.dailyReminderEnabled = defaults.bool(forKey: Keys.dailyReminderEnabled)
        let savedHour = defaults.object(forKey: Keys.dailyReminderHour) as? Int
        let savedMinute = defaults.object(forKey: Keys.dailyReminderMinute) as? Int
        self.dailyReminderHour = savedHour ?? 7
        self.dailyReminderMinute = savedMinute ?? 0
        loadEvents()
    }

    func events(on date: SwiftSolarDate) -> [PersonalEventModel] {
        events.filter { $0.solarDate == date }
            .sorted { $0.formattedReminderTime < $1.formattedReminderTime }
    }

    func hasEvents(on date: SwiftSolarDate) -> Bool {
        events.contains { $0.solarDate == date }
    }

    func upsert(_ event: PersonalEventModel) {
        if let idx = events.firstIndex(where: { $0.id == event.id }) {
            events[idx] = event
        } else {
            events.append(event)
        }
        saveEvents()
        if event.reminderEnabled {
            scheduleEventNotification(for: event)
        } else {
            cancelEventNotification(id: event.id)
        }
    }

    func delete(id: UUID) {
        events.removeAll { $0.id == id }
        saveEvents()
        cancelEventNotification(id: id)
    }

    func requestNotificationPermission() async -> Bool {
        let center = UNUserNotificationCenter.current()
        do {
            return try await center.requestAuthorization(options: [.alert, .sound, .badge])
        } catch {
            return false
        }
    }

    private func scheduleEventNotification(for event: PersonalEventModel) {
        let center = UNUserNotificationCenter.current()
        let baseComps = event.solarDate.toDateComponents(hour: event.reminderHour, minute: event.reminderMinute)
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = LunarEngine.vietnamTimeZone
        guard let eventDate = calendar.date(from: baseComps) else { return }
        let triggerDate = eventDate.addingTimeInterval(TimeInterval(-event.reminderLeadMinutes * 60))
        guard triggerDate > Date() else { return }

        let triggerComps = calendar.dateComponents([.year, .month, .day, .hour, .minute, .second], from: triggerDate)
        let content = UNMutableNotificationContent()
        content.title = event.title
        content.body = event.note.isEmpty
            ? "Lịch hẹn lúc \(event.formattedReminderTime) ngày \(event.solarDate.formatVn())"
            : "\(event.formattedReminderTime) • \(event.note)"
        content.sound = .default

        let request = UNNotificationRequest(
            identifier: "event_\(event.id.uuidString)",
            content: content,
            trigger: UNCalendarNotificationTrigger(dateMatching: triggerComps, repeats: false)
        )
        center.add(request)
    }

    private func cancelEventNotification(id: UUID) {
        UNUserNotificationCenter.current().removePendingNotificationRequests(
            withIdentifiers: ["event_\(id.uuidString)"]
        )
    }

    private func syncDailyNotification() {
        let center = UNUserNotificationCenter.current()
        center.removePendingNotificationRequests(withIdentifiers: [Keys.dailyNotificationId])
        guard dailyReminderEnabled else { return }

        var comps = DateComponents()
        comps.timeZone = LunarEngine.vietnamTimeZone
        comps.hour = dailyReminderHour
        comps.minute = dailyReminderMinute
        comps.second = 0

        let content = UNMutableNotificationContent()
        content.title = "Lịch Việt hàng ngày"
        content.body = "Mở Lịch Việt để xem ngày Âm lịch, Can Chi và việc nên làm hôm nay."
        content.sound = .default

        let request = UNNotificationRequest(
            identifier: Keys.dailyNotificationId,
            content: content,
            trigger: UNCalendarNotificationTrigger(dateMatching: comps, repeats: true)
        )
        center.add(request)
    }

    private func loadEvents() {
        guard let data = try? Data(contentsOf: storageURL),
              let decoded = try? JSONDecoder().decode([PersonalEventModel].self, from: data) else {
            return
        }
        self.events = decoded
    }

    private func saveEvents() {
        guard let encoded = try? JSONEncoder().encode(events) else { return }
        try? encoded.write(to: storageURL, options: [.atomic])
    }
}
