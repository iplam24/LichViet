package vn.lichviet.android.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import vn.lichviet.android.data.PreferencesManager
import vn.lichviet.android.icon.DynamicIconManager
import vn.lichviet.android.widget.MonthCalendarWidgetProvider
import vn.lichviet.android.widget.SmallDayWidgetProvider
import vn.lichviet.android.widget.TodayLunarWidgetProvider
import vn.lichviet.android.widget.WideLunarWidgetProvider

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = PreferencesManager(context)
        if (prefs.dailyNotificationEnabled) {
            DailyNotificationScheduler.scheduleDaily(
                context,
                prefs.notificationHour,
                prefs.notificationMinute
            )
        }

        // Always keep midnight refresh & personal reminders scheduled
        DynamicIconManager.scheduleMidnightSync(context)
        EventReminderScheduler.rescheduleAll(context)

        // Self-heal MainActivity and keep exactly one launcher alias active
        DynamicIconManager.ensureLauncherIntegrity(context, prefs.dynamicIconEnabled)

        // Refresh all home screen widgets
        TodayLunarWidgetProvider.updateAll(context)
        SmallDayWidgetProvider.updateAll(context)
        MonthCalendarWidgetProvider.updateAll(context)
        WideLunarWidgetProvider.updateAll(context)
    }
}
