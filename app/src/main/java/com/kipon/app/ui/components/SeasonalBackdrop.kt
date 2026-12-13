package com.kipon.app.ui.components

import android.provider.Settings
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
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kipon.app.data.engine.SeasonId
import com.kipon.app.ui.theme.LocalKiponPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class BackdropParticle(
    val xFrac: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speedMult: Float,
    val swayAmpDp: Float,
    val kind: Int,
    val alpha: Float
)

private val BACKDROP_PARTICLES = listOf(
    BackdropParticle(0.08f, 0.10f, 6.5f, 1.0f, 18f, 0, 0.54f),
    BackdropParticle(0.19f, 0.45f, 4.5f, 0.7f, 12f, 1, 0.36f),
    BackdropParticle(0.31f, 0.80f, 5.5f, 0.9f, 16f, 2, 0.46f),
    BackdropParticle(0.45f, 0.25f, 4.2f, 0.65f, 11f, 0, 0.34f),
    BackdropParticle(0.58f, 0.62f, 6.2f, 1.05f, 20f, 3, 0.52f),
    BackdropParticle(0.72f, 0.15f, 5.2f, 0.85f, 15f, 1, 0.44f),
    BackdropParticle(0.84f, 0.52f, 4.4f, 0.72f, 10f, 2, 0.38f),
    BackdropParticle(0.93f, 0.88f, 6.0f, 0.95f, 18f, 4, 0.50f),
    BackdropParticle(0.38f, 0.05f, 5.0f, 0.80f, 14f, 0, 0.42f),
    BackdropParticle(0.66f, 0.38f, 4.8f, 0.88f, 16f, 2, 0.44f)
)

/**
 * Zero-recomposition 60fps seasonal atmosphere & falling particles.
 * - Static background radial glows are cached via drawWithCache (0 per-frame allocations).
 * - Animation State<Float> values are read strictly inside Canvas draw scope (0 recompositions/sec).
 * - Isolated onto its own hardware layer via graphicsLayer().
 */
@Composable
fun SeasonalBackdrop(
    seasonId: SeasonId,
    reducedMotionOverride: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current
    val context = LocalContext.current

    val systemReduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
    val reduceMotion = systemReduceMotion || reducedMotionOverride

    val clockState: State<Float>
    val skyFlightState: State<Float>
    val stridePhaseState: State<Float>
    val pulseState: State<Float>

    if (reduceMotion) {
        clockState = remember { mutableFloatStateOf(0.25f) }
        skyFlightState = remember { mutableFloatStateOf(0.35f) }
        stridePhaseState = remember { mutableFloatStateOf(0.2f) }
        pulseState = remember { mutableFloatStateOf(0.8f) }
    } else {
        val transition = rememberInfiniteTransition(label = "seasonalBackdrop")
        clockState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "backdropClock"
        )
        skyFlightState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 22000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "backdropSkyFlight"
        )
        stridePhaseState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "backdropStride"
        )
        pulseState = transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "backdropPulse"
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Layer 1: Static seasonal background + 3 ambient radial glows (cached once per palette/size)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val c1 = Offset(size.width * 0.12f, size.height * 0.04f)
                    val r1 = size.width * 0.75f
                    val b1 = Brush.radialGradient(listOf(palette.bgGlow1, Color.Transparent), center = c1, radius = r1)

                    val c2 = Offset(size.width * 0.88f, size.height * 0.14f)
                    val r2 = size.width * 0.65f
                    val b2 = Brush.radialGradient(listOf(palette.bgGlow2, Color.Transparent), center = c2, radius = r2)

                    val c3 = Offset(size.width * 0.50f, size.height * 0.94f)
                    val r3 = size.width * 0.75f
                    val b3 = Brush.radialGradient(listOf(palette.bgGlow3, Color.Transparent), center = c3, radius = r3)

                    onDrawBehind {
                        drawRect(color = palette.background)
                        drawCircle(brush = b1, radius = r1, center = c1)
                        drawCircle(brush = b2, radius = r2, center = c2)
                        drawCircle(brush = b3, radius = r3, center = c3)
                    }
                }
        )

        // Layer 2: Hardware-isolated animated particles & ambient sleigh (draw-phase only)
        val leafPath = remember { Path() }
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer()
        ) {
            val clock = clockState.value
            val isDark = palette.isDark

            if (seasonId == SeasonId.CHRISTMAS) {
                val skyFlight = skyFlightState.value
                val teamW = 240.dp.toPx()
                val x = -teamW + (size.width + teamW * 1.25f) * skyFlight
                val y = size.height * 0.56f + sin(skyFlight * 3f * PI.toFloat()) * 22.dp.toPx()
                drawSantaSleighTeam(
                    originTopLeft = Offset(x, y),
                    targetWidthPx = teamW,
                    stridePhase = stridePhaseState.value,
                    pulse = pulseState.value,
                    isDark = isDark,
                    alpha = if (isDark) 0.40f else 0.32f
                )
            }

            BACKDROP_PARTICLES.forEach { p ->
                val progress = (p.yOffset + clock * p.speedMult) % 1.0f
                val y = -20.dp.toPx() + progress * (size.height + 40.dp.toPx())
                val sway = sin(progress * 2f * PI.toFloat() + p.xFrac * 10f) * p.swayAmpDp.dp.toPx()
                val x = size.width * p.xFrac + sway
                val r = p.radiusDp.dp.toPx()
                val angleDeg = (progress * 300f) + (p.kind * 45f)

                if (!isDark) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f * p.alpha),
                        radius = r * 1.45f,
                        center = Offset(x, y)
                    )
                }

                when (seasonId) {
                    SeasonId.CHRISTMAS -> drawChristmasParticle(Offset(x, y), r, p.kind, angleDeg, p.alpha, isDark)
                    SeasonId.SPRING -> drawSpringParticle(Offset(x, y), r, p.kind, angleDeg, p.alpha, isDark)
                    SeasonId.SUMMER -> drawSummerParticle(Offset(x, y), r, p.kind, angleDeg, p.alpha, isDark)
                    SeasonId.AUTUMN -> drawAutumnParticle(leafPath, Offset(x, y), r, p.kind, angleDeg, p.alpha, isDark)
                    SeasonId.WINTER -> drawWinterParticle(Offset(x, y), r, angleDeg, p.alpha, isDark)
                }
            }
        }
    }
}

