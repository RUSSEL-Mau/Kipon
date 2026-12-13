package com.kipon.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kipon.app.data.model.ExpenseCategory
import com.kipon.app.ui.theme.CategoryVisuals
import com.kipon.app.ui.theme.LocalKiponPalette
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * 3.dp full-width horizontal seasonal gradient bar pinned at the top edge of the app top bar.
 */
@Composable
fun TopSeasonalAccentRibbon(modifier: Modifier = Modifier) {
    val palette = LocalKiponPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(Brush.horizontalGradient(palette.ribbonColors))
    )
}

/**
 * Main Card (.glass-panel / .surface-hero):
 * RoundedCornerShape(24.dp), 1.dp subtle seasonal border, subtle vertical gradient fill,
 * and soft top inner highlight.
 */
@Composable
fun KiponGlassPanel(
    modifier: Modifier = Modifier,
    isHero: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalKiponPalette.current
    val shape = RoundedCornerShape(24.dp)
    val borderColor = if (isHero) palette.heroBorder else palette.border

    Column(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val fillBrush = Brush.verticalGradient(listOf(palette.cardStart, palette.cardEnd))
                val heroSheen = if (isHero) {
                    Brush.radialGradient(
                        colors = listOf(
                            palette.dialGlow.copy(alpha = if (palette.isDark) 0.22f else 0.11f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.85f
                    )
                } else null
                val insetPx = 24.dp.toPx()
                val strokePx = 0.8.dp.toPx()

                onDrawBehind {
                    drawRect(brush = fillBrush)
                    if (heroSheen != null) {
                        drawRect(brush = heroSheen)
                    }
                    drawLine(
                        color = palette.topInnerHighlight,
                        start = Offset(insetPx, strokePx),
                        end = Offset(size.width - insetPx, strokePx),
                        strokeWidth = strokePx
                    )
                }
            }
            .border(0.8.dp, borderColor, shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Metric & Preset Card: RoundedCornerShape(18.dp) with cached gradient fill and hairline border.
 */
@Composable
fun KiponMetricCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(15.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalKiponPalette.current
    val shape = RoundedCornerShape(18.dp)
    val base = modifier
        .clip(shape)
        .drawWithCache {
            val fillBrush = Brush.verticalGradient(listOf(palette.cardStart, palette.cardEnd))
            onDrawBehind {
                drawRect(brush = fillBrush)
            }
        }
        .border(0.8.dp, palette.border, shape)
        .let { if (onClick != null) it.clickable(role = Role.Button, onClick = onClick) else it }
        .padding(contentPadding)

    Column(modifier = base, content = content)
}

/**
 * Primary Seasonal CTA Button with vertical gradient seasonPrimaryStart -> seasonPrimaryEnd
 * and high-contrast seasonPrimaryText. Enforces >= 48dp touch ergonomics by default.
 */
@Composable
fun SeasonalPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(12.dp),
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val palette = LocalKiponPalette.current
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.primaryStart.copy(alpha = alpha),
                        palette.primaryEnd.copy(alpha = alpha)
                    )
                )
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

/**
 * Exact Category Icon Box: 36.dp RoundedCornerShape(12.dp) tinted box with matching border and icon.
 */
@Composable
fun CategoryIconBox(
    category: ExpenseCategory,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val token = CategoryVisuals.forCategory(category)
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(token.color.copy(alpha = 0.14f))
            .border(1.dp, token.color.copy(alpha = 0.30f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = token.icon,
            contentDescription = category.label,
            tint = token.color,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

/**
 * Kipon sprout-coin brand vector mark drawn crisply in Compose Canvas.
 */
@Composable
fun KiponLogoMark(modifier: Modifier = Modifier.size(30.dp)) {
    val palette = LocalKiponPalette.current
    Canvas(modifier = modifier) {
        val sx = size.width / 60f
        val sy = size.height / 66f

        // Left forked stem
        val leftStem = Path().apply {
            moveTo(25f * sx, 35.5f * sy)
            cubicTo(24.5f * sx, 29.5f * sy, 22.8f * sx, 25.5f * sy, 19.8f * sx, 22.5f * sy)
        }
        drawPath(
            path = leftStem,
            color = palette.primary,
            style = Stroke(width = 3.2f * sx, cap = StrokeCap.Round)
        )

        // Right forked stem
        val rightStem = Path().apply {
            moveTo(25.5f * sx, 35.5f * sy)
            cubicTo(26.2f * sx, 28.5f * sy, 29.2f * sx, 23.5f * sy, 34f * sx, 19.5f * sy)
        }
        drawPath(
            path = rightStem,
            color = palette.primary,
            style = Stroke(width = 3.4f * sx, cap = StrokeCap.Round)
        )

        // Left leaf
        val leftLeaf = Path().apply {
            moveTo(21.8f * sx, 24.8f * sy)
            cubicTo(15f * sx, 25f * sy, 8.2f * sx, 20f * sy, 6.2f * sx, 12f * sy)
            cubicTo(13.8f * sx, 11.4f * sy, 20.5f * sx, 15.6f * sy, 21.8f * sx, 24.8f * sy)
            close()
        }
        drawPath(
            path = leftLeaf,
            brush = Brush.linearGradient(
                colors = listOf(palette.primaryStart, palette.primaryEnd),
                start = Offset(6f * sx, 12f * sy),
                end = Offset(22f * sx, 25f * sy)
            )
        )

        // Right sweeping leaf
        val rightLeaf = Path().apply {
            moveTo(27.6f * sx, 25.2f * sy)
            cubicTo(28.2f * sx, 14f * sy, 37.5f * sx, 5.2f * sy, 53.5f * sx, 3.8f * sy)
            cubicTo(51.8f * sx, 17.5f * sy, 42.2f * sx, 25.4f * sy, 27.6f * sx, 25.2f * sy)
            close()
        }
        drawPath(
            path = rightLeaf,
            brush = Brush.linearGradient(
                colors = listOf(palette.primaryEnd, palette.primary, palette.secondary),
                start = Offset(27f * sx, 25f * sy),
                end = Offset(54f * sx, 4f * sy)
            )
        )

        // Coin body
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(palette.primaryStart, palette.primary, palette.primaryEnd),
                start = Offset(14f * sx, 35f * sy),
                end = Offset(38f * sx, 62f * sy)
            ),
            radius = 14.2f * sx,
            center = Offset(25.5f * sx, 48.5f * sy)
        )

        // Inner crescent highlight
        drawArc(
            color = Color.White.copy(alpha = 0.55f),
            startAngle = 140f,
            sweepAngle = 125f,
            useCenter = false,
            topLeft = Offset(14.5f * sx, 37.5f * sy),
            size = androidx.compose.ui.geometry.Size(22f * sx, 22f * sy),
            style = Stroke(width = 2.0f * sx, cap = StrokeCap.Round)
        )
    }
}

/**
 * Monogram badge for group split participants.
 */
@Composable
fun ParticipantMonogram(name: String, modifier: Modifier = Modifier) {
    val clean = name.trim()
    val parts = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
    val initials = when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        clean.length >= 2 -> clean.take(2).uppercase()
        else -> "FR"
    }
    val tones = listOf(
        Color(0xFF8B5CF6),
        Color(0xFF0EA5E9),
        Color(0xFF10B981),
        Color(0xFFF59E0B),
        Color(0xFFF43F5E)
    )
    val color = tones[abs(clean.hashCode()) % tones.size]
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

object MoneyFormatters {
    private val fullFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }

    fun formatMoney(amount: Double, symbol: String): String {
        val sign = if (amount < -0.004) "-" else ""
        return "$sign$symbol${fullFormat.format(abs(amount))}"
    }

    fun formatShortMoney(amount: Double, symbol: String): String {
        val sign = if (amount < -0.004) "-" else ""
        val v = abs(amount)
        return when {
            v >= 10000.0 -> "$sign$symbol${String.format(Locale.US, "%.1fk", v / 1000.0)}"
            v % 1.0 == 0.0 -> "$sign$symbol${NumberFormat.getIntegerInstance(Locale.US).format(v.toLong())}"
            else -> "$sign$symbol${String.format(Locale.US, "%.2f", v)}"
        }
    }

    fun formatRelativeTime(timestampMillis: Long): String {
        val diffMs = System.currentTimeMillis() - timestampMillis
        val diffMin = diffMs / 60_000L
        return when {
            diffMin < 1 -> "Just now"
            diffMin < 60 -> "${diffMin}m ago"
            diffMin < 1440 -> "${diffMin / 60}h ago"
            diffMin < 2880 -> "Yesterday"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestampMillis))
        }
    }
}
