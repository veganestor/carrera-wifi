package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan

/**
 * Play mode selected by the player before starting a run.
 * - [ENDLESS]: Classic Carrera WiFi endless run against any selected chaser.
 * - [CAMPAIGN]: Structured campaign stage or Boss Finale for the selected chaser.
 */
enum class GameRunMode(val id: String, val label: String) {
    ENDLESS("endless", "Carrera Libre"),
    CAMPAIGN("campaign", "Campaña")
}

/**
 * Exclusive active pursuit abilities triggered dynamically by each chaser during gameplay.
 * All effects are strictly in-game arcade mechanics.
 */
enum class ChaserSpecialAbility(
    val id: String,
    val owner: ChaserType,
    val title: String,
    val emoji: String,
    val shortSummary: String,
    val hudBannerText: String,
    val durationSec: Float,
    val cooldownSec: Float,
    val accentColor: Color
) {
    REGIMEN_ESTRICTO(
        id = "regimen_estricto",
        owner = ChaserType.LA_NUTRIOLOGA,
        title = "Régimen Estricto",
        emoji = "🥗",
        shortSummary = "Activa una secuencia de obstáculos de alta precisión y decisiones saludables rápidas.",
        hudBannerText = "🥗 ¡RÉGIMEN ESTRICTO! Precisión saludable máxima",
        durationSec = 8.5f,
        cooldownSec = 17.0f,
        accentColor = Color(0xFF00E676)
    ),
    TAREA_URGENTE(
        id = "tarea_urgente",
        owner = ChaserType.LA_CANIVARE,
        title = "Tarea Urgente",
        emoji = "📚",
        shortSummary = "Desata oleadas de útiles escolares y ejercicios mentales rápidos en plena carrera.",
        hudBannerText = "📚 ¡TAREA URGENTE! Resuelve y esquiva rápido",
        durationSec = 9.0f,
        cooldownSec = 16.5f,
        accentColor = Color(0xFFFF9100)
    ),
    CONTROL_PARENTAL(
        id = "control_parental",
        owner = ChaserType.CARO,
        title = "Control Parental",
        emoji = "📵",
        shortSummary = "Activa alertas ficticias de pantalla en el juego, notificaciones distractivas y bloqueo breve de poder.",
        hudBannerText = "📵 ¡CONTROL PARENTAL! Mantén la concentración",
        durationSec = 8.0f,
        cooldownSec = 17.5f,
        accentColor = BerryMom
    );

    companion object {
        fun forChaser(chaser: ChaserType): ChaserSpecialAbility = when (chaser) {
            ChaserType.LA_NUTRIOLOGA -> REGIMEN_ESTRICTO
            ChaserType.LA_CANIVARE -> TAREA_URGENTE
            ChaserType.CARO -> CONTROL_PARENTAL
        }
    }
}

/**
 * Live interactive micro-challenge spawned by chaser abilities and boss battles.
 */
enum class QuickChallengeKind {
    NUTRITION_CHOICE,
    SCHOOL_QUIZ,
    FOCUS_ALERT
}

data class QuickChallengeState(
    val id: Long,
    val kind: QuickChallengeKind,
    val chaser: ChaserType,
    val badgeTitle: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val remainingSec: Float,
    val maxDurationSec: Float,
    val isBossPhase: Boolean = false
)

/**
 * Fictional in-game notification popup triggered exclusively inside the game canvas by Caro.
 */
data class InGameNotificationPopup(
    val id: Long,
    val title: String,
    val body: String,
    val emoji: String,
    val remainingSec: Float,
    val accentColor: Color = BerryMom
)

/**
 * Boss encounter definition tied uniquely to each chaser's campaign finale.
 */
data class BossSpec(
    val id: String,
    val chaser: ChaserType,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val maxResistance: Int,
    val introLine: String,
    val victoryTitle: String,
    val victoryLine: String,
    val rewardCoins: Int,
    val rewardBadgeId: String,
    val rewardBadgeLabel: String,
    val accentColor: Color
)

/**
 * Stage definition inside one of the three independent chaser campaigns.
 */
