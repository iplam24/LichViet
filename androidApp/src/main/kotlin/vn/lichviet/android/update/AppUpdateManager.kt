package vn.lichviet.android.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import vn.lichviet.android.BuildConfig
import vn.lichviet.shared.AppVersionComparator
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

data class AppReleaseInfo(
    val versionName: String,
    val tagName: String,
    val releaseTitle: String,
    val changelog: String,
    val apkUrl: String,
    val apkFileName: String,
    val apkSizeBytes: Long,
    val releasePageUrl: String
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class NoReleasePublished(val currentVersion: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object AppUpdateManager {
    private const val GITHUB_RELEASES_API =
        "https://api.github.com/repos/iplam24/LichViet/releases/latest"
    const val GITHUB_RELEASES_PAGE = "https://github.com/iplam24/LichViet/releases"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val UPDATES_DIR_NAME = "updates"

    sealed interface InstallSessionEvent {
        data object Success : InstallSessionEvent
        data object Aborted : InstallSessionEvent
        data class Failed(val message: String) : InstallSessionEvent
    }

    private val _installEvents = MutableSharedFlow<InstallSessionEvent>(extraBufferCapacity = 4)
    val installEvents: SharedFlow<InstallSessionEvent> = _installEvents.asSharedFlow()

    fun emitInstallEvent(event: InstallSessionEvent) {
        _installEvents.tryEmit(event)
    }

    suspend fun checkLatestRelease(
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(GITHUB_RELEASES_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "LichViet-Android/$currentVersion")
            }

            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.NoReleasePublished(currentVersion)
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error("GitHub phản hồi lỗi HTTP $code")
            }

            val rawJson = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(rawJson)
            val tagName = json.optString("tag_name").trim()
            if (tagName.isEmpty()) {
                return@withContext UpdateCheckResult.NoReleasePublished(currentVersion)
            }

            val remoteVersion = AppVersionComparator.normalize(tagName)
            if (!AppVersionComparator.isNewer(remoteVersion, currentVersion)) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }

            val assets = json.optJSONArray("assets")
            var apkAsset: JSONObject? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val item = assets.optJSONObject(i) ?: continue
                    val assetName = item.optString("name")
                    if (assetName.endsWith(".apk", ignoreCase = true)) {
                        apkAsset = item
                        break
                    }
                }
            }

            val apkUrl = apkAsset?.optString("browser_download_url").orEmpty().trim()
            if (apkUrl.isEmpty()) {
                return@withContext UpdateCheckResult.Error("Bản $tagName chưa đính kèm tệp APK")
            }

            val releasePageUrl = json.optString("html_url")
                .ifBlank { GITHUB_RELEASES_PAGE }
            val releaseTitle = json.optString("name")
                .ifBlank { "Lịch Việt $tagName" }
            val changelog = json.optString("body").trim()
            val apkFileName = apkAsset?.optString("name")
                ?.takeIf { it.isNotBlank() }
                ?: "LichViet-$remoteVersion.apk"
            val apkSizeBytes = apkAsset?.optLong("size", -1L) ?: -1L

            UpdateCheckResult.UpdateAvailable(
                AppReleaseInfo(
                    versionName = remoteVersion,
                    tagName = tagName,
                    releaseTitle = releaseTitle,
                    changelog = changelog,
                    apkUrl = apkUrl,
                    apkFileName = apkFileName,
                    apkSizeBytes = apkSizeBytes,
                    releasePageUrl = releasePageUrl
                )
            )
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Không thể kết nối GitHub để kiểm tra cập nhật"
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: AppReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long, percent: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, UPDATES_DIR_NAME).apply {
            if (!exists()) mkdirs()
            listFiles()?.forEach { old -> runCatching { old.delete() } }
        }
        val safeName = release.apkFileName
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "LichViet-update.apk" }
        val tempFile = File(updatesDir, "$safeName.tmp")
        val targetFile = File(updatesDir, safeName)

        var conn: HttpURLConnection? = null
        try {
            var currentUrl = release.apkUrl
            var hops = 0
            while (hops < 5) {
                currentCoroutineContext().ensureActive()
                conn?.disconnect()
                conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Accept", "application/octet-stream")
                    setRequestProperty("User-Agent", "LichViet-Android/${BuildConfig.VERSION_NAME}")
                }
                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                    code == HttpURLConnection.HTTP_MOVED_TEMP ||
                    code == HttpURLConnection.HTTP_SEE_OTHER ||
                    code == 307 ||
                    code == 308
                ) {
                    val location = conn.getHeaderField("Location").orEmpty().trim()
                    if (location.isEmpty()) {
                        error("Liên kết chuyển hướng không hợp lệ")
                    }
                    currentUrl = URL(URL(currentUrl), location).toString()
                    hops++
                } else {
                    break
                }
            }

            val finalConn = requireNotNull(conn)
            val status = finalConn.responseCode
            if (status !in 200..299) {
                error("Tải thất bại (HTTP $status)")
            }

            val totalBytes = finalConn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            var downloadedBytes = 0L
            var lastReportedPercent = -2
            var lastReportedBytes = 0L

            BufferedInputStream(finalConn.inputStream, 16 * 1024).use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read
                        val percent = if (totalBytes > 0L) {
                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            -1
                        }
                        val shouldEmit = if (percent >= 0) {
                            percent != lastReportedPercent || percent == 100
                        } else {
                            downloadedBytes - lastReportedBytes >= 64 * 1024L
                        }
                        if (shouldEmit) {
                            lastReportedPercent = percent
                            lastReportedBytes = downloadedBytes
                            withContext(Dispatchers.Main) {
                                onProgress(downloadedBytes, totalBytes, percent)
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            withContext(Dispatchers.Main) {
                onProgress(downloadedBytes, totalBytes.coerceAtLeast(downloadedBytes), 100)
            }
            Result.success(targetFile)
        } catch (e: Exception) {
            runCatching { tempFile.delete() }
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
    }

    fun openUnknownSourcesSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    @Suppress("DEPRECATION")
    private fun extractSignatureDigests(packageManager: PackageManager, pkgInfo: android.content.pm.PackageInfo?): Set<String> {
        if (pkgInfo == null) return emptySet()
        val rawSignatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = pkgInfo.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            pkgInfo.signatures
        } ?: return emptySet()

        val md = MessageDigest.getInstance("SHA-256")
        return rawSignatures.map { sig ->
            md.digest(sig.toByteArray()).joinToString(":") { "%02X".format(it) }
        }.toSet()
    }

    @Suppress("DEPRECATION")
    fun verifyApkSignatureMatchesInstalled(context: Context, apkFile: File): Boolean {
        return runCatching {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                PackageManager.GET_SIGNATURES
            }
            val installedInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                pm.getPackageInfo(context.packageName, flags)
            }
            val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
            }
            val installedCerts = extractSignatureDigests(pm, installedInfo)
            val archiveCerts = extractSignatureDigests(pm, archiveInfo)
            if (installedCerts.isEmpty() || archiveCerts.isEmpty()) {
                true
            } else {
                installedCerts.intersect(archiveCerts).isNotEmpty()
            }
        }.getOrDefault(true)
    }

    suspend fun installApkViaPackageInstaller(context: Context, apkFile: File): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val installer = context.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                    setAppPackageName(context.packageName)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                    }
                }
                val sessionId = installer.createSession(params)
                val session = installer.openSession(sessionId)
                try {
                    session.openWrite("lichviet_update.apk", 0, apkFile.length()).use { out ->
                        FileInputStream(apkFile).use { input ->
                            input.copyTo(out)
                        }
                        session.fsync(out)
                    }
                    val callbackIntent = Intent(context, ApkInstallResultReceiver::class.java)
                    val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                    val statusIntent = PendingIntent.getBroadcast(
                        context,
                        sessionId,
                        callbackIntent,
                        flags
                    )
                    session.commit(statusIntent.intentSender)
                } catch (t: Throwable) {
                    runCatching { session.abandon() }
                    throw t
                } finally {
                    runCatching { session.close() }
                }
            }
        }

    fun cleanChangelogMarkdown(raw: String): String {
        return raw
            .replace(Regex("(?m)^#{1,6}\\s*"), "")
            .replace("**", "")
            .replace("__", "")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        }
    }
}
