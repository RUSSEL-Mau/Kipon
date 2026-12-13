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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ThumbUpOffAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kipon.app.data.engine.DistanceEngine
import com.kipon.app.data.engine.SpotDistanceInfo
import com.kipon.app.data.model.SaverSpot
import com.kipon.app.data.model.SpotCategory
import com.kipon.app.ui.KiponUiState
import com.kipon.app.ui.components.KiponGlassPanel
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.modals.FullScreenSpotMapDialog
import com.kipon.app.ui.modals.PostSpotSheet
import com.kipon.app.ui.modals.SpotCategoryIconBox
import com.kipon.app.ui.modals.SpotDetailMapSheet
import com.kipon.app.ui.modals.spotCategoryColor
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import java.io.File

private enum class SpotSortMode(val label: String) {
    NEAREST("Nearest"),
    SAVINGS("Biggest Savings"),
    HELPFUL("Most Helpful"),
    NEWEST("Newest")
}

private data class SpotWithDistance(
    val spot: SaverSpot,
    val distance: SpotDistanceInfo
)

@Composable
fun SpotsScreen(
    state: KiponUiState,
    onRequireAuth: (afterSignIn: () -> Unit) -> Unit,
    onOpenAccountAuth: () -> Unit,
    onPostSpot: (
        title: String,
        category: SpotCategory,
        locationLabel: String,
        latitude: Double,
        longitude: Double,
        usualPrice: Double,
        spotPrice: Double,
        tips: String,
        photoUri: Uri?
    ) -> Unit,
    onToggleHelpful: (String) -> Unit,
    onToggleVerified: (String) -> Unit,
    onPostComment: (spotId: String, text: String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onDeleteSpot: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    val sym = state.cycle.currencySymbol
    val currentUser = state.currentUser

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SpotCategory?>(null) }
    var sortMode by remember { mutableStateOf(SpotSortMode.NEAREST) }
    var activeSpotId by remember { mutableStateOf<String?>(null) }
    var fullMapOpen by remember { mutableStateOf(false) }
    var fullMapTargetSpotId by remember { mutableStateOf<String?>(null) }
    var fullMapAllMode by remember { mutableStateOf(false) }
    var isPostSheetOpen by remember { mutableStateOf(false) }

    val openPostWithAuthGuard: () -> Unit = {
        if (currentUser != null) {
            isPostSheetOpen = true
        } else {
            onRequireAuth { isPostSheetOpen = true }
        }
    }

    val enriched = remember(state.saverSpots, state.location.latitude, state.location.longitude) {
        state.saverSpots.map { spot ->
            SpotWithDistance(
                spot = spot,
                distance = DistanceEngine.compute(
                    state.location.latitude,
                    state.location.longitude,
                    spot.latitude,
                    spot.longitude
                )
            )
        }
    }

    val filtered = remember(enriched, searchQuery, selectedCategory, sortMode) {
        val q = searchQuery.trim().lowercase()
        enriched
            .filter { item ->
                val matchesCat = selectedCategory == null || item.spot.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    item.spot.title.lowercase().contains(q) ||
                    item.spot.locationLabel.lowercase().contains(q) ||
                    item.spot.tips.lowercase().contains(q) ||
                    item.spot.category.label.lowercase().contains(q)
                matchesCat && matchesQuery
            }
            .let { list ->
                when (sortMode) {
                    SpotSortMode.NEAREST -> list.sortedBy { it.distance.distanceKm }
                    SpotSortMode.SAVINGS -> list.sortedByDescending { it.spot.savingsPercent }
                    SpotSortMode.HELPFUL -> list.sortedByDescending { it.spot.helpfulCount }
                    SpotSortMode.NEWEST -> list.sortedByDescending { it.spot.createdAtMillis }
                }
            }
    }

    val avgSavingsPercent = remember(state.saverSpots) {
        val valid = state.saverSpots.filter { it.savingsPercent > 0 }
        if (valid.isEmpty()) 0 else valid.sumOf { it.savingsPercent } / valid.size
    }

    val activeSpot = remember(activeSpotId, state.saverSpots) {
        activeSpotId?.let { id -> state.saverSpots.firstOrNull { it.id == id } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Community Header & Account-Gated Post Spot CTA
        item(key = "spots_header") {
            KiponGlassPanel(
                isHero = true,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Community Saver Spots",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.heading
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Cheap eats, fares, and budget finds near ${state.location.cityName}. Tap any spot for map & distance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }

                    SeasonalPrimaryButton(
                        onClick = openPostWithAuthGuard,
                        shape = RoundedCornerShape(12.dp),
                        minHeight = 42.dp,
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (currentUser != null) Icons.Rounded.Add else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = palette.primaryText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (currentUser != null) "Post Spot" else "Sign In",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryText
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Signed-in User Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardSubtle)
                        .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onOpenAccountAuth)
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (currentUser?.isAdmin == true) Icons.Rounded.Shield else Icons.Rounded.Person,
                            contentDescription = null,
                            tint = when {
                                currentUser?.isAdmin == true -> Color(0xFFF59E0B)
                                currentUser != null -> Color(0xFF10B981)
                                else -> palette.primary
                            },
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (currentUser != null) {
                                "Signed in as ${currentUser.fullName}"
                            } else {
                                "Only signed-in users can post place photos & pins"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = if (currentUser != null) palette.heading else palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = when {
                            currentUser?.isAdmin == true -> "ADMIN"
                            currentUser != null -> "Verified"
                            else -> "Login →"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            currentUser?.isAdmin == true -> Color(0xFFF59E0B)
                            currentUser != null -> Color(0xFF10B981)
                            else -> palette.primary
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Interactive All-Spots Map Launcher Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.primarySoft)
                        .border(0.8.dp, palette.primarySoftBorder, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) {
                            fullMapAllMode = true
                            fullMapTargetSpotId = filtered.firstOrNull()?.spot?.id
                            fullMapOpen = true
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Explore All ${filtered.size} Spots on Interactive Map",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = palette.divider, thickness = 0.8.dp)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Shared spots", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text(
                            text = "${state.saverSpots.size} places",
                            style = KiponMonoStyles.caption,
                            fontWeight = FontWeight.Bold,
                            color = palette.heading
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Average savings", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text(
                            text = if (avgSavingsPercent > 0) "$avgSavingsPercent% off usual" else "Verified deals",
                            style = KiponMonoStyles.caption,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Reference point", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text(
                            text = state.location.cityName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Search, Sort, & Category Filters
        item(key = "spots_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardStart)
                        .border(0.8.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search karinderya, printing, fare, landmark…",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = palette.heading),
                            cursorBrush = SolidColor(palette.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = palette.muted,
                            modifier = Modifier
                                .size(17.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    SpotSortMode.entries.forEach { mode ->
                        val active = sortMode == mode
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) palette.primary.copy(alpha = 0.16f) else palette.cardSubtle)
                                .border(
                                    0.8.dp,
                                    if (active) palette.primary else palette.border,
                                    CircleShape
                                )
                                .clickable(role = Role.Tab) { sortMode = mode }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.primary else palette.muted
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    val allSelected = selectedCategory == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (allSelected) palette.heading.copy(alpha = 0.12f) else palette.cardSubtle)
                            .border(
                                0.8.dp,
                                if (allSelected) palette.heading.copy(alpha = 0.4f) else palette.border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable(role = Role.Tab) { selectedCategory = null }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "All",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (allSelected) palette.heading else palette.muted
                        )
                    }

                    SpotCategory.entries.forEach { cat ->
                        val active = selectedCategory == cat
                        val c = spotCategoryColor(cat)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) c.copy(alpha = 0.16f) else palette.cardSubtle)
                                .border(
                                    0.8.dp,
                                    if (active) c else palette.border,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable(role = Role.Tab) {
                                    selectedCategory = if (active) null else cat
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) c else palette.muted
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "spots_empty") {
                KiponGlassPanel(
                    contentPadding = PaddingValues(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = palette.muted,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "No matching saver spots yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.heading
                        )
                        Text(
                            text = "Know a cheap meal, budget printing shop, or affordable store nearby? Sign in and share it with a photo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                        Spacer(Modifier.height(4.dp))
                        SeasonalPrimaryButton(
                            onClick = openPostWithAuthGuard,
                            minHeight = 42.dp
                        ) {
                            Icon(
                                imageVector = if (currentUser != null) Icons.Rounded.Add else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = palette.primaryText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (currentUser != null) "Post a Saver Spot" else "Sign In to Post",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryText
                            )
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.spot.id }) { item ->
                val commentCount = state.spotComments.count { it.spotId == item.spot.id }
                SaverSpotFeedCard(
                    spot = item.spot,
                    distanceInfo = item.distance,
                    commentCount = commentCount,
                    currencySymbol = sym,
                    onClick = { activeSpotId = item.spot.id },
                    onViewMapClick = {
                        fullMapAllMode = false
                        fullMapTargetSpotId = item.spot.id
                        fullMapOpen = true
                    },
                    onToggleHelpful = { onToggleHelpful(item.spot.id) }
                )
            }
        }
    }

    if (activeSpot != null) {
        val spotComments = remember(state.spotComments, activeSpot.id) {
            state.spotComments.filter { it.spotId == activeSpot.id }
        }
        SpotDetailMapSheet(
            spot = activeSpot,
            comments = spotComments,
            currentUser = currentUser,
            userLocation = state.location,
            currencySymbol = sym,
            canDelete = currentUser != null && (currentUser.isAdmin || activeSpot.authorUserId == currentUser.id),
            isAdmin = currentUser?.isAdmin == true,
            onDismiss = { activeSpotId = null },
            onOpenFullMap = {
                val targetId = activeSpot.id
                activeSpotId = null
                fullMapAllMode = false
                fullMapTargetSpotId = targetId
                fullMapOpen = true
            },
            onToggleHelpful = { onToggleHelpful(activeSpot.id) },
            onToggleVerified = { onToggleVerified(activeSpot.id) },
            onPostComment = { text -> onPostComment(activeSpot.id, text) },
            onDeleteComment = onDeleteComment,
            onRequireSignInForComment = {
                onOpenAccountAuth()
            },
            onDelete = { onDeleteSpot(activeSpot.id) },
            onShowMessage = onShowMessage
        )
    }

    if (fullMapOpen) {
        val mapSpots = if (fullMapAllMode) {
            filtered.map { it.spot }.ifEmpty { state.saverSpots }
        } else {
            state.saverSpots.filter { it.id == fullMapTargetSpotId }.ifEmpty { state.saverSpots }
        }
        FullScreenSpotMapDialog(
            spots = mapSpots,
            initialSpotId = fullMapTargetSpotId,
            userLocation = state.location,
            currencySymbol = sym,
            onDismiss = { fullMapOpen = false },
            onOpenSpotDetails = { spot ->
                activeSpotId = spot.id
            },
            onShowMessage = onShowMessage
        )
    }

    if (isPostSheetOpen && currentUser != null) {
        PostSpotSheet(
            currentUser = currentUser,
            userLocation = state.location,
            currencySymbol = sym,
            onDismiss = { isPostSheetOpen = false },
            onPostSpot = onPostSpot
        )
    }
}

@Composable
private fun SaverSpotFeedCard(
    spot: SaverSpot,
    distanceInfo: SpotDistanceInfo,
    commentCount: Int,
    currencySymbol: String,
    onClick: () -> Unit,
    onViewMapClick: () -> Unit,
    onToggleHelpful: () -> Unit
) {
    val palette = LocalKiponPalette.current
    val photoFile = remember(spot.photoUri) {
        spot.photoUri?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }

    KiponGlassPanel(
        contentPadding = PaddingValues(15.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        if (photoFile != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(0.8.dp, palette.border, RoundedCornerShape(14.dp))
            ) {
                AsyncImage(
                    model = photoFile,
                    contentDescription = spot.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color.Black.copy(alpha = 0.68f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${distanceInfo.formattedDistance} ${distanceInfo.cardinalDirection} · ~${distanceInfo.estimatedRideMin}m ride",
                        style = KiponMonoStyles.caption,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.height(11.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.Top
        ) {
            SpotCategoryIconBox(category = spot.category, size = 40.dp)

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = spot.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.heading,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (spot.isVerifiedDeal) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Text(
                    text = spot.locationLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NearMe,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${distanceInfo.travelSummary()} (${distanceInfo.cardinalDirection})",
                        style = KiponMonoStyles.caption,
                        color = palette.primary,
                        maxLines = 1
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = MoneyFormatters.formatShortMoney(spot.spotPrice, currencySymbol),
                    style = KiponMonoStyles.metricMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.heading
                )
                if (spot.usualPrice > spot.spotPrice) {
                    Text(
                        text = MoneyFormatters.formatShortMoney(spot.usualPrice, currencySymbol),
                        style = KiponMonoStyles.caption.copy(textDecoration = TextDecoration.LineThrough),
                        color = palette.muted
                    )
                }
            }
        }

        if (spot.tips.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = spot.tips,
                style = MaterialTheme.typography.bodySmall,
                color = palette.body,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = palette.divider, thickness = 0.7.dp)
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (spot.savingsAmount > 0.0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Save ${MoneyFormatters.formatShortMoney(spot.savingsAmount, currencySymbol)} (${spot.savingsPercent}% off)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.primarySoft)
                        .border(0.7.dp, palette.primarySoftBorder, RoundedCornerShape(9.dp))
                        .clickable(role = Role.Button, onClick = onViewMapClick)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = "Open interactive map",
                        tint = palette.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "View Map",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.cardSubtle)
                        .border(0.7.dp, palette.border, RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = palette.muted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "$commentCount",
                        style = KiponMonoStyles.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.muted
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (spot.isHelpfulByMe) palette.primary.copy(alpha = 0.15f) else palette.cardSubtle
                        )
                        .border(
                            0.7.dp,
                            if (spot.isHelpfulByMe) palette.primary.copy(alpha = 0.6f) else palette.border,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable(role = Role.Button, onClick = onToggleHelpful)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (spot.isHelpfulByMe) Icons.Rounded.ThumbUp else Icons.Rounded.ThumbUpOffAlt,
                        contentDescription = "Helpful",
                        tint = if (spot.isHelpfulByMe) palette.primary else palette.muted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${spot.helpfulCount}",
                        style = KiponMonoStyles.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = if (spot.isHelpfulByMe) palette.primary else palette.muted
                    )
                }
            }
        }
    }
}
