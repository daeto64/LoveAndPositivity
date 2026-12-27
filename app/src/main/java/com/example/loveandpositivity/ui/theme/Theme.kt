package com.example.loveandpositivity.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Thème Love & Positivity — refonte harmonisée.
 *
 * Identité conservée : violet de marque #7E57C2 et rose associé.
 * Tous les rôles Material 3 sont renseignés pour que le thème clair
 * comme le thème sombre restent cohérents sur chaque écran :
 * aucun écran ne doit coder en dur une couleur de fond ou de texte
 * (les anciens orange / rose vif forcés de l'écran d'accueil
 * rendaient le sombre illisible, ils ont été supprimés).
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFF7E57C2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF2B1B3D),
    inversePrimary = Color(0xFFD0BCFF),

    // Rose harmonisé : légèrement approfondi par rapport à l'ancien
    // #E75A8B pour que le texte blanc et le texte rose sur fond clair
    // restent lisibles (contraste).
    secondary = Color(0xFFC7366E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9E5),
    onSecondaryContainer = Color(0xFF3E0B20),

    // Accent chaud doux (remplace l'ancien orange agressif des boutons).
    tertiary = Color(0xFFB8542F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE3D8),
    onTertiaryContainer = Color(0xFF4A2113),

    background = Color(0xFFF8F6FB),
    onBackground = Color(0xFF1E1A24),
    surface = Color.White,
    onSurface = Color(0xFF1E1A24),
    surfaceVariant = Color(0xFFEFEBF5),
    onSurfaceVariant = Color(0xFF4A4453),
    surfaceTint = Color(0xFF7E57C2),

    outline = Color(0xFF7B7486),
    outlineVariant = Color(0xFFCFC8DB),
    scrim = Color.Black,
    inverseSurface = Color(0xFF322F35),
    inverseOnSurface = Color(0xFFF5EFF4),

    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFCDB8FF),
    onPrimary = Color(0xFF2B1B3D),
    primaryContainer = Color(0xFF4A3A70),
    onPrimaryContainer = Color(0xFFEADDFF),
    inversePrimary = Color(0xFF7E57C2),

    secondary = Color(0xFFFFB0CB),
    onSecondary = Color(0xFF4A1230),
    secondaryContainer = Color(0xFF6B2A47),
    onSecondaryContainer = Color(0xFFFFD9E5),

    tertiary = Color(0xFFFFB59A),
    onTertiary = Color(0xFF4A2113),
    tertiaryContainer = Color(0xFF6B3A26),
    onTertiaryContainer = Color(0xFFFFE3D8),

    background = Color(0xFF15121A),
    onBackground = Color(0xFFEAE4F0),
    surface = Color(0xFF1E1A24),
    onSurface = Color(0xFFEAE4F0),
    surfaceVariant = Color(0xFF2C2733),
    onSurfaceVariant = Color(0xFFCBC3D6),
    surfaceTint = Color(0xFFCDB8FF),

    outline = Color(0xFF968FA3),
    outlineVariant = Color(0xFF4A4453),
    scrim = Color.Black,
    inverseSurface = Color(0xFFEAE4F0),
    inverseOnSurface = Color(0xFF322F35),

    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

/** Typographie resserrée et lisible : tailles et hauteurs de ligne explicites. */
private val LoveTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 22.sp, lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, lineHeight = 23.sp, letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 21.sp, letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.4.sp
    )
)

private val LoveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LoveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = LoveTypography,
        shapes = LoveShapes,
        content = content
    )
}
