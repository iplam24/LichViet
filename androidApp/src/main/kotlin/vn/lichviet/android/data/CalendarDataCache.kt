package vn.lichviet.android.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.lichviet.shared.DayDetail
import vn.lichviet.shared.LunarDate
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseHoliday
import vn.lichviet.shared.VietnameseLunarCalendar
import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap

data class MonthDayCellData(
    val solar: SolarDate,
    val lunar: LunarDate,
    val lunarShort: String,
    val isLunarHighlight: Boolean,
    val hasHoliday: Boolean,
    val hasPersonal: Boolean
)

data class MonthPageData(
    val month: Int,
    val year: Int,
    val weeks: List<List<MonthDayCellData?>>
)

data class UpcomingEventItem(
    val title: String,
    val subtitle: String,
    val targetSolar: SolarDate,
    val daysRemaining: Int,
    val isPersonal: Boolean,
    val isDayOff: Boolean,
    val personalEvent: PersonalEvent? = null
)

data class SearchableEventItem(
    val title: String,
    val subtitle: String,
    val dateLabel: String,
    val targetSolar: SolarDate,
    val isPersonal: Boolean,
    val isDayOff: Boolean,
    val personalEvent: PersonalEvent? = null,
    val normalizedSearchText: String
)

private class HolidayIndex(entries: List<HolidayEntry>) {
    val allDistinctHolidays: List<VietnameseHoliday> = entries
        .map { it.holiday }
        .distinctBy { "${it.name.lowercase()}_${it.isLunar}_${it.day}_${it.month}" }

    private val solarByMonthDay: Map<Int, List<HolidayEntry>>
    private val lunarByMonthDay: Map<Int, List<HolidayEntry>>

    init {
        val solarMap = HashMap<Int, MutableList<HolidayEntry>>()
        val lunarMap = HashMap<Int, MutableList<HolidayEntry>>()
        for (entry in entries) {
            val key = entry.holiday.month * 100 + entry.holiday.day
            if (entry.holiday.isLunar) {
                lunarMap.getOrPut(key) { mutableListOf() }.add(entry)
            } else {
                solarMap.getOrPut(key) { mutableListOf() }.add(entry)
            }
        }
        solarByMonthDay = solarMap
        lunarByMonthDay = lunarMap
    }

    fun getHolidaysForDate(solar: SolarDate, lunar: LunarDate): List<VietnameseHoliday> {
        val result = mutableListOf<VietnameseHoliday>()
        val solarKey = solar.month * 100 + solar.day
        solarByMonthDay[solarKey]?.forEach { entry ->
            if (entry.year == 0 || entry.year == solar.year) {
                result.add(entry.holiday)
            }
        }
        if (!lunar.isLeapMonth) {
            val lunarKey = lunar.month * 100 + lunar.day
            lunarByMonthDay[lunarKey]?.forEach { entry ->
                result.add(entry.holiday)
            }
        }
        return if (result.size <= 1) result else result.distinctBy { it.name.lowercase() }
    }

    fun hasHolidayForDate(solar: SolarDate, lunar: LunarDate): Boolean {
        val solarKey = solar.month * 100 + solar.day
        val solarList = solarByMonthDay[solarKey]
        if (solarList != null) {
            for (entry in solarList) {
                if (entry.year == 0 || entry.year == solar.year) return true
            }
        }
        if (!lunar.isLeapMonth) {
            val lunarKey = lunar.month * 100 + lunar.day
            if (!lunarByMonthDay[lunarKey].isNullOrEmpty()) return true
        }
        return false
    }
}

private data class MonthBaseCell(
    val solar: SolarDate,
    val lunar: LunarDate,
    val lunarShort: String,
    val isLunarHighlight: Boolean
)

/**
 * Thread-safe in-memory cache for expensive lunar calendar calculations,
 * holiday lookups, month grids, upcoming events, and search items.
 * All SQLite reads are performed on Dispatchers.IO.
 */
class CalendarDataCache(private val db: HolidayDatabaseHelper) {

