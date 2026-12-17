package vn.lichviet.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.lichviet.android.data.CalendarDataCache
import vn.lichviet.android.data.PersonalEvent
import vn.lichviet.android.ui.components.IosFixedNavHeader
import vn.lichviet.android.ui.components.IosGroupedCard
import vn.lichviet.android.ui.components.IosHairlineDivider
import vn.lichviet.android.ui.components.IosSectionHeader
import vn.lichviet.android.ui.components.QuickDatePickerDialog
import vn.lichviet.android.ui.components.noBreakCanChi
import vn.lichviet.android.ui.theme.CardWhite
import vn.lichviet.android.ui.theme.CoralRedSoft
import vn.lichviet.android.ui.theme.HairlineDivider
import vn.lichviet.android.ui.theme.InkPrimary
import vn.lichviet.android.ui.theme.InkSecondary
import vn.lichviet.android.ui.theme.InkTertiary
import vn.lichviet.android.ui.theme.IosBackground
import vn.lichviet.android.ui.theme.IosBlue
import vn.lichviet.android.ui.theme.IosBlueSoft
import vn.lichviet.android.ui.theme.IosGreen
import vn.lichviet.android.ui.theme.LocalFestiveTheme
import vn.lichviet.android.ui.theme.SoftBorder
import vn.lichviet.android.ui.theme.WarmGold
import vn.lichviet.android.ui.theme.WarmGoldSoft
import vn.lichviet.shared.DayDetail
import vn.lichviet.shared.FolkDayQuality
import vn.lichviet.shared.LunarDate
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import kotlin.math.abs

private enum class ToolsSegment(val label: String) {
    CONVERTER("Đổi ngày"),
    COUNTDOWN("Đếm ngày"),
    SEARCH("Tra cứu")
}

private enum class SearchFilter(val label: String) {
    ALL("Tất cả"),
    HOLIDAYS("Ngày lễ"),
    PERSONAL("Cá nhân"),
    GOOD_DAYS("Ngày tốt")
}

@Composable
fun ToolsScreen(
    today: SolarDate,
    cache: CalendarDataCache,
    dataVersion: Int,
    onJumpToDate: (SolarDate) -> Unit,
    onEditPersonalEvent: (PersonalEvent) -> Unit
) {
    var activeSegment by remember { mutableStateOf(ToolsSegment.CONVERTER) }

    Column(modifier = Modifier.fillMaxSize()) {
        IosFixedNavHeader(title = "Tiện ích")

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 3-tab iOS Segmented Control
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFE5E5EA))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    ToolsSegment.entries.forEach { seg ->
                        val selected = seg == activeSegment
                        Surface(
                            onClick = { activeSegment = seg },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(11.dp),
                            color = if (selected) CardWhite else Color.Transparent,
                            shadowElevation = if (selected) 1.dp else 0.dp
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = seg.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) InkPrimary else InkSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            item {
                when (activeSegment) {
                    ToolsSegment.CONVERTER -> DateConverterSection(
                        today = today,
                        cache = cache,
                        onJumpToDate = onJumpToDate
                    )
                    ToolsSegment.COUNTDOWN -> DateCountdownSection(
                        today = today,
                        onJumpToDate = onJumpToDate
                    )
                    ToolsSegment.SEARCH -> HolidaySearchSection(
                        today = today,
                        cache = cache,
                        dataVersion = dataVersion,
                        onJumpToDate = onJumpToDate,
                        onEditPersonalEvent = onEditPersonalEvent
                    )
                }
            }

            item { Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp)) }
        }
    }
}

