package vn.lichviet.android.notification

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import vn.lichviet.android.MainActivity
import vn.lichviet.android.data.HolidayDatabaseHelper
import vn.lichviet.android.data.PreferencesManager
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import java.util.Calendar
import java.util.TimeZone

class DailyNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = PreferencesManager(context)
        if (!prefs.dailyNotificationEnabled) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        DailyNotificationScheduler.ensureChannel(context)

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        val today = SolarDate(
            day = cal.get(Calendar.DAY_OF_MONTH),
            month = cal.get(Calendar.MONTH) + 1,
            year = cal.get(Calendar.YEAR)
        )
        val lunar = VietnameseLunarCalendar.solarToLunar(today)
        val dbHolidays = HolidayDatabaseHelper(context).getHolidaysForDate(today, lunar)
        val detail = VietnameseLunarCalendar.getDayDetail(today, dbHolidays)

        val title = "${detail.dayOfWeekName}, ${today.formatVn()}"
        val holidaySuffix = detail.holidays.firstOrNull()?.let { " • ${it.name}" } ?: ""
        val body = "Âm lịch: ${lunar.formatFull()} (${detail.canChi.dayCanChi})$holidaySuffix"

        val openIntent = Intent(context, MainActivity::class.java)
        val openPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, DailyNotificationScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1001, notification)
        DailyNotificationScheduler.scheduleDaily(
            context,
            prefs.notificationHour,
            prefs.notificationMinute
        )
    }
}
