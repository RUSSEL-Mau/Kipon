package com.kipon.app.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kipon.app.data.engine.BudgetEngine
import com.kipon.app.data.engine.SeasonEngine
import com.kipon.app.data.model.BudgetCycle
import com.kipon.app.data.model.BudgetStrategyId
import com.kipon.app.data.model.ExpenseCategory
import com.kipon.app.data.model.NotificationChannelId
import com.kipon.app.data.model.ObserverId
import com.kipon.app.data.model.SeedData
import com.kipon.app.data.model.UserAccount
import com.kipon.app.ui.KiponUiState
import com.kipon.app.ui.components.CategoryIconBox
import com.kipon.app.ui.components.KiponGlassPanel
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.CategoryVisuals
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import kotlin.math.max
import kotlin.math.min

enum class SettingsTab(val label: String) {
    PROFILE("Profile"),
    BUDGET("Budget"),
    PRESETS("Presets"),
    ACCOUNT_AI("App & AI")
}

@Composable
fun SettingsScreen(
    state: KiponUiState,
    initialTab: SettingsTab = SettingsTab.PROFILE,
    connectionStatus: String?,
    isTestingConnection: Boolean,
    onUpdateCycle: (BudgetCycle) -> Unit,
    onAddPreset: (String, Double, ExpenseCategory) -> Unit,
    onDeletePreset: (String) -> Unit,
    onResetDemoData: () -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetHideBalances: (Boolean) -> Unit,
    onOpenLocationPicker: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onSetForceDemoMode: (Boolean) -> Unit,
    onTestGeminiConnection: (String) -> Unit,
    onOpenAccountAuth: () -> Unit,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String, String, Uri?, (Result<UserAccount>) -> Unit) -> Unit,
    onChangePassword: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onUpdateSecurityQuestion: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onToggleSpotVerified: (String) -> Unit,
    onDeleteSpot: (String) -> Unit,
    onExportCsv: () -> String,
    onClearChat: () -> Unit
) {
    val palette = LocalKiponPalette.current
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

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
        // Segmented Settings Tab Bar
        item(key = "settings_segmented_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardStart)
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SettingsTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val icon = when (tab) {
                        SettingsTab.PROFILE -> Icons.Rounded.Person
                        SettingsTab.BUDGET -> Icons.Rounded.Tune
                        SettingsTab.PRESETS -> Icons.Rounded.NotificationsActive
                        SettingsTab.ACCOUNT_AI -> Icons.Rounded.VerifiedUser
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) palette.primary else Color.Transparent)
                            .clickable(role = Role.Button) { activeTab = tab }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) palette.primaryText else palette.muted,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.primaryText else palette.body,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (activeTab) {
            SettingsTab.PROFILE -> {
                item(key = "profile_settings_section") {
                    ProfileHeroAndEditorSection(
                        state = state,
                        fieldColors = fieldColors,
                        onOpenAccountAuth = onOpenAccountAuth,
                        onLogout = onLogout,
                        onUpdateProfile = onUpdateProfile,
                        onChangePassword = onChangePassword,
                        onUpdateSecurityQuestion = onUpdateSecurityQuestion,
                        onToggleSpotVerified = onToggleSpotVerified,
                        onDeleteSpot = onDeleteSpot
                    )
                }
            }

            SettingsTab.BUDGET -> {
                item(key = "cycle_math_card") {
                    AllowanceCycleCard(
                        state = state,
                        fieldColors = fieldColors,
                        onUpdateCycle = onUpdateCycle,
                        onResetDemoData = onResetDemoData
                    )
                }

                item(key = "strategy_selector_card") {
                    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Daily Limit Strategy", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                        Text(
                            "Compare live safe-to-spend calculations before switching modes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                        Spacer(Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BudgetStrategyId.entries.forEach { strat ->
                                val preview = remember(state.cycle, state.expenses, strat) {
                                    BudgetEngine.compute(state.cycle, state.expenses, strat)
                                }
                                val active = state.cycle.strategyId == strat
                                val cardShape = RoundedCornerShape(16.dp)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(cardShape)
                                        .background(if (active) palette.primarySoft else palette.cardSubtle)
                                        .border(1.dp, if (active) palette.primary else palette.border, cardShape)
                                        .clickable(role = Role.Button) {
                                            onUpdateCycle(state.cycle.copy(strategyId = strat))
                                        }
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strat.displayName, style = MaterialTheme.typography.titleSmall, color = palette.heading)
                                        if (active) {
                                            Text("Active", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.primary)
                                        }
                                    }
                                    Text(strat.tagline, style = MaterialTheme.typography.bodySmall, color = palette.muted)
                                    HorizontalDivider(color = palette.divider)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Safe today", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                                        Text(
                                            text = MoneyFormatters.formatMoney(preview.safeToSpendToday, state.cycle.currencySymbol),
                                            style = KiponMonoStyles.bodyAmount,
                                            color = palette.heading
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SettingsTab.PRESETS -> {
                item(key = "presets_manager") {
                    PresetsManagerCard(
                        state = state,
                        fieldColors = fieldColors,
                        onAddPreset = onAddPreset,
                        onDeletePreset = onDeletePreset
                    )
                }

                item(key = "alerts_observers") {
                    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Spending Reminders & Alerts", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                        Text(
                            "Choose your alert channel and which budget monitors stay active.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NotificationChannelId.entries.forEach { ch ->
                                val active = state.cycle.notificationChannel == ch
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) palette.primary else palette.inputBg)
                                        .border(1.dp, if (active) palette.primary else palette.border, RoundedCornerShape(12.dp))
                                        .clickable(role = Role.Button) {
                                            onUpdateCycle(state.cycle.copy(notificationChannel = ch))
                                        }
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) palette.primaryText else palette.body,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = palette.divider)

                        ObserverId.entries.forEachIndexed { idx, obs ->
                            if (idx > 0) HorizontalDivider(color = palette.divider)
                            val subscribed = obs in state.cycle.subscribedObservers
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .clickable(role = Role.Button) {
                                        val next = if (subscribed) {
                                            state.cycle.subscribedObservers - obs
                                        } else {
                                            state.cycle.subscribedObservers + obs
                                        }
                                        onUpdateCycle(state.cycle.copy(subscribedObservers = next))
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(obs.displayName, style = MaterialTheme.typography.titleSmall, color = palette.heading)
                                    Text(obs.description, style = MaterialTheme.typography.bodySmall, color = palette.muted)
                                }
                                val pillColor = if (subscribed) {
                                    if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
                                } else palette.muted
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(pillColor.copy(alpha = 0.14f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (subscribed) "Active" else "Muted",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = pillColor
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "observer_alert_log") {
                    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Recent Observer Alerts", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                        Spacer(Modifier.height(8.dp))
                        if (state.alerts.isEmpty()) {
                            Text(
                                "Alerts will appear here as you log expenses or settle splits.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted
                            )
                        } else {
                            state.alerts.take(6).forEachIndexed { idx, log ->
                                if (idx > 0) HorizontalDivider(color = palette.divider)
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(log.message, style = MaterialTheme.typography.bodySmall, color = palette.heading)
                                    Text(
                                        "${log.observerName} · ${log.channelName} · ${MoneyFormatters.formatRelativeTime(log.timestampMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.muted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SettingsTab.ACCOUNT_AI -> {
                // Admin-only Gemini AI Setup (Built-in key is NEVER shown or revealable to users)
                if (state.currentUser?.isAdmin == true) {
                    item(key = "gemini_security_card") {
                        GeminiSecurityCard(
                            state = state,
                            fieldColors = fieldColors,
                            connectionStatus = connectionStatus,
                            isTestingConnection = isTestingConnection,
                            onSaveApiKey = onSaveApiKey,
                            onSetForceDemoMode = onSetForceDemoMode,
                            onTestGeminiConnection = onTestGeminiConnection
                        )
                    }
                }

                // Reduced Motion, Privacy Mode, Data Export, Clear Chat & About Kipon
                item(key = "app_preferences_data_cards") {
                    AppPreferencesAndDataCards(
                        state = state,
                        onSetReducedMotion = onSetReducedMotion,
                        onSetHideBalances = onSetHideBalances,
                        onExportCsv = onExportCsv,
                        onClearChat = onClearChat,
                        onResetDemoData = onResetDemoData
                    )
                }

                // Appearance Mode Card (Light / Dark)
                item(key = "appearance_mode_card") {
                    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Appearance Mode", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                        Text(
                            "Switch between Light and Dark mode while keeping your automatic seasonal atmosphere.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ThemeChoiceCard(
                                label = "Light Mode",
                                sub = "Daylight crisp",
                                icon = Icons.Rounded.LightMode,
                                selected = !state.isDark,
                                onClick = { onSetDarkMode(false) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeChoiceCard(
                                label = "Dark Mode",
                                sub = "Twilight depth",
                                icon = Icons.Rounded.DarkMode,
                                selected = state.isDark,
                                onClick = { onSetDarkMode(true) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Location & Automatic Season Card (NO manual season switcher!)
                item(key = "location_season_card") {
                    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.primarySoft)
                                    .border(1.dp, palette.primarySoftBorder, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Public, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text("Location & Automatic Season", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                                Text(state.seasonId.displayName, style = MaterialTheme.typography.labelSmall, color = palette.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Active location: ${state.location.formatFull()} (${SeasonEngine.regionNote(state.seasonId, state.location.latitude)}). Seasons are automatically derived from your calendar date and city latitude.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.body
                        )
                        Spacer(Modifier.height(12.dp))
                        SeasonalPrimaryButton(
                            onClick = onOpenLocationPicker,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Explore, null, tint = palette.primaryText, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Change Location", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AllowanceCycleCard(
    state: KiponUiState,
    fieldColors: androidx.compose.material3.TextFieldColors,
    onUpdateCycle: (BudgetCycle) -> Unit,
    onResetDemoData: () -> Unit
) {
    val palette = LocalKiponPalette.current
    var allowanceDraft by remember(state.cycle.totalAllowance) { mutableStateOf(state.cycle.totalAllowance.toLong().toString()) }
    var billsDraft by remember(state.cycle.fixedBills) { mutableStateOf(state.cycle.fixedBills.toLong().toString()) }
    var savingsDraft by remember(state.cycle.savingsTarget) { mutableStateOf(state.cycle.savingsTarget.toLong().toString()) }
    var dayDraft by remember(state.cycle.currentDayIndex) { mutableStateOf(state.cycle.currentDayIndex.toString()) }
    var totalDaysDraft by remember(state.cycle.cycleDays) { mutableStateOf(state.cycle.cycleDays.toString()) }

    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Allowance & Cycle Math", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                Text("Protect bills & savings first.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
            }
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.cardSubtle)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onResetDemoData)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Refresh, null, tint = palette.muted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Reset Demo", style = MaterialTheme.typography.labelSmall, color = palette.heading)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Currency Selector Chips
        Text("Currency", style = MaterialTheme.typography.labelMedium, color = palette.muted)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SeedData.SUPPORTED_CURRENCIES.forEach { curr ->
                val active = state.cycle.currencySymbol == curr.symbol
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) palette.primary else palette.inputBg)
                        .border(1.dp, if (active) palette.primary else palette.border, RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button) {
                            onUpdateCycle(state.cycle.copy(currencySymbol = curr.symbol))
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${curr.code} (${curr.symbol.trim()})",
                        style = KiponMonoStyles.caption,
                        color = if (active) palette.primaryText else palette.body
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = allowanceDraft,
            onValueChange = { raw ->
                if (raw.isEmpty() || Regex("""^\d*\.?\d*$""").matches(raw)) {
                    allowanceDraft = raw
                    raw.toDoubleOrNull()?.let { onUpdateCycle(state.cycle.copy(totalAllowance = max(0.0, it))) }
                }
            },
            label = { Text("Starting Allowance (${state.cycle.currencySymbol})", color = palette.muted) },
            textStyle = KiponMonoStyles.metricMedium.copy(color = palette.heading),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = billsDraft,
                onValueChange = { raw ->
                    if (raw.isEmpty() || Regex("""^\d*\.?\d*$""").matches(raw)) {
                        billsDraft = raw
                        raw.toDoubleOrNull()?.let { onUpdateCycle(state.cycle.copy(fixedBills = max(0.0, it))) }
                    }
                },
                label = { Text("Bills Set Aside", color = palette.muted) },
                textStyle = KiponMonoStyles.bodyAmount.copy(color = palette.heading),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = savingsDraft,
                onValueChange = { raw ->
                    if (raw.isEmpty() || Regex("""^\d*\.?\d*$""").matches(raw)) {
                        savingsDraft = raw
                        raw.toDoubleOrNull()?.let { onUpdateCycle(state.cycle.copy(savingsTarget = max(0.0, it))) }
                    }
                },
                label = { Text("Savings Goal", color = palette.muted) },
                textStyle = KiponMonoStyles.bodyAmount.copy(color = palette.heading),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = dayDraft,
                onValueChange = { raw ->
                    if (raw.isEmpty() || Regex("""^\d*$""").matches(raw)) {
                        dayDraft = raw
                        raw.toIntOrNull()?.let { d ->
                            onUpdateCycle(state.cycle.copy(currentDayIndex = min(state.cycle.cycleDays, max(1, d))))
                        }
                    }
                },
                label = { Text("Current Day", color = palette.muted) },
                textStyle = KiponMonoStyles.bodyAmount.copy(color = palette.heading),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = totalDaysDraft,
                onValueChange = { raw ->
                    if (raw.isEmpty() || Regex("""^\d*$""").matches(raw)) {
                        totalDaysDraft = raw
                        raw.toIntOrNull()?.let { total ->
                            val clamped = min(31, max(1, total))
                            onUpdateCycle(
                                state.cycle.copy(
                                    cycleDays = clamped,
                                    currentDayIndex = min(state.cycle.currentDayIndex, clamped)
                                )
                            )
                        }
                    }
                },
                label = { Text("Total Cycle Days", color = palette.muted) },
                textStyle = KiponMonoStyles.bodyAmount.copy(color = palette.heading),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PresetsManagerCard(
    state: KiponUiState,
    fieldColors: androidx.compose.material3.TextFieldColors,
    onAddPreset: (String, Double, ExpenseCategory) -> Unit,
    onDeletePreset: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    var label by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.FOOD) }

    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
        Text("One-Tap Presets", style = MaterialTheme.typography.titleMedium, color = palette.heading)
        Text("Customize shortcuts shown on Home and Quick Log.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                placeholder = { Text("Label (e.g., Tricycle)", color = palette.muted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1.4f)
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { raw ->
                    if (raw.isEmpty() || Regex("""^\d*\.?\d{0,2}$""").matches(raw)) amount = raw
                },
                placeholder = { Text("Amt", color = palette.muted) },
                textStyle = KiponMonoStyles.bodyAmount.copy(color = palette.heading),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(0.8f)
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExpenseCategory.entries.forEach { cat ->
                FilterChipPill(cat.label, category == cat) { category = cat }
            }
        }

        Spacer(Modifier.height(10.dp))

        SeasonalPrimaryButton(
            onClick = {
                val parsed = amount.toDoubleOrNull()
                if (label.isNotBlank() && parsed != null && parsed > 0.0) {
                    onAddPreset(label, parsed, category)
                    label = ""
                    amount = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.Add, null, tint = palette.primaryText, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(5.dp))
            Text("Add Preset", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = palette.divider)

        state.presets.forEachIndexed { idx, preset ->
            if (idx > 0) HorizontalDivider(color = palette.divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryIconBox(category = preset.category, size = 34.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(preset.label, style = MaterialTheme.typography.titleSmall, color = palette.heading)
                    Text(
                        "${preset.category.label} · ${MoneyFormatters.formatShortMoney(preset.amount, state.cycle.currencySymbol)}",
                        style = KiponMonoStyles.caption,
                        color = palette.primary
                    )
                }
                IconButton(onClick = { onDeletePreset(preset.id) }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, "Remove ${preset.label}", tint = palette.muted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun GeminiSecurityCard(
    state: KiponUiState,
    fieldColors: androidx.compose.material3.TextFieldColors,
    connectionStatus: String?,
    isTestingConnection: Boolean,
    onSaveApiKey: (String) -> Unit,
    onSetForceDemoMode: (Boolean) -> Unit,
    onTestGeminiConnection: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    // Never pre-fill or reveal the built-in API key in the UI
    var keyDraft by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }

    KiponGlassPanel(modifier = Modifier.fillMaxWidth(), isHero = true) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.primarySoft)
                    .border(1.dp, palette.primarySoftBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Key, null, tint = palette.primary, modifier = Modifier.size(18.dp))
            }
            Column {
                Text("Admin · Gemini AI Setup", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                Text(
                    text = if (state.isLiveAiActive) "Live Gemini API Active (Key Hidden)" else "Offline Demo Mode Active",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isLiveAiActive) {
                        if (palette.isDark) CategoryVisuals.mintStatus else CategoryVisuals.mintStatusLight
                    } else {
                        if (palette.isDark) CategoryVisuals.amberStatus else CategoryVisuals.amberStatusLight
                    }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Your built-in API key is hidden and cannot be viewed or copied in-app. Enter a new key below only if you want to override it.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.muted
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = keyDraft,
            onValueChange = { keyDraft = it },
            label = { Text("Replace Gemini API Key (optional)", color = palette.muted) },
            placeholder = { Text("Built-in key active (hidden)", color = palette.muted.copy(alpha = 0.7f)) },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showKey = !showKey }) {
                    Icon(
                        imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Toggle key visibility",
                        tint = palette.muted
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SeasonalPrimaryButton(
                onClick = {
                    if (keyDraft.isNotBlank()) {
                        onSaveApiKey(keyDraft)
                        keyDraft = ""
                    }
                },
                enabled = keyDraft.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Text("Save Override", style = MaterialTheme.typography.labelLarge, color = palette.primaryText)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.cardSubtle)
                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                    .clickable(enabled = !isTestingConnection, role = Role.Button) {
                        onTestGeminiConnection(keyDraft)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isTestingConnection) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.primary)
                } else {
                    Text("Test API", style = MaterialTheme.typography.labelLarge, color = palette.heading)
                }
            }
        }

        connectionStatus?.let { msg ->
            Spacer(Modifier.height(8.dp))
            Text(msg, style = MaterialTheme.typography.bodySmall, color = palette.primary)
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = palette.divider)
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text("Force Offline Demo Mode", style = MaterialTheme.typography.titleSmall, color = palette.heading)
                Text(
                    "Clearly labels AI replies as offline demos when cellular signal is unavailable.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted
                )
            }
            Switch(
                checked = state.forceDemoMode,
                onCheckedChange = onSetForceDemoMode,
                colors = SwitchDefaults.colors(checkedThumbColor = palette.primaryText, checkedTrackColor = palette.primary)
            )
        }
    }
}

@Composable
private fun ThemeChoiceCard(
    label: String,
    sub: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 62.dp)
            .clip(shape)
            .background(if (selected) palette.primarySoft else palette.cardSubtle)
            .border(1.dp, if (selected) palette.primary else palette.border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, null, tint = if (selected) palette.primary else palette.muted, modifier = Modifier.size(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelLarge, color = palette.heading, maxLines = 1)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = palette.muted, maxLines = 1)
        }
    }
}
