package com.kipon.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kipon.app.data.engine.BudgetEngine
import com.kipon.app.data.model.ExpenseCategory
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.ui.theme.CategoryVisuals
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

private data class DayBarItem(
    val date: LocalDate,
    val shortLabel: String,
    val dayNumber: String,
    val total: Double,
    val count: Int,
    val isToday: Boolean,
    val items: List<ExpenseEntry>
)

private fun computeNiceCeiling(rawMax: Double): Double {
    val safeMax = max(20.0, rawMax)
    val rawStep = safeMax / 4.0
    val magnitude = 10.0.pow(floor(log10(rawStep)))
    val normalized = rawStep / magnitude
    val niceFactors = doubleArrayOf(1.0, 1.25, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 6.0, 7.5, 10.0)
    val factor = niceFactors.firstOrNull { it >= normalized } ?: 10.0
    return ((factor * magnitude * 4.0) * 100.0).roundToInt() / 100.0
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpendingRhythmCard(
    expenses: List<ExpenseEntry>,
    dailyTarget: Double,
    currencySymbol: String,
    liveDate: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current

    val days = remember(expenses, liveDate) {
        (6 downTo 0).map { offset ->
            val d = liveDate.minusDays(offset.toLong())
            val matching = expenses.filter { BudgetEngine.toLocalDate(it.timestampMillis) == d }
            val sum = (matching.sumOf { it.amount } * 100.0).roundToInt() / 100.0
            DayBarItem(
                date = d,
                shortLabel = if (offset == 0) "Today" else d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                dayNumber = d.dayOfMonth.toString(),
                total = sum,
                count = matching.size,
                isToday = offset == 0,
                items = matching
            )
        }
    }

    var selectedIdx by remember { mutableIntStateOf(6) }
    val activeDay = days.getOrElse(selectedIdx) { days.last() }

    val sevenDayTotal = remember(days) { (days.sumOf { it.total } * 100.0).roundToInt() / 100.0 }
    val sevenDayAvg = ((sevenDayTotal / 7.0) * 100.0).roundToInt() / 100.0
    val cleanCap = max(0.0, (dailyTarget * 100.0).roundToInt() / 100.0)
    val highestDay = days.maxOfOrNull { it.total } ?: 0.0
    val scaleCeiling = computeNiceCeiling(max(max(cleanCap * 1.20, highestDay * 1.15), 20.0))
    val capFrac = if (cleanCap > 0.0) (cleanCap / scaleCeiling).toFloat().coerceIn(0f, 1f) else 0f
    val daysWithinCap = if (cleanCap > 0.0) days.count { it.total <= cleanCap + 0.005 } else 7
    val selectedDelta = if (cleanCap > 0.0) cleanCap - activeDay.total else null

    val categoryMix = remember(expenses) {
        val grand = expenses.sumOf { it.amount }
        if (grand <= 0.0) emptyList()
        else ExpenseCategory.entries.mapNotNull { cat ->
            val s = expenses.filter { it.category == cat }.sumOf { it.amount }
            if (s <= 0.0) null else Triple(cat, s, ((s / grand) * 100.0).roundToInt())
        }.sortedByDescending { it.second }
    }

    KiponGlassPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        // Header & Selected Day Exact Readout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "7-Day Spending Rhythm",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.heading
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$daysWithinCap/7 days within cap",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.primary,
                    fontWeight = FontWeight.Medium
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = MoneyFormatters.formatMoney(activeDay.total, currencySymbol),
                    style = KiponMonoStyles.metricMedium,
                    color = palette.heading
                )
                val deltaColor = when {
                    selectedDelta == null -> palette.muted
                    selectedDelta >= -0.005 -> if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
                    else -> if (palette.isDark) CategoryVisuals.roseStatus else CategoryVisuals.roseStatusLight
                }
                Text(
                    text = if (selectedDelta != null) {
                        if (selectedDelta >= -0.005) {
                            "${MoneyFormatters.formatShortMoney(abs(selectedDelta), currencySymbol)} under cap"
                        } else {
                            "${MoneyFormatters.formatShortMoney(abs(selectedDelta), currencySymbol)} over cap"
                        }
                    } else {
                        "${activeDay.count} ${if (activeDay.count == 1) "item" else "items"}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = deltaColor
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = palette.divider)
        Spacer(Modifier.height(10.dp))

        // 3-Column Exact Calculated Metrics Strip
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("7-Day Total", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                Text(
                    text = MoneyFormatters.formatMoney(sevenDayTotal, currencySymbol),
                    style = KiponMonoStyles.bodyAmount,
                    color = palette.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Daily Avg", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                Text(
                    text = "${MoneyFormatters.formatShortMoney(sevenDayAvg, currencySymbol)}/d",
                    style = KiponMonoStyles.bodyAmount,
                    color = palette.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Daily Cap", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                Text(
                    text = MoneyFormatters.formatMoney(cleanCap, currencySymbol),
                    style = KiponMonoStyles.bodyAmount,
                    color = palette.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = palette.divider)
        Spacer(Modifier.height(14.dp))

        // Exact-Scale Bar Plot with Y-Axis Scale
        val plotHeight = 164.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Left Y-Axis Scale (100%, 75%, 50%, 25%, 0) aligned strictly to plotHeight
            Column(
                modifier = Modifier
                    .width(44.dp)
                    .height(plotHeight)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                val axisStyle = KiponMonoStyles.caption.copy(fontSize = 9.5.sp)
                Text(MoneyFormatters.formatShortMoney(scaleCeiling, currencySymbol), style = axisStyle, color = palette.muted, maxLines = 1)
                Text(MoneyFormatters.formatShortMoney(scaleCeiling * 0.75, currencySymbol), style = axisStyle, color = palette.muted, maxLines = 1)
                Text(MoneyFormatters.formatShortMoney(scaleCeiling * 0.50, currencySymbol), style = axisStyle, color = palette.muted, maxLines = 1)
                Text(MoneyFormatters.formatShortMoney(scaleCeiling * 0.25, currencySymbol), style = axisStyle, color = palette.muted, maxLines = 1)
                Text("${currencySymbol}0", style = axisStyle, color = palette.muted, maxLines = 1)
            }

            Column(modifier = Modifier.weight(1f)) {
                // Exact-Coordinate Plot Area
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(plotHeight)
                ) {
                    val plotHeightPx = constraints.maxHeight.toFloat()

                    // Guide lines + exact-coordinate dashed Daily Cap line
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val guideColor = palette.divider
                        for (i in 0..3) {
                            val y = size.height * (i / 4f)
                            drawLine(
                                color = guideColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 0.8.dp.toPx()
                            )
                        }
                        // Baseline (₱0)
                        drawLine(
                            color = palette.border,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.2.dp.toPx()
                        )
                        // Exact-coordinate dashed Daily Cap line
                        if (cleanCap > 0.0) {
                            val capY = size.height * (1f - capFrac)
                            drawLine(
                                color = palette.primary.copy(alpha = 0.90f),
                                start = Offset(0f, capY),
                                end = Offset(size.width, capY),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
                            )
                        }
                    }

                    // Exact-scale 7 vertical bars
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        days.forEachIndexed { idx, day ->
                            val exactFrac = if (day.total > 0.0) {
                                (day.total / scaleCeiling).toFloat().coerceIn(0f, 1f)
                            } else 0f
                            val animatedFrac by animateFloatAsState(
                                targetValue = exactFrac,
                                animationSpec = tween(260),
                                label = "exactBar$idx"
                            )
                            val isSelected = idx == selectedIdx
                            val isOver = cleanCap > 0.0 && day.total > cleanCap + 0.005
                            val isNear = cleanCap > 0.0 && !isOver && day.total >= cleanCap * 0.85

                            val barBrush = when {
                                isOver -> Brush.verticalGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48)))
                                isSelected -> Brush.verticalGradient(listOf(palette.dialArcStart, palette.primary))
                                isNear -> Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706)))
                                day.isToday -> Brush.verticalGradient(listOf(palette.primaryStart, palette.primaryEnd))
                                else -> Brush.verticalGradient(
                                    listOf(palette.primary.copy(alpha = 0.55f), palette.primaryEnd.copy(alpha = 0.42f))
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable(role = Role.Button) { selectedIdx = idx },
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                // Subtle selected column highlight
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                            .background(palette.primary.copy(alpha = 0.06f))
                                    )
                                }

                                if (day.total > 0.0) {
                                    val barHeightDp = (plotHeight * animatedFrac).coerceAtLeast(3.dp)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.74f)
                                            .height(barHeightDp)
                                            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                            .background(barBrush)
                                            .let {
                                                if (isSelected) it.border(
                                                    1.dp,
                                                    palette.heading.copy(alpha = 0.65f),
                                                    RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp)
                                                ) else it
                                            }
                                    )
                                } else {
                                    // Crisp zero-spend baseline pill
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.68f)
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) palette.primary else palette.muted.copy(alpha = 0.28f)
                                            )
                                    )
                                }
                            }
                        }
                    }

                    // Cap label anchored right at the exact Cap line Y coordinate
                    if (cleanCap > 0.0) {
                        val badgeY = (plotHeightPx * (1f - capFrac) - 24f).roundToInt().coerceIn(0, (plotHeightPx - 32f).roundToInt())
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset { IntOffset(0, badgeY) }
                                .clip(RoundedCornerShape(6.dp))
                                .background(palette.cardEnd.copy(alpha = 0.94f))
                                .border(0.8.dp, palette.primarySoftBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Cap ${MoneyFormatters.formatShortMoney(cleanCap, currencySymbol)}",
                                style = KiponMonoStyles.caption.copy(fontSize = 9.5.sp),
                                color = palette.primary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Interactive Day Selector Pills Row aligned strictly with the 7 bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    days.forEachIndexed { idx, day ->
                        val isSelected = idx == selectedIdx
                        val pillShape = RoundedCornerShape(10.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 38.dp)
                                .clip(pillShape)
                                .background(
                                    when {
                                        isSelected -> palette.primary
                                        day.isToday -> palette.primarySoft
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable(role = Role.Button) { selectedIdx = idx }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = day.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isSelected -> palette.primaryText
                                    day.isToday -> palette.primary
                                    else -> palette.muted
                                },
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = day.dayNumber,
                                style = KiponMonoStyles.caption.copy(fontSize = 9.5.sp),
                                color = when {
                                    isSelected -> palette.primaryText.copy(alpha = 0.85f)
                                    else -> palette.muted.copy(alpha = 0.8f)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Selected Day Itemized Breakdown
        if (activeDay.items.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = palette.divider)
            Spacer(Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Logged on ${activeDay.shortLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.heading
                )
                Text(
                    text = "${activeDay.count} ${if (activeDay.count == 1) "expense" else "expenses"}",
                    style = KiponMonoStyles.caption,
                    color = palette.muted
                )
            }

            Spacer(Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                activeDay.items.take(4).forEach { item ->
                    val token = CategoryVisuals.forCategory(item.category)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(token.color)
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.body,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = MoneyFormatters.formatShortMoney(item.amount, currencySymbol),
                            style = KiponMonoStyles.caption,
                            color = palette.heading
                        )
                    }
                }
            }
        }

        // Category Distribution Mix Bar
        if (categoryMix.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = palette.divider)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Cycle category mix", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                Text(
                    text = "${categoryMix.first().first.label} leads (${categoryMix.first().third}%)",
                    style = KiponMonoStyles.caption,
                    color = palette.heading
                )
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                categoryMix.forEach { (cat, _, pct) ->
                    val token = CategoryVisuals.forCategory(cat)
                    Box(
                        modifier = Modifier
                            .weight(max(pct, 4).toFloat())
                            .fillMaxHeight()
                            .background(token.color)
                    )
                }
            }
        }
    }
}
