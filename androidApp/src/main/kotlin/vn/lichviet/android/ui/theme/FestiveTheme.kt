package vn.lichviet.android.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import vn.lichviet.shared.LunarDate
import vn.lichviet.shared.SolarDate

enum class FestiveOccasion {
    DEFAULT,
    TET_NGUYEN_DAN,
    GIO_TO_HUNG_VUONG,
    REUNIFICATION_30_4,
    NATIONAL_DAY_2_9,
    TRUNG_THU,
    WOMEN_DAY,
    TEACHER_DAY,
    LUNAR_MUNG1_RAM
}

data class FestiveThemeSpec(
    val occasion: FestiveOccasion,
    val bannerTitle: String?,
    val accent: Color,
    val accentDark: Color,
    val accentSoft: Color,
    val secondary: Color,
    val secondarySoft: Color,
    val background: Color
)

object FestiveThemeResolver {

    fun defaultTheme(): FestiveThemeSpec = FestiveThemeSpec(
        occasion = FestiveOccasion.DEFAULT,
        bannerTitle = null,
        accent = CoralRed,
        accentDark = CoralRedDark,
        accentSoft = CoralRedSoft,
        secondary = WarmGold,
        secondarySoft = WarmGoldSoft,
        background = IosBackground
    )

    fun resolve(
        solar: SolarDate,
        lunar: LunarDate,
        yearCanChi: String = ""
    ): FestiveThemeSpec {
        // 1. Tết Nguyên Đán (Mùng 1–3 Âm lịch)
        if (!lunar.isLeapMonth && lunar.month == 1 && lunar.day in 1..3) {
            val suffix = if (yearCanChi.isNotBlank()) " • $yearCanChi" else ""
            return FestiveThemeSpec(
                occasion = FestiveOccasion.TET_NGUYEN_DAN,
                bannerTitle = "Mùng ${lunar.day} Tết$suffix",
                accent = Color(0xFFD32F2F),
                accentDark = Color(0xFFB71C1C),
                accentSoft = Color(0xFFFFE5E0),
                secondary = Color(0xFFD4920A),
                secondarySoft = Color(0xFFFFF3CC),
                background = Color(0xFFFFF7EC)
            )
        }

        // 2. Giỗ Tổ Hùng Vương (10/3 Âm lịch)
        if (!lunar.isLeapMonth && lunar.month == 3 && lunar.day == 10) {
            return FestiveThemeSpec(
                occasion = FestiveOccasion.GIO_TO_HUNG_VUONG,
                bannerTitle = "Giỗ Tổ Hùng Vương • 10/3 ÂL",
                accent = Color(0xFFB45309),
                accentDark = Color(0xFF92400E),
                accentSoft = Color(0xFFFDECC8),
                secondary = Color(0xFFB91C1C),
                secondarySoft = Color(0xFFFEE2E2),
                background = Color(0xFFFAF5EB)
            )
        }

        // 3. Tết Trung Thu (14–15/8 Âm lịch)
        if (!lunar.isLeapMonth && lunar.month == 8 && lunar.day in 14..15) {
            return FestiveThemeSpec(
                occasion = FestiveOccasion.TRUNG_THU,
                bannerTitle = "Tết Trung Thu • Rằm tháng Tám",
                accent = Color(0xFF4338CA),
                accentDark = Color(0xFF312E81),
                accentSoft = Color(0xFFE0E7FF),
                secondary = Color(0xFFD97706),
                secondarySoft = Color(0xFFFEF3C7),
                background = Color(0xFFF4F3FB)
            )
        }

        // 4. Giải phóng miền Nam 30/4 & Quốc tế Lao động 1/5
        if ((solar.month == 4 && solar.day == 30) || (solar.month == 5 && solar.day == 1)) {
            return FestiveThemeSpec(
                occasion = FestiveOccasion.REUNIFICATION_30_4,
                bannerTitle = if (solar.day == 30) "Kỷ niệm 30/4 • Giải phóng miền Nam" else "Quốc tế Lao động 1/5",
                accent = Color(0xFFDC2626),
                accentDark = Color(0xFFB91C1C),
                accentSoft = Color(0xFFFEE2E2),
                secondary = Color(0xFFD97706),
                secondarySoft = Color(0xFFFEF3C7),
                background = Color(0xFFFDF4F3)
            )
        }

        // 5. Quốc khánh 2/9
        if (solar.month == 9 && solar.day == 2) {
            return FestiveThemeSpec(
                occasion = FestiveOccasion.NATIONAL_DAY_2_9,
                bannerTitle = "Quốc khánh 2/9 • Việt Nam",
                accent = Color(0xFFDA251D),
                accentDark = Color(0xFFA61B15),
                accentSoft = Color(0xFFFFE4E2),
                secondary = Color(0xFFCA8A04),
                secondarySoft = Color(0xFFFEF9C3),
                background = Color(0xFFFDF3F2)
            )
        }

        // 6. Ngày Phụ nữ (8/3 & 20/10)
        if ((solar.month == 3 && solar.day == 8) || (solar.month == 10 && solar.day == 20)) {
            return FestiveThemeSpec(
                occasion = FestiveOccasion.WOMEN_DAY,
                bannerTitle = if (solar.month == 3) "Quốc tế Phụ nữ 8/3" else "Ngày Phụ nữ Việt Nam 20/10",
                accent = Color(0xFFDB2777),
                accentDark = Color(0xFF9D174D),
                accentSoft = Color(0xFFFCE7F3),
                secondary = Color(0xFFD97706),
                secondarySoft = Color(0xFFFEF3C7),
                background = Color(0xFFFDF2F8)
            )
        }

        // 8. Ngày Nhà giáo Việt Nam 20/11
        if (solar.month == 11 && solar.day == 20) {
            return FestiveThemeSpec(
                occasion = FestiveOccasion.TEACHER_DAY,
                bannerTitle = "Ngày Nhà giáo Việt Nam 20/11",
                accent = Color(0xFF0F766E),
                accentDark = Color(0xFF115E59),
                accentSoft = Color(0xFFCCFBF1),
                secondary = Color(0xFFD97706),
                secondarySoft = Color(0xFFFEF3C7),
                background = Color(0xFFF0FDFA)
            )
        }

        // 9. Mùng 1 & Rằm Âm lịch
        if (!lunar.isLeapMonth && (lunar.day == 1 || lunar.day == 15)) {
            return defaultTheme().copy(
                occasion = FestiveOccasion.LUNAR_MUNG1_RAM,
                bannerTitle = if (lunar.day == 1) "Mùng 1 Âm lịch" else "Ngày Rằm Âm lịch"
            )
        }

        return defaultTheme()
    }
}

val LocalFestiveTheme = staticCompositionLocalOf { FestiveThemeResolver.defaultTheme() }
