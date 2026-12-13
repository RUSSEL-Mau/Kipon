package com.kipon.app.ui.modals

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ThumbUpOffAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.kipon.app.data.engine.DistanceEngine
import com.kipon.app.data.engine.SpotDistanceInfo
import com.kipon.app.data.engine.SpotLocationHelper
import com.kipon.app.data.model.SaverSpot
import com.kipon.app.data.model.SpotCategory
import com.kipon.app.data.model.SpotComment
import com.kipon.app.data.model.UserAccount
import com.kipon.app.data.model.UserLocation
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

fun spotCategoryColor(category: SpotCategory): Color = when (category) {
    SpotCategory.FOOD -> Color(0xFFF59E0B)
    SpotCategory.COMMUTE -> Color(0xFF0EA5E9)
    SpotCategory.GROCERIES -> Color(0xFF10B981)
    SpotCategory.SCHOOL -> Color(0xFF8B5CF6)
    SpotCategory.BILLS -> Color(0xFFF43F5E)
    SpotCategory.LEISURE -> Color(0xFF14B8A6)
    SpotCategory.OTHER -> Color(0xFF64748B)
}

fun spotCategoryIcon(category: SpotCategory): ImageVector = when (category) {
    SpotCategory.FOOD -> Icons.Rounded.Restaurant
    SpotCategory.COMMUTE -> Icons.Rounded.DirectionsBus
    SpotCategory.GROCERIES -> Icons.Rounded.ShoppingBasket
    SpotCategory.SCHOOL -> Icons.Rounded.School
    SpotCategory.BILLS -> Icons.Rounded.Receipt
    SpotCategory.LEISURE -> Icons.Rounded.SportsEsports
    SpotCategory.OTHER -> Icons.Rounded.LocalOffer
}

