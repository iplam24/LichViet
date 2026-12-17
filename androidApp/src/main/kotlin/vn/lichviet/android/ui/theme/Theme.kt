package vn.lichviet.android.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// iOS Calendar inspired light palette with coral red accent
val IosBackground = Color(0xFFF2F2F7)
val CardWhite = Color(0xFFFFFFFF)
val CoralRed = Color(0xFFFF3B30)
val CoralRedSoft = Color(0xFFFFECEA)
val CoralRedDark = Color(0xFFD7261E)
val WarmGold = Color(0xFFD97706)
val WarmGoldSoft = Color(0xFFFEF3C7)
val IosBlue = Color(0xFF007AFF)
val IosBlueSoft = Color(0xFFE5F1FF)
val IosGreen = Color(0xFF34C759)
val InkPrimary = Color(0xFF1C1C1E)
val InkSecondary = Color(0xFF6C6C70)
val InkTertiary = Color(0xFF8E8E93)
val HairlineDivider = Color(0xFFE5E5EA)
val SoftBorder = Color(0xFFD1D1D6)

// Legacy aliases kept for compatibility if referenced elsewhere
val VermilionRed = CoralRed
val CleanSurface = IosBackground

private val LichVietLightColors = lightColorScheme(
    primary = CoralRed,
    onPrimary = Color.White,
    primaryContainer = CoralRedSoft,
    onPrimaryContainer = CoralRedDark,
    secondary = WarmGold,
    onSecondary = Color.White,
    secondaryContainer = WarmGoldSoft,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = IosBlue,
    onTertiary = Color.White,
    tertiaryContainer = IosBlueSoft,
    onTertiaryContainer = Color(0xFF00408A),
    background = IosBackground,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFEFEFF4),
    onSurfaceVariant = InkSecondary,
    outline = SoftBorder,
    outlineVariant = HairlineDivider
)

val LichVietTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 34.sp,
        lineHeight = 41.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = InkPrimary
    ),
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        color = InkPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        color = InkPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
        color = InkPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = InkPrimary
    ),
    titleSmall = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = InkPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = InkPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = InkPrimary
    ),
    bodySmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        color = InkSecondary
    ),
    labelLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = InkPrimary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        color = InkSecondary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 13.sp,
        fontWeight = FontWeight.Medium,
        color = InkSecondary
    )
)

@Composable
fun LichVietTheme(
    festiveTheme: FestiveThemeSpec = FestiveThemeResolver.defaultTheme(),
    content: @Composable () -> Unit
) {
    val accent by animateColorAsState(
        targetValue = festiveTheme.accent,
        animationSpec = tween(350),
        label = "FestiveAccent"
    )
    val accentDark by animateColorAsState(
        targetValue = festiveTheme.accentDark,
        animationSpec = tween(350),
        label = "FestiveAccentDark"
    )
    val accentSoft by animateColorAsState(
        targetValue = festiveTheme.accentSoft,
        animationSpec = tween(350),
        label = "FestiveAccentSoft"
    )
    val secondary by animateColorAsState(
        targetValue = festiveTheme.secondary,
        animationSpec = tween(350),
        label = "FestiveSecondary"
    )
    val secondarySoft by animateColorAsState(
        targetValue = festiveTheme.secondarySoft,
        animationSpec = tween(350),
        label = "FestiveSecondarySoft"
    )
    val background by animateColorAsState(
        targetValue = festiveTheme.background,
        animationSpec = tween(350),
        label = "FestiveBackground"
    )

    val animatedTheme = festiveTheme.copy(
        accent = accent,
        accentDark = accentDark,
        accentSoft = accentSoft,
        secondary = secondary,
        secondarySoft = secondarySoft,
        background = background
    )

    val dynamicColors = LichVietLightColors.copy(
        primary = accent,
        primaryContainer = accentSoft,
        onPrimaryContainer = accentDark,
        secondary = secondary,
        secondaryContainer = secondarySoft,
        background = background
    )

    CompositionLocalProvider(LocalFestiveTheme provides animatedTheme) {
        MaterialTheme(
            colorScheme = dynamicColors,
            typography = LichVietTypography,
            content = content
        )
    }
}
