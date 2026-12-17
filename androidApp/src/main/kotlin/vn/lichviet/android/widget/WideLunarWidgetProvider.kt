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

class WideLunarWidgetProvider : AppWidgetProvider() {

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
                ComponentName(context, WideLunarWidgetProvider::class.java)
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

            val views = RemoteViews(context.packageName, R.layout.widget_wide_lunar).apply {
                setInt(R.id.wide_widget_root, "setBackgroundResource", rootBg)
                setTextViewText(R.id.wide_weekday, detail.dayOfWeekName.uppercase())
                setTextColor(
                    R.id.wide_weekday,
                    Color.parseColor(if (isSunday) "#FF3B30" else "#D7261E")
                )
                setTextViewText(R.id.wide_solar_day, today.day.toString())
                setTextColor(
                    R.id.wide_solar_day,
                    Color.parseColor(if (isSunday) "#FF3B30" else "#1C1C1E")
                )
                setTextViewText(R.id.wide_month_year, "${today.month}/${today.year}")

                setTextViewText(
                    R.id.wide_lunar_title,
                    "${lunar.day} tháng ${lunar.month}${if (lunar.isLeapMonth) " (nhuận)" else ""} Âm lịch"
                )
                setTextViewText(
                    R.id.wide_folk_quality,
                    if (isHoangDao) "Hoàng Đạo" else "Hắc Đạo"
                )
                setInt(
                    R.id.wide_folk_quality,
                    "setBackgroundResource",
                    if (isHoangDao) R.drawable.widget_pill_green_soft else R.drawable.widget_pill_red_soft
                )
                setTextColor(
                    R.id.wide_folk_quality,
                    Color.parseColor(if (isHoangDao) "#1B7F4B" else "#D7261E")
                )

                setTextViewText(
                    R.id.wide_canchi_term,
                    "Ngày ${detail.canChi.dayCanChi} • Năm ${detail.canChi.yearCanChi} • ${detail.solarTerm}"
                )

                val majorBanner = festive.bannerTitle?.takeIf {
                    festive.occasion != FestiveOccasion.DEFAULT &&
                        festive.occasion != FestiveOccasion.LUNAR_MUNG1_RAM
                }

                when {
                    majorBanner != null -> {
                        setTextViewText(R.id.wide_footer_info, "★ $majorBanner")
                        setTextColor(R.id.wide_footer_info, Color.parseColor("#D7261E"))
                    }
                    holiday != null -> {
                        setTextViewText(R.id.wide_footer_info, "★ ${holiday.name}")
                        setTextColor(R.id.wide_footer_info, Color.parseColor("#D7261E"))
                    }
                    else -> {
                        val topHours = detail.auspiciousHours.joinToString(", ") {
                            it.substringBefore(" (").trim()
                        }
                        setTextViewText(R.id.wide_footer_info, "Giờ tốt: $topHours")
                        setTextColor(R.id.wide_footer_info, Color.parseColor("#B45309"))
                    }
                }

                val openIntent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    103,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.wide_widget_root, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