    // Pure astronomical caches (deterministic, never invalidated)
    private val lunarCache = ConcurrentHashMap<SolarDate, LunarDate>()
    private val monthBaseCache = ConcurrentHashMap<Int, List<List<MonthBaseCell?>>>()

    // DB-backed caches (invalidated on personal event CRUD or holiday sync)
    @Volatile
    private var holidayIndex: HolidayIndex? = null
    private val dayDetailCache = ConcurrentHashMap<SolarDate, DayDetail>()
    private val monthPageCache = ConcurrentHashMap<Int, MonthPageData>()
    private val personalByDateCache = ConcurrentHashMap<SolarDate, List<PersonalEvent>>()
    private val personalByMonthCache = ConcurrentHashMap<Int, Map<Int, List<PersonalEvent>>>()
    private val upcomingCache = ConcurrentHashMap<SolarDate, List<UpcomingEventItem>>()
    private val searchItemsCache = ConcurrentHashMap<SolarDate, List<SearchableEventItem>>()

    fun invalidatePersonalEvents() {
        personalByDateCache.clear()
        personalByMonthCache.clear()
        monthPageCache.clear()
        upcomingCache.clear()
        searchItemsCache.clear()
    }

    fun invalidateHolidays() {
        holidayIndex = null
        dayDetailCache.clear()
        monthPageCache.clear()
        upcomingCache.clear()
        searchItemsCache.clear()
    }

    fun getSolarToLunarCached(solar: SolarDate): LunarDate {
        return lunarCache.getOrPut(solar) {
            VietnameseLunarCalendar.solarToLunar(solar)
        }
    }

    fun getCachedDayDetail(solar: SolarDate): DayDetail? = dayDetailCache[solar]

    fun getCachedMonthPage(month: Int, year: Int): MonthPageData? =
        monthPageCache[year * 12 + month]

    fun getCachedPersonalEventsForDate(solar: SolarDate): List<PersonalEvent>? =
        personalByDateCache[solar]

    fun getCachedUpcomingItems(today: SolarDate): List<UpcomingEventItem>? =
        upcomingCache[today]

    fun getCachedSearchItems(today: SolarDate): List<SearchableEventItem>? =
        searchItemsCache[today]

    private fun getOrLoadHolidayIndex(): HolidayIndex {
        holidayIndex?.let { return it }
        val loaded = HolidayIndex(db.getAllHolidayEntries())
        holidayIndex = loaded
        return loaded
    }

    suspend fun getDayDetail(solar: SolarDate): DayDetail {
        dayDetailCache[solar]?.let { return it }
        return withContext(Dispatchers.IO) {
            dayDetailCache.getOrPut(solar) {
                val lunar = getSolarToLunarCached(solar)
                val holidays = getOrLoadHolidayIndex().getHolidaysForDate(solar, lunar)
                VietnameseLunarCalendar.getDayDetail(solar, holidays)
            }
        }
    }

    suspend fun getPersonalEventsForDate(solar: SolarDate): List<PersonalEvent> {
        personalByDateCache[solar]?.let { return it }
        return withContext(Dispatchers.IO) {
            personalByDateCache.getOrPut(solar) {
                db.getPersonalEventsForDate(solar)
            }
        }
    }

    suspend fun getMonthPageData(month: Int, year: Int): MonthPageData {
        val key = year * 12 + month
        monthPageCache[key]?.let { return it }
        return withContext(Dispatchers.IO) {
            monthPageCache.getOrPut(key) {
                val baseWeeks = getOrBuildMonthBase(month, year)
                val index = getOrLoadHolidayIndex()
                val personalByDay = personalByMonthCache.getOrPut(key) {
                    db.getPersonalEventsForMonth(month, year)
                }
                val weeks = baseWeeks.map { week ->
                    week.map { base ->
                        if (base == null) {
                            null
                        } else {
                            MonthDayCellData(
                                solar = base.solar,
                                lunar = base.lunar,
                                lunarShort = base.lunarShort,
                                isLunarHighlight = base.isLunarHighlight,
                                hasHoliday = index.hasHolidayForDate(base.solar, base.lunar),
                                hasPersonal = personalByDay.containsKey(base.solar.day)
                            )
                        }
                    }
                }
                MonthPageData(month = month, year = year, weeks = weeks)
            }
        }
    }

