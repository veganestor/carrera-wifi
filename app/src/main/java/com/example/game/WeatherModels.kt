package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan

enum class WeatherCondition(
    val displayName: String,
    val shortLabel: String,
    val emoji: String,
    val toastMessage: String,
    val accentColor: Color,
    val skyTop: Color,
    val skyBottom: Color,
    val orbColor: Color,
    val grassLight: Color,
    val grassDark: Color,
    val roadColor: Color,
    val sidewalkColor: Color,
    val nightFactor: Float,
    val sunsetFactor: Float,
    val rainIntensity: Float,
    val streetLightsAlpha: Float,
    val hasLightning: Boolean
) {
    SUNNY_DAY(
        displayName = "Día Soleado",
        shortLabel = "Día",
        emoji = "☀️",
        toastMessage = "☀️ ¡Sol radiante en el barrio!",
        accentColor = MangoGold,
        skyTop = Color(0xFF2B82C9),
        skyBottom = Color(0xFFC9F0E6),
        orbColor = Color(0xFFFFF3B0),
        grassLight = Color(0xFF52B788),
        grassDark = Color(0xFF2D6A4F),
        roadColor = Color(0xFF3E4451),
        sidewalkColor = Color(0xFFD8CFC2),
        nightFactor = 0f,
        sunsetFactor = 0f,
        rainIntensity = 0f,
        streetLightsAlpha = 0f,
        hasLightning = false
    ),
    GOLDEN_SUNSET(
        displayName = "Atardecer Dorado",
        shortLabel = "Atardecer",
        emoji = "🌅",
        toastMessage = "🌅 ¡Luz dorada de atardecer!",
        accentColor = SunsetCoral,
        skyTop = Color(0xFF4A256B),
        skyBottom = Color(0xFFFF9B54),
        orbColor = Color(0xFFFFB703),
        grassLight = Color(0xFF6B8E4E),
        grassDark = Color(0xFF3B522D),
        roadColor = Color(0xFF352F44),
        sidewalkColor = Color(0xFFD6B59C),
        nightFactor = 0.20f,
        sunsetFactor = 1f,
        rainIntensity = 0f,
        streetLightsAlpha = 0.55f,
        hasLightning = false
    ),
    RAIN_SHOWER(
        displayName = "Lluvia de Barrio",
        shortLabel = "Lluvia",
        emoji = "🌧️",
        toastMessage = "🌧️ ¡Empezó a llover en el barrio!",
        accentColor = WifiCyan,
        skyTop = Color(0xFF2B3A4E),
        skyBottom = Color(0xFF697F96),
        orbColor = Color(0xFFB8C7D9),
        grassLight = Color(0xFF367A5E),
        grassDark = Color(0xFF1E4B3A),
        roadColor = Color(0xFF232B3A),
        sidewalkColor = Color(0xFF8D98A6),
        nightFactor = 0.32f,
        sunsetFactor = 0f,
        rainIntensity = 0.78f,
        streetLightsAlpha = 0.70f,
        hasLightning = true
    ),
    NIGHT_MODE(
        displayName = "Modo Noche",
        shortLabel = "Noche",
        emoji = "🌙",
        toastMessage = "🌙 ¡Cayó la noche en los suburbios!",
        accentColor = Color(0xFF9FA8DA),
        skyTop = Color(0xFF070C1F),
        skyBottom = Color(0xFF1A254B),
        orbColor = Color(0xFFEAF6FF),
        grassLight = Color(0xFF1D4D3E),
        grassDark = Color(0xFF0E2822),
        roadColor = Color(0xFF181D2E),
        sidewalkColor = Color(0xFF565E78),
        nightFactor = 1f,
        sunsetFactor = 0f,
        rainIntensity = 0f,
        streetLightsAlpha = 1f,
        hasLightning = false
    ),
    NIGHT_STORM(
        displayName = "Tormenta Nocturna",
        shortLabel = "Tormenta",
        emoji = "⛈️",
        toastMessage = "⛈️ ¡Tormenta nocturna 5G!",
        accentColor = EnergyHigh,
        skyTop = Color(0xFF060916),
        skyBottom = Color(0xFF1E2B45),
        orbColor = Color(0xFF9DB4CC),
        grassLight = Color(0xFF163D34),
        grassDark = Color(0xFF0A1F1B),
        roadColor = Color(0xFF121726),
        sidewalkColor = Color(0xFF475068),
        nightFactor = 0.95f,
        sunsetFactor = 0f,
        rainIntensity = 1f,
        streetLightsAlpha = 1f,
        hasLightning = true
    );

    companion object {
        val dynamicCycleOrder: List<WeatherCondition> = listOf(
            SUNNY_DAY,
            GOLDEN_SUNSET,
            RAIN_SHOWER,
            NIGHT_MODE,
            NIGHT_STORM
        )

        fun forLevelDefault(level: Int): WeatherCondition = when (level) {
            1 -> SUNNY_DAY
            2 -> GOLDEN_SUNSET
            3 -> RAIN_SHOWER
            4 -> NIGHT_MODE
            else -> NIGHT_STORM
        }
    }
}

enum class WeatherPreference(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val emoji: String,
    val forcedWeather: WeatherCondition?
) {
    DYNAMIC(
        id = "dynamic",
        displayName = "Clima Dinámico",
        shortLabel = "Dinámico",
        emoji = "🌦️",
        forcedWeather = null
    ),
    SUNNY(
        id = "sunny",
        displayName = "Día Soleado",
        shortLabel = "Día",
        emoji = "☀️",
        forcedWeather = WeatherCondition.SUNNY_DAY
    ),
    SUNSET(
        id = "sunset",
        displayName = "Atardecer",
        shortLabel = "Atardecer",
        emoji = "🌅",
        forcedWeather = WeatherCondition.GOLDEN_SUNSET
    ),
    RAIN(
        id = "rain",
        displayName = "Lluvia",
        shortLabel = "Lluvia",
        emoji = "🌧️",
        forcedWeather = WeatherCondition.RAIN_SHOWER
    ),
    NIGHT(
        id = "night",
        displayName = "Modo Noche",
        shortLabel = "Noche",
        emoji = "🌙",
        forcedWeather = WeatherCondition.NIGHT_MODE
    ),
    STORM(
        id = "storm",
        displayName = "Tormenta",
        shortLabel = "Tormenta",
        emoji = "⛈️",
        forcedWeather = WeatherCondition.NIGHT_STORM
    );

    fun next(): WeatherPreference {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromId(id: String?): WeatherPreference = entries.firstOrNull { it.id == id } ?: DYNAMIC
    }
}