@Composable
fun SpotCategoryIconBox(
    category: SpotCategory,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp
) {
    val tint = spotCategoryColor(category)
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.30f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = spotCategoryIcon(category),
            contentDescription = category.label,
            tint = tint,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

private enum class MapDisplayMode(val label: String) {
    STREET_MAP("Live Street Map"),
    ROUTE_RADAR("Offline Radar")
}

/**
 * Interactive OpenStreetMap + Leaflet street map embedded directly inside the app.
 * Shows real streets, both "You" and the destination place pin with popup,
 * and a dashed route line with exact distance & ETA overlay.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SpotStreetMapView(
    userLat: Double,
    userLon: Double,
    userLabel: String,
    spot: SaverSpot,
    currencySymbol: String,
    distanceInfo: SpotDistanceInfo,
    onExpandFullMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current

    val htmlContent = remember(userLat, userLon, spot.id, spot.latitude, spot.longitude, palette.isDark) {
        buildInteractiveMapHtml(
            userLat = userLat,
            userLon = userLon,
            userLabel = userLabel,
            spots = listOf(spot),
            selectedSpotId = spot.id,
            currencySymbol = currencySymbol,
            isDark = palette.isDark,
            isSatellite = false
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(246.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (palette.isDark) Color(0xFF0E1726) else Color(0xFFEEF6FB))
            .border(0.8.dp, palette.border, RoundedCornerShape(20.dp))
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    settings.userAgentString = "KiponBudgetApp/1.0 (Android; contact: russel.toroctocon@dorsu.edu.ph)"
                    webViewClient = WebViewClient()
                    setOnTouchListener { v, _ ->
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                        false
                    }
                    loadDataWithBaseURL("https://kipon.app", htmlContent, "text/html", "UTF-8", null)
                }
            },
            update = { webView ->
                if (webView.tag != htmlContent) {
                    webView.tag = htmlContent
                    webView.loadDataWithBaseURL("https://kipon.app", htmlContent, "text/html", "UTF-8", null)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        ExpandMapChip(
            onClick = onExpandFullMap,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        )

        // Bottom crisp distance badge overlay
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardEnd.copy(alpha = 0.94f))
                .border(0.8.dp, palette.heroBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.NearMe,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${distanceInfo.formattedDistance} ${distanceInfo.cardinalDirection} · ~${distanceInfo.estimatedRideMin}m ride · ~${distanceInfo.estimatedWalkMin}m walk",
                style = KiponMonoStyles.caption,
                fontWeight = FontWeight.Bold,
                color = palette.heading,
                maxLines = 1
            )
        }
    }
}

/**
 * Offline-ready Compose Canvas route & radar map showing:
 * - User location marker ("You")
 * - Destination spot pin along exact compass bearing
 * - Distance scale rings & subtle map grid
 * - Curved dashed route line
 * - Distance, cardinal bearing, and walking/ride ETA pill
 */
@Composable
fun SpotRouteMapCanvas(
    userCity: String,
    spotTitle: String,
    spotCategory: SpotCategory,
    spotLat: Double,
    spotLon: Double,
    distanceInfo: SpotDistanceInfo,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current
    val pinColor = spotCategoryColor(spotCategory)
    val isDark = palette.isDark

    val mapBgStart = if (isDark) Color(0xFF0B1522) else Color(0xFFEEF6FB)
    val mapBgEnd = if (isDark) Color(0xFF111D2E) else Color(0xFFE2F0F8)
    val roadGridColor = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF0F172A).copy(alpha = 0.07f)
    val avenueColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF0F172A).copy(alpha = 0.11f)
    val ringColor = palette.primary.copy(alpha = if (isDark) 0.22f else 0.18f)
    val userDotColor = Color(0xFF38BDF8)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(242.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(mapBgStart, mapBgEnd)))
            .border(0.8.dp, palette.border, RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val centerX = w * 0.5f
            val centerY = h * 0.48f

            val step = 34.dp.toPx()
            var x = step * 0.5f
            while (x < w) {
                drawLine(roadGridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.dp.toPx())
                x += step
            }
            var y = step * 0.5f
            while (y < h) {
                drawLine(roadGridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
                y += step
            }
            drawLine(avenueColor, Offset(0f, h * 0.78f), Offset(w * 0.85f, 0f), strokeWidth = 2.dp.toPx())
            drawLine(avenueColor, Offset(w * 0.12f, h), Offset(w, h * 0.22f), strokeWidth = 1.6.dp.toPx())

            val maxR = min(w, h) * 0.42f
            listOf(0.38f, 0.72f, 1.0f).forEach { frac ->
                drawCircle(
                    color = ringColor,
                    radius = maxR * frac,
                    center = Offset(centerX, centerY),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = if (frac < 1f) PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f) else null
                    )
                )
            }

            val rad = Math.toRadians(distanceInfo.bearingDeg)
            val dx = sin(rad).toFloat()
            val dy = -cos(rad).toFloat()

            val separation = min(w * 0.28f, h * 0.27f) * (0.68f + 0.32f * min(1f, (distanceInfo.distanceKm / 5.0).toFloat()))
            val userPos = Offset(
                x = (centerX - dx * separation).coerceIn(w * 0.16f, w * 0.84f),
                y = (centerY - dy * separation).coerceIn(h * 0.22f, h * 0.72f)
            )
            val spotPos = Offset(
                x = (centerX + dx * separation).coerceIn(w * 0.16f, w * 0.84f),
                y = (centerY + dy * separation).coerceIn(h * 0.22f, h * 0.72f)
            )

            val mid = Offset((userPos.x + spotPos.x) / 2f, (userPos.y + spotPos.y) / 2f)
            val perpX = -(spotPos.y - userPos.y) * 0.16f
            val perpY = (spotPos.x - userPos.x) * 0.16f
            val control = Offset(mid.x + perpX, mid.y + perpY)

            val routePath = Path().apply {
                moveTo(userPos.x, userPos.y)
                quadraticTo(control.x, control.y, spotPos.x, spotPos.y)
            }
            drawPath(
                path = routePath,
                color = palette.primary.copy(alpha = 0.25f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = routePath,
                color = palette.primary,
                style = Stroke(
                    width = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
                )
            )

            drawCircle(color = userDotColor.copy(alpha = 0.22f), radius = 16.dp.toPx(), center = userPos)
            drawCircle(color = Color.White, radius = 8.dp.toPx(), center = userPos)
            drawCircle(color = userDotColor, radius = 5.5.dp.toPx(), center = userPos)

            drawCircle(color = pinColor.copy(alpha = 0.24f), radius = 20.dp.toPx(), center = spotPos)
            val pinTip = spotPos
            val pinHead = Offset(spotPos.x, spotPos.y - 14.dp.toPx())
            val pinPath = Path().apply {
                moveTo(pinTip.x, pinTip.y)
                lineTo(pinHead.x - 8.dp.toPx(), pinHead.y + 3.dp.toPx())
                lineTo(pinHead.x + 8.dp.toPx(), pinHead.y + 3.dp.toPx())
                close()
            }
            drawPath(path = pinPath, color = pinColor)
            drawCircle(color = pinColor, radius = 9.5.dp.toPx(), center = pinHead)
            drawCircle(color = Color.White, radius = 3.8.dp.toPx(), center = pinHead)
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.cardEnd.copy(alpha = 0.88f))
                .border(0.8.dp, palette.border, RoundedCornerShape(10.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
            Text(
                text = "From $userCity · ${String.format(Locale.US, "%.4f, %.4f", spotLat, spotLon)}",
                style = KiponMonoStyles.caption,
                color = palette.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(30.dp)
                .clip(CircleShape)
                .background(palette.cardEnd.copy(alpha = 0.90f))
                .border(0.8.dp, palette.border, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "N",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = palette.primary
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.cardEnd.copy(alpha = 0.94f))
                .border(0.8.dp, palette.heroBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NearMe,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(16.dp)
                )
                Column {
                    Text(
                        text = "${distanceInfo.formattedDistance} ${distanceInfo.cardinalDirection} from you",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.heading,
                        maxLines = 1
                    )
                    Text(
                        text = "~${distanceInfo.estimatedRideMin} min ride · ~${distanceInfo.estimatedWalkMin} min walk",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted,
                        maxLines = 1
                    )
                }
            }
            Text(
                text = spotTitle,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = pinColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotDetailMapSheet(
    spot: SaverSpot,
    comments: List<SpotComment>,
    currentUser: UserAccount?,
    userLocation: UserLocation,
    currencySymbol: String,
    canDelete: Boolean,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onOpenFullMap: () -> Unit,
    onToggleHelpful: () -> Unit,
    onToggleVerified: () -> Unit,
    onPostComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onRequireSignInForComment: () -> Unit,
    onDelete: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mapMode by remember { mutableStateOf(MapDisplayMode.STREET_MAP) }
    var commentDraft by remember { mutableStateOf("") }

    val distanceInfo = remember(userLocation.latitude, userLocation.longitude, spot.latitude, spot.longitude) {
        DistanceEngine.compute(userLocation.latitude, userLocation.longitude, spot.latitude, spot.longitude)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardEnd,
        contentColor = palette.body,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpotCategoryIconBox(category = spot.category, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = spot.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.heading,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (spot.isVerifiedDeal) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified community deal",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = palette.muted,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = spot.locationLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.muted)
                }
            }

            // Place Photo (if user attached a picture)
            val photoFile = remember(spot.photoUri) {
                spot.photoUri?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
            }
            if (photoFile != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(0.8.dp, palette.border, RoundedCornerShape(18.dp))
                ) {
                    AsyncImage(
                        model = photoFile,
                        contentDescription = spot.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (spot.savingsAmount > 0.0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF064E3B).copy(alpha = 0.90f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Save ${MoneyFormatters.formatShortMoney(spot.savingsAmount, currencySymbol)} (${spot.savingsPercent}% off)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                }
            }

            // Map View Switcher (Live Street Map vs Offline Radar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.cardSubtle)
                    .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MapDisplayMode.entries.forEach { m ->
                    val active = mapMode == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) palette.primary else Color.Transparent)
                            .clickable(role = Role.Tab) { mapMode = m }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = m.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) palette.primaryText else palette.muted
                        )
                    }
                }
            }

            // In-App Map displaying both You & the Place + Distance
            when (mapMode) {
                MapDisplayMode.STREET_MAP -> {
                    SpotStreetMapView(
                        userLat = userLocation.latitude,
                        userLon = userLocation.longitude,
                        userLabel = userLocation.cityName,
                        spot = spot,
                        currencySymbol = currencySymbol,
                        distanceInfo = distanceInfo,
                        onExpandFullMap = onOpenFullMap
                    )
                }
                MapDisplayMode.ROUTE_RADAR -> {
                    SpotRouteMapCanvas(
                        userCity = userLocation.cityName,
                        spotTitle = spot.category.label,
                        spotCategory = spot.category,
                        spotLat = spot.latitude,
                        spotLon = spot.longitude,
                        distanceInfo = distanceInfo
                    )
                }
            }

            // Directions & Full-Screen Interactive Map Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SeasonalPrimaryButton(
                    onClick = {
                        val navUri = Uri.parse(
                            "https://www.google.com/maps/dir/?api=1&destination=${spot.latitude},${spot.longitude}&travelmode=driving"
                        )
                        val geoUri = Uri.parse(
                            "geo:${spot.latitude},${spot.longitude}?q=${spot.latitude},${spot.longitude}(${Uri.encode(spot.title)})"
                        )
                        val opened = runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, navUri))
                        }.isSuccess || runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                        }.isSuccess
                        if (!opened) {
                            onShowMessage("No maps or browser app available on this device.")
                        }
                    },
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = null,
                        tint = palette.primaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Get Directions",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryText
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardSubtle)
                        .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onOpenFullMap),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Full Map",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.heading
                    )
                }
            }

            // 3-Column Price & Savings Breakdown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardSubtle)
                    .border(0.8.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Spot price", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = MoneyFormatters.formatMoney(spot.spotPrice, currencySymbol),
                        style = KiponMonoStyles.metricMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Usual price", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = MoneyFormatters.formatMoney(spot.usualPrice, currencySymbol),
                        style = KiponMonoStyles.caption.copy(textDecoration = TextDecoration.LineThrough),
                        color = palette.muted
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("You save", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (spot.savingsAmount > 0.0) {
                            "${MoneyFormatters.formatShortMoney(spot.savingsAmount, currencySymbol)} (${spot.savingsPercent}%)"
                        } else "Best value",
                        style = KiponMonoStyles.caption,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
            }

            // Community Tip & Poster Metadata
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardSubtle)
                    .border(0.8.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (spot.tips.isNotBlank()) {
                    Text(
                        text = "Saver tip",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primary
                    )
                    Text(
                        text = spot.tips,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.heading
                    )
                }
                Text(
                    text = "Posted by ${spot.authorName} · ${MoneyFormatters.formatRelativeTime(spot.createdAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted
                )
            }

            HorizontalDivider(color = palette.divider, thickness = 0.8.dp)

            // Helpful & Owner-Only Delete Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (spot.isHelpfulByMe) palette.primary.copy(alpha = 0.16f) else palette.cardSubtle
                        )
                        .border(
                            0.8.dp,
                            if (spot.isHelpfulByMe) palette.primary else palette.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(role = Role.Button, onClick = onToggleHelpful)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = if (spot.isHelpfulByMe) Icons.Rounded.ThumbUp else Icons.Rounded.ThumbUpOffAlt,
                        contentDescription = "Mark helpful",
                        tint = if (spot.isHelpfulByMe) palette.primary else palette.muted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (spot.isHelpfulByMe) "Helpful (${spot.helpfulCount})" else "Mark Helpful (${spot.helpfulCount})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (spot.isHelpfulByMe) palette.primary else palette.heading
                    )
                }

                if (isAdmin) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (spot.isVerifiedDeal) Color(0xFF10B981).copy(alpha = 0.16f) else palette.cardSubtle
                            )
                            .border(
                                0.8.dp,
                                if (spot.isVerifiedDeal) Color(0xFF10B981) else palette.border,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(role = Role.Button, onClick = onToggleVerified)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Admin verify deal",
                            tint = if (spot.isVerifiedDeal) Color(0xFF10B981) else palette.muted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (spot.isVerifiedDeal) "Verified" else "Verify",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (spot.isVerifiedDeal) Color(0xFF10B981) else palette.heading
                        )
                    }
                }

                if (canDelete) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) {
                                onDelete()
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove spot",
                            tint = Color(0xFFF43F5E),
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Remove Post",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF43F5E)
                        )
                    }
                }
            }

            HorizontalDivider(color = palette.divider, thickness = 0.8.dp)

            // Community Comments Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Comments (${comments.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.heading
                    )
                }

                if (comments.isEmpty()) {
                    Text(
                        text = "No comments yet. Share a price update, store hours, or tip!",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted
                    )
                } else {
                    comments.forEach { comment ->
                        val canRemoveComment = currentUser != null &&
                            (currentUser.isAdmin || comment.authorUserId == currentUser.id)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.cardSubtle)
                                .border(0.7.dp, palette.border, RoundedCornerShape(14.dp))
                                .padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.heading,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (comment.authorIsAdmin) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(Color(0xFFF59E0B).copy(alpha = 0.18f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "ADMIN",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFF59E0B)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "· ${MoneyFormatters.formatRelativeTime(comment.createdAtMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.muted
                                    )
                                }
                                if (canRemoveComment) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete comment",
                                        tint = palette.muted,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onDeleteComment(comment.id) }
                                    )
                                }
                            }
                            Text(
                                text = comment.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.body
                            )
                        }
                    }
                }

                // Comment Composer (Signed-in Users) or Sign-In Prompt (Guests)
                if (currentUser != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text("Add a comment or price update…") },
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.primary,
                                unfocusedBorderColor = palette.border,
                                focusedTextColor = palette.heading,
                                unfocusedTextColor = palette.heading,
                                cursorColor = palette.primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        SeasonalPrimaryButton(
                            onClick = {
                                val text = commentDraft.trim()
                                if (text.isNotEmpty()) {
                                    onPostComment(text)
                                    commentDraft = ""
                                }
                            },
                            enabled = commentDraft.isNotBlank(),
                            shape = CircleShape,
                            minHeight = 46.dp,
                            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Post comment",
                                tint = palette.primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.primarySoft)
                            .border(0.8.dp, palette.primarySoftBorder, RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onRequireSignInForComment)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sign in to comment on this spot",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.heading
                        )
                        Text(
                            text = "Sign In →",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary
                        )
                    }
                }
            }
        }
    }
}

