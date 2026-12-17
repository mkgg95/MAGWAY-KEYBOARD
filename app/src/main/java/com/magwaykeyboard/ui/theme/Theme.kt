package com.magwaykeyboard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MagwayDarkColorScheme = darkColorScheme(
    primary = LiquidCyan,
    onPrimary = Color(0xFF04131E),
    primaryContainer = LiquidCyanContainer,
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = WarmGold,
    onSecondary = Color(0xFF1F1200),
    tertiary = EmeraldMint,
    background = ObsidianBg,
    onBackground = SlateText,
    surface = ObsidianSurface,
    onSurface = SlateText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = GlassBorder
)

private val MagwayLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF082F49),
    secondary = WarmGold,
    onSecondary = Color.White,
    tertiary = EmeraldMint,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0x220F172A)
)

@Composable
fun MagwayAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MagwayDarkColorScheme else MagwayLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
