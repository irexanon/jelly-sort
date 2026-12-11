package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalReducedMotion = staticCompositionLocalOf { false }

private val JellyColorScheme = darkColorScheme(
    primary = PrimaryAmethyst,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainerAmethyst,
    onPrimaryContainer = OnPrimaryContainerAmethyst,
    secondary = CandyGreen,
    onSecondary = Color.White,
    secondaryContainer = CandyGreenTop,
    onSecondaryContainer = RoyalDeep,
    tertiary = CandyAmberTop,
    onTertiary = OnCandyAmber,
    background = RoyalBackdrop,
    onBackground = CreamWell,
    surface = CreamWell,
    onSurface = OnCreamWell,
    surfaceVariant = SurfaceVariantLavender,
    onSurfaceVariant = OnSurfaceVariantMuted,
    error = CandyRed,
    onError = Color.White,
    outline = RoyalRim
)

@Composable
fun JellySortTheme(
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        MaterialTheme(
            colorScheme = JellyColorScheme,
            typography = JellyTypography,
            content = content
        )
    }
}
