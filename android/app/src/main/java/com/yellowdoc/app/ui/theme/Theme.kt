package com.yellowdoc.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val YellowDocColors = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = OnOrange,
    primaryContainer = OrangeContainer,
    onPrimaryContainer = OnOrangeContainer,
    secondary = YellowAccent,
    onSecondary = Color.White,
    tertiary = AmberAccent,
    onTertiary = Color.White,
    background = WarmBackground,
    onBackground = TextPrimary,
    surface = WarmSurface,
    onSurface = TextPrimary,
    surfaceVariant = WarmSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
    error = RedError,
)

private val YellowDocShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * The app uses warm peach surfaces with burnt-orange and golden accents.
 */
@Composable
fun YellowDocTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YellowDocColors,
        typography = AppTypography,
        shapes = YellowDocShapes,
        content = content,
    )
}