data class CampaignStageSpec(
    val stageNumber: Int, // 1..4 (4 = Boss Finale)
    val chaser: ChaserType,
    val title: String,
    val subtitle: String,
    val missionGoalText: String,
    val targetScore: Int,
    val targetDodges: Int,
    val targetChallenges: Int,
    val speedMultiplier: Float,
    val pressureMultiplier: Float,
    val obstacleDensityMultiplier: Float,
    val rewardCoins: Int,
    val isBossStage: Boolean = false,
    val bossSpec: BossSpec? = null
)

/**
 * Complete campaign definition for a chaser.
 */
data class CampaignDefinition(
    val chaser: ChaserType,
    val title: String,
    val shortTitle: String,
    val tagline: String,
    val emoji: String,
    val accentColor: Color,
    val stages: List<CampaignStageSpec>,
    val boss: BossSpec
)

/**
 * Persisted independent progress record for each chaser's campaign.
 */
data class CampaignProgress(
    val chaser: ChaserType,
    val highestStageCleared: Int = 0, // 0..4
    val missionsCompleted: Int = 0,
    val bossDefeats: Int = 0,
    val bestScore: Int = 0,
    val totalCoinsEarned: Int = 0,
    val unlockedRewards: Set<String> = emptySet()
) {
    val currentLevel: Int
        get() = (highestStageCleared + 1).coerceIn(1, 4)

    val completionFraction: Float
        get() = (highestStageCleared.toFloat() / 4f).coerceIn(0f, 1f)

    val isCampaignCompleted: Boolean
        get() = bossDefeats > 0 || highestStageCleared >= 4
}

/**
 * Live boss fight state during Stage 4 (Boss Finale).
 */
enum class BossBattlePhase {
    INACTIVE,
    INTRO,
    ACTIVE,
    VICTORY
}

data class BossBattleState(
    val phase: BossBattlePhase = BossBattlePhase.INACTIVE,
    val spec: BossSpec? = null,
    val introTimerSec: Float = 0f,
    val resistanceCurrent: Int = 100,
    val resistanceMax: Int = 100,
    val currentWavePhase: Int = 1, // 1..3 escalating boss phases
    val bossAttackCooldownSec: Float = 4.0f,
    val hitFlashSec: Float = 0f
) {
    val isActiveOrIntro: Boolean
        get() = phase == BossBattlePhase.INTRO || phase == BossBattlePhase.ACTIVE

    val resistanceFraction: Float
        get() = if (resistanceMax <= 0) 0f else (resistanceCurrent.toFloat() / resistanceMax).coerceIn(0f, 1f)

    val progressFraction: Float
        get() = (1f - resistanceFraction).coerceIn(0f, 1f)
}

/**
 * Victory summary shown on Stage / Boss completion screen.
 */
data class StageVictorySummary(
    val chaser: ChaserType,
    val stage: CampaignStageSpec,
    val runner: FamilyCharacter,
    val score: Int,
    val phonesCollected: Int,
    val dodgesCompleted: Int,
    val challengesSolved: Int,
    val baseRunCoins: Int,
    val stageRewardCoins: Int,
    val unlockedBadgeLabel: String?,
    val isBossVictory: Boolean,
    val isNewCampaignRecord: Boolean
)

/**
 * Registry of all 3 campaigns, 12 stages, 3 distinct final bosses, and live quick-challenge generators.
 */
object CampaignCatalog {

    val nutriologaBoss = BossSpec(
        id = "boss_desafio_saludable",
        chaser = ChaserType.LA_NUTRIOLOGA,
        title = "EL DESAFÍO SALUDABLE",
        subtitle = "Velocidad, precisión cardio y decisiones nutritivas",
        emoji = "🍏",
        maxResistance = 100,
        introLine = "¡Hora del Desafío Saludable! ¡Demuestra reflejos, hidratación y energía pura!",
        victoryTitle = "¡DESAFÍO SALUDABLE SUPERADO!",
        victoryLine = "¡Impresionante! Superaste el Régimen Estricto con 10 en hábitos saludables.",
        rewardCoins = 120,
        rewardBadgeId = "badge_nutriologa_campeon",
        rewardBadgeLabel = "🏅 Medalla Vida Activa",
        accentColor = Color(0xFF00E676)
    )

