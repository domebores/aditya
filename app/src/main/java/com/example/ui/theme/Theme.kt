package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = BentoPrimary,
    onPrimary = BentoBg,
    primaryContainer = BentoPrimaryContainer,
    onPrimaryContainer = BentoOnPrimaryContainer,
    secondary = BentoSecondary,
    onSecondary = BentoBg,
    secondaryContainer = BentoSecondaryContainer,
    onSecondaryContainer = BentoOnSecondaryContainer,
    tertiary = BentoTertiary,
    tertiaryContainer = BentoTertiaryContainer,
    background = BentoBg,
    surface = BentoBg,
    onBackground = BentoDarkText,
    onSurface = BentoDarkText,
    surfaceVariant = BentoGrayContainer,
    onSurfaceVariant = BentoOnGrayContainer,
    outline = BentoOutline,
    error = BentoWarning
)

private val DarkColorScheme = darkColorScheme(
    primary = BentoPrimaryContainer,
    onPrimary = BentoOnPrimaryContainer,
    primaryContainer = BentoPrimary,
    onPrimaryContainer = BentoBg,
    secondary = BentoSecondaryContainer,
    onSecondary = BentoOnSecondaryContainer,
    secondaryContainer = BentoSecondary,
    onSecondaryContainer = BentoBg,
    tertiary = BentoTertiaryContainer,
    tertiaryContainer = BentoTertiary,
    background = BentoDark,
    surface = BentoDark,
    onBackground = BentoBg,
    onSurface = BentoBg,
    surfaceVariant = BentoOnGrayContainer,
    onSurfaceVariant = BentoGrayContainer,
    outline = BentoOutline,
    error = BentoWarning
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set default dynamicColor to false to prioritize our design theme's colors
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
