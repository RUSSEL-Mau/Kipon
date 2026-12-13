package com.kipon.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.kipon.app.data.engine.SeasonId

val LocalKiponPalette = staticCompositionLocalOf {
    SeasonalPalettes.forSeason(SeasonId.CHRISTMAS, isDark = true)
}

@Composable
fun KiponTheme(
    seasonId: SeasonId,
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    val palette = SeasonalPalettes.forSeason(seasonId, isDark)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.primaryText,
            secondary = palette.secondary,
            background = palette.background,
            onBackground = palette.heading,
            surface = palette.cardStart,
            onSurface = palette.heading,
            surfaceVariant = palette.cardSubtle,
            onSurfaceVariant = palette.muted,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.primaryText,
            secondary = palette.secondary,
            background = palette.background,
            onBackground = palette.heading,
            surface = palette.cardStart,
            onSurface = palette.heading,
            surfaceVariant = palette.cardSubtle,
            onSurfaceVariant = palette.muted,
            outline = palette.border
        )
    }

    CompositionLocalProvider(LocalKiponPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KiponTypography,
            content = content
        )
    }
}