    val canivareBoss = BossSpec(
        id = "boss_examen_definitivo",
        chaser = ChaserType.LA_CANIVARE,
        title = "EL EXAMEN DEFINITIVO",
        subtitle = "Oleadas escolares y pruebas de rapidez mental",
        emoji = "🎓",
        maxResistance = 100,
        introLine = "¡Saquen una hoja! ¡Comienza El Examen Definitivo en plena avenida!",
        victoryTitle = "¡EXAMEN APROBADO CON 10!",
        victoryLine = "¡Sobresaliente! Ni La Canívare pudo con tu velocidad mental y reflejos.",
        rewardCoins = 130,
        rewardBadgeId = "badge_canivare_cuadro_honor",
        rewardBadgeLabel = "🎓 Cuadro de Honor 10",
        accentColor = Color(0xFFFF9100)
    )

    val caroBoss = BossSpec(
        id = "boss_control_total",
        chaser = ChaserType.CARO,
        title = "EL CONTROL TOTAL",
        subtitle = "Alertas de pantalla, bloqueo de poderes y concentración extrema",
        emoji = "👑",
        maxResistance = 100,
        introLine = "¡Se acabó el tiempo de pantalla! ¡Enfrenta El Control Total de Caro!",
        victoryTitle = "¡CONTROL TOTAL SUPERADO!",
        victoryLine = "¡Increíble concentración! Te ganaste 30 minutos extra de WiFi 5G.",
        rewardCoins = 140,
        rewardBadgeId = "badge_caro_wifi_libre",
        rewardBadgeLabel = "📡 Pase WiFi Maestro",
        accentColor = BerryMom
    )

    val nutriologaCampaign = CampaignDefinition(
        chaser = ChaserType.LA_NUTRIOLOGA,
        title = "CAMPAÑA NUTRIÓLOGA",
        shortTitle = "Campaña Nutrióloga",
        tagline = "Hábitos saludables, pausas activas y Régimen Estricto",
        emoji = "🥗",
        accentColor = Color(0xFF00C896),
        boss = nutriologaBoss,
        stages = listOf(
            CampaignStageSpec(
                stageNumber = 1,
                chaser = ChaserType.LA_NUTRIOLOGA,
                title = "Merienda en Marcha",
                subtitle = "Aprende a esquivar dulces y recoger botellas de hidratación.",
                missionGoalText = "Alcanza 260 pts y esquiva 3 obstáculos saludables",
                targetScore = 260,
                targetDodges = 3,
                targetChallenges = 0,
                speedMultiplier = 1.00f,
                pressureMultiplier = 0.96f,
                obstacleDensityMultiplier = 1.02f,
                rewardCoins = 45
            ),
            CampaignStageSpec(
                stageNumber = 2,
                chaser = ChaserType.LA_NUTRIOLOGA,
                title = "Circuito Cardio",
                subtitle = "La Nutrióloga activa Régimen Estricto con retos de hábitos rápidos.",
                missionGoalText = "Alcanza 420 pts y resuelve 1 reto de alimentación",
                targetScore = 420,
                targetDodges = 5,
                targetChallenges = 1,
                speedMultiplier = 1.08f,
                pressureMultiplier = 1.06f,
                obstacleDensityMultiplier = 1.12f,
                rewardCoins = 65
            ),
            CampaignStageSpec(
                stageNumber = 3,
                chaser = ChaserType.LA_NUTRIOLOGA,
                title = "Maratón Vital",
                subtitle = "Aceleraciones intensas, pausas activas y máxima precisión.",
                missionGoalText = "Alcanza 600 pts y resuelve 2 retos saludables",
                targetScore = 600,
                targetDodges = 7,
                targetChallenges = 2,
                speedMultiplier = 1.15f,
                pressureMultiplier = 1.14f,
                obstacleDensityMultiplier = 1.22f,
                rewardCoins = 85
            ),
            CampaignStageSpec(
                stageNumber = 4,
                chaser = ChaserType.LA_NUTRIOLOGA,
                title = "El Desafío Saludable",
                subtitle = "JEFE FINAL: Combina precisión, hidratación y reflejos.",
                missionGoalText = "Reduce al 0% la resistencia de El Desafío Saludable",
                targetScore = 500,
                targetDodges = 6,
                targetChallenges = 2,
                speedMultiplier = 1.18f,
                pressureMultiplier = 1.18f,
                obstacleDensityMultiplier = 1.28f,
                rewardCoins = nutriologaBoss.rewardCoins,
                isBossStage = true,
                bossSpec = nutriologaBoss
            )
        )
    )

