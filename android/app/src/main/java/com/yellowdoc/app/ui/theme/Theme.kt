package com.yellowdoc.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val YellowDocColors = lightColorScheme(
    primary = MagentaPrimary,
    onPrimary = Color.White,
    primaryContainer = MagentaContainer,
    onPrimaryContainer = MagentaOnContainer,
    secondary = PlumSecondary,
    onSecondary = Color.White,
    secondaryContainer = PlumContainer,
    onSecondaryContainer = MagentaOnContainer,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CreamSurface,
    onSurface = TextPrimary,
    surfaceVariant = RoseSurface,
    onSurfaceVariant = TextSecondary,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
    error = ErrorRed,
)

private val YellowDocShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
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
