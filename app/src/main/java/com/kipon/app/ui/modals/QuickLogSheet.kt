package com.kipon.app.ui.modals

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.kipon.app.data.model.ExpenseCategory
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.data.model.QuickPreset
import com.kipon.app.data.model.ReceiptScanRecord
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.CategoryVisuals
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogSheet(
    currencySymbol: String,
    presets: List<QuickPreset>,
    editingEntry: ExpenseEntry?,
    isScanningReceipt: Boolean,
    onScanImage: (Uri, (ReceiptScanRecord) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, category: ExpenseCategory, note: String?, existingId: String?) -> Unit
) {
    val palette = LocalKiponPalette.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(editingEntry) { mutableStateOf(editingEntry?.title ?: "") }
    var amount by remember(editingEntry) {
        mutableStateOf(editingEntry?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
    }
    var category by remember(editingEntry) { mutableStateOf(editingEntry?.category ?: ExpenseCategory.FOOD) }
    var note by remember(editingEntry) { mutableStateOf(editingEntry?.note ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var scanAdviceBanner by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val applyScanResult: (ReceiptScanRecord) -> Unit = { record ->
        title = record.merchantOrTitle
        amount = if (record.amount % 1.0 == 0.0) record.amount.toLong().toString() else record.amount.toString()
        category = record.category
        note = record.note
        scanAdviceBanner = if (record.isDemoMode) {
            "[Demo Mode] ${record.budgetAdvice}"
        } else {
            "[Gemini Vision · ${record.confidence}] ${record.budgetAdvice}"
        }
        error = null
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onScanImage(uri, applyScanResult)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onScanImage(uri, applyScanResult)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardEnd,
        contentColor = palette.heading,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (editingEntry != null) "Edit Expense" else "Log Everyday Spend",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.heading
                    )
                    Text(
                        text = "Updates your remaining Safe-to-Spend limit right away",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.muted)
                }
            }

            // AI Receipt / Meal Scanner Strip (Track B Multimodal Vision)
            if (editingEntry == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.primarySoft)
                        .border(1.dp, palette.primarySoftBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.DocumentScanner,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Scan receipt or meal",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.heading
                        )
                    }
                    if (isScanningReceipt) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = palette.primary
                            )
                            Text(
                                text = "Reading photo…",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.body
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.cardStart)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Button) {
                                        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
                                        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file
                                        )
                                        pendingCameraUri = uri
                                        cameraLauncher.launch(uri)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.PhotoCamera, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Camera", style = MaterialTheme.typography.labelMedium, color = palette.heading)
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.cardStart)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Button) {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Gallery", style = MaterialTheme.typography.labelMedium, color = palette.heading)
                            }
                        }
                    }
                    scanAdviceBanner?.let { advice ->
                        Text(
                            text = advice,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.body
                        )
                    }
                }
            }

            // Quick Presets Row
            if (editingEntry == null && presets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Quick presets", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { preset ->
                            val token = CategoryVisuals.forCategory(preset.category)
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.cardSubtle)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Button) {
                                        title = preset.label
                                        amount = if (preset.amount % 1.0 == 0.0) preset.amount.toLong().toString() else preset.amount.toString()
                                        category = preset.category
                                        error = null
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(token.icon, null, tint = token.color, modifier = Modifier.size(15.dp))
                                Text(preset.label, style = MaterialTheme.typography.labelMedium, color = palette.heading)
                                Text(
                                    MoneyFormatters.formatShortMoney(preset.amount, currencySymbol),
                                    style = KiponMonoStyles.caption,
                                    color = palette.primary
                                )
                            }
                        }
                    }
                }
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.primary,
                unfocusedBorderColor = palette.border,
                focusedContainerColor = palette.inputBg,
                unfocusedContainerColor = palette.inputBg,
                focusedTextColor = palette.heading,
                unfocusedTextColor = palette.heading,
                cursorColor = palette.primary
            )

            // Amount Field
            OutlinedTextField(
                value = amount,
                onValueChange = { raw ->
                    if (raw.isEmpty() || Regex("""^\d*\.?\d{0,2}$""").matches(raw)) {
                        amount = raw
                        error = null
                    }
                },
                label = { Text("Amount ($currencySymbol)", color = palette.muted) },
                prefix = { Text("$currencySymbol ", style = KiponMonoStyles.metricMedium, color = palette.muted) },
                placeholder = { Text("0.00", style = KiponMonoStyles.metricMedium, color = palette.muted.copy(alpha = 0.5f)) },
                textStyle = KiponMonoStyles.metricLarge.copy(color = palette.heading),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            // Description Field
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    error = null
                },
                label = { Text("What was it for?", color = palette.muted) },
                placeholder = { Text("e.g., Jeepney fare, Lunch, Printing", color = palette.muted.copy(alpha = 0.6f)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            // Category Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Category", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExpenseCategory.entries.forEach { cat ->
                        val active = category == cat
                        val token = CategoryVisuals.forCategory(cat)
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) palette.primary else palette.inputBg)
                                .border(
                                    1.dp,
                                    if (active) palette.primary else palette.border,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable(role = Role.Button) { category = cat }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = token.icon,
                                contentDescription = null,
                                tint = if (active) palette.primaryText else token.color,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.primaryText else palette.body
                            )
                        }
                    }
                }
            }

            // Optional Note
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)", color = palette.muted) },
                placeholder = { Text("e.g., Shared ride or lab handouts", color = palette.muted.copy(alpha = 0.6f)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            error?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFFF43F5E))
            }

            // Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardSubtle)
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge, color = palette.body)
                }

                SeasonalPrimaryButton(
                    onClick = {
                        val parsed = amount.toDoubleOrNull()
                        when {
                            title.isBlank() -> error = "Enter a short description for this expense."
                            parsed == null || parsed <= 0.0 -> error = "Enter a valid amount greater than zero."
                            else -> {
                                onSave(title.trim(), parsed, category, note.trim().takeIf { it.isNotEmpty() }, editingEntry?.id)
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier.weight(1.4f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = if (editingEntry != null) "Save Changes" else "Save Expense",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryText
                    )
                }
            }
        }
    }
}
