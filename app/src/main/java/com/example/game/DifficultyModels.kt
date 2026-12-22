package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral

/**
 * Centralized gameplay balancing configuration for each difficulty level.
 * All speed curves, obstacle frequency, chaser pursuit pressure, question timers,
 * penalties, and reward multipliers live here — never scattered as magic numbers.
 */
data class DifficultyConfig(
    val initialSpeedMultiplier: Float,
    val maxSpeedCap: Float,
    val accelerationFactor: Float,
    val obstacleFrequencyMultiplier: Float,
    val dualObstacleChanceMultiplier: Float,
    val chaserPressureMultiplier: Float,
    val challengeCooldownMultiplier: Float,
    val questionTimeLimitSec: Float,
    val bossQuestionTimeLimitSec: Float,
    val questionComplexityTier: Int, // 1 = Easy, 2 = Normal, 3 = Hard
    val damageMultiplier: Float,
    val wrongAnswerChaserSurge: Float,
    val wrongAnswerEnergyPenalty: Float,
    val timeoutChaserSurge: Float,
    val timeoutEnergyPenalty: Float,
    val scoreRewardMultiplier: Float,
    val coinRewardMultiplier: Float,
    val questionBonusScore: Int,
    val questionBonusCoins: Int
)

/**
 * Player-selectable difficulty presets for Carrera WiFi (Fácil, Normal, Difícil).
 */
enum class GameDifficulty(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val emoji: String,
    val summary: String,
    val highlights: String,
    val accentColor: Color,
    val config: DifficultyConfig
) {
    EASY(
        id = "easy",
        displayName = "Fácil",
        shortLabel = "Fácil",
        emoji = "🌿",
        summary = "Ritmo amigable, menos obstáculos y 20s para responder cada desafío.",
        highlights = "Vel. suave · 20s por pregunta · Penalización leve",
        accentColor = EnergyHigh,
        config = DifficultyConfig(
            initialSpeedMultiplier = 0.82f,
            maxSpeedCap = 0.86f,
            accelerationFactor = 0.78f,
            obstacleFrequencyMultiplier = 0.74f,
            dualObstacleChanceMultiplier = 0.45f,
            chaserPressureMultiplier = 0.75f,
            challengeCooldownMultiplier = 1.28f,
            questionTimeLimitSec = 20.0f,
            bossQuestionTimeLimitSec = 18.0f,
            questionComplexityTier = 1,
            damageMultiplier = 0.72f,
            wrongAnswerChaserSurge = 7f,
            wrongAnswerEnergyPenalty = 5f,
            timeoutChaserSurge = 5f,
            timeoutEnergyPenalty = 4f,
            scoreRewardMultiplier = 0.90f,
            coinRewardMultiplier = 0.90f,
            questionBonusScore = 40,
            questionBonusCoins = 8
        )
    ),
    NORMAL(
        id = "normal",
        displayName = "Normal",
        shortLabel = "Normal",
        emoji = "⚡",
        summary = "Experiencia equilibrada de Carrera WiFi con 15s por pregunta.",
        highlights = "Vel. equilibrada · 15s por pregunta · Recompensa estándar",
        accentColor = MangoGold,
        config = DifficultyConfig(
            initialSpeedMultiplier = 1.00f,
            maxSpeedCap = 1.08f,
            accelerationFactor = 1.00f,
            obstacleFrequencyMultiplier = 1.00f,
            dualObstacleChanceMultiplier = 1.00f,
            chaserPressureMultiplier = 1.00f,
            challengeCooldownMultiplier = 1.00f,
            questionTimeLimitSec = 15.0f,
            bossQuestionTimeLimitSec = 13.0f,
            questionComplexityTier = 2,
            damageMultiplier = 1.00f,
            wrongAnswerChaserSurge = 12f,
            wrongAnswerEnergyPenalty = 8f,
            timeoutChaserSurge = 10f,
            timeoutEnergyPenalty = 6f,
            scoreRewardMultiplier = 1.00f,
            coinRewardMultiplier = 1.00f,
            questionBonusScore = 50,
            questionBonusCoins = 12
        )
    ),
    HARD(
        id = "hard",
        displayName = "Difícil",
        shortLabel = "Difícil",
        emoji = "🔥",
        summary = "Alta velocidad, perseguidores intensos, 10s límite y recompensas extra.",
        highlights = "Vel. turbo · 10s por pregunta · +45% monedas y +35% pts",
        accentColor = SunsetCoral,
        config = DifficultyConfig(
            initialSpeedMultiplier = 1.20f,
            maxSpeedCap = 1.34f,
            accelerationFactor = 1.24f,
            obstacleFrequencyMultiplier = 1.30f,
            dualObstacleChanceMultiplier = 1.45f,
            chaserPressureMultiplier = 1.30f,
            challengeCooldownMultiplier = 0.76f,
            questionTimeLimitSec = 10.0f,
            bossQuestionTimeLimitSec = 9.0f,
            questionComplexityTier = 3,
            damageMultiplier = 1.32f,
            wrongAnswerChaserSurge = 18f,
            wrongAnswerEnergyPenalty = 13f,
            timeoutChaserSurge = 14f,
            timeoutEnergyPenalty = 10f,
            scoreRewardMultiplier = 1.35f,
            coinRewardMultiplier = 1.45f,
            questionBonusScore = 75,
            questionBonusCoins = 20
        )
    );

    fun questionDurationSec(isBossPhase: Boolean): Float =
        if (isBossPhase) config.bossQuestionTimeLimitSec else config.questionTimeLimitSec

    fun next(): GameDifficulty = when (this) {
        EASY -> NORMAL
        NORMAL -> HARD
        HARD -> EASY
    }

    companion object {
        fun fromId(id: String?): GameDifficulty =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NORMAL
    }
}

/**
 * Ergonomic control button sizing preference for on-screen play controls.
 * Both presets strictly enforce >= 48.dp accessible touch targets.
 */
enum class ControlSizeMode(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val primaryButtonDp: Int,
    val floatingActionDp: Int,
    val buttonSpacingDp: Int
) {
    COMPACT(
        id = "compact",
        displayName = "Controles Compactos",
        shortLabel = "Compacto",
        primaryButtonDp = 54,
        floatingActionDp = 62,
        buttonSpacingDp = 8
    ),
    LARGE(
        id = "large",
        displayName = "Controles Grandes",
        shortLabel = "Grande",
        primaryButtonDp = 64,
        floatingActionDp = 72,
        buttonSpacingDp = 12
    );

    fun toggle(): ControlSizeMode = if (this == LARGE) COMPACT else LARGE

    companion object {
        fun fromId(id: String?): ControlSizeMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: LARGE
    }
}
