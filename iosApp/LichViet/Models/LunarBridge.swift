import Foundation
import LichVietShared

struct SwiftSolarDate: Codable, Hashable, Comparable {
    let day: Int
    let month: Int
    let year: Int

    var id: String { formatIso() }

    func formatIso() -> String {
        String(format: "%04d-%02d-%02d", year, month, day)
    }

    func formatVn() -> String {
        "\(day)/\(month)/\(year)"
    }

    func toKotlin() -> SolarDate {
        SolarDate(day: Int32(day), month: Int32(month), year: Int32(year))
    }

    func toDateComponents(hour: Int = 12, minute: Int = 0) -> DateComponents {
        var comps = DateComponents()
        comps.timeZone = LunarEngine.vietnamTimeZone
        comps.year = year
        comps.month = month
        comps.day = day
        comps.hour = hour
        comps.minute = minute
        comps.second = 0
        return comps
    }

    func addingDays(_ delta: Int) -> SwiftSolarDate {
        let jd = VietnameseLunarCalendar.shared.jdFromDate(
            dd: Int32(day),
            mm: Int32(month),
            yy: Int32(year)
        )
        let target = VietnameseLunarCalendar.shared.jdToDate(jd: jd + Int32(delta))
        return SwiftSolarDate(from: target)
    }

    func daysUntil(_ target: SwiftSolarDate) -> Int {
        let jdStart = VietnameseLunarCalendar.shared.jdFromDate(
            dd: Int32(day),
            mm: Int32(month),
            yy: Int32(year)
        )
        let jdEnd = VietnameseLunarCalendar.shared.jdFromDate(
            dd: Int32(target.day),
            mm: Int32(target.month),
            yy: Int32(target.year)
        )
        return Int(jdEnd - jdStart)
    }

    static func today() -> SwiftSolarDate {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = LunarEngine.vietnamTimeZone
        let now = Date()
        return SwiftSolarDate(
            day: calendar.component(.day, from: now),
            month: calendar.component(.month, from: now),
            year: calendar.component(.year, from: now)
        )
    }

    static func < (lhs: SwiftSolarDate, rhs: SwiftSolarDate) -> Bool {
        if lhs.year != rhs.year { return lhs.year < rhs.year }
        if lhs.month != rhs.month { return lhs.month < rhs.month }
        return lhs.day < rhs.day
    }

    init(day: Int, month: Int, year: Int) {
        self.day = day
        self.month = month
        self.year = year
    }

    init(from kt: SolarDate) {
        self.day = Int(kt.day)
        self.month = Int(kt.month)
        self.year = Int(kt.year)
    }
}

struct SwiftLunarDate: Hashable {
    let day: Int
    let month: Int
    let year: Int
    let isLeapMonth: Bool

    init(day: Int, month: Int, year: Int, isLeapMonth: Bool) {
        self.day = day
        self.month = month
        self.year = year
        self.isLeapMonth = isLeapMonth
    }

    init(from kt: LunarDate) {
        self.day = Int(kt.day)
        self.month = Int(kt.month)
        self.year = Int(kt.year)
        self.isLeapMonth = kt.isLeapMonth
    }

    func formatShort() -> String {
        let leap = isLeapMonth ? "N" : ""
        return day == 1 ? "\(day)/\(month)\(leap)" : "\(day)"
    }

    func formatDayMonth() -> String {
        let leap = isLeapMonth ? " (nhuận)" : ""
        return "\(day)/\(month)\(leap) Âm"
    }

    func formatFull() -> String {
        let leap = isLeapMonth ? " (nhuận)" : ""
        return "Ngày \(day) tháng \(month)\(leap) năm \(year)"
    }
}

struct SwiftCanChi: Hashable {
    let yearCanChi: String
    let monthCanChi: String
    let dayCanChi: String

    init(from kt: CanChiInfo) {
        self.yearCanChi = kt.yearCanChi
        self.monthCanChi = kt.monthCanChi
        self.dayCanChi = kt.dayCanChi
    }
}

struct SwiftHoliday: Identifiable, Hashable {
    let id = UUID()
    let name: String
    let descriptionText: String
    let isLunar: Bool
    let day: Int
    let month: Int
    let isDayOff: Bool

    init(from kt: VietnameseHoliday) {
        self.name = kt.name
        self.descriptionText = kt.description_
        self.isLunar = kt.isLunar
        self.day = Int(kt.day)
        self.month = Int(kt.month)
        self.isDayOff = kt.isDayOff
    }
}

struct SwiftFolkInfo: Hashable {
    let isHoangDao: Bool
    let qualityLabel: String
    let dayStarName: String
    let trucName: String
    let tabooDayNames: [String]
    let recommendedActivities: [String]
    let avoidActivities: [String]
    let referenceNote: String

    init(from kt: FolkDayInfo) {
        self.isHoangDao = kt.quality == .hoangDao
        self.qualityLabel = kt.quality.label
        self.dayStarName = kt.dayStarName
        self.trucName = kt.trucName
        self.tabooDayNames = kt.tabooDayNames
        self.recommendedActivities = kt.recommendedActivities
        self.avoidActivities = kt.avoidActivities
        self.referenceNote = kt.referenceNote
    }
}

struct SwiftDayDetail: Hashable {
    let solar: SwiftSolarDate
    let lunar: SwiftLunarDate
    let julianDay: Int
    let dayOfWeekIndex: Int
    let dayOfWeekName: String
    let canChi: SwiftCanChi
    let solarTerm: String
    let auspiciousHours: [String]
    let holidays: [SwiftHoliday]
    let folkInfo: SwiftFolkInfo

