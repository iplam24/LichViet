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
import vn.lichviet.android.data.HolidayDatabaseHelper
import vn.lichviet.android.ui.theme.FestiveOccasion
import vn.lichviet.android.ui.theme.FestiveThemeResolver
import vn.lichviet.shared.FolkDayQuality
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import java.util.Calendar
import java.util.TimeZone

class TodayLunarWidgetProvider : AppWidgetProvider() {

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
                ComponentName(context, TodayLunarWidgetProvider::class.java)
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
            val lunar = VietnameseLunarCalendar.solarToLunar(today)
            val holidays = HolidayDatabaseHelper(context).getHolidaysForDate(today, lunar)
            val detail = VietnameseLunarCalendar.getDayDetail(today, holidays)
            val festive = FestiveThemeResolver.resolve(today, lunar, detail.canChi.yearCanChi)
            val isSunday = detail.dayOfWeekIndex == 0
            val isHoangDao = detail.folkInfo.quality == FolkDayQuality.HOANG_DAO
            val holiday = detail.holidays.firstOrNull()

            val rootBg = when (festive.occasion) {
                FestiveOccasion.TET_NGUYEN_DAN,
                FestiveOccasion.REUNIFICATION_30_4,
                FestiveOccasion.NATIONAL_DAY_2_9,
                FestiveOccasion.GIO_TO_HUNG_VUONG -> R.drawable.widget_bg_festive_warm
                else -> R.drawable.widget_bg
            }

            val views = RemoteViews(context.packageName, R.layout.widget_today_lunar).apply {
                setInt(R.id.widget_root, "setBackgroundResource", rootBg)
                setTextViewText(R.id.widget_weekday, detail.dayOfWeekName.uppercase())
                setInt(
                    R.id.widget_weekday,
                    "setBackgroundResource",
                    if (isSunday) R.drawable.widget_pill_red_solid else R.drawable.widget_pill_red_soft
                )
                setTextColor(
                    R.id.widget_weekday,
                    if (isSunday) Color.WHITE else Color.parseColor("#D7261E")
                )

                setTextViewText(R.id.widget_solar_month_year, "Thg ${today.month}, ${today.year}")
                setTextViewText(R.id.widget_solar_day, today.day.toString())
                setTextColor(
                    R.id.widget_solar_day,
                    Color.parseColor(if (isSunday) "#FF3B30" else "#1C1C1E")
                )

                setTextViewText(
                    R.id.widget_lunar_date,
                    "Âm ${lunar.day}/${lunar.month}${if (lunar.isLeapMonth) "N" else ""}"
                )

                setTextViewText(
                    R.id.widget_folk_quality,
                    if (isHoangDao) "Hoàng Đạo" else "Hắc Đạo"
                )
                setInt(
                    R.id.widget_folk_quality,
                    "setBackgroundResource",
                    if (isHoangDao) R.drawable.widget_pill_green_soft else R.drawable.widget_pill_red_soft
                )
                setTextColor(
                    R.id.widget_folk_quality,
                    Color.parseColor(if (isHoangDao) "#1B7F4B" else "#D7261E")
                )

                val majorBanner = festive.bannerTitle?.takeIf {
                    festive.occasion != FestiveOccasion.DEFAULT &&
                        festive.occasion != FestiveOccasion.LUNAR_MUNG1_RAM
                }

                when {
                    majorBanner != null -> {
                        setTextViewText(R.id.widget_canchi_holiday, majorBanner)
                        setTextColor(R.id.widget_canchi_holiday, Color.parseColor("#D7261E"))
                    }
                    holiday != null -> {
                        setTextViewText(R.id.widget_canchi_holiday, holiday.name)
                        setTextColor(R.id.widget_canchi_holiday, Color.parseColor("#D7261E"))
                    }
                    else -> {
                        setTextViewText(
                            R.id.widget_canchi_holiday,
                            "Ngày ${detail.canChi.dayCanChi} • ${detail.canChi.yearCanChi}"
                        )
                        setTextColor(R.id.widget_canchi_holiday, Color.parseColor("#6C6C70"))
                    }
                }

                val openIntent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
