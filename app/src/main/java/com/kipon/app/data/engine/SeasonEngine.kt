package com.kipon.app.data.engine

import com.kipon.app.data.model.UserLocation
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.TimeZone

enum class SeasonId(
    val displayName: String,
    val shortLabel: String,
    val tagline: String,
    val dateRuleSummary: String
) {
    CHRISTMAS(
        displayName = "December Festive",
        shortLabel = "Festive Season",
        tagline = "Holiday warmth & year-end budget clarity across every celebration.",
        dateRuleSummary = "Active worldwide throughout December"
    ),
    SPRING(
        displayName = "Spring Bloom",
        shortLabel = "Spring",
        tagline = "Fresh sakura breezes and balanced daily momentum.",
        dateRuleSummary = "Mar–May (Northern) · Sep–Nov (Southern)"
    ),
    SUMMER(
        displayName = "Summer Coast",
        shortLabel = "Summer",
        tagline = "Sunlit coastal horizons and steady allowance pacing.",
        dateRuleSummary = "Jun–Aug (Northern) · Jan–Feb (Southern)"
    ),
    AUTUMN(
        displayName = "Autumn Harvest",
        shortLabel = "Autumn",
        tagline = "Amber harvest calm and crisp cycle discipline.",
        dateRuleSummary = "Sep–Nov (Northern) · Mar–May (Southern)"
    ),
    WINTER(
        displayName = "Winter Clarity",
        shortLabel = "Winter",
        tagline = "Aurora-lit focus and crystal-clear savings control.",
        dateRuleSummary = "Jan–Feb (Northern) · Jun–Aug (Southern)"
    )
}

enum class Hemisphere(val label: String) {
    NORTHERN("Northern Hemisphere"),
    SOUTHERN("Southern Hemisphere")
}

object SeasonEngine {

    fun resolveHemisphere(latitude: Double): Hemisphere =
        if (latitude < 0.0) Hemisphere.SOUTHERN else Hemisphere.NORTHERN

    /**
     * Automatically derives SeasonId from live calendar date + selected city latitude.
     * No manual season override is permitted.
     * - All of December worldwide -> CHRISTMAS
     * - Northern (lat >= 0): Mar–May SPRING, Jun–Aug SUMMER, Sep–Nov AUTUMN, Jan–Feb WINTER
     * - Southern (lat < 0): Sep–Nov SPRING, Jan–Feb SUMMER, Mar–May AUTUMN, Jun–Aug WINTER
     */
    fun detectAutomaticSeason(date: LocalDate = LocalDate.now(), latitude: Double): SeasonId {
        if (date.month == Month.DECEMBER) return SeasonId.CHRISTMAS

        val hemisphere = resolveHemisphere(latitude)
        val m = date.monthValue // 1..12

        return if (hemisphere == Hemisphere.NORTHERN) {
            when (m) {
                in 3..5 -> SeasonId.SPRING
                in 6..8 -> SeasonId.SUMMER
                in 9..11 -> SeasonId.AUTUMN
                else -> SeasonId.WINTER
            }
        } else {
            when (m) {
                in 9..11 -> SeasonId.SPRING
                1, 2 -> SeasonId.SUMMER
                in 3..5 -> SeasonId.AUTUMN
                else -> SeasonId.WINTER
            }
        }
    }

    fun regionNote(season: SeasonId, latitude: Double): String =
        if (season == SeasonId.CHRISTMAS) "Worldwide December"
        else resolveHemisphere(latitude).label

    fun formatLiveDate(date: LocalDate = LocalDate.now()): String {
        val formatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())
        return date.format(formatter)
    }

    fun detectLocationFromTimezone(): UserLocation {
        val tzId = TimeZone.getDefault().id
        return when {
            tzId.startsWith("Australia/Melbourne") -> UserLocation("AU", "Australia", "Victoria", "Melbourne", -37.8136, 144.9631)
            tzId.startsWith("Australia/") -> UserLocation("AU", "Australia", "New South Wales", "Sydney", -33.8688, 151.2093)
            tzId.startsWith("Pacific/Auckland") -> UserLocation("NZ", "New Zealand", "Auckland", "Auckland", -36.8485, 174.7633)
            tzId.startsWith("Asia/Tokyo") -> UserLocation("JP", "Japan", "Tokyo", "Tokyo", 35.6762, 139.6503)
            tzId.startsWith("Asia/Seoul") -> UserLocation("KR", "South Korea", "Seoul", "Seoul", 37.5665, 126.9780)
            tzId.startsWith("Asia/Singapore") -> UserLocation("SG", "Singapore", "Central Singapore", "Singapore", 1.3521, 103.8198)
            tzId.startsWith("America/New_York") -> UserLocation("US", "United States", "New York", "New York City", 40.7128, -74.0060)
            tzId.startsWith("America/Los_Angeles") -> UserLocation("US", "United States", "California", "Los Angeles", 34.0522, -118.2437)
            tzId.startsWith("America/Sao_Paulo") -> UserLocation("BR", "Brazil", "São Paulo", "São Paulo", -23.5505, -46.6333)
            tzId.startsWith("America/Argentina") -> UserLocation("AR", "Argentina", "Buenos Aires", "Buenos Aires", -34.6037, -58.3816)
            tzId.startsWith("Europe/London") -> UserLocation("GB", "United Kingdom", "England", "London", 51.5072, -0.1276)
            tzId.startsWith("Europe/") -> UserLocation("FR", "France", "Île-de-France", "Paris", 48.8566, 2.3522)
            tzId.startsWith("Africa/Johannesburg") -> UserLocation("ZA", "South Africa", "Gauteng", "Johannesburg", -26.2041, 28.0473)
            else -> UserLocation("PH", "Philippines", "Davao Oriental", "Mati", 6.9551, 126.2166)
        }
    }
}
