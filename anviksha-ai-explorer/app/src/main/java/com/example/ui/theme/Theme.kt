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

private val AnvikshaLightColorScheme = lightColorScheme(
    primary = AnvikshaIndigo,
    onPrimary = Color.White,
    primaryContainer = AnvikshaIndigoContainer,
    onPrimaryContainer = AnvikshaOnIndigoContainer,
    secondary = PortalOfficeAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = StatusEmerald,
    onTertiary = Color.White,
    tertiaryContainer = StatusEmeraldBg,
    onTertiaryContainer = Color(0xFF064E3B),
    background = AnvikshaCanvas,
    onBackground = AnvikshaInk,
    surface = AnvikshaSurface,
    onSurface = AnvikshaInk,
    surfaceVariant = AnvikshaSurfaceVariant,
    onSurfaceVariant = AnvikshaSlate,
    surfaceContainerLowest = AnvikshaSurface,
    surfaceContainerLow = AnvikshaSurfaceLow,
    surfaceContainer = Color(0xFFF1F4FC),
    surfaceContainerHigh = Color(0xFFE8ECF9),
    outline = AnvikshaBorder,
    outlineVariant = Color(0xFFE9EDF8),
    error = StatusRose,
    onError = Color.White
)

private val AnvikshaDarkColorScheme = darkColorScheme(
    primary = AnvikshaIndigoLight,
    onPrimary = Color(0xFF191657),
    primaryContainer = Color(0xFF2D2A8A),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF93C5FD),
    onSecondary = Color(0xFF0C2447),
    secondaryContainer = Color(0xFF1E3A5F),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = AnvikshaDarkCanvas,
    onBackground = Color(0xFFF1F5F9),
    surface = AnvikshaDarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = AnvikshaDarkSurfaceHigh,
    onSurfaceVariant = Color(0xFFCBD5E1),
    surfaceContainerLowest = AnvikshaDarkCanvas,
    surfaceContainerLow = AnvikshaDarkSurface,
    surfaceContainer = AnvikshaDarkSurfaceHigh,
    surfaceContainerHigh = Color(0xFF253052),
    outline = AnvikshaDarkBorder,
    outlineVariant = Color(0xFF1E2945)
)

val AnvikshaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AnvikshaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AnvikshaDarkColorScheme else AnvikshaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AnvikshaTypography,
        shapes = AnvikshaShapes,
        content = content
    )
}
