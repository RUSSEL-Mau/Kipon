package com.kipon.app.ui.modals

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.kipon.app.data.engine.DistanceEngine
import com.kipon.app.data.engine.SpotDistanceInfo
import com.kipon.app.data.engine.SpotLocationHelper
import com.kipon.app.data.model.SaverSpot
import com.kipon.app.data.model.SpotCategory
import com.kipon.app.data.model.UserLocation
import com.kipon.app.ui.components.MoneyFormatters
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private fun spotHexColor(category: SpotCategory): String = when (category) {
    SpotCategory.FOOD -> "#F59E0B"
    SpotCategory.COMMUTE -> "#0EA5E9"
    SpotCategory.GROCERIES -> "#10B981"
    SpotCategory.SCHOOL -> "#8B5CF6"
    SpotCategory.BILLS -> "#F43F5E"
    SpotCategory.LEISURE -> "#14B8A6"
    SpotCategory.OTHER -> "#64748B"
}

/**
 * Generates self-contained interactive Leaflet HTML using CartoDB Fastly CDN tiles
 * (zero 403 blocking on Android WebView), Esri Satellite layer toggle,
 * OSRM real-road routing with automatic offline dashed fallback, and clickable pins.
 */
internal fun buildInteractiveMapHtml(
    userLat: Double,
    userLon: Double,
    userLabel: String,
    spots: List<SaverSpot>,
    selectedSpotId: String?,
    currencySymbol: String,
    isDark: Boolean,
    isSatellite: Boolean
): String {
    val spotsJson = JSONArray().apply {
        spots.forEach { s ->
            put(
                JSONObject().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("landmark", s.locationLabel)
                    put("lat", s.latitude)
                    put("lon", s.longitude)
                    put("price", MoneyFormatters.formatShortMoney(s.spotPrice, currencySymbol))
                    put("color", spotHexColor(s.category))
                    put("verified", s.isVerifiedDeal)
                }
            )
        }
    }.toString()

    val safeUser = JSONObject.quote(userLabel)
    val safeSelectedId = if (selectedSpotId != null) JSONObject.quote(selectedSpotId) else "null"
    val bgHex = if (isDark) "#0B1522" else "#E9F3FA"

    val streetTileUrl = if (isDark) {
        "https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}@2x.png"
    } else {
        "https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}@2x.png"
    }
    val satTileUrl = "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"

    return """
    <!DOCTYPE html>
    <html>
    <head>
      <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
      <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css" />
      <script src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js"></script>
      <style>
        html, body, #map { height: 100%; width: 100%; margin: 0; padding: 0; background: $bgHex; font-family: -apple-system, BlinkMacSystemFont, sans-serif; }
        .leaflet-control-attribution { font-size: 9px !important; opacity: 0.65; }
        .kipon-pin {
          display: flex; align-items: center; justify-content: center;
          padding: 3px 8px; border-radius: 999px; color: #fff; font-weight: 700;
          font-size: 11px; white-space: nowrap; border: 2px solid #fff;
          box-shadow: 0 3px 10px rgba(0,0,0,0.38);
          transform: translate(-50%, -50%);
        }
        .kipon-pin.active { transform: translate(-50%, -50%) scale(1.16); border-width: 2.5px; z-index: 900 !important; }
        .you-dot {
          width: 16px; height: 16px; border-radius: 50%;
          background: #38BDF8; border: 3px solid #fff;
          box-shadow: 0 0 0 7px rgba(56,189,248,0.28);
        }
        #offline-msg {
          display: none; position: fixed; inset: 0; align-items: center; justify-content: center;
          color: #94A3B8; font-size: 13px; text-align: center; padding: 20px;
        }
      </style>
    </head>
    <body>
      <div id="map"></div>
      <div id="offline-msg">Map tiles need an internet connection.<br/>Switch to Offline Radar or check Wi-Fi.</div>
      <script>
        (function() {
          if (typeof L === 'undefined') {
            document.getElementById('offline-msg').style.display = 'flex';
            return;
          }

          var userPt = [$userLat, $userLon];
          var userLabel = $safeUser;
          var spots = $spotsJson;
          var activeId = $safeSelectedId;

          var map = L.map('map', { zoomControl: true }).setView(userPt, 14);

          var streetLayer = L.tileLayer('$streetTileUrl', {
            maxZoom: 19,
            subdomains: 'abcd',
            attribution: '&copy; OSM &copy; CARTO'
          });
          var satLayer = L.tileLayer('$satTileUrl', {
            maxZoom: 18,
            attribution: '&copy; Esri'
          });

          var currentIsSat = ${if (isSatellite) "true" else "false"};
          (currentIsSat ? satLayer : streetLayer).addTo(map);

          var youIcon = L.divIcon({ className: '', html: '<div class="you-dot"></div>', iconSize: [16, 16], iconAnchor: [8, 8] });
          var userMarker = L.marker(userPt, { icon: youIcon, zIndexOffset: 500 })
            .addTo(map)
            .bindTooltip('You (' + userLabel + ')', { direction: 'top' });

          var routeLayer = null;
          var markers = {};

          function drawRouteTo(spot) {
            if (!spot) return;
            if (routeLayer) { map.removeLayer(routeLayer); routeLayer = null; }
            var destPt = [spot.lat, spot.lon];
            // Instant fallback dashed line
            routeLayer = L.polyline([userPt, destPt], {
              color: spot.color, weight: 3.5, dashArray: '8, 7', opacity: 0.9
            }).addTo(map);

            // Try real road geometry via OSRM
            var osrmUrl = 'https://router.project-osrm.org/route/v1/driving/'
              + userPt[1] + ',' + userPt[0] + ';' + spot.lon + ',' + spot.lat
              + '?overview=full&geometries=geojson';

            fetch(osrmUrl)
              .then(function(r) { return r.ok ? r.json() : null; })
              .then(function(data) {
                if (data && data.routes && data.routes.length > 0) {
                  var coords = data.routes[0].geometry.coordinates.map(function(c) { return [c[1], c[0]]; });
                  if (routeLayer) map.removeLayer(routeLayer);
                  routeLayer = L.polyline(coords, {
                    color: spot.color, weight: 4.5, opacity: 0.92, lineJoin: 'round'
                  }).addTo(map);
                }
              })
              .catch(function() {});
          }

          function renderSpots() {
            var boundsPts = [userPt];
            var activeSpot = null;

            spots.forEach(function(s) {
              var isSel = activeId && s.id === activeId;
              if (isSel) activeSpot = s;
              boundsPts.push([s.lat, s.lon]);

              var badge = (s.verified ? '✓ ' : '') + s.price;
              var pinIcon = L.divIcon({
                className: '',
                html: '<div class="kipon-pin ' + (isSel ? 'active' : '') + '" style="background:' + s.color + ';">' + badge + '</div>',
                iconSize: [0, 0]
              });

              var m = L.marker([s.lat, s.lon], { icon: pinIcon, zIndexOffset: isSel ? 1000 : 200 })
                .addTo(map)
                .bindPopup('<b>' + s.title + '</b><br/><span style="color:#64748b;font-size:12px;">' + s.landmark + '</span><br/><b style="color:' + s.color + ';">' + s.price + '</b>');

              m.on('click', function() {
                activeId = s.id;
                drawRouteTo(s);
                if (window.KiponMapBridge && window.KiponMapBridge.onSpotSelected) {
                  window.KiponMapBridge.onSpotSelected(s.id);
                }
              });

              markers[s.id] = m;
            });

            if (activeSpot) {
              drawRouteTo(activeSpot);
              var b = L.latLngBounds([userPt, [activeSpot.lat, activeSpot.lon]]);
              map.fitBounds(b, { padding: [52, 52], maxZoom: 16 });
              if (markers[activeSpot.id]) markers[activeSpot.id].openPopup();
            } else if (boundsPts.length > 1) {
              map.fitBounds(L.latLngBounds(boundsPts), { padding: [46, 46], maxZoom: 15 });
            }
          }

          renderSpots();

          window.kiponSetSatellite = function(sat) {
            if (sat === currentIsSat) return;
            currentIsSat = sat;
            if (sat) {
              map.removeLayer(streetLayer);
              satLayer.addTo(map);
            } else {
              map.removeLayer(satLayer);
              streetLayer.addTo(map);
            }
          };

          window.kiponUpdateUser = function(lat, lon, label) {
            userPt = [lat, lon];
            userMarker.setLatLng(userPt);
            userMarker.setTooltipContent('You (' + label + ')');
            var activeSpot = spots.find(function(s) { return s.id === activeId; });
            if (activeSpot) {
              drawRouteTo(activeSpot);
              map.fitBounds(L.latLngBounds([userPt, [activeSpot.lat, activeSpot.lon]]), { padding: [52, 52], maxZoom: 16 });
            } else {
              map.setView(userPt, 14);
            }
          };

          window.kiponRecenter = function() {
            var activeSpot = spots.find(function(s) { return s.id === activeId; });
            if (activeSpot) {
              map.fitBounds(L.latLngBounds([userPt, [activeSpot.lat, activeSpot.lon]]), { padding: [52, 52], maxZoom: 16 });
            } else {
              var pts = [userPt].concat(spots.map(function(s) { return [s.lat, s.lon]; }));
              map.fitBounds(L.latLngBounds(pts), { padding: [46, 46], maxZoom: 15 });
            }
          };
        })();
      </script>
    </body>
    </html>
    """.trimIndent()
}

