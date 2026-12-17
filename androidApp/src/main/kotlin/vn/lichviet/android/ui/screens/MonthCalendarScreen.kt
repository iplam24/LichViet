package vn.lichviet.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.lichviet.android.data.CalendarDataCache
import vn.lichviet.android.data.PersonalEvent
import vn.lichviet.android.ui.components.DayDetailBottomSheet
import vn.lichviet.android.ui.components.IosFixedNavHeader
import vn.lichviet.android.ui.components.IosGroupedCard
import vn.lichviet.android.ui.components.IosHairlineDivider
import vn.lichviet.android.ui.components.MonthYearPickerDialog
import vn.lichviet.android.ui.theme.InkPrimary
import vn.lichviet.android.ui.theme.InkSecondary
import vn.lichviet.android.ui.theme.IosBlue
import vn.lichviet.android.ui.theme.IosBlueSoft
import vn.lichviet.android.ui.theme.LocalFestiveTheme
import vn.lichviet.android.ui.theme.WarmGold
import vn.lichviet.shared.DayDetail
import vn.lichviet.shared.FolkDayQuality
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import java.util.Locale

private const val MIN_CALENDAR_YEAR = 1900
private const val MAX_CALENDAR_YEAR = 2100
private const val TOTAL_MONTH_PAGES = (MAX_CALENDAR_YEAR - MIN_CALENDAR_YEAR + 1) * 12

