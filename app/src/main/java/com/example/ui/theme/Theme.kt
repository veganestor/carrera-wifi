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

private val LightColorScheme = lightColorScheme(
    primary = ArcadeIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE3FF),
    onPrimaryContainer = ArcadeIndigoDark,
    secondary = WifiDeepTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC7FFF0),
    onSecondaryContainer = Color(0xFF002A22),
    tertiary = SunsetCoral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDAD9),
    onTertiaryContainer = Color(0xFF410004),
    background = WarmCreamSurface,
    onBackground = OnLightText,
    surface = WarmCreamSurface,
    onSurface = OnLightText,
    surfaceVariant = SoftPeachContainer,
    onSurfaceVariant = OnLightMuted,
    error = EnergyLow,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = WifiCyan,
    onPrimary = ArcadeIndigoDark,
    primaryContainer = ArcadeIndigo,
    onPrimaryContainer = OnDarkText,
    secondary = WifiMint,
    onSecondary = Color(0xFF002117),
    secondaryContainer = WifiDeepTeal,
    onSecondaryContainer = Color(0xFFA7FFE6),
    tertiary = MangoGold,
    onTertiary = Color(0xFF2E1E00),
    tertiaryContainer = Color(0xFF5A3B00),
    onTertiaryContainer = Color(0xFFFFE5A8),
    background = DeepSlateSurface,
    onBackground = OnDarkText,
    surface = DeepSlateSurface,
    onSurface = OnDarkText,
    surfaceVariant = DeepCardSurface,
    onSurfaceVariant = OnDarkMuted,
    error = EnergyLow,
    onError = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CarreraWiFiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
