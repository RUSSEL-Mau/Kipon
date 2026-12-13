package com.kipon.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kipon.app.data.engine.BudgetStatusTone
import com.kipon.app.data.engine.DailyBudgetBreakdown
import com.kipon.app.ui.theme.CategoryVisuals
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SafeToSpendVaultCard(
    breakdown: DailyBudgetBreakdown,
    currencySymbol: String,
    strategyName: String,
    cycleDays: Int,
    currentDayIndex: Int,
    fixedBills: Double,
    savingsTarget: Double,
    hideBalances: Boolean = false,
    onLogSpendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current

    val rawFraction = if (breakdown.dailyTarget > 0.0) {
        (breakdown.safeToSpendToday / breakdown.dailyTarget).toFloat().coerceIn(0f, 1f)
    } else 0f

    val remainingFraction by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = tween(durationMillis = 420),
        label = "dialRemainingFraction"
    )

    val statusColor = when (breakdown.statusTone) {
        BudgetStatusTone.MINT -> if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
        BudgetStatusTone.AMBER -> if (palette.isDark) CategoryVisuals.amberStatus else CategoryVisuals.amberStatusLight
        BudgetStatusTone.ROSE -> if (palette.isDark) CategoryVisuals.roseStatus else CategoryVisuals.roseStatusLight
    }

    val arcStart = when (breakdown.statusTone) {
        BudgetStatusTone.MINT -> palette.dialArcStart
        BudgetStatusTone.AMBER -> Color(0xFFF59E0B)
        BudgetStatusTone.ROSE -> Color(0xFFFB7185)
    }
    val arcEnd = when (breakdown.statusTone) {
        BudgetStatusTone.MINT -> palette.dialArcEnd
        BudgetStatusTone.AMBER -> Color(0xFFD97706)
        BudgetStatusTone.ROSE -> Color(0xFFE11D48)
    }
    val tickLitColor = when (breakdown.statusTone) {
        BudgetStatusTone.MINT -> palette.dialTickLit
        BudgetStatusTone.AMBER -> if (palette.isDark) Color(0xFFFCD34D) else Color(0xFFD97706)
        BudgetStatusTone.ROSE -> if (palette.isDark) Color(0xFFFDA4AF) else Color(0xFFE11D48)
    }
    val glowColor = when (breakdown.statusTone) {
        BudgetStatusTone.MINT -> palette.dialGlow
        BudgetStatusTone.AMBER -> Color(0xFFF59E0B).copy(alpha = if (palette.isDark) 0.22f else 0.13f)
        BudgetStatusTone.ROSE -> Color(0xFFF43F5E).copy(alpha = if (palette.isDark) 0.24f else 0.12f)
    }

    val formattedSafe = MoneyFormatters.formatMoney(breakdown.safeToSpendToday, currencySymbol)
    val formattedTarget = MoneyFormatters.formatMoney(breakdown.dailyTarget, currencySymbol)
    val protectedTotal = max(0.0, fixedBills) + max(0.0, savingsTarget)
    val cyclePct = if (breakdown.netAllowance > 0.0) {
        min(100, ((breakdown.totalSpentCycle / breakdown.netAllowance) * 100.0).roundToInt())
    } else 0

    // Auto-size hero monetary readout inside dial face
    val heroFontSize = when {
        formattedSafe.length <= 7 -> 27.sp
        formattedSafe.length <= 9 -> 23.sp
        formattedSafe.length <= 11 -> 19.sp
        else -> 16.sp
    }

    KiponGlassPanel(
        modifier = modifier.fillMaxWidth(),
        isHero = true,
        contentPadding = PaddingValues(18.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Safe-to-Spend Vault",
                style = MaterialTheme.typography.titleMedium,
                color = palette.heading,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = breakdown.statusLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = if (breakdown.statusTone == BudgetStatusTone.ROSE) {
                "Today's cap exceeded — remaining days rebalance automatically."
            } else {
                "Available today while bills and savings stay protected."
            },
            style = MaterialTheme.typography.bodySmall,
            color = palette.muted
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Day $currentDayIndex of $cycleDays · $strategyName",
            style = MaterialTheme.typography.labelSmall,
            color = palette.body.copy(alpha = 0.85f)
        )

        Spacer(Modifier.height(14.dp))

        // 240.dp Circular Instrument Dial (Compose Canvas)
        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            val outerBezelStroke = if (palette.isDark) Color.White.copy(alpha = 0.07f) else Color(0x140F172A)
            val innerFaceStroke = if (palette.isDark) Color.White.copy(alpha = 0.11f) else Color(0x1F0F172A)
            val trackStroke = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0x140F172A)
            val unlitTickStroke = if (palette.isDark) Color.White.copy(alpha = 0.13f) else Color(0x240F172A)
            val dialMidStop = if (palette.isDark) Color(0xD9121320) else Color(0xF0FAFAFF)
            val dialEdgeStop = if (palette.isDark) Color(0xF20A0A12) else Color(0xFAFFFFFF)

            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val unit = size.minDimension / 280f

                // 1. Outer precision bezel ring
                drawCircle(
                    color = outerBezelStroke,
                    radius = 132f * unit,
                    center = center,
                    style = Stroke(width = 1.1.dp.toPx())
                )

                // 2. Inner radial aura-filled dial face
                val innerRadius = 84f * unit
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to glowColor,
                            0.68f to dialMidStop,
                            1.0f to dialEdgeStop
                        ),
                        center = center,
                        radius = innerRadius
                    ),
                    radius = innerRadius,
                    center = center
                )
                drawCircle(
                    color = innerFaceStroke,
                    radius = innerRadius,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // 3. Background progress track
                val arcRadius = 92f * unit
                val arcStrokePx = 5.dp.toPx()
                val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
                val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

                drawArc(
                    color = trackStroke,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = arcStrokePx)
                )

                // 4. Continuous 5.dp sweep-gradient remaining-budget arc starting at 12 o'clock (-90°)
                val sweepDeg = remainingFraction * 360f
                if (sweepDeg > 0.5f) {
                    rotate(degrees = -90f, pivot = center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                0.0f to arcStart,
                                0.55f to arcEnd,
                                1.0f to arcStart,
                                center = center
                            ),
                            startAngle = 0f,
                            sweepAngle = sweepDeg,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = arcStrokePx, cap = StrokeCap.Round)
                        )
                    }
                }

                // 5. 60 precision radial ticks around the perimeter (major every 5th, cardinal every 15th)
                val tickCount = 60
                val activeTicks = (remainingFraction * tickCount).roundToInt()
                val tickInnerR = 104f * unit

                for (idx in 0 until tickCount) {
                    val angleRad = -PI / 2.0 + (idx.toDouble() / tickCount) * 2.0 * PI
                    val isMajor = idx % 5 == 0
                    val isCardinal = idx % 15 == 0
                    val isLit = idx < activeTicks

                    val outerR = when {
                        isLit && isCardinal -> 124f * unit
                        isLit && isMajor -> 120f * unit
                        isLit -> 115f * unit
                        isMajor -> 114f * unit
                        else -> 111f * unit
                    }

                    val cosA = cos(angleRad).toFloat()
                    val sinA = sin(angleRad).toFloat()
                    val start = Offset(center.x + cosA * tickInnerR, center.y + sinA * tickInnerR)
                    val end = Offset(center.x + cosA * outerR, center.y + sinA * outerR)

                    val strokeColor = when {
                        breakdown.statusTone == BudgetStatusTone.ROSE && idx < 10 -> Color(0xFFFB7185)
                        isLit && isMajor -> palette.dialMajorTick
                        isLit -> tickLitColor
                        else -> unlitTickStroke
                    }
                    val strokeW = when {
                        isLit && isMajor -> 2.1.dp.toPx()
                        isLit -> 1.5.dp.toPx()
                        else -> 1.1.dp.toPx()
                    }

                    drawLine(
                        color = strokeColor,
                        start = start,
                        end = end,
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }

                // 6. White leading indicator dot with seasonal border at arc tip
                if (remainingFraction > 0.02f) {
                    val tipRad = -PI / 2.0 + remainingFraction * 2.0 * PI
                    val tipPos = Offset(
                        center.x + cos(tipRad).toFloat() * arcRadius,
                        center.y + sin(tipRad).toFloat() * arcRadius
                    )
                    drawCircle(color = Color.White, radius = 4.6.dp.toPx(), center = tipPos)
                    drawCircle(
                        color = arcEnd,
                        radius = 4.6.dp.toPx(),
                        center = tipPos,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }

            // Center Readout + Pill CTA Button
            Column(
                modifier = Modifier
                    .width(136.dp)
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (hideBalances) "${currencySymbol}••••" else formattedSafe,
                    style = KiponMonoStyles.dialHero.copy(fontSize = heroFontSize),
                    color = palette.heading,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "of $formattedTarget today",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                SeasonalPrimaryButton(
                    onClick = onLogSpendClick,
                    shape = CircleShape,
                    minHeight = 36.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = palette.primaryText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Log Spend",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryText
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Spacer(Modifier.height(12.dp))

        // Usable cycle spent progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Usable cycle spent",
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${MoneyFormatters.formatMoney(breakdown.totalSpentCycle, currencySymbol)} / ${
                    MoneyFormatters.formatMoney(breakdown.netAllowance, currencySymbol)
                } ($cyclePct%)",
                style = KiponMonoStyles.caption,
                color = palette.heading,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0x1A0F172A))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (cyclePct / 100f).coerceIn(0.03f, 1f))
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(palette.ribbonColors))
            )
        }

        Spacer(Modifier.height(14.dp))

        // 3-Column Footer Divider Row
        val footerAmountStyle = KiponMonoStyles.bodyAmount.copy(fontSize = 12.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Spent today",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = MoneyFormatters.formatMoney(breakdown.spentToday, currencySymbol),
                    style = footerAmountStyle,
                    color = palette.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .width(1.dp)
                    .height(32.dp)
                    .background(palette.divider)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Cycle left",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = MoneyFormatters.formatMoney(breakdown.remainingCycleNet, currencySymbol),
                    style = footerAmountStyle,
                    color = palette.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .width(1.dp)
                    .height(32.dp)
                    .background(palette.divider)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Protected",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val shieldTint = if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Protected",
                        tint = shieldTint,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = MoneyFormatters.formatMoney(protectedTotal, currencySymbol),
                        style = footerAmountStyle,
                        color = shieldTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