    init(from kt: DayDetail) {
        self.solar = SwiftSolarDate(from: kt.solar)
        self.lunar = SwiftLunarDate(from: kt.lunar)
        self.julianDay = Int(kt.julianDay)
        self.dayOfWeekIndex = Int(kt.dayOfWeekIndex)
        self.dayOfWeekName = kt.dayOfWeekName
        self.canChi = SwiftCanChi(from: kt.canChi)
        self.solarTerm = kt.solarTerm
        self.auspiciousHours = kt.auspiciousHours
        self.holidays = kt.holidays.map { SwiftHoliday(from: $0) }
        self.folkInfo = SwiftFolkInfo(from: kt.folkInfo)
    }
}

struct PersonalEventModel: Identifiable, Codable, Hashable {
    let id: UUID
    var title: String
    var note: String
    var solarDate: SwiftSolarDate
    var timeText: String
    var reminderEnabled: Bool
    var reminderHour: Int
    var reminderMinute: Int
    var reminderLeadMinutes: Int

    var formattedReminderTime: String {
        String(format: "%02d:%02d", reminderHour, reminderMinute)
    }
}

enum GoodDayCategory: String, CaseIterable, Identifiable {
    case opening = "Khai trương"
    case wedding = "Cưới hỏi"
    case travel = "Xuất hành"
    case moving = "Nhập trạch"

    var id: String { rawValue }
}

struct UpcomingHolidayItem: Identifiable, Hashable {
    let id = UUID()
    let holiday: SwiftHoliday
    let solarDate: SwiftSolarDate
    let daysRemaining: Int
}

enum LunarEngine {
    static let vietnamTimeZone = TimeZone(identifier: "Asia/Ho_Chi_Minh")
        ?? TimeZone(secondsFromGMT: 7 * 3600)!

    static func dayDetail(for date: SwiftSolarDate) -> SwiftDayDetail {
        let kt = VietnameseLunarCalendar.shared.getDayDetail(
            solar: date.toKotlin(),
            extraHolidays: []
        )
        return SwiftDayDetail(from: kt)
    }

    static func solarToLunar(_ date: SwiftSolarDate) -> SwiftLunarDate {
        let kt = VietnameseLunarCalendar.shared.solarToLunar(
            solar: date.toKotlin(),
            timeZone: VietnameseLunarCalendar.shared.VIETNAM_TIMEZONE
        )
        return SwiftLunarDate(from: kt)
    }

    static func lunarToSolar(day: Int, month: Int, year: Int, isLeapMonth: Bool) -> SwiftSolarDate? {
        let kt = VietnameseLunarCalendar.shared.lunarToSolar(
            lunarDay: Int32(day),
            lunarMonth: Int32(month),
            lunarYear: Int32(year),
            isLeapMonth: isLeapMonth,
            timeZone: VietnameseLunarCalendar.shared.VIETNAM_TIMEZONE
        )
        guard kt.year > 0 else { return nil }
        return SwiftSolarDate(from: kt)
    }

    static func daysInSolarMonth(month: Int, year: Int) -> Int {
        Int(VietnameseLunarCalendar.shared.daysInSolarMonth(month: Int32(month), year: Int32(year)))
    }

    static func upcomingHolidays(from today: SwiftSolarDate, limit: Int = 8) -> [UpcomingHolidayItem] {
        var results: [UpcomingHolidayItem] = []
        let allHolidays = VietnameseHolidays.shared.defaultHolidays.map { SwiftHoliday(from: $0) }
        for holiday in allHolidays {
            let candidateYear = today.year
            let resolved: SwiftSolarDate?
            if holiday.isLunar {
                let s1 = lunarToSolar(day: holiday.day, month: holiday.month, year: candidateYear, isLeapMonth: false)
                if let s1, today.daysUntil(s1) >= 0 {
                    resolved = s1
                } else {
                    resolved = lunarToSolar(day: holiday.day, month: holiday.month, year: candidateYear + 1, isLeapMonth: false)
                }
            } else {
                let s1 = SwiftSolarDate(day: holiday.day, month: holiday.month, year: candidateYear)
                if today.daysUntil(s1) >= 0 {
                    resolved = s1
                } else {
                    resolved = SwiftSolarDate(day: holiday.day, month: holiday.month, year: candidateYear + 1)
                }
            }
            if let resolved {
                let remaining = today.daysUntil(resolved)
                if remaining >= 0 {
                    results.append(UpcomingHolidayItem(holiday: holiday, solarDate: resolved, daysRemaining: remaining))
                }
            }
        }
        return Array(results.sorted { $0.daysRemaining < $1.daysRemaining }.prefix(limit))
    }

    static func findGoodDays(
        from start: SwiftSolarDate,
        category: GoodDayCategory,
        rangeDays: Int = 60
    ) -> [SwiftDayDetail] {
        var matches: [SwiftDayDetail] = []
        for offset in 0..<rangeDays {
            let date = start.addingDays(offset)
            let detail = dayDetail(for: date)
            let folk = detail.folkInfo
            guard folk.isHoangDao && folk.tabooDayNames.isEmpty else { continue }
            let hit = folk.recommendedActivities.contains { activity in
                activity.localizedCaseInsensitiveContains(category.rawValue)
            }
            if hit {
                matches.append(detail)
            }
        }
        return Array(matches.prefix(12))
    }
}