@Composable
private fun DateConverterSection(
    today: SolarDate,
    cache: CalendarDataCache,
    onJumpToDate: (SolarDate) -> Unit
) {
    val festive = LocalFestiveTheme.current
    var solarToLunarMode by remember { mutableStateOf(true) }
    var dayVal by remember { mutableIntStateOf(today.day) }
    var monthVal by remember { mutableIntStateOf(today.month) }
    var yearVal by remember { mutableIntStateOf(today.year) }
    var isLeapMonth by remember { mutableStateOf(false) }

    var errorMsg by remember { mutableStateOf<String?>(null) }
    var convertedDetail by remember {
        mutableStateOf<DayDetail?>(
            cache.getCachedDayDetail(today) ?: VietnameseLunarCalendar.getDayDetail(today)
        )
    }

    val maxDays = if (solarToLunarMode) {
        VietnameseLunarCalendar.daysInSolarMonth(monthVal, yearVal)
    } else {
        30
    }
    val safeDay = dayVal.coerceIn(1, maxDays)

    LaunchedEffect(solarToLunarMode, safeDay, monthVal, yearVal, isLeapMonth) {
        if (solarToLunarMode) {
            errorMsg = null
            convertedDetail = cache.getDayDetail(SolarDate(safeDay, monthVal, yearVal))
        } else {
            val solar = VietnameseLunarCalendar.lunarToSolar(safeDay, monthVal, yearVal, isLeapMonth)
            if (solar.year <= 0) {
                errorMsg = if (isLeapMonth) {
                    "Năm $yearVal không có tháng $monthVal nhuận."
                } else {
                    "Ngày âm lịch không hợp lệ."
                }
                convertedDetail = null
            } else {
                val verifyLunar = cache.getSolarToLunarCached(solar)
                if (verifyLunar != LunarDate(safeDay, monthVal, yearVal, isLeapMonth)) {
                    errorMsg = when {
                        isLeapMonth && !verifyLunar.isLeapMonth -> "Năm $yearVal không có tháng $monthVal nhuận."
                        safeDay == 30 && verifyLunar.day != 30 -> "Tháng $monthVal${if (isLeapMonth) " nhuận" else ""}/$yearVal chỉ có 29 ngày."
                        else -> "Ngày âm lịch không tồn tại."
                    }
                    convertedDetail = null
                } else {
                    errorMsg = null
                    convertedDetail = cache.getDayDetail(solar)
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IosGroupedCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mode switch + reset Today
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            solarToLunarMode = !solarToLunarMode
                            if (!solarToLunarMode) {
                                val cur = convertedDetail?.lunar ?: VietnameseLunarCalendar.solarToLunar(today)
                                dayVal = cur.day
                                monthVal = cur.month
                                yearVal = cur.year.coerceIn(1900, 2100)
                                isLeapMonth = cur.isLeapMonth
                            } else {
                                val cur = convertedDetail?.solar ?: today
                                dayVal = cur.day
                                monthVal = cur.month
                                yearVal = cur.year.coerceIn(1900, 2100)
                                isLeapMonth = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = festive.accentSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Đảo chiều",
                                tint = festive.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (solarToLunarMode) "Dương → Âm" else "Âm → Dương",
                                style = MaterialTheme.typography.labelLarge,
                                color = festive.accentDark
                            )
                        }
                    }

                    Text(
                        text = "Hôm nay",
                        style = MaterialTheme.typography.labelLarge,
                        color = festive.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (solarToLunarMode) {
                                    dayVal = today.day
                                    monthVal = today.month
                                    yearVal = today.year
                                } else {
                                    val l = VietnameseLunarCalendar.solarToLunar(today)
                                    dayVal = l.day
                                    monthVal = l.month
                                    yearVal = l.year.coerceIn(1900, 2100)
                                    isLeapMonth = l.isLeapMonth
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                // 3 iOS Stepper Wheels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ToolStepperBox(
                        label = "Ngày",
                        value = safeDay.toString(),
                        accent = festive.accent,
                        onDecrease = { dayVal = if (safeDay > 1) safeDay - 1 else maxDays },
                        onIncrease = { dayVal = if (safeDay < maxDays) safeDay + 1 else 1 },
                        modifier = Modifier.weight(1f)
                    )
                    ToolStepperBox(
                        label = "Tháng",
                        value = monthVal.toString(),
                        accent = festive.accent,
                        onDecrease = {
                            val nextM = if (monthVal > 1) monthVal - 1 else 12
                            monthVal = nextM
                            if (solarToLunarMode) {
                                dayVal = safeDay.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(nextM, yearVal))
                            }
                        },
                        onIncrease = {
                            val nextM = if (monthVal < 12) monthVal + 1 else 1
                            monthVal = nextM
                            if (solarToLunarMode) {
                                dayVal = safeDay.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(nextM, yearVal))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ToolStepperBox(
                        label = "Năm",
                        value = yearVal.toString(),
                        accent = festive.accent,
                        onDecrease = {
                            if (yearVal > 1900) {
                                yearVal--
                                if (solarToLunarMode) {
                                    dayVal = safeDay.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(monthVal, yearVal))
                                }
                            }
                        },
                        onIncrease = {
                            if (yearVal < 2100) {
                                yearVal++
                                if (solarToLunarMode) {
                                    dayVal = safeDay.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(monthVal, yearVal))
                                }
                            }
                        },
                        modifier = Modifier.weight(1.25f)
                    )
                }

                // Leap month toggle in Lunar -> Solar mode
                if (!solarToLunarMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(IosBackground)
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tháng nhuận",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary
                        )
                        Switch(
                            checked = isLeapMonth,
                            onCheckedChange = { isLeapMonth = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = festive.accent,
                                uncheckedThumbColor = CardWhite,
                                uncheckedTrackColor = HairlineDivider,
                                uncheckedBorderColor = SoftBorder
                            )
                        )
                    }
                }

                errorMsg?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoralRedSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = festive.accentDark,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // Instant Result Card
        convertedDetail?.let { detail ->
            val isHoangDao = detail.folkInfo.quality == FolkDayQuality.HOANG_DAO
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dương lịch",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Text(
                                text = "${detail.dayOfWeekName}, ${detail.solar.formatVn()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isHoangDao) Color(0xFFE8F7EE) else CoralRedSoft
                        ) {
                            Text(
                                text = if (isHoangDao) "Hoàng Đạo" else "Hắc Đạo",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isHoangDao) Color(0xFF1B7F4B) else festive.accentDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    IosHairlineDivider()

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Âm lịch",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                        Text(
                            text = "${detail.lunar.day}/${detail.lunar.month}${if (detail.lunar.isLeapMonth) " (nhuận)" else ""}/${detail.lunar.year} • ${detail.canChi.yearCanChi.noBreakCanChi()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = festive.accentDark
                        )
                        Text(
                            text = "${detail.canChi.dayCanChi.noBreakCanChi()} • ${detail.canChi.monthCanChi.noBreakCanChi()} • ${detail.solarTerm}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }

                    if (detail.holidays.isNotEmpty()) {
                        IosHairlineDivider()
                        detail.holidays.forEach { h ->
                            Text(
                                text = "• ${h.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = festive.accent
                            )
                        }
                    }

                    Button(
                        onClick = { onJumpToDate(detail.solar) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = festive.accentSoft),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = festive.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Xem trên Lịch tháng",
                            style = MaterialTheme.typography.labelLarge,
                            color = festive.accentDark
                        )
                    }
                }
            }
        }
    }
}

