package com.example.ui.theme

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AdaptiveWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

@Immutable
data class AdaptiveSpec(
    val maxWidth: Dp = 400.dp,
    val maxHeight: Dp = 800.dp,
    val widthClass: AdaptiveWidthClass = AdaptiveWidthClass.COMPACT
) {
    val isCompact: Boolean get() = widthClass == AdaptiveWidthClass.COMPACT
    val isMediumOrLarger: Boolean get() = widthClass != AdaptiveWidthClass.COMPACT
    val isExpanded: Boolean get() = widthClass == AdaptiveWidthClass.EXPANDED

    val isNarrowPhone: Boolean get() = maxWidth < 360.dp
    val isShortHeight: Boolean get() = maxHeight < 640.dp
    val isVeryShortHeight: Boolean get() = maxHeight < 500.dp
    val isLandscape: Boolean get() = maxWidth > maxHeight

    val useNavigationRail: Boolean get() = widthClass != AdaptiveWidthClass.COMPACT || (isLandscape && maxWidth >= 560.dp)
    val useLandscapeGameplaySplit: Boolean get() = isLandscape && maxWidth >= 540.dp && maxHeight < 700.dp
    val shopColumns: Int get() = if (maxWidth >= 600.dp) 2 else 1
    val eventsTwoPane: Boolean get() = maxWidth >= 700.dp

    val screenHorizontalPadding: Dp
        get() = when {
            isNarrowPhone -> 10.dp
            widthClass == AdaptiveWidthClass.COMPACT -> 14.dp
            widthClass == AdaptiveWidthClass.MEDIUM -> 22.dp
            else -> 28.dp
        }

    val contentMaxWidth: Dp
        get() = when (widthClass) {
            AdaptiveWidthClass.COMPACT -> 560.dp
            AdaptiveWidthClass.MEDIUM -> 780.dp
            AdaptiveWidthClass.EXPANDED -> 1040.dp
        }

    val modalMaxWidth: Dp
        get() = when {
            isLandscape && isVeryShortHeight -> (maxWidth * 0.78f).coerceIn(420.dp, 580.dp)
            widthClass == AdaptiveWidthClass.COMPACT -> 440.dp
            else -> 520.dp
        }

    val modalVerticalPadding: Dp
        get() = if (isVeryShortHeight) 10.dp else if (isShortHeight) 14.dp else 22.dp

    val modalHeaderVerticalPadding: Dp
        get() = if (isVeryShortHeight) 10.dp else if (isShortHeight) 12.dp else 15.dp

    val modalTitleFontSize: TextUnit
        get() = if (isNarrowPhone || isVeryShortHeight) 21.sp else 25.sp

    val heroIllustrationSize: Dp
        get() = when {
            isVeryShortHeight -> 104.dp
            isShortHeight -> 144.dp
            isNarrowPhone -> 156.dp
            widthClass != AdaptiveWidthClass.COMPACT -> 220.dp
            else -> 196.dp
        }

    val splashLogoSize: Dp
        get() = when {
            isVeryShortHeight -> 96.dp
            isShortHeight -> 126.dp
            isNarrowPhone -> 136.dp
            widthClass != AdaptiveWidthClass.COMPACT -> 192.dp
            else -> 164.dp
        }

    fun sagaWaveAmplitude(availableWidth: Dp): Dp {
        return (availableWidth * 0.22f).coerceIn(44.dp, 128.dp)
    }
}

val LocalAdaptiveSpec = staticCompositionLocalOf { AdaptiveSpec() }

@Composable
fun ProvideAdaptiveSpec(content: @Composable () -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wClass = when {
            maxWidth >= 840.dp -> AdaptiveWidthClass.EXPANDED
            maxWidth >= 600.dp -> AdaptiveWidthClass.MEDIUM
            else -> AdaptiveWidthClass.COMPACT
        }
        val spec = AdaptiveSpec(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            widthClass = wClass
        )
        CompositionLocalProvider(LocalAdaptiveSpec provides spec) {
            content()
        }
    }
}
