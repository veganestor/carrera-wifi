package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.audio.VoiceBubbleState
import com.example.ui.theme.BerryMom
import com.example.ui.theme.DadBlue
import com.example.ui.theme.LimeLudma
import com.example.ui.theme.SunsetCoral

enum class FamilyCharacter(
    val displayName: String,
    val roleLabel: String,
    val bio: String,
    val perkLabel: String,
    @DrawableRes val imageRes: Int,
    @DrawableRes val spriteSheetRes: Int,
    @DrawableRes val rearSpriteSheetRes: Int,
    val accentColor: Color,
    val isPlayableRunner: Boolean,
    val phoneScoreMultiplier: Float = 1f,
    val homeRechargeMultiplier: Float = 1f,
    val caroResistanceMultiplier: Float = 1f
) {
    GIULY(
        displayName = "Giuly",
        roleLabel = "Hija Mayor",
        bio = "Experta encontrando señal 5G y celulares por todo el barrio.",
        perkLabel = "+25% puntos por celular",
        imageRes = R.drawable.img_portrait_giuly_3d,
        spriteSheetRes = R.drawable.img_edit_giuly_3d_1797862288805,
        rearSpriteSheetRes = R.drawable.img_rear_giuly_complete_3d,
        accentColor = SunsetCoral,
        isPlayableRunner = true,
        phoneScoreMultiplier = 1.25f,
        homeRechargeMultiplier = 1.05f,
        caroResistanceMultiplier = 1.0f
    ),
    LUDMA(
        displayName = "Ludma",
        roleLabel = "Hija Menor",
        bio = "Súper ágil y maestra de recargar energía en la cama o viendo tele.",
        perkLabel = "+40% recarga en Cama y TV",
        imageRes = R.drawable.img_portrait_ludma_3d,
        spriteSheetRes = R.drawable.img_front_ludma_3d_1797861570507,
        rearSpriteSheetRes = R.drawable.img_rear_ludma_3d_1797863021323,
        accentColor = LimeLudma,
        isPlayableRunner = true,
        phoneScoreMultiplier = 1.05f,
        homeRechargeMultiplier = 1.40f,
        caroResistanceMultiplier = 1.0f
    ),
    NESTOR(
        displayName = "Nestor",
        roleLabel = "El Padre",
        bio = "Acompaña a sus hijas en la fuga y aguanta mejor los retos de Caro.",
        perkLabel = "-30% desgaste cerca de Caro",
        imageRes = R.drawable.img_portrait_nestor_3d,
        spriteSheetRes = R.drawable.img_front_nestor_3d_1797861576803,
        rearSpriteSheetRes = R.drawable.img_rear2_nestor_3d_1797863070045,
        accentColor = DadBlue,
        isPlayableRunner = true,
        phoneScoreMultiplier = 1.0f,
        homeRechargeMultiplier = 1.1f,
        caroResistanceMultiplier = 0.70f
    ),
    CARO(
        displayName = "Caro",
        roleLabel = "La Madre",
        bio = "¡Atenta a todo! Persigue a la familia por los suburbios para sacarlos de las pantallas.",
        perkLabel = "Persigue y manda a hacer tareas",
        imageRes = R.drawable.img_portrait_caro_3d,
        spriteSheetRes = R.drawable.img_front_caro_3d_1797861574512,
        rearSpriteSheetRes = R.drawable.img_rear_caro_3d_1797863072790,
        accentColor = BerryMom,
        isPlayableRunner = false
    );

    companion object {
        val playableRunners: List<FamilyCharacter> = listOf(GIULY, LUDMA, NESTOR)
        fun playableFromName(name: String?): FamilyCharacter? =
            playableRunners.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}

enum class GamePhase {
    LOBBY,
    SHOP,
    MISSIONS,
    RUNNING,
    PAUSED_FOR_QUESTION,
    RESUMING,
    HOME_RECHARGE,
    GROUNDED_CHORE,
    PAUSED,
    STAGE_VICTORY,
    GAME_OVER
}

enum class EntityType {
    PHONE,
    GOLDEN_PHONE,
    WIFI_ZONE,
    DEAD_ZONE,
    CHORE_OBSTACLE,
    HYDRATION_PICKUP,
    HOME_PORTAL,
    ALLY_BOOST,
    SPEED_BOOST,
    SHIELD_ITEM
}

data class RoadEntity(
    val id: Long,
    val type: EntityType,
    val lane: Int, // 0 = left, 1 = center, 2 = right
    val y: Float, // 0f horizon -> 1.15f past camera
    val height: Float = 0.08f,
    val label: String = "",
    val collected: Boolean = false,
    val allyCharacter: FamilyCharacter? = null,
    val isHighObstacle: Boolean = false,
    val obstacleTheme: ObstacleTheme = ObstacleTheme.FAMILY_CHORE,
    val obstacleEmoji: String = "⚠️",
    val chaserSurgeMeters: Float = 16f
)

data class FloatingToast(
    val id: Long,
    val text: String,
    val lane: Int,
    val y: Float,
    val color: Color,
    val life: Float = 1f // 1f -> 0f
)

enum class HomeRechargeMode {
    NONE,
    BED_WITH_PHONE,
    WATCHING_TV
}

data class HouseChore(
    val title: String,
    val emoji: String,
    val caroQuote: String,
    val requiredTaps: Int
)

data class CityLevelTheme(
    val level: Int,
    val name: String,
    val skyTop: Color,
    val skyBottom: Color,
    val sunColor: Color,
    val grassLight: Color,
    val grassDark: Color,
    val roadColor: Color,
    val sidewalkColor: Color,
    val houseWalls: List<Color>,
    val roofColors: List<Color>,
    val isNight: Boolean,
    val roadSpeed: Float,
    val spawnIntervalSec: Float,
    val caroBasePressure: Float,
    val targetScoreForNext: Int
)

object LevelCatalog {
    fun forLevel(level: Int): CityLevelTheme {
        return when (level) {
            1 -> CityLevelTheme(
                level = 1,
                name = "Barrio Los Robles",
                skyTop = Color(0xFF3E92CC),
                skyBottom = Color(0xFFD8F3DC),
                sunColor = Color(0xFFFFF3B0),
                grassLight = Color(0xFF52B788),
                grassDark = Color(0xFF2D6A4F),
                roadColor = Color(0xFF3E4451),
                sidewalkColor = Color(0xFFD8CFC2),
                houseWalls = listOf(Color(0xFFF3E5D0), Color(0xFFE7D8C9), Color(0xFFDCE6E2), Color(0xFFF6DFCA)),
                roofColors = listOf(Color(0xFFA44A3F), Color(0xFF5C6B73), Color(0xFF7F4F24), Color(0xFF4A5759)),
                isNight = false,
                roadSpeed = 0.42f,
                spawnIntervalSec = 1.05f,
                caroBasePressure = 1.0f,
                targetScoreForNext = 180
            )
            2 -> CityLevelTheme(
                level = 2,
                name = "Suburbio del Parque",
                skyTop = Color(0xFF2B82C9),
                skyBottom = Color(0xFFB5E2FA),
                sunColor = Color(0xFFFFE69A),
                grassLight = Color(0xFF4CAF50),
                grassDark = Color(0xFF2E7D32),
                roadColor = Color(0xFF363C4A),
                sidewalkColor = Color(0xFFD4CBBF),
                houseWalls = listOf(Color(0xFFF5E6CC), Color(0xFFDAD7CD), Color(0xFFE9D8C8), Color(0xFFCBD9E6)),
                roofColors = listOf(Color(0xFF9B3D2C), Color(0xFF495057), Color(0xFF6F4E37), Color(0xFF354F52)),
                isNight = false,
                roadSpeed = 0.50f,
                spawnIntervalSec = 0.92f,
                caroBasePressure = 1.25f,
                targetScoreForNext = 420
            )
            3 -> CityLevelTheme(
                level = 3,
                name = "Tarde en el Barrio",
                skyTop = Color(0xFFE07A5F),
                skyBottom = Color(0xFFF4D58D),
                sunColor = Color(0xFFFFB703),
                grassLight = Color(0xFF5E8C4A),
                grassDark = Color(0xFF3A5A32),
                roadColor = Color(0xFF323344),
                sidewalkColor = Color(0xFFD8BEA4),
                houseWalls = listOf(Color(0xFFF2D0A4), Color(0xFFE8C1A0), Color(0xFFDFC7B8), Color(0xFFE5CFAF)),
                roofColors = listOf(Color(0xFF8C2F39), Color(0xFF582F0E), Color(0xFF4A4E69), Color(0xFF6B3E2E)),
                isNight = false,
                roadSpeed = 0.58f,
                spawnIntervalSec = 0.80f,
                caroBasePressure = 1.50f,
                targetScoreForNext = 760
            )
            4 -> CityLevelTheme(
                level = 4,
                name = "Atardecer Residencial",
                skyTop = Color(0xFF3D348B),
                skyBottom = Color(0xFFF18701),
                sunColor = Color(0xFFFF9F1C),
                grassLight = Color(0xFF3B6B4C),
                grassDark = Color(0xFF224231),
                roadColor = Color(0xFF27293B),
                sidewalkColor = Color(0xFFB7A6B2),
                houseWalls = listOf(Color(0xFFDCC6B6), Color(0xFFCBB6C2), Color(0xFFD9C3AA), Color(0xFFBFC4D6)),
                roofColors = listOf(Color(0xFF6B2D38), Color(0xFF3D3D56), Color(0xFF593825), Color(0xFF2B3A4A)),
                isNight = true,
                roadSpeed = 0.66f,
                spawnIntervalSec = 0.70f,
                caroBasePressure = 1.78f,
                targetScoreForNext = 1180
            )
            else -> {
                val extra = (level - 5).coerceAtLeast(0)
                CityLevelTheme(
                    level = level,
                    name = if (level == 5) "Suburbio 5G Nocturno" else "¡Barrio Modo Turbo $level!",
                    skyTop = Color(0xFF0B132B),
                    skyBottom = Color(0xFF1C2541),
                    sunColor = Color(0xFFE0FBFC),
                    grassLight = Color(0xFF1E4D3B),
                    grassDark = Color(0xFF102A22),
                    roadColor = Color(0xFF1B1F30),
                    sidewalkColor = Color(0xFF5C627A),
                    houseWalls = listOf(Color(0xFF8C92AC), Color(0xFF9C8F88), Color(0xFF7D8597), Color(0xFF928E9C)),
                    roofColors = listOf(Color(0xFF3A2D34), Color(0xFF23293F), Color(0xFF42322A), Color(0xFF1E2D3D)),
                    isNight = true,
                    roadSpeed = (0.74f + extra * 0.06f).coerceAtMost(1.08f),
                    spawnIntervalSec = (0.62f - extra * 0.04f).coerceAtLeast(0.42f),
                    caroBasePressure = 2.05f + extra * 0.28f,
                    targetScoreForNext = 1180 + (level - 4) * 520
                )
            }
        }
    }

    val chores = listOf(
        HouseChore("Tender la cama", "🛏️", "¡Sin celular hasta que la cama quede impecable!", 7),
        HouseChore("Lavar los platos", "🍽️", "¡Menos pantallas y más ayuda en la cocina!", 8),
        HouseChore("Hacer la tarea", "📚", "¡Primero matemática y lengua, después vemos!", 9),
        HouseChore("Ordenar el cuarto", "🧹", "¡Miren ese desorden! ¡A juntar todo ahora!", 8),
        HouseChore("Pasear al perro", "🐕", "¡A tomar aire libre sin mirar el teléfono!", 7)
    )

    val caroChasingQuotes = listOf(
        "¡Dejen el celular!",
        "¡Basta de pantallas!",
        "¡A hacer la tarea!",
        "¡Se acaba el WiFi!",
        "¡Ya los alcanzo!",
        "¡A ordenar el cuarto!"
    )
}

data class GameUiState(
    val phase: GamePhase = GamePhase.LOBBY,
    val selectedRunner: FamilyCharacter = FamilyCharacter.GIULY,
    val score: Int = 0,
    val phonesCollected: Int = 0,
    val wifiZonesUsed: Int = 0,
    val level: Int = 1,
    val levelName: String = "Barrio Los Robles",
    val levelBannerText: String? = null,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val energy: Float = 100f, // 0..100
    val caroDistance: Float = 72f, // 0 (caught!) .. 100 (far behind)
    val activeChaser: ChaserType = ChaserType.forRunner(FamilyCharacter.GIULY),
    val chaserEntranceProgress: Float = 1f, // 0f -> 1f dramatic chaser arrival animation
    val chaserFrustratedSec: Float = 0f, // > 0f when chaser shakes fist/clipboard/folder
    val chaserSurgeSec: Float = 0f, // > 0f during intensified pursuit burst
    val caroLane: Int = 1,
    val caroVisualLane: Float = 1f,
    val caroQuote: String = ChaserType.LA_NUTRIOLOGA.chaseQuotes.first(),
    val playerLane: Int = 1,
    val playerVisualLane: Float = 1f,
    val playerLaneTilt: Float = 0f, // -1f..1f leaning into turns
    val playerJumpHeight: Float = 0f, // 0f ground -> ~0.48f peak leap
    val playerJumpVelocity: Float = 0f,
    val playerSlideSec: Float = 0f, // > 0f while ducking/sliding
    val playerHitReactionSec: Float = 0f, // > 0f stumble/wince recoil on obstacle hit
    val playerCelebrateSec: Float = 0f, // > 0f triumphant celebration on clean escape/level-up
    val playerDodgeSec: Float = 0f, // > 0f crisp agile weave boost after dodging obstacle
    val gestureHintSec: Float = 0f, // brief startup gesture guide
    val runAnimPhase: Float = 0f, // radians for continuous limb animation
    val combo: Int = 0,
    val inWifiZone: Boolean = false,
    val inDeadZone: Boolean = false,
    val caroDrainingEnergy: Boolean = false,
    val invulnerableSec: Float = 0f,
    val speedBoostSec: Float = 0f,
    val speedBoostMaxSec: Float = 5.0f,
    val shieldSec: Float = 0f,
    val shieldMaxSec: Float = 8.0f,
    // Character Active Abilities & Cooldowns
    val activeAbility: CharacterAbility? = null,
    val activeAbilityRemainingSec: Float = 0f,
    val abilityCooldowns: Map<FamilyCharacter, Float> = FamilyCharacter.playableRunners.associateWith { 0f },
    val scrollOffset: Float = 0f,
    val entities: List<RoadEntity> = emptyList(),
    val toasts: List<FloatingToast> = emptyList(),
    val particles: List<Particle3D> = emptyList(),
    // Home recharge (Bed / TV) state
    val homeVisitsAvailable: Int = 2,
    val homeRechargeMode: HomeRechargeMode = HomeRechargeMode.NONE,
    val homeCaroSuspicion: Float = 0f,
    val homeEnergyGained: Float = 0f,
    val homeBustedByCaro: Boolean = false,
    // Grounded chore mini-game state
    val currentChore: HouseChore = LevelCatalog.chores.first(),
    val choreTapsDone: Int = 0,
    val choreCompleted: Boolean = false,
    // Records, currency, customization & settings
    val bestScore: Int = 0,
    val bestLevel: Int = 1,
    val bestPhones: Int = 0,
    val coins: Int = 60,
    val runCoinsEarned: Int = 0,
    val unlockedItemIds: Set<String> = setOf(OutfitStyle.ORIGINAL.id, AccessoryStyle.NONE.id),
    val characterLoadouts: Map<FamilyCharacter, CharacterLoadout> = FamilyCharacter.entries.associateWith { CharacterLoadout() },
    // Daily Missions & Achievements state
    val missionDayKey: String = MissionCatalog.currentDayKey(),
    val dailyMissions: List<ChallengeItemUi> = emptyList(),
    val dailyBonusChestClaimed: Boolean = false,
    val achievements: List<ChallengeItemUi> = emptyList(),
    val missionsInitialTabIsAchievements: Boolean = false,
    val recentlyUnlockedOutfitBanner: OutfitStyle? = null,
    // Dynamic Weather & Lighting state
    val weatherPreference: WeatherPreference = WeatherPreference.DYNAMIC,
    val activeWeather: WeatherCondition = WeatherCondition.SUNNY_DAY,
    val weatherTimeSec: Float = 0f,
    val lightningFlash: Float = 0f,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val voicesEnabled: Boolean = true,
    val activeVoiceBubble: VoiceBubbleState? = null,
    val isNewRecord: Boolean = false,
    // Universal Chaser Selection, Campaigns, Exclusive Mechanics & Final Bosses
    val selectedChaser: ChaserType = ChaserType.LA_NUTRIOLOGA,
    val runMode: GameRunMode = GameRunMode.CAMPAIGN,
    val selectedCampaignStageByChaser: Map<ChaserType, Int> = ChaserType.entries.associateWith { 1 },
    val campaignProgressMap: Map<ChaserType, CampaignProgress> = ChaserType.entries.associateWith { CampaignProgress(it) },
    val activeCampaignStage: CampaignStageSpec? = null,
    val stageDodgesDone: Int = 0,
    val stageChallengesSolved: Int = 0,
    val activeChaserAbility: ChaserSpecialAbility? = null,
    val chaserAbilityRemainingSec: Float = 0f,
    val runnerAbilityBlockedSec: Float = 0f,
    val caroNotifications: List<InGameNotificationPopup> = emptyList(),
    val caroMistakeStreak: Int = 0,
    val activeQuickChallenge: QuickChallengeState? = null,
    val bossState: BossBattleState = BossBattleState(),
    val stageVictorySummary: StageVictorySummary? = null,
    // Exclusive Escape Vehicles (coexists with Character Abilities & Universal Chasers)
    val vehicleUpgrades: Map<EscapeVehicleType, VehicleUpgradeState> = EscapeVehicleType.entries.associateWith { VehicleUpgradeState(it) },
    val unlockedVehicleSkinIds: Set<String> = setOf(VehicleSkinStyle.CLASSIC.id),
    val activeVehicleState: ActiveVehicleRuntimeState = ActiveVehicleRuntimeState(),
    val vehicleCooldowns: Map<EscapeVehicleType, Float> = EscapeVehicleType.entries.associateWith { 0f },
    // Centralized Difficulty System, Ergonomic Control Size & Smart Resume Transition
    val selectedDifficulty: GameDifficulty = GameDifficulty.NORMAL,
    val controlSizeMode: ControlSizeMode = ControlSizeMode.LARGE,
    val resumingCountdownSec: Float = 0f,
    val showDifficultyModal: Boolean = false
) {
    fun loadoutFor(character: FamilyCharacter): CharacterLoadout {
        return characterLoadouts[character] ?: CharacterLoadout()
    }

    fun vehicleUpgradeFor(vehicle: EscapeVehicleType): VehicleUpgradeState {
        return vehicleUpgrades[vehicle] ?: VehicleUpgradeState(vehicle)
    }

    fun campaignProgressFor(chaser: ChaserType): CampaignProgress {
        return campaignProgressMap[chaser] ?: CampaignProgress(chaser)
    }

    fun selectedStageNumberFor(chaser: ChaserType): Int {
        return (selectedCampaignStageByChaser[chaser] ?: 1).coerceIn(1, 4)
    }

    val selectedCampaignStageSpec: CampaignStageSpec
        get() = CampaignCatalog.stageFor(selectedChaser, selectedStageNumberFor(selectedChaser))

    val isRunnerAbilityBlockedByCaro: Boolean
        get() = runnerAbilityBlockedSec > 0.05f

    val dailyMissionsClaimedCount: Int
        get() = dailyMissions.count { it.claimed }

    val dailyBonusChestReady: Boolean
        get() = dailyMissionsClaimedCount >= MissionCatalog.DAILY_BONUS_CHEST_REQUIRED && !dailyBonusChestClaimed

    val claimableDailyCount: Int
        get() = dailyMissions.count { it.isClaimable } + if (dailyBonusChestReady) 1 else 0

    val claimableAchievementsCount: Int
        get() = achievements.count { it.isClaimable }

    val totalClaimableRewardsCount: Int
        get() = claimableDailyCount + claimableAchievementsCount

    val selectedAbility: CharacterAbility?
        get() = CharacterAbility.forCharacter(selectedRunner)

    val selectedAbilityCooldownSec: Float
        get() = abilityCooldowns[selectedRunner] ?: 0f

    val isSelectedAbilityActive: Boolean
        get() = activeAbility != null && activeAbility.owner == selectedRunner && activeAbilityRemainingSec > 0f

    val isSelectedAbilityReady: Boolean
        get() = selectedAbility != null && !isSelectedAbilityActive && selectedAbilityCooldownSec <= 0.05f && !isRunnerAbilityBlockedByCaro

    val selectedVehicle: EscapeVehicleType?
        get() = EscapeVehicleType.forRunner(selectedRunner)

    val selectedVehicleUpgrades: VehicleUpgradeState?
        get() = selectedVehicle?.let { vehicleUpgradeFor(it) }

    val selectedVehicleCooldownSec: Float
        get() = selectedVehicle?.let { vehicleCooldowns[it] ?: 0f } ?: 0f

    val isVehicleRidingOrTransitioning: Boolean
        get() = activeVehicleState.isActiveOrTransitioning

    val isSelectedVehicleActive: Boolean
        get() = selectedVehicle != null && activeVehicleState.vehicle == selectedVehicle && activeVehicleState.isActiveOrTransitioning

    val isSelectedVehicleReady: Boolean
        get() = selectedVehicle != null && !isVehicleRidingOrTransitioning && selectedVehicleCooldownSec <= 0.05f
}
