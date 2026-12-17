package vn.lichviet.android.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import vn.lichviet.android.ui.theme.FestiveOccasion
import vn.lichviet.android.ui.theme.FestiveThemeSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FestiveHeroCanvas(
    festiveTheme: FestiveThemeSpec,
    lunarDay: Int,
    modifier: Modifier = Modifier
) {
    if (festiveTheme.occasion == FestiveOccasion.DEFAULT) {
        VietnamMountainHeroCanvas(modifier = modifier)
        return
    }

    if (festiveTheme.occasion == FestiveOccasion.LUNAR_MUNG1_RAM) {
        Box(modifier = modifier.fillMaxSize()) {
            VietnamMountainHeroCanvas(modifier = Modifier.fillMaxSize())
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.80f
                val cy = h * 0.28f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFF59E0B).copy(alpha = 0.26f),
                            Color(0xFFFDE68A).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = h * 0.26f
                    ),
                    radius = h * 0.26f,
                    center = Offset(cx, cy)
                )
                if (lunarDay == 1) {
                    val moonR = h * 0.085f
                    val crescent = Path().apply {
                        moveTo(cx + moonR * 0.35f, cy - moonR)
                        cubicTo(
                            cx - moonR * 0.75f, cy - moonR * 0.85f,
                            cx - moonR * 0.80f, cy + moonR * 0.85f,
                            cx + moonR * 0.35f, cy + moonR
                        )
                        cubicTo(
                            cx - moonR * 0.15f, cy + moonR * 0.55f,
                            cx - moonR * 0.15f, cy - moonR * 0.55f,
                            cx + moonR * 0.35f, cy - moonR
                        )
                        close()
                    }
                    drawPath(crescent, color = Color(0xFFF59E0B).copy(alpha = 0.82f))
                } else {
                    drawCircle(
                        color = Color(0xFFFBBF24).copy(alpha = 0.78f),
                        radius = h * 0.085f,
                        center = Offset(cx, cy)
                    )
                }
            }
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "FestiveHeroAnim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Phase"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (festiveTheme.occasion) {
            FestiveOccasion.TET_NGUYEN_DAN -> drawTetScene(w, h, phase, twinkle)
            FestiveOccasion.REUNIFICATION_30_4,
            FestiveOccasion.NATIONAL_DAY_2_9 -> drawNationalFlagAndFireworks(w, h, phase, twinkle)
            FestiveOccasion.TRUNG_THU -> drawTrungThuScene(w, h, phase, twinkle)
            FestiveOccasion.GIO_TO_HUNG_VUONG -> drawGioToScene(w, h, phase, twinkle)
            FestiveOccasion.WOMEN_DAY -> drawWomenDayScene(w, h, phase, twinkle)
            FestiveOccasion.TEACHER_DAY -> drawTeacherDayScene(w, h, phase, twinkle)
            FestiveOccasion.DEFAULT,
            FestiveOccasion.LUNAR_MUNG1_RAM -> Unit
        }

        // Left-side white readability scrim so solar day & lunar text stay razor-sharp
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White,
                    Color.White.copy(alpha = 0.94f),
                    Color.Transparent
                ),
                startX = 0f,
                endX = w * 0.56f
            )
        )
    }
}

private fun DrawScope.drawTetScene(w: Float, h: Float, phase: Float, twinkle: Float) {
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.White, Color(0xFFFFF8EB), Color(0xFFFFEBD2)),
            startX = w * 0.28f,
            endX = w
        )
    )

    // Subtle festive lanterns hanging top-right
    drawLantern(cx = w * 0.86f, cy = h * 0.22f, r = h * 0.085f, sway = sin(phase * 2f * PI.toFloat()) * 4f)
    drawLantern(cx = w * 0.72f, cy = h * 0.16f, r = h * 0.062f, sway = cos(phase * 2f * PI.toFloat()) * 3f)

    // Stylized plum/apricot branch arc bottom-right
    drawLine(
        color = Color(0xFF7C4A2D).copy(alpha = 0.42f),
        start = Offset(w * 1.02f, h * 0.72f),
        end = Offset(w * 0.62f, h * 0.92f),
        strokeWidth = 2.6.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Drifting hoa mai (gold) & hoa đào (pink) 5-petal blossoms
    val blossoms = listOf(
        Triple(0.62f, 0.12f, true),
        Triple(0.79f, 0.34f, false),
        Triple(0.92f, 0.48f, true),
        Triple(0.67f, 0.60f, false),
        Triple(0.84f, 0.74f, true),
        Triple(0.73f, 0.86f, false),
        Triple(0.94f, 0.18f, false),
        Triple(0.58f, 0.42f, true)
    )
    blossoms.forEachIndexed { idx, (bx, by, isGold) ->
        val progress = (phase + idx * 0.13f) % 1f
        val px = w * bx + sin((progress + idx) * 2f * PI.toFloat()) * 8.dp.toPx()
        val py = ((by + progress * 0.55f) % 1f) * h
        val color = if (isGold) Color(0xFFF59E0B) else Color(0xFFFB7185)
        drawFivePetalBlossom(
            center = Offset(px, py),
            radius = (5.5f + (idx % 3) * 1.8f).dp.toPx(),
            petalColor = color.copy(alpha = 0.65f),
            centerColor = Color(0xFFD97706).copy(alpha = 0.75f),
            rotationRad = progress * 2f * PI.toFloat()
        )
    }

    // Gold sparkles
    drawSparkle(Offset(w * 0.64f, h * 0.25f), 4.dp.toPx(), Color(0xFFF59E0B).copy(alpha = 0.5f * twinkle))
    drawSparkle(Offset(w * 0.90f, h * 0.62f), 5.dp.toPx(), Color(0xFFD32F2F).copy(alpha = 0.4f * twinkle))
}