    private fun getOrBuildMonthBase(month: Int, year: Int): List<List<MonthBaseCell?>> {
        val key = year * 12 + month
        return monthBaseCache.getOrPut(key) {
            val daysInMonth = VietnameseLunarCalendar.daysInSolarMonth(month, year)
            val firstDayJd = VietnameseLunarCalendar.jdFromDate(1, month, year)
            val firstDayOffset = (VietnameseLunarCalendar.getDayOfWeekIndex(firstDayJd) + 6) % 7
            val cells = ArrayList<MonthBaseCell?>(42)
            repeat(firstDayOffset) { cells.add(null) }
            for (d in 1..daysInMonth) {
                val solar = SolarDate(d, month, year)
                val lunar = getSolarToLunarCached(solar)
                cells.add(
                    MonthBaseCell(
                        solar = solar,
                        lunar = lunar,
                        lunarShort = lunar.formatShort(),
                        isLunarHighlight = lunar.day == 1 || lunar.day == 15
                    )
                )
            }
            while (cells.size % 7 != 0) {
                cells.add(null)
            }
            cells.chunked(7)
        }
    }

    suspend fun getUpcomingItems(today: SolarDate): List<UpcomingEventItem> {
        upcomingCache[today]?.let { return it }
        return withContext(Dispatchers.IO) {
            upcomingCache.getOrPut(today) {
                computeUpcomingItems(today)
            }
        }
    }

    private fun computeUpcomingItems(today: SolarDate): List<UpcomingEventItem> {
        val todayJd = VietnameseLunarCalendar.jdFromDate(today.day, today.month, today.year)
        val items = mutableListOf<UpcomingEventItem>()

        val personalEvents = db.getUpcomingPersonalEvents(today, limit = 10)
        for (event in personalEvents) {
            val jd = VietnameseLunarCalendar.jdFromDate(
                event.solarDate.day,
                event.solarDate.month,
                event.solarDate.year
            )
            val diff = jd - todayJd
            if (diff >= 0) {
                val subtitle = buildString {
                    append(event.solarDate.formatVn())
                    if (event.timeText.isNotBlank()) {
                        append(" • ")
                        append(event.timeText)
                    }
                }
                items.add(
                    UpcomingEventItem(
                        title = event.title,
                        subtitle = subtitle,
                        targetSolar = event.solarDate,
                        daysRemaining = diff,
                        isPersonal = true,
                        isDayOff = false,
                        personalEvent = event
                    )
                )
            }
        }

        val allHolidays = getOrLoadHolidayIndex().allDistinctHolidays
        val todayLunar = getSolarToLunarCached(today)

        for (h in allHolidays) {
            val candidateSolar: SolarDate? = if (h.isLunar) {
                val thisYear = VietnameseLunarCalendar.lunarToSolar(h.day, h.month, todayLunar.year, false)
                val thisJd = if (thisYear.year > 0) {
                    VietnameseLunarCalendar.jdFromDate(thisYear.day, thisYear.month, thisYear.year)
                } else {
                    -1
                }
                if (thisJd >= todayJd) {
                    thisYear
                } else {
                    val nextYear = VietnameseLunarCalendar.lunarToSolar(h.day, h.month, todayLunar.year + 1, false)
                    if (nextYear.year > 0) nextYear else null
                }
            } else {
                val maxDayThisYear = VietnameseLunarCalendar.daysInSolarMonth(h.month, today.year)
                val d1 = h.day.coerceAtMost(maxDayThisYear)
                val thisYear = SolarDate(d1, h.month, today.year)
                val thisJd = VietnameseLunarCalendar.jdFromDate(thisYear.day, thisYear.month, thisYear.year)
                if (thisJd >= todayJd) {
                    thisYear
                } else {
                    val maxDayNextYear = VietnameseLunarCalendar.daysInSolarMonth(h.month, today.year + 1)
                    SolarDate(h.day.coerceAtMost(maxDayNextYear), h.month, today.year + 1)
                }
            }

            if (candidateSolar != null) {
                val jd = VietnameseLunarCalendar.jdFromDate(candidateSolar.day, candidateSolar.month, candidateSolar.year)
                val diff = jd - todayJd
                if (diff in 0..180) {
                    val sub = if (h.isLunar) {
                        "${candidateSolar.formatVn()} (${h.day}/${h.month} Âm lịch)"
                    } else {
                        candidateSolar.formatVn()
                    }
                    items.add(
                        UpcomingEventItem(
                            title = h.name,
                            subtitle = sub,
                            targetSolar = candidateSolar,
                            daysRemaining = diff,
                            isPersonal = false,
                            isDayOff = h.isDayOff
                        )
                    )
                }
            }
        }

        return items
            .distinctBy { upcomingDedupKey(it) }
            .sortedWith(compareBy<UpcomingEventItem> { it.daysRemaining }.thenByDescending { it.isPersonal })
            .take(5)
    }

