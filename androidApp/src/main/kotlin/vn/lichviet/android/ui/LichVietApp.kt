package vn.lichviet.android.ui

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt
import vn.lichviet.android.BuildConfig
import vn.lichviet.android.data.CalendarDataCache
import vn.lichviet.android.data.HolidayDatabaseHelper
import vn.lichviet.android.data.PersonalEvent
import vn.lichviet.android.data.PreferencesManager
import vn.lichviet.android.data.PublicCalendarSyncService
import vn.lichviet.android.notification.EventReminderScheduler
import vn.lichviet.android.ui.components.AppUpdateDialog
import vn.lichviet.android.ui.components.ColdLaunchSplashState
import vn.lichviet.android.ui.components.LichVietSplashOverlay
import vn.lichviet.android.ui.components.PersonalEventEditorDialog
import vn.lichviet.android.ui.screens.MonthCalendarScreen
import vn.lichviet.android.ui.screens.SettingsScreen
import vn.lichviet.android.ui.screens.TodayScreen
import vn.lichviet.android.ui.screens.ToolsScreen
import vn.lichviet.android.ui.theme.FestiveThemeResolver
import vn.lichviet.android.ui.theme.InkSecondary
import vn.lichviet.android.ui.theme.LichVietTheme
import vn.lichviet.android.ui.theme.LocalFestiveTheme
import vn.lichviet.android.update.AppReleaseInfo
import vn.lichviet.android.update.AppUpdateManager
import vn.lichviet.android.update.UpdateCheckResult
import vn.lichviet.android.widget.TodayLunarWidgetProvider
import vn.lichviet.android.widget.WideLunarWidgetProvider
import vn.lichviet.shared.DayDetail
import vn.lichviet.shared.SolarDate
import vn.lichviet.shared.VietnameseLunarCalendar
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private enum class AppTab(val label: String, val icon: ImageVector) {
    TODAY("Hôm nay", Icons.Rounded.Today),
    MONTH("Lịch tháng", Icons.Rounded.CalendarMonth),
    TOOLS("Tiện ích", Icons.Rounded.Explore),
    SETTINGS("Cài đặt", Icons.Rounded.Settings)
}

