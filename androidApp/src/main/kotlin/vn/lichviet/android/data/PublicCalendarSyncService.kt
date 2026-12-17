package vn.lichviet.android.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.lichviet.shared.SolarDate
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fetches real, public, no-auth Vietnamese holiday calendar in iCalendar (.ics) format
 * from Google Calendar's official public Vietnamese Holidays feed.
 */
object PublicCalendarSyncService {

    const val PUBLIC_VN_HOLIDAYS_ICS_URL =
        "https://calendar.google.com/calendar/ical/vi.vietnamese%23holiday%40group.v.calendar.google.com/public/basic.ics"

    suspend fun fetchPublicVietnameseHolidays(): Result<List<OnlinePublicEvent>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(PUBLIC_VN_HOLIDAYS_ICS_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    setRequestProperty("Accept", "text/calendar")
                }
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) {
                        error("HTTP $code khi tải lịch công khai")
                    }
                    val rawText = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8))
                        .use { it.readText() }
                    parseIcsEvents(rawText)
                } finally {
                    connection.disconnect()
                }
            }
        }

    internal fun parseIcsEvents(icsContent: String): List<OnlinePublicEvent> {
        val unfolded = icsContent
            .replace("\r\n ", "")
            .replace("\r\n\t", "")
            .replace("\n ", "")
            .replace("\n\t", "")

        val events = mutableListOf<OnlinePublicEvent>()
        var inEvent = false
        var summary: String? = null
        var description: String? = null
        var dtStart: SolarDate? = null

        for (rawLine in unfolded.lineSequence()) {
            val line = rawLine.trim()
            when {
                line == "BEGIN:VEVENT" -> {
                    inEvent = true
                    summary = null
                    description = null
                    dtStart = null
                }
                line == "END:VEVENT" -> {
                    if (inEvent && summary != null && dtStart != null) {
                        events.add(
                            OnlinePublicEvent(
                                name = unescapeIcs(summary!!),
                                description = unescapeIcs(description ?: "Nguồn công khai Google Calendar"),
                                solarDate = dtStart!!
                            )
                        )
                    }
                    inEvent = false
                }
                inEvent && line.startsWith("SUMMARY") -> {
                    summary = line.substringAfter(":", "")
                }
                inEvent && line.startsWith("DESCRIPTION") -> {
                    description = line.substringAfter(":", "")
                }
                inEvent && line.startsWith("DTSTART") -> {
                    val value = line.substringAfter(":", "")
                    if (value.length >= 8) {
                        val y = value.substring(0, 4).toIntOrNull()
                        val m = value.substring(4, 6).toIntOrNull()
                        val d = value.substring(6, 8).toIntOrNull()
                        if (y != null && m != null && d != null) {
                            dtStart = SolarDate(d, m, y)
                        }
                    }
                }
            }
        }
        return events
    }

    private fun unescapeIcs(value: String): String =
        value.replace("\\n", "\n")
            .replace("\\,", ",")
            .replace("\\;", ";")
            .replace("\\\\", "\\")
            .trim()
}
