package vn.lichviet.android.data

import android.content.Context

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("lich_viet_prefs", Context.MODE_PRIVATE)

    var dailyNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_ENABLED, value).apply()

    var notificationHour: Int
        get() = prefs.getInt(KEY_NOTIF_HOUR, 7)
        set(value) = prefs.edit().putInt(KEY_NOTIF_HOUR, value).apply()

    var notificationMinute: Int
        get() = prefs.getInt(KEY_NOTIF_MINUTE, 0)
        set(value) = prefs.edit().putInt(KEY_NOTIF_MINUTE, value).apply()

    var dynamicIconEnabled: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_ICON, false)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_ICON, value).apply()

    var splashEnabled: Boolean
        get() = prefs.getBoolean(KEY_SPLASH_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SPLASH_ENABLED, value).apply()

    var showFolkCalendar: Boolean
        get() = prefs.getBoolean(KEY_SHOW_FOLK_CALENDAR, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_FOLK_CALENDAR, value).apply()

    var showAuspiciousHours: Boolean
        get() = prefs.getBoolean(KEY_SHOW_AUSPICIOUS_HOURS, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_AUSPICIOUS_HOURS, value).apply()

    var lastSyncTimeMillis: Long
        get() = prefs.getLong(KEY_LAST_SYNC, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SYNC, value).apply()

    var lastUpdateCheckMillis: Long
        get() = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_UPDATE_CHECK, value).apply()

    var skippedUpdateVersion: String
        get() = prefs.getString(KEY_SKIPPED_UPDATE_VERSION, "") ?: ""
        set(value) = prefs.edit().putString(KEY_SKIPPED_UPDATE_VERSION, value).apply()

    companion object {
        private const val KEY_NOTIF_ENABLED = "daily_notif_enabled"
        private const val KEY_NOTIF_HOUR = "notif_hour"
        private const val KEY_NOTIF_MINUTE = "notif_minute"
        private const val KEY_DYNAMIC_ICON = "dynamic_icon_enabled"
        private const val KEY_SPLASH_ENABLED = "splash_enabled"
        private const val KEY_SHOW_FOLK_CALENDAR = "show_folk_calendar"
        private const val KEY_SHOW_AUSPICIOUS_HOURS = "show_auspicious_hours"
        private const val KEY_LAST_SYNC = "last_sync_millis"
        private const val KEY_LAST_UPDATE_CHECK = "last_update_check_millis"
        private const val KEY_SKIPPED_UPDATE_VERSION = "skipped_update_version"
    }
}
