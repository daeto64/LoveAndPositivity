package com.example.loveandpositivity.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF7E57C2), onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF), onPrimaryContainer = Color(0xFF2B1B3D),
    secondary = Color(0xFFE75A8B), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9E5), onSecondaryContainer = Color(0xFF3E0B20),
    background = Color(0xFFF8F6FB), onBackground = Color(0xFF1E1A24),
    surface = Color.White, onSurface = Color(0xFF1E1A24),
    surfaceVariant = Color(0xFFEFEBF5), onSurfaceVariant = Color(0xFF4A4453)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFCDB8FF), onPrimary = Color(0xFF2B1B3D),
    primaryContainer = Color(0xFF4A3A70), onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFFFB0CB), onSecondary = Color(0xFF4A1230),
    secondaryContainer = Color(0xFF6B2A47), onSecondaryContainer = Color(0xFFFFD9E5),
    background = Color(0xFF15121A), onBackground = Color(0xFFEAE4F0),
    surface = Color(0xFF1E1A24), onSurface = Color(0xFFEAE4F0),
    surfaceVariant = Color(0xFF2C2733), onSurfaceVariant = Color(0xFFCBC3D6)
)

@Composable
fun LoveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}