@Composable
fun LichVietApp(initialPreviewDate: SolarDate? = null) {
    val context = LocalContext.current
    val db = remember { HolidayDatabaseHelper(context.applicationContext) }
    val cache = remember(db) { CalendarDataCache(db) }
    val prefs = remember { PreferencesManager(context.applicationContext) }
    val scope = rememberCoroutineScope()

    val todaySolar = remember {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        SolarDate(
            day = cal.get(Calendar.DAY_OF_MONTH),
            month = cal.get(Calendar.MONTH) + 1,
            year = cal.get(Calendar.YEAR)
        )
    }

    var currentTab by remember { mutableStateOf(AppTab.TODAY) }
    val visitedTabs = remember { mutableStateListOf(AppTab.TODAY) }
    var todayViewDate by remember { mutableStateOf(initialPreviewDate ?: todaySolar) }
    var selectedDate by remember { mutableStateOf(todaySolar) }
    var displayMonth by remember { mutableIntStateOf(todaySolar.month) }
    var displayYear by remember { mutableIntStateOf(todaySolar.year) }
    var dataVersion by remember { mutableIntStateOf(0) }
    var showSplash by remember {
        mutableStateOf(initialPreviewDate == null && prefs.splashEnabled && !ColdLaunchSplashState.hasShownSplash)
    }
    var showFolkCalendar by remember { mutableStateOf(prefs.showFolkCalendar) }
    var showAuspiciousHours by remember { mutableStateOf(prefs.showAuspiciousHours) }

    // Personal event editor dialog state
    var editorDate by remember { mutableStateOf<SolarDate?>(null) }
    var editingEvent by remember { mutableStateOf<PersonalEvent?>(null) }
    var pendingUpdate by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var isAutoUpdatePrompt by remember { mutableStateOf(false) }

    // Prewarm current month & upcoming data off the main thread so tab switches are instant
    LaunchedEffect(todaySolar) {
        withContext(Dispatchers.IO) {
            cache.getDayDetail(todaySolar)
            cache.getMonthPageData(todaySolar.month, todaySolar.year)
        }
    }

    // Silent background auto-sync after entering the app (no manual sync button needed)
    LaunchedEffect(Unit) {
        delay(2_500L)
        PublicCalendarSyncService.fetchPublicVietnameseHolidays().onSuccess { events ->
            if (events.isNotEmpty()) {
                withContext(Dispatchers.IO) {
                    db.replaceOnlinePublicEvents(events)
                }
                prefs.lastSyncTimeMillis = System.currentTimeMillis()
                cache.invalidateHolidays()
                dataVersion++
                TodayLunarWidgetProvider.updateAll(context)
                WideLunarWidgetProvider.updateAll(context)
            }
        }
    }

    // Silent background check for new GitHub Release (at most once per 24h)
    LaunchedEffect(Unit) {
        val now = System.currentTimeMillis()
        val oneDayMs = 24L * 60L * 60L * 1000L
        if (now - prefs.lastUpdateCheckMillis >= oneDayMs) {
            delay(4_000L)
            val result = AppUpdateManager.checkLatestRelease(BuildConfig.VERSION_NAME)
            prefs.lastUpdateCheckMillis = System.currentTimeMillis()
            if (result is UpdateCheckResult.UpdateAvailable &&
                result.release.versionName != prefs.skippedUpdateVersion
            ) {
                isAutoUpdatePrompt = true
                pendingUpdate = result.release
            }
        }
    }

    val initialTodayDetail = remember(todayViewDate) {
        cache.getCachedDayDetail(todayViewDate) ?: VietnameseLunarCalendar.getDayDetail(todayViewDate)
    }
    val viewingTodayDetail by produceState(
        initialValue = initialTodayDetail,
        key1 = todayViewDate,
        key2 = dataVersion
    ) {
        value = cache.getDayDetail(todayViewDate)
    }

    val initialSelectedDetail = remember(selectedDate) {
        cache.getCachedDayDetail(selectedDate) ?: VietnameseLunarCalendar.getDayDetail(selectedDate)
    }
    val selectedDetail by produceState<DayDetail>(
        initialValue = initialSelectedDetail,
        key1 = selectedDate,
        key2 = dataVersion
    ) {
        value = cache.getDayDetail(selectedDate)
    }

    val themeDetail = if (currentTab == AppTab.MONTH) selectedDetail else viewingTodayDetail
    val activeFestiveTheme = remember(themeDetail.solar, themeDetail.lunar, themeDetail.canChi.yearCanChi) {
        FestiveThemeResolver.resolve(
            solar = themeDetail.solar,
            lunar = themeDetail.lunar,
            yearCanChi = themeDetail.canChi.yearCanChi
        )
    }

    val selectTab: (AppTab) -> Unit = remember(todaySolar) {
        { tab ->
            if (tab !in visitedTabs) {
                visitedTabs.add(tab)
            }
            if (tab == AppTab.TODAY) {
                if (currentTab == AppTab.TODAY) {
                    todayViewDate = todaySolar
                }
                selectedDate = todaySolar
            }
            currentTab = tab
        }
    }

    val jumpToDate: (SolarDate) -> Unit = remember {
        { date ->
            selectedDate = date
            displayMonth = date.month
            displayYear = date.year
            if (AppTab.MONTH !in visitedTabs) {
                visitedTabs.add(AppTab.MONTH)
            }
            currentTab = AppTab.MONTH
        }
    }

    // Personal Event Create/Edit/Delete Dialog
    editorDate?.let { targetDate ->
        PersonalEventEditorDialog(
            initialDate = targetDate,
            existingEvent = editingEvent,
            onDismiss = {
                editorDate = null
                editingEvent = null
            },
            onSave = { title, timeText, note, reminderEnabled, reminderHour, reminderMinute, reminderLeadMinutes ->
                val existing = editingEvent
                editorDate = null
                editingEvent = null
                scope.launch {
                    val savedEvent = withContext(Dispatchers.IO) {
                        if (existing == null) {
                            val newEvent = PersonalEvent(
                                title = title,
                                note = note,
                                solarDate = targetDate,
                                timeText = timeText,
                                reminderEnabled = reminderEnabled,
                                reminderHour = reminderHour,
                                reminderMinute = reminderMinute,
                                reminderLeadMinutes = reminderLeadMinutes
                            )
                            val id = db.insertPersonalEvent(newEvent)
                            newEvent.copy(id = id)
                        } else {
                            val updated = existing.copy(
                                title = title,
                                note = note,
                                timeText = timeText,
                                reminderEnabled = reminderEnabled,
                                reminderHour = reminderHour,
                                reminderMinute = reminderMinute,
                                reminderLeadMinutes = reminderLeadMinutes
                            )
                            db.updatePersonalEvent(updated)
                            updated
                        }
                    }
                    if (savedEvent.reminderEnabled) {
                        EventReminderScheduler.schedule(context, savedEvent)
                        Toast.makeText(
                            context,
                            String.format(
                                Locale.US,
                                "Đã hẹn nhắc lúc %02d:%02d ngày %s",
                                savedEvent.reminderHour,
                                savedEvent.reminderMinute,
                                savedEvent.solarDate.formatVn()
                            ),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        EventReminderScheduler.cancel(context, savedEvent.id)
                    }
                    cache.invalidatePersonalEvents()
                    dataVersion++
                }
            },
            onDelete = editingEvent?.let { existing ->
                {
                    editorDate = null
                    editingEvent = null
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            db.deletePersonalEvent(existing.id)
                        }
                        EventReminderScheduler.cancel(context, existing.id)
                        cache.invalidatePersonalEvents()
                        dataVersion++
                    }
                }
            }
        )
    }

    pendingUpdate?.let { release ->
        AppUpdateDialog(
            release = release,
            allowSkipVersion = isAutoUpdatePrompt,
            onDismiss = { pendingUpdate = null },
            onSkipVersion = { skippedVersion ->
                prefs.skippedUpdateVersion = skippedVersion
                pendingUpdate = null
            }
        )
    }

    // Subtle calm fade on tab switch without dizzy slide/scale transforms
    var previousTab by remember { mutableStateOf(currentTab) }
    val tabAlpha = remember { Animatable(1f) }
    LaunchedEffect(currentTab) {
        if (previousTab != currentTab) {
            previousTab = currentTab
            tabAlpha.snapTo(0.90f)
            tabAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
            )
        }
    }

    LichVietTheme(festiveTheme = activeFestiveTheme) {
        val currentBg = LocalFestiveTheme.current.background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(currentBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = tabAlpha.value }
            ) {
                KeepAliveTabHost(
                    visitedTabs = visitedTabs,
                    activeTab = currentTab
                ) { tab ->
                    when (tab) {
                        AppTab.TODAY -> TodayScreen(
                            viewingDate = todayViewDate,
                            today = todaySolar,
                            detail = viewingTodayDetail,
                            cache = cache,
                            dataVersion = dataVersion,
                            showFolkCalendar = showFolkCalendar,
                            showAuspiciousHours = showAuspiciousHours,
                            onChangeDate = { todayViewDate = it },
                            onResetToday = { todayViewDate = todaySolar },
                            onAddPersonalEvent = { date ->
                                editingEvent = null
                                editorDate = date
                            },
                            onEditPersonalEvent = { event ->
                                editingEvent = event
                                editorDate = event.solarDate
                            }
                        )

                        AppTab.MONTH -> MonthCalendarScreen(
                            displayMonth = displayMonth,
                            displayYear = displayYear,
                            today = todaySolar,
                            selectedDate = selectedDate,
                            selectedDetail = selectedDetail,
                            cache = cache,
                            dataVersion = dataVersion,
                            showFolkCalendar = showFolkCalendar,
                            onMonthYearChange = { m, y ->
                                displayMonth = m
                                displayYear = y
                            },
                            onSelectDate = { date ->
                                selectedDate = date
                            },
                            onAddPersonalEvent = { date ->
                                editingEvent = null
                                editorDate = date
                            },
                            onEditPersonalEvent = { event ->
                                editingEvent = event
                                editorDate = event.solarDate
                            }
                        )

                        AppTab.TOOLS -> ToolsScreen(
                            today = todaySolar,
                            cache = cache,
                            dataVersion = dataVersion,
                            onJumpToDate = jumpToDate,
                            onEditPersonalEvent = { event ->
                                editingEvent = event
                                editorDate = event.solarDate
                            }
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            prefs = prefs,
                            onDisplaySettingsChanged = { folk, hours ->
                                showFolkCalendar = folk
                                showAuspiciousHours = hours
                            },
                            onUpdateFound = { release ->
                                isAutoUpdatePrompt = false
                                pendingUpdate = release
                            }
                        )
                    }
                }
            }

            IosLiquidGlassTabBar(
                currentTab = currentTab,
                onSelectTab = selectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            if (showSplash) {
                LichVietSplashOverlay(
                    onFinished = {
                        ColdLaunchSplashState.hasShownSplash = true
                        showSplash = false
                    }
                )
            }
        }
    }
}

