package vn.lichviet.android.icon

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import vn.lichviet.android.notification.BootReceiver
import vn.lichviet.android.ui.theme.FestiveOccasion
import vn.lichviet.android.ui.theme.FestiveThemeResolver
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import java.util.Calendar
import java.util.TimeZone

/**
 * Safely switches launcher activity-alias between DefaultAlias, DayAlias1..DayAlias31,
 * and dedicated festive holiday aliases (Tết, 30/4, 2/9, Trung Thu, Giỗ Tổ).
 * MainActivity itself is NEVER disabled so the app can always be opened from widgets,
 * notifications, or any active launcher alias without losing the launcher entry.
 */
object DynamicIconManager {

    const val ACTION_MIDNIGHT_REFRESH = "vn.lichviet.android.ACTION_MIDNIGHT_REFRESH"
    private const val MIDNIGHT_REQUEST_CODE = 2027

    private val FESTIVE_ALIASES = listOf(
        "FestiveTetAlias",
        "Festive304Alias",
        "Festive29Alias",
        "FestiveTrungThuAlias",
        "FestiveGioToAlias"
    )

    /**
     * Self-heals launcher state on app launch, update, or boot:
     * 1. Re-enables MainActivity if an older version previously disabled it.
     * 2. Ensures exactly ONE launcher alias is enabled (no missing icon and no duplicate icons).
     */
    fun ensureLauncherIntegrity(context: Context, dynamicIconEnabled: Boolean) {
        val pm = context.packageManager
        val pkg = context.packageName
        val mainActivity = ComponentName(pkg, "$pkg.MainActivity")
        if (pm.getComponentEnabledSetting(mainActivity) == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
            pm.setComponentEnabledSetting(
                mainActivity,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
        }
        if (dynamicIconEnabled) {
            syncTodayIcon(context)
        } else {
            restoreDefaultIcon(context)
        }
    }

    fun syncTodayIcon(context: Context) {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        val today = SolarDate(
            day = cal.get(Calendar.DAY_OF_MONTH).coerceIn(1, 31),
            month = cal.get(Calendar.MONTH) + 1,
            year = cal.get(Calendar.YEAR)
        )
        val lunar = VietnameseLunarCalendar.solarToLunar(today)
        val festiveAlias = when (FestiveThemeResolver.resolve(today, lunar).occasion) {
            FestiveOccasion.TET_NGUYEN_DAN -> "FestiveTetAlias"
            FestiveOccasion.REUNIFICATION_30_4 -> "Festive304Alias"
            FestiveOccasion.NATIONAL_DAY_2_9 -> "Festive29Alias"
            FestiveOccasion.TRUNG_THU -> "FestiveTrungThuAlias"
            FestiveOccasion.GIO_TO_HUNG_VUONG -> "FestiveGioToAlias"
            else -> null
        }

        if (festiveAlias != null) {
            applyFestiveAlias(context, festiveAlias)
        } else {
            applyDayAlias(context, today.day)
        }
    }

    fun applyDayAlias(context: Context, dayOfMonth: Int) {
        val safeDay = dayOfMonth.coerceIn(1, 31)
        val activeAlias = "DayAlias$safeDay"
        activateSingleAlias(context, activeAlias)
    }

    private fun applyFestiveAlias(context: Context, aliasName: String) {
        activateSingleAlias(context, aliasName)
    }

    fun restoreDefaultIcon(context: Context) {
        activateSingleAlias(context, "DefaultAlias")
    }

    private fun activateSingleAlias(context: Context, targetAlias: String) {
        val pm = context.packageManager
        val pkg = context.packageName
        val targetComponent = ComponentName(pkg, "$pkg.$targetAlias")

        // 1. Enable the target alias FIRST so the launcher never sees 0 enabled icons.
        setComponentStateIfChanged(pm, targetComponent, PackageManager.COMPONENT_ENABLED_STATE_ENABLED)

        // 2. Disable DefaultAlias if not target.
        if (targetAlias != "DefaultAlias") {
            setComponentStateIfChanged(
                pm,
                ComponentName(pkg, "$pkg.DefaultAlias"),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            )
        }

        // 3. Disable all other day aliases.
        for (d in 1..31) {
            val alias = "DayAlias$d"
            if (alias == targetAlias) continue
            setComponentStateIfChanged(
                pm,
                ComponentName(pkg, "$pkg.$alias"),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            )
        }

        // 4. Disable all other festive aliases.
        for (alias in FESTIVE_ALIASES) {
            if (alias == targetAlias) continue
            setComponentStateIfChanged(
                pm,
                ComponentName(pkg, "$pkg.$alias"),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            )
        }
    }

    /**
     * Schedules a daily midnight refresh (00:01 Asia/Ho_Chi_Minh) independent of
     * daily notifications, ensuring dynamic icon and widgets update across day changes.
     */
    fun scheduleMidnightSync(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, BootReceiver::class.java).apply {
            action = ACTION_MIDNIGHT_REFRESH
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            MIDNIGHT_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun setComponentStateIfChanged(
        pm: PackageManager,
        component: ComponentName,
        desiredState: Int
    ) {
        if (pm.getComponentEnabledSetting(component) != desiredState) {
            pm.setComponentEnabledSetting(
                component,
                desiredState,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}
