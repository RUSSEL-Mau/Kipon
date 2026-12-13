package com.kipon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kipon.app.data.model.ExpenseCategory
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.data.model.QuickPreset
import com.kipon.app.ui.KiponUiState
import com.kipon.app.ui.components.CategoryIconBox
import com.kipon.app.ui.components.KiponGlassPanel
import com.kipon.app.ui.components.KiponMetricCard
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.SafeToSpendVaultCard
import com.kipon.app.ui.components.SeasonalHeroBanner
import com.kipon.app.ui.components.SpendingRhythmCard
import com.kipon.app.ui.theme.CategoryVisuals
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import kotlin.math.abs

@Composable
fun HomeScreen(
    state: KiponUiState,
    onChangeLocationClick: () -> Unit,
    onEditPresetsClick: () -> Unit,
    onPresetTap: (QuickPreset) -> Unit,
    onLogSpendClick: () -> Unit,
    onOpenSplitsClick: () -> Unit,
    onOpenActivityClick: () -> Unit,
    onEditExpense: (ExpenseEntry) -> Unit,
    onDeleteExpense: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    var selectedCategory by remember { mutableStateOf<ExpenseCategory?>(null) }

    val recentExpenses = remember(state.expenses, selectedCategory) {
        val filtered = if (selectedCategory == null) state.expenses
        else state.expenses.filter { it.category == selectedCategory }
        filtered.take(6)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Compact Seasonal Hero Banner Card
        item(key = "hero_banner") {
            SeasonalHeroBanner(
                seasonId = state.seasonId,
                location = state.location,
                liveDate = state.liveDate,
                onChangeLocationClick = onChangeLocationClick
            )
        }

        // 2. Quick Everyday Tap Horizontal Scroll Row
        item(key = "quick_presets") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Everyday Tap",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.body
                    )
                    Text(
                        text = "Edit Presets",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button, onClick = onEditPresetsClick)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.presets, key = { it.id }) { preset ->
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.cardStart)
                                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                                .clickable(role = Role.Button) { onPresetTap(preset) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CategoryIconBox(category = preset.category, size = 36.dp)
                            Column {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.heading,
                                    maxLines = 1
                                )
                                Text(
                                    text = "+${MoneyFormatters.formatShortMoney(preset.amount, state.cycle.currencySymbol)}",
                                    style = KiponMonoStyles.caption,
                                    color = palette.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Safe-to-Spend Vault Hero Card (240dp Canvas Dial)
        item(key = "safe_vault_dial") {
            SafeToSpendVaultCard(
                breakdown = state.breakdown,
                currencySymbol = state.cycle.currencySymbol,
                strategyName = state.cycle.strategyId.displayName,
                cycleDays = state.cycle.cycleDays,
                currentDayIndex = state.cycle.currentDayIndex,
                fixedBills = state.cycle.fixedBills,
                savingsTarget = state.cycle.savingsTarget,
                hideBalances = state.hideBalances,
                onLogSpendClick = onLogSpendClick
            )
        }

        // 4. 2-Column Compact Metrics Row (Daily Burn Rate & Friends Owe You)
        item(key = "metrics_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Daily burn rate
                KiponMetricCard(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily burn rate",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.primarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${MoneyFormatters.formatMoney(state.dailyBurnRate, state.cycle.currencySymbol)}/d",
                        style = KiponMonoStyles.metricMedium.copy(fontSize = 16.sp),
                        color = palette.heading,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    val surplus = state.projectedCycleFinish >= 0.0
                    val forecastColor = if (surplus) {
                        if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
                    } else {
                        if (palette.isDark) CategoryVisuals.roseStatus else CategoryVisuals.roseStatusLight
                    }
                    Text(
                        text = if (surplus) {
                            "+${MoneyFormatters.formatShortMoney(state.projectedCycleFinish, state.cycle.currencySymbol)} projected"
                        } else {
                            "-${MoneyFormatters.formatShortMoney(abs(state.projectedCycleFinish), state.cycle.currencySymbol)} shortfall"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = forecastColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Friends owe you (clickable -> Splits)
                KiponMetricCard(
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSplitsClick
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Friends owe you",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0EA5E9).copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = "Open Splits",
                                tint = Color(0xFF0EA5E9),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = MoneyFormatters.formatMoney(state.pendingSplitTotal, state.cycle.currencySymbol),
                        style = KiponMonoStyles.metricMedium.copy(fontSize = 16.sp),
                        color = palette.heading,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (state.pendingParticipantsCount == 0) {
                                "All settled"
                            } else {
                                "${state.pendingParticipantsCount} unpaid"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = palette.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Rounded.ArrowOutward,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        // 5. 7-Day Spending Rhythm Card
        item(key = "spending_rhythm") {
            SpendingRhythmCard(
                expenses = state.expenses,
                dailyTarget = state.breakdown.dailyTarget,
                currencySymbol = state.cycle.currencySymbol,
                liveDate = state.liveDate
            )
        }

        // 6. Recent Activity Card
        item(key = "recent_activity") {
            KiponGlassPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.heading
                        )
                        Text(
                            text = "Latest recorded cycle expenses",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }
                    Text(
                        text = "Full Ledger (${state.expenses.size})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button, onClick = onOpenActivityClick)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Category filter chip row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipPill(
                        label = "All",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    ExpenseCategory.entries.forEach { cat ->
                        FilterChipPill(
                            label = cat.label,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = palette.divider)

                if (recentExpenses.isEmpty()) {
                    Text(
                        text = "No expenses logged${selectedCategory?.let { " in ${it.label}" } ?: ""} yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp)
                    )
                } else {
                    recentExpenses.forEachIndexed { idx, entry ->
                        if (idx > 0) HorizontalDivider(color = palette.divider)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 60.dp)
                                .clickable(role = Role.Button) { onEditExpense(entry) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CategoryIconBox(category = entry.category, size = 36.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.heading,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${entry.category.label} · ${MoneyFormatters.formatRelativeTime(entry.timestampMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = MoneyFormatters.formatMoney(entry.amount, state.cycle.currencySymbol),
                                style = KiponMonoStyles.bodyAmount,
                                color = palette.heading
                            )
                            IconButton(
                                onClick = { onDeleteExpense(entry.id) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ${entry.title}",
                                    tint = palette.muted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalKiponPalette.current
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(shape)
            .background(if (selected) palette.primary else palette.cardSubtle)
            .border(1.dp, if (selected) palette.primary else palette.border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) palette.primaryText else palette.body
        )
    }
}