    private fun upcomingDedupKey(item: UpcomingEventItem): String {
        val dateKey = item.targetSolar.formatIso()
        if (item.isPersonal) {
            return "personal_${item.title.trim().lowercase()}_$dateKey"
        }
        val normalized = item.title.trim().lowercase()
        val isChristmasDayAlias =
            item.targetSolar.month == 12 &&
                item.targetSolar.day == 25 &&
                !normalized.contains("đêm") &&
                (normalized.contains("giáng sinh") || normalized.contains("nôen") || normalized.contains("noel"))
        val titleKey = if (isChristmasDayAlias) "christmas_day_25_12" else normalized
        return "holiday_${titleKey}_$dateKey"
    }

    suspend fun getSearchItems(today: SolarDate): List<SearchableEventItem> {
        searchItemsCache[today]?.let { return it }
        return withContext(Dispatchers.IO) {
            searchItemsCache.getOrPut(today) {
                val list = mutableListOf<SearchableEventItem>()
                val todayLunar = getSolarToLunarCached(today)

                getOrLoadHolidayIndex().allDistinctHolidays.forEach { h ->
                    val targetSolar = if (h.isLunar) {
                        val s = VietnameseLunarCalendar.lunarToSolar(h.day, h.month, todayLunar.year, false)
                        if (s.year > 0) s else today
                    } else {
                        val maxD = VietnameseLunarCalendar.daysInSolarMonth(h.month, today.year)
                        SolarDate(h.day.coerceAtMost(maxD), h.month, today.year)
                    }
                    val dateLabel = if (h.isLunar) "${h.day}/${h.month} Âm" else "${h.day}/${h.month} Dương"
                    val subtitle = h.description.ifBlank { "Ngày lễ Việt Nam" }
                    list.add(
                        SearchableEventItem(
                            title = h.name,
                            subtitle = subtitle,
                            dateLabel = dateLabel,
                            targetSolar = targetSolar,
                            isPersonal = false,
                            isDayOff = h.isDayOff,
                            normalizedSearchText = normalizeVietnamese("${h.name} $subtitle $dateLabel")
                        )
                    )
                }

                db.getAllPersonalEvents().forEach { e ->
                    val sub = buildString {
                        if (e.timeText.isNotBlank()) append(e.timeText)
                        if (e.note.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(e.note)
                        }
                    }.ifBlank { "Sự kiện cá nhân" }
                    val dateLabel = e.solarDate.formatVn()
                    list.add(
                        SearchableEventItem(
                            title = e.title,
                            subtitle = sub,
                            dateLabel = dateLabel,
                            targetSolar = e.solarDate,
                            isPersonal = true,
                            isDayOff = false,
                            personalEvent = e,
                            normalizedSearchText = normalizeVietnamese("${e.title} $sub $dateLabel")
                        )
                    )
                }
                list
            }
        }
    }

    companion object {
        private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

        fun normalizeVietnamese(input: String): String {
            val normalized = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
            return DIACRITICS_REGEX.replace(normalized, "").replace('đ', 'd')
        }
    }
}
