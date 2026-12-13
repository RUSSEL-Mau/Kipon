package com.kipon.app.ui.modals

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kipon.app.data.engine.SeasonEngine
import com.kipon.app.data.model.SeedData
import com.kipon.app.data.model.UserLocation
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.components.TopSeasonalAccentRibbon
import com.kipon.app.ui.theme.LocalKiponPalette
import java.time.LocalDate
import java.util.Locale

@Composable
fun LocationPickerDialog(
    currentLocation: UserLocation,
    liveDate: LocalDate,
    onDismiss: () -> Unit,
    onApplyLocation: (UserLocation) -> Unit,
    onAutoTimezone: () -> Unit
) {
    val palette = LocalKiponPalette.current
    var query by remember { mutableStateOf("") }
    var draft by remember(currentLocation) { mutableStateOf(currentLocation) }

    val filtered = remember(query) {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) SeedData.WORLD_LOCATIONS
        else SeedData.WORLD_LOCATIONS.filter { loc ->
            loc.cityName.lowercase().contains(q) ||
                loc.stateName.lowercase().contains(q) ||
                loc.countryName.lowercase().contains(q) ||
                loc.countryCode.lowercase().contains(q)
        }
    }

    val previewSeason = SeasonEngine.detectAutomaticSeason(liveDate, draft.latitude)
    val previewHemisphere = SeasonEngine.resolveHemisphere(draft.latitude)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardEnd)
                .border(1.dp, palette.heroBorder, RoundedCornerShape(24.dp))
        ) {
            TopSeasonalAccentRibbon()

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.primarySoft)
                            .border(1.dp, palette.primarySoftBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Public, null, tint = palette.primary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Choose Your Location", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                        Text(
                            "Season updates automatically from city latitude & live date",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.muted)
                }
            }

            HorizontalDivider(color = palette.divider)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Auto from Timezone button
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardSubtle)
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) {
                            onAutoTimezone()
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Refresh, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Auto-Detect from Device Timezone", style = MaterialTheme.typography.labelMedium, color = palette.heading)
                }

                // Search City / Country
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search city, province, or country (e.g., Mati, Sydney, Tokyo)", color = palette.muted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = palette.muted, modifier = Modifier.size(18.dp)) },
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

                // Scrollable Worldwide Cities List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 230.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.inputBg)
                        .border(1.dp, palette.borderSoft, RoundedCornerShape(16.dp)),
                    contentPadding = PaddingValues(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered, key = { "${it.countryCode}-${it.cityName}" }) { loc ->
                        val isSelected = loc.cityName == draft.cityName && loc.countryCode == draft.countryCode
                        val hemi = if (loc.latitude < 0) "South" else "North"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) palette.primary else palette.cardStart.copy(alpha = 0.01f))
                                .clickable(role = Role.Button) { draft = loc }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = loc.formatFull(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) palette.primaryText else palette.heading,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$hemi · ${String.format(Locale.US, "%.2f", loc.latitude)}°",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) palette.primaryText.copy(alpha = 0.8f) else palette.muted
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.Check, null, tint = palette.primaryText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Live Automatic Season Preview Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardSubtle)
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, null, tint = palette.primary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = draft.formatCompact(),
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.heading,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Explore, null, tint = palette.muted, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${previewHemisphere.label} (${String.format(Locale.US, "%.1f", draft.latitude)}°)",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.muted
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Automatic theme", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text(
                            text = previewSeason.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary
                        )
                    }
                }

                // Footer Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            onApplyLocation(draft)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Rounded.Check, null, tint = palette.primaryText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Apply Location",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryText
                        )
                    }
                }
            }
        }
    }
}
