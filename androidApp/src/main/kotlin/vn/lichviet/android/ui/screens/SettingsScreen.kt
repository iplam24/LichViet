package vn.lichviet.android.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import vn.lichviet.android.BuildConfig
import vn.lichviet.android.data.PreferencesManager
import vn.lichviet.android.icon.DynamicIconManager
import vn.lichviet.android.notification.DailyNotificationScheduler
import vn.lichviet.android.ui.components.IosFixedNavHeader
import vn.lichviet.android.ui.components.IosGroupedCard
import vn.lichviet.android.ui.components.IosHairlineDivider
import vn.lichviet.android.ui.components.IosSectionHeader
import vn.lichviet.android.ui.components.IosTimePickerDialog
import vn.lichviet.android.ui.theme.CardWhite
import vn.lichviet.android.ui.theme.CoralRed
import vn.lichviet.android.ui.theme.HairlineDivider
import vn.lichviet.android.ui.theme.InkPrimary
import vn.lichviet.android.ui.theme.InkSecondary
import vn.lichviet.android.ui.theme.IosBlue
import vn.lichviet.android.ui.theme.IosGreen
import vn.lichviet.android.ui.theme.LocalFestiveTheme
import vn.lichviet.android.ui.theme.SoftBorder
import vn.lichviet.android.ui.theme.WarmGold
import vn.lichviet.android.update.AppReleaseInfo
import vn.lichviet.android.update.AppUpdateManager
import vn.lichviet.android.update.UpdateCheckResult
import java.util.Locale

private const val SOURCE_REPO_URL = "https://github.com/iplam24/LichViet"
private const val CONTACT_EMAIL = "vxlcontact143@gmail.com"