@Composable
fun MonthCalendarScreen(
    displayMonth: Int,
    displayYear: Int,
    today: SolarDate,
    selectedDate: SolarDate,
    selectedDetail: DayDetail,
    cache: CalendarDataCache,
    dataVersion: Int,
    showFolkCalendar: Boolean = true,
    onMonthYearChange: (month: Int, year: Int) -> Unit,
    onSelectDate: (SolarDate) -> Unit,
    onAddPersonalEvent: (SolarDate) -> Unit,
    onEditPersonalEvent: (PersonalEvent) -> Unit
) {
    val festive = LocalFestiveTheme.current
    var showMonthYearPicker by remember { mutableStateOf(false) }
    var showDayDetailSheet by remember { mutableStateOf(false) }

    val targetPage = remember(displayMonth, displayYear) {
        ((displayYear - MIN_CALENDAR_YEAR) * 12 + (displayMonth - 1)).coerceIn(0, TOTAL_MONTH_PAGES - 1)
    }

    val pagerState = rememberPagerState(
        initialPage = targetPage,
        pageCount = { TOTAL_MONTH_PAGES }
    )

    // Sync pager when displayMonth/displayYear changes externally (e.g. picker, "Hôm nay", or jump from Tools)
    LaunchedEffect(targetPage) {
        if (pagerState.currentPage != targetPage) {
            if (kotlin.math.abs(pagerState.currentPage - targetPage) > 1) {
                pagerState.scrollToPage(targetPage)
            } else {
                pagerState.animateScrollToPage(targetPage)
            }
        }
    }

    // Sync state only after user swipe settles so multi-month jumps never get cancelled mid-flight
    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != targetPage) {
            val y = MIN_CALENDAR_YEAR + pagerState.settledPage / 12
            val m = (pagerState.settledPage % 12) + 1
            if (m != displayMonth || y != displayYear) {
                onMonthYearChange(m, y)
            }
        }
    }

    val selectedPersonalEvents by produceState(
        initialValue = cache.getCachedPersonalEventsForDate(selectedDate) ?: emptyList(),
        key1 = selectedDate,
        key2 = dataVersion
    ) {
        value = cache.getPersonalEventsForDate(selectedDate)
    }

    val isNotToday = displayMonth != today.month || displayYear != today.year || selectedDate != today

    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            initialMonth = displayMonth,
            initialYear = displayYear,
            today = today,
            onDismiss = { showMonthYearPicker = false },
            onSelect = { m, y ->
                showMonthYearPicker = false
                onMonthYearChange(m, y)
                if (m == today.month && y == today.year) {
                    onSelectDate(today)
                } else {
                    val maxDay = VietnameseLunarCalendar.daysInSolarMonth(m, y)
                    onSelectDate(SolarDate(selectedDate.day.coerceAtMost(maxDay), m, y))
                }
            }
        )
    }

    if (showDayDetailSheet) {
        DayDetailBottomSheet(
            detail = selectedDetail,
            onDismiss = { showDayDetailSheet = false }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        IosFixedNavHeader(
            title = "Tháng $displayMonth, $displayYear",
            onTitleClick = { showMonthYearPicker = true },
            titleTrailing = {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Chọn tháng năm",
                    tint = festive.accent,
                    modifier = Modifier.size(22.dp)
                )
            },
            actions = {
                if (isNotToday) {
                    Surface(
                        onClick = {
                            onMonthYearChange(today.month, today.year)
                            onSelectDate(today)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = festive.accentSoft
                    ) {
                        Text(
                            text = "Hôm nay",
                            style = MaterialTheme.typography.labelLarge,
                            color = festive.accentDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                Surface(
                    onClick = { onAddPersonalEvent(selectedDate) },
                    shape = CircleShape,
                    color = festive.accent
                ) {
                    Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Thêm sự kiện",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // Swipeable Month Grid Card
        item {
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 14.dp)
                ) {
                    // Weekday headers (T2 .. CN)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEachIndexed { idx, label ->
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (idx == 6) festive.accent else InkSecondary
                            )
                        }
                    }

                    IosHairlineDivider()
                    Spacer(modifier = Modifier.height(8.dp))

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) { page ->
                        val pageYear = MIN_CALENDAR_YEAR + page / 12
                        val pageMonth = (page % 12) + 1

                        MonthGridPage(
                            month = pageMonth,
                            year = pageYear,
                            today = today,
                            selectedDate = selectedDate,
                            cache = cache,
                            dataVersion = dataVersion,
                            onSelectDate = onSelectDate
                        )
                    }
                }
            }
        }

        // Compact Selected Day card (tap summary for full detail)
        item {
            val detailState = selectedDetail
            val qualityText = if (showFolkCalendar) {
                if (detailState.folkInfo.quality == FolkDayQuality.HOANG_DAO) "Hoàng Đạo" else "Hắc Đạo"
            } else {
                null
            }
            val summaryMeta = buildString {
                append("Âm ${detailState.lunar.day}/${detailState.lunar.month}${if (detailState.lunar.isLeapMonth) "N" else ""}")
                if (qualityText != null) {
                    append(" • ")
                    append(qualityText)
                }
                append(" • ")
                append(detailState.solarTerm)
            }

            IosGroupedCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDayDetailSheet = true }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "${detailState.dayOfWeekName}, ${detailState.solar.day}/${detailState.solar.month}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (detailState.dayOfWeekIndex == 0) festive.accent else InkPrimary
                            )
                            Text(
                                text = summaryMeta,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = festive.accentSoft
                        ) {
                            Text(
                                text = "Chi tiết ›",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = festive.accentDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (detailState.holidays.isNotEmpty() || selectedPersonalEvents.isNotEmpty()) {
                        IosHairlineDivider()

                        detailState.holidays.forEachIndexed { idx, holiday ->
                            if (idx > 0) IosHairlineDivider(startIndent = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (holiday.isDayOff) festive.accent else WarmGold)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = holiday.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        selectedPersonalEvents.forEachIndexed { idx, event ->
                            if (idx > 0 || detailState.holidays.isNotEmpty()) {
                                IosHairlineDivider(startIndent = true)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEditPersonalEvent(event) }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(IosBlue)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = event.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (event.timeText.isNotBlank()) {
                                        Text(
                                            text = event.timeText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (event.reminderEnabled) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = IosBlueSoft
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = "Có nhắc nhở",
                                                tint = IosBlue,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = String.format(Locale.US, "%02d:%02d", event.reminderHour, event.reminderMinute),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = IosBlue
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = IosBlueSoft
                                    ) {
                                        Text(
                                            text = "Sửa",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = IosBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        IosHairlineDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAddPersonalEvent(selectedDate) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Không có sự kiện",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Text(
                                text = "+ Đặt nhắc nhở",
                                style = MaterialTheme.typography.labelLarge,
                                color = festive.accent
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp)) }
        }
    }
}

@Composable
private fun MonthGridPage(
    month: Int,
    year: Int,
    today: SolarDate,
    selectedDate: SolarDate,
    cache: CalendarDataCache,
    dataVersion: Int,
    onSelectDate: (SolarDate) -> Unit
) {
    val festive = LocalFestiveTheme.current
    val pageData by produceState(
        initialValue = cache.getCachedMonthPage(month, year),
        key1 = month,
        key2 = year,
        key3 = dataVersion
    ) {
        value = cache.getMonthPageData(month, year)
    }

    val weeks = pageData?.weeks
    if (weeks == null) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(6) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    repeat(7) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.92f)
                        )
                    }
                }
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEachIndexed { colIndex, cell ->
                    if (cell == null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.92f)
                        )
                    } else {
                        val solar = cell.solar
                        val isToday = solar == today
                        val isSelected = solar == selectedDate
                        val isSunday = colIndex == 6

                        val cellBg = when {
                            isSelected -> festive.accent
                            isToday -> festive.accentSoft
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.92f)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cellBg)
                                .border(
                                    width = if (isToday && !isSelected) 1.dp else 0.dp,
                                    color = if (isToday && !isSelected) festive.accent else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectDate(solar) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = solar.day.toString(),
                                    fontSize = 15.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.SemiBold,
                                    color = when {
                                        isSelected -> Color.White
                                        isToday -> festive.accentDark
                                        isSunday -> festive.accent
                                        else -> InkPrimary
                                    }
                                )
                                Text(
                                    text = cell.lunarShort,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip,
                                    color = when {
                                        isSelected -> Color.White.copy(alpha = 0.9f)
                                        cell.isLunarHighlight -> festive.accent
                                        else -> InkSecondary
                                    }
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.height(5.dp)
                                ) {
                                    if (cell.hasHoliday) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White else WarmGold)
                                        )
                                    }
                                    if (cell.hasPersonal) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White else IosBlue)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
