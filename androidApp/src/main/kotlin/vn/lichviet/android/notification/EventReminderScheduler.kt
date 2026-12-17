package vn.lichviet.android.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import vn.lichviet.android.MainActivity
import vn.lichviet.android.data.HolidayDatabaseHelper
import vn.lichviet.android.data.PersonalEvent
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object EventReminderScheduler {
    const val CHANNEL_ID = "lich_viet_event_reminders"

    const val EXTRA_EVENT_ID = "event_id"
    const val EXTRA_EVENT_TITLE = "event_title"
    const val EXTRA_EVENT_NOTE = "event_note"
    const val EXTRA_EVENT_DATE = "event_date"
    const val EXTRA_EVENT_ISO = "event_iso"
    const val EXTRA_EVENT_TIME = "event_time"
    const val EXTRA_LEAD_MINUTES = "lead_minutes"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Nhắc lịch hẹn cá nhân",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo nhắc nhở lịch hẹn và sự kiện cá nhân đến giờ."
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun computeTriggerMillis(event: PersonalEvent): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
            set(Calendar.YEAR, event.solarDate.year)
            set(Calendar.MONTH, event.solarDate.month - 1)
            set(Calendar.DAY_OF_MONTH, event.solarDate.day)
            set(Calendar.HOUR_OF_DAY, event.reminderHour.coerceIn(0, 23))
            set(Calendar.MINUTE, event.reminderMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis - event.reminderLeadMinutes.coerceAtLeast(0) * 60_000L
    }

    fun schedule(context: Context, event: PersonalEvent) {
        if (!event.reminderEnabled || event.id <= 0L) {
            cancel(context, event.id)
            return
        }
        ensureChannel(context)
        val triggerMillis = computeTriggerMillis(event)
        val now = System.currentTimeMillis()
        if (triggerMillis < now - 60_000L) {
            cancel(context, event.id)
            return
        }
        val safeTrigger = triggerMillis.coerceAtLeast(now + 2_000L)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, EventReminderReceiver::class.java).apply {
            putExtra(EXTRA_EVENT_ID, event.id)
            putExtra(EXTRA_EVENT_TITLE, event.title)
            putExtra(EXTRA_EVENT_NOTE, event.note)
            putExtra(EXTRA_EVENT_DATE, event.solarDate.formatVn())
            putExtra(EXTRA_EVENT_ISO, event.solarDate.formatIso())
            putExtra(
                EXTRA_EVENT_TIME,
                String.format(Locale.US, "%02d:%02d", event.reminderHour, event.reminderMinute)
            )
            putExtra(EXTRA_LEAD_MINUTES, event.reminderLeadMinutes)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(event.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("preview_date", event.solarDate.formatIso())
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val showPendingIntent = PendingIntent.getActivity(
            context,
            requestCodeFor(event.id) + 500_000,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            val scheduledAlarmClock = runCatching {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(safeTrigger, showPendingIntent),
                    pendingIntent
                )
            }.isSuccess
            if (!scheduledAlarmClock) {
                runCatching {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pendingIntent)
                }.onFailure {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pendingIntent)
                }
            }
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pendingIntent)
        }
    }

    fun cancel(context: Context, eventId: Long) {
        if (eventId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, EventReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(eventId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun rescheduleAll(context: Context) {
        val events = HolidayDatabaseHelper(context).getEventsWithActiveReminders()
        events.forEach { schedule(context, it) }
    }

    private fun requestCodeFor(eventId: Long): Int = 30_000 + (eventId % 100_000L).toInt()
}