private data class AreaPinPreset(
    val label: String,
    val landmarkHint: String,
    val lat: Double,
    val lon: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostSpotSheet(
    currentUser: UserAccount,
    userLocation: UserLocation,
    currencySymbol: String,
    onDismiss: () -> Unit,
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
    ) -> Unit
) {
    val palette = LocalKiponPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(SpotCategory.FOOD) }
    var locationLabel by remember { mutableStateOf("") }
    var placeSearchQuery by remember { mutableStateOf("") }
    var locationStatusMsg by remember { mutableStateOf<String?>(null) }
    var isLocating by remember { mutableStateOf(false) }

    var spotPriceText by remember { mutableStateOf("") }
    var usualPriceText by remember { mutableStateOf("") }
    var tips by remember { mutableStateOf("") }

    // Photo capture & picker state
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedPhotoUri = uri
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            selectedPhotoUri = pendingCameraUri
        }
    }

    val launchCamera: () -> Unit = {
        runCatching {
            val dir = File(context.cacheDir, "spot_captures").apply { mkdirs() }
            val photoFile = File(dir, "capture_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
    }

    // Default pin starts 0.4 km northeast of user's city center
    val defaultPin = remember(userLocation.latitude, userLocation.longitude) {
        DistanceEngine.offsetLatLon(userLocation.latitude, userLocation.longitude, 0.30, 0.25)
    }
    var pinLat by remember { mutableDoubleStateOf(defaultPin.first) }
    var pinLon by remember { mutableDoubleStateOf(defaultPin.second) }

    val runGpsCapture: () -> Unit = {
        scope.launch {
            isLocating = true
            locationStatusMsg = "Detecting your live GPS coordinates…"
            val found = SpotLocationHelper.fetchCurrentGpsLocation(context)
            isLocating = false
            if (found != null) {
                pinLat = found.latitude
                pinLon = found.longitude
                if (locationLabel.isBlank()) locationLabel = found.suggestedLabel
                locationStatusMsg = "Pinned using live GPS (${String.format(Locale.US, "%.4f, %.4f", found.latitude, found.longitude)})"
            } else {
                locationStatusMsg = "Could not lock GPS right now. Try searching the place name or tapping the map below."
            }
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val ok = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) {
            runGpsCapture()
        } else {
            locationStatusMsg = "Location permission declined. You can still search a place or tap the map below."
        }
    }

    val isNearMati = remember(userLocation.latitude, userLocation.longitude) {
        DistanceEngine.compute(userLocation.latitude, userLocation.longitude, 6.9551, 126.2166).distanceKm < 25.0
    }

    val areaPresets = remember(userLocation.latitude, userLocation.longitude, isNearMati) {
        if (isNearMati) {
            listOf(
                AreaPinPreset("Near Me", "Near ${userLocation.cityName}", defaultPin.first, defaultPin.second),
                AreaPinPreset("DOrSU Main Gate", "Across DOrSU Main Gate, Dahican", 6.9324, 126.2543),
                AreaPinPreset("Mati City Center", "Rizal St., Mati City Center", 6.9555, 126.2174),
                AreaPinPreset("Public Market", "Mati City Public Market", 6.9571, 126.2194),
                AreaPinPreset("Mati Baywalk", "Mati Baywalk Park", 6.9498, 126.2145),
                AreaPinPreset("Dahican Road", "National Highway, Dahican", 6.9240, 126.2650)
            )
        } else {
            val n = DistanceEngine.offsetLatLon(userLocation.latitude, userLocation.longitude, 1.0, 0.0)
            val e = DistanceEngine.offsetLatLon(userLocation.latitude, userLocation.longitude, 0.2, 1.4)
            val s = DistanceEngine.offsetLatLon(userLocation.latitude, userLocation.longitude, -1.6, 0.2)
            val w = DistanceEngine.offsetLatLon(userLocation.latitude, userLocation.longitude, -0.3, -1.5)
            listOf(
                AreaPinPreset("Near Me", "Near ${userLocation.cityName}", defaultPin.first, defaultPin.second),
                AreaPinPreset("North Area", "North ${userLocation.cityName}", n.first, n.second),
                AreaPinPreset("East Area", "East ${userLocation.cityName}", e.first, e.second),
                AreaPinPreset("South Area", "South ${userLocation.cityName}", s.first, s.second),
                AreaPinPreset("West Area", "West ${userLocation.cityName}", w.first, w.second)
            )
        }
    }

    val spotPrice = spotPriceText.toDoubleOrNull() ?: 0.0
    val usualPrice = usualPriceText.toDoubleOrNull() ?: 0.0
    val savings = max(0.0, usualPrice - spotPrice)
    val savingsPct = if (usualPrice > 0.0 && spotPrice > 0.0 && spotPrice < usualPrice) {
        ((savings / usualPrice) * 100.0).toInt()
    } else 0

    val pinDistance = remember(userLocation.latitude, userLocation.longitude, pinLat, pinLon) {
        DistanceEngine.compute(userLocation.latitude, userLocation.longitude, pinLat, pinLon)
    }

    val canPost = selectedPhotoUri != null &&
        title.trim().isNotEmpty() &&
        locationLabel.trim().isNotEmpty() &&
        spotPrice > 0.0

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = palette.border,
        focusedTextColor = palette.heading,
        unfocusedTextColor = palette.heading,
        cursorColor = palette.primary
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardEnd,
        contentColor = palette.body,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Post a Saver Spot",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.heading
                    )
                    Text(
                        text = "Posting as ${currentUser.fullName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.muted)
                }
            }

            // 1. Place Photo Upload Card (Required for user posts)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Photo of the place *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.heading
                )

                if (selectedPhotoUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(165.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, palette.primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Selected place photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f))
                                .clickable { selectedPhotoUri = null },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.primarySoft)
                                .border(1.dp, palette.primarySoftBorder, RoundedCornerShape(14.dp))
                                .clickable(role = Role.Button) {
                                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, null, tint = palette.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "Take Photo",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.cardSubtle)
                                .border(0.8.dp, palette.border, RoundedCornerShape(14.dp))
                                .clickable(role = Role.Button) {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, null, tint = palette.heading, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "Gallery",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.heading
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Spot name or deal *") },
                placeholder = { Text("e.g. Ate Nena's ₱45 Tapsilog") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            // Category chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Category", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpotCategory.entries.forEach { cat ->
                        val active = category == cat
                        val c = spotCategoryColor(cat)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) c.copy(alpha = 0.18f) else palette.cardSubtle)
                                .border(
                                    width = if (active) 1.2.dp else 0.8.dp,
                                    color = if (active) c else palette.border,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { category = cat }
                                .padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = spotCategoryIcon(cat),
                                contentDescription = null,
                                tint = if (active) c else palette.muted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) c else palette.heading
                            )
                        }
                    }
                }
            }

            // Spot Price vs Usual Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = spotPriceText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            spotPriceText = input
                        }
                    },
                    label = { Text("Spot price ($currencySymbol) *") },
                    placeholder = { Text("45") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = usualPriceText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            usualPriceText = input
                        }
                    },
                    label = { Text("Usual price ($currencySymbol)") },
                    placeholder = { Text("80") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }

            if (savings > 0.0 && spotPrice > 0.0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF10B981).copy(alpha = 0.13f))
                        .border(0.8.dp, Color(0xFF10B981).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Helps users save ${MoneyFormatters.formatMoney(savings, currencySymbol)} ($savingsPct% off usual price)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF10B981)
                    )
                }
            }

            // 2. Smart 3-Way Place Location Picker
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardSubtle)
                    .border(0.8.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Place location *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.heading
                    )
                    Text(
                        text = "${pinDistance.formattedDistance} ${pinDistance.cardinalDirection} · ~${pinDistance.estimatedRideMin}m ride",
                        style = KiponMonoStyles.caption,
                        color = palette.primary
                    )
                }

                // Way 1: 1-Tap Current GPS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.primarySoft)
                        .border(0.8.dp, palette.primarySoftBorder, RoundedCornerShape(12.dp))
                        .clickable(enabled = !isLocating, role = Role.Button) {
                            if (SpotLocationHelper.hasLocationPermission(context)) {
                                runGpsCapture()
                            } else {
                                locationPermLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = palette.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = if (isLocating) "Finding your location…" else "Use My Current GPS Location",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }

                // Way 2: Search Place Name OR Paste Google Maps Link / Coords
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = placeSearchQuery,
                        onValueChange = { placeSearchQuery = it },
                        label = { Text("Search place or paste Maps link") },
                        placeholder = { Text("DOrSU Gate or 6.9324, 126.2543") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    SeasonalPrimaryButton(
                        onClick = {
                            if (placeSearchQuery.isBlank()) return@SeasonalPrimaryButton
                            scope.launch {
                                isLocating = true
                                locationStatusMsg = "Looking up place…"
                                val res = SpotLocationHelper.searchPlaceCoordinates(
                                    context,
                                    placeSearchQuery,
                                    userLocation.cityName
                                )
                                isLocating = false
                                if (res != null) {
                                    pinLat = res.latitude
                                    pinLon = res.longitude
                                    locationLabel = res.suggestedLabel
                                    locationStatusMsg = "Pinned: ${res.suggestedLabel}"
                                } else {
                                    locationStatusMsg = "Place not found. Try a nearby landmark chip or tap the map below."
                                }
                            }
                        },
                        enabled = !isLocating && placeSearchQuery.isNotBlank(),
                        minHeight = 52.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Find place", tint = palette.primaryText, modifier = Modifier.size(18.dp))
                    }
                }

                locationStatusMsg?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primary
                    )
                }

                // Way 3: Quick Area Chips + Tap-to-Pin Mini-Map
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    areaPresets.forEach { preset ->
                        val isSelected = abs(pinLat - preset.lat) < 0.002 && abs(pinLon - preset.lon) < 0.002
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) palette.primary.copy(alpha = 0.16f) else palette.cardEnd)
                                .border(
                                    0.8.dp,
                                    if (isSelected) palette.primary else palette.border,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    pinLat = preset.lat
                                    pinLon = preset.lon
                                    locationLabel = preset.landmarkHint
                                    locationStatusMsg = "Pinned near ${preset.label}"
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) palette.primary else palette.heading
                            )
                        }
                    }
                }

                InteractivePinPickerCanvas(
                    userLat = userLocation.latitude,
                    userLon = userLocation.longitude,
                    pinLat = pinLat,
                    pinLon = pinLon,
                    pinColor = spotCategoryColor(category),
                    onPickPin = { lat, lon ->
                        pinLat = lat
                        pinLon = lon
                        locationStatusMsg = "Custom pin set (${String.format(Locale.US, "%.4f, %.4f", lat, lon)})"
                    }
                )

                OutlinedTextField(
                    value = locationLabel,
                    onValueChange = { locationLabel = it },
                    label = { Text("Landmark / address label *") },
                    placeholder = { Text("e.g. Beside DOrSU Back Gate") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = tips,
                onValueChange = { tips = it },
                label = { Text("Tip for other savers (optional)") },
                placeholder = { Text("e.g. Free soup + extra rice for ₱10 before 1pm") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            if (selectedPhotoUri == null) {
                Text(
                    text = "Add a photo of the place above to publish your Saver Spot.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted
                )
            }

            SeasonalPrimaryButton(
                onClick = {
                    if (!canPost) return@SeasonalPrimaryButton
                    val effectiveUsual = if (usualPrice >= spotPrice && usualPrice > 0.0) usualPrice else spotPrice
                    onPostSpot(
                        title,
                        category,
                        locationLabel,
                        pinLat,
                        pinLon,
                        effectiveUsual,
                        spotPrice,
                        tips,
                        selectedPhotoUri
                    )
                    onDismiss()
                },
                enabled = canPost,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Publish Saver Spot",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryText
                )
            }
        }
    }
}

