package vn.lichviet.android.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.core.content.ContextCompat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import vn.lichviet.android.ui.theme.CoralRedDark
import vn.lichviet.android.ui.theme.IosGreen
import vn.lichviet.android.ui.theme.LocalFestiveTheme
import vn.lichviet.android.ui.theme.WarmGold
import vn.lichviet.android.ui.theme.WarmGoldSoft
import vn.lichviet.shared.DayDetail
import vn.lichviet.shared.FolkDayInfo
import vn.lichviet.shared.FolkDayQuality
import vn.lichviet.shared.VietnameseLunarCalendar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import vn.lichviet.android.data.PersonalEvent
import vn.lichviet.android.ui.theme.CardWhite
import vn.lichviet.android.ui.theme.CoralRed
import vn.lichviet.android.ui.theme.CoralRedSoft
import vn.lichviet.android.ui.theme.HairlineDivider
import vn.lichviet.android.ui.theme.InkPrimary
import vn.lichviet.android.ui.theme.InkSecondary
import vn.lichviet.android.ui.theme.InkTertiary
import vn.lichviet.android.ui.theme.IosBackground
import vn.lichviet.android.ui.theme.SoftBorder
import vn.lichviet.shared.SolarDate

/**
 * Prevents awkward mid-phrase line breaks inside Vietnamese Can Chi pairs (e.g., "Bính Ngọ").
 */
fun String.noBreakCanChi(): String = replace(" ", "\u00A0")

@Composable
fun IosFixedNavHeader(
    title: String,
    subtitle: String? = null,
    onTitleClick: (() -> Unit)? = null,
    titleTrailing: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val festive = LocalFestiveTheme.current
    Surface(
        color = festive.background,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .let { mod ->
                            if (onTitleClick != null) {
                                mod
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onTitleClick)
                                    .padding(vertical = 2.dp)
                            } else {
                                mod
                            }
                        }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (titleTrailing != null) {
                            Spacer(modifier = Modifier.width(4.dp))
                            titleTrailing()
                        }
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    content = actions
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = HairlineDivider)
        }
    }
}

@Composable
fun FolkDayInfoCard(
    folkInfo: FolkDayInfo,
    modifier: Modifier = Modifier,
    showReferenceNote: Boolean = true
) {
    val isHoangDao = folkInfo.quality == FolkDayQuality.HOANG_DAO
    val badgeBg = if (isHoangDao) Color(0xFFE8F7EE) else CoralRedSoft
    val badgeFg = if (isHoangDao) Color(0xFF1B7F4B) else CoralRedDark

    IosGroupedCard(modifier = modifier) {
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = folkInfo.quality.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Sao ${folkInfo.dayStarName} • Trực ${folkInfo.trucName}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (folkInfo.tabooDayNames.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarmGoldSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = folkInfo.tabooDayNames.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = InkPrimary
                        )
                    }
                }
            }

            IosHairlineDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            tint = IosGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Nên làm",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B7F4B)
                        )
                    }
                    folkInfo.recommendedActivities.forEach { act ->
                        Text(
                            text = "• $act",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoNotDisturbOn,
                            contentDescription = null,
                            tint = CoralRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Kiêng kỵ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CoralRedDark
                        )
                    }
                    folkInfo.avoidActivities.forEach { act ->
                        Text(
                            text = "• $act",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            if (showReferenceNote) {
                Text(
                    text = folkInfo.referenceNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkTertiary
                )
            }
        }
    }
}

