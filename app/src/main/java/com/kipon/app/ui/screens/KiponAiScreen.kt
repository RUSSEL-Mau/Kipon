package com.kipon.app.ui.screens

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.kipon.app.data.model.ChatMessage
import com.kipon.app.data.model.ReceiptScanRecord
import com.kipon.app.data.model.SmartCycleBrief
import com.kipon.app.ui.KiponUiState
import com.kipon.app.ui.components.CategoryIconBox
import com.kipon.app.ui.components.KiponGlassPanel
import com.kipon.app.ui.components.KiponLogoMark
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.CategoryVisuals
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import java.io.File

private enum class AiSubTab(val label: String) {
    CHAT("Chat"),
    SCAN("Scan"),
    BRIEF("Brief")
}

@Composable
fun KiponAiScreen(
    state: KiponUiState,
    isChatLoading: Boolean,
    isScanningReceipt: Boolean,
    lastScanPreview: ReceiptScanRecord?,
    smartBrief: SmartCycleBrief?,
    isBriefLoading: Boolean,
    onSendQuestion: (String, String?) -> Unit,
    onResetChat: () -> Unit,
    onScanReceipt: (Uri) -> Unit,
    onLogScannedRecord: (ReceiptScanRecord) -> Unit,
    onGenerateBrief: () -> Unit,
    onOpenAiSettings: () -> Unit
) {
    val palette = LocalKiponPalette.current
    var activeTab by remember { mutableStateOf(AiSubTab.CHAT) }

    val liveColor = if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
    val demoColor = if (palette.isDark) CategoryVisuals.amberStatus else CategoryVisuals.amberStatusLight
    val statusColor = if (state.isLiveAiActive) liveColor else demoColor

    Column(modifier = Modifier.fillMaxSize()) {
        // Single sleek compact bar: Segmented mode switcher + unobtrusive Live/Offline dot pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.cardSubtle)
                    .border(0.8.dp, palette.borderSoft, CircleShape)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                AiSubTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(CircleShape)
                            .background(if (selected) palette.primary else Color.Transparent)
                            .clickable(role = Role.Button) { activeTab = tab }
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.primaryText else palette.muted
                        )
                    }
                }
            }

            // Compact Live / Offline status pill (tap to open API settings)
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.12f))
                    .border(0.8.dp, statusColor.copy(alpha = 0.30f), CircleShape)
                    .clickable(role = Role.Button, onClick = onOpenAiSettings)
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Text(
                    text = if (state.isLiveAiActive) "Live" else "Demo",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }

        when (activeTab) {
            AiSubTab.CHAT -> CopilotChatSection(
                state = state,
                isLoading = isChatLoading,
                onSendQuestion = onSendQuestion,
                onResetChat = onResetChat,
                modifier = Modifier.weight(1f)
            )

            AiSubTab.SCAN -> ReceiptScannerSection(
                state = state,
                isScanning = isScanningReceipt,
                lastScanPreview = lastScanPreview,
                onScanReceipt = onScanReceipt,
                onLogScannedRecord = onLogScannedRecord,
                modifier = Modifier.weight(1f)
            )

            AiSubTab.BRIEF -> SmartBriefSection(
                brief = smartBrief,
                isLoading = isBriefLoading,
                onGenerateBrief = onGenerateBrief,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CopilotChatSection(
    state: KiponUiState,
    isLoading: Boolean,
    onSendQuestion: (String, String?) -> Unit,
    onResetChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val sym = state.cycle.currencySymbol
    val starterPrompts = remember(sym) {
        listOf(
            "Can I afford a ${sym}150 treat today?",
            "Check my weekly pace",
            "Kaya ba ${sym}120 karong adlawa?",
            "Who still owes me?",
            "Tips para makatipid ng baon"
        )
    }

    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(state.chatMessages.size, isLoading, imeBottom > 0) {
        val target = state.chatMessages.size + if (isLoading) 1 else 0
        if (target > 0) {
            listState.animateScrollToItem(target - 1)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Light suggestion pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starterPrompts.forEach { prompt ->
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 34.dp)
                        .clip(CircleShape)
                        .background(palette.cardStart)
                        .border(0.8.dp, palette.borderSoft, CircleShape)
                        .clickable(enabled = !isLoading, role = Role.Button) {
                            onSendQuestion(prompt, null)
                        }
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.body,
                        maxLines = 1
                    )
                }
            }
        }

        // Airy Conversation Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.chatMessages, key = { it.id }) { msg ->
                ChatBubbleItem(
                    message = msg,
                    isLoading = isLoading,
                    onRetry = { q -> onSendQuestion(q, msg.id) }
                )
            }

            if (isLoading) {
                item(key = "typing_indicator") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    ) {
                        KiponLogoMark(modifier = Modifier.size(22.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(palette.cardStart)
                                .border(0.8.dp, palette.borderSoft, RoundedCornerShape(18.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = palette.primary
                            )
                            Text("Thinking…", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                        }
                    }
                }
            }
        }

        // Sleek Pill Input Composer (native flagship messenger feel)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(palette.cardEnd)
                    .border(0.9.dp, palette.border, RoundedCornerShape(26.dp))
                    .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onResetChat,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, "New chat", tint = palette.muted, modifier = Modifier.size(19.dp))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = "Ask anything…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.muted.copy(alpha = 0.7f)
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.heading),
                        cursorBrush = SolidColor(palette.primary),
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val canSend = !isLoading && inputText.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) {
                                Brush.verticalGradient(listOf(palette.primaryStart, palette.primaryEnd))
                            } else {
                                Brush.verticalGradient(listOf(palette.cardSubtle, palette.cardSubtle))
                            }
                        )
                        .clickable(enabled = canSend, role = Role.Button) {
                            val trimmed = inputText.trim()
                            if (trimmed.isNotEmpty()) {
                                inputText = ""
                                onSendQuestion(trimmed, null)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (canSend) palette.primaryText else palette.muted.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    isLoading: Boolean,
    onRetry: (String) -> Unit
) {
    val palette = LocalKiponPalette.current

    if (message.isUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                    .background(Brush.verticalGradient(listOf(palette.primaryStart, palette.primaryEnd)))
                    .padding(horizontal = 15.dp, vertical = 11.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.primaryText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(palette.cardSubtle)
                    .border(0.8.dp, palette.borderSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                KiponLogoMark(modifier = Modifier.size(17.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp, 20.dp, 20.dp, 20.dp))
                    .background(palette.cardStart)
                    .border(0.8.dp, palette.borderSoft, RoundedCornerShape(6.dp, 20.dp, 20.dp, 20.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (message.isDemoModeResponse) {
                    Text(
                        text = "Offline estimate",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (palette.isDark) CategoryVisuals.amberStatus else CategoryVisuals.amberStatusLight
                    )
                }

                FormattedMarkdownText(
                    raw = message.text,
                    textColor = palette.body,
                    boldColor = palette.heading
                )

                if (message.retryQuestion != null) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 34.dp)
                            .clip(CircleShape)
                            .background(palette.primarySoft)
                            .clickable(enabled = !isLoading, role = Role.Button) {
                                onRetry(message.retryQuestion)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, null, tint = palette.primary, modifier = Modifier.size(13.dp))
                        Text("Try live reply", style = MaterialTheme.typography.labelSmall, color = palette.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FormattedMarkdownText(raw: String, textColor: Color, boldColor: Color) {
    val palette = LocalKiponPalette.current
    val lines = remember(raw) { raw.split("\n") }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        lines.forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) {
                Spacer(Modifier.height(4.dp))
            } else if (trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ")) {
                val heading = trimmed.replace(Regex("^#{1,3}\\s+"), "")
                Text(
                    text = buildInlineBoldString(heading, palette.heading, palette.heading),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            } else if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                val body = trimmed.substring(2)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(start = 2.dp)
                ) {
                    Text("•", style = MaterialTheme.typography.bodyMedium, color = palette.primary, fontWeight = FontWeight.Bold)
                    Text(
                        text = buildInlineBoldString(body, textColor, boldColor),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(
                    text = buildInlineBoldString(line, textColor, boldColor),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun buildInlineBoldString(text: String, textColor: Color, boldColor: Color) = buildAnnotatedString {
    val regex = Regex("""\*\*([^*]+)\*\*""")
    var cursor = 0
    for (match in regex.findAll(text)) {
        if (match.range.first > cursor) {
            withStyle(SpanStyle(color = textColor)) {
                append(text.substring(cursor, match.range.first))
            }
        }
        withStyle(SpanStyle(color = boldColor, fontWeight = FontWeight.Bold)) {
            append(match.groupValues[1])
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) {
        withStyle(SpanStyle(color = textColor)) {
            append(text.substring(cursor))
        }
    }
}

@Composable
private fun ReceiptScannerSection(
    state: KiponUiState,
    isScanning: Boolean,
    lastScanPreview: ReceiptScanRecord?,
    onScanReceipt: (Uri) -> Unit,
    onLogScannedRecord: (ReceiptScanRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onScanReceipt(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) onScanReceipt(uri)
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "scanner_cta") {
            KiponGlassPanel(modifier = Modifier.fillMaxWidth(), isHero = true) {
                Text("Scan a receipt or meal", style = MaterialTheme.typography.titleLarge, color = palette.heading)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Snap a store receipt, ticket, or canteen meal to auto-fill the price and category.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted
                )
                Spacer(Modifier.height(16.dp))

                if (isScanning) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = palette.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Reading photo…", style = MaterialTheme.typography.bodyMedium, color = palette.heading)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SeasonalPrimaryButton(
                            onClick = {
                                val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
                                val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, null, tint = palette.primaryText, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Camera", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.cardSubtle)
                                .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button) {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, null, tint = palette.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Gallery", style = MaterialTheme.typography.labelLarge, color = palette.heading)
                        }
                    }
                }
            }
        }

        if (lastScanPreview != null) {
            item(key = "last_scan_card") {
                KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Extracted Details", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                        Text(
                            text = if (lastScanPreview.isDemoMode) "Demo" else lastScanPreview.confidence,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primary
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    if (!lastScanPreview.imageUri.isNullOrBlank()) {
                        AsyncImage(
                            model = lastScanPreview.imageUri,
                            contentDescription = "Receipt preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryIconBox(category = lastScanPreview.category, size = 40.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lastScanPreview.merchantOrTitle, style = MaterialTheme.typography.titleSmall, color = palette.heading)
                            if (lastScanPreview.note.isNotBlank()) {
                                Text(lastScanPreview.note, style = MaterialTheme.typography.bodySmall, color = palette.muted)
                            }
                        }
                        Text(
                            text = MoneyFormatters.formatMoney(lastScanPreview.amount, state.cycle.currencySymbol),
                            style = KiponMonoStyles.metricMedium,
                            color = palette.primary
                        )
                    }

                    if (lastScanPreview.budgetAdvice.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(lastScanPreview.budgetAdvice, style = MaterialTheme.typography.bodySmall, color = palette.body)
                    }

                    Spacer(Modifier.height(14.dp))
                    SeasonalPrimaryButton(
                        onClick = { onLogScannedRecord(lastScanPreview) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = palette.primaryText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add to Expenses", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
                    }
                }
            }
        }

        if (state.receiptScans.isNotEmpty()) {
            item(key = "scan_history_header") {
                KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Text("Recent Scans", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = palette.divider)
                    state.receiptScans.take(6).forEachIndexed { idx, rec ->
                        if (idx > 0) HorizontalDivider(color = palette.divider)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CategoryIconBox(category = rec.category, size = 36.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.merchantOrTitle, style = MaterialTheme.typography.titleSmall, color = palette.heading, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${rec.category.label} · ${MoneyFormatters.formatRelativeTime(rec.timestampMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                            Text(
                                text = MoneyFormatters.formatMoney(rec.amount, state.cycle.currencySymbol),
                                style = KiponMonoStyles.bodyAmount,
                                color = palette.heading
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SmartBriefSection(
    brief: SmartCycleBrief?,
    isLoading: Boolean,
    onGenerateBrief: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "brief_trigger") {
            KiponGlassPanel(modifier = Modifier.fillMaxWidth(), isHero = true) {
                Text("Weekly Money Brief", style = MaterialTheme.typography.titleLarge, color = palette.heading)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "A quick read on your current spending pace, risk level, and easy ways to stretch your allowance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted
                )
                Spacer(Modifier.height(16.dp))
                SeasonalPrimaryButton(
                    onClick = onGenerateBrief,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.primaryText)
                        Spacer(Modifier.width(8.dp))
                        Text("Checking your numbers…", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
                    } else {
                        Icon(Icons.Rounded.DocumentScanner, null, tint = palette.primaryText, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = if (brief == null) "Generate Brief" else "Refresh Brief",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.primaryText
                        )
                    }
                }
            }
        }

        if (brief != null) {
            item(key = "brief_cards") {
                KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = brief.headline,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.heading,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        val riskColor = when (brief.riskLevel.lowercase()) {
                            "high" -> CategoryVisuals.roseStatus
                            "moderate" -> CategoryVisuals.amberStatus
                            else -> CategoryVisuals.mintStatus
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(riskColor.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${brief.riskLevel} Risk",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = riskColor
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = palette.divider)
                    Spacer(Modifier.height(14.dp))

                    Text("Today's Focus", style = MaterialTheme.typography.labelMedium, color = palette.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    Text(brief.dailyTip, style = MaterialTheme.typography.bodyMedium, color = palette.body)

                    Spacer(Modifier.height(14.dp))
                    Text("Where to Save", style = MaterialTheme.typography.labelMedium, color = palette.secondary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    Text(brief.savingsOpportunity, style = MaterialTheme.typography.bodyMedium, color = palette.body)

                    if (brief.actionSteps.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = palette.divider)
                        Spacer(Modifier.height(12.dp))
                        Text("Next Steps", style = MaterialTheme.typography.labelMedium, color = palette.heading, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        brief.actionSteps.forEach { step ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircleOutline, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                                Text(step, style = MaterialTheme.typography.bodySmall, color = palette.body)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
