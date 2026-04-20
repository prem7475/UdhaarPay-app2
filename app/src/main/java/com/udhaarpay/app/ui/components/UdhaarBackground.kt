package com.udhaarpay.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize

@Composable
fun UdhaarBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val base = Brush.verticalGradient(
                    colors = listOf(colors.background, colors.surface),
                    startY = 0f,
                    endY = size.height,
                )
                val glow = Brush.radialGradient(
                    colors = listOf(
                        colors.primary.copy(alpha = 0.22f),
                        Color.Transparent,
                    ),
                    center = Offset(x = size.width * 0.15f, y = 0f),
                    radius = size.width * 1.15f,
                )
                val glow2 = Brush.radialGradient(
                    colors = listOf(
                        colors.tertiary.copy(alpha = 0.12f),
                        Color.Transparent,
                    ),
                    center = Offset(x = size.width * 0.9f, y = size.height * 0.25f),
                    radius = size.width * 0.95f,
                )
                onDrawBehind {
                    drawRect(base)
                    drawRect(glow)
                    drawRect(glow2)
                }
            },
        content = content,
    )
}

