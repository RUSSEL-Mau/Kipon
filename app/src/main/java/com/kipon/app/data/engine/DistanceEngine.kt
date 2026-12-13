package com.kipon.app.data.engine

import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class SpotDistanceInfo(
    val distanceKm: Double,
    val formattedDistance: String,
    val bearingDeg: Double,
    val cardinalDirection: String,
    val estimatedWalkMin: Int,
    val estimatedRideMin: Int
) {
    fun travelSummary(): String = if (distanceKm < 1.2) {
        "$formattedDistance · ~$estimatedWalkMin min walk"
    } else {
        "$formattedDistance · ~$estimatedRideMin min ride"
    }
}

object DistanceEngine {
    private const val EARTH_RADIUS_KM = 6371.0

    fun compute(
        fromLat: Double,
        fromLon: Double,
        toLat: Double,
        toLon: Double
    ): SpotDistanceInfo {
        val dLat = Math.toRadians(toLat - fromLat)
        val dLon = Math.toRadians(toLon - fromLon)
        val lat1 = Math.toRadians(fromLat)
        val lat2 = Math.toRadians(toLat)

        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(lat1) * cos(lat2) * sin(dLon / 2.0) * sin(dLon / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        val km = EARTH_RADIUS_KM * c

        // Bearing from user to spot (0° = North, 90° = East, 180° = South, 270° = West)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0)

        val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val cardinal = directions[((bearing + 22.5) / 45.0).toInt() % 8]

        val formatted = when {
            km < 1.0 -> "${max(50, (km * 1000.0).roundToInt())} m"
            km < 100.0 -> String.format(Locale.US, "%.1f km", km)
            else -> "${km.roundToInt()} km"
        }

        // Typical walk speed ~4.8 km/h; tricycle/city ride ~20 km/h
        val walkMin = max(1, ((km / 4.8) * 60.0).roundToInt())
        val rideMin = max(1, ((km / 20.0) * 60.0).roundToInt())

        return SpotDistanceInfo(
            distanceKm = km,
            formattedDistance = formatted,
            bearingDeg = bearing,
            cardinalDirection = cardinal,
            estimatedWalkMin = walkMin,
            estimatedRideMin = rideMin
        )
    }

    /**
     * Converts a bearing + distance offset in km from a base coordinate into new lat/lon.
     */
    fun offsetLatLon(baseLat: Double, baseLon: Double, kmNorth: Double, kmEast: Double): Pair<Double, Double> {
        val newLat = baseLat + (kmNorth / 111.0)
        val cosLat = cos(baseLat * PI / 180.0).coerceAtLeast(0.1)
        val newLon = baseLon + (kmEast / (111.0 * cosLat))
        return newLat to newLon
    }
}
