package vn.lichviet.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import vn.lichviet.android.MainActivity
import vn.lichviet.android.R
import vn.lichviet.android.ui.theme.FestiveOccasion
import vn.lichviet.android.ui.theme.FestiveThemeResolver
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import java.util.Calendar
import java.util.TimeZone

class SmallDayWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_DATE_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED ||
            intent.action == Intent.ACTION_TIME_CHANGED
        ) {
            updateAll(context)
        }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, SmallDayWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
            val today = SolarDate(
                day = cal.get(Calendar.DAY_OF_MONTH),
                month = cal.get(Calendar.MONTH) + 1,
                year = cal.get(Calendar.YEAR)
            )
            val jd = VietnameseLunarCalendar.jdFromDate(today.day, today.month, today.year)
            val lunar = VietnameseLunarCalendar.solarToLunar(today)
            val occasion = FestiveThemeResolver.resolve(today, lunar).occasion
            val dayOfWeekIdx = VietnameseLunarCalendar.getDayOfWeekIndex(jd)
            val isSunday = dayOfWeekIdx == 0
            val weekdayShort = when (dayOfWeekIdx) {
                0 -> "CN"
                1 -> "T2"
                2 -> "T3"
                3 -> "T4"
                4 -> "T5"
                5 -> "T6"
                else -> "T7"
            }

            val rootBg = when (occasion) {
                FestiveOccasion.TET_NGUYEN_DAN,
                FestiveOccasion.REUNIFICATION_30_4,
                FestiveOccasion.NATIONAL_DAY_2_9,
                FestiveOccasion.GIO_TO_HUNG_VUONG -> R.drawable.widget_bg_festive_warm
                else -> R.drawable.widget_bg
            }

            val headerBg = when (occasion) {
                FestiveOccasion.TRUNG_THU -> R.drawable.widget_header_indigo_bg
                FestiveOccasion.GIO_TO_HUNG_VUONG -> R.drawable.widget_header_gold_bg
                else -> R.drawable.widget_small_header_bg
            }

            val solarColor = when {
                occasion == FestiveOccasion.TET_NGUYEN_DAN ||
                    occasion == FestiveOccasion.REUNIFICATION_30_4 ||
                    occasion == FestiveOccasion.NATIONAL_DAY_2_9 -> "#D32F2F"
                occasion == FestiveOccasion.TRUNG_THU -> "#312E81"
                occasion == FestiveOccasion.GIO_TO_HUNG_VUONG -> "#92400E"
                isSunday -> "#FF3B30"
                else -> "#1C1C1E"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_small_day).apply {
                setInt(R.id.small_widget_root, "setBackgroundResource", rootBg)
                setInt(R.id.small_widget_header, "setBackgroundResource", headerBg)
                setTextViewText(R.id.small_widget_header, "$weekdayShort • TH${today.month}")
                setTextViewText(R.id.small_widget_solar_day, today.day.toString())
                setTextColor(R.id.small_widget_solar_day, Color.parseColor(solarColor))
                setTextViewText(
                    R.id.small_widget_lunar,
                    "${lunar.day}/${lunar.month}${if (lunar.isLeapMonth) "N" else ""} ÂL"
                )

                val openIntent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    101,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.small_widget_root, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