private fun DrawScope.drawNationalFlagAndFireworks(w: Float, h: Float, phase: Float, twinkle: Float) {
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.White, Color(0xFFFFF5F4), Color(0xFFFFE1DE)),
            startX = w * 0.28f,
            endX = w
        )
    )

    // Stylized waving red flag banner on the right
    val waveOffset = sin(phase * 2f * PI.toFloat()) * h * 0.025f
    val flagPath = Path().apply {
        moveTo(w * 0.64f, h * 0.22f)
        cubicTo(
            w * 0.76f, h * 0.14f + waveOffset,
            w * 0.88f, h * 0.28f - waveOffset,
            w, h * 0.18f + waveOffset
        )
        lineTo(w, h * 0.76f + waveOffset)
        cubicTo(
            w * 0.86f, h * 0.82f - waveOffset,
            w * 0.74f, h * 0.68f + waveOffset,
            w * 0.64f, h * 0.74f
        )
        close()
    }
    drawPath(
        path = flagPath,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFDA251D).copy(alpha = 0.22f),
                Color(0xFFB91C1C).copy(alpha = 0.34f)
            ),
            start = Offset(w * 0.64f, h * 0.2f),
            end = Offset(w, h * 0.75f)
        )
    )

    // 5-point gold star centered inside banner
    drawFivePointStar(
        center = Offset(w * 0.82f, h * 0.47f + waveOffset * 0.4f),
        outerRadius = h * 0.145f,
        color = Color(0xFFFFCD00).copy(alpha = 0.72f)
    )

    // Animated firework bursts
    drawFireworkBurst(
        center = Offset(w * 0.67f, h * 0.24f),
        maxRadius = h * 0.16f,
        progress = (phase * 1.4f) % 1f,
        color = Color(0xFFF59E0B)
    )
    drawFireworkBurst(
        center = Offset(w * 0.91f, h * 0.78f),
        maxRadius = h * 0.14f,
        progress = (phase * 1.4f + 0.5f) % 1f,
        color = Color(0xFFEF4444)
    )
    drawSparkle(Offset(w * 0.70f, h * 0.82f), 4.5.dp.toPx(), Color(0xFFF59E0B).copy(alpha = 0.65f * twinkle))
}

private fun DrawScope.drawTrungThuScene(w: Float, h: Float, phase: Float, twinkle: Float) {
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.White, Color(0xFFF5F4FC), Color(0xFFE0E2FA)),
            startX = w * 0.28f,
            endX = w
        )
    )

    // Glowing golden full moon
    val moonCenter = Offset(w * 0.83f, h * 0.31f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFBBF24).copy(alpha = 0.36f),
                Color(0xFFFDE68A).copy(alpha = 0.12f),
                Color.Transparent
            ),
            center = moonCenter,
            radius = h * 0.34f
        ),
        radius = h * 0.34f,
        center = moonCenter
    )
    drawCircle(
        color = Color(0xFFFBBF24).copy(alpha = 0.82f),
        radius = h * 0.135f,
        center = moonCenter
    )

    // Twinkling stars
    listOf(0.64f to 0.20f, 0.72f to 0.45f, 0.93f to 0.18f, 0.68f to 0.78f, 0.90f to 0.68f).forEachIndexed { idx, (sx, sy) ->
        val alpha = if (idx % 2 == 0) twinkle else 1.25f - twinkle
        drawSparkle(
            center = Offset(w * sx, h * sy),
            radius = (3.5f + (idx % 2) * 1.5f).dp.toPx(),
            color = Color(0xFF4338CA).copy(alpha = (alpha * 0.5f).coerceIn(0.15f, 0.7f))
        )
    }

    // Floating star lanterns
    val sway1 = sin(phase * 2f * PI.toFloat()) * 4.dp.toPx()
    drawStarLantern(Offset(w * 0.73f + sway1, h * 0.68f), 11.dp.toPx(), Color(0xFFEA580C))
    drawStarLantern(Offset(w * 0.88f - sway1, h * 0.76f), 8.5.dp.toPx(), Color(0xFFD97706))
}

