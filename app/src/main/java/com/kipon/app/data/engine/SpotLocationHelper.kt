package com.kipon.app.data.engine

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedSpotPlace(
    val latitude: Double,
    val longitude: Double,
    val suggestedLabel: String
)

object SpotLocationHelper {

    private data class BuiltInPlace(
        val keywords: List<String>,
        val label: String,
        val lat: Double,
        val lon: Double
    )

    private val localLandmarks = listOf(
        BuiltInPlace(listOf("dorsu", "davao oriental state university", "main gate", "guang-guang"), "DOrSU Main Gate, Guang-guang, Dahican", 6.9324, 126.2543),
        BuiltInPlace(listOf("public market", "palengke", "mati market"), "Mati City Public Market", 6.9571, 126.2194),
        BuiltInPlace(listOf("baywalk", "mati baywalk", "park"), "Mati Baywalk Park", 6.9498, 126.2145),
        BuiltInPlace(listOf("dahican", "surf", "beach", "ami-han"), "Dahican Beach Road, Mati City", 6.9186, 126.2772),
        BuiltInPlace(listOf("city hall", "capitol", "mati center", "rizal"), "Rizal St. / Mati City Center", 6.9555, 126.2174),
        BuiltInPlace(listOf("bus terminal", "terminal", "mati terminal"), "Mati City Bus Terminal", 6.9590, 126.2135),
        BuiltInPlace(listOf("gaisano", "mall", "gaisano mati"), "Gaisano Grand Mati", 6.9532, 126.2161),
        BuiltInPlace(listOf("subangan", "museum"), "Subangan Museum, Mati City", 6.9522, 126.2116),
        BuiltInPlace(listOf("sleeping dinosaur", "badas"), "Sleeping Dinosaur Viewdeck, Badas", 6.9554, 126.1820)
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    /**
     * Parses pasted Google Maps links (e.g. @6.9324,126.2543 or q=6.9324,126.2543 or !3d6.9324!4d126.2543)
     * or plain "lat, lon" coordinate strings.
     */
    fun parseGoogleMapsLinkOrCoords(raw: String): Pair<Double, Double>? {
        val text = raw.trim()
        if (text.isEmpty()) return null

        val patterns = listOf(
            Regex("""!3d(-?\d{1,2}\.\d+)!4d(-?\d{1,3}\.\d+)"""),
            Regex("""@(-?\d{1,2}\.\d+),(-?\d{1,3}\.\d+)"""),
            Regex("""[?&](?:q|ll|query|destination)=(-?\d{1,2}\.\d+),(-?\d{1,3}\.\d+)"""),
            Regex("""^\s*(-?\d{1,2}\.\d+)\s*,\s*(-?\d{1,3}\.\d+)\s*$""")
        )
        for (regex in patterns) {
            val match = regex.find(text)
            if (match != null) {
                val lat = match.groupValues[1].toDoubleOrNull()
                val lon = match.groupValues[2].toDoubleOrNull()
                if (lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0) {
                    return lat to lon
                }
            }
        }
        return null
    }

    /**
     * Fetches the device's current GPS/network location cleanly without requiring Play Services.
     */
    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentGpsLocation(context: Context): ResolvedSpotPlace? = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) return@withContext null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null

        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }

        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            if (loc != null && (best == null || loc.time > best.time)) {
                best = loc
            }
        }

        // If on API 30+ and last known is missing or older than 2 minutes, request one fresh fix (5s timeout)
        val isFresh = best != null && (System.currentTimeMillis() - best.time) < 120_000L
        if (!isFresh && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && providers.isNotEmpty()) {
            val targetProvider = if (LocationManager.GPS_PROVIDER in providers) {
                LocationManager.GPS_PROVIDER
            } else providers.first()

            val fresh = withTimeoutOrNull(5000L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    val signal = CancellationSignal()
                    cont.invokeOnCancellation { signal.cancel() }
                    runCatching {
                        lm.getCurrentLocation(
                            targetProvider,
                            signal,
                            ContextCompat.getMainExecutor(context)
                        ) { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
            if (fresh != null) best = fresh
        }

        val resolved = best ?: return@withContext null
        val label = reverseGeocodeShortLabel(context, resolved.latitude, resolved.longitude)
            ?: "Current GPS (${String.format(Locale.US, "%.4f, %.4f", resolved.latitude, resolved.longitude)})"
        ResolvedSpotPlace(resolved.latitude, resolved.longitude, label)
    }

    /**
     * Resolves a typed place name, landmark, address, or pasted Google Maps link to exact coordinates.
     */
    suspend fun searchPlaceCoordinates(
        context: Context,
        query: String,
        cityHint: String
    ): ResolvedSpotPlace? = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isEmpty()) return@withContext null

        // 1. Direct coordinates or Google Maps link
        parseGoogleMapsLinkOrCoords(clean)?.let { (lat, lon) ->
            val label = reverseGeocodeShortLabel(context, lat, lon)
                ?: "Pinned Location (${String.format(Locale.US, "%.4f, %.4f", lat, lon)})"
            return@withContext ResolvedSpotPlace(lat, lon, label)
        }

        // 2. Built-in instant local landmark lookup
        val lower = clean.lowercase(Locale.US)
        localLandmarks.firstOrNull { place ->
            place.keywords.any { kw -> lower.contains(kw) || kw.contains(lower) }
        }?.let { match ->
            return@withContext ResolvedSpotPlace(match.lat, match.lon, match.label)
        }

        // 3. Android Geocoder (online street / place resolution)
        if (!Geocoder.isPresent()) return@withContext null
        val fullQuery = if (cityHint.isNotBlank() && !lower.contains(cityHint.lowercase(Locale.US))) {
            "$clean, $cityHint"
        } else clean

        val address = geocodeFirstAddress(context, fullQuery) ?: geocodeFirstAddress(context, clean)
        if (address != null) {
            val formatted = formatAddressLabel(address, fallback = clean)
            return@withContext ResolvedSpotPlace(address.latitude, address.longitude, formatted)
        }
        null
    }

    suspend fun reverseGeocodeShortLabel(context: Context, lat: Double, lon: Double): String? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null
            val geocoder = Geocoder(context, Locale.getDefault())
            val addr: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(3500L) {
                    suspendCancellableCoroutine { cont ->
                        runCatching {
                            geocoder.getFromLocation(lat, lon, 1) { list ->
                                if (cont.isActive) cont.resume(list.firstOrNull())
                            }
                        }.onFailure { if (cont.isActive) cont.resume(null) }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                runCatching { geocoder.getFromLocation(lat, lon, 1)?.firstOrNull() }.getOrNull()
            }
            addr?.let { formatAddressLabel(it, fallback = "") }?.takeIf { it.isNotBlank() }
        }

    private suspend fun geocodeFirstAddress(context: Context, query: String): Address? {
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(4000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocationName(query, 1) { list ->
                            if (cont.isActive) cont.resume(list.firstOrNull())
                        }
                    }.onFailure { if (cont.isActive) cont.resume(null) }
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching { geocoder.getFromLocationName(query, 1)?.firstOrNull() }.getOrNull()
        }
    }

    private fun formatAddressLabel(addr: Address, fallback: String): String {
        val parts = listOfNotNull(
            addr.featureName?.takeIf { it.length > 2 && !it.all { c -> c.isDigit() } },
            addr.thoroughfare,
            addr.subLocality,
            addr.locality
        ).distinct()
        return if (parts.isNotEmpty()) parts.take(3).joinToString(", ") else fallback
    }
}
