package vn.lichviet.android.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build

class ApkInstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE
        )
        val rawMsg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirmIntent != null) {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching {
                        context.startActivity(confirmIntent)
                    }.onFailure { err ->
                        AppUpdateManager.emitInstallEvent(
                            AppUpdateManager.InstallSessionEvent.Failed(
                                err.localizedMessage ?: "Không thể mở hộp thoại cài đặt hệ thống."
                            )
                        )
                    }
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                AppUpdateManager.emitInstallEvent(AppUpdateManager.InstallSessionEvent.Success)
            }

            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                AppUpdateManager.emitInstallEvent(AppUpdateManager.InstallSessionEvent.Aborted)
            }

            PackageInstaller.STATUS_FAILURE_CONFLICT,
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> {
                AppUpdateManager.emitInstallEvent(
                    AppUpdateManager.InstallSessionEvent.Failed(
                        "Chữ ký hoặc phiên bản không tương thích với bản đang cài trên máy."
                    )
                )
            }

            else -> {
                val message = rawMsg.ifBlank { "Cài đặt thất bại (mã $status)." }
                AppUpdateManager.emitInstallEvent(
                    AppUpdateManager.InstallSessionEvent.Failed(message)
                )
            }
        }
    }
}