private fun DrawScope.drawGioToScene(w: Float, h: Float, phase: Float, twinkle: Float) {
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.White, Color(0xFFFCF7ED), Color(0xFFF7E8CC)),
            startX = w * 0.28f,
            endX = w
        )
    )

    // Slowly rotating 12-ray Đông Sơn bronze drum sun motif
    val center = Offset(w * 0.83f, h * 0.48f)
    val outerR = h * 0.24f
    val innerR = h * 0.10f
    val angleOffset = phase * 2f * PI.toFloat() / 6f

    drawCircle(
        color = Color(0xFFB45309).copy(alpha = 0.16f),
        radius = outerR * 1.18f,
        center = center,
        style = Stroke(width = 1.6.dp.toPx())
    )
    drawCircle(
        color = Color(0xFFB45309).copy(alpha = 0.22f),
        radius = outerR * 0.88f,
        center = center,
        style = Stroke(width = 1.2.dp.toPx())
    )
    drawCircle(
        color = Color(0xFFD97706).copy(alpha = 0.42f),
        radius = innerR,
        center = center
    )

    val rayCount = 12
    for (i in 0 until rayCount) {
        val a = angleOffset + i * (2f * PI.toFloat() / rayCount)
        val aPrev = a - 0.12f
        val aNext = a + 0.12f
        val ray = Path().apply {
            moveTo(center.x + cos(aPrev) * innerR * 1.1f, center.y + sin(aPrev) * innerR * 1.1f)
            lineTo(center.x + cos(a) * outerR, center.y + sin(a) * outerR)
            lineTo(center.x + cos(aNext) * innerR * 1.1f, center.y + sin(aNext) * innerR * 1.1f)
            close()
        }
        drawPath(ray, color = Color(0xFFB45309).copy(alpha = 0.34f))
    }

    drawSparkle(Offset(w * 0.65f, h * 0.25f), 4.dp.toPx(), Color(0xFFD97706).copy(alpha = 0.5f * twinkle))
    drawSparkle(Offset(w * 0.68f, h * 0.78f), 3.5.dp.toPx(), Color(0xFFB91C1C).copy(alpha = 0.4f * twinkle))
}

private fun DrawScope.drawWomenDayScene(w: Float, h: Float, phase: Float, twinkle: Float) {
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.White, Color(0xFFFFF5F9), Color(0xFFFCE3EE)),
            startX = w * 0.28f,
            endX = w
        )
    )
    val items = listOf(0.64f to 0.18f, 0.80f to 0.28f, 0.91f to 0.45f, 0.70f to 0.60f, 0.86f to 0.74f, 0.62f to 0.80f)
    items.forEachIndexed { idx, (bx, by) ->
        val progress = (phase + idx * 0.17f) % 1f
        val px = w * bx + sin(progress * 2f * PI.toFloat()) * 7.dp.toPx()
        val py = ((by + progress * 0.5f) % 1f) * h
        drawFivePetalBlossom(
            center = Offset(px, py),
            radius = (5.5f + (idx % 3) * 1.6f).dp.toPx(),
            petalColor = Color(0xFFEC4899).copy(alpha = 0.48f),
            centerColor = Color(0xFFF59E0B).copy(alpha = 0.65f),
            rotationRad = progress * 2f * PI.toFloat()
        )
    }
    drawSparkle(Offset(w * 0.88f, h * 0.22f), 4.dp.toPx(), Color(0xFFDB2777).copy(alpha = 0.45f * twinkle))
}

