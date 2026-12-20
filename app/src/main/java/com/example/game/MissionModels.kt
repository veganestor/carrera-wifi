package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan
import java.util.Calendar
import kotlin.random.Random

enum class ChallengeMetric {
    PHONES_COLLECTED,
    WIFI_ZONES_USED,
    POWERUPS_COLLECTED,
    HOME_RECHARGES,
    CHORES_COMPLETED,
    SCORE_ACCUMULATED,
    BEST_LEVEL_REACHED,
    BEST_SINGLE_RUN_SCORE
}

data class MissionProgressStats(
    val phonesCollected: Int = 0,
    val wifiZonesUsed: Int = 0,
    val powerUpsCollected: Int = 0,
    val homeRecharges: Int = 0,
    val choresCompleted: Int = 0,
    val scoreAccumulated: Int = 0,
    val bestLevelReached: Int = 1,
    val bestSingleRunScore: Int = 0
) {
    fun valueFor(metric: ChallengeMetric): Int = when (metric) {
        ChallengeMetric.PHONES_COLLECTED -> phonesCollected
        ChallengeMetric.WIFI_ZONES_USED -> wifiZonesUsed
        ChallengeMetric.POWERUPS_COLLECTED -> powerUpsCollected
        ChallengeMetric.HOME_RECHARGES -> homeRecharges
        ChallengeMetric.CHORES_COMPLETED -> choresCompleted
        ChallengeMetric.SCORE_ACCUMULATED -> scoreAccumulated
        ChallengeMetric.BEST_LEVEL_REACHED -> bestLevelReached
        ChallengeMetric.BEST_SINGLE_RUN_SCORE -> bestSingleRunScore
    }
}

data class DailyMissionDefinition(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val metric: ChallengeMetric,
    val target: Int,
    val rewardCoins: Int,
    val accentColor: Color
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val metric: ChallengeMetric,
    val target: Int,
    val rewardCoins: Int,
    val rewardOutfit: OutfitStyle? = null,
    val accentColor: Color
)

data class ChallengeItemUi(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val current: Int,
    val target: Int,
    val rewardCoins: Int,
    val rewardOutfit: OutfitStyle? = null,
    val claimed: Boolean,
    val accentColor: Color
) {
    val progress: Float
        get() = (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)

    val isCompleted: Boolean
        get() = current >= target

    val isClaimable: Boolean
        get() = isCompleted && !claimed
}

object MissionCatalog {

    const val DAILY_BONUS_CHEST_REQUIRED = 3
    const val DAILY_BONUS_CHEST_COINS = 60

