package com.udhaarpay.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class UdhaarScreenMetrics(
    val horizontalPadding: Dp,
    val maxContentWidth: Dp,
)

@Composable
fun rememberUdhaarScreenMetrics(): UdhaarScreenMetrics {
    val widthDp = LocalConfiguration.current.screenWidthDp

    val horizontalPadding =
        when {
            widthDp < 360 -> 12.dp
            widthDp < 600 -> 16.dp
            widthDp < 840 -> 24.dp
            else -> 32.dp
        }

    // Applies only on larger screens (phones stay unaffected because their width < maxContentWidth).
    val maxContentWidth =
        when {
            widthDp < 900 -> 720.dp
            widthDp < 1_100 -> 800.dp
            else -> 880.dp
        }

    return UdhaarScreenMetrics(
        horizontalPadding = horizontalPadding,
        maxContentWidth = maxContentWidth,
    )
}

@Composable
fun UdhaarResponsiveLayout(
    modifier: Modifier = Modifier,
    verticalPadding: Dp = 12.dp,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable BoxScope.(contentModifier: Modifier) -> Unit,
) {
    val metrics = rememberUdhaarScreenMetrics()
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = metrics.horizontalPadding, vertical = verticalPadding),
        contentAlignment = contentAlignment,
    ) {
        val contentModifier = Modifier.fillMaxSize().widthIn(max = metrics.maxContentWidth)
        content(contentModifier)
    }
}

