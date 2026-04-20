package com.udhaarpay.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun UdhaarCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 18.dp,
    shadowElevation: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            colors.primary.copy(alpha = 0.55f),
            colors.tertiary.copy(alpha = 0.35f),
        ),
    )
    Surface(
        modifier = modifier
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        shape = shape,
        tonalElevation = 2.dp,
        shadowElevation = shadowElevation,
        color = colors.surfaceVariant.copy(alpha = 0.92f),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

