package com.example.apk.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ScreenWidthTier {
    COMPACT,  // HP (< 600dp)
    MEDIUM,   // Tablet / iPad / Fold (600dp - 839dp)
    EXPANDED  // Web / Desktop / Layar Lebar (>= 840dp)
}

data class AdaptiveMetrics(
    val tier: ScreenWidthTier,
    val horizontalPadding: Dp,
    val maxContentWidth: Dp,
    val isNarrowPhone: Boolean,
    val useNavigationRail: Boolean
)

@Composable
fun rememberAdaptiveMetrics(maxWidth: Dp): AdaptiveMetrics {
    val tier = when {
        maxWidth < 600.dp -> ScreenWidthTier.COMPACT
        maxWidth < 840.dp -> ScreenWidthTier.MEDIUM
        else -> ScreenWidthTier.EXPANDED
    }
    return AdaptiveMetrics(
        tier = tier,
        horizontalPadding = when {
            maxWidth < 360.dp -> 14.dp
            tier == ScreenWidthTier.COMPACT -> 20.dp
            tier == ScreenWidthTier.MEDIUM -> 28.dp
            else -> 36.dp
        },
        maxContentWidth = when (tier) {
            ScreenWidthTier.COMPACT -> Dp.Unspecified
            ScreenWidthTier.MEDIUM -> 680.dp
            ScreenWidthTier.EXPANDED -> 960.dp
        },
        isNarrowPhone = maxWidth < 360.dp,
        useNavigationRail = tier == ScreenWidthTier.EXPANDED
    )
}

/**
 * Pembungkus utama setiap halaman agar otomatis menyesuaikan ukuran di HP kecil,
 * HP besar, Tablet/iPad, maupun browser Web/Desktop tanpa melar berlebihan.
 */
@Composable
fun ResponsiveScreenContainer(
    modifier: Modifier = Modifier,
    maxWidthOverride: Dp? = null,
    applyHorizontalPadding: Boolean = true,
    content: @Composable ColumnScope.(AdaptiveMetrics) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val metrics = rememberAdaptiveMetrics(maxWidth)
        val capWidth = maxWidthOverride ?: metrics.maxContentWidth
        val widthModifier = if (capWidth != Dp.Unspecified) {
            Modifier.widthIn(max = capWidth).fillMaxWidth()
        } else {
            Modifier.fillMaxWidth()
        }
        val padModifier = if (applyHorizontalPadding) {
            Modifier.padding(horizontal = metrics.horizontalPadding)
        } else {
            Modifier
        }

        Column(
            modifier = widthModifier.then(padModifier)
        ) {
            content(metrics)
        }
    }
}