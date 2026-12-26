package com.magway.keyboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

private val MagwayDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF031424),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = Color.White,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = DarkAccentCyan,
    onTertiary = Color(0xFF041C2B),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackgroundDeep,
    surfaceContainerLow = DarkBackgroundMid,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = Color(0xFF1B2742),
    surfaceContainerHighest = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutline.copy(alpha = 0.72f),
    error = StatusError,
    onError = Color.White,
    errorContainer = Color(0xFF4C1124),
    onErrorContainer = Color(0xFFFECDD3)
)

private val MagwayLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = Color(0xFF581C87),
    tertiary = LightAccentCyanDeep,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutline.copy(alpha = 0.85f),
    error = StatusError,
    onError = Color.White
)

@Composable
fun MagwayAppTheme(
    darkTheme: Boolean = true,
    fontFamily: FontFamily = PadaukFontFamily,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MagwayDarkColorScheme else MagwayLightColorScheme
    val typography = remember(fontFamily) { buildAppTypography(fontFamily) }

    CompositionLocalProvider(LocalKeyboardFontFamily provides fontFamily) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