    val canivareCampaign = CampaignDefinition(
        chaser = ChaserType.LA_CANIVARE,
        title = "CAMPAÑA CANÍVARE",
        shortTitle = "Campaña Canívare",
        tagline = "Cuadernos voladores, rapidez mental y Tarea Urgente",
        emoji = "📚",
        accentColor = Color(0xFFE65100),
        boss = canivareBoss,
        stages = listOf(
            CampaignStageSpec(
                stageNumber = 1,
                chaser = ChaserType.LA_CANIVARE,
                title = "Cuaderno Pendiente",
                subtitle = "Salta pilas de libros y deslízate bajo carpetas escolares.",
                missionGoalText = "Alcanza 260 pts y esquiva 3 obstáculos escolares",
                targetScore = 260,
                targetDodges = 3,
                targetChallenges = 0,
                speedMultiplier = 1.02f,
                pressureMultiplier = 0.98f,
                obstacleDensityMultiplier = 1.05f,
                rewardCoins = 45
            ),
            CampaignStageSpec(
                stageNumber = 2,
                chaser = ChaserType.LA_CANIVARE,
                title = "Recreo en Peligro",
                subtitle = "La Canívare lanza Tarea Urgente con cálculos en vivo.",
                missionGoalText = "Alcanza 430 pts y responde 1 ejercicio mental",
                targetScore = 430,
                targetDodges = 5,
                targetChallenges = 1,
                speedMultiplier = 1.09f,
                pressureMultiplier = 1.08f,
                obstacleDensityMultiplier = 1.15f,
                rewardCoins = 65
            ),
            CampaignStageSpec(
                stageNumber = 3,
                chaser = ChaserType.LA_CANIVARE,
                title = "Semana de Pruebas",
                subtitle = "Secuencias veloces de útiles y operaciones sin pausa.",
                missionGoalText = "Alcanza 620 pts y responde 2 ejercicios mentales",
                targetScore = 620,
                targetDodges = 7,
                targetChallenges = 2,
                speedMultiplier = 1.16f,
                pressureMultiplier = 1.16f,
                obstacleDensityMultiplier = 1.24f,
                rewardCoins = 85
            ),
            CampaignStageSpec(
                stageNumber = 4,
                chaser = ChaserType.LA_CANIVARE,
                title = "El Examen Definitivo",
                subtitle = "JEFE FINAL: Supera las pruebas escolares progresivas.",
                missionGoalText = "Aprueba El Examen Definitivo llevando su resistencia al 0%",
                targetScore = 520,
                targetDodges = 6,
                targetChallenges = 2,
                speedMultiplier = 1.20f,
                pressureMultiplier = 1.20f,
                obstacleDensityMultiplier = 1.30f,
                rewardCoins = canivareBoss.rewardCoins,
                isBossStage = true,
                bossSpec = canivareBoss
            )
        )
    )

