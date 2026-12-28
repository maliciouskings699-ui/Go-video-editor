package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MatteCuteColorScheme = lightColorScheme(
    primary = GeminiBluePrimary,
    onPrimary = Color(0xFF3E262C),
    primaryContainer = GeminiBlueContainer,
    onPrimaryContainer = GeminiBlueLight,
    secondary = BasicTierGreen,
    onSecondary = Color(0xFF223D32),
    secondaryContainer = BasicTierContainer,
    onSecondaryContainer = BasicTierInk,
    tertiary = GeminiDiamondIndigo,
    onTertiary = Color(0xFF332A48),
    tertiaryContainer = MatteLavenderContainer,
    onTertiaryContainer = Color(0xFF56467A),
    background = CloudyDarkBg,
    onBackground = CloudyTextPrimary,
    surface = CloudyDarkSurface,
    onSurface = CloudyTextPrimary,
    surfaceVariant = CloudySurfaceVariant,
    onSurfaceVariant = CloudyTextSecondary,
    outline = CloudySurfaceBorder,
    outlineVariant = CloudySurfaceGlow,
    error = MatteErrorSoft,
    onError = Color.White
)

private val MatteCuteShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MatteCuteColorScheme,
        typography = Typography,
        shapes = MatteCuteShapes,
        content = content
    )
}