/**
 * Keeps visited tab compositions alive (preserving scroll positions, HorizontalPager state,
 * and local screen state) while only placing and drawing the currently active tab.
 * Eliminates dual-tree animation and expensive tab-switch recomposition.
 */
@Composable
private fun KeepAliveTabHost(
    visitedTabs: List<AppTab>,
    activeTab: AppTab,
    content: @Composable (AppTab) -> Unit
) {
    val activeIndex = visitedTabs.indexOf(activeTab).coerceAtLeast(0)
    Layout(
        content = {
            visitedTabs.forEach { tab ->
                key(tab) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        content(tab)
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { measurables, constraints ->
        // Measure only the active tab so inactive kept-alive tabs never cause frame drops
        val activePlaceable = measurables.getOrNull(activeIndex)?.measure(constraints)
        layout(constraints.maxWidth, constraints.maxHeight) {
            activePlaceable?.placeRelative(0, 0)
        }
    }
}

/**
 * Floating iOS 27 Liquid Glass bottom navigation bar supporting both tap and
 * interactive horizontal finger-scrubbing across tabs with GPU-only transforms.
 */
@Composable
private fun IosLiquidGlassTabBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val festive = LocalFestiveTheme.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentTabState by rememberUpdatedState(currentTab)
    val onSelectTabState by rememberUpdatedState(onSelectTab)
    val capsuleShape = RoundedCornerShape(32.dp)
    val pillShape = RoundedCornerShape(28.dp)

    val pillAnim = remember { Animatable(currentTab.ordinal.toFloat()) }
    var isScrubbing by remember { mutableStateOf(false) }
    var hoveredTabIndex by remember { mutableIntStateOf(currentTab.ordinal) }

    LaunchedEffect(currentTab, isScrubbing) {
        if (!isScrubbing) {
            hoveredTabIndex = currentTab.ordinal
            pillAnim.animateTo(
                targetValue = currentTab.ordinal.toFloat(),
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 540f)
            )
        }
    }

    val pillScaleX by animateFloatAsState(
        targetValue = if (isScrubbing) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f),
        label = "GlassPillScaleX"
    )
    val pillScaleY by animateFloatAsState(
        targetValue = if (isScrubbing) 1.10f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f),
        label = "GlassPillScaleY"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = capsuleShape,
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                )
                .clip(capsuleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.88f),
                            Color(0xFFF6F6FA).copy(alpha = 0.78f),
                            Color(0xFFEEEEF5).copy(alpha = 0.84f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.96f),
                            Color.White.copy(alpha = 0.55f),
                            Color(0xFFD2D6E2).copy(alpha = 0.50f)
                        )
                    ),
                    shape = capsuleShape
                )
                .padding(4.dp)
        ) {
            val tabCount = AppTab.entries.size
            val slotWidth = maxWidth / tabCount
            val slotWidthPx = with(LocalDensity.current) { slotWidth.toPx() }.coerceAtLeast(1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(slotWidthPx) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startX = down.position.x
                            val downIndex = (startX / slotWidthPx).toInt().coerceIn(0, tabCount - 1)
                            var scrubbingHere = false
                            var lastHovered = downIndex

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                if (change == null) {
                                    isScrubbing = false
                                    break
                                }
                                if (!change.pressed) {
                                    val chosen = AppTab.entries[if (scrubbingHere) lastHovered else downIndex]
                                    isScrubbing = false
                                    onSelectTabState(chosen)
                                    if (chosen == currentTabState && scrubbingHere) {
                                        // Re-settle pill smoothly back if already on that tab
                                        hoveredTabIndex = chosen.ordinal
                                    }
                                    break
                                }
                                if (abs(change.position.x - startX) > 10f || scrubbingHere) {
                                    if (!scrubbingHere) {
                                        scrubbingHere = true
                                        isScrubbing = true
                                        hoveredTabIndex = lastHovered
                                    }
                                    change.consume()
                                    val pillFraction = ((change.position.x / slotWidthPx) - 0.5f)
                                        .coerceIn(0f, (tabCount - 1).toFloat())
                                    scope.launch {
                                        pillAnim.snapTo(pillFraction)
                                    }
                                    val idx = pillFraction.roundToInt().coerceIn(0, tabCount - 1)
                                    if (idx != lastHovered) {
                                        lastHovered = idx
                                        hoveredTabIndex = idx
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            }
                        }
                    }
            ) {
                // Sliding refractive glass droplet behind active/scrubbed tab (GPU transform only)
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = pillAnim.value * slotWidthPx
                            scaleX = pillScaleX
                            scaleY = pillScaleY
                        }
                        .width(slotWidth)
                        .height(54.dp)
                        .clip(pillShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isScrubbing) 0.99f else 0.95f),
                                    festive.accentSoft.copy(alpha = if (isScrubbing) 0.72f else 0.58f)
                                )
                            )
                        )
                        .border(
                            width = if (isScrubbing) 1.25.dp else 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White,
                                    festive.accent.copy(alpha = if (isScrubbing) 0.34f else 0.20f)
                                )
                            ),
                            shape = pillShape
                        )
                )

                // Foreground tab items
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activeOrdinal = if (isScrubbing) hoveredTabIndex else currentTab.ordinal
                    AppTab.entries.forEach { tab ->
                        val highlighted = tab.ordinal == activeOrdinal
                        val tint by animateColorAsState(
                            targetValue = if (highlighted) festive.accentDark else InkSecondary,
                            animationSpec = tween(durationMillis = 120),
                            label = "GlassTabTint"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (highlighted) 1.08f else 1f,
                            animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
                            label = "GlassTabScale"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(pillShape),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
