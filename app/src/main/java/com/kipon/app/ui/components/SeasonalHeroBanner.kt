package com.kipon.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kipon.app.data.engine.SeasonEngine
import com.kipon.app.data.engine.SeasonId
import com.kipon.app.data.model.UserLocation
import com.kipon.app.ui.theme.LocalKiponPalette
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeasonalHeroBanner(
    seasonId: SeasonId,
    location: UserLocation,
    liveDate: LocalDate,
    onChangeLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current
    val shape = RoundedCornerShape(24.dp)
    val regionNote = SeasonEngine.regionNote(seasonId, location.latitude)
    val dateLabel = SeasonEngine.formatLiveDate(liveDate)

    val infiniteTransition = rememberInfiniteTransition(label = "seasonalHeroMotion")

    // Keep as State<Float> and read strictly inside Canvas draw phase (0 recompositions/sec!)
    val flightProgressState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heroFlightProgress"
    )

    val stridePhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heroStridePhase"
    )

    val pulseState = infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroPulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        palette.heroBannerStart,
                        palette.heroBannerMid,
                        palette.heroBannerEnd
                    )
                )
            )
            .border(0.8.dp, palette.heroBorder, shape)
    ) {
        // Animated seasonal artwork isolated onto its own GPU layer
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer()
        ) {
            when (seasonId) {
                SeasonId.CHRISTMAS -> drawChristmasHeroScene(
                    flightProgressState.value,
                    stridePhaseState.value,
                    pulseState.value,
                    palette.isDark
                )
                SeasonId.SPRING -> drawSpringHeroScene(stridePhaseState.value, pulseState.value, palette.isDark)
                SeasonId.SUMMER -> drawSummerHeroScene(stridePhaseState.value, palette.isDark)
                SeasonId.AUTUMN -> drawAutumnHeroScene(stridePhaseState.value, palette.isDark)
                SeasonId.WINTER -> drawWinterHeroScene(stridePhaseState.value, pulseState.value, palette.isDark)
            }
        }

        // Foreground Season & Location Content
        // During December, leave a clean 44.dp sky lane at the top so Santa's sleigh + 3 reindeer soar freely above text!
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    top = if (seasonId == SeasonId.CHRISTMAS) 54.dp else 14.dp,
                    bottom = 14.dp,
                    end = 88.dp
                ),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = seasonId.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.heading
                )
                Text(
                    text = "· $regionNote",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.primary,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }

            Text(
                text = seasonId.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = palette.body.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = location.formatFull(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.heading,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Change Location outlined button
            val btnShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(btnShape)
                    .background(
                        if (palette.isDark) Color.Black.copy(alpha = 0.36f)
                        else Color.White.copy(alpha = 0.88f)
                    )
                    .border(1.dp, palette.border, btnShape)
                    .clickable(role = Role.Button, onClick = onChangeLocationClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Explore,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Change Location",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.heading
                )
            }
        }
    }
}

private fun DrawScope.drawChristmasHeroScene(
    flightProgress: Float,
    stridePhase: Float,
    pulse: Float,
    isDark: Boolean
) {
    val w = size.width
    val h = size.height

    // Subtle starry night glow across the upper flight sky lane
    val starPositions = listOf(
        Offset(w * 0.12f, 14.dp.toPx()),
        Offset(w * 0.28f, 24.dp.toPx()),
        Offset(w * 0.48f, 12.dp.toPx()),
        Offset(w * 0.67f, 22.dp.toPx()),
        Offset(w * 0.84f, 14.dp.toPx())
    )
    starPositions.forEachIndexed { idx, pt ->
        val starAlpha = (if (idx % 2 == 0) pulse else (1.35f - pulse)).coerceIn(0.2f, 0.85f)
        val starCol = if (isDark) Color(0xFFFEF08A) else Color(0xFFD97706)
        drawCircle(color = starCol.copy(alpha = starAlpha * 0.7f), radius = 1.6.dp.toPx(), center = pt)
    }

    // 1. Full Animated Santa Claus + Sleigh + 3 Articulated Galloping Reindeer
    // Flies smoothly left-to-right across the dedicated upper sky corridor (never reverses!)
    val teamWidthPx = (w * 0.56f).coerceIn(175.dp.toPx(), 230.dp.toPx())
    val startX = -teamWidthPx * 0.85f
    val endX = w + teamWidthPx * 0.15f
    val currentX = startX + (endX - startX) * flightProgress
    val bobY = sin(flightProgress * 4f * PI.toFloat()) * 4.5.dp.toPx()
    val currentY = 6.dp.toPx() + bobY

    // Smooth mist fade-in on left edge and fade-out on right edge
    val edgeAlpha = when {
        flightProgress < 0.08f -> (flightProgress / 0.08f).coerceIn(0f, 1f)
        flightProgress > 0.90f -> ((1f - flightProgress) / 0.10f).coerceIn(0f, 1f)
        else -> 1f
    }

    drawSantaSleighTeam(
        originTopLeft = Offset(currentX, currentY),
        targetWidthPx = teamWidthPx,
        stridePhase = stridePhase,
        pulse = pulse,
        isDark = isDark,
        alpha = edgeAlpha
    )

    // 2. Detailed Layered Christmas Tree anchored in bottom-right corner
    drawDetailedChristmasTree(
        centerX = w - 44.dp.toPx(),
        baseY = h - 10.dp.toPx(),
        treeHeightPx = 86.dp.toPx(),
        pulse = pulse,
        isDark = isDark
    )
}

