package vn.lichviet.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import vn.lichviet.android.data.PreferencesManager
import vn.lichviet.android.icon.DynamicIconManager
import vn.lichviet.android.ui.LichVietApp
import vn.lichviet.shared.SolarDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Self-heal MainActivity if disabled by an older version, ensure single launcher alias,
        // and keep midnight sync scheduled
        val prefs = PreferencesManager(this)
        DynamicIconManager.ensureLauncherIntegrity(this, prefs.dynamicIconEnabled)
        DynamicIconManager.scheduleMidnightSync(this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )
        val previewDate = intent?.getStringExtra("preview_date")?.let { raw ->
            val parts = raw.split("-")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull()
                val m = parts[1].toIntOrNull()
                val d = parts[2].toIntOrNull()
                if (y != null && m != null && d != null && y in 1900..2100 && m in 1..12 && d in 1..31) {
                    SolarDate(d, m, y)
                } else null
            } else null
        }

        setContent {
            LichVietApp(initialPreviewDate = previewDate)
        }
    }
}