    val allDailyPool: List<DailyMissionDefinition> = listOf(
        DailyMissionDefinition(
            id = "daily_phones_15",
            title = "Cazador de Celus",
            description = "Recolecta 15 celulares hoy por el barrio",
            emoji = "📱",
            metric = ChallengeMetric.PHONES_COLLECTED,
            target = 15,
            rewardCoins = 35,
            accentColor = EnergyHigh
        ),
        DailyMissionDefinition(
            id = "daily_wifi_6",
            title = "Señal a Tope",
            description = "Pasa por 6 Zonas WiFi 5G hoy",
            emoji = "📶",
            metric = ChallengeMetric.WIFI_ZONES_USED,
            target = 6,
            rewardCoins = 30,
            accentColor = WifiCyan
        ),
        DailyMissionDefinition(
            id = "daily_powerups_4",
            title = "Turbo y Escudo",
            description = "Recoge 4 power-ups de Turbo o Escudo hoy",
            emoji = "⚡",
            metric = ChallengeMetric.POWERUPS_COLLECTED,
            target = 4,
            rewardCoins = 40,
            accentColor = MangoGold
        ),
        DailyMissionDefinition(
            id = "daily_home_2",
            title = "Descanso en Casa",
            description = "Recarga energía en la Cama o viendo TV 2 veces hoy",
            emoji = "🛏️",
            metric = ChallengeMetric.HOME_RECHARGES,
            target = 2,
            rewardCoins = 30,
            accentColor = Color(0xFFB388FF)
        ),
        DailyMissionDefinition(
            id = "daily_chores_2",
            title = "Ayuda en Casa",
            description = "Completa 2 tareas de Caro para recuperar el celu hoy",
            emoji = "🧹",
            metric = ChallengeMetric.CHORES_COMPLETED,
            target = 2,
            rewardCoins = 35,
            accentColor = SunsetCoral
        ),
        DailyMissionDefinition(
            id = "daily_score_500",
            title = "Maratón Familiar",
            description = "Acumula 500 puntos entre todas tus corridas de hoy",
            emoji = "🏃",
            metric = ChallengeMetric.SCORE_ACCUMULATED,
            target = 500,
            rewardCoins = 45,
            accentColor = MangoGold
        ),
        DailyMissionDefinition(
            id = "daily_level_3",
            title = "Tarde en el Barrio",
            description = "Alcanza el Nivel 3 en una corrida hoy",
            emoji = "🌇",
            metric = ChallengeMetric.BEST_LEVEL_REACHED,
            target = 3,
            rewardCoins = 40,
            accentColor = BerryMom
        )
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = "ach_first_phones",
            title = "Primeros Celus",
            description = "Recolecta 20 celulares en total",
            emoji = "📱",
            metric = ChallengeMetric.PHONES_COLLECTED,
            target = 20,
            rewardCoins = 40,
            accentColor = EnergyHigh
        ),
        AchievementDefinition(
            id = "ach_phone_collector",
            title = "Coleccionista 5G",
            description = "Recolecta 80 celulares en total para ganar un traje exclusivo",
            emoji = "🥷",
            metric = ChallengeMetric.PHONES_COLLECTED,
            target = 80,
            rewardCoins = 75,
            rewardOutfit = OutfitStyle.CYBER_NINJA,
            accentColor = Color(0xFF00E676)
        ),
        AchievementDefinition(
            id = "ach_wifi_wizard",
            title = "Adicto al WiFi",
            description = "Aprovecha 15 Zonas WiFi 5G para desbloquear Mago del WiFi",
            emoji = "🧙",
            metric = ChallengeMetric.WIFI_ZONES_USED,
            target = 15,
            rewardCoins = 60,
            rewardOutfit = OutfitStyle.WIFI_WIZARD,
            accentColor = WifiCyan
        ),
        AchievementDefinition(
            id = "ach_escape_artist",
            title = "Escapista Turbo",
            description = "Recoge 10 power-ups de Turbo o Escudo en total",
            emoji = "🛡️",
            metric = ChallengeMetric.POWERUPS_COLLECTED,
            target = 10,
            rewardCoins = 55,
            accentColor = MangoGold
        ),
        AchievementDefinition(
            id = "ach_cozy_family",
            title = "Fan de Cama y TV",
            description = "Entra a Casa a recargar energía 5 veces",
            emoji = "📺",
            metric = ChallengeMetric.HOME_RECHARGES,
            target = 5,
            rewardCoins = 50,
            accentColor = Color(0xFFB388FF)
        ),
        AchievementDefinition(
            id = "ach_chore_hero",
            title = "Maestro de Tareas",
            description = "Completa 5 tareas domésticas de Caro",
            emoji = "✨",
            metric = ChallengeMetric.CHORES_COMPLETED,
            target = 5,
            rewardCoins = 55,
            accentColor = SunsetCoral
        ),
        AchievementDefinition(
            id = "ach_suburb_legend",
            title = "Leyenda del Barrio",
            description = "Llega al Nivel 4 en una corrida para desbloquear Campeón Dorado",
            emoji = "👑",
            metric = ChallengeMetric.BEST_LEVEL_REACHED,
            target = 4,
            rewardCoins = 90,
            rewardOutfit = OutfitStyle.GOLDEN_CHAMPION,
            accentColor = MangoGold
        ),
        AchievementDefinition(
            id = "ach_epic_score",
            title = "Puntaje Épico",
            description = "Consigue 1,200 puntos en una sola corrida",
            emoji = "🏆",
            metric = ChallengeMetric.BEST_SINGLE_RUN_SCORE,
            target = 1200,
            rewardCoins = 100,
            accentColor = BerryMom
        )
    )

    fun currentDayKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(year, month, day)
    }

    /**
     * Picks 4 deterministic daily missions for the given calendar day key.
     * Always includes a balanced mix of easy-to-progress core gameplay missions.
     */
    fun dailyMissionsForDate(dayKey: String): List<DailyMissionDefinition> {
        val seed = dayKey.hashCode().toLong()
        val rng = Random(seed)
        return allDailyPool.shuffled(rng).take(4)
    }
}