    val caroCampaign = CampaignDefinition(
        chaser = ChaserType.CARO,
        title = "CAMPAÑA CARO",
        shortTitle = "Campaña Caro",
        tagline = "Límites de pantalla, alertas y Control Parental en el juego",
        emoji = "📵",
        accentColor = BerryMom,
        boss = caroBoss,
        stages = listOf(
            CampaignStageSpec(
                stageNumber = 1,
                chaser = ChaserType.CARO,
                title = "Aviso de Pantalla",
                subtitle = "Esquiva celulares bloqueados y alertas de tiempo de uso.",
                missionGoalText = "Alcanza 260 pts y esquiva 3 obstáculos digitales",
                targetScore = 260,
                targetDodges = 3,
                targetChallenges = 0,
                speedMultiplier = 1.01f,
                pressureMultiplier = 0.98f,
                obstacleDensityMultiplier = 1.04f,
                rewardCoins = 45
            ),
            CampaignStageSpec(
                stageNumber = 2,
                chaser = ChaserType.CARO,
                title = "Lluvia de Notificaciones",
                subtitle = "Caro dispara Control Parental con alertas distractivas in-game.",
                missionGoalText = "Alcanza 440 pts y supera 1 reto de concentración",
                targetScore = 440,
                targetDodges = 5,
                targetChallenges = 1,
                speedMultiplier = 1.09f,
                pressureMultiplier = 1.08f,
                obstacleDensityMultiplier = 1.15f,
                rewardCoins = 65
            ),
            CampaignStageSpec(
                stageNumber = 3,
                chaser = ChaserType.CARO,
                title = "Límite de WiFi",
                subtitle = "Bloqueos temporales de poder y ráfagas aceleradas si fallas.",
                missionGoalText = "Alcanza 630 pts y supera 2 retos de concentración",
                targetScore = 630,
                targetDodges = 7,
                targetChallenges = 2,
                speedMultiplier = 1.16f,
                pressureMultiplier = 1.16f,
                obstacleDensityMultiplier = 1.25f,
                rewardCoins = 90
            ),
            CampaignStageSpec(
                stageNumber = 4,
                chaser = ChaserType.CARO,
                title = "El Control Total",
                subtitle = "JEFE FINAL: Caro desata todas sus mecánicas de persecución.",
                missionGoalText = "Supera El Control Total llevando su resistencia al 0%",
                targetScore = 540,
                targetDodges = 6,
                targetChallenges = 2,
                speedMultiplier = 1.20f,
                pressureMultiplier = 1.22f,
                obstacleDensityMultiplier = 1.32f,
                rewardCoins = caroBoss.rewardCoins,
                isBossStage = true,
                bossSpec = caroBoss
            )
        )
    )

    val allCampaigns: List<CampaignDefinition> = listOf(
        nutriologaCampaign,
        canivareCampaign,
        caroCampaign
    )

    fun forChaser(chaser: ChaserType): CampaignDefinition = when (chaser) {
        ChaserType.LA_NUTRIOLOGA -> nutriologaCampaign
        ChaserType.LA_CANIVARE -> canivareCampaign
        ChaserType.CARO -> caroCampaign
    }

    fun stageFor(chaser: ChaserType, stageNumber: Int): CampaignStageSpec {
        val campaign = forChaser(chaser)
        return campaign.stages.firstOrNull { it.stageNumber == stageNumber } ?: campaign.stages.first()
    }

    fun bossStageFor(chaser: ChaserType): CampaignStageSpec {
        val campaign = forChaser(chaser)
        return campaign.stages.last()
    }

