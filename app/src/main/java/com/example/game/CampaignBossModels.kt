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

enum class QuestionChallengeOutcome {
    PENDING,
    CORRECT,
    WRONG,
    TIMEOUT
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
    val isBossPhase: Boolean = false,
    val difficulty: GameDifficulty = GameDifficulty.NORMAL,
    val rewardScore: Int = 50,
    val rewardCoins: Int = 12,
    val selectedOptionIndex: Int? = null,
    val outcome: QuestionChallengeOutcome = QuestionChallengeOutcome.PENDING,
    val feedbackRemainingSec: Float = 0f,
    val explanationText: String = ""
) {
    val isLocked: Boolean
        get() = outcome != QuestionChallengeOutcome.PENDING || selectedOptionIndex != null

    val correctAnswerText: String
        get() = options.getOrNull(correctIndex).orEmpty()
}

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
        isBossPhase: Boolean,
        difficulty: GameDifficulty = GameDifficulty.NORMAL
    ): QuickChallengeState {
        val diffCfg = difficulty.config
        val durationSec = difficulty.questionDurationSec(isBossPhase)
        val rewardScore = (diffCfg.questionBonusScore + if (isBossPhase) 20 else 0)
        val rewardCoins = (diffCfg.questionBonusCoins + if (isBossPhase) 4 else 0)

        return when (chaser) {
            ChaserType.LA_NUTRIOLOGA -> {
                val templates = when (difficulty) {
                    GameDifficulty.EASY -> listOf(
                        Quiz4("¿Cuál te da mejor energía para correr?", listOf("🍏 Fruta fresca y agua", "🍩 Tres donas", "🥤 Gaseosa azucarada", "🍟 Papas fritas"), 0, "La fruta natural y el agua hidratan y dan energía constante."),
                        Quiz4("¿Qué bebida hidrata mejor en una carrera?", listOf("🍬 Jugo con azúcar", "💧 Agua fresca", "🍫 Batido pesado", "🧁 Crema dulce"), 1, "El agua fresca es la mejor opción para hidratarte al correr."),
                        Quiz4("¡Pausa activa express! ¿Qué eliges?", listOf("🛋️ Quedarte inmóvil", "🍪 Comer galletitas", "🏃 Estirar y trotar", "🍭 Chupetín"), 2, "Estirar y moverte activa la circulación y te da agilidad."),
                        Quiz4("¿Cuál es la merienda de campeón?", listOf("🍰 Torta doble", "🍔 Comida rápida", "🍬 Caramelos", "🥗 Yogur con fruta"), 3, "Yogur con fruta aporta proteínas y vitaminas equilibradas.")
                    )
                    GameDifficulty.NORMAL -> listOf(
                        Quiz4("¿Qué alimento aporta fibra y energía sostenida?", listOf("🥣 Avena con banana", "🍩 Glaseado frito", "🥤 Refresco cola", "🍟 Snacks salados"), 0, "La avena y la banana liberan energía de forma gradual."),
                        Quiz4("¿Cuándo conviene tomar agua al hacer ejercicio?", listOf("🍭 Solo si hay dulces", "💧 Antes, durante y después", "🚫 Nunca al correr", "☕ Solo café doble"), 1, "Hidratarse antes, durante y después evita la fatiga."),
                        Quiz4("¿Qué hábito ayuda a descansar mejor de noche?", listOf("📱 Pantalla al máximo", "🍫 Azúcar antes de dormir", "😴 Dejar pantallas 30 min antes", "🥤 Bebida energizante"), 2, "Descansar la vista antes de dormir mejora el sueño."),
                        Quiz4("¿Qué plato tiene mejor equilibrio nutritivo?", listOf("🍟 Solo fritos", "🍰 Solo postre", "🌭 Pancho doble", "🥗 Verduras, proteína y cereal"), 3, "Un plato variado combina vitaminas, proteína y energía.")
                    )
                    GameDifficulty.HARD -> listOf(
                        Quiz4("¿Qué nutriente ayuda principalmente a reparar músculos?", listOf("🥚 Proteínas magras", "🍬 Azúcar refinada", "🧈 Grasa trans", "🥤 Jarabe artificial"), 0, "Las proteínas ayudan a recuperar y fortalecer los músculos."),
                        Quiz4("¿Cuál opción tiene mejor índice glucémico para resistencia?", listOf("🍭 Caramelo puro", "🍠 Batata y legumbres", "🍩 Factura glaseada", "🥤 Gaseosa común"), 1, "Los carbohidratos complejos sostienen el rendimiento por más tiempo."),
                        Quiz4("¿Qué mineral clave se pierde al sudar mucho?", listOf("🍬 Sacarosa", "🎨 Colorante", "🧂 Electrolitos y potasio", "🫧 Gas carbónico"), 2, "Reponer agua y electrolitos previene calambres."),
                        Quiz4("¿Cuál combinación es ideal para recuperar tras correr?", listOf("🍟 Papas y gaseosa", "🍰 Torta y crema", "🍪 Galletas dulces", "🍌 Banana, yogur y agua"), 3, "Combina potasio, proteína ligera e hidratación.")
                    )
                }
                val pick = templates[(id.toInt() + difficultyTier).mod(templates.size)]
                QuickChallengeState(
                    id = id,
                    kind = QuickChallengeKind.NUTRITION_CHOICE,
                    chaser = chaser,
                    badgeTitle = if (isBossPhase) "🍏 DECISIÓN SALUDABLE" else "🥗 RÉGIMEN ESTRICTO",
                    prompt = pick.prompt,
                    options = pick.options,
                    correctIndex = pick.correctIndex,
                    remainingSec = durationSec,
                    maxDurationSec = durationSec,
                    isBossPhase = isBossPhase,
                    difficulty = difficulty,
                    rewardScore = rewardScore,
                    rewardCoins = rewardCoins,
                    explanationText = pick.explanation
                )
            }

            ChaserType.LA_CANIVARE -> {
                val tier = (difficultyTier + diffCfg.questionComplexityTier - 1).coerceIn(1, 5)
                val quiz = when (difficulty) {
                    GameDifficulty.EASY -> {
                        val a = 3 + (id % 6).toInt() + tier
                        val b = 2 + ((id * 3) % 5).toInt()
                        if (id % 2L == 0L) {
                            val ans = a + b
                            MathQuiz4("¿Cuánto es $a + $b?", ans, ans + 2, (ans - 1).coerceAtLeast(1), ans + 4, "$a + $b = $ans")
                        } else {
                            val big = a + 7
                            val ans = big - b
                            MathQuiz4("¿Cuánto es $big - $b?", ans, ans + 2, (ans - 2).coerceAtLeast(1), ans + 3, "$big - $b = $ans")
                        }
                    }
                    GameDifficulty.NORMAL -> when ((id.toInt() + tier).mod(3)) {
                        0 -> {
                            val a = 4 + tier + (id % 4).toInt()
                            val b = 3 + ((id * 2) % 4).toInt()
                            val ans = a * b
                            MathQuiz4("¿Cuánto es $a × $b?", ans, ans + a, (ans - 2).coerceAtLeast(2), ans + 3, "$a × $b = $ans")
                        }
                        1 -> {
                            val a = 15 + tier * 3 + (id % 6).toInt()
                            val b = 6 + (id % 5).toInt()
                            val ans = a - b
                            MathQuiz4("¿Cuánto es $a - $b?", ans, ans + 3, (ans - 2).coerceAtLeast(1), ans + 5, "$a - $b = $ans")
                        }
                        else -> {
                            val a = 12 + tier * 2 + (id % 5).toInt()
                            val b = 9 + ((id * 3) % 6).toInt()
                            val ans = a + b
                            MathQuiz4("¡Cálculo mental! $a + $b =", ans, ans - 2, ans + 2, ans + 5, "$a + $b = $ans")
                        }
                    }
                    GameDifficulty.HARD -> when ((id.toInt() + tier).mod(3)) {
                        0 -> {
                            val a = 6 + (id % 5).toInt()
                            val b = 4 + ((id * 2) % 4).toInt()
                            val c = 5 + (id % 6).toInt()
                            val ans = a * b + c
                            MathQuiz4("Resuelve: ($a × $b) + $c =", ans, ans + 4, ans - 3, ans + a, "$a × $b = ${a * b}, más $c = $ans")
                        }
                        1 -> {
                            val b = 3 + (id % 4).toInt()
                            val ans = 6 + tier + ((id * 2) % 5).toInt()
                            val dividend = ans * b
                            MathQuiz4("¿Cuánto es $dividend ÷ $b?", ans, ans + 2, (ans - 1).coerceAtLeast(1), ans + 3, "$dividend ÷ $b = $ans")
                        }
                        else -> {
                            val a = 9 + (id % 4).toInt()
                            val b = 6 + ((id * 3) % 4).toInt()
                            val c = 7 + (id % 5).toInt()
                            val ans = a * b - c
                            MathQuiz4("Resuelve: ($a × $b) - $c =", ans, ans + 3, ans - 4, ans + 6, "$a × $b = ${a * b}, menos $c = $ans")
                        }
                    }
                }
                val distractors = listOf(quiz.wrongA, quiz.wrongB, quiz.wrongC)
                    .distinct()
                    .filter { it != quiz.answer }
                    .toMutableList()
                var filler = quiz.answer + 1
                while (distractors.size < 3) {
                    if (filler != quiz.answer && filler !in distractors) distractors += filler
                    filler++
                }
                val slot = (id.toInt().mod(4))
                val optionList = distractors.take(3).map { "$it" }.toMutableList()
                optionList.add(slot, "${quiz.answer}")

                QuickChallengeState(
                    id = id,
                    kind = QuickChallengeKind.SCHOOL_QUIZ,
                    chaser = chaser,
                    badgeTitle = if (isBossPhase) "🎓 EXAMEN DEFINITIVO" else "📚 TAREA URGENTE",
                    prompt = quiz.prompt,
                    options = optionList,
                    correctIndex = slot,
                    remainingSec = durationSec,
                    maxDurationSec = durationSec,
                    isBossPhase = isBossPhase,
                    difficulty = difficulty,
                    rewardScore = rewardScore,
                    rewardCoins = rewardCoins,
                    explanationText = quiz.explanation
                )
            }

            ChaserType.CARO -> {
                val templates = when (difficulty) {
                    GameDifficulty.EASY -> listOf(
                        Quiz4("¡Alerta de pantalla! ¿Cómo sigues enfocado?", listOf("🎯 Mantener el foco", "📱 Ver videos largos", "💬 Chatear en grupo", "🛒 Mirar ofertas"), 0, "Ignorar distracciones te permite seguir esquivando."),
                        Quiz4("¡Notificaciones de Caro! ¿Qué haces?", listOf("🔔 Abrir cada chat", "🧘 Activar Modo Foco", "🎮 Cambiar de app", "📸 Sacarte una selfie"), 1, "El Modo Foco despeja el ruido y protege tu energía."),
                        Quiz4("¡Límite de uso ficticio! Despeja la pista:", listOf("📺 Ver series ahora", "📩 Leer spam", "📡 Buscar señal clara", "🎵 Cambiar playlist"), 2, "Mantener la vista en la señal limpia te mantiene adelante."),
                        Quiz4("¡Control Parental en juego! Mantén el rumbo:", listOf("📸 Editar fotos", "🛒 Ver tiendas", "💬 Responder memes", "⚡ Seguir la pista"), 3, "Seguir la pista despeja el bloqueo de Caro.")
                    )
                    GameDifficulty.NORMAL -> listOf(
                        Quiz4("Aparecen 3 alertas falsas en pantalla. ¿Cuál es la jugada segura?", listOf("🎯 Silenciar y seguir pista", "🔔 Abrir las 3 alertas", "📱 Detenerte a leer", "🎮 Minimizar el juego"), 0, "Silenciar alertas ficticias evita que Caro te alcance."),
                        Quiz4("¿Qué hábito digital cuida mejor tu vista y energía?", listOf("🌙 Brillo al 100% a oscuras", "👀 Pausas visuales y buena luz", "📱 5 horas sin parar", "🔊 Volumen al máximo"), 1, "Hacer pausas visuales cuida la vista y la concentración."),
                        Quiz4("Caro bloquea tu poder temporalmente. ¿Cómo lo liberas?", listOf("😤 Tocar al azar", "📺 Abrir otra pantalla", "🧠 Resolver el reto con calma", "🛑 Quedarte quieto"), 2, "Resolver el reto con precisión libera tu habilidad."),
                        Quiz4("Señal baja y lluvia de mensajes: ¿cuál es tu prioridad?", listOf("💬 Responder emojis", "📸 Subir historia", "🛒 Ver notificaciones", "📶 Buscar Zona WiFi segura"), 3, "Priorizar la Zona WiFi te recarga y aleja a Caro.")
                    )
                    GameDifficulty.HARD -> listOf(
                        Quiz4("¡Alerta crítica de Control Total! ¿Qué acción desactiva el bloqueo?", listOf("🛡️ Priorizar foco y despejar señal", "🔔 Leer avisos urgentes falsos", "📱 Revisar redes en plena curva", "⚡ Gastar energía sin mirar"), 0, "El foco total neutraliza el bloqueo parental del juego."),
                        Quiz4("Si Caro acelera tras un tropiezo, ¿qué estrategia te salva?", listOf("🛑 Frenar en el mismo carril", "🎯 Encadenar esquive + reto correcto", "💬 Mirar la burbuja de chat", "📉 Ignorar la barra de energía"), 1, "Encadenar esquives y respuestas correctas corta su racha."),
                        Quiz4("¿Cuál acción demuestra mejor autocontrol digital?", listOf("📱 Usar celular caminando en la calle", "🌙 Trasnochar con notificaciones", "⏱️ Cumplir tiempos y pausas activas", "🔔 Activar todas las alertas"), 2, "Equilibrar pantallas con pausas mantiene el control."),
                        Quiz4("¡Trampa de notificaciones dobles! Identifica la opción segura:", listOf("🎁 '¡Ganaste un premio falso!'", "📩 'Abre este enlace raro'", "🔔 'Chat urgente sin parar'", "🔒 'Ignorar distracción y avanzar'"), 3, "Ignorar distractores y mensajes sospechosos te mantiene a salvo.")
                    )
                }
                val pick = templates[(id.toInt() + difficultyTier).mod(templates.size)]
                QuickChallengeState(
                    id = id,
                    kind = QuickChallengeKind.FOCUS_ALERT,
                    chaser = chaser,
                    badgeTitle = if (isBossPhase) "👑 RETO CONTROL TOTAL" else "📵 CONTROL PARENTAL",
                    prompt = pick.prompt,
                    options = pick.options,
                    correctIndex = pick.correctIndex,
                    remainingSec = durationSec,
                    maxDurationSec = durationSec,
                    isBossPhase = isBossPhase,
                    difficulty = difficulty,
                    rewardScore = rewardScore,
                    rewardCoins = rewardCoins,
                    explanationText = pick.explanation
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

    private data class Quiz4(
        val prompt: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String
    )

    private data class MathQuiz4(
        val prompt: String,
        val answer: Int,
        val wrongA: Int,
        val wrongB: Int,
        val wrongC: Int,
        val explanation: String
    )
}