private fun DrawScope.drawSpringHeroScene(phase: Float, pulse: Float, isDark: Boolean) {
    val w = size.width
    val h = size.height

    val branch = Path().apply {
        moveTo(w + 4.dp.toPx(), 10.dp.toPx())
        quadraticTo(w - 42.dp.toPx(), 26.dp.toPx(), w - 82.dp.toPx(), 54.dp.toPx())
    }
    drawPath(
        path = branch,
        color = if (isDark) Color(0xFF8C5A6A) else Color(0xFF7C4A58),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
    )

    val blossoms = listOf(
        Offset(w - 22.dp.toPx(), 22.dp.toPx()),
        Offset(w - 48.dp.toPx(), 34.dp.toPx()),
        Offset(w - 72.dp.toPx(), 50.dp.toPx()),
        Offset(w - 30.dp.toPx(), 48.dp.toPx())
    )
    val petalColor = if (isDark) Color(0xFFF9A8D4) else Color(0xFFEC4899)
    blossoms.forEach { center ->
        for (i in 0 until 5) {
            val a = i * (2.0 * PI / 5.0)
            val px = center.x + cos(a).toFloat() * 5.dp.toPx()
            val py = center.y + sin(a).toFloat() * 5.dp.toPx()
            drawCircle(color = petalColor.copy(alpha = 0.85f), radius = 4.2.dp.toPx(), center = Offset(px, py))
        }
        drawCircle(color = Color(0xFFFDE68A), radius = 2.2.dp.toPx(), center = center)
    }

    val bx = w - 42.dp.toPx() + cos(phase * 2f * PI.toFloat()) * 10.dp.toPx()
    val by = h - 30.dp.toPx() + sin(phase * 4f * PI.toFloat()) * 5.dp.toPx()
    val wingScale = 0.55f + 0.45f * pulse
    drawOval(
        color = Color(0xFFF472B6).copy(alpha = 0.85f),
        topLeft = Offset(bx - 10.dp.toPx() * wingScale, by - 7.dp.toPx()),
        size = Size(10.dp.toPx() * wingScale, 9.dp.toPx())
    )
    drawOval(
        color = Color(0xFF34D399).copy(alpha = 0.85f),
        topLeft = Offset(bx, by - 7.dp.toPx()),
        size = Size(10.dp.toPx() * wingScale, 9.dp.toPx())
    )
}

