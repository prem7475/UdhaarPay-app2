package com.udhaarpay.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = UdhaarPrimary,
    onPrimary = UdhaarTextPrimary,
    primaryContainer = UdhaarPrimaryDeep,
    onPrimaryContainer = UdhaarTextPrimary,
    secondary = UdhaarSecondary,
    onSecondary = UdhaarNavy950,
    tertiary = UdhaarTertiary,
    onTertiary = UdhaarNavy950,
    background = UdhaarNavy950,
    onBackground = UdhaarTextPrimary,
    surface = UdhaarNavy900,
    onSurface = UdhaarTextPrimary,
    surfaceVariant = UdhaarNavy850,
    onSurfaceVariant = UdhaarTextSecondary,
    outline = UdhaarOutline,
    error = UdhaarError,
    onError = UdhaarTextPrimary,
)

private val LightColorScheme = lightColorScheme(
    primary = UdhaarPrimaryDeep,
    onPrimary = UdhaarTextPrimary,
    secondary = UdhaarSecondary,
    onSecondary = UdhaarNavy950,
    tertiary = UdhaarTertiary,
    onTertiary = UdhaarNavy950,
)

@Composable
fun UdhaarPayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) DarkColorScheme else LightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = UdhaarTypography,
        shapes = UdhaarShapes,
        content = content,
    )
}