/**
 * Tap-anywhere radar map centered on the user's current city (±5.5 km range)
 * so users can visually drop a pin for any spot in any city worldwide.
 */
@Composable
private fun InteractivePinPickerCanvas(
    userLat: Double,
    userLon: Double,
    pinLat: Double,
    pinLon: Double,
    pinColor: Color,
    onPickPin: (Double, Double) -> Unit
) {
    val palette = LocalKiponPalette.current
    val isDark = palette.isDark
    val maxRangeKm = 5.5

    val bg = if (isDark) Color(0xFF0C1624) else Color(0xFFEDF5FA)
    val grid = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF0F172A).copy(alpha = 0.07f)
    val ring = palette.primary.copy(alpha = 0.22f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(0.8.dp, palette.border, RoundedCornerShape(14.dp))
            .pointerInput(userLat, userLon) {
                detectTapGestures { tap ->
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val scaleR = min(cx, cy) * 0.88f
                    val kmEast = ((tap.x - cx) / scaleR) * maxRangeKm
                    val kmNorth = -((tap.y - cy) / scaleR) * maxRangeKm
                    val (newLat, newLon) = DistanceEngine.offsetLatLon(userLat, userLon, kmNorth, kmEast)
                    onPickPin(newLat, newLon)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val scaleR = min(cx, cy) * 0.88f

            val step = 28.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(grid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                y += step
            }

            listOf(0.45f, 0.92f).forEach { frac ->
                drawCircle(
                    color = ring,
                    radius = scaleR * frac,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f))
                )
            }

            val kmNorth = (pinLat - userLat) * 111.0
            val cosLat = cos(userLat * PI / 180.0).coerceAtLeast(0.1)
            val kmEast = (pinLon - userLon) * 111.0 * cosLat

            val px = (cx + ((kmEast / maxRangeKm) * scaleR).toFloat()).coerceIn(14.dp.toPx(), size.width - 14.dp.toPx())
            val py = (cy - ((kmNorth / maxRangeKm) * scaleR).toFloat()).coerceIn(14.dp.toPx(), size.height - 14.dp.toPx())

            drawLine(
                color = palette.primary.copy(alpha = 0.7f),
                start = Offset(cx, cy),
                end = Offset(px, py),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )

            drawCircle(color = Color(0xFF38BDF8).copy(alpha = 0.25f), radius = 11.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = Color(0xFF38BDF8), radius = 3.8.dp.toPx(), center = Offset(cx, cy))

            drawCircle(color = pinColor.copy(alpha = 0.25f), radius = 14.dp.toPx(), center = Offset(px, py))
            drawCircle(color = pinColor, radius = 7.dp.toPx(), center = Offset(px, py))
            drawCircle(color = Color.White, radius = 2.8.dp.toPx(), center = Offset(px, py))
        }

        Text(
            text = "Tap map to adjust pin",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.cardEnd.copy(alpha = 0.85f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
