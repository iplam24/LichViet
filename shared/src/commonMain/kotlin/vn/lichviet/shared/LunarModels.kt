package vn.lichviet.shared

data class SolarDate(
    val day: Int,
    val month: Int,
    val year: Int
) {
    fun formatIso(): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year-$m-$d"
    }

    fun formatVn(): String = "$day/$month/$year"
}

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean = false
) {
    fun formatShort(): String {
        val leapSuffix = if (isLeapMonth) "N" else ""
        return if (day == 1) "$day/$month$leapSuffix" else "$day"
    }

    fun formatFull(): String {
        val leapText = if (isLeapMonth) " (nhuận)" else ""
        return "Ngày $day tháng $month$leapText năm $year"
    }
}

data class CanChiInfo(
    val yearCanChi: String,
    val monthCanChi: String,
    val dayCanChi: String
)

enum class HolidayType {
    SOLAR_PUBLIC,
    LUNAR_TRADITIONAL,
    LUNAR_PUBLIC,
    ONLINE_PUBLIC
}

data class VietnameseHoliday(
    val name: String,
    val description: String,
    val isLunar: Boolean,
    val day: Int,
    val month: Int,
    val type: HolidayType,
    val isDayOff: Boolean = false,
    val source: String = "offline"
)

data class DayDetail(
    val solar: SolarDate,
    val lunar: LunarDate,
    val julianDay: Int,
    val dayOfWeekIndex: Int, // 0 = Sunday, 1 = Monday, ..., 6 = Saturday
    val dayOfWeekName: String,
    val canChi: CanChiInfo,
    val solarTerm: String,
    val auspiciousHours: List<String>,
    val holidays: List<VietnameseHoliday>,
    val folkInfo: FolkDayInfo
)