private class KiponMapJsBridge(
    private val onSelectSpot: (String) -> Unit
) {
    @JavascriptInterface
    fun onSpotSelected(spotId: String) {
        onSelectSpot(spotId)
    }
}

/**
 * Full-screen interactive map viewer for either:
 * - A single clicked Saver Spot (with road route, distance, photo, and directions), OR
 * - All Saver Spots simultaneously (tap any pin on the map to inspect its price, photo & distance!).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FullScreenSpotMapDialog(
    spots: List<SaverSpot>,
    initialSpotId: String?,
    userLocation: UserLocation,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onOpenSpotDetails: ((SaverSpot) -> Unit)? = null,
    onShowMessage: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSpotId by remember(initialSpotId) {
        mutableStateOf(initialSpotId ?: spots.firstOrNull()?.id)
    }
    var originLat by remember(userLocation.latitude) { mutableDoubleStateOf(userLocation.latitude) }
    var originLon by remember(userLocation.longitude) { mutableDoubleStateOf(userLocation.longitude) }
    var originLabel by remember(userLocation.cityName) { mutableStateOf(userLocation.cityName) }
    var isSatellite by remember { mutableStateOf(false) }
    var isLocatingGps by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val selectedSpot = remember(selectedSpotId, spots) {
        spots.firstOrNull { it.id == selectedSpotId } ?: spots.firstOrNull()
    }

    val distanceInfo: SpotDistanceInfo? = remember(originLat, originLon, selectedSpot) {
        selectedSpot?.let { s ->
            DistanceEngine.compute(originLat, originLon, s.latitude, s.longitude)
        }
    }

    val initialHtml = remember(spots.size, initialSpotId, palette.isDark) {
        buildInteractiveMapHtml(
            userLat = originLat,
            userLon = originLon,
            userLabel = originLabel,
            spots = spots,
            selectedSpotId = selectedSpotId,
            currencySymbol = currencySymbol,
            isDark = palette.isDark,
            isSatellite = isSatellite
        )
    }

    val captureLiveGps: () -> Unit = {
        scope.launch {
            isLocatingGps = true
            val gps = SpotLocationHelper.fetchCurrentGpsLocation(context)
            isLocatingGps = false
            if (gps != null) {
                originLat = gps.latitude
                originLon = gps.longitude
                originLabel = "Live GPS"
                val safeLabel = JSONObject.quote("Live GPS")
                webViewRef?.evaluateJavascript(
                    "window.kiponUpdateUser(${gps.latitude}, ${gps.longitude}, $safeLabel);",
                    null
                )
                onShowMessage("Map updated to your live GPS location")
            } else {
                onShowMessage("Could not get GPS signal. Using ${userLocation.cityName}.")
            }
        }
    }

    val gpsPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) captureLiveGps() else onShowMessage("Location permission needed for Live GPS.")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (palette.isDark) Color(0xFF0B1522) else Color(0xFFE9F3FA))
        ) {
            // Full-Screen Interactive Leaflet Map
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.userAgentString = "KiponBudgetApp/1.0 (Android; contact: russel.toroctocon@dorsu.edu.ph)"
                        webViewClient = WebViewClient()
                        addJavascriptInterface(
                            KiponMapJsBridge { id ->
                                post { selectedSpotId = id }
                            },
                            "KiponMapBridge"
                        )
                        loadDataWithBaseURL("https://kipon.app", initialHtml, "text/html", "UTF-8", null)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Top Floating Toolbar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Close + Title pill
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .clip(CircleShape)
                        .background(palette.cardEnd.copy(alpha = 0.94f))
                        .border(0.8.dp, palette.border, CircleShape)
                        .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(palette.cardSubtle)
                            .clickable(role = Role.Button, onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close map", tint = palette.heading, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (spots.size > 1) "Saver Spots Map (${spots.size})" else selectedSpot?.title ?: "Spot Map",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.heading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Origin: $originLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted,
                            maxLines = 1
                        )
                    }
                }

                // Right map action pills (Satellite toggle + Live GPS)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isSatellite) palette.primary else palette.cardEnd.copy(alpha = 0.94f))
                            .border(0.8.dp, if (isSatellite) palette.primary else palette.border, CircleShape)
                            .clickable(role = Role.Button) {
                                isSatellite = !isSatellite
                                webViewRef?.evaluateJavascript("window.kiponSetSatellite($isSatellite);", null)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSatellite) Icons.Rounded.Layers else Icons.Rounded.SatelliteAlt,
                            contentDescription = "Toggle Satellite Map",
                            tint = if (isSatellite) palette.primaryText else palette.heading,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(palette.cardEnd.copy(alpha = 0.94f))
                            .border(0.8.dp, palette.border, CircleShape)
                            .clickable(enabled = !isLocatingGps, role = Role.Button) {
                                if (SpotLocationHelper.hasLocationPermission(context)) {
                                    captureLiveGps()
                                } else {
                                    gpsPermLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLocatingGps) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.primary)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "Use my live GPS",
                                tint = palette.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Floating Active Spot Card
            if (selectedSpot != null && distanceInfo != null) {
                val photoFile = remember(selectedSpot.photoUri) {
                    selectedSpot.photoUri?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(14.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(palette.cardEnd.copy(alpha = 0.97f))
                        .border(1.dp, palette.heroBorder, RoundedCornerShape(22.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (photoFile != null) {
                            AsyncImage(
                                model = photoFile,
                                contentDescription = selectedSpot.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(0.8.dp, palette.border, RoundedCornerShape(14.dp))
                            )
                        } else {
                            SpotCategoryIconBox(category = selectedSpot.category, size = 48.dp)
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = selectedSpot.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.heading,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (selectedSpot.isVerifiedDeal) {
                                    Icon(Icons.Rounded.Verified, null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(
                                text = selectedSpot.locationLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.NearMe, null, tint = palette.primary, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "${distanceInfo.formattedDistance} ${distanceInfo.cardinalDirection} · ~${distanceInfo.estimatedRideMin}m ride · ~${distanceInfo.estimatedWalkMin}m walk",
                                    style = KiponMonoStyles.caption,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.primary,
                                    maxLines = 1
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = MoneyFormatters.formatShortMoney(selectedSpot.spotPrice, currencySymbol),
                                style = KiponMonoStyles.metricMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.heading
                            )
                            if (selectedSpot.usualPrice > selectedSpot.spotPrice) {
                                Text(
                                    text = MoneyFormatters.formatShortMoney(selectedSpot.usualPrice, currencySymbol),
                                    style = KiponMonoStyles.caption.copy(textDecoration = TextDecoration.LineThrough),
                                    color = palette.muted
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeasonalPrimaryButton(
                            onClick = {
                                val navUri = Uri.parse(
                                    "https://www.google.com/maps/dir/?api=1&origin=$originLat,$originLon&destination=${selectedSpot.latitude},${selectedSpot.longitude}&travelmode=driving"
                                )
                                val geoUri = Uri.parse(
                                    "geo:${selectedSpot.latitude},${selectedSpot.longitude}?q=${selectedSpot.latitude},${selectedSpot.longitude}(${Uri.encode(selectedSpot.title)})"
                                )
                                val ok = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, navUri)) }.isSuccess ||
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }.isSuccess
                                if (!ok) onShowMessage("No maps or browser app installed.")
                            },
                            minHeight = 44.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Icon(Icons.Rounded.Directions, null, tint = palette.primaryText, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Get Directions",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryText
                            )
                        }

                        if (onOpenSpotDetails != null) {
                            Box(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.cardSubtle)
                                    .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Button) {
                                        onDismiss()
                                        onOpenSpotDetails(selectedSpot)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Full Details",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.heading
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(0.8f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.cardSubtle)
                                    .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Button) {
                                        webViewRef?.evaluateJavascript("window.kiponRecenter();", null)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Recenter",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.heading
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandMapChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalKiponPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.cardEnd.copy(alpha = 0.94f))
            .border(0.8.dp, palette.border, RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.OpenInFull,
            contentDescription = "Open full screen map",
            tint = palette.primary,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "Full Map",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = palette.heading
        )
    }
}
