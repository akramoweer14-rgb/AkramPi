package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PiDarkColorScheme = darkColorScheme(
    primary = AmethystLight,
    onPrimary = OnDarkPrimary,
    primaryContainer = AmethystContainerDark,
    onPrimaryContainer = AmethystLight,
    secondary = PiGoldBright,
    onSecondary = Color(0xFF281700),
    secondaryContainer = PiGoldContainerDark,
    onSecondaryContainer = PiGoldBright,
    tertiary = VerifiedTealBright,
    onTertiary = Color(0xFF002420),
    tertiaryContainer = VerifiedTealContainerDark,
    onTertiaryContainer = VerifiedTealBright,
    background = ObsidianBackground,
    onBackground = OnDarkText,
    surface = ObsidianSurface,
    onSurface = OnDarkText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = OnDarkMuted,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFCA5A5)
)

private val PiLightColorScheme = lightColorScheme(
    primary = AmethystPrimary,
    onPrimary = Color.White,
    primaryContainer = AmethystContainerLight,
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = PiGoldDeep,
    onSecondary = Color.White,
    secondaryContainer = PiGoldContainerLight,
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = VerifiedTeal,
    onTertiary = Color.White,
    tertiaryContainer = VerifiedTealContainerLight,
    onTertiaryContainer = Color(0xFF042F2E),
    background = AlabasterBackground,
    onBackground = OnLightText,
    surface = AlabasterSurface,
    onSurface = OnLightText,
    surfaceVariant = AlabasterSurfaceVariant,
    onSurfaceVariant = OnLightMuted,
    surfaceContainerHigh = AlabasterSurfaceHigh,
    outline = AlabasterOutline,
    outlineVariant = AlabasterOutlineVariant,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

val PiNexusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PiNexusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PiDarkColorScheme else PiLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PiNexusTypography,
        shapes = PiNexusShapes,
        content = content
    )
}