@Composable
fun SettingsScreen(
    prefs: PreferencesManager,
    onDisplaySettingsChanged: (showFolkCalendar: Boolean, showAuspiciousHours: Boolean) -> Unit = { _, _ -> },
    onUpdateFound: (AppReleaseInfo) -> Unit = {}
) {
    val context = LocalContext.current
    val festive = LocalFestiveTheme.current
    val scope = rememberCoroutineScope()
    var notifEnabled by remember { mutableStateOf(prefs.dailyNotificationEnabled) }
    var notifHour by remember { mutableIntStateOf(prefs.notificationHour) }
    var notifMinute by remember { mutableIntStateOf(prefs.notificationMinute) }
    var showTimePicker by remember { mutableStateOf(false) }

    var dynamicIconEnabled by remember { mutableStateOf(prefs.dynamicIconEnabled) }
    var splashEnabled by remember { mutableStateOf(prefs.splashEnabled) }
    var showFolkCalendar by remember { mutableStateOf(prefs.showFolkCalendar) }
    var showAuspiciousHours by remember { mutableStateOf(prefs.showAuspiciousHours) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateStatusText by remember { mutableStateOf("Kiểm tra bản mới từ GitHub Releases") }

    val formattedTime = remember(notifHour, notifMinute) {
        String.format(Locale.US, "%02d:%02d", notifHour, notifMinute)
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notifEnabled = true
            prefs.dailyNotificationEnabled = true
            DailyNotificationScheduler.scheduleDaily(context, notifHour, notifMinute)
        } else {
            notifEnabled = false
            prefs.dailyNotificationEnabled = false
        }
    }

    if (showTimePicker) {
        IosTimePickerDialog(
            title = "Giờ thông báo hàng ngày",
            initialHour = notifHour,
            initialMinute = notifMinute,
            presets = listOf(6 to 30, 7 to 0, 7 to 30, 8 to 0),
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                notifHour = h
                notifMinute = m
                prefs.notificationHour = h
                prefs.notificationMinute = m
                if (notifEnabled) {
                    DailyNotificationScheduler.scheduleDaily(context, h, m)
                }
                showTimePicker = false
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        IosFixedNavHeader(title = "Cài đặt")

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Notifications & Dynamic Icon Group
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IosSectionHeader(title = "Nhắc nhở & Biểu tượng")
                    IosGroupedCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.NotificationsActive,
                                tint = CoralRed
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Nhắc lịch hàng ngày",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IosSwitch(
                                checked = notifEnabled,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            notifEnabled = true
                                            prefs.dailyNotificationEnabled = true
                                            DailyNotificationScheduler.scheduleDaily(context, notifHour, notifMinute)
                                        }
                                    } else {
                                        notifEnabled = false
                                        prefs.dailyNotificationEnabled = false
                                        DailyNotificationScheduler.cancelDaily(context)
                                    }
                                }
                            )
                        }

                        IosHairlineDivider(startIndent = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTimePicker = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.AccessTime,
                                tint = WarmGold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Giờ nhắc",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = festive.accentSoft
                            ) {
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = festive.accentDark,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        IosHairlineDivider(startIndent = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.Apps,
                                tint = IosBlue
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Biểu tượng số ngày",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IosSwitch(
                                checked = dynamicIconEnabled,
                                onCheckedChange = { checked ->
                                    dynamicIconEnabled = checked
                                    prefs.dynamicIconEnabled = checked
                                    if (checked) {
                                        DynamicIconManager.syncTodayIcon(context)
                                        DynamicIconManager.scheduleMidnightSync(context)
                                    } else {
                                        DynamicIconManager.restoreDefaultIcon(context)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Display & Experience Group
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IosSectionHeader(title = "Hiển thị")
                    IosGroupedCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.AutoAwesome,
                                tint = CoralRed
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Màn hình chào",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IosSwitch(
                                checked = splashEnabled,
                                onCheckedChange = { checked ->
                                    splashEnabled = checked
                                    prefs.splashEnabled = checked
                                }
                            )
                        }

                        IosHairlineDivider(startIndent = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.Visibility,
                                tint = IosGreen
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Lịch dân gian",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IosSwitch(
                                checked = showFolkCalendar,
                                onCheckedChange = { checked ->
                                    showFolkCalendar = checked
                                    prefs.showFolkCalendar = checked
                                    onDisplaySettingsChanged(showFolkCalendar, showAuspiciousHours)
                                }
                            )
                        }

                        IosHairlineDivider(startIndent = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.Schedule,
                                tint = WarmGold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Giờ Hoàng Đạo",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IosSwitch(
                                checked = showAuspiciousHours,
                                onCheckedChange = { checked ->
                                    showAuspiciousHours = checked
                                    prefs.showAuspiciousHours = checked
                                    onDisplaySettingsChanged(showFolkCalendar, showAuspiciousHours)
                                }
                            )
                        }
                    }
                }
            }

            // About Group
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IosSectionHeader(title = "Giới thiệu")
                    IosGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SettingsIconBadge(
                                    icon = Icons.Rounded.Info,
                                    tint = festive.accent
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Lịch Việt — Lịch của người Việt",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Phiên bản ${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = festive.accentDark
                                    )
                                }
                            }
                            Text(
                                text = "Ứng dụng tra cứu Âm Dương lịch chuẩn múi giờ Việt Nam (UTC+7), tích hợp lịch dân gian, chuyển đổi ngày, đếm ngược dịp lễ và nhắc nhở lịch hẹn cá nhân gọn nhẹ, hoạt động mượt mà ngay cả khi ngoại tuyến.",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp,
                                color = InkSecondary
                            )
                        }

                        IosHairlineDivider(startIndent = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isCheckingUpdate) {
                                    isCheckingUpdate = true
                                    updateStatusText = "Đang kiểm tra..."
                                    scope.launch {
                                        val result = AppUpdateManager.checkLatestRelease(BuildConfig.VERSION_NAME)
                                        prefs.lastUpdateCheckMillis = System.currentTimeMillis()
                                        when (result) {
                                            is UpdateCheckResult.UpdateAvailable -> {
                                                updateStatusText = "Có bản mới v${result.release.versionName}"
                                                onUpdateFound(result.release)
                                            }
                                            is UpdateCheckResult.UpToDate -> {
                                                updateStatusText = "Đang ở bản mới nhất (v${result.currentVersion})"
                                            }
                                            is UpdateCheckResult.NoReleasePublished -> {
                                                updateStatusText = "Chưa có bản phát hành trên GitHub"
                                            }
                                            is UpdateCheckResult.Error -> {
                                                updateStatusText = result.message
                                            }
                                        }
                                        isCheckingUpdate = false
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.SystemUpdate,
                                tint = IosGreen
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Kiểm tra cập nhật",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary
                                )
                                Text(
                                    text = updateStatusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = festive.accent
                                )
                            }
                        }

                        IosHairlineDivider(startIndent = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.Person,
                                tint = festive.accent
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tác giả",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary
                                )
                                Text(
                                    text = "Vũ Xuân Lâm",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary
                                )
                            }
                        }

                        IosHairlineDivider(startIndent = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_SENDTO,
                                                Uri.parse("mailto:$CONTACT_EMAIL?subject=${Uri.encode("Góp ý Lịch Việt")}")
                                            )
                                        )
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.Email,
                                tint = WarmGold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Email liên hệ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary
                                )
                                Text(
                                    text = CONTACT_EMAIL,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IosBlue
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Gửi email",
                                tint = InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IosHairlineDivider(startIndent = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(SOURCE_REPO_URL))
                                        )
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.Code,
                                tint = IosBlue
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mã nguồn GitHub",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "github.com/iplam24/LichViet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IosBlue
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Mở liên kết mã nguồn",
                                tint = InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp)) }
        }
    }
}

@Composable
private fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = IosGreen,
            uncheckedThumbColor = CardWhite,
            uncheckedTrackColor = HairlineDivider,
            uncheckedBorderColor = SoftBorder
        )
    )
}

@Composable
private fun SettingsIconBadge(
    icon: ImageVector,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(tint),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(19.dp)
        )
    }
}
