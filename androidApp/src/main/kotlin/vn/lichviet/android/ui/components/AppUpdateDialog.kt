package vn.lichviet.android.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import vn.lichviet.android.BuildConfig
import vn.lichviet.android.ui.theme.CardWhite
import vn.lichviet.android.ui.theme.CoralRed
import vn.lichviet.android.ui.theme.InkPrimary
import vn.lichviet.android.ui.theme.InkSecondary
import vn.lichviet.android.ui.theme.IosBackground
import vn.lichviet.android.ui.theme.LocalFestiveTheme
import vn.lichviet.android.update.AppReleaseInfo
import vn.lichviet.android.update.AppUpdateManager
import java.io.File

private sealed interface UpdateDownloadUiState {
    data object Idle : UpdateDownloadUiState
    data object Downloading : UpdateDownloadUiState
    data class NeedsInstallPermission(val apkFile: File) : UpdateDownloadUiState
    data class ReadyToInstall(val apkFile: File) : UpdateDownloadUiState
    data class Failed(val message: String) : UpdateDownloadUiState
}

@Composable
fun AppUpdateDialog(
    release: AppReleaseInfo,
    allowSkipVersion: Boolean,
    onDismiss: () -> Unit,
    onSkipVersion: (String) -> Unit
) {
    val context = LocalContext.current
    val festive = LocalFestiveTheme.current
    val scope = rememberCoroutineScope()

    var uiState by remember(release) { mutableStateOf<UpdateDownloadUiState>(UpdateDownloadUiState.Idle) }
    var downloadedBytes by remember(release) { mutableLongStateOf(0L) }
    var totalBytes by remember(release) { mutableLongStateOf(release.apkSizeBytes) }
    var progressPercent by remember(release) { mutableIntStateOf(0) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            downloadJob?.cancel()
        }
    }

    LaunchedEffect(Unit) {
        AppUpdateManager.installEvents.collect { event ->
            when (event) {
                AppUpdateManager.InstallSessionEvent.Success -> onDismiss()
                AppUpdateManager.InstallSessionEvent.Aborted -> Unit
                is AppUpdateManager.InstallSessionEvent.Failed -> {
                    uiState = UpdateDownloadUiState.Failed(event.message)
                }
            }
        }
    }

    fun installOrRequestPermission(apkFile: File) {
        if (!AppUpdateManager.verifyApkSignatureMatchesInstalled(context, apkFile)) {
            uiState = UpdateDownloadUiState.Failed(
                "Chữ ký APK trên GitHub khác với bản đang cài trên máy nên Android chặn cài đè. Hãy cài lại bản phát hành có cùng release keystore hoặc cấu hình 4 secret SIGNING_* trên GitHub."
            )
            return
        }
        if (AppUpdateManager.canInstallPackages(context)) {
            uiState = UpdateDownloadUiState.ReadyToInstall(apkFile)
            scope.launch {
                val sessionResult = AppUpdateManager.installApkViaPackageInstaller(context, apkFile)
                if (sessionResult.isFailure) {
                    val launched = AppUpdateManager.launchApkInstaller(context, apkFile)
                    if (!launched) {
                        uiState = UpdateDownloadUiState.Failed("Không thể mở trình cài đặt APK.")
                    }
                }
            }
        } else {
            uiState = UpdateDownloadUiState.NeedsInstallPermission(apkFile)
        }
    }

    val permissionSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val current = uiState
        if (current is UpdateDownloadUiState.NeedsInstallPermission) {
            if (AppUpdateManager.canInstallPackages(context)) {
                installOrRequestPermission(current.apkFile)
            }
        }
    }

    fun startDownload() {
        downloadJob?.cancel()
        downloadedBytes = 0L
        totalBytes = release.apkSizeBytes
        progressPercent = 0
        uiState = UpdateDownloadUiState.Downloading

        downloadJob = scope.launch {
            val result = AppUpdateManager.downloadApk(
                context = context,
                release = release,
                onProgress = { dl, total, pct ->
                    downloadedBytes = dl
                    if (total > 0L) totalBytes = total
                    progressPercent = pct
                }
            )
            result.onSuccess { apkFile ->
                installOrRequestPermission(apkFile)
            }.onFailure { err ->
                uiState = UpdateDownloadUiState.Failed(
                    err.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Tải bản cập nhật thất bại."
                )
            }
        }
    }

    val sizeLabel = remember(release.apkSizeBytes) {
        AppUpdateManager.formatFileSize(release.apkSizeBytes)
    }

    Dialog(
        onDismissRequest = {
            if (uiState !is UpdateDownloadUiState.Downloading) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = uiState !is UpdateDownloadUiState.Downloading,
            dismissOnClickOutside = uiState !is UpdateDownloadUiState.Downloading,
            usePlatformDefaultWidth = false
        )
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
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(festive.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Có bản cập nhật mới",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = festive.accentSoft
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME} → v${release.versionName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = festive.accentDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (sizeLabel.isNotBlank()) {
                                Text(
                                    text = sizeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                // Changelog box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = IosBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val cleanNotes = remember(release.changelog) {
                        AppUpdateManager.cleanChangelogMarkdown(release.changelog)
                    }
                    Text(
                        text = cleanNotes.ifBlank {
                            "Phiên bản mới cải thiện hiệu năng, độ ổn định và trải nghiệm Lịch Việt."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 19.sp,
                        color = InkPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    )
                }

                // Dynamic state section
                when (val state = uiState) {
                    UpdateDownloadUiState.Idle -> {
                        if (allowSkipVersion) {
                            TextButton(
                                onClick = { onSkipVersion(release.versionName) },
                                modifier = Modifier.align(Alignment.Start)
                            ) {
                                Text(
                                    text = "Bỏ qua phiên bản này",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text("Để sau", color = InkSecondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { startDownload() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = festive.accent)
                            ) {
                                Text("Cập nhật ngay", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    UpdateDownloadUiState.Downloading -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Đang tải tệp cài đặt...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary
                                )
                                val dlText = AppUpdateManager.formatFileSize(downloadedBytes)
                                val totText = AppUpdateManager.formatFileSize(totalBytes)
                                Text(
                                    text = if (progressPercent >= 0) {
                                        if (totText.isNotBlank()) "$progressPercent% ($dlText / $totText)" else "$progressPercent%"
                                    } else {
                                        dlText
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = festive.accentDark
                                )
                            }
                            if (progressPercent >= 0) {
                                LinearProgressIndicator(
                                    progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = festive.accent,
                                    trackColor = festive.accentSoft,
                                    strokeCap = StrokeCap.Round
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = festive.accent,
                                    trackColor = festive.accentSoft,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    downloadJob?.cancel()
                                    downloadJob = null
                                    uiState = UpdateDownloadUiState.Idle
                                }
                            ) {
                                Text("Hủy tải", color = CoralRed)
                            }
                        }
                    }

                    is UpdateDownloadUiState.NeedsInstallPermission -> {
                        Text(
                            text = "Để cài bản mới trực tiếp trong ứng dụng, hãy bật quyền \"Cài đặt ứng dụng không xác định\" cho Lịch Việt rồi quay lại.",
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp,
                            color = InkSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text("Đóng", color = InkSecondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    permissionSettingsLauncher.launch(
                                        AppUpdateManager.openUnknownSourcesSettingsIntent(context)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = festive.accent)
                            ) {
                                Text("Mở cài đặt quyền", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    is UpdateDownloadUiState.ReadyToInstall -> {
                        Text(
                            text = "Tệp cập nhật đã sẵn sàng. Nếu hộp thoại cài đặt chưa hiện, bấm \"Cài đặt lại\" bên dưới.",
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp,
                            color = InkSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text("Đóng", color = InkSecondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { installOrRequestPermission(state.apkFile) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = festive.accent)
                            ) {
                                Text("Cài đặt lại", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    is UpdateDownloadUiState.Failed -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralRed
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(release.releasePageUrl))
                                        )
                                    }
                                }
                            ) {
                                Text("Mở GitHub", color = InkSecondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { startDownload() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = festive.accent)
                            ) {
                                Text("Thử lại", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
