package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val ColorContainerCyan = androidx.compose.ui.graphics.Color(0xFF0A3342)

private val CadDarkColorScheme = darkColorScheme(
    primary = CadCyan,
    onPrimary = CadCanvasDark,
    primaryContainer = ColorContainerCyan,
    onPrimaryContainer = CadCyan,
    secondary = CadAmber,
    onSecondary = CadCanvasDark,
    secondaryContainer = CadSurfaceVariant,
    onSecondaryContainer = CadAmber,
    tertiary = CadGreen,
    onTertiary = CadCanvasDark,
    background = CadWorkspaceBg,
    onBackground = CadTextPrimary,
    surface = CadPanelSurface,
    onSurface = CadTextPrimary,
    surfaceVariant = CadSurfaceVariant,
    onSurfaceVariant = CadTextSecondary,
    outline = CadBorder,
    outlineVariant = CadGridMajor,
    error = CadRed,
    onError = CadTextPrimary
)

private val CadShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun SdrCadTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CadDarkColorScheme,
        typography = Typography,
        shapes = CadShapes,
        content = content
    )
}
