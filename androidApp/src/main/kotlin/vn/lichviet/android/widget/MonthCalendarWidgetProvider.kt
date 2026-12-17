package vn.lichviet.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.RemoteViews
import vn.lichviet.android.MainActivity
import vn.lichviet.android.R
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import java.util.Calendar
import java.util.TimeZone

class MonthCalendarWidgetProvider : AppWidgetProvider() {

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
        private val CELL_IDS = intArrayOf(
            R.id.w_day_0, R.id.w_day_1, R.id.w_day_2, R.id.w_day_3, R.id.w_day_4, R.id.w_day_5, R.id.w_day_6,
            R.id.w_day_7, R.id.w_day_8, R.id.w_day_9, R.id.w_day_10, R.id.w_day_11, R.id.w_day_12, R.id.w_day_13,
            R.id.w_day_14, R.id.w_day_15, R.id.w_day_16, R.id.w_day_17, R.id.w_day_18, R.id.w_day_19, R.id.w_day_20,
            R.id.w_day_21, R.id.w_day_22, R.id.w_day_23, R.id.w_day_24, R.id.w_day_25, R.id.w_day_26, R.id.w_day_27,
            R.id.w_day_28, R.id.w_day_29, R.id.w_day_30, R.id.w_day_31, R.id.w_day_32, R.id.w_day_33, R.id.w_day_34,
            R.id.w_day_35, R.id.w_day_36, R.id.w_day_37, R.id.w_day_38, R.id.w_day_39, R.id.w_day_40, R.id.w_day_41
        )

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, MonthCalendarWidgetProvider::class.java)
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
            val detail = VietnameseLunarCalendar.getDayDetail(today)
            val todayLunar = detail.lunar
            val daysInMonth = VietnameseLunarCalendar.daysInSolarMonth(today.month, today.year)
            val firstJd = VietnameseLunarCalendar.jdFromDate(1, today.month, today.year)
            // Monday = 0 .. Sunday = 6
            val firstOffset = (VietnameseLunarCalendar.getDayOfWeekIndex(firstJd) + 6) % 7
            val needsSixRows = firstOffset + daysInMonth > 35

            val views = RemoteViews(context.packageName, R.layout.widget_month_calendar).apply {
                setTextViewText(R.id.month_widget_title, "Tháng ${today.month}, ${today.year}")
                setTextViewText(
                    R.id.month_widget_subtitle,
                    "Âm ${todayLunar.day}/${todayLunar.month}${if (todayLunar.isLeapMonth) "N" else ""} • ${detail.canChi.yearCanChi}"
                )
                setViewVisibility(R.id.month_week_row_5, if (needsSixRows) View.VISIBLE else View.GONE)

                val visibleCells = if (needsSixRows) 42 else 35
                for (i in 0 until visibleCells) {
                    val cellId = CELL_IDS[i]
                    val dayNum = i - firstOffset + 1
                    if (dayNum in 1..daysInMonth) {
                        val solar = SolarDate(dayNum, today.month, today.year)
                        val lunar = VietnameseLunarCalendar.solarToLunar(solar)
                        val isToday = dayNum == today.day
                        val isSunday = (i % 7) == 6
                        val isLunarHighlight = lunar.day == 1 || lunar.day == 15
                        val solarStr = dayNum.toString()
                        val lunarShort = if (lunar.day == 1) "${lunar.day}/${lunar.month}" else "${lunar.day}"

                        val fullText = "$solarStr\n$lunarShort"
                        val spannable = SpannableString(fullText).apply {
                            val solarEnd = solarStr.length
                            val lunarStart = solarEnd + 1
                            val totalLen = fullText.length

                            val solarColor = when {
                                isToday -> Color.WHITE
                                isSunday -> Color.parseColor("#FF3B30")
                                else -> Color.parseColor("#1C1C1E")
                            }
                            val lunarColor = when {
                                isToday -> Color.parseColor("#FFE4E2")
                                isLunarHighlight -> Color.parseColor("#FF3B30")
                                else -> Color.parseColor("#8E8E93")
                            }

                            setSpan(StyleSpan(Typeface.BOLD), 0, solarEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            setSpan(ForegroundColorSpan(solarColor), 0, solarEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            setSpan(RelativeSizeSpan(0.68f), lunarStart, totalLen, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            setSpan(ForegroundColorSpan(lunarColor), lunarStart, totalLen, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        }

                        setTextViewText(cellId, spannable)
                        if (isToday) {
                            setInt(cellId, "setBackgroundResource", R.drawable.widget_today_cell_bg)
                        } else {
                            setInt(cellId, "setBackgroundColor", Color.TRANSPARENT)
                        }
                    } else {
                        setTextViewText(cellId, "")
                        setInt(cellId, "setBackgroundColor", Color.TRANSPARENT)
                    }
                }

                val openIntent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    102,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.month_widget_root, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
