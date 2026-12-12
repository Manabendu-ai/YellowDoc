package com.yellowdoc.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val YellowDocColors = darkColorScheme(
    primary = Apricot,
    onPrimary = Ink,
    primaryContainer = Color(0xFF462719),
    onPrimaryContainer = Color(0xFFFFDEC9),
    secondary = Sky,
    onSecondary = Ink,
    secondaryContainer = Color(0xFF143543),
    onSecondaryContainer = Color(0xFFD0F0FF),
    tertiary = Lilac,
    onTertiary = Ink,
    background = Ink,
    onBackground = Paper,
    surface = Graphite,
    onSurface = Paper,
    surfaceVariant = Charcoal,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = Ink,
    surfaceContainerLow = Graphite,
    surfaceContainer = Color(0xFF1A1A1A),
    surfaceContainerHigh = Charcoal,
    surfaceContainerHighest = Color(0xFF292929),
    outline = Color(0xFF797472),
    outlineVariant = Color(0xFF393634),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF4A0A05),
    errorContainer = Color(0xFF581F1B),
    onErrorContainer = Color(0xFFFFDAD5),
)

private val YellowDocShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun YellowDocTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YellowDocColors,
        typography = AppTypography,
        shapes = YellowDocShapes,
        content = content,
    )
}