@Composable
fun IosGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        border = BorderStroke(0.5.dp, HairlineDivider.copy(alpha = 0.8f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

@Composable
fun IosHairlineDivider(
    modifier: Modifier = Modifier,
    startIndent: Boolean = false
) {
    HorizontalDivider(
        modifier = modifier.padding(start = if (startIndent) 16.dp else 0.dp),
        thickness = 0.5.dp,
        color = HairlineDivider
    )
}

@Composable
fun IosSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = CoralRed,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Refined Canvas illustration of layered Vietnamese mountains, warm sun,
 * and distant birds on the right side of the Today hero bloc card.
 * Keeps a clean white scrim on the left so foreground typography stays crisp.
 */
@Composable
fun VietnamMountainHeroCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Subtle warm sky wash on the right half
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White,
                    Color.White,
                    Color(0xFFFFF8F5),
                    Color(0xFFFFEFEA)
                ),
                startX = 0f,
                endX = w
            )
        )

        // Soft glowing sun on top-right
        val sunCenter = Offset(w * 0.82f, h * 0.28f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF6B57).copy(alpha = 0.24f),
                    Color(0xFFFF9E7D).copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = h * 0.42f
            ),
            radius = h * 0.42f,
            center = sunCenter
        )
        drawCircle(
            color = Color(0xFFFF5A4E).copy(alpha = 0.78f),
            radius = h * 0.105f,
            center = sunCenter
        )

        // Distant misty mountain range (layer 1 - farthest)
        val farMountain = Path().apply {
            moveTo(w * 0.36f, h)
            cubicTo(
                w * 0.48f, h * 0.62f,
                w * 0.58f, h * 0.56f,
                w * 0.68f, h * 0.68f
            )
            cubicTo(
                w * 0.76f, h * 0.77f,
                w * 0.85f, h * 0.46f,
                w * 0.96f, h * 0.54f
            )
            lineTo(w, h * 0.58f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = farMountain,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFE8B4AC).copy(alpha = 0.42f),
                    Color(0xFFF6DCD7).copy(alpha = 0.18f)
                ),
                startY = h * 0.45f,
                endY = h
            )
        )

        // Mid mountain range (layer 2 - karst peaks inspired by Ninh Binh / Ha Long)
        val midMountain = Path().apply {
            moveTo(w * 0.44f, h)
            cubicTo(
                w * 0.54f, h * 0.76f,
                w * 0.62f, h * 0.64f,
                w * 0.71f, h * 0.72f
            )
            cubicTo(
                w * 0.79f, h * 0.79f,
                w * 0.86f, h * 0.58f,
                w * 0.94f, h * 0.66f
            )
            lineTo(w, h * 0.72f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = midMountain,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFC98A82).copy(alpha = 0.38f),
                    Color(0xFFEBD0CA).copy(alpha = 0.22f)
                ),
                startY = h * 0.55f,
                endY = h
            )
        )

        // Foreground gentle hill (layer 3 - closest)
        val nearMountain = Path().apply {
            moveTo(w * 0.55f, h)
            cubicTo(
                w * 0.67f, h * 0.82f,
                w * 0.79f, h * 0.78f,
                w * 0.90f, h * 0.85f
            )
            lineTo(w, h * 0.89f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = nearMountain,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF9C5B55).copy(alpha = 0.28f),
                    Color(0xFFD6A8A2).copy(alpha = 0.16f)
                ),
                startY = h * 0.75f,
                endY = h
            )
        )

        // Delicate birds flying near the sun
        val birdColor = Color(0xFF6B4E4B).copy(alpha = 0.45f)
        val birdStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)

        fun drawBird(cx: Float, cy: Float, wingSpan: Float) {
            val p = Path().apply {
                moveTo(cx - wingSpan, cy + wingSpan * 0.22f)
                quadraticBezierTo(cx - wingSpan * 0.45f, cy - wingSpan * 0.35f, cx, cy)
                quadraticBezierTo(cx + wingSpan * 0.45f, cy - wingSpan * 0.35f, cx + wingSpan, cy + wingSpan * 0.22f)
            }
            drawPath(p, color = birdColor, style = birdStroke)
        }

        drawBird(w * 0.67f, h * 0.24f, 6.5.dp.toPx())
        drawBird(w * 0.73f, h * 0.19f, 5.dp.toPx())
        drawBird(w * 0.62f, h * 0.31f, 4.5.dp.toPx())

        // Left-side white readability scrim so text never clashes with artwork
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White,
                    Color.White.copy(alpha = 0.94f),
                    Color.Transparent
                ),
                startX = 0f,
                endX = w * 0.58f
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalEventEditorDialog(
    initialDate: SolarDate,
    existingEvent: PersonalEvent? = null,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        timeText: String,
        note: String,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderLeadMinutes: Int
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val festive = LocalFestiveTheme.current
    var title by remember(existingEvent) { mutableStateOf(existingEvent?.title ?: "") }
    var timeText by remember(existingEvent) { mutableStateOf(existingEvent?.timeText ?: "") }
    var note by remember(existingEvent) { mutableStateOf(existingEvent?.note ?: "") }
    var reminderEnabled by remember(existingEvent) { mutableStateOf(existingEvent?.reminderEnabled ?: false) }
    var reminderHour by remember(existingEvent) { mutableIntStateOf(existingEvent?.reminderHour ?: 8) }
    var reminderMinute by remember(existingEvent) { mutableIntStateOf(existingEvent?.reminderMinute ?: 0) }
    var reminderLeadMinutes by remember(existingEvent) { mutableIntStateOf(existingEvent?.reminderLeadMinutes ?: 0) }
    var showReminderTimePicker by remember { mutableStateOf(false) }
    var startPickerInManualMode by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        reminderEnabled = granted
    }

    val lunar = remember(initialDate) { VietnameseLunarCalendar.solarToLunar(initialDate) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showReminderTimePicker) {
        IosTimePickerDialog(
            title = "Giờ nhắc nhở",
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            initialManualInput = startPickerInManualMode,
            presets = listOf(7 to 0, 9 to 0, 12 to 0, 20 to 0),
            onDismiss = { showReminderTimePicker = false },
            onConfirm = { h, m ->
                reminderHour = h
                reminderMinute = m
                showReminderTimePicker = false
            }
        )
    }

    fun submit() {
        if (title.trim().isEmpty()) {
            errorMsg = "Vui lòng nhập tiêu đề sự kiện."
        } else {
            val formattedReminderTime = String.format(Locale.US, "%02d:%02d", reminderHour, reminderMinute)
            val finalTimeText = if (timeText.trim().isEmpty() && reminderEnabled) {
                formattedReminderTime
            } else {
                timeText.trim()
            }
            onSave(
                title.trim(),
                finalTimeText,
                note.trim(),
                reminderEnabled,
                reminderHour,
                reminderMinute,
                reminderLeadMinutes
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = festive.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = SoftBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact iOS Sheet Navigation Bar (Hủy | Title | Lưu)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Hủy",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary
                    )
                }
                Text(
                    text = if (existingEvent == null) "Sự kiện mới" else "Sửa sự kiện",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                TextButton(onClick = { submit() }) {
                    Text(
                        text = "Lưu",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoralRed
                    )
                }
            }

            // Date Pill Row
            IosGroupedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = CoralRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ngày ${initialDate.formatVn()}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Âm lịch: ${lunar.day}/${lunar.month}${if (lunar.isLeapMonth) " (nhuận)" else ""}/${lunar.year}",
                            fontSize = 11.sp,
                            color = InkSecondary
                        )
                    }
                }
            }

            // Grouped Inputs Card
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            errorMsg = null
                        },
                        label = { Text("Tiêu đề", fontSize = 12.sp) },
                        placeholder = { Text("Họp nhóm, Sinh nhật, Giỗ...", fontSize = 13.sp) },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        singleLine = true,
                        isError = errorMsg != null,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoralRed,
                            focusedLabelColor = CoralRed,
                            unfocusedBorderColor = SoftBorder,
                            cursorColor = CoralRed
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = timeText,
                        onValueChange = { timeText = it },
                        label = { Text("Giờ (tùy chọn)", fontSize = 12.sp) },
                        placeholder = { Text("09:00 hoặc Cả ngày", fontSize = 13.sp) },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoralRed,
                            focusedLabelColor = CoralRed,
                            unfocusedBorderColor = SoftBorder,
                            cursorColor = CoralRed
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ghi chú", fontSize = 12.sp) },
                        placeholder = { Text("Thêm ghi chú chi tiết...", fontSize = 13.sp) },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        minLines = 2,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoralRed,
                            focusedLabelColor = CoralRed,
                            unfocusedBorderColor = SoftBorder,
                            cursorColor = CoralRed
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg!!,
                            fontSize = 12.sp,
                            color = CoralRed
                        )
                    }
                }
            }

            // Reminder & Alarm Card
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(festive.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = festive.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Nhắc nhở thông báo",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { checked ->
                                if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        reminderEnabled = true
                                    } else {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    reminderEnabled = checked
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = IosGreen,
                                uncheckedThumbColor = CardWhite,
                                uncheckedTrackColor = HairlineDivider,
                                uncheckedBorderColor = SoftBorder
                            )
                        )
                    }

                    if (reminderEnabled) {
                        IosHairlineDivider()

                        // Direct time display + Clock dial / Manual keyboard picker triggers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    startPickerInManualMode = false
                                    showReminderTimePicker = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = IosBackground,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "Giờ hẹn",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary
                                        )
                                        Text(
                                            text = String.format(Locale.US, "%02d:%02d", reminderHour, reminderMinute),
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = festive.accentSoft
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = "Chọn bằng đồng hồ",
                                            tint = festive.accentDark,
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .size(18.dp)
                                        )
                                    }
                                }
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        startPickerInManualMode = false
                                        showReminderTimePicker = true
                                    },
                                    shape = RoundedCornerShape(11.dp),
                                    color = festive.accentSoft
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = festive.accentDark,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Đồng hồ",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = festive.accentDark
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        startPickerInManualMode = true
                                        showReminderTimePicker = true
                                    },
                                    shape = RoundedCornerShape(11.dp),
                                    color = IosBackground
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Keyboard,
                                            contentDescription = null,
                                            tint = InkPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Nhập tay",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        }

                        // Quick time presets (including +1 phút for instant testing)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = {
                                    val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
                                        add(Calendar.MINUTE, 1)
                                    }
                                    reminderHour = cal.get(Calendar.HOUR_OF_DAY)
                                    reminderMinute = cal.get(Calendar.MINUTE)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = festive.accentSoft,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "+1 phút",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = festive.accentDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 7.dp)
                                )
                            }
                            listOf(7 to 0, 9 to 0, 20 to 0).forEach { (ph, pm) ->
                                val selected = reminderHour == ph && reminderMinute == pm
                                Surface(
                                    onClick = {
                                        reminderHour = ph
                                        reminderMinute = pm
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) festive.accent else IosBackground,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%02d:%02d", ph, pm),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else InkPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        // Lead time chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                0 to "Đúng giờ",
                                15 to "15 phút",
                                60 to "1 giờ",
                                1440 to "1 ngày"
                            ).forEach { (lead, label) ->
                                val selected = reminderLeadMinutes == lead
                                Surface(
                                    onClick = { reminderLeadMinutes = lead },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) festive.accent else IosBackground,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else InkSecondary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        modifier = Modifier.padding(vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (existingEvent != null && onDelete != null) {
                Surface(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    border = BorderStroke(0.5.dp, HairlineDivider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = CoralRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Xóa sự kiện",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CoralRed
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IosTimePickerDialog(
    title: String = "Chọn giờ",
    initialHour: Int,
    initialMinute: Int,
    initialManualInput: Boolean = false,
    presets: List<Pair<Int, Int>> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val festive = LocalFestiveTheme.current
    var manualInput by remember { mutableStateOf(initialManualInput) }
    var seedHour by remember(initialHour) { mutableIntStateOf(initialHour.coerceIn(0, 23)) }
    var seedMinute by remember(initialMinute) { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var stateVersion by remember { mutableIntStateOf(0) }

    val timePickerState = key(stateVersion) {
        rememberTimePickerState(
            initialHour = seedHour,
            initialMinute = seedMinute,
            is24Hour = true
        )
    }

    val pickerColors = TimePickerDefaults.colors(
        clockDialColor = IosBackground,
        clockDialSelectedContentColor = Color.White,
        clockDialUnselectedContentColor = InkPrimary,
        selectorColor = festive.accent,
        containerColor = CardWhite,
        timeSelectorSelectedContainerColor = festive.accentSoft,
        timeSelectorUnselectedContainerColor = IosBackground,
        timeSelectorSelectedContentColor = festive.accentDark,
        timeSelectorUnselectedContentColor = InkPrimary
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Surface(
                        onClick = {
                            seedHour = timePickerState.hour
                            seedMinute = timePickerState.minute
                            manualInput = !manualInput
                            stateVersion++
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = festive.accentSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (manualInput) Icons.Rounded.Schedule else Icons.Rounded.Keyboard,
                                contentDescription = if (manualInput) "Chuyển sang đồng hồ" else "Chuyển sang nhập tay",
                                tint = festive.accentDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (manualInput) "Đồng hồ" else "Nhập tay",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = festive.accentDark
                            )
                        }
                    }
                }

                if (manualInput) {
                    TimeInput(
                        state = timePickerState,
                        colors = pickerColors
                    )
                } else {
                    TimePicker(
                        state = timePickerState,
                        colors = pickerColors
                    )
                }

                if (presets.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEach { (ph, pm) ->
                            val selected = timePickerState.hour == ph && timePickerState.minute == pm
                            Surface(
                                onClick = {
                                    seedHour = ph
                                    seedMinute = pm
                                    stateVersion++
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) festive.accent else IosBackground,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%02d:%02d", ph, pm),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else InkPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Hủy", color = InkSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(timePickerState.hour, timePickerState.minute) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = festive.accent)
                    ) {
                        Text("Xác nhận", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun MonthYearPickerDialog(
    initialMonth: Int,
    initialYear: Int,
    today: SolarDate,
    onDismiss: () -> Unit,
    onSelect: (month: Int, year: Int) -> Unit
) {
    var pickerYear by remember(initialYear) { mutableIntStateOf(initialYear) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Chọn tháng & năm",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )

                // Year stepper
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(IosBackground)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (pickerYear > 1900) pickerYear-- }
                    ) {
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = "Năm trước",
                            tint = InkPrimary
                        )
                    }
                    Text(
                        text = "Năm $pickerYear",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    IconButton(
                        onClick = { if (pickerYear < 2100) pickerYear++ }
                    ) {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = "Năm sau",
                            tint = InkPrimary
                        )
                    }
                }

                // 3x4 month grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (col in 0 until 3) {
                                val m = row * 3 + col + 1
                                val isSelected = (m == initialMonth && pickerYear == initialYear)
                                val isCurrentMonth = (m == today.month && pickerYear == today.year)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isSelected -> CoralRed
                                                isCurrentMonth -> CoralRedSoft
                                                else -> IosBackground
                                            }
                                        )
                                        .border(
                                            width = if (isCurrentMonth && !isSelected) 1.dp else 0.dp,
                                            color = if (isCurrentMonth && !isSelected) CoralRed else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onSelect(m, pickerYear) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Thg $m",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = when {
                                            isSelected -> Color.White
                                            isCurrentMonth -> CoralRed
                                            else -> InkPrimary
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onSelect(today.month, today.year) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CoralRed)
                    ) {
                        Text("Về hôm nay", color = CoralRed, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Đóng", color = InkSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickDatePickerDialog(
    initialDate: SolarDate,
    today: SolarDate,
    onDismiss: () -> Unit,
    onSelect: (SolarDate) -> Unit
) {
    val festive = LocalFestiveTheme.current
    var year by remember(initialDate) { mutableIntStateOf(initialDate.year.coerceIn(1900, 2100)) }
    var month by remember(initialDate) { mutableIntStateOf(initialDate.month.coerceIn(1, 12)) }
    var day by remember(initialDate) { mutableIntStateOf(initialDate.day) }

    val maxDays = VietnameseLunarCalendar.daysInSolarMonth(month, year)
    val safeDay = day.coerceIn(1, maxDays)
    val currentSolar = SolarDate(safeDay, month, year)
    val previewLunar = remember(currentSolar) { VietnameseLunarCalendar.solarToLunar(currentSolar) }

    val quickHolidays = remember(year, today) {
        val tetSolar = VietnameseLunarCalendar.lunarToSolar(1, 1, year, false)
            .let { if (it.year > 0) it else today }
        val gioToSolar = VietnameseLunarCalendar.lunarToSolar(10, 3, year, false)
            .let { if (it.year > 0) it else today }
        val trungThuSolar = VietnameseLunarCalendar.lunarToSolar(15, 8, year, false)
            .let { if (it.year > 0) it else today }
        listOf(
            "Hôm nay" to today,
            "Tết" to tetSolar,
            "Giỗ Tổ" to gioToSolar,
            "30/4" to SolarDate(30, 4, year),
            "2/9" to SolarDate(2, 9, year),
            "Trung Thu" to trungThuSolar
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Xem ngày khác",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )

                // Day / Month / Year steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateStepperColumn(
                        label = "Ngày",
                        value = safeDay.toString(),
                        accent = festive.accent,
                        onDecrease = { day = if (safeDay > 1) safeDay - 1 else maxDays },
                        onIncrease = { day = if (safeDay < maxDays) safeDay + 1 else 1 },
                        modifier = Modifier.weight(1f)
                    )
                    DateStepperColumn(
                        label = "Tháng",
                        value = month.toString(),
                        accent = festive.accent,
                        onDecrease = {
                            val newM = if (month > 1) month - 1 else 12
                            month = newM
                            day = safeDay.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(newM, year))
                        },
                        onIncrease = {
                            val newM = if (month < 12) month + 1 else 1
                            month = newM
                            day = safeDay.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(newM, year))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    DateStepperColumn(
                        label = "Năm",
                        value = year.toString(),
                        accent = festive.accent,
                        onDecrease = {
                            if (year > 1900) {
                                year--
                                day = safeDay.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(month, year))
                            }
                        },
                        onIncrease = {
                            if (year < 2100) {
                                year++
                                day = safeDay.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(month, year))
                            }
                        },
                        modifier = Modifier.weight(1.25f)
                    )
                }

                // Live lunar preview
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = festive.accentSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Âm lịch: ${previewLunar.day}/${previewLunar.month}${if (previewLunar.isLeapMonth) " (nhuận)" else ""}/${previewLunar.year}",
                        style = MaterialTheme.typography.labelLarge,
                        color = festive.accentDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                    )
                }

                // Quick festive jump chips (2 rows x 3)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickHolidays.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { (label, target) ->
                                val selected = currentSolar == target
                                Surface(
                                    onClick = {
                                        year = target.year.coerceIn(1900, 2100)
                                        month = target.month
                                        day = target.day
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) festive.accent else IosBackground,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Hủy", color = InkSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSelect(currentSolar) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = festive.accent)
                    ) {
                        Text("Xem ngày", fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun DateStepperColumn(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailBottomSheet(
    detail: DayDetail,
    onDismiss: () -> Unit
) {
    val festive = LocalFestiveTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = festive.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = SoftBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chi tiết ngày ${detail.solar.formatVn()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                TextButton(onClick = onDismiss) {
                    Text("Đóng", color = festive.accent, fontWeight = FontWeight.SemiBold)
                }
            }

            // Card 1: Lunar, Can Chi, Tiết khí
            IosGroupedCard {
                SheetInfoRow(label = "Dương lịch", value = "${detail.dayOfWeekName}, ${detail.solar.formatVn()}")
                IosHairlineDivider(startIndent = true)
                SheetInfoRow(label = "Âm lịch", value = detail.lunar.formatFull())
                IosHairlineDivider(startIndent = true)
                SheetInfoRow(label = "Can Chi ngày", value = detail.canChi.dayCanChi.noBreakCanChi())
                IosHairlineDivider(startIndent = true)
                SheetInfoRow(label = "Can Chi tháng", value = detail.canChi.monthCanChi.noBreakCanChi())
                IosHairlineDivider(startIndent = true)
                SheetInfoRow(label = "Can Chi năm", value = detail.canChi.yearCanChi.noBreakCanChi())
                IosHairlineDivider(startIndent = true)
                SheetInfoRow(label = "Tiết khí", value = detail.solarTerm, valueColor = WarmGold)
            }

            // Card 2: Folk calendar full detail
            IosSectionHeader(title = "Lịch dân gian")
            FolkDayInfoCard(folkInfo = detail.folkInfo)

            // Card 3: Auspicious hours 2-column grid
            IosSectionHeader(title = "Giờ Hoàng Đạo")
            IosGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    detail.auspiciousHours.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { hourText ->
                                val openIdx = hourText.indexOf('(')
                                val closeIdx = hourText.indexOf(')')
                                val chiName = if (openIdx > 0) hourText.substring(0, openIdx).trim() else hourText
                                val timeRange = if (openIdx >= 0 && closeIdx > openIdx) {
                                    hourText.substring(openIdx + 1, closeIdx).trim()
                                } else {
                                    ""
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(festive.background)
                                        .border(BorderStroke(0.5.dp, HairlineDivider), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = festive.accent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = chiName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (timeRange.isNotEmpty()) {
                                            Text(
                                                text = timeRange,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetInfoRow(
    label: String,
    value: String,
    valueColor: Color = InkPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
