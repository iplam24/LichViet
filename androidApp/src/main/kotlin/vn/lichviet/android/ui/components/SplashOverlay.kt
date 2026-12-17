package vn.lichviet.android.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vn.lichviet.android.ui.theme.CoralRedDark
import vn.lichviet.android.ui.theme.InkPrimary
import vn.lichviet.android.ui.theme.InkSecondary
import kotlin.math.PI
import kotlin.math.sin

/**
 * Process-scoped state so the artistic splash only runs once on cold launch,
 * never on activity resume or screen rotation.
 */
object ColdLaunchSplashState {
    var hasShownSplash: Boolean = false
}

@Composable
fun LichVietSplashOverlay(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val animationsDisabled = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) <= 0f
        } catch (_: Throwable) {
            false
        }
    }

    var visible by remember { mutableStateOf(!animationsDisabled) }
    var dismissed by remember { mutableStateOf(false) }

    // Respect system "Remove animations" setting immediately
    LaunchedEffect(animationsDisabled) {
        if (animationsDisabled && !dismissed) {
            dismissed = true
            ColdLaunchSplashState.hasShownSplash = true
            onFinished()
        }
    }

    if (animationsDisabled) return

    val sunProgress = remember { Animatable(0f) }
    val parallaxProgress = remember { Animatable(0f) }
    val birdProgress = remember { Animatable(0f) }
    val titleReveal = remember { Animatable(0f) }
    val sheenProgress = remember { Animatable(-0.4f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val subtitleOffsetY = remember { Animatable(14f) }

    fun finishSplash() {
        if (!dismissed) {
            dismissed = true
            visible = false
        }
    }

    // Total timeline ~1.6s including smooth fade-out to Today screen
    LaunchedEffect(Unit) {
        launch {
            sunProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
        }
        launch {
            parallaxProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
            )
        }
        launch {
            birdProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1400, easing = LinearEasing)
            )
        }
        launch {
            delay(180)
            titleReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(360)
            sheenProgress.animateTo(
                targetValue = 1.4f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(620)
            launch {
                subtitleAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                )
            }
            launch {
                subtitleOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                )
            }
        }
        delay(1320)
        finishSplash()
    }

    LaunchedEffect(visible) {
        if (!visible) {
            delay(280)
            ColdLaunchSplashState.hasShownSplash = true
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { finishSplash() }
                )
        ) {
            // Artistic Ivory Sky + Red Rising Sun + Multi-layered Pale Jade Mountains + Birds
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val sunT = sunProgress.value
                val paraT = parallaxProgress.value
                val birdT = birdProgress.value

                // 1. Warm Ivory Background Gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFCF9F2),
                            Color(0xFFF7F2E7),
                            Color(0xFFF1ECE0)
                        )
                    )
                )

                // 2. Red Sun Rising behind the mountains
                val sunStartY = h * 0.67f
                val sunEndY = h * 0.43f
                val sunY = sunStartY + (sunEndY - sunStartY) * sunT
                val sunCenter = Offset(w * 0.50f, sunY)
                val sunRadius = minOf(w, h) * 0.135f

                // Soft atmospheric glow around the rising sun
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF4D42).copy(alpha = 0.24f * sunT),
                            Color(0xFFFF8A65).copy(alpha = 0.09f * sunT),
                            Color.Transparent
                        ),
                        center = sunCenter,
                        radius = sunRadius * 2.5f
                    ),
                    radius = sunRadius * 2.5f,
                    center = sunCenter
                )

                // Crisp crimson sun disc
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE93B32),
                            Color(0xFFD62828)
                        ),
                        startY = sunY - sunRadius,
                        endY = sunY + sunRadius
                    ),
                    radius = sunRadius,
                    center = sunCenter
                )

                // 3. Far Pale Jade Mountain Layer (Parallax slowest)
                val farShiftY = (1f - paraT) * h * 0.03f
                val farShiftX = (paraT - 0.5f) * w * 0.015f
                val farMountain = Path().apply {
                    moveTo(-w * 0.05f + farShiftX, h)
                    lineTo(-w * 0.05f + farShiftX, h * 0.64f + farShiftY)
                    cubicTo(
                        w * 0.14f + farShiftX, h * 0.52f + farShiftY,
                        w * 0.28f + farShiftX, h * 0.56f + farShiftY,
                        w * 0.44f + farShiftX, h * 0.62f + farShiftY
                    )
                    cubicTo(
                        w * 0.62f + farShiftX, h * 0.68f + farShiftY,
                        w * 0.78f + farShiftX, h * 0.49f + farShiftY,
                        w * 1.05f + farShiftX, h * 0.60f + farShiftY
                    )
                    lineTo(w * 1.05f + farShiftX, h)
                    close()
                }
                drawPath(
                    path = farMountain,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFC5E3DC),
                            Color(0xFFDCEEE9)
                        ),
                        startY = h * 0.49f,
                        endY = h
                    )
                )

                // 4. Mid Jade Mountain Layer (Parallax medium)
                val midShiftY = (1f - paraT) * h * 0.055f
                val midShiftX = -(paraT - 0.5f) * w * 0.025f
                val midMountain = Path().apply {
                    moveTo(-w * 0.05f + midShiftX, h)
                    lineTo(-w * 0.05f + midShiftX, h * 0.71f + midShiftY)
                    cubicTo(
                        w * 0.18f + midShiftX, h * 0.58f + midShiftY,
                        w * 0.34f + midShiftX, h * 0.67f + midShiftY,
                        w * 0.52f + midShiftX, h * 0.71f + midShiftY
                    )
                    cubicTo(
                        w * 0.70f + midShiftX, h * 0.75f + midShiftY,
                        w * 0.84f + midShiftX, h * 0.59f + midShiftY,
                        w * 1.05f + midShiftX, h * 0.68f + midShiftY
                    )
                    lineTo(w * 1.05f + midShiftX, h)
                    close()
                }
                drawPath(
                    path = midMountain,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF93C9BF),
                            Color(0xFFBAE0D8)
                        ),
                        startY = h * 0.58f,
                        endY = h
                    )
                )

                // 5. Near Jade-Teal Mountain Layer (Parallax strongest)
                val nearShiftY = (1f - paraT) * h * 0.085f
                val nearShiftX = (paraT - 0.5f) * w * 0.035f
                val nearMountain = Path().apply {
                    moveTo(-w * 0.05f + nearShiftX, h)
                    lineTo(-w * 0.05f + nearShiftX, h * 0.80f + nearShiftY)
                    cubicTo(
                        w * 0.16f + nearShiftX, h * 0.72f + nearShiftY,
                        w * 0.36f + nearShiftX, h * 0.76f + nearShiftY,
                        w * 0.56f + nearShiftX, h * 0.81f + nearShiftY
                    )
                    cubicTo(
                        w * 0.76f + nearShiftX, h * 0.86f + nearShiftY,
                        w * 0.88f + nearShiftX, h * 0.73f + nearShiftY,
                        w * 1.05f + nearShiftX, h * 0.78f + nearShiftY
                    )
                    lineTo(w * 1.05f + nearShiftX, h)
                    close()
                }
                drawPath(
                    path = nearMountain,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF63A89C),
                            Color(0xFF8EC5BA)
                        ),
                        startY = h * 0.72f,
                        endY = h
                    )
                )

                // 6. Flying Birds gliding smoothly across the sky
                val birdColor = Color(0xFF3A524E).copy(alpha = 0.62f * sunT.coerceIn(0.2f, 1f))
                val birdStroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)

                fun drawBird(baseX: Float, baseY: Float, wingSpan: Float, phase: Float) {
                    val cx = baseX + birdT * w * 0.11f
                    val cy = baseY - birdT * h * 0.035f + sin((birdT * 2.5f + phase) * PI).toFloat() * 4.dp.toPx()
                    val flap = sin((birdT * 6.5f + phase) * PI).toFloat() * wingSpan * 0.32f
                    val path = Path().apply {
                        moveTo(cx - wingSpan, cy + wingSpan * 0.18f - flap)
                        quadraticBezierTo(cx - wingSpan * 0.45f, cy - wingSpan * 0.35f - flap * 0.4f, cx, cy)
                        quadraticBezierTo(cx + wingSpan * 0.45f, cy - wingSpan * 0.35f - flap * 0.4f, cx + wingSpan, cy + wingSpan * 0.18f - flap)
                    }
                    drawPath(path = path, color = birdColor, style = birdStroke)
                }

                drawBird(w * 0.24f, h * 0.36f, 8.5.dp.toPx(), 0.0f)
                drawBird(w * 0.33f, h * 0.32f, 6.8.dp.toPx(), 0.45f)
                drawBird(w * 0.63f, h * 0.34f, 7.5.dp.toPx(), 0.85f)
                drawBird(w * 0.71f, h * 0.38f, 5.8.dp.toPx(), 1.3f)
            }

            // Title & Subtitle positioned gracefully in the upper-middle sky
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(112.dp))

                // Bold Serif "Lịch Việt" with smooth left-to-right clip reveal + light sheen sweep
                Box(
                    modifier = Modifier
                        .clipToBounds()
                        .graphicsLayer { alpha = 0.99f }
                        .drawWithContent {
                            val revealWidth = size.width * titleReveal.value
                            clipRect(right = revealWidth) {
                                this@drawWithContent.drawContent()
                            }
                            // Light sheen sweeping across revealed text
                            val sheenX = size.width * sheenProgress.value
                            val sheenHalf = size.width * 0.22f
                            if (titleReveal.value > 0.05f && sheenProgress.value in -0.3f..1.35f) {
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFFFFF8E7).copy(alpha = 0.75f),
                                            Color.Transparent
                                        ),
                                        start = Offset(sheenX - sheenHalf, 0f),
                                        end = Offset(sheenX + sheenHalf, size.height)
                                    ),
                                    blendMode = BlendMode.SrcAtop
                                )
                            }
                        }
                ) {
                    Text(
                        text = "Lịch Việt",
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp,
                            lineHeight = 52.sp,
                            letterSpacing = 0.5.sp,
                            color = InkPrimary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle "Lịch của người Việt" appearing smoothly after
                Text(
                    text = "Lịch của người Việt",
                    style = TextStyle(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        letterSpacing = 0.6.sp,
                        color = CoralRedDark
                    ),
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = subtitleOffsetY.value.dp.toPx()
                        }
                        .alpha(subtitleAlpha.value)
                )
            }

            // Subtle tap-to-skip hint at bottom
            Text(
                text = "Chạm để bỏ qua",
                fontSize = 12.sp,
                color = InkSecondary.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 36.dp)
            )
        }
    }
}
