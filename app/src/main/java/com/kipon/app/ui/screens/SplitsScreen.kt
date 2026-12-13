package com.kipon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kipon.app.data.model.SplitBill
import com.kipon.app.ui.KiponUiState
import com.kipon.app.ui.components.KiponGlassPanel
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.ParticipantMonogram
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.CategoryVisuals
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import kotlin.math.roundToInt

@Composable
fun SplitsScreen(
    state: KiponUiState,
    onCreateSplit: (title: String, totalAmount: Double, friendNames: List<String>, includeMe: Boolean) -> Unit,
    onToggleParticipant: (splitId: String, participantId: String) -> Unit,
    onDeleteSplit: (splitId: String) -> Unit,
    onCopySummaryToast: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    val clipboard = LocalClipboardManager.current

    var showForm by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var totalAmount by remember { mutableStateOf("") }
    var namesInput by remember { mutableStateOf("Mark Kevin, Christopher, Steven") }
    var includeMe by remember { mutableStateOf(true) }
    var formError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = palette.border,
        focusedContainerColor = palette.inputBg,
        unfocusedContainerColor = palette.inputBg,
        focusedTextColor = palette.heading,
        unfocusedTextColor = palette.heading
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Summary Card
        item(key = "splits_header") {
            KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Group Splits & IOUs", style = MaterialTheme.typography.headlineSmall, color = palette.heading)
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pending back to you: ", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                            Text(
                                text = MoneyFormatters.formatMoney(state.pendingSplitTotal, state.cycle.currencySymbol),
                                style = KiponMonoStyles.bodyAmount,
                                color = palette.primary
                            )
                        }
                    }

                    SeasonalPrimaryButton(
                        onClick = { showForm = !showForm },
                        minHeight = 44.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (showForm) Icons.Rounded.Close else Icons.Rounded.Add,
                            contentDescription = null,
                            tint = palette.primaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (showForm) "Close" else "New Split",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.primaryText
                        )
                    }
                }
            }
        }

        // Expandable Create Split Form
        if (showForm) {
            item(key = "create_split_form") {
                KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Text("Create Shared Expense", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; formError = null },
                        label = { Text("Bill Title", color = palette.muted) },
                        placeholder = { Text("e.g., Lab Print & Binding or Snacks", color = palette.muted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = totalAmount,
                        onValueChange = { raw ->
                            if (raw.isEmpty() || Regex("""^\d*\.?\d{0,2}$""").matches(raw)) {
                                totalAmount = raw
                                formError = null
                            }
                        },
                        label = { Text("Total Paid (${state.cycle.currencySymbol})", color = palette.muted) },
                        placeholder = { Text("0.00", color = palette.muted) },
                        textStyle = KiponMonoStyles.metricMedium.copy(color = palette.heading),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = namesInput,
                        onValueChange = { namesInput = it; formError = null },
                        label = { Text("Friends / Groupmates (comma-separated)", color = palette.muted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { includeMe = !includeMe },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = includeMe,
                            onCheckedChange = { includeMe = it },
                            colors = CheckboxDefaults.colors(checkedColor = palette.primary)
                        )
                        Text(
                            "Include myself in equal headcount split",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.body
                        )
                    }

                    // Live Per-Person Calculation Preview
                    val numAmt = totalAmount.toDoubleOrNull()
                    val parsedNames = namesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val headCount = if (includeMe) parsedNames.size + 1 else parsedNames.size
                    if (numAmt != null && numAmt > 0.0 && headCount > 0) {
                        val each = ((numAmt / headCount) * 100.0).roundToInt() / 100.0
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.primarySoft)
                                .border(1.dp, palette.primarySoftBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "$headCount people · ${MoneyFormatters.formatMoney(each, state.cycle.currencySymbol)} each",
                                style = KiponMonoStyles.bodyAmount,
                                color = palette.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    formError?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFFF43F5E))
                        Spacer(Modifier.height(8.dp))
                    }

                    SeasonalPrimaryButton(
                        onClick = {
                            val parsed = totalAmount.toDoubleOrNull()
                            val friends = namesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                            when {
                                title.isBlank() -> formError = "Enter a description for this shared expense."
                                parsed == null || parsed <= 0.0 -> formError = "Enter a valid total amount greater than zero."
                                friends.isEmpty() -> formError = "Add at least one classmate or friend separated by commas."
                                else -> {
                                    onCreateSplit(title, parsed, friends, includeMe)
                                    title = ""
                                    totalAmount = ""
                                    showForm = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Create Split", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
                    }
                }
            }
        }

        // Empty State or Split Cards
        if (state.splits.isEmpty()) {
            item(key = "empty_splits") {
                KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Groups, null, tint = palette.primary, modifier = Modifier.size(36.dp))
                        Text("No group splits yet", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                        Text(
                            "Split class prints, rides, or snacks and track who has paid back.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }
                }
            }
        } else {
            items(state.splits, key = { it.id }) { split ->
                SplitBillCard(
                    split = split,
                    currencySymbol = state.cycle.currencySymbol,
                    onToggleParticipant = { partId -> onToggleParticipant(split.id, partId) },
                    onCopySummary = {
                        val unpaid = split.participants.filter { !it.settled }
                        val summary = buildString {
                            appendLine("${split.title} (${MoneyFormatters.formatMoney(split.totalAmount, state.cycle.currencySymbol)})")
                            split.participants.forEach { p ->
                                appendLine("- ${p.name}: ${MoneyFormatters.formatMoney(p.share, state.cycle.currencySymbol)} (${if (p.settled) "Paid" else "Pending"})")
                            }
                            append(
                                if (unpaid.isEmpty()) "All shares settled!"
                                else "Remaining pending: ${MoneyFormatters.formatMoney(unpaid.sumOf { it.share }, state.cycle.currencySymbol)}"
                            )
                        }
                        clipboard.setText(AnnotatedString(summary))
                        onCopySummaryToast("Copied split reminder for \"${split.title}\"")
                    },
                    onDelete = { onDeleteSplit(split.id) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SplitBillCard(
    split: SplitBill,
    currencySymbol: String,
    onToggleParticipant: (String) -> Unit,
    onCopySummary: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalKiponPalette.current
    val pendingCount = split.participants.count { !it.settled }
    val settledCount = split.participants.size - pendingCount
    val progress = if (split.participants.isNotEmpty()) {
        settledCount.toFloat() / split.participants.size.toFloat()
    } else 1f
    val pendingSum = split.participants.filter { !it.settled }.sumOf { it.share }

    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = split.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Total ${MoneyFormatters.formatMoney(split.totalAmount, currencySymbol)} · ${
                        if (pendingCount == 0) "All settled"
                        else "${MoneyFormatters.formatMoney(pendingSum, currencySymbol)} pending"
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (pendingCount == 0) {
                        if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
                    } else palette.primary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCopySummary, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.ContentCopy, "Copy reminder", tint = palette.muted, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, "Delete split", tint = palette.muted, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Settlement Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0x1A0F172A))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(palette.ribbonColors))
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = palette.divider)

        // Participants List
        split.participants.forEachIndexed { idx, person ->
            if (idx > 0) HorizontalDivider(color = palette.divider)
            val paidColor = if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
            val owedColor = if (palette.isDark) CategoryVisuals.amberStatus else CategoryVisuals.amberStatusLight
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clickable(role = Role.Button) { onToggleParticipant(person.id) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ParticipantMonogram(name = person.name)
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = person.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.heading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (person.settled) {
                            Icon(Icons.Rounded.Check, null, tint = paidColor, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text(
                        text = if (person.settled) "Settled · tap to undo" else "Pending · tap to mark paid",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                }

                Text(
                    text = MoneyFormatters.formatMoney(person.share, currencySymbol),
                    style = KiponMonoStyles.bodyAmount,
                    color = palette.heading
                )

                val badgeColor = if (person.settled) paidColor else owedColor
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (person.settled) "Paid" else "Owed",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }
        }
    }
}