    fun createQuickChallenge(
        id: Long,
        chaser: ChaserType,
        difficultyTier: Int,
        isBossPhase: Boolean
    ): QuickChallengeState {
        return when (chaser) {
            ChaserType.LA_NUTRIOLOGA -> {
                val templates = listOf(
                    Triple("¿Mejor energía para correr?", listOf("🍏 Fruta + Agua", "🍩 3 Donas", "🥤 Gaseosa"), 0),
                    Triple("¿Qué recarga más rápido?", listOf("🍟 Papas Fritas", "💧 Botella de Agua", "🍬 Golosinas"), 1),
                    Triple("¡Pausa activa express!", listOf("🛋️ Siesta larga", "🍪 Galletitas", "🏃 Estirar y trotar"), 2),
                    Triple("¿Merienda de campeón?", listOf("🥗 Yogur y fruta", "🍰 Torta doble", "🍭 Caramelo"), 0)
                )
                val pick = templates[(id.toInt() + difficultyTier).mod(templates.size)]
                QuickChallengeState(
                    id = id,
                    kind = QuickChallengeKind.NUTRITION_CHOICE,
                    chaser = chaser,
                    badgeTitle = if (isBossPhase) "🍏 DECISIÓN SALUDABLE" else "🥗 RÉGIMEN ESTRICTO",
                    prompt = pick.first,
                    options = pick.second,
                    correctIndex = pick.third,
                    remainingSec = if (isBossPhase) 5.5f else 6.5f,
                    maxDurationSec = if (isBossPhase) 5.5f else 6.5f,
                    isBossPhase = isBossPhase
                )
            }

            ChaserType.LA_CANIVARE -> {
                val tier = difficultyTier.coerceIn(1, 4)
                val (prompt, answer, wrongA, wrongB) = when ((id.toInt() + tier).mod(4)) {
                    0 -> {
                        val a = 4 + tier * 2 + (id % 5).toInt()
                        val b = 3 + tier + ((id * 3) % 4).toInt()
                        val ans = a + b
                        QuadQuiz("¿Cuánto es $a + $b?", ans, ans + 2, (ans - 3).coerceAtLeast(1))
                    }
                    1 -> {
                        val a = 2 + tier + (id % 3).toInt()
                        val b = 3 + ((id * 2) % 4).toInt()
                        val ans = a * b
                        QuadQuiz("¿Cuánto es $a × $b?", ans, ans + a, (ans - 2).coerceAtLeast(2))
                    }
                    2 -> {
                        val a = 14 + tier * 3 + (id % 5).toInt()
                        val b = 5 + (id % 4).toInt()
                        val ans = a - b
                        QuadQuiz("¿Cuánto es $a - $b?", ans, ans + 3, (ans - 2).coerceAtLeast(1))
                    }
                    else -> {
                        val a = 6 + tier * 2
                        val b = 4 + (id % 5).toInt()
                        val ans = a + b
                        QuadQuiz("¡Cálculo rápido! $a + $b =", ans, ans - 1, ans + 4)
                    }
                }
                val slot = (id.toInt() % 3)
                val options = when (slot) {
                    0 -> listOf("$answer", "$wrongA", "$wrongB")
                    1 -> listOf("$wrongA", "$answer", "$wrongB")
                    else -> listOf("$wrongA", "$wrongB", "$answer")
                }
                QuickChallengeState(
                    id = id,
                    kind = QuickChallengeKind.SCHOOL_QUIZ,
                    chaser = chaser,
                    badgeTitle = if (isBossPhase) "🎓 PRUEBA DEL EXAMEN" else "📚 TAREA URGENTE",
                    prompt = prompt,
                    options = options,
                    correctIndex = slot,
                    remainingSec = if (isBossPhase) 5.8f else 6.8f,
                    maxDurationSec = if (isBossPhase) 5.8f else 6.8f,
                    isBossPhase = isBossPhase
                )
            }

            ChaserType.CARO -> {
                val templates = listOf(
                    Triple("¡Alerta de pantalla! ¿Cómo sigues enfocado?", listOf("🎯 ENFOCAR", "📱 Ver Reels", "💬 Chatear"), 0),
                    Triple("¡Notificaciones de Caro! Ignora la distracción:", listOf("🔔 Abrir Chat", "🧘 MODO FOCO", "🎮 Minijuego"), 1),
                    Triple("¡Límite de uso ficticio! Despeja la pista:", listOf("📺 Ver Videos", "📩 Leer Spam", "📡 SEÑAL CLARA"), 2),
                    Triple("¡Control Parental en juego! Mantén el rumbo:", listOf("⚡ SEGUIR PISTA", "📸 Selfie", "🛒 Ofertas"), 0)
                )
                val pick = templates[(id.toInt() + difficultyTier).mod(templates.size)]
                QuickChallengeState(
                    id = id,
                    kind = QuickChallengeKind.FOCUS_ALERT,
                    chaser = chaser,
                    badgeTitle = if (isBossPhase) "👑 RETO CONTROL TOTAL" else "📵 CONTROL PARENTAL",
                    prompt = pick.first,
                    options = pick.second,
                    correctIndex = pick.third,
                    remainingSec = if (isBossPhase) 5.5f else 6.5f,
                    maxDurationSec = if (isBossPhase) 5.5f else 6.5f,
                    isBossPhase = isBossPhase
                )
            }
        }
    }

    fun caroNotificationTemplate(seed: Int): Triple<String, String, String> {
        val alerts = listOf(
            Triple("⏰ Tiempo de Pantalla", "¡Caro revisa tu límite en el juego!", "📵"),
            Triple("🔔 Aviso Familiar", "¡Dejá de mirar notificaciones y esquivá!", "📱"),
            Triple("📶 Señal Restringida", "¡Concentración activa para no tropezar!", "📡"),
            Triple("🔒 Modo Juego Seguro", "¡Poder bloqueado unos segundos en la partida!", "🔒")
        )
        return alerts[seed.mod(alerts.size)]
    }

    private data class QuadQuiz(
        val prompt: String,
        val answer: Int,
        val wrongA: Int,
        val wrongB: Int
    )
}
