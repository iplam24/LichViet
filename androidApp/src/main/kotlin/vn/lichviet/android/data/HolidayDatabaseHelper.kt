package vn.lichviet.android.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import vn.lichviet.shared.HolidayType
import vn.lichviet.shared.LunarDate
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseHoliday
import vn.lichviet.shared.VietnameseHolidays

/**
 * Offline SQLite database for Vietnamese holidays (pre-seeded),
 * synced public calendar events, and user personal events.
 */
class HolidayDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_HOLIDAYS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                is_lunar INTEGER NOT NULL,
                day INTEGER NOT NULL,
                month INTEGER NOT NULL,
                year INTEGER NOT NULL DEFAULT 0,
                holiday_type TEXT NOT NULL,
                is_day_off INTEGER NOT NULL DEFAULT 0,
                source TEXT NOT NULL DEFAULT 'offline',
                UNIQUE(name, is_lunar, day, month, year, source) ON CONFLICT REPLACE
            )
            """.trimIndent()
        )
        createPersonalEventsTable(db)
        seedOfflineHolidays(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Non-destructive upgrade: preserve existing holidays, synced online events, and personal events
        if (oldVersion < 2) {
            createPersonalEventsTable(db)
        } else if (oldVersion < 3) {
            db.execSQL("ALTER TABLE $TABLE_PERSONAL_EVENTS ADD COLUMN reminder_enabled INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE $TABLE_PERSONAL_EVENTS ADD COLUMN reminder_hour INTEGER NOT NULL DEFAULT 8")
            db.execSQL("ALTER TABLE $TABLE_PERSONAL_EVENTS ADD COLUMN reminder_minute INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE $TABLE_PERSONAL_EVENTS ADD COLUMN reminder_lead_minutes INTEGER NOT NULL DEFAULT 0")
        }
    }

    private fun createPersonalEventsTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_PERSONAL_EVENTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                solar_day INTEGER NOT NULL,
                solar_month INTEGER NOT NULL,
                solar_year INTEGER NOT NULL,
                time_text TEXT NOT NULL DEFAULT '',
                created_at INTEGER NOT NULL DEFAULT 0,
                reminder_enabled INTEGER NOT NULL DEFAULT 0,
                reminder_hour INTEGER NOT NULL DEFAULT 8,
                reminder_minute INTEGER NOT NULL DEFAULT 0,
                reminder_lead_minutes INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS idx_personal_events_date
            ON $TABLE_PERSONAL_EVENTS (solar_year, solar_month, solar_day)
            """.trimIndent()
        )
    }

    private fun seedOfflineHolidays(db: SQLiteDatabase) {
        db.beginTransaction()
        try {
            for (h in VietnameseHolidays.defaultHolidays) {
                val values = ContentValues().apply {
                    put("name", h.name)
                    put("description", h.description)
                    put("is_lunar", if (h.isLunar) 1 else 0)
                    put("day", h.day)
                    put("month", h.month)
                    put("year", 0) // recurring every year
                    put("holiday_type", h.type.name)
                    put("is_day_off", if (h.isDayOff) 1 else 0)
                    put("source", "offline")
                }
                db.insertWithOnConflict(TABLE_HOLIDAYS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun replaceOnlinePublicEvents(events: List<OnlinePublicEvent>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_HOLIDAYS, "source = ?", arrayOf(SOURCE_ONLINE))
            for (event in events) {
                val values = ContentValues().apply {
                    put("name", event.name)
                    put("description", event.description)
                    put("is_lunar", 0)
                    put("day", event.solarDate.day)
                    put("month", event.solarDate.month)
                    put("year", event.solarDate.year)
                    put("holiday_type", HolidayType.ONLINE_PUBLIC.name)
                    put("is_day_off", 0)
                    put("source", SOURCE_ONLINE)
                }
                db.insertWithOnConflict(TABLE_HOLIDAYS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getHolidaysForDate(solar: SolarDate, lunar: LunarDate): List<VietnameseHoliday> {
        val result = mutableListOf<VietnameseHoliday>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            """
            SELECT name, description, is_lunar, day, month, holiday_type, is_day_off, source
            FROM $TABLE_HOLIDAYS
            WHERE (is_lunar = 0 AND day = ? AND month = ? AND (year = 0 OR year = ?))
               OR (is_lunar = 1 AND day = ? AND month = ? AND ? = 0)
            ORDER BY is_day_off DESC, source ASC
            """.trimIndent(),
            arrayOf(
                solar.day.toString(),
                solar.month.toString(),
                solar.year.toString(),
                lunar.day.toString(),
                lunar.month.toString(),
                if (lunar.isLeapMonth) "1" else "0"
            )
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                val typeStr = c.getString(5)
                val type = runCatching { HolidayType.valueOf(typeStr) }
                    .getOrDefault(HolidayType.SOLAR_PUBLIC)
                result.add(
                    VietnameseHoliday(
                        name = c.getString(0),
                        description = c.getString(1),
                        isLunar = c.getInt(2) == 1,
                        day = c.getInt(3),
                        month = c.getInt(4),
                        type = type,
                        isDayOff = c.getInt(6) == 1,
                        source = c.getString(7)
                    )
                )
            }
        }
        return result.distinctBy { it.name.lowercase() }
    }

    fun getAllHolidays(): List<VietnameseHoliday> {
        return getAllHolidayEntries()
            .map { it.holiday }
            .distinctBy { "${it.name.lowercase()}_${it.isLunar}_${it.day}_${it.month}" }
    }

    fun getAllHolidayEntries(): List<HolidayEntry> {
        val result = mutableListOf<HolidayEntry>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            """
            SELECT name, description, is_lunar, day, month, year, holiday_type, is_day_off, source
            FROM $TABLE_HOLIDAYS
            ORDER BY is_day_off DESC, is_lunar ASC, month ASC, day ASC, source ASC
            """.trimIndent(),
            null
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                val typeStr = c.getString(6)
                val type = runCatching { HolidayType.valueOf(typeStr) }
                    .getOrDefault(HolidayType.SOLAR_PUBLIC)
                result.add(
                    HolidayEntry(
                        holiday = VietnameseHoliday(
                            name = c.getString(0),
                            description = c.getString(1),
                            isLunar = c.getInt(2) == 1,
                            day = c.getInt(3),
                            month = c.getInt(4),
                            type = type,
                            isDayOff = c.getInt(7) == 1,
                            source = c.getString(8)
                        ),
                        year = c.getInt(5)
                    )
                )
            }
        }
        return result
    }

    // --- Personal Events CRUD ---

    fun insertPersonalEvent(event: PersonalEvent): Long {
        val values = ContentValues().apply {
            put("title", event.title.trim())
            put("note", event.note.trim())
            put("solar_day", event.solarDate.day)
            put("solar_month", event.solarDate.month)
            put("solar_year", event.solarDate.year)
            put("time_text", event.timeText.trim())
            put("created_at", System.currentTimeMillis())
            put("reminder_enabled", if (event.reminderEnabled) 1 else 0)
            put("reminder_hour", event.reminderHour)
            put("reminder_minute", event.reminderMinute)
            put("reminder_lead_minutes", event.reminderLeadMinutes)
        }
        return writableDatabase.insert(TABLE_PERSONAL_EVENTS, null, values)
    }

    fun updatePersonalEvent(event: PersonalEvent): Int {
        val values = ContentValues().apply {
            put("title", event.title.trim())
            put("note", event.note.trim())
            put("solar_day", event.solarDate.day)
            put("solar_month", event.solarDate.month)
            put("solar_year", event.solarDate.year)
            put("time_text", event.timeText.trim())
            put("reminder_enabled", if (event.reminderEnabled) 1 else 0)
            put("reminder_hour", event.reminderHour)
            put("reminder_minute", event.reminderMinute)
            put("reminder_lead_minutes", event.reminderLeadMinutes)
        }
        return writableDatabase.update(
            TABLE_PERSONAL_EVENTS,
            values,
            "id = ?",
            arrayOf(event.id.toString())
        )
    }

    fun deletePersonalEvent(id: Long): Int {
        return writableDatabase.delete(
            TABLE_PERSONAL_EVENTS,
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun getPersonalEventsForDate(solar: SolarDate): List<PersonalEvent> {
        val result = mutableListOf<PersonalEvent>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT $PERSONAL_EVENT_COLUMNS
            FROM $TABLE_PERSONAL_EVENTS
            WHERE solar_day = ? AND solar_month = ? AND solar_year = ?
            ORDER BY CASE WHEN time_text = '' THEN 0 ELSE 1 END, time_text ASC, id ASC
            """.trimIndent(),
            arrayOf(solar.day.toString(), solar.month.toString(), solar.year.toString())
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                result.add(readPersonalEvent(c))
            }
        }
        return result
    }

    fun getPersonalEventsForMonth(month: Int, year: Int): Map<Int, List<PersonalEvent>> {
        val result = mutableMapOf<Int, MutableList<PersonalEvent>>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT $PERSONAL_EVENT_COLUMNS
            FROM $TABLE_PERSONAL_EVENTS
            WHERE solar_month = ? AND solar_year = ?
            ORDER BY solar_day ASC, time_text ASC, id ASC
            """.trimIndent(),
            arrayOf(month.toString(), year.toString())
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                val event = readPersonalEvent(c)
                result.getOrPut(event.solarDate.day) { mutableListOf() }.add(event)
            }
        }
        return result
    }

    fun getUpcomingPersonalEvents(fromSolar: SolarDate, limit: Int = 20): List<PersonalEvent> {
        val fromKey = fromSolar.year * 10000 + fromSolar.month * 100 + fromSolar.day
        val result = mutableListOf<PersonalEvent>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT $PERSONAL_EVENT_COLUMNS
            FROM $TABLE_PERSONAL_EVENTS
            WHERE (solar_year * 10000 + solar_month * 100 + solar_day) >= ?
            ORDER BY solar_year ASC, solar_month ASC, solar_day ASC, time_text ASC
            LIMIT ?
            """.trimIndent(),
            arrayOf(fromKey.toString(), limit.toString())
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                result.add(readPersonalEvent(c))
            }
        }
        return result
    }

    fun getAllPersonalEvents(): List<PersonalEvent> {
        val result = mutableListOf<PersonalEvent>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT $PERSONAL_EVENT_COLUMNS
            FROM $TABLE_PERSONAL_EVENTS
            ORDER BY solar_year DESC, solar_month DESC, solar_day DESC, time_text ASC
            """.trimIndent(),
            null
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                result.add(readPersonalEvent(c))
            }
        }
        return result
    }

    fun getEventsWithActiveReminders(): List<PersonalEvent> {
        val result = mutableListOf<PersonalEvent>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT $PERSONAL_EVENT_COLUMNS
            FROM $TABLE_PERSONAL_EVENTS
            WHERE reminder_enabled = 1
            ORDER BY solar_year ASC, solar_month ASC, solar_day ASC, reminder_hour ASC, reminder_minute ASC
            """.trimIndent(),
            null
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                result.add(readPersonalEvent(c))
            }
        }
        return result
    }

    private fun readPersonalEvent(c: android.database.Cursor): PersonalEvent = PersonalEvent(
        id = c.getLong(0),
        title = c.getString(1),
        note = c.getString(2),
        solarDate = SolarDate(c.getInt(3), c.getInt(4), c.getInt(5)),
        timeText = c.getString(6),
        reminderEnabled = c.getInt(7) == 1,
        reminderHour = c.getInt(8),
        reminderMinute = c.getInt(9),
        reminderLeadMinutes = c.getInt(10)
    )

    companion object {
        private const val DB_NAME = "lich_viet_offline.db"
        private const val DB_VERSION = 3
        private const val TABLE_HOLIDAYS = "holidays"
        private const val TABLE_PERSONAL_EVENTS = "personal_events"
        private const val PERSONAL_EVENT_COLUMNS =
            "id, title, note, solar_day, solar_month, solar_year, time_text, reminder_enabled, reminder_hour, reminder_minute, reminder_lead_minutes"
        const val SOURCE_ONLINE = "google_public_ics"
    }
}

data class HolidayEntry(
    val holiday: VietnameseHoliday,
    val year: Int
)

data class OnlinePublicEvent(
    val name: String,
    val description: String,
    val solarDate: SolarDate
)

data class PersonalEvent(
    val id: Long = 0L,
    val title: String,
    val note: String = "",
    val solarDate: SolarDate,
    val timeText: String = "",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val reminderLeadMinutes: Int = 0
)