private data class HolidayCountdownItem(
    val title: String,
    val subtitle: String,
    val targetSolar: SolarDate,
    val daysRemaining: Int
)

@Composable
private fun DateCountdownSection(
    today: SolarDate,
    onJumpToDate: (SolarDate) -> Unit
) {
    val festive = LocalFestiveTheme.current
    var fromDate by remember { mutableStateOf(today) }
    var toDate by remember {
        mutableStateOf(
            VietnameseLunarCalendar.lunarToSolar(1, 1, today.year + 1, false)
                .let { if (it.year > 0) it else SolarDate(1, 1, today.year + 1) }
        )
    }
    var pickingTarget by remember { mutableStateOf<Boolean?>(null) } // true = fromDate, false = toDate

    pickingTarget?.let { isFrom ->
        QuickDatePickerDialog(
            initialDate = if (isFrom) fromDate else toDate,
            today = today,
            onDismiss = { pickingTarget = null },
            onSelect = { picked ->
                if (isFrom) fromDate = picked else toDate = picked
                pickingTarget = null
            }
        )
    }

    val diffDays = remember(fromDate, toDate) {
        val jd1 = VietnameseLunarCalendar.jdFromDate(fromDate.day, fromDate.month, fromDate.year)
        val jd2 = VietnameseLunarCalendar.jdFromDate(toDate.day, toDate.month, toDate.year)
        jd2 - jd1
    }
    val absDays = abs(diffDays)
    val weeks = absDays / 7
    val remDays = absDays % 7

    val holidayCountdowns = remember(today) {
        val todayJd = VietnameseLunarCalendar.jdFromDate(today.day, today.month, today.year)
        val todayLunar = VietnameseLunarCalendar.solarToLunar(today)

        fun nextSolarHoliday(day: Int, month: Int): SolarDate {
            val thisYear = SolarDate(day, month, today.year)
            val jd = VietnameseLunarCalendar.jdFromDate(thisYear.day, thisYear.month, thisYear.year)
            return if (jd >= todayJd) thisYear else SolarDate(day, month, today.year + 1)
        }

        fun nextLunarHoliday(day: Int, month: Int): SolarDate {
            val thisYear = VietnameseLunarCalendar.lunarToSolar(day, month, todayLunar.year, false)
            val jd = if (thisYear.year > 0) VietnameseLunarCalendar.jdFromDate(thisYear.day, thisYear.month, thisYear.year) else -1
            return if (jd >= todayJd) thisYear else VietnameseLunarCalendar.lunarToSolar(day, month, todayLunar.year + 1, false)
        }

        fun nextLunarDayOfMonth(targetLunarDay: Int): SolarDate {
            for (offset in 0..32) {
                val cand = VietnameseLunarCalendar.jdToDate(todayJd + offset)
                val l = VietnameseLunarCalendar.solarToLunar(cand)
                if (l.day == targetLunarDay) return cand
            }
            return today
        }

        val candidates = listOf(
            "Tết Nguyên Đán (1/1 ÂL)" to nextLunarHoliday(1, 1),
            "Giỗ Tổ Hùng Vương (10/3 ÂL)" to nextLunarHoliday(10, 3),
            "Giải phóng miền Nam (30/4)" to nextSolarHoliday(30, 4),
            "Quốc khánh (2/9)" to nextSolarHoliday(2, 9),
            "Tết Trung Thu (15/8 ÂL)" to nextLunarHoliday(15, 8),
            "Mùng 1 Âm lịch tới" to nextLunarDayOfMonth(1),
            "Ngày Rằm tới (15 ÂL)" to nextLunarDayOfMonth(15)
        )

        candidates.mapNotNull { (title, target) ->
            if (target.year <= 0) return@mapNotNull null
            val targetJd = VietnameseLunarCalendar.jdFromDate(target.day, target.month, target.year)
            HolidayCountdownItem(
                title = title,
                subtitle = target.formatVn(),
                targetSolar = target,
                daysRemaining = (targetJd - todayJd).coerceAtLeast(0)
            )
        }.sortedBy { it.daysRemaining }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IosSectionHeader(title = "Khoảng cách giữa 2 ngày")
        IosGroupedCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(IosBackground)
                            .clickable { pickingTarget = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text("Từ ngày", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        Text(
                            text = fromDate.formatVn(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }

                    Surface(
                        onClick = {
                            val tmp = fromDate
                            fromDate = toDate
                            toDate = tmp
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = festive.accentSoft
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Đổi vị trí",
                                tint = festive.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(IosBackground)
                            .clickable { pickingTarget = false }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text("Đến ngày", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        Text(
                            text = toDate.formatVn(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = festive.accentSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$absDays ngày",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = festive.accentDark
                            )
                            Text(
                                text = "$weeks tuần $remDays ngày",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CardWhite
                        ) {
                            Text(
                                text = when {
                                    diffDays > 0 -> "Còn $absDays ngày"
                                    diffDays < 0 -> "Đã qua $absDays ngày"
                                    else -> "Cùng ngày"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = festive.accentDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        IosSectionHeader(title = "Đếm ngược dịp lễ")
        IosGroupedCard {
            holidayCountdowns.forEachIndexed { idx, item ->
                if (idx > 0) IosHairlineDivider(startIndent = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onJumpToDate(item.targetSolar) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (item.daysRemaining <= 7) festive.accentSoft else IosBackground
                    ) {
                        Text(
                            text = when (item.daysRemaining) {
                                0 -> "Hôm nay"
                                1 -> "Ngày mai"
                                else -> "Còn ${item.daysRemaining} ngày"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (item.daysRemaining <= 7) festive.accentDark else InkPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidaySearchSection(
    today: SolarDate,
    cache: CalendarDataCache,
    dataVersion: Int,
    onJumpToDate: (SolarDate) -> Unit,
    onEditPersonalEvent: (PersonalEvent) -> Unit
) {
    val festive = LocalFestiveTheme.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(SearchFilter.ALL) }
    var goodMonth by remember { mutableIntStateOf(today.month) }
    var goodYear by remember { mutableIntStateOf(today.year) }

    val allItems by produceState(
        initialValue = cache.getCachedSearchItems(today) ?: emptyList(),
        key1 = today,
        key2 = dataVersion
    ) {
        value = cache.getSearchItems(today)
    }

    val filtered = remember(allItems, query, filter) {
        val normQuery = CalendarDataCache.normalizeVietnamese(query.trim())
        allItems.filter { item ->
            val matchesFilter = when (filter) {
                SearchFilter.ALL -> true
                SearchFilter.HOLIDAYS -> !item.isPersonal
                SearchFilter.PERSONAL -> item.isPersonal
                SearchFilter.GOOD_DAYS -> false
            }
            val matchesQuery = normQuery.isEmpty() || item.normalizedSearchText.contains(normQuery)
            matchesFilter && matchesQuery
        }
    }

    val goodDaysInMonth by produceState(
        initialValue = emptyList<DayDetail>(),
        key1 = goodMonth,
        key2 = goodYear,
        key3 = filter
    ) {
        if (filter == SearchFilter.GOOD_DAYS) {
            value = withContext(Dispatchers.Default) {
                val maxD = VietnameseLunarCalendar.daysInSolarMonth(goodMonth, goodYear)
                (1..maxD).mapNotNull { d ->
                    val detail = VietnameseLunarCalendar.getDayDetail(SolarDate(d, goodMonth, goodYear))
                    if (detail.folkInfo.quality == FolkDayQuality.HOANG_DAO) detail else null
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SearchFilter.entries.forEach { f ->
                val selected = f == filter
                Surface(
                    onClick = { filter = f },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) festive.accent else CardWhite,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = f.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White else InkSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }

        if (filter == SearchFilter.GOOD_DAYS) {
            // Month stepper for Good Days
            IosGroupedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (goodMonth > 1) {
                            goodMonth--
                        } else if (goodYear > 1900) {
                            goodMonth = 12
                            goodYear--
                        }
                    }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Tháng trước", tint = festive.accent)
                    }
                    Text(
                        text = "Ngày tốt • Tháng $goodMonth, $goodYear",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    IconButton(onClick = {
                        if (goodMonth < 12) {
                            goodMonth++
                        } else if (goodYear < 2100) {
                            goodMonth = 1
                            goodYear++
                        }
                    }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Tháng sau", tint = festive.accent)
                    }
                }
            }

            IosGroupedCard {
                if (goodDaysInMonth.isEmpty()) {
                    Text(
                        text = "Đang tải ngày tốt...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    goodDaysInMonth.forEachIndexed { idx, detail ->
                        if (idx > 0) IosHairlineDivider(startIndent = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onJumpToDate(detail.solar) }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFE8F7EE)
                            ) {
                                Text(
                                    text = "${detail.solar.day}/${detail.solar.month}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B7F4B),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${detail.dayOfWeekName} • Âm ${detail.lunar.day}/${detail.lunar.month}${if (detail.lunar.isLeapMonth) "N" else ""}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Sao ${detail.folkInfo.dayStarName} • Trực ${detail.folkInfo.trucName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (detail.folkInfo.tabooDayNames.isNotEmpty()) {
                                    Text(
                                        text = detail.folkInfo.tabooDayNames.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = "Xem ›",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = festive.accent
                            )
                        }
                    }
                }
            }
        } else {
            // Soft iOS pill search bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardWhite,
                border = BorderStroke(0.5.dp, HairlineDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Tìm ngày lễ, sự kiện...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkTertiary
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                            cursorBrush = SolidColor(festive.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Xóa",
                            tint = InkSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { query = "" }
                        )
                    }
                }
            }

            // Results List
            IosGroupedCard {
                if (filtered.isEmpty()) {
                    Text(
                        text = "Không có kết quả.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    filtered.forEachIndexed { idx, item ->
                        if (idx > 0) IosHairlineDivider(startIndent = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (item.personalEvent != null) {
                                        onEditPersonalEvent(item.personalEvent)
                                    } else {
                                        onJumpToDate(item.targetSolar)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            item.isPersonal -> IosBlueSoft
                                            item.isDayOff -> festive.accentSoft
                                            else -> WarmGoldSoft
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.isPersonal) Icons.Rounded.Event else Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = when {
                                        item.isPersonal -> IosBlue
                                        item.isDayOff -> festive.accent
                                        else -> WarmGold
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.isPersonal && item.subtitle.isNotBlank() && item.subtitle != "Sự kiện cá nhân") {
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (item.personalEvent?.reminderEnabled == true) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = "Có nhắc nhở",
                                    tint = IosBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = IosBackground
                            ) {
                                Text(
                                    text = item.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolStepperBox(
    label: String,
    value: String,
    accent: Color,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(IosBackground)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onDecrease,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Giảm $label",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Tăng $label",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