private fun DrawScope.drawChristmasParticle(c: Offset, r: Float, kind: Int, rot: Float, alpha: Float, isDark: Boolean) {
    when (kind) {
        3 -> {
            val boxColor = if (isDark) Color(0xFFFB7185) else Color(0xFFBE123C)
            rotate(rot * 0.25f, c) {
                drawRoundRect(
                    color = boxColor.copy(alpha = alpha),
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2f, r * 2f),
                    cornerRadius = CornerRadius(r * 0.25f)
                )
                drawLine(Color(0xFFFBBF24).copy(alpha = alpha), Offset(c.x, c.y - r), Offset(c.x, c.y + r), strokeWidth = r * 0.35f)
                drawLine(Color(0xFFFBBF24).copy(alpha = alpha), Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = r * 0.35f)
            }
        }
        4 -> {
            val tone = if (isDark) Color(0xFF34D399) else Color(0xFF15803D)
            drawCircle(color = tone.copy(alpha = alpha), radius = r, center = c)
            drawCircle(color = Color.White.copy(alpha = alpha * 0.55f), radius = r * 0.3f, center = Offset(c.x - r * 0.3f, c.y - r * 0.3f))
        }
        else -> drawSnowflakeGlyph(c, r, rot, alpha, if (isDark) Color(0xFFF8FAFC) else Color(0xFF9F1239))
    }
}

private fun DrawScope.drawSpringParticle(c: Offset, r: Float, kind: Int, rot: Float, alpha: Float, isDark: Boolean) {
    val petal = when {
        kind == 3 -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
        isDark -> Color(0xFFF9A8D4)
        else -> Color(0xFFDB2777)
    }
    rotate(rot, c) {
        drawOval(
            color = petal.copy(alpha = alpha),
            topLeft = Offset(c.x - r * 1.1f, c.y - r * 0.65f),
            size = Size(r * 2.2f, r * 1.3f)
        )
    }
}

private fun DrawScope.drawSummerParticle(c: Offset, r: Float, kind: Int, rot: Float, alpha: Float, isDark: Boolean) {
    val color = when {
        kind % 2 == 0 -> Color(0xFFFBBF24)
        isDark -> Color(0xFF38BDF8)
        else -> Color(0xFF0284C7)
    }
    rotate(rot * 0.4f, c) {
        for (i in 0 until 5) {
            val a = i * (2.0 * PI / 5.0)
            drawLine(
                color = color.copy(alpha = alpha),
                start = c,
                end = Offset(c.x + cos(a).toFloat() * r * 1.15f, c.y + sin(a).toFloat() * r * 1.15f),
                strokeWidth = r * 0.35f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawAutumnParticle(path: Path, c: Offset, r: Float, kind: Int, rot: Float, alpha: Float, isDark: Boolean) {
    val color = when (kind % 3) {
        0 -> if (isDark) Color(0xFFFB923C) else Color(0xFFC2410C)
        1 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }
    rotate(rot, c) {
        path.reset()
        path.moveTo(c.x, c.y - r * 1.25f)
        path.lineTo(c.x + r * 1.1f, c.y + r * 0.1f)
        path.lineTo(c.x, c.y + r * 1.1f)
        path.lineTo(c.x - r * 1.1f, c.y + r * 0.1f)
        path.close()
        drawPath(path, color = color.copy(alpha = alpha))
    }
}

private fun DrawScope.drawWinterParticle(c: Offset, r: Float, rot: Float, alpha: Float, isDark: Boolean) {
    val color = if (isDark) Color(0xFFE0F2FE) else Color(0xFF2563EB)
    drawSnowflakeGlyph(c, r, rot, alpha, color)
}

private fun DrawScope.drawSnowflakeGlyph(c: Offset, r: Float, rot: Float, alpha: Float, color: Color) {
    rotate(rot * 0.4f, c) {
        for (i in 0 until 6) {
            val a = i * (PI / 3.0)
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            drawLine(
                color = color.copy(alpha = alpha),
                start = c,
                end = Offset(c.x + dx * r, c.y + dy * r),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
            val mx = c.x + dx * r * 0.6f
            val my = c.y + dy * r * 0.6f
            val side = r * 0.35f
            drawLine(
                color = color.copy(alpha = alpha * 0.8f),
                start = Offset(mx, my),
                end = Offset(mx + cos(a + PI / 4.0).toFloat() * side, my + sin(a + PI / 4.0).toFloat() * side),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = color.copy(alpha = alpha * 0.8f),
                start = Offset(mx, my),
                end = Offset(mx + cos(a - PI / 4.0).toFloat() * side, my + sin(a - PI / 4.0).toFloat() * side),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
