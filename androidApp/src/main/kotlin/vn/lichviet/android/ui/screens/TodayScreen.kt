package vn.lichviet.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.lichviet.android.data.CalendarDataCache
import vn.lichviet.android.data.PersonalEvent
import vn.lichviet.android.ui.components.DayDetailBottomSheet
import vn.lichviet.android.ui.components.FestiveHeroCanvas
import vn.lichviet.android.ui.components.FolkDayInfoCard
import vn.lichviet.android.ui.components.IosFixedNavHeader
import vn.lichviet.android.ui.components.IosGroupedCard
import vn.lichviet.android.ui.components.IosHairlineDivider
import vn.lichviet.android.ui.components.IosSectionHeader
import vn.lichviet.android.ui.components.QuickDatePickerDialog
import vn.lichviet.android.ui.components.noBreakCanChi
import vn.lichviet.android.ui.theme.CardWhite
import vn.lichviet.android.ui.theme.HairlineDivider
import vn.lichviet.android.ui.theme.InkPrimary
import vn.lichviet.android.ui.theme.InkSecondary
import vn.lichviet.android.ui.theme.IosBlue
import vn.lichviet.android.ui.theme.IosBlueSoft
import vn.lichviet.android.ui.theme.LocalFestiveTheme
import vn.lichviet.android.ui.theme.WarmGold
import vn.lichviet.shared.DayDetail
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import java.util.Locale

