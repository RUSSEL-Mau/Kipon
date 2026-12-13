package com.kipon.app.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kipon.app.data.model.ExpenseCategory
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.ui.KiponUiState
import com.kipon.app.ui.components.CategoryIconBox
import com.kipon.app.ui.components.KiponGlassPanel
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette

@Composable
fun ActivityScreen(
    state: KiponUiState,
    onEditExpense: (ExpenseEntry) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onOpenNewLog: () -> Unit,
    onBuildCsv: (List<ExpenseEntry>) -> String
) {
    val palette = LocalKiponPalette.current
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var sortByHighest by remember { mutableStateOf(false) }

    val filtered = remember(state.expenses, searchQuery, selectedCategory, sortByHighest) {
        val q = searchQuery.trim().lowercase()
        state.expenses
            .filter { item ->
                (selectedCategory == null || item.category == selectedCategory) &&
                    (q.isEmpty() ||
                        item.title.lowercase().contains(q) ||
                        item.category.label.lowercase().contains(q) ||
                        (item.note?.lowercase()?.contains(q) == true))
            }
            .let { list ->
                if (sortByHighest) list.sortedByDescending { it.amount }
                else list.sortedByDescending { it.timestampMillis }
            }
    }

    val filteredTotal = remember(filtered) { filtered.sumOf { it.amount } }
    val averageSpend = if (filtered.isNotEmpty()) filteredTotal / filtered.size else 0.0
    val largestSpend = filtered.maxOfOrNull { it.amount } ?: 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "ledger_controls") {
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
                            text = "Spending Ledger",
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.heading
                        )
                        Text(
                            text = "${filtered.size} ${if (filtered.size == 1) "entry" else "entries"} · ${MoneyFormatters.formatMoney(filteredTotal, state.cycle.currencySymbol)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.cardSubtle)
                                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                .clickable(enabled = filtered.isNotEmpty(), role = Role.Button) {
                                    val csv = onBuildCsv(filtered)
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_SUBJECT, "Kipon Expense Ledger CSV")
                                        putExtra(Intent.EXTRA_TEXT, csv)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Export Kipon Ledger CSV"))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.IosShare, "Export CSV", tint = palette.primary, modifier = Modifier.size(18.dp))
                        }

                        SeasonalPrimaryButton(
                            onClick = onOpenNewLog,
                            minHeight = 44.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = palette.primaryText, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Log", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = palette.divider)
                Spacer(Modifier.height(12.dp))

                // 3-Column KPI Rail
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Filtered Total", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text(
                            text = MoneyFormatters.formatMoney(filteredTotal, state.cycle.currencySymbol),
                            style = KiponMonoStyles.metricMedium,
                            color = palette.heading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Average", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text(
                            text = MoneyFormatters.formatMoney(averageSpend, state.cycle.currencySymbol),
                            style = KiponMonoStyles.metricMedium,
                            color = palette.heading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Largest", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text(
                            text = MoneyFormatters.formatMoney(largestSpend, state.cycle.currencySymbol),
                            style = KiponMonoStyles.metricMedium,
                            color = palette.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = palette.divider)
                Spacer(Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search fare, lunch, printing, notes...", color = palette.muted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = palette.muted, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, "Clear search", tint = palette.muted, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.primary,
                        unfocusedBorderColor = palette.border,
                        focusedContainerColor = palette.inputBg,
                        unfocusedContainerColor = palette.inputBg,
                        focusedTextColor = palette.heading,
                        unfocusedTextColor = palette.heading
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                // Sort Segmented Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.inputBg)
                        .border(1.dp, palette.borderSoft, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SortTabButton(
                        label = "Newest",
                        active = !sortByHighest,
                        onClick = { sortByHighest = false },
                        modifier = Modifier.weight(1f)
                    )
                    SortTabButton(
                        label = "Highest Amount",
                        active = sortByHighest,
                        onClick = { sortByHighest = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipPill("All", selectedCategory == null) { selectedCategory = null }
                    ExpenseCategory.entries.forEach { cat ->
                        FilterChipPill(cat.label, selectedCategory == cat) { selectedCategory = cat }
                    }
                }
            }
        }

        // Transactions List (true lazy itemsIndexed recycling for instant tab switching)
        if (filtered.isEmpty()) {
            item(key = "ledger_empty") {
                KiponGlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No matching expenses", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                        Text(
                            "Clear your filters or tap Log Spend to record a new entry.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                        Spacer(Modifier.height(4.dp))
                        SeasonalPrimaryButton(onClick = onOpenNewLog) {
                            Text("Log Spend", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
                        }
                    }
                }
            }
        } else {
            itemsIndexed(filtered, key = { _, e -> e.id }) { idx, entry ->
                val isFirst = idx == 0
                val isLast = idx == filtered.lastIndex
                val rowShape = RoundedCornerShape(
                    topStart = if (isFirst) 24.dp else 14.dp,
                    topEnd = if (isFirst) 24.dp else 14.dp,
                    bottomStart = if (isLast) 24.dp else 14.dp,
                    bottomEnd = if (isLast) 24.dp else 14.dp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 64.dp)
                        .clip(rowShape)
                        .background(palette.cardStart)
                        .border(0.8.dp, palette.borderSoft, rowShape)
                        .clickable(role = Role.Button) { onEditExpense(entry) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryIconBox(category = entry.category, size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.heading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(entry.category.label)
                                append(" · ")
                                append(MoneyFormatters.formatRelativeTime(entry.timestampMillis))
                                if (!entry.note.isNullOrBlank()) {
                                    append(" · ")
                                    append(entry.note)
                                }
                            },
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
                        modifier = Modifier.size(44.dp)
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

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SortTabButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) palette.primary else palette.inputBg)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) palette.primaryText else palette.muted
        )
    }
}
