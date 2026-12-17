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

class EventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        EventReminderScheduler.ensureChannel(context)

        val eventId = intent.getLongExtra(EventReminderScheduler.EXTRA_EVENT_ID, 0L)
        val rawTitle = intent.getStringExtra(EventReminderScheduler.EXTRA_EVENT_TITLE).orEmpty()
            .ifBlank { "Lịch hẹn cá nhân" }
        val note = intent.getStringExtra(EventReminderScheduler.EXTRA_EVENT_NOTE).orEmpty()
        val dateText = intent.getStringExtra(EventReminderScheduler.EXTRA_EVENT_DATE).orEmpty()
        val isoDate = intent.getStringExtra(EventReminderScheduler.EXTRA_EVENT_ISO).orEmpty()
        val timeText = intent.getStringExtra(EventReminderScheduler.EXTRA_EVENT_TIME).orEmpty()
        val leadMinutes = intent.getIntExtra(EventReminderScheduler.EXTRA_LEAD_MINUTES, 0)

        val title = when (leadMinutes) {
            15 -> "$rawTitle (còn 15 phút)"
            60 -> "$rawTitle (còn 1 giờ)"
            1440 -> "$rawTitle (ngày mai)"
            else -> "Nhắc lịch: $rawTitle"
        }

        val body = buildString {
            if (timeText.isNotBlank()) append(timeText)
            if (dateText.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(dateText)
            }
            if (note.isNotBlank()) {
                if (isNotEmpty()) append(" — ")
                append(note)
            }
        }.ifBlank { "Đã đến giờ lịch hẹn của bạn." }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            if (isoDate.isNotBlank()) {
                putExtra("preview_date", isoDate)
            }
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            200 + (eventId % 10_000L).toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, EventReminderScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context)
            .notify(2000 + (eventId % 10_000L).toInt(), notification)
    }
}