private fun DrawScope.drawSummerHeroScene(phase: Float, isDark: Boolean) {
    val w = size.width
    val h = size.height
    val sunCenter = Offset(w - 36.dp.toPx(), 30.dp.toPx())
    val sunGold = Color(0xFFFBBF24)

    rotate(degrees = phase * 360f, pivot = sunCenter) {
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            val r1 = 15.dp.toPx()
            val r2 = 22.dp.toPx()
            drawLine(
                color = sunGold.copy(alpha = if (isDark) 0.7f else 0.85f),
                start = Offset(sunCenter.x + cos(a).toFloat() * r1, sunCenter.y + sin(a).toFloat() * r1),
                end = Offset(sunCenter.x + cos(a).toFloat() * r2, sunCenter.y + sin(a).toFloat() * r2),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(color = sunGold.copy(alpha = 0.25f), radius = 20.dp.toPx(), center = sunCenter)
    drawCircle(color = sunGold, radius = 12.dp.toPx(), center = sunCenter)

    val gullX = w - 84.dp.toPx() + sin(phase * 2f * PI.toFloat()) * 10.dp.toPx()
    val gullY = 26.dp.toPx()
    val gullStroke = if (isDark) Color(0xFFE0F2FE) else Color(0xFF0369A1)
    val gullPath = Path().apply {
        moveTo(gullX - 7.dp.toPx(), gullY)
        quadraticTo(gullX - 3.dp.toPx(), gullY - 4.dp.toPx(), gullX, gullY)
        quadraticTo(gullX + 3.dp.toPx(), gullY - 4.dp.toPx(), gullX + 7.dp.toPx(), gullY)
    }
    drawPath(gullPath, color = gullStroke.copy(alpha = 0.7f), style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))

    val waveColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val wavePath = Path().apply {
        moveTo(0f, h)
        val steps = 24
        for (i in 0..steps) {
            val x = w * (i.toFloat() / steps)
            val y = h - 12.dp.toPx() + sin(i * 0.7f + phase * 2f * PI.toFloat()) * 4.dp.toPx()
            lineTo(x, y)
        }
        lineTo(w, h)
        close()
    }
    drawPath(wavePath, color = waveColor.copy(alpha = if (isDark) 0.22f else 0.16f))
}

private fun DrawScope.drawAutumnHeroScene(phase: Float, isDark: Boolean) {
    val w = size.width
    val h = size.height

    val px = w - 36.dp.toPx()
    val py = h - 22.dp.toPx()
    val pumpkinOrange = if (isDark) Color(0xFFFB923C) else Color(0xFFEA580C)
    val pumpkinDeep = if (isDark) Color(0xFFEA580C) else Color(0xFFC2410C)

    drawOval(color = pumpkinDeep, topLeft = Offset(px - 20.dp.toPx(), py - 12.dp.toPx()), size = Size(18.dp.toPx(), 24.dp.toPx()))
    drawOval(color = pumpkinDeep, topLeft = Offset(px + 2.dp.toPx(), py - 12.dp.toPx()), size = Size(18.dp.toPx(), 24.dp.toPx()))
    drawOval(color = pumpkinOrange, topLeft = Offset(px - 12.dp.toPx(), py - 13.dp.toPx()), size = Size(24.dp.toPx(), 26.dp.toPx()))
    drawLine(
        color = Color(0xFF65A30D),
        start = Offset(px, py - 13.dp.toPx()),
        end = Offset(px + 3.dp.toPx(), py - 21.dp.toPx()),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )

    val leafCenter = Offset(w - 66.dp.toPx(), h - 34.dp.toPx() + sin(phase * 2f * PI.toFloat()) * 3.dp.toPx())
    rotate(degrees = -18f + sin(phase * 2f * PI.toFloat()) * 12f, pivot = leafCenter) {
        val leaf = Path().apply {
            moveTo(leafCenter.x, leafCenter.y - 11.dp.toPx())
            lineTo(leafCenter.x + 10.dp.toPx(), leafCenter.y + 2.dp.toPx())
            lineTo(leafCenter.x, leafCenter.y + 9.dp.toPx())
            lineTo(leafCenter.x - 10.dp.toPx(), leafCenter.y + 2.dp.toPx())
            close()
        }
        drawPath(leaf, color = Color(0xFFDC2626).copy(alpha = 0.85f))
    }
}

private fun DrawScope.drawWinterHeroScene(phase: Float, pulse: Float, isDark: Boolean) {
    val w = size.width
    val h = size.height

    val aurora = Path().apply {
        moveTo(w * 0.25f, 0f)
        cubicTo(
            w * 0.45f, h * 0.35f + sin(phase * 2f * PI.toFloat()) * 8.dp.toPx(),
            w * 0.70f, h * 0.12f,
            w, h * 0.36f
        )
        lineTo(w, 0f)
        close()
    }
    drawPath(
        path = aurora,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF2DD4BF).copy(alpha = if (isDark) 0.22f else 0.16f),
                Color(0xFF38BDF8).copy(alpha = if (isDark) 0.26f else 0.18f),
                Color(0xFF818CF8).copy(alpha = if (isDark) 0.22f else 0.15f)
            )
        )
    )

    val cx = w - 38.dp.toPx()
    val cy = h - 32.dp.toPx()
    val flakeColor = if (isDark) Color(0xFFE0F2FE) else Color(0xFF2563EB)
    rotate(degrees = phase * 60f, pivot = Offset(cx, cy)) {
        val r = 16.dp.toPx()
        for (i in 0 until 6) {
            val a = i * (PI / 3.0)
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            drawLine(
                color = flakeColor.copy(alpha = 0.78f),
                start = Offset(cx, cy),
                end = Offset(cx + dx * r, cy + dy * r),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            val mx = cx + dx * r * 0.62f
            val my = cy + dy * r * 0.62f
            val leftA = a + PI / 4.0
            val rightA = a - PI / 4.0
            drawLine(
                color = flakeColor.copy(alpha = 0.65f),
                start = Offset(mx, my),
                end = Offset(mx + cos(leftA).toFloat() * 5.dp.toPx(), my + sin(leftA).toFloat() * 5.dp.toPx()),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = flakeColor.copy(alpha = 0.65f),
                start = Offset(mx, my),
                end = Offset(mx + cos(rightA).toFloat() * 5.dp.toPx(), my + sin(rightA).toFloat() * 5.dp.toPx()),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    drawCircle(
        color = Color(0xFF38BDF8).copy(alpha = pulse * 0.7f),
        radius = 3.dp.toPx(),
        center = Offset(w - 66.dp.toPx(), h - 22.dp.toPx())
    )
}
