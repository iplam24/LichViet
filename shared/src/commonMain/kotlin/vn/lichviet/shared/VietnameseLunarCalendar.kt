package vn.lichviet.shared

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Vietnamese Lunar Calendar engine (UTC+7 / Asia/Ho_Chi_Minh).
 * Based on the astronomical algorithms of Jean Meeus and Ho Ngoc Duc
 * for accurate New Moon (Sóc), Sun Longitude (Trung khí), and leap months.
 *
 * Pure Kotlin Multiplatform implementation shared by Android and iOS.
 */
object VietnameseLunarCalendar {
    const val VIETNAM_TIMEZONE = 7.0

    private val CAN = arrayOf(
        "Giáp", "Ất", "Bính", "Đinh", "Mậu",
        "Kỷ", "Canh", "Tân", "Nhâm", "Quý"
    )

    private val CHI = arrayOf(
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ",
        "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
    )

    private val DAY_OF_WEEK_VN = arrayOf(
        "Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư",
        "Thứ Năm", "Thứ Sáu", "Thứ Bảy"
    )

    private val SOLAR_TERMS = arrayOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
        "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
        "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"
    )

    private val GIO_HOANG_DAO_TABLE = arrayOf(
        intArrayOf(0, 1, 3, 6, 8, 9),   // Tý, Ngọ
        intArrayOf(2, 3, 5, 8, 10, 11), // Sửu, Mùi
        intArrayOf(0, 1, 4, 5, 7, 10),  // Dần, Thân
        intArrayOf(0, 2, 3, 6, 7, 9),   // Mão, Dậu
        intArrayOf(2, 4, 5, 8, 9, 11),  // Thìn, Tuất
        intArrayOf(1, 4, 6, 7, 10, 11)  // Tỵ, Hợi
    )

    private val CHI_HOUR_RANGES = arrayOf(
        "Tý (23-1h)", "Sửu (1-3h)", "Dần (3-5h)", "Mão (5-7h)",
        "Thìn (7-9h)", "Tỵ (9-11h)", "Ngọ (11-13h)", "Mùi (13-15h)",
        "Thân (15-17h)", "Dậu (17-19h)", "Tuất (19-21h)", "Hợi (21-23h)"
    )

    /**
     * Compute Julian Day Number from Gregorian/Julian date.
     */
    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /**
     * Convert Julian Day Number back to SolarDate.
     */
    fun jdToDate(jd: Int): SolarDate {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + m / 10
        return SolarDate(day, month, year)
    }

    /**
     * Compute Julian Day Number of the k-th New Moon after Jan 1, 1900 in local timezone.
     */
    private fun getNewMoonDay(k: Int, timeZone: Double = VIETNAM_TIMEZONE): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 = c1 - 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 = c1 + 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 = c1 - 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 = c1 - 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        val jdNew = jd1 + c1 - deltaT
        return floor(jdNew + 0.5 + timeZone / 24.0).toInt()
    }

    /**
     * Compute Sun longitude in degrees [0, 360) at midnight of dayNumber in local timezone.
     */
    private fun getSunLongitudeDegrees(dayNumber: Int, timeZone: Double = VIETNAM_TIMEZONE): Double {
        val t = (dayNumber - 0.5 - timeZone / 24.0 - 2451545.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * floor(l / (PI * 2))
        return l * 180.0 / PI
    }

    private fun getSunLongitudeSector(dayNumber: Int, timeZone: Double = VIETNAM_TIMEZONE): Int {
        return floor(getSunLongitudeDegrees(dayNumber, timeZone) / 30.0).toInt()
    }

    private fun getLunarMonth11(yy: Int, timeZone: Double = VIETNAM_TIMEZONE): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitudeSector(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    private fun getLeapMonthOffset(a11: Int, timeZone: Double = VIETNAM_TIMEZONE): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    /**
     * Convert SolarDate to Vietnamese LunarDate (UTC+7).
     */
    fun solarToLunar(
        dd: Int,
        mm: Int,
        yy: Int,
        timeZone: Double = VIETNAM_TIMEZONE
    ): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, timeZone)
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, timeZone)
        }
        var a11 = getLunarMonth11(yy, timeZone)
        var b11 = a11
        val lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, timeZone)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, timeZone)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            return LunarDate(lunarDay, lunarMonth, lunarYear - 1, lunarLeap)
        }
        return LunarDate(lunarDay, lunarMonth, lunarYear, lunarLeap)
    }

    fun solarToLunar(solar: SolarDate, timeZone: Double = VIETNAM_TIMEZONE): LunarDate =
        solarToLunar(solar.day, solar.month, solar.year, timeZone)

    /**
     * Convert Vietnamese LunarDate (UTC+7) to SolarDate.
     */
    fun lunarToSolar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        isLeapMonth: Boolean = false,
        timeZone: Double = VIETNAM_TIMEZONE
    ): SolarDate {
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, timeZone)
            b11 = getLunarMonth11(lunarYear, timeZone)
        } else {
            a11 = getLunarMonth11(lunarYear, timeZone)
            b11 = getLunarMonth11(lunarYear + 1, timeZone)
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        var off = lunarMonth - 11
        if (off < 0) {
            off += 12
        }
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11, timeZone)
            var leapMonth = leapOff - 2
            if (leapMonth <= 0) {
                leapMonth += 12
            }
            if (isLeapMonth && lunarMonth != leapMonth) {
                return SolarDate(0, 0, 0)
            } else if (isLeapMonth || off >= leapOff) {
                off += 1
            }
        } else if (isLeapMonth) {
            return SolarDate(0, 0, 0)
        }
        val monthStart = getNewMoonDay(k + off, timeZone)
        return jdToDate(monthStart + lunarDay - 1)
    }

    fun lunarToSolar(lunar: LunarDate, timeZone: Double = VIETNAM_TIMEZONE): SolarDate =
        lunarToSolar(lunar.day, lunar.month, lunar.year, lunar.isLeapMonth, timeZone)

    fun getCanChi(jd: Int, lunar: LunarDate): CanChiInfo {
        val yearCan = CAN[(lunar.year + 6) % 10]
        val yearChi = CHI[(lunar.year + 8) % 12]
        val monthCan = CAN[(lunar.year * 12 + lunar.month + 3) % 10]
        val monthChi = CHI[(lunar.month + 1) % 12]
        val dayCan = CAN[(jd + 9) % 10]
        val dayChi = CHI[(jd + 1) % 12]
        return CanChiInfo(
            yearCanChi = "$yearCan $yearChi",
            monthCanChi = "$monthCan $monthChi",
            dayCanChi = "$dayCan $dayChi"
        )
    }

    fun getSolarTerm(jd: Int, timeZone: Double = VIETNAM_TIMEZONE): String {
        val deg = getSunLongitudeDegrees(jd + 1, timeZone)
        val index = floor(deg / 15.0).toInt() % 24
        return SOLAR_TERMS[index]
    }

    fun getAuspiciousHours(jd: Int): List<String> {
        val dayChiIndex = (jd + 1) % 12
        val hours = GIO_HOANG_DAO_TABLE[dayChiIndex % 6]
        return hours.map { CHI_HOUR_RANGES[it] }
    }

    fun getDayOfWeekIndex(jd: Int): Int = (jd + 1) % 7 // 0 = Sunday

    fun getDayOfWeekName(jd: Int): String = DAY_OF_WEEK_VN[getDayOfWeekIndex(jd)]

    fun daysInSolarMonth(month: Int, year: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
        else -> 30
    }

    fun getDayDetail(
        solar: SolarDate,
        extraHolidays: List<VietnameseHoliday> = emptyList()
    ): DayDetail {
        val jd = jdFromDate(solar.day, solar.month, solar.year)
        val lunar = solarToLunar(solar)
        val builtIn = VietnameseHolidays.getHolidaysForDate(solar, lunar)
        val combined = (builtIn + extraHolidays).distinctBy { it.name }
        return DayDetail(
            solar = solar,
            lunar = lunar,
            julianDay = jd,
            dayOfWeekIndex = getDayOfWeekIndex(jd),
            dayOfWeekName = getDayOfWeekName(jd),
            canChi = getCanChi(jd, lunar),
            solarTerm = getSolarTerm(jd),
            auspiciousHours = getAuspiciousHours(jd),
            holidays = combined,
            folkInfo = VietnameseFolkCalendar.evaluateDay(jd, lunar)
        )
    }
}