private fun DrawScope.drawTeacherDayScene(w: Float, h: Float, phase: Float, twinkle: Float) {
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.White, Color(0xFFF2FCFA), Color(0xFFD5F5EE)),
            startX = w * 0.28f,
            endX = w
        )
    )
    val items = listOf(0.66f to 0.20f, 0.82f to 0.32f, 0.91f to 0.56f, 0.72f to 0.72f, 0.86f to 0.82f)
    items.forEachIndexed { idx, (bx, by) ->
        val progress = (phase + idx * 0.2f) % 1f
        val px = w * bx + cos(progress * 2f * PI.toFloat()) * 6.dp.toPx()
        val py = ((by + progress * 0.45f) % 1f) * h
        val r = (5f + (idx % 2) * 2f).dp.toPx()
        val leaf = Path().apply {
            moveTo(px - r, py)
            quadraticTo(px, py - r * 0.9f, px + r, py)
            quadraticTo(px, py + r * 0.9f, px - r, py)
            close()
        }
        drawPath(
            path = leaf,
            color = (if (idx % 2 == 0) Color(0xFF0F766E) else Color(0xFFD97706)).copy(alpha = 0.38f)
        )
    }
    drawSparkle(Offset(w * 0.78f, h * 0.24f), 4.dp.toPx(), Color(0xFF0F766E).copy(alpha = 0.5f * twinkle))
}

private fun DrawScope.drawLantern(cx: Float, cy: Float, r: Float, sway: Float) {
    val x = cx + sway
    drawLine(
        color = Color(0xFFB45309).copy(alpha = 0.55f),
        start = Offset(cx, 0f),
        end = Offset(x, cy - r * 0.9f),
        strokeWidth = 1.4.dp.toPx()
    )
    drawRoundRect(
        color = Color(0xFFD32F2F).copy(alpha = 0.72f),
        topLeft = Offset(x - r * 0.9f, cy - r * 0.85f),
        size = Size(r * 1.8f, r * 1.6f),
        cornerRadius = CornerRadius(r * 0.7f, r * 0.7f)
    )
    drawRoundRect(
        color = Color(0xFFF59E0B).copy(alpha = 0.82f),
        topLeft = Offset(x - r * 0.45f, cy - r * 0.98f),
        size = Size(r * 0.9f, r * 0.22f),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )
    drawRoundRect(
        color = Color(0xFFF59E0B).copy(alpha = 0.82f),
        topLeft = Offset(x - r * 0.45f, cy + r * 0.72f),
        size = Size(r * 0.9f, r * 0.22f),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )
    drawLine(
        color = Color(0xFFF59E0B).copy(alpha = 0.7f),
        start = Offset(x, cy + r * 0.94f),
        end = Offset(x + sway * 0.4f, cy + r * 1.45f),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawFivePetalBlossom(
    center: Offset,
    radius: Float,
    petalColor: Color,
    centerColor: Color,
    rotationRad: Float
) {
    val petalDist = radius * 0.56f
    val petalR = radius * 0.46f
    for (i in 0 until 5) {
        val a = rotationRad + i * (2f * PI.toFloat() / 5f)
        drawCircle(
            color = petalColor,
            radius = petalR,
            center = Offset(center.x + cos(a) * petalDist, center.y + sin(a) * petalDist)
        )
    }
    drawCircle(color = centerColor, radius = radius * 0.26f, center = center)
}

private fun DrawScope.drawFivePointStar(center: Offset, outerRadius: Float, color: Color) {
    val innerRadius = outerRadius * 0.382f
    val path = Path()
    for (i in 0 until 10) {
        val angle = -PI.toFloat() / 2f + i * (PI.toFloat() / 5f)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + cos(angle) * r
        val y = center.y + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawStarLantern(center: Offset, radius: Float, color: Color) {
    drawCircle(
        color = color.copy(alpha = 0.16f),
        radius = radius * 1.2f,
        center = center
    )
    drawFivePointStar(center, radius, color.copy(alpha = 0.65f))
    drawLine(
        color = color.copy(alpha = 0.5f),
        start = Offset(center.x, center.y + radius * 0.7f),
        end = Offset(center.x, center.y + radius * 1.6f),
        strokeWidth = 1.4.dp.toPx()
    )
}

private fun DrawScope.drawFireworkBurst(center: Offset, maxRadius: Float, progress: Float, color: Color) {
    val r = maxRadius * (0.25f + progress * 0.75f)
    val alpha = (1f - progress).coerceIn(0f, 1f) * 0.68f
    val rayCount = 12
    for (i in 0 until rayCount) {
        val a = i * (2f * PI.toFloat() / rayCount)
        val p1 = Offset(center.x + cos(a) * r * 0.45f, center.y + sin(a) * r * 0.45f)
        val p2 = Offset(center.x + cos(a) * r, center.y + sin(a) * r)
        drawLine(
            color = color.copy(alpha = alpha),
            start = p1,
            end = p2,
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = color.copy(alpha = alpha * 1.1f),
            radius = 1.8.dp.toPx(),
            center = p2
        )
    }
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    drawLine(
        color = color,
        start = Offset(center.x - radius, center.y),
        end = Offset(center.x + radius, center.y),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(center.x, center.y - radius),
        end = Offset(center.x, center.y + radius),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round
    )
}