@Composable
fun TodayScreen(
    viewingDate: SolarDate,
    today: SolarDate,
    detail: DayDetail,
    cache: CalendarDataCache,
    dataVersion: Int,
    showFolkCalendar: Boolean = true,
    showAuspiciousHours: Boolean = true,
    onChangeDate: (SolarDate) -> Unit,
    onResetToday: () -> Unit,
    onAddPersonalEvent: (SolarDate) -> Unit,
    onEditPersonalEvent: (PersonalEvent) -> Unit
) {
    val festive = LocalFestiveTheme.current
    var showDatePicker by remember { mutableStateOf(false) }
    var showDayDetailSheet by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 48.dp.toPx() }
    val isToday = viewingDate == today

    val todayPersonalEvents by produceState(
        initialValue = cache.getCachedPersonalEventsForDate(viewingDate) ?: emptyList(),
        key1 = viewingDate,
        key2 = dataVersion
    ) {
        value = cache.getPersonalEventsForDate(viewingDate)
    }

    if (showDatePicker) {
        QuickDatePickerDialog(
            initialDate = viewingDate,
            today = today,
            onDismiss = { showDatePicker = false },
            onSelect = { picked ->
                showDatePicker = false
                onChangeDate(picked)
            }
        )
    }

    if (showDayDetailSheet) {
        DayDetailBottomSheet(
            detail = detail,
            onDismiss = { showDayDetailSheet = false }
        )
    }

    fun stepDay(delta: Int) {
        val jd = VietnameseLunarCalendar.jdFromDate(viewingDate.day, viewingDate.month, viewingDate.year)
        val next = VietnameseLunarCalendar.jdToDate(jd + delta)
        if (next.year in 1900..2100) {
            onChangeDate(next)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        IosFixedNavHeader(
            title = if (isToday) "Hôm nay" else "${viewingDate.day}/${viewingDate.month}/${viewingDate.year}",
            onTitleClick = { showDatePicker = true },
            titleTrailing = {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Chọn ngày khác",
                    tint = festive.accent,
                    modifier = Modifier.size(22.dp)
                )
            },
            actions = {
                if (!isToday) {
                    Surface(
                        onClick = onResetToday,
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
                    onClick = { onAddPersonalEvent(viewingDate) },
                    shape = CircleShape,
                    color = festive.accentSoft
                ) {
                    Box(
                        modifier = Modifier.size(38.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Thêm sự kiện",
                            tint = festive.accent,
                            modifier = Modifier.size(21.dp)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Slim Day Navigation Bar at the top (above Hero Card)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardWhite,
                    border = BorderStroke(0.5.dp, HairlineDivider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { stepDay(-1) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Ngày trước",
                                tint = festive.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Trước",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showDatePicker = true }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${viewingDate.day}/${viewingDate.month}/${viewingDate.year}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { stepDay(1) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Sau",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Ngày sau",
                                tint = festive.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Clean Hero Card (tap for full detail, swipe left/right to switch day)
            item {
                IosGroupedCard {
                    var dragAccum by remember { mutableFloatStateOf(0f) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 210.dp)
                            .clickable { showDayDetailSheet = true }
                            .pointerInput(viewingDate) {
                                detectHorizontalDragGestures(
                                    onDragStart = { dragAccum = 0f },
                                    onDragCancel = { dragAccum = 0f },
                                    onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                                    onDragEnd = {
                                        if (dragAccum <= -swipeThresholdPx) {
                                            stepDay(1)
                                        } else if (dragAccum >= swipeThresholdPx) {
                                            stepDay(-1)
                                        }
                                        dragAccum = 0f
                                    }
                                )
                            }
                    ) {
                        FestiveHeroCanvas(
                            festiveTheme = festive,
                            lunarDay = detail.lunar.day,
                            modifier = Modifier.matchParentSize()
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (detail.dayOfWeekIndex == 0) festive.accent else festive.accentSoft
                                ) {
                                    Text(
                                        text = detail.dayOfWeekName.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (detail.dayOfWeekIndex == 0) Color.White else festive.accentDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Thg ${detail.solar.month}, ${detail.solar.year}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = detail.solar.day.toString(),
                                fontSize = 84.sp,
                                lineHeight = 86.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-2).sp,
                                color = if (detail.dayOfWeekIndex == 0) festive.accent else InkPrimary
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                festive.bannerTitle?.let { banner ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = festive.accentSoft
                                    ) {
                                        Text(
                                            text = banner,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = festive.accentDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(festive.accent)
                                    )
                                    Text(
                                        text = "${detail.lunar.day}/${detail.lunar.month}${if (detail.lunar.isLeapMonth) "N" else ""} Âm • ${detail.canChi.yearCanChi.noBreakCanChi()}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Viewing date's Holidays, Personal Events & Reminders
            item {
                if (detail.holidays.isNotEmpty() || todayPersonalEvents.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionHeader(
                            title = if (isToday) "Sự kiện hôm nay" else "Sự kiện ${viewingDate.day}/${viewingDate.month}",
                            actionText = "+ Nhắc nhở",
                            onActionClick = { onAddPersonalEvent(viewingDate) }
                        )
                        IosGroupedCard {
                            var rowCount = 0
                            detail.holidays.forEach { holiday ->
                                if (rowCount > 0) IosHairlineDivider(startIndent = true)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (holiday.isDayOff) festive.accent else WarmGold)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = holiday.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (holiday.isDayOff) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = festive.accentSoft
                                        ) {
                                            Text(
                                                text = "Nghỉ lễ",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = festive.accentDark,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                rowCount++
                            }

                            todayPersonalEvents.forEach { event ->
                                if (rowCount > 0) IosHairlineDivider(startIndent = true)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEditPersonalEvent(event) }
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(IosBlue)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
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
                                                text = "Cá nhân",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = IosBlue,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                rowCount++
                            }
                        }
                    }
                } else {
                    IosGroupedCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAddPersonalEvent(viewingDate) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = festive.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Chưa có lịch hẹn",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            Text(
                                text = "+ Nhắc nhở",
                                style = MaterialTheme.typography.labelLarge,
                                color = festive.accent
                            )
                        }
                    }
                }
            }

            // Inline Folk Calendar card (with optional Chi tiết › sheet)
            if (showFolkCalendar) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionHeader(
                            title = "Lịch dân gian",
                            actionText = "Chi tiết ›",
                            onActionClick = { showDayDetailSheet = true }
                        )
                        FolkDayInfoCard(
                            folkInfo = detail.folkInfo,
                            showReferenceNote = false
                        )
                    }
                }
            }

            // Compact Auspicious Hours (2 rows x 3 chips, tap for full detail)
            if (showAuspiciousHours) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IosSectionHeader(title = "Giờ Hoàng Đạo")
                        IosGroupedCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDayDetailSheet = true }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                detail.auspiciousHours.chunked(3).forEach { trio ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        trio.forEach { hourText ->
                                            val openIdx = hourText.indexOf('(')
                                            val closeIdx = hourText.indexOf(')')
                                            val chiName = if (openIdx > 0) hourText.substring(0, openIdx).trim() else hourText
                                            val timeRange = if (openIdx >= 0 && closeIdx > openIdx) {
                                                hourText.substring(openIdx + 1, closeIdx).trim()
                                            } else {
                                                ""
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(festive.background)
                                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = chiName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = InkPrimary,
                                                    maxLines = 1
                                                )
                                                if (timeRange.isNotEmpty()) {
                                                    Text(
                                                        text = timeRange,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = InkSecondary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                        repeat(3 - trio.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp)) }
        }
    }
}
