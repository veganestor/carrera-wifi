package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.FamilyVoiceEngine
import com.example.audio.GameAudioEngine
import com.example.audio.MusicMood
import com.example.audio.SfxType
import com.example.audio.VoiceReactionEvent
import com.example.data.GamePreferences
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sign
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = GamePreferences(application.applicationContext)
    private val audioEngine = GameAudioEngine()
    private val voiceEngine = FamilyVoiceEngine(application.applicationContext, audioEngine)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var loopJob: Job? = null
    private var voiceBubbleJob: Job? = null
    private var nextEntityId = 1L
    private var nextToastId = 1L
    private var nextChallengeId = 1L
    private var nextNotificationId = 1L
    private var spawnAccumulator = 0f
    private var quoteTimer = 0f
    private var wifiSoundCooldown = 0f
    private var caroVoiceTauntCooldown = 3.5f
    private var particleTrailAccumulator = 0f
    private var bannerTimer = 0f
    private var distanceScoreAccumulator = 0f
    private var weatherShiftTimer = 18f
    private var lightningCooldown = 5.5f
    private var cooldownTapToastAtMs = 0L
    private var chaserAbilityCooldownSec = 9.5f
    private var bossPassiveDamageAcc = 0f
    private var hasAppliedInitialSelection = false
    private var chaserBanterTimer = 8.5f
    private var chaserFootstepCooldown = 0f
    private var proximityRadarCooldown = 0f
    private var proximitySirenCooldown = 0f
    private var deviceRingAlertCooldown = 0f
    private var criticalDeviceAlarmCooldown = 0f
    private var deadZoneAlertCooldown = 0f
    private var footstepSideToggle = false
    private var wasInCriticalProximity = false
    private var lowEnergyWarned = false
    private var lowVehicleBatteryWarned = false
    private var tripReactionToggle = false

    // Saved & live challenge tracking state
    private var currentDayKey = MissionCatalog.currentDayKey()
    private var savedDailyStats = MissionProgressStats()
    private var savedLifetimeStats = MissionProgressStats()
    private var claimedDailyIds: Set<String> = emptySet()
    private var dailyBonusClaimed = false
    private var claimedAchievementIds: Set<String> = emptySet()

    // Unflushed in-run deltas (flushed to DataStore on key run events & run end)
    private var unflushedPhones = 0
    private var unflushedWifi = 0
    private var unflushedPowerUps = 0
    private var unflushedHomeRecharges = 0
    private var unflushedChores = 0
    private var unflushedScore = 0
    private var runMaxLevel = 1
    private var runPeakScore = 0
    private var announcedCompletedIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            preferences.recordsFlow.collect { records ->
                audioEngine.setSfxEnabled(records.soundEnabled)
                audioEngine.setMusicEnabled(records.musicEnabled)
                voiceEngine.setEnabled(records.voicesEnabled)
                currentDayKey = records.dailyDayKey
                savedDailyStats = records.dailyStats
                savedLifetimeStats = records.lifetimeStats
                claimedDailyIds = records.claimedDailyMissionIds
                dailyBonusClaimed = records.dailyBonusChestClaimed
                claimedAchievementIds = records.claimedAchievementIds
                val dailyList = buildDailyMissionUiList()
                val achList = buildAchievementUiList()
                val applySavedSelection = !hasAppliedInitialSelection
                hasAppliedInitialSelection = true
                _uiState.update { state ->
                    val nextActiveWeather = records.weatherPreference.forcedWeather ?: state.activeWeather
                    val nextRunner = if (applySavedSelection && state.phase == GamePhase.LOBBY) {
                        records.selectedRunner
                    } else {
                        state.selectedRunner
                    }
                    val nextChaser = if (applySavedSelection && state.phase == GamePhase.LOBBY) {
                        records.selectedChaser
                    } else {
                        state.selectedChaser
                    }
                    val nextActiveChaser = if (applySavedSelection && state.phase == GamePhase.LOBBY) {
                        records.selectedChaser
                    } else {
                        state.activeChaser
                    }
                    val nextRunMode = if (applySavedSelection && state.phase == GamePhase.LOBBY) {
                        records.runMode
                    } else {
                        state.runMode
                    }
                    val nextStageSelection = if (applySavedSelection && state.phase == GamePhase.LOBBY) {
                        ChaserType.entries.associateWith { ch ->
                            (records.campaignProgressMap[ch]?.currentLevel ?: 1).coerceIn(1, 4)
                        }
                    } else {
                        state.selectedCampaignStageByChaser
                    }
                    state.copy(
                        bestScore = records.bestScore,
                        bestLevel = records.bestLevel,
                        bestPhones = records.bestPhones,
                        coins = records.coins,
                        unlockedItemIds = records.unlockedItemIds,
                        characterLoadouts = records.characterLoadouts,
                        missionDayKey = records.dailyDayKey,
                        dailyMissions = dailyList,
                        dailyBonusChestClaimed = records.dailyBonusChestClaimed,
                        achievements = achList,
                        weatherPreference = records.weatherPreference,
                        activeWeather = nextActiveWeather,
                        soundEnabled = records.soundEnabled,
                        musicEnabled = records.musicEnabled,
                        voicesEnabled = records.voicesEnabled,
                        selectedRunner = nextRunner,
                        selectedChaser = nextChaser,
                        activeChaser = nextActiveChaser,
                        caroQuote = if (applySavedSelection && state.phase == GamePhase.LOBBY) {
                            nextChaser.personalizedIntroQuote(nextRunner)
                        } else {
                            state.caroQuote
                        },
                        runMode = nextRunMode,
                        selectedCampaignStageByChaser = nextStageSelection,
                        campaignProgressMap = records.campaignProgressMap,
                        vehicleUpgrades = records.vehicleUpgrades,
                        unlockedVehicleSkinIds = records.unlockedVehicleSkinIds,
                        selectedDifficulty = if (applySavedSelection && state.phase == GamePhase.LOBBY) {
                            records.gameDifficulty
                        } else {
                            state.selectedDifficulty
                        },
                        controlSizeMode = records.controlSizeMode
                    )
                }
            }
        }
        syncMusicMood()
    }

    private fun combinedDailyStats(): MissionProgressStats {
        return MissionProgressStats(
            phonesCollected = savedDailyStats.phonesCollected + unflushedPhones,
            wifiZonesUsed = savedDailyStats.wifiZonesUsed + unflushedWifi,
            powerUpsCollected = savedDailyStats.powerUpsCollected + unflushedPowerUps,
            homeRecharges = savedDailyStats.homeRecharges + unflushedHomeRecharges,
            choresCompleted = savedDailyStats.choresCompleted + unflushedChores,
            scoreAccumulated = savedDailyStats.scoreAccumulated + unflushedScore,
            bestLevelReached = maxOf(savedDailyStats.bestLevelReached, runMaxLevel),
            bestSingleRunScore = maxOf(savedDailyStats.bestSingleRunScore, runPeakScore)
        )
    }

    private fun combinedLifetimeStats(): MissionProgressStats {
        return MissionProgressStats(
            phonesCollected = savedLifetimeStats.phonesCollected + unflushedPhones,
            wifiZonesUsed = savedLifetimeStats.wifiZonesUsed + unflushedWifi,
            powerUpsCollected = savedLifetimeStats.powerUpsCollected + unflushedPowerUps,
            homeRecharges = savedLifetimeStats.homeRecharges + unflushedHomeRecharges,
            choresCompleted = savedLifetimeStats.choresCompleted + unflushedChores,
            scoreAccumulated = savedLifetimeStats.scoreAccumulated + unflushedScore,
            bestLevelReached = maxOf(savedLifetimeStats.bestLevelReached, runMaxLevel),
            bestSingleRunScore = maxOf(savedLifetimeStats.bestSingleRunScore, runPeakScore)
        )
    }

    private fun buildDailyMissionUiList(): List<ChallengeItemUi> {
        val stats = combinedDailyStats()
        return MissionCatalog.dailyMissionsForDate(currentDayKey).map { def ->
            ChallengeItemUi(
                id = def.id,
                title = def.title,
                description = def.description,
                emoji = def.emoji,
                current = stats.valueFor(def.metric).coerceAtMost(def.target),
                target = def.target,
                rewardCoins = def.rewardCoins,
                rewardOutfit = null,
                claimed = def.id in claimedDailyIds,
                accentColor = def.accentColor
            )
        }
    }

    private fun buildAchievementUiList(): List<ChallengeItemUi> {
        val stats = combinedLifetimeStats()
        return MissionCatalog.achievements.map { def ->
            ChallengeItemUi(
                id = def.id,
                title = def.title,
                description = def.description,
                emoji = def.emoji,
                current = stats.valueFor(def.metric).coerceAtMost(def.target),
                target = def.target,
                rewardCoins = def.rewardCoins,
                rewardOutfit = def.rewardOutfit,
                claimed = def.id in claimedAchievementIds,
                accentColor = def.accentColor
            )
        }
    }

    private fun checkNewChallengeCompletions(toasts: MutableList<FloatingToast>, lane: Int) {
        val dailyList = buildDailyMissionUiList()
        for (item in dailyList) {
            if (item.isClaimable && item.id !in announcedCompletedIds) {
                announcedCompletedIds.add(item.id)
                audioEngine.playSfx(SfxType.LEVEL_UP, pitchScale = 1.15f)
                toasts += FloatingToast(
                    id = nextToastId++,
                    text = "🎯 ¡Misión: ${item.title}!",
                    lane = lane,
                    y = 0.56f,
                    color = MangoGold
                )
            }
        }
        val achList = buildAchievementUiList()
        for (item in achList) {
            if (item.isClaimable && item.id !in announcedCompletedIds) {
                announcedCompletedIds.add(item.id)
                audioEngine.playSfx(SfxType.LEVEL_UP, pitchScale = 1.25f)
                toasts += FloatingToast(
                    id = nextToastId++,
                    text = "🏆 ¡Logro: ${item.title}!",
                    lane = lane,
                    y = 0.52f,
                    color = WifiCyan
                )
            }
        }
    }

    private fun flushRunProgressToDisk(
        runScore: Int,
        runLevel: Int,
        runPhones: Int,
        coinsToBank: Int,
        chaserForCampaign: ChaserType? = _uiState.value.activeChaser
    ) {
        val dPhones = unflushedPhones
        val dWifi = unflushedWifi
        val dPowerUps = unflushedPowerUps
        val dHome = unflushedHomeRecharges
        val dChores = unflushedChores
        val dScore = unflushedScore

        val hasAnyDelta = dPhones > 0 || dWifi > 0 || dPowerUps > 0 || dHome > 0 ||
            dChores > 0 || dScore > 0 || coinsToBank > 0 || runScore > 0 || runLevel > 1
        if (!hasAnyDelta) return

        // Optimistically fold into in-memory saved stats and reset unflushed deltas
        savedDailyStats = combinedDailyStats()
        savedLifetimeStats = combinedLifetimeStats()
        unflushedPhones = 0
        unflushedWifi = 0
        unflushedPowerUps = 0
        unflushedHomeRecharges = 0
        unflushedChores = 0
        unflushedScore = 0

        viewModelScope.launch {
            preferences.saveRunAndMissionProgress(
                runScore = runScore,
                runLevel = runLevel,
                runPhones = runPhones,
                coinsEarned = coinsToBank,
                deltaPhones = dPhones,
                deltaWifi = dWifi,
                deltaPowerUps = dPowerUps,
                deltaHomeRecharges = dHome,
                deltaChores = dChores,
                deltaScore = dScore,
                chaserForCampaignScore = chaserForCampaign
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceBubbleJob?.cancel()
        voiceEngine.release()
        audioEngine.release()
    }

    fun onAppForegroundChanged(inForeground: Boolean) {
        audioEngine.setForeground(inForeground)
        voiceEngine.setForeground(inForeground)
        if (!inForeground && _uiState.value.phase == GamePhase.RUNNING) {
            pauseGame()
        }
    }

    private fun speakReaction(
        speaker: FamilyCharacter,
        event: VoiceReactionEvent,
        customLine: String? = null,
        forceImmediate: Boolean = false
    ) {
        val bubble = voiceEngine.triggerReaction(
            speaker = speaker,
            event = event,
            customLine = customLine,
            forceImmediate = forceImmediate
        ) ?: return

        _uiState.update { it.copy(activeVoiceBubble = bubble) }
        voiceBubbleJob?.cancel()
        voiceBubbleJob = viewModelScope.launch {
            delay((bubble.durationSec * 1000L).toLong())
            _uiState.update { current ->
                if (current.activeVoiceBubble?.id == bubble.id) {
                    current.copy(activeVoiceBubble = null)
                } else {
                    current
                }
            }
        }
    }

    private fun speakChaserReaction(
        chaser: ChaserType,
        event: VoiceReactionEvent,
        customLine: String? = null,
        forceImmediate: Boolean = false
    ) {
        val bubble = voiceEngine.triggerChaserReaction(
            chaser = chaser,
            event = event,
            customLine = customLine,
            forceImmediate = forceImmediate
        ) ?: return

        _uiState.update { it.copy(activeVoiceBubble = bubble) }
        voiceBubbleJob?.cancel()
        voiceBubbleJob = viewModelScope.launch {
            delay((bubble.durationSec * 1000L).toLong())
            _uiState.update { current ->
                if (current.activeVoiceBubble?.id == bubble.id) {
                    current.copy(activeVoiceBubble = null)
                } else {
                    current
                }
            }
        }
    }

    private fun speakChaserVehicleReaction(
        chaser: ChaserType,
        vehicle: EscapeVehicleType,
        forceImmediate: Boolean = false
    ) {
        val bubble = voiceEngine.triggerChaserVehicleReaction(
            chaser = chaser,
            vehicle = vehicle,
            forceImmediate = forceImmediate
        ) ?: return

        _uiState.update { it.copy(activeVoiceBubble = bubble) }
        voiceBubbleJob?.cancel()
        voiceBubbleJob = viewModelScope.launch {
            delay((bubble.durationSec * 1000L).toLong())
            _uiState.update { current ->
                if (current.activeVoiceBubble?.id == bubble.id) {
                    current.copy(activeVoiceBubble = null)
                } else {
                    current
                }
            }
        }
    }

    private fun chaserPitchScale(chaser: ChaserType): Float = when (chaser) {
        ChaserType.CARO -> 1.04f
        ChaserType.LA_NUTRIOLOGA -> 1.18f
        ChaserType.LA_CANIVARE -> 0.86f
    }

    private fun chaserToneIndex(chaser: ChaserType): Int = when (chaser) {
        ChaserType.CARO -> 0
        ChaserType.LA_NUTRIOLOGA -> 1
        ChaserType.LA_CANIVARE -> 2
    }

    private fun playLaneMoveSfx(state: GameUiState, pitchScale: Float) {
        val activeVehicle = if (state.activeVehicleState.isRiding) state.activeVehicleState.vehicle else null
        when (activeVehicle) {
            EscapeVehicleType.ELECTRIC_SCOOTER -> audioEngine.playSfx(SfxType.SCOOTER_ZAP, pitchScale = pitchScale)
            EscapeVehicleType.BICYCLE -> audioEngine.playSfx(SfxType.BIKE_BELL_RING, pitchScale = pitchScale)
            EscapeVehicleType.COMPACT_CAR -> audioEngine.playSfx(SfxType.CAR_HORN_HONK, pitchScale = pitchScale)
            null -> audioEngine.playSfx(SfxType.LANE_SWIPE, pitchScale = pitchScale)
        }
    }

    fun selectRunner(character: FamilyCharacter) {
        if (!character.isPlayableRunner) return
        hasAppliedInitialSelection = true
        audioEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { state ->
            state.copy(
                selectedRunner = character,
                caroQuote = state.selectedChaser.personalizedIntroQuote(character)
            )
        }
        viewModelScope.launch {
            preferences.setSelectedRunner(character)
        }
        speakReaction(character, VoiceReactionEvent.RUNNER_SELECTED, forceImmediate = true)
    }

    fun selectChaser(chaser: ChaserType) {
        hasAppliedInitialSelection = true
        audioEngine.playSfx(SfxType.CHASER_APPEAR, pitchScale = 1.05f)
        _uiState.update { state ->
            state.copy(
                selectedChaser = chaser,
                activeChaser = chaser,
                caroQuote = chaser.personalizedIntroQuote(state.selectedRunner)
            )
        }
        viewModelScope.launch {
            preferences.setSelectedChaser(chaser)
        }
        speakChaserReaction(
            chaser = chaser,
            event = VoiceReactionEvent.CHASER_APPEAR,
            customLine = chaser.personalizedIntroQuote(_uiState.value.selectedRunner),
            forceImmediate = true
        )
    }

    fun selectRunMode(mode: GameRunMode) {
        hasAppliedInitialSelection = true
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.06f)
        _uiState.update { it.copy(runMode = mode) }
        viewModelScope.launch {
            preferences.setSelectedRunMode(mode)
        }
    }

    fun selectDifficulty(difficulty: GameDifficulty) {
        hasAppliedInitialSelection = true
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.08f)
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
        viewModelScope.launch {
            preferences.setGameDifficulty(difficulty)
        }
    }

    fun openDifficultyModal() {
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.05f)
        _uiState.update { it.copy(showDifficultyModal = true) }
    }

    fun dismissDifficultyModal() {
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 0.94f)
        _uiState.update { it.copy(showDifficultyModal = false) }
    }

    fun confirmDifficultyAndStart(difficulty: GameDifficulty) {
        selectDifficulty(difficulty)
        _uiState.update { it.copy(showDifficultyModal = false) }
        startGame()
    }

    fun setControlSizeMode(mode: ControlSizeMode) {
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.06f)
        _uiState.update { it.copy(controlSizeMode = mode) }
        viewModelScope.launch {
            preferences.setControlSizeMode(mode)
        }
    }

    fun toggleControlSizeMode() {
        setControlSizeMode(_uiState.value.controlSizeMode.toggle())
    }

    fun selectCampaignStage(chaser: ChaserType, stageNumber: Int) {
        hasAppliedInitialSelection = true
        val clamped = stageNumber.coerceIn(1, 4)
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.12f)
        _uiState.update { state ->
            state.copy(
                selectedChaser = chaser,
                activeChaser = chaser,
                runMode = GameRunMode.CAMPAIGN,
                selectedCampaignStageByChaser = state.selectedCampaignStageByChaser + (chaser to clamped),
                caroQuote = chaser.personalizedIntroQuote(state.selectedRunner)
            )
        }
        viewModelScope.launch {
            preferences.setSelectedChaser(chaser)
            preferences.setSelectedRunMode(GameRunMode.CAMPAIGN)
        }
    }

    fun startBossBattle(chaser: ChaserType = _uiState.value.selectedChaser) {
        selectCampaignStage(chaser, 4)
        startGame()
    }

    fun startNextCampaignStage() {
        val current = _uiState.value
        val chaser = current.selectedChaser
        val completedStage = current.stageVictorySummary?.stage?.stageNumber
            ?: current.selectedStageNumberFor(chaser)
        val nextStage = if (completedStage < 4) completedStage + 1 else 4
        selectCampaignStage(chaser, nextStage)
        startGame()
    }

    fun switchRunnerMidRun(character: FamilyCharacter) {
        if (!character.isPlayableRunner) return
        val current = _uiState.value
        if (current.phase != GamePhase.RUNNING || current.selectedRunner == character) return
        // Universal chaser mode: relaying to another family member preserves the chosen chaser & campaign!
        audioEngine.playSfx(SfxType.RUNNER_SWITCH)
        val updatedCooldowns = current.abilityCooldowns.toMutableMap()
        if (current.activeAbility != null && current.activeAbilityRemainingSec > 0f) {
            updatedCooldowns[current.activeAbility.owner] = current.activeAbility.cooldownSec
        }
        val updatedVehicleCooldowns = current.vehicleCooldowns.toMutableMap()
        val prevVehicle = current.activeVehicleState.vehicle
        if (prevVehicle != null && current.activeVehicleState.isActiveOrTransitioning) {
            val prevUpgrades = current.vehicleUpgradeFor(prevVehicle)
            updatedVehicleCooldowns[prevVehicle] = prevUpgrades.effectiveCooldownSec * 0.65f
        }
        val relayToast = FloatingToast(
            id = nextToastId++,
            text = "¡Relevo: ${character.displayName}!",
            lane = current.playerLane,
            y = 0.70f,
            color = character.accentColor
        )
        _uiState.update { state ->
            state.copy(
                selectedRunner = character,
                activeAbility = null,
                activeAbilityRemainingSec = 0f,
                abilityCooldowns = updatedCooldowns,
                activeVehicleState = ActiveVehicleRuntimeState(),
                vehicleCooldowns = updatedVehicleCooldowns,
                toasts = state.toasts + relayToast
            )
        }
        speakReaction(character, VoiceReactionEvent.RELAY_SWITCH, forceImmediate = true)
    }

    /**
     * Activates the current runner's exclusive Escape Vehicle when ready, or performs a safe
     * manual dismount once the anti-accidental-double-tap grace period (0.65s) has elapsed.
     */
    fun activateOrDismountVehicle() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return

        val currentVehState = state.activeVehicleState
        if (currentVehState.isActiveOrTransitioning) {
            // Safe manual dismount only after mounting finishes and 0.65s riding grace elapses
            if (currentVehState.canManualDismount) {
                val activeVehicle = currentVehState.vehicle ?: return
                audioEngine.playSfx(SfxType.VEHICLE_DISMOUNT)
                _uiState.update { current ->
                    current.copy(
                        activeVehicleState = current.activeVehicleState.copy(
                            phase = VehicleRidePhase.DISMOUNTING,
                            transitionProgress = 1f
                        ),
                        toasts = current.toasts + FloatingToast(
                            id = nextToastId++,
                            text = "${activeVehicle.emoji} Bajando de ${activeVehicle.shortLabel}",
                            lane = current.playerLane,
                            y = 0.60f,
                            color = activeVehicle.accentColor
                        )
                    )
                }
            }
            return
        }

        val vehicle = state.selectedVehicle ?: return
        if (!state.isSelectedVehicleReady) {
            val nowMs = System.currentTimeMillis()
            if (nowMs - cooldownTapToastAtMs >= 950L) {
                cooldownTapToastAtMs = nowMs
                val remain = ceil(state.selectedVehicleCooldownSec).toInt().coerceAtLeast(1)
                audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 0.78f)
                _uiState.update { current ->
                    current.copy(
                        toasts = current.toasts + FloatingToast(
                            id = nextToastId++,
                            text = "${vehicle.emoji} Recargando vehículo: ${remain}s",
                            lane = current.playerLane,
                            y = 0.60f,
                            color = MangoGold
                        )
                    )
                }
            }
            return
        }

        val upgrades = state.vehicleUpgradeFor(vehicle)
        val maxDuration = upgrades.effectiveDurationSec
        val armorHits = upgrades.effectiveArmorHits
        val startSfx = when (vehicle) {
            EscapeVehicleType.ELECTRIC_SCOOTER -> SfxType.VEHICLE_SCOOTER_START
            EscapeVehicleType.BICYCLE -> SfxType.VEHICLE_BIKE_START
            EscapeVehicleType.COMPACT_CAR -> SfxType.VEHICLE_CAR_START
        }
        audioEngine.playSfx(startSfx)

        val mountToast = when (vehicle) {
            EscapeVehicleType.ELECTRIC_SCOOTER -> "🛴 ¡MONOPATÍN ELÉCTRICO ACTIVO!"
            EscapeVehicleType.BICYCLE -> "🚲 ¡BICICLETA URBANA EN MARCHA!"
            EscapeVehicleType.COMPACT_CAR -> "🚗 ¡AUTO COMPACTO (${armorHits}🛡️)!"
        }

        _uiState.update { current ->
            current.copy(
                activeVehicleState = ActiveVehicleRuntimeState(
                    vehicle = vehicle,
                    phase = VehicleRidePhase.MOUNTING,
                    transitionProgress = 0.08f,
                    energyPercent = 100f,
                    remainingSec = maxDuration,
                    maxDurationSec = maxDuration,
                    armorHitsRemaining = armorHits,
                    armorHitsMax = armorHits,
                    elapsedRidingSec = 0f
                ),
                caroDistance = (current.caroDistance + 7f).coerceAtMost(100f),
                chaserSurgeSec = maxOf(current.chaserSurgeSec, 1.5f),
                playerCelebrateSec = maxOf(current.playerCelebrateSec, 0.70f),
                toasts = current.toasts + FloatingToast(
                    id = nextToastId++,
                    text = mountToast,
                    lane = current.playerLane,
                    y = 0.58f,
                    color = upgrades.resolvedPrimaryColor
                ),
                particles = (current.particles + ParticleEmitter.emitSpeedBoostPickup(current.playerVisualLane, 0.72f))
                    .takeLast(96)
            )
        }
        lowVehicleBatteryWarned = false
        audioEngine.playSfx(SfxType.CHASER_GRUMBLE, pitchScale = chaserPitchScale(state.activeChaser))
        speakChaserVehicleReaction(state.activeChaser, vehicle, forceImmediate = true)
    }

    fun activateCharacterAbility() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        if (state.isRunnerAbilityBlockedByCaro) {
            audioEngine.playSfx(SfxType.QUIZ_WRONG, pitchScale = 1.15f)
            audioEngine.playSfx(SfxType.CHASER_LAUGH, pitchScale = chaserPitchScale(ChaserType.CARO))
            speakChaserReaction(ChaserType.CARO, VoiceReactionEvent.CHASER_MOCK_TRIP)
            _uiState.update { current ->
                current.copy(
                    toasts = current.toasts + FloatingToast(
                        id = nextToastId++,
                        text = "🔒 ¡Control Parental bloquea tu poder!",
                        lane = current.playerLane,
                        y = 0.62f,
                        color = ChaserType.CARO.accentColor
                    )
                )
            }
            return
        }
        if (!state.isSelectedAbilityReady) return
        val ability = state.selectedAbility ?: return

        val sfx = when (ability) {
            CharacterAbility.STEALTH_MODE -> SfxType.ABILITY_STEALTH
            CharacterAbility.WIFI_MAGNET -> SfxType.ABILITY_MAGNET
            CharacterAbility.COFFEE_BOOST -> SfxType.ABILITY_COFFEE
        }
        audioEngine.playSfx(sfx)

        val bonusEnergy = when (ability) {
            CharacterAbility.COFFEE_BOOST -> 22f
            CharacterAbility.WIFI_MAGNET -> 10f
            CharacterAbility.STEALTH_MODE -> 6f
        }
        val bonusDistance = when (ability) {
            CharacterAbility.COFFEE_BOOST -> 18f
            CharacterAbility.STEALTH_MODE -> 10f
            CharacterAbility.WIFI_MAGNET -> 4f
        }
        val toastText = when (ability) {
            CharacterAbility.STEALTH_MODE -> "👻 ¡MODO SIGILO ACTIVADO!"
            CharacterAbility.WIFI_MAGNET -> "🧲 ¡IMÁN 5G ACTIVADO!"
            CharacterAbility.COFFEE_BOOST -> "☕ ¡CAFÉ TURBO +22⚡!"
        }

        _uiState.update { current ->
            current.copy(
                activeAbility = ability,
                activeAbilityRemainingSec = ability.durationSec,
                energy = (current.energy + bonusEnergy).coerceAtMost(100f),
                caroDistance = (current.caroDistance + bonusDistance).coerceAtMost(100f),
                chaserFrustratedSec = 1.45f,
                playerCelebrateSec = 0.90f,
                caroDrainingEnergy = if (ability == CharacterAbility.STEALTH_MODE || ability == CharacterAbility.COFFEE_BOOST) {
                    false
                } else {
                    current.caroDrainingEnergy
                },
                toasts = current.toasts + FloatingToast(
                    id = nextToastId++,
                    text = toastText,
                    lane = current.playerLane,
                    y = 0.62f,
                    color = ability.accentColor
                ),
                particles = (current.particles + ParticleEmitter.emitAbilityBurst(current.playerVisualLane, 0.72f, ability))
                    .takeLast(96)
            )
        }
        speakReaction(ability.owner, VoiceReactionEvent.ABILITY_ACTIVATED, forceImmediate = true)
    }

    /**
     * Resolves a player's tap on an active Question Challenge modal while gameplay is smart-paused.
     * Enforces single-answer locking, applies difficulty-scaled rewards/penalties, displays brief
     * visual feedback (revealing the right answer on miss), and transitions cleanly to RESUMING.
     */
    fun answerQuickChallenge(optionIndex: Int) {
        val state = _uiState.value
        val challenge = state.activeQuickChallenge ?: return
        if (state.phase != GamePhase.PAUSED_FOR_QUESTION && state.phase != GamePhase.RUNNING) return
        if (challenge.isLocked) return
        if (optionIndex !in challenge.options.indices) return

        val isCorrect = optionIndex == challenge.correctIndex
        val chaser = state.activeChaser
        val diffCfg = state.selectedDifficulty.config
        val toasts = state.toasts.toMutableList()
        var score = state.score
        var runCoins = state.runCoinsEarned
        var energy = state.energy
        var caroDistance = state.caroDistance
        var solvedCount = state.stageChallengesSolved
        var blockedSec = state.runnerAbilityBlockedSec
        var notifications = state.caroNotifications
        var mistakeStreak = state.caroMistakeStreak
        var surgeSec = state.chaserSurgeSec
        var frustratedSec = state.chaserFrustratedSec
        var celebrateSec = state.playerCelebrateSec
        var bossState = state.bossState

        val outcome: QuestionChallengeOutcome
        val feedbackDurationSec: Float

        if (isCorrect) {
            outcome = QuestionChallengeOutcome.CORRECT
            feedbackDurationSec = 1.25f
            solvedCount += 1
            score += challenge.rewardScore
            runCoins += challenge.rewardCoins
            energy = (energy + 15f).coerceAtMost(100f)
            caroDistance = (caroDistance + 16f).coerceAtMost(100f)
            frustratedSec = 1.6f
            celebrateSec = 1.0f
            mistakeStreak = 0
            if (chaser == ChaserType.CARO) {
                blockedSec = 0f
                notifications = emptyList()
            }
            audioEngine.playSfx(if (challenge.isBossPhase) SfxType.BOSS_HIT else SfxType.QUIZ_CORRECT)
            toasts += FloatingToast(
                id = nextToastId++,
                text = when (challenge.kind) {
                    QuickChallengeKind.NUTRITION_CHOICE -> "🍏 ¡Correcto! +${challenge.rewardScore} · +${challenge.rewardCoins}🪙"
                    QuickChallengeKind.SCHOOL_QUIZ -> "⭐ ¡Excelente! +${challenge.rewardScore} · +${challenge.rewardCoins}🪙"
                    QuickChallengeKind.FOCUS_ALERT -> "🎯 ¡Enfoque Total! +${challenge.rewardScore} · +${challenge.rewardCoins}🪙"
                },
                lane = state.playerLane,
                y = 0.56f,
                color = EnergyHigh
            )
            if (bossState.phase == BossBattlePhase.ACTIVE) {
                val nextHp = (bossState.resistanceCurrent - 26).coerceAtLeast(0)
                bossState = bossState.copy(
                    resistanceCurrent = nextHp,
                    hitFlashSec = 0.75f,
                    currentWavePhase = bossPhaseForHp(nextHp, bossState.resistanceMax)
                )
            }
            speakReaction(state.selectedRunner, VoiceReactionEvent.CHALLENGE_SUCCESS, forceImmediate = true)
        } else {
            outcome = QuestionChallengeOutcome.WRONG
            feedbackDurationSec = 1.85f
            caroDistance = (caroDistance - diffCfg.wrongAnswerChaserSurge).coerceAtLeast(10f)
            energy = (energy - diffCfg.wrongAnswerEnergyPenalty).coerceAtLeast(10f)
            surgeSec = maxOf(surgeSec, 2.1f)
            if (chaser == ChaserType.CARO) {
                mistakeStreak += 1
                notifications = (notifications + createCaroNotification()).takeLast(2)
            }
            audioEngine.playSfx(SfxType.QUIZ_WRONG)
            audioEngine.playSfx(SfxType.CHASER_LAUGH, pitchScale = chaserPitchScale(chaser))
            toasts += FloatingToast(
                id = nextToastId++,
                text = "❌ ¡${chaser.shortName} acelera!",
                lane = state.playerLane,
                y = 0.56f,
                color = EnergyLow
            )
        }

        val resolvedChallenge = challenge.copy(
            selectedOptionIndex = optionIndex,
            outcome = outcome,
            feedbackRemainingSec = feedbackDurationSec
        )

        _uiState.update { current ->
            current.copy(
                phase = GamePhase.PAUSED_FOR_QUESTION,
                score = score,
                runCoinsEarned = runCoins,
                energy = energy,
                caroDistance = caroDistance,
                stageChallengesSolved = solvedCount,
                runnerAbilityBlockedSec = blockedSec,
                caroNotifications = notifications,
                caroMistakeStreak = mistakeStreak,
                chaserSurgeSec = surgeSec,
                chaserFrustratedSec = frustratedSec,
                playerCelebrateSec = celebrateSec,
                activeQuickChallenge = resolvedChallenge,
                bossState = bossState,
                toasts = toasts
            )
        }
    }

    /**
     * Allows the player to tap "Continuar" during brief post-answer feedback to immediately enter RESUMING.
     */
    fun continueAfterQuestionFeedback() {
        val state = _uiState.value
        val challenge = state.activeQuickChallenge ?: return
        if (state.phase != GamePhase.PAUSED_FOR_QUESTION || !challenge.isLocked) return
        beginResumeFromQuestion()
    }

    private fun beginResumeFromQuestion() {
        val state = _uiState.value
        if (state.phase != GamePhase.PAUSED_FOR_QUESTION) return

        // If the answered challenge just defeated the boss or fulfilled all campaign stage goals, celebrate immediately!
        if (state.bossState.phase == BossBattlePhase.ACTIVE && state.bossState.resistanceCurrent <= 0) {
            _uiState.update { it.copy(activeQuickChallenge = null) }
            finishCampaignStageVictory(_uiState.value)
            return
        }
        val stage = state.activeCampaignStage
        if (stage != null && !stage.isBossStage &&
            state.score >= stage.targetScore &&
            state.stageDodgesDone >= stage.targetDodges &&
            state.stageChallengesSolved >= stage.targetChallenges
        ) {
            _uiState.update { it.copy(activeQuickChallenge = null) }
            finishCampaignStageVictory(_uiState.value)
            return
        }

        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.12f)
        _uiState.update { current ->
            current.copy(
                phase = GamePhase.RESUMING,
                activeQuickChallenge = null,
                resumingCountdownSec = 0.85f,
                // Brief post-question invulnerability prevents unfair instant collisions on resume
                invulnerableSec = maxOf(current.invulnerableSec, 1.55f)
            )
        }
        syncMusicMood()
        startLoop()
    }

    /**
     * Activates the active chaser's exclusive special ability (Régimen Estricto, Tarea Urgente, or Control Parental)
     * and enters smart automatic pause (PAUSED_FOR_QUESTION) for the 4-option challenge.
     */
    internal fun triggerChaserSpecialAbilityNow() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        val chaser = state.activeChaser
        val ability = chaser.specialAbility
        val isBoss = state.bossState.phase == BossBattlePhase.ACTIVE
        val difficultyTier = state.activeCampaignStage?.stageNumber ?: state.level.coerceIn(1, 4)
        val diffCfg = state.selectedDifficulty.config

        audioEngine.playSfx(SfxType.CHASER_ABILITY)
        val entities = state.entities.toMutableList()
        spawnChaserAbilitySequence(entities, chaser, isBoss)

        val newChallenge = if (state.activeQuickChallenge == null) {
            CampaignCatalog.createQuickChallenge(
                id = nextChallengeId++,
                chaser = chaser,
                difficultyTier = difficultyTier,
                isBossPhase = isBoss,
                difficulty = state.selectedDifficulty
            )
        } else {
            state.activeQuickChallenge
        }

        var nextBlockedSec = state.runnerAbilityBlockedSec
        val nextNotifications = state.caroNotifications.toMutableList()
        if (chaser == ChaserType.CARO) {
            nextBlockedSec = maxOf(nextBlockedSec, if (isBoss) 5.5f else 4.2f)
            nextNotifications += createCaroNotification()
            audioEngine.playSfx(SfxType.CARO_NOTIFICATION)
        }

        val toasts = state.toasts + FloatingToast(
            id = nextToastId++,
            text = "${ability.emoji} ¡${ability.title}!",
            lane = state.playerLane,
            y = 0.54f,
            color = ability.accentColor
        )

        chaserAbilityCooldownSec = (if (isBoss) 11.0f else ability.cooldownSec) * diffCfg.challengeCooldownMultiplier
        bannerTimer = 2.6f
        audioEngine.updateProximityTension(0f, 0f, chaserToneIndex(chaser))

        _uiState.update { current ->
            current.copy(
                phase = GamePhase.PAUSED_FOR_QUESTION,
                activeChaserAbility = ability,
                chaserAbilityRemainingSec = ability.durationSec,
                chaserSurgeSec = maxOf(current.chaserSurgeSec, 2.4f),
                runnerAbilityBlockedSec = nextBlockedSec,
                caroNotifications = nextNotifications.takeLast(2),
                activeQuickChallenge = newChallenge,
                levelBannerText = ability.hudBannerText,
                entities = entities,
                toasts = toasts
            )
        }
        syncMusicMood()
        speakChaserReaction(chaser, VoiceReactionEvent.CHASER_ABILITY, forceImmediate = true)
    }

    internal fun cleanupForTest() {
        loopJob?.cancel()
        voiceBubbleJob?.cancel()
        onCleared()
    }

    internal fun advanceBossIntroToActiveForTest() {
        val state = _uiState.value
        if (state.bossState.phase == BossBattlePhase.INTRO) {
            _uiState.update {
                it.copy(bossState = it.bossState.copy(phase = BossBattlePhase.ACTIVE, introTimerSec = 0f))
            }
        }
    }

    internal fun applyBossDamageForProgress(damage: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING || state.bossState.phase != BossBattlePhase.ACTIVE) return
        val nextHp = (state.bossState.resistanceCurrent - damage.coerceAtLeast(0)).coerceAtLeast(0)
        val nextBoss = state.bossState.copy(
            resistanceCurrent = nextHp,
            hitFlashSec = 0.55f,
            currentWavePhase = bossPhaseForHp(nextHp, state.bossState.resistanceMax)
        )
        _uiState.update { it.copy(bossState = nextBoss) }
        if (nextHp <= 0) {
            finishCampaignStageVictory(_uiState.value)
        }
    }

    internal fun stepSimulationForTest(dt: Float) {
        when (_uiState.value.phase) {
            GamePhase.RUNNING -> tickCityRun(dt)
            GamePhase.PAUSED_FOR_QUESTION -> tickQuestionChallenge(dt)
            GamePhase.RESUMING -> tickResumingCountdown(dt)
            else -> Unit
        }
    }

    internal fun getEffectiveRoadSpeedForTest(): Float {
        val state = _uiState.value
        val theme = LevelCatalog.forLevel(state.level)
        val diffCfg = state.selectedDifficulty.config
        val levelAccel = 1f + (state.level - 1) * 0.05f * (diffCfg.accelerationFactor - 1f)
        return (theme.roadSpeed * diffCfg.initialSpeedMultiplier * levelAccel)
            .coerceIn(0.24f, diffCfg.maxSpeedCap)
    }

    internal fun injectEntitiesForTest(entities: List<RoadEntity>, clearInvulnerability: Boolean = true) {
        _uiState.update {
            it.copy(
                entities = entities,
                invulnerableSec = if (clearInvulnerability) 0f else it.invulnerableSec
            )
        }
    }

    internal fun grantCoinsForTest(amount: Int) {
        _uiState.update { it.copy(coins = it.coins + amount) }
    }

    internal fun keepRunnerHealthyForTest() {
        chaserAbilityCooldownSec = maxOf(chaserAbilityCooldownSec, 20f)
        _uiState.update {
            it.copy(
                phase = if (it.phase == GamePhase.PAUSED_FOR_QUESTION || it.phase == GamePhase.RESUMING) GamePhase.RUNNING else it.phase,
                energy = 100f,
                caroDistance = 85f,
                activeQuickChallenge = null,
                resumingCountdownSec = 0f
            )
        }
    }

    private fun bossPhaseForHp(current: Int, max: Int): Int {
        if (max <= 0) return 3
        val frac = current.toFloat() / max.toFloat()
        return when {
            frac > 0.66f -> 1
            frac > 0.33f -> 2
            else -> 3
        }
    }

    private fun createCaroNotification(): InGameNotificationPopup {
        val id = nextNotificationId++
        val (title, body, emoji) = CampaignCatalog.caroNotificationTemplate(id.toInt())
        return InGameNotificationPopup(
            id = id,
            title = title,
            body = body,
            emoji = emoji,
            remainingSec = 4.8f,
            accentColor = ChaserType.CARO.accentColor
        )
    }

    private fun spawnChaserAbilitySequence(
        entities: MutableList<RoadEntity>,
        chaser: ChaserType,
        isBoss: Boolean
    ) {
        val lowSpecs = chaser.lowObstacles
        val highSpecs = chaser.highObstacles
        // Spawn a distinct, readable 3-step thematic sequence along the lanes with guaranteed navigable path
        val laneOrder = listOf(0, 1, 2).shuffled()
        val firstLow = lowSpecs.random()
        val secondHigh = highSpecs.random()
        entities += RoadEntity(
            id = nextEntityId++,
            type = EntityType.CHORE_OBSTACLE,
            lane = laneOrder[0],
            y = 0.02f,
            height = 0.09f,
            label = firstLow.label,
            isHighObstacle = false,
            obstacleTheme = firstLow.theme,
            obstacleEmoji = firstLow.emoji,
            chaserSurgeMeters = firstLow.chaserSurgeMeters
        )
        entities += RoadEntity(
            id = nextEntityId++,
            type = EntityType.CHORE_OBSTACLE,
            lane = laneOrder[1],
            y = 0.14f,
            height = 0.09f,
            label = secondHigh.label,
            isHighObstacle = true,
            obstacleTheme = secondHigh.theme,
            obstacleEmoji = secondHigh.emoji,
            chaserSurgeMeters = secondHigh.chaserSurgeMeters
        )
        if (chaser == ChaserType.LA_NUTRIOLOGA) {
            entities += RoadEntity(
                id = nextEntityId++,
                type = EntityType.HYDRATION_PICKUP,
                lane = laneOrder[2],
                y = 0.08f,
                height = 0.09f,
                label = if (isBoss) "Súper Hidratación" else "Agua Fresca",
                obstacleTheme = ObstacleTheme.NUTRITION_FITNESS,
                obstacleEmoji = "💧"
            )
        } else if (isBoss) {
            val thirdSpec = lowSpecs.random()
            entities += RoadEntity(
                id = nextEntityId++,
                type = EntityType.CHORE_OBSTACLE,
                lane = laneOrder[2],
                y = 0.22f,
                height = 0.09f,
                label = thirdSpec.label,
                isHighObstacle = false,
                obstacleTheme = thirdSpec.theme,
                obstacleEmoji = thirdSpec.emoji,
                chaserSurgeMeters = thirdSpec.chaserSurgeMeters
            )
        }
    }

    private fun checkStandardCampaignStageCompletion(state: GameUiState): Boolean {
        val stage = state.activeCampaignStage ?: return false
        if (stage.isBossStage || state.phase != GamePhase.RUNNING) return false
        val metScore = state.score >= stage.targetScore
        val metDodges = state.stageDodgesDone >= stage.targetDodges
        val metChallenges = state.stageChallengesSolved >= stage.targetChallenges
        if (metScore && metDodges && metChallenges) {
            finishCampaignStageVictory(state)
            return true
        }
        return false
    }

    private fun finishCampaignStageVictory(state: GameUiState) {
        val stage = state.activeCampaignStage ?: return
        loopJob?.cancel()
        val chaser = state.activeChaser
        val isBoss = stage.isBossStage && stage.bossSpec != null
        val boss = stage.bossSpec
        val stageRewardCoins = stage.rewardCoins
        val totalBankCoins = state.runCoinsEarned + stageRewardCoins
        val prevProgress = state.campaignProgressFor(chaser)
        val isNewCampaignRecord = state.score > prevProgress.bestScore
        val badgeId = boss?.rewardBadgeId
        val badgeLabel = boss?.rewardBadgeLabel

        val updatedProgress = prevProgress.copy(
            highestStageCleared = maxOf(prevProgress.highestStageCleared, stage.stageNumber).coerceIn(0, 4),
            missionsCompleted = prevProgress.missionsCompleted + 1,
            bossDefeats = prevProgress.bossDefeats + if (isBoss) 1 else 0,
            bestScore = maxOf(prevProgress.bestScore, state.score),
            totalCoinsEarned = prevProgress.totalCoinsEarned + totalBankCoins,
            unlockedRewards = if (badgeId != null) prevProgress.unlockedRewards + badgeId else prevProgress.unlockedRewards
        )

        audioEngine.playSfx(if (isBoss) SfxType.BOSS_VICTORY else SfxType.LEVEL_UP, pitchScale = 1.08f)

        flushRunProgressToDisk(
            runScore = state.score,
            runLevel = state.level,
            runPhones = state.phonesCollected,
            coinsToBank = totalBankCoins,
            chaserForCampaign = chaser
        )
        viewModelScope.launch {
            preferences.saveCampaignStageCompletion(
                chaser = chaser,
                stageNumber = stage.stageNumber,
                runScore = state.score,
                totalCoinsEarned = totalBankCoins,
                isBossDefeat = isBoss,
                rewardBadgeId = badgeId
            )
        }

        val summary = StageVictorySummary(
            chaser = chaser,
            stage = stage,
            runner = state.selectedRunner,
            score = state.score,
            phonesCollected = state.phonesCollected,
            dodgesCompleted = state.stageDodgesDone,
            challengesSolved = state.stageChallengesSolved,
            baseRunCoins = state.runCoinsEarned,
            stageRewardCoins = stageRewardCoins,
            unlockedBadgeLabel = badgeLabel,
            isBossVictory = isBoss,
            isNewCampaignRecord = isNewCampaignRecord
        )

        val nextSelectedStage = (stage.stageNumber + 1).coerceIn(1, 4)

        _uiState.update { current ->
            current.copy(
                phase = GamePhase.STAGE_VICTORY,
                coins = current.coins + totalBankCoins,
                runCoinsEarned = 0,
                bestScore = maxOf(current.bestScore, state.score),
                bestLevel = maxOf(current.bestLevel, state.level),
                bestPhones = maxOf(current.bestPhones, state.phonesCollected),
                campaignProgressMap = current.campaignProgressMap + (chaser to updatedProgress),
                selectedCampaignStageByChaser = current.selectedCampaignStageByChaser + (chaser to nextSelectedStage),
                bossState = current.bossState.copy(phase = BossBattlePhase.VICTORY, resistanceCurrent = 0),
                activeQuickChallenge = null,
                activeChaserAbility = null,
                chaserAbilityRemainingSec = 0f,
                runnerAbilityBlockedSec = 0f,
                caroNotifications = emptyList(),
                activeVehicleState = ActiveVehicleRuntimeState(),
                stageVictorySummary = summary,
                dailyMissions = buildDailyMissionUiList(),
                achievements = buildAchievementUiList()
            )
        }
        speakChaserReaction(
            chaser = chaser,
            event = VoiceReactionEvent.BOSS_VICTORY,
            customLine = boss?.victoryLine,
            forceImmediate = true
        )
        syncMusicMood()
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        audioEngine.setSfxEnabled(next)
        if (next) audioEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { it.copy(soundEnabled = next) }
        viewModelScope.launch {
            preferences.setSoundEnabled(next)
        }
    }

    fun toggleMusic() {
        val next = !_uiState.value.musicEnabled
        audioEngine.setMusicEnabled(next)
        audioEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { it.copy(musicEnabled = next) }
        viewModelScope.launch {
            preferences.setMusicEnabled(next)
        }
    }

    fun toggleVoices() {
        val next = !_uiState.value.voicesEnabled
        voiceEngine.setEnabled(next)
        audioEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { it.copy(voicesEnabled = next) }
        if (next) {
            speakReaction(_uiState.value.selectedRunner, VoiceReactionEvent.RUNNER_SELECTED, forceImmediate = true)
        }
        viewModelScope.launch {
            preferences.setVoicesEnabled(next)
        }
    }

    fun selectWeatherPreference(pref: WeatherPreference) {
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.06f)
        weatherShiftTimer = 18f
        val state = _uiState.value
        val nextWeather = pref.forcedWeather ?: if (state.phase == GamePhase.RUNNING) {
            WeatherCondition.forLevelDefault(state.level)
        } else {
            WeatherCondition.SUNNY_DAY
        }
        _uiState.update { current ->
            val updatedToasts = if (current.phase == GamePhase.RUNNING) {
                current.toasts + FloatingToast(
                    id = nextToastId++,
                    text = "${pref.emoji} ${pref.displayName}",
                    lane = current.playerLane,
                    y = 0.60f,
                    color = nextWeather.accentColor
                )
            } else {
                current.toasts
            }
            current.copy(
                weatherPreference = pref,
                activeWeather = nextWeather,
                lightningFlash = 0f,
                toasts = updatedToasts
            )
        }
        syncMusicMood()
        viewModelScope.launch {
            preferences.setWeatherPreference(pref)
        }
    }

    fun cycleWeatherMode() {
        val next = _uiState.value.weatherPreference.next()
        selectWeatherPreference(next)
    }

    private fun syncMusicMood() {
        val state = _uiState.value
        val mood = when (state.phase) {
            GamePhase.RUNNING -> if (state.bossState.isActiveOrIntro) MusicMood.BOSS_BATTLE else MusicMood.CITY_CHASE
            GamePhase.GROUNDED_CHORE -> MusicMood.GROUNDED_CHORE
            GamePhase.GAME_OVER -> MusicMood.GAME_OVER
            GamePhase.LOBBY,
            GamePhase.SHOP,
            GamePhase.MISSIONS,
            GamePhase.HOME_RECHARGE,
            GamePhase.PAUSED,
            GamePhase.PAUSED_FOR_QUESTION,
            GamePhase.RESUMING,
            GamePhase.STAGE_VICTORY -> MusicMood.LOBBY_HOME
        }
        audioEngine.updateMusicState(
            newMood = mood,
            level = state.level,
            isCaroClose = state.phase == GamePhase.RUNNING && state.caroDistance < 42f
        )
        val rainLevel = if (state.phase == GamePhase.RUNNING) state.activeWeather.rainIntensity else 0f
        audioEngine.setRainAmbience(rainLevel)
        if (state.phase != GamePhase.RUNNING) {
            audioEngine.updateProximityTension(0f, 0f, chaserToneIndex(state.activeChaser))
        }
    }

    fun openShop() {
        loopJob?.cancel()
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.1f)
        _uiState.update {
            it.copy(
                phase = GamePhase.SHOP,
                recentlyUnlockedOutfitBanner = null
            )
        }
        syncMusicMood()
    }

    fun openMissions(startOnAchievements: Boolean = false) {
        loopJob?.cancel()
        audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.12f)
        _uiState.update {
            it.copy(
                phase = GamePhase.MISSIONS,
                missionsInitialTabIsAchievements = startOnAchievements,
                dailyMissions = buildDailyMissionUiList(),
                achievements = buildAchievementUiList(),
                recentlyUnlockedOutfitBanner = null
            )
        }
        syncMusicMood()
    }

    fun dismissUnlockedOutfitBanner() {
        _uiState.update { it.copy(recentlyUnlockedOutfitBanner = null) }
    }

    fun claimDailyMission(missionId: String) {
        val mission = _uiState.value.dailyMissions.firstOrNull { it.id == missionId } ?: return
        if (!mission.isClaimable) return

        audioEngine.playSfx(SfxType.LEVEL_UP, pitchScale = 1.08f)
        claimedDailyIds = claimedDailyIds + missionId
        val updatedDaily = buildDailyMissionUiList()
        _uiState.update {
            it.copy(
                coins = it.coins + mission.rewardCoins,
                dailyMissions = updatedDaily
            )
        }
        val dayKey = currentDayKey
        viewModelScope.launch {
            preferences.claimDailyMission(dayKey, missionId, mission.rewardCoins)
        }
    }

    fun claimDailyBonusChest() {
        val state = _uiState.value
        if (!state.dailyBonusChestReady) return

        audioEngine.playSfx(SfxType.LEVEL_UP, pitchScale = 1.22f)
        dailyBonusClaimed = true
        val reward = MissionCatalog.DAILY_BONUS_CHEST_COINS
        _uiState.update {
            it.copy(
                coins = it.coins + reward,
                dailyBonusChestClaimed = true
            )
        }
        val dayKey = currentDayKey
        viewModelScope.launch {
            preferences.claimDailyBonusChest(dayKey, reward)
        }
    }

    fun claimAchievement(achievementId: String) {
        val ach = _uiState.value.achievements.firstOrNull { it.id == achievementId } ?: return
        if (!ach.isClaimable) return

        audioEngine.playSfx(SfxType.LEVEL_UP, pitchScale = 1.18f)
        claimedAchievementIds = claimedAchievementIds + achievementId
        val updatedAchievements = buildAchievementUiList()
        val outfitReward = ach.rewardOutfit
        _uiState.update {
            it.copy(
                coins = it.coins + ach.rewardCoins,
                unlockedItemIds = if (outfitReward != null) it.unlockedItemIds + outfitReward.id else it.unlockedItemIds,
                achievements = updatedAchievements,
                recentlyUnlockedOutfitBanner = outfitReward ?: it.recentlyUnlockedOutfitBanner
            )
        }
        viewModelScope.launch {
            preferences.claimAchievement(achievementId, ach.rewardCoins, outfitReward)
        }
    }

    fun unlockOrEquipOutfit(character: FamilyCharacter, outfit: OutfitStyle) {
        val state = _uiState.value
        val alreadyUnlocked = outfit.id in state.unlockedItemIds
        if (!alreadyUnlocked && outfit.isAchievementExclusive) {
            // Guide player directly to Achievements tab to unlock this exclusive outfit!
            openMissions(startOnAchievements = true)
            return
        }
        if (!alreadyUnlocked && state.coins < outfit.price) {
            audioEngine.playSfx(SfxType.OBSTACLE_HIT, pitchScale = 1.25f)
            return
        }
        if (alreadyUnlocked) {
            audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.15f)
        } else {
            audioEngine.playSfx(SfxType.LEVEL_UP)
        }
        val nextCoins = if (alreadyUnlocked) state.coins else (state.coins - outfit.price).coerceAtLeast(0)
        val nextUnlocked = state.unlockedItemIds + outfit.id
        val currentLoadout = state.loadoutFor(character)
        val nextLoadouts = state.characterLoadouts + (character to currentLoadout.copy(outfit = outfit))
        _uiState.update {
            it.copy(
                coins = nextCoins,
                unlockedItemIds = nextUnlocked,
                characterLoadouts = nextLoadouts
            )
        }
        viewModelScope.launch {
            preferences.unlockAndEquipOutfit(character, outfit)
        }
    }

    fun unlockOrEquipAccessory(character: FamilyCharacter, accessory: AccessoryStyle) {
        val state = _uiState.value
        val alreadyUnlocked = accessory.id in state.unlockedItemIds
        if (!alreadyUnlocked && state.coins < accessory.price) {
            audioEngine.playSfx(SfxType.OBSTACLE_HIT, pitchScale = 1.25f)
            return
        }
        if (alreadyUnlocked) {
            audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.15f)
        } else {
            audioEngine.playSfx(SfxType.LEVEL_UP)
        }
        val nextCoins = if (alreadyUnlocked) state.coins else (state.coins - accessory.price).coerceAtLeast(0)
        val nextUnlocked = state.unlockedItemIds + accessory.id
        val currentLoadout = state.loadoutFor(character)
        val nextLoadouts = state.characterLoadouts + (character to currentLoadout.copy(accessory = accessory))
        _uiState.update {
            it.copy(
                coins = nextCoins,
                unlockedItemIds = nextUnlocked,
                characterLoadouts = nextLoadouts
            )
        }
        viewModelScope.launch {
            preferences.unlockAndEquipAccessory(character, accessory)
        }
    }

    fun upgradeVehicleStat(vehicle: EscapeVehicleType, stat: VehicleUpgradeStat) {
        val state = _uiState.value
        val currentUpgrade = state.vehicleUpgradeFor(vehicle)
        val currentLevel = currentUpgrade.levelFor(stat)
        val cost = stat.costForNextLevel(currentLevel)
        if (cost == null || state.coins < cost) {
            audioEngine.playSfx(SfxType.OBSTACLE_HIT, pitchScale = 1.22f)
            return
        }
        audioEngine.playSfx(SfxType.VEHICLE_UPGRADE)
        val updated = currentUpgrade.withIncremented(stat)
        _uiState.update { current ->
            current.copy(
                coins = (current.coins - cost).coerceAtLeast(0),
                vehicleUpgrades = current.vehicleUpgrades + (vehicle to updated)
            )
        }
        viewModelScope.launch {
            preferences.upgradeVehicleStat(vehicle, stat)
        }
    }

    fun unlockOrEquipVehicleSkin(vehicle: EscapeVehicleType, skin: VehicleSkinStyle) {
        val state = _uiState.value
        val alreadyUnlocked = skin.id in state.unlockedVehicleSkinIds
        if (!alreadyUnlocked && state.coins < skin.price) {
            audioEngine.playSfx(SfxType.OBSTACLE_HIT, pitchScale = 1.25f)
            return
        }
        if (alreadyUnlocked) {
            audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.15f)
        } else {
            audioEngine.playSfx(SfxType.VEHICLE_UPGRADE)
        }
        val nextCoins = if (alreadyUnlocked) state.coins else (state.coins - skin.price).coerceAtLeast(0)
        val currentUpgrade = state.vehicleUpgradeFor(vehicle)
        _uiState.update { current ->
            current.copy(
                coins = nextCoins,
                unlockedVehicleSkinIds = current.unlockedVehicleSkinIds + skin.id,
                vehicleUpgrades = current.vehicleUpgrades + (vehicle to currentUpgrade.copy(equippedSkin = skin))
            )
        }
        viewModelScope.launch {
            preferences.unlockOrEquipVehicleSkin(vehicle, skin)
        }
    }

    fun startGame() {
        spawnAccumulator = 0.25f
        quoteTimer = 0f
        wifiSoundCooldown = 0f
        caroVoiceTauntCooldown = 4.2f
        bannerTimer = 2.4f
        distanceScoreAccumulator = 0f
        weatherShiftTimer = 17f
        lightningCooldown = 4.8f
        bossPassiveDamageAcc = 0f

        unflushedPhones = 0
        unflushedWifi = 0
        unflushedPowerUps = 0
        unflushedHomeRecharges = 0
        unflushedChores = 0
        unflushedScore = 0
        runMaxLevel = 1
        runPeakScore = 0
        // Pre-seed already completed challenges so we only toast newly completed ones mid-run
        announcedCompletedIds = (
            buildDailyMissionUiList().filter { it.isCompleted }.map { it.id } +
                buildAchievementUiList().filter { it.isCompleted }.map { it.id }
            ).toMutableSet()

        val currentState = _uiState.value
        val runner = currentState.selectedRunner
        val activeChaser = currentState.selectedChaser
        val runMode = currentState.runMode
        val activeStage: CampaignStageSpec? = if (runMode == GameRunMode.CAMPAIGN) {
            CampaignCatalog.stageFor(activeChaser, currentState.selectedStageNumberFor(activeChaser))
        } else {
            null
        }
        val bossSpec = activeStage?.bossSpec
        val isBossStart = activeStage?.isBossStage == true && bossSpec != null
        val initialBossState = if (isBossStart && bossSpec != null) {
            BossBattleState(
                phase = BossBattlePhase.INTRO,
                spec = bossSpec,
                introTimerSec = 2.6f,
                resistanceCurrent = bossSpec.maxResistance,
                resistanceMax = bossSpec.maxResistance,
                currentWavePhase = 1,
                bossAttackCooldownSec = 3.2f
            )
        } else {
            BossBattleState()
        }

        val diffCfg = currentState.selectedDifficulty.config
        chaserAbilityCooldownSec = when {
            isBossStart -> 4.5f
            activeStage != null && activeStage.stageNumber >= 2 -> 7.0f
            else -> 11.5f
        } * diffCfg.challengeCooldownMultiplier
        chaserBanterTimer = 8.0f
        chaserFootstepCooldown = 0f
        proximityRadarCooldown = 0f
        proximitySirenCooldown = 0f
        deviceRingAlertCooldown = 0f
        criticalDeviceAlarmCooldown = 0f
        deadZoneAlertCooldown = 0f
        footstepSideToggle = false
        wasInCriticalProximity = false
        lowEnergyWarned = false
        lowVehicleBatteryWarned = false
        tripReactionToggle = false
        audioEngine.updateProximityTension(0f, 0f, chaserToneIndex(activeChaser))

        audioEngine.playSfx(if (isBossStart) SfxType.BOSS_INTRO else SfxType.RUN_START_WHISTLE)

        val weatherPref = currentState.weatherPreference
        val initialWeather = weatherPref.forcedWeather ?: WeatherCondition.SUNNY_DAY
        val startLevel = activeStage?.stageNumber ?: 1
        val levelTheme = LevelCatalog.forLevel(startLevel)
        val bannerText = when {
            isBossStart && bossSpec != null -> "${bossSpec.emoji} JEFE FINAL: ${bossSpec.title}"
            activeStage != null -> "${activeChaser.campaign.emoji} Nv.${activeStage.stageNumber}: ${activeStage.title}"
            else -> "¡Nivel 1: ${levelTheme.name}!"
        }

        _uiState.update { state ->
            state.copy(
                phase = GamePhase.RUNNING,
                selectedRunner = runner,
                activeChaser = activeChaser,
                activeCampaignStage = activeStage,
                stageDodgesDone = 0,
                stageChallengesSolved = 0,
                activeChaserAbility = null,
                chaserAbilityRemainingSec = 0f,
                runnerAbilityBlockedSec = 0f,
                caroNotifications = emptyList(),
                caroMistakeStreak = 0,
                activeQuickChallenge = null,
                resumingCountdownSec = 0f,
                showDifficultyModal = false,
                bossState = initialBossState,
                stageVictorySummary = null,
                chaserEntranceProgress = 0f,
                chaserFrustratedSec = 0f,
                chaserSurgeSec = 0f,
                playerHitReactionSec = 0f,
                playerCelebrateSec = 0f,
                playerDodgeSec = 0f,
                score = 0,
                phonesCollected = 0,
                wifiZonesUsed = 0,
                level = startLevel,
                levelName = activeStage?.title ?: levelTheme.name,
                levelBannerText = bannerText,
                lives = 3,
                energy = 100f,
                caroDistance = 74f,
                caroLane = 1,
                caroVisualLane = 1f,
                caroQuote = bossSpec?.introLine ?: activeChaser.chaseQuotes.first(),
                playerLane = 1,
                playerVisualLane = 1f,
                playerLaneTilt = 0f,
                playerJumpHeight = 0f,
                playerJumpVelocity = 0f,
                playerSlideSec = 0f,
                gestureHintSec = 5.5f,
                runAnimPhase = 0f,
                combo = 0,
                inWifiZone = false,
                inDeadZone = false,
                caroDrainingEnergy = false,
                invulnerableSec = 1.4f,
                speedBoostSec = 0f,
                shieldSec = 0f,
                activeAbility = null,
                activeAbilityRemainingSec = 0f,
                abilityCooldowns = FamilyCharacter.playableRunners.associateWith { 0f },
                activeVehicleState = ActiveVehicleRuntimeState(),
                vehicleCooldowns = EscapeVehicleType.entries.associateWith { 0f },
                scrollOffset = 0f,
                entities = buildInitialEntities(),
                toasts = emptyList(),
                particles = emptyList(),
                homeVisitsAvailable = 2,
                homeRechargeMode = HomeRechargeMode.NONE,
                homeCaroSuspicion = 0f,
                homeEnergyGained = 0f,
                homeBustedByCaro = false,
                choreTapsDone = 0,
                choreCompleted = false,
                runCoinsEarned = 0,
                activeWeather = initialWeather,
                weatherTimeSec = 0f,
                lightningFlash = 0f,
                isNewRecord = false
            )
        }
        syncMusicMood()
        if (isBossStart && bossSpec != null) {
            speakChaserReaction(activeChaser, VoiceReactionEvent.BOSS_INTRO, customLine = bossSpec.introLine, forceImmediate = true)
        } else {
            speakChaserReaction(activeChaser, VoiceReactionEvent.CHASER_APPEAR, customLine = activeChaser.personalizedIntroQuote(runner), forceImmediate = true)
        }
        startLoop()
    }

    private fun buildInitialEntities(): List<RoadEntity> {
        return listOf(
            RoadEntity(
                id = nextEntityId++,
                type = EntityType.PHONE,
                lane = 1,
                y = 0.28f,
                label = "Celular"
            ),
            RoadEntity(
                id = nextEntityId++,
                type = EntityType.WIFI_ZONE,
                lane = 0,
                y = 0.08f,
                height = 0.24f,
                label = "WiFi 5G"
            )
        )
    }

    fun moveLeft() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        val nextLane = (state.playerLane - 1).coerceIn(0, 2)
        if (nextLane != state.playerLane) {
            playLaneMoveSfx(state, pitchScale = 0.94f)
            _uiState.update { it.copy(playerLane = nextLane) }
        }
    }

    fun moveRight() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        val nextLane = (state.playerLane + 1).coerceIn(0, 2)
        if (nextLane != state.playerLane) {
            playLaneMoveSfx(state, pitchScale = 1.08f)
            _uiState.update { it.copy(playerLane = nextLane) }
        }
    }

    fun moveToLane(lane: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        val target = lane.coerceIn(0, 2)
        if (target != state.playerLane) {
            val pitch = if (target > state.playerLane) 1.08f else 0.94f
            playLaneMoveSfx(state, pitchScale = pitch)
            _uiState.update { it.copy(playerLane = target) }
        }
    }

    fun triggerJump() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        if (state.playerJumpHeight > 0.05f) return
        audioEngine.playSfx(SfxType.JUMP, pitchScale = 0.96f + Random.nextFloat() * 0.10f)
        _uiState.update { current ->
            current.copy(
                playerJumpHeight = maxOf(current.playerJumpHeight, 0.02f),
                playerJumpVelocity = 2.75f,
                playerSlideSec = 0f,
                particles = (current.particles + ParticleEmitter.emitJumpTakeoff(current.playerVisualLane, 0.72f))
                    .takeLast(96)
            )
        }
    }

    fun triggerSlide() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        val airborne = state.playerJumpHeight > 0.04f
        if (!airborne && state.playerSlideSec > 0.22f) return
        audioEngine.playSfx(SfxType.SLIDE, pitchScale = if (airborne) 1.12f else 0.98f)
        _uiState.update { current ->
            current.copy(
                playerJumpVelocity = if (airborne) -4.3f else current.playerJumpVelocity,
                playerSlideSec = 0.76f,
                particles = (current.particles + ParticleEmitter.emitSlideSparks(current.playerVisualLane, 0.72f))
                    .takeLast(96)
            )
        }
    }

    fun onPlayfieldTap() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        if (state.isRunnerAbilityBlockedByCaro) {
            activateCharacterAbility()
            return
        }
        if (state.isSelectedAbilityReady) {
            activateCharacterAbility()
        } else if (!state.isSelectedAbilityActive) {
            val nowMs = System.currentTimeMillis()
            if (nowMs - cooldownTapToastAtMs >= 1100L) {
                cooldownTapToastAtMs = nowMs
                val remainSec = ceil(state.selectedAbilityCooldownSec).toInt().coerceAtLeast(1)
                val abilityEmoji = state.selectedAbility?.emoji ?: "⚡"
                audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 0.76f)
                _uiState.update { current ->
                    current.copy(
                        toasts = current.toasts + FloatingToast(
                            id = nextToastId++,
                            text = "$abilityEmoji Recargando: ${remainSec}s",
                            lane = current.playerLane,
                            y = 0.62f,
                            color = MangoGold
                        )
                    )
                }
            }
        }
    }

    fun pauseGame() {
        if (_uiState.value.phase == GamePhase.RUNNING) {
            audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 0.88f)
            _uiState.update { it.copy(phase = GamePhase.PAUSED) }
            syncMusicMood()
        }
    }

    fun resumeGame() {
        if (_uiState.value.phase == GamePhase.PAUSED) {
            audioEngine.playSfx(SfxType.UI_CLICK, pitchScale = 1.12f)
            _uiState.update { it.copy(phase = GamePhase.RUNNING) }
            syncMusicMood()
            startLoop()
        }
    }

    fun returnToLobby() {
        loopJob?.cancel()
        val current = _uiState.value
        // Bank any coins & mission progress earned if returning mid-run (e.g. from Pause)
        if (current.phase == GamePhase.PAUSED ||
            current.phase == GamePhase.PAUSED_FOR_QUESTION ||
            current.phase == GamePhase.RESUMING
        ) {
            val earned = current.runCoinsEarned
            flushRunProgressToDisk(
                runScore = current.score,
                runLevel = current.level,
                runPhones = current.phonesCollected,
                coinsToBank = earned
            )
            _uiState.update {
                it.copy(
                    coins = it.coins + earned,
                    runCoinsEarned = 0,
                    dailyMissions = buildDailyMissionUiList(),
                    achievements = buildAchievementUiList()
                )
            }
        }
        audioEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update {
            it.copy(
                phase = GamePhase.LOBBY,
                activeQuickChallenge = null,
                resumingCountdownSec = 0f,
                recentlyUnlockedOutfitBanner = null
            )
        }
        syncMusicMood()
    }

    fun enterHomeShelterFromButton() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING || state.homeVisitsAvailable <= 0) return
        audioEngine.playSfx(SfxType.HOME_ENTER)
        val updatedVehicleCooldowns = state.vehicleCooldowns.toMutableMap()
        val activeV = state.activeVehicleState.vehicle
        if (activeV != null && state.activeVehicleState.isActiveOrTransitioning) {
            updatedVehicleCooldowns[activeV] = state.vehicleUpgradeFor(activeV).effectiveCooldownSec * 0.55f
        }
        _uiState.update {
            it.copy(
                phase = GamePhase.HOME_RECHARGE,
                homeVisitsAvailable = (it.homeVisitsAvailable - 1).coerceAtLeast(0),
                homeRechargeMode = HomeRechargeMode.NONE,
                homeCaroSuspicion = 0f,
                homeEnergyGained = 0f,
                homeBustedByCaro = false,
                activeVehicleState = ActiveVehicleRuntimeState(),
                vehicleCooldowns = updatedVehicleCooldowns
            )
        }
        syncMusicMood()
        speakReaction(state.selectedRunner, VoiceReactionEvent.HOME_RECHARGE_ENTER, forceImmediate = true)
        startLoop()
    }

    fun selectHomeRechargeMode(mode: HomeRechargeMode) {
        val state = _uiState.value
        if (state.phase != GamePhase.HOME_RECHARGE || state.homeBustedByCaro) return
        audioEngine.playSfx(SfxType.WIFI_PULSE)
        _uiState.update { it.copy(homeRechargeMode = mode) }
    }

    fun tapHomeBoost() {
        val state = _uiState.value
        if (state.phase != GamePhase.HOME_RECHARGE ||
            state.homeRechargeMode == HomeRechargeMode.NONE ||
            state.homeBustedByCaro
        ) return

        val runnerBonus = state.selectedRunner.homeRechargeMultiplier
        val boost = if (state.homeRechargeMode == HomeRechargeMode.BED_WITH_PHONE) {
            4.5f * runnerBonus
        } else {
            3.0f * runnerBonus
        }
        val suspicionAdd = if (state.homeRechargeMode == HomeRechargeMode.BED_WITH_PHONE) 4.2f else 2.2f
        val energyPitch = 0.88f + (state.energy / 100f) * 0.45f
        audioEngine.playSfx(SfxType.HOME_BOOST, pitchScale = energyPitch)
        _uiState.update { current ->
            val newEnergy = (current.energy + boost).coerceAtMost(100f)
            val gained = (newEnergy - current.energy).coerceAtLeast(0f)
            current.copy(
                energy = newEnergy,
                homeEnergyGained = current.homeEnergyGained + gained,
                homeCaroSuspicion = (current.homeCaroSuspicion + suspicionAdd).coerceAtMost(100f)
            )
        }
    }

    fun leaveHomeRecharge() {
        val state = _uiState.value
        if (state.phase != GamePhase.HOME_RECHARGE) return
        val tvCalmBonus = if (state.homeRechargeMode == HomeRechargeMode.WATCHING_TV && !state.homeBustedByCaro) 20f else 8f
        val bustedPenalty = if (state.homeBustedByCaro) -14f else 0f
        if (state.homeEnergyGained >= 1f || state.homeRechargeMode != HomeRechargeMode.NONE) {
            unflushedHomeRecharges += 1
        }
        val toasts = state.toasts.toMutableList()
        toasts += FloatingToast(
            id = nextToastId++,
            text = if (state.homeBustedByCaro) "¡A correr que viene ${state.activeChaser.shortName}!" else "¡Recargado en Casa! ⚡",
            lane = state.playerLane,
            y = 0.7f,
            color = if (state.homeBustedByCaro) MangoGold else EnergyHigh
        )
        checkNewChallengeCompletions(toasts, state.playerLane)
        flushRunProgressToDisk(
            runScore = state.score,
            runLevel = state.level,
            runPhones = state.phonesCollected,
            coinsToBank = 0
        )
        audioEngine.playSfx(SfxType.CHORE_DONE)
        _uiState.update { current ->
            val nextDistance = (current.caroDistance + tvCalmBonus + bustedPenalty).coerceIn(30f, 92f)
            current.copy(
                phase = GamePhase.RUNNING,
                caroDistance = nextDistance,
                invulnerableSec = 1.6f,
                homeRechargeMode = HomeRechargeMode.NONE,
                homeBustedByCaro = false,
                entities = current.entities.filter { it.y < 0.55f },
                toasts = toasts,
                dailyMissions = buildDailyMissionUiList(),
                achievements = buildAchievementUiList()
            )
        }
        syncMusicMood()
        startLoop()
    }

    fun tapHouseChore() {
        val state = _uiState.value
        if (state.phase != GamePhase.GROUNDED_CHORE || state.choreCompleted) return
        val nextTaps = state.choreTapsDone + 1
        val done = nextTaps >= state.currentChore.requiredTaps
        if (done) {
            audioEngine.playSfx(SfxType.CHORE_DONE)
            speakReaction(state.selectedRunner, VoiceReactionEvent.CHORE_COMPLETED, forceImmediate = true)
        } else {
            val progressPitch = 0.90f + (nextTaps.toFloat() / state.currentChore.requiredTaps) * 0.45f
            audioEngine.playSfx(SfxType.CHORE_TAP, pitchScale = progressPitch)
        }
        _uiState.update {
            it.copy(
                choreTapsDone = nextTaps.coerceAtMost(it.currentChore.requiredTaps),
                choreCompleted = done
            )
        }
    }

    fun resumeAfterChore() {
        val state = _uiState.value
        if (state.phase != GamePhase.GROUNDED_CHORE || !state.choreCompleted) return
        unflushedChores += 1
        val toasts = state.toasts.toMutableList()
        toasts += FloatingToast(
            id = nextToastId++,
            text = "¡Celular recuperado! +8🪙",
            lane = state.playerLane,
            y = 0.72f,
            color = WifiCyan
        )
        checkNewChallengeCompletions(toasts, state.playerLane)
        flushRunProgressToDisk(
            runScore = state.score,
            runLevel = state.level,
            runPhones = state.phonesCollected,
            coinsToBank = 0
        )
        audioEngine.playSfx(SfxType.RUNNER_SWITCH)
        _uiState.update { current ->
            current.copy(
                phase = GamePhase.RUNNING,
                energy = 85f,
                caroDistance = 76f,
                invulnerableSec = 2.4f,
                speedBoostSec = 0f,
                shieldSec = 0f,
                activeAbility = null,
                activeAbilityRemainingSec = 0f,
                activeVehicleState = ActiveVehicleRuntimeState(),
                playerJumpHeight = 0f,
                playerJumpVelocity = 0f,
                playerSlideSec = 0f,
                combo = 0,
                runCoinsEarned = current.runCoinsEarned + 8,
                entities = current.entities.filter { it.y < 0.45f },
                choreTapsDone = 0,
                choreCompleted = false,
                toasts = toasts,
                particles = emptyList(),
                dailyMissions = buildDailyMissionUiList(),
                achievements = buildAchievementUiList()
            )
        }
        syncMusicMood()
        startLoop()
    }

    private fun startLoop() {
        if (loopJob?.isActive == true) return
        loopJob = viewModelScope.launch {
            var lastTimeNs = System.nanoTime()
            while (isActive) {
                delay(16L)
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastTimeNs) / 1_000_000_000f).coerceIn(0.005f, 0.05f)
                lastTimeNs = nowNs

                when (_uiState.value.phase) {
                    GamePhase.RUNNING -> tickCityRun(dt)
                    GamePhase.PAUSED_FOR_QUESTION -> tickQuestionChallenge(dt)
                    GamePhase.RESUMING -> tickResumingCountdown(dt)
                    GamePhase.HOME_RECHARGE -> tickHomeRecharge(dt)
                    else -> {
                        loopJob = null
                        break
                    }
                }
            }
        }
    }

    /**
     * Dedicated tick executed ONLY during PAUSED_FOR_QUESTION.
     * Race movement, chasers, obstacles, score, distance, vehicle battery, and ability timers
     * remain 100% frozen while only the question countdown or brief result feedback advances.
     */
    private fun tickQuestionChallenge(dt: Float) {
        val state = _uiState.value
        val challenge = state.activeQuickChallenge
        if (challenge == null) {
            beginResumeFromQuestion()
            return
        }

        if (challenge.outcome == QuestionChallengeOutcome.PENDING) {
            val nextRemaining = (challenge.remainingSec - dt).coerceAtLeast(0f)
            if (nextRemaining <= 0f) {
                val diffCfg = state.selectedDifficulty.config
                val chaser = state.activeChaser
                val nextNotifications = if (chaser == ChaserType.CARO) {
                    (state.caroNotifications + createCaroNotification()).takeLast(2)
                } else {
                    state.caroNotifications
                }
                audioEngine.playSfx(SfxType.QUIZ_WRONG)
                _uiState.update { current ->
                    current.copy(
                        caroDistance = (current.caroDistance - diffCfg.timeoutChaserSurge).coerceAtLeast(10f),
                        energy = (current.energy - diffCfg.timeoutEnergyPenalty).coerceAtLeast(10f),
                        chaserSurgeSec = maxOf(current.chaserSurgeSec, 1.8f),
                        caroMistakeStreak = if (chaser == ChaserType.CARO) current.caroMistakeStreak + 1 else current.caroMistakeStreak,
                        caroNotifications = nextNotifications,
                        activeQuickChallenge = challenge.copy(
                            remainingSec = 0f,
                            outcome = QuestionChallengeOutcome.TIMEOUT,
                            feedbackRemainingSec = 1.85f
                        ),
                        toasts = current.toasts + FloatingToast(
                            id = nextToastId++,
                            text = "⏰ ¡Tiempo agotado!",
                            lane = current.playerLane,
                            y = 0.56f,
                            color = EnergyLow
                        )
                    )
                }
            } else {
                _uiState.update { current ->
                    current.copy(activeQuickChallenge = challenge.copy(remainingSec = nextRemaining))
                }
            }
        } else {
            val nextFeedback = (challenge.feedbackRemainingSec - dt).coerceAtLeast(0f)
            if (nextFeedback <= 0f) {
                beginResumeFromQuestion()
            } else {
                _uiState.update { current ->
                    current.copy(activeQuickChallenge = challenge.copy(feedbackRemainingSec = nextFeedback))
                }
            }
        }
    }

    /**
     * Brief safe re-entry countdown after closing a question panel so the player
     * can re-orient on the lanes with zero sudden jumps or unfair instant collisions.
     */
    private fun tickResumingCountdown(dt: Float) {
        val state = _uiState.value
        val remaining = (state.resumingCountdownSec - dt).coerceAtLeast(0f)
        if (remaining <= 0f) {
            _uiState.update { current ->
                current.copy(
                    phase = GamePhase.RUNNING,
                    resumingCountdownSec = 0f
                )
            }
            syncMusicMood()
        } else {
            _uiState.update { current ->
                current.copy(resumingCountdownSec = remaining)
            }
        }
    }

    private fun tickHomeRecharge(dt: Float) {
        val state = _uiState.value
        if (state.homeRechargeMode == HomeRechargeMode.NONE || state.homeBustedByCaro) return

        val runnerBonus = state.selectedRunner.homeRechargeMultiplier
        val energyRate = when (state.homeRechargeMode) {
            HomeRechargeMode.BED_WITH_PHONE -> 17f * runnerBonus
            HomeRechargeMode.WATCHING_TV -> 11f * runnerBonus
            HomeRechargeMode.NONE -> 0f
        }
        val suspicionRate = when (state.homeRechargeMode) {
            HomeRechargeMode.BED_WITH_PHONE -> 15.5f + (state.level - 1) * 1.6f
            HomeRechargeMode.WATCHING_TV -> 9.2f + (state.level - 1) * 1.1f
            HomeRechargeMode.NONE -> 0f
        }

        val nextEnergy = (state.energy + energyRate * dt).coerceAtMost(100f)
        val gained = (nextEnergy - state.energy).coerceAtLeast(0f)
        val nextSuspicion = (state.homeCaroSuspicion + suspicionRate * dt).coerceAtMost(100f)
        val busted = nextSuspicion >= 100f

        if (busted) {
            audioEngine.playSfx(SfxType.HOME_BUSTED)
            speakChaserReaction(state.activeChaser, VoiceReactionEvent.HOME_BUSTED_BY_CARO, forceImmediate = true)
        }

        _uiState.update { current ->
            current.copy(
                energy = if (busted) (current.energy - 8f).coerceAtLeast(35f) else nextEnergy,
                homeEnergyGained = current.homeEnergyGained + gained,
                homeCaroSuspicion = nextSuspicion,
                homeBustedByCaro = busted
            )
        }
    }

    private fun tickCityRun(dt: Float) {
        val state = _uiState.value
        val theme = LevelCatalog.forLevel(state.level)
        val runner = state.selectedRunner

        val preTickVehicle = if (state.activeVehicleState.phase == VehicleRidePhase.RIDING ||
            state.activeVehicleState.phase == VehicleRidePhase.MOUNTING
        ) {
            state.activeVehicleState.vehicle
        } else {
            null
        }
        val laneAgilityMult = preTickVehicle?.let { state.vehicleUpgradeFor(it).effectiveLaneAgilityMultiplier } ?: 1f

        val laneDiff = state.playerLane - state.playerVisualLane
        val laneLerp = 1f - exp(-15.5f * laneAgilityMult * dt)
        val newVisualLane = if (abs(laneDiff) < 0.006f) {
            state.playerLane.toFloat()
        } else {
            state.playerVisualLane + laneDiff * laneLerp
        }
        val lateralVelocity = if (dt > 0f) (newVisualLane - state.playerVisualLane) / dt else 0f
        val targetTilt = (lateralVelocity * 0.14f).coerceIn(-1f, 1f)
        val tiltLerp = 1f - exp(-13.5f * dt)
        val newLaneTilt = state.playerLaneTilt + (targetTilt - state.playerLaneTilt) * tiltLerp

        val caroDiff = state.caroLane - state.caroVisualLane
        val caroLerp = 1f - exp(-7.8f * dt)
        val newCaroVisualLane = if (abs(caroDiff) < 0.008f) {
            state.caroLane.toFloat()
        } else {
            state.caroVisualLane + caroDiff * caroLerp
        }

        val chaser = state.activeChaser
        val activeStage = state.activeCampaignStage
        val nextInvuln = (state.invulnerableSec - dt).coerceAtLeast(0f)
        var speedBoostSec = (state.speedBoostSec - dt).coerceAtLeast(0f)
        var shieldSec = (state.shieldSec - dt).coerceAtLeast(0f)
        val nextChaserEntrance = (state.chaserEntranceProgress + dt * 2.1f).coerceAtMost(1f)
        var nextChaserFrustrated = (state.chaserFrustratedSec - dt).coerceAtLeast(0f)
        var nextChaserSurge = (state.chaserSurgeSec - dt).coerceAtLeast(0f)
        var nextPlayerHit = (state.playerHitReactionSec - dt).coerceAtLeast(0f)
        var nextPlayerCelebrate = (state.playerCelebrateSec - dt).coerceAtLeast(0f)
        var nextPlayerDodge = (state.playerDodgeSec - dt).coerceAtLeast(0f)
        var nextChaserAbility = state.activeChaserAbility
        var nextChaserAbilitySec = (state.chaserAbilityRemainingSec - dt).coerceAtLeast(0f)
        if (nextChaserAbility != null && nextChaserAbilitySec <= 0f) {
            nextChaserAbility = null
            nextChaserAbilitySec = 0f
        }
        var nextRunnerAbilityBlockedSec = (state.runnerAbilityBlockedSec - dt).coerceAtLeast(0f)
        val nextCaroNotifications = state.caroNotifications
            .map { it.copy(remainingSec = it.remainingSec - dt) }
            .filter { it.remainingSec > 0f }
            .toMutableList()
        var nextCaroMistakeStreak = state.caroMistakeStreak
        var nextStageDodges = state.stageDodgesDone
        var nextBossState = state.bossState
        var nextQuickChallenge = state.activeQuickChallenge
        if (bannerTimer > 0f) bannerTimer = (bannerTimer - dt).coerceAtLeast(0f)
        if (wifiSoundCooldown > 0f) wifiSoundCooldown = (wifiSoundCooldown - dt).coerceAtLeast(0f)
        if (caroVoiceTauntCooldown > 0f) caroVoiceTauntCooldown = (caroVoiceTauntCooldown - dt).coerceAtLeast(0f)

        // Jump arc physics & crouch-slide timer
        var nextJumpHeight = state.playerJumpHeight
        var nextJumpVelocity = state.playerJumpVelocity
        if (nextJumpHeight > 0f || nextJumpVelocity > 0f) {
            nextJumpHeight += nextJumpVelocity * dt
            nextJumpVelocity -= 7.4f * dt
            if (nextJumpHeight <= 0f) {
                nextJumpHeight = 0f
                nextJumpVelocity = 0f
            }
        }
        val nextSlideSec = (state.playerSlideSec - dt).coerceAtLeast(0f)
        val nextGestureHintSec = (state.gestureHintSec - dt).coerceAtLeast(0f)

        val newToasts = state.toasts
            .map { it.copy(y = it.y - dt * 0.16f, life = it.life - dt * 1.15f) }
            .filter { it.life > 0f }
            .toMutableList()

        // Step 3D particle physics (velocity, gravity, asphalt bounce, spin & fade)
        val newParticles = state.particles
            .mapNotNull { p ->
                val nextLife = p.life - p.decayRate * dt
                if (nextLife <= 0f) return@mapNotNull null
                var nextAlt = p.altitude + p.vAltitude * dt
                var nextVAlt = p.vAltitude - p.gravity * dt
                var nextVLane = p.vLane * (1f - 0.8f * dt).coerceAtLeast(0.5f)
                if (nextAlt < 0f && p.gravity > 0f) {
                    nextAlt = 0f
                    nextVAlt = abs(nextVAlt) * 0.42f
                    nextVLane *= 0.72f
                }
                val nextZ = p.z + p.vZ * dt
                if (nextZ > 1.15f || nextZ < 0.02f) return@mapNotNull null
                p.copy(
                    lane = p.lane + p.vLane * dt,
                    z = nextZ,
                    altitude = nextAlt,
                    vLane = nextVLane,
                    vAltitude = nextVAlt,
                    life = nextLife,
                    rotation = p.rotation + p.spin * dt
                )
            }
            .toMutableList()

        // Tick active character ability duration & independent per-character cooldowns
        var nextActiveAbility = state.activeAbility
        var nextActiveAbilitySec = (state.activeAbilityRemainingSec - dt).coerceAtLeast(0f)
        val nextCooldowns = state.abilityCooldowns.toMutableMap()
        if (nextActiveAbility != null && nextActiveAbilitySec <= 0f) {
            nextCooldowns[nextActiveAbility.owner] = nextActiveAbility.cooldownSec
            nextActiveAbility = null
            nextActiveAbilitySec = 0f
        }
        for (member in FamilyCharacter.playableRunners) {
            val prevCd = nextCooldowns[member] ?: 0f
            if (prevCd > 0f) {
                val updatedCd = (prevCd - dt).coerceAtLeast(0f)
                nextCooldowns[member] = updatedCd
                if (updatedCd <= 0f && member == runner && nextActiveAbility == null) {
                    val readyAbility = CharacterAbility.forCharacter(member)
                    if (readyAbility != null) {
                        audioEngine.playSfx(SfxType.ABILITY_READY)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "${readyAbility.emoji} ¡${readyAbility.displayName} listo!",
                            lane = state.playerLane,
                            y = 0.58f,
                            color = readyAbility.accentColor
                        )
                    }
                }
            }
        }

        // Tick Escape Vehicle state machine (MOUNTING -> RIDING -> DISMOUNTING) & per-vehicle cooldowns
        var nextVehicleState = state.activeVehicleState
        val nextVehicleCooldowns = state.vehicleCooldowns.toMutableMap()
        val activeVeh = nextVehicleState.vehicle
        if (activeVeh != null) {
            val vehUpgrades = state.vehicleUpgradeFor(activeVeh)
            when (nextVehicleState.phase) {
                VehicleRidePhase.MOUNTING -> {
                    val prog = (nextVehicleState.transitionProgress + dt * 3.4f).coerceAtMost(1f)
                    nextVehicleState = if (prog >= 1f) {
                        nextVehicleState.copy(phase = VehicleRidePhase.RIDING, transitionProgress = 1f)
                    } else {
                        nextVehicleState.copy(transitionProgress = prog)
                    }
                }
                VehicleRidePhase.RIDING -> {
                    val rem = (nextVehicleState.remainingSec - dt).coerceAtLeast(0f)
                    val pct = if (nextVehicleState.maxDurationSec > 0f) {
                        (rem / nextVehicleState.maxDurationSec * 100f).coerceIn(0f, 100f)
                    } else {
                        0f
                    }
                    val elapsed = nextVehicleState.elapsedRidingSec + dt
                    if (rem <= 0f) {
                        audioEngine.playSfx(SfxType.VEHICLE_DISMOUNT)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "🔋 ${activeVeh.emoji} Batería agotada · A pie",
                            lane = state.playerLane,
                            y = 0.60f,
                            color = MangoGold
                        )
                        nextVehicleState = nextVehicleState.copy(
                            phase = VehicleRidePhase.DISMOUNTING,
                            transitionProgress = 1f,
                            remainingSec = 0f,
                            energyPercent = 0f,
                            elapsedRidingSec = elapsed
                        )
                    } else {
                        if (pct <= 22f && !lowVehicleBatteryWarned) {
                            lowVehicleBatteryWarned = true
                            audioEngine.playSfx(SfxType.VEHICLE_LOW_BATTERY)
                        } else if (pct > 32f) {
                            lowVehicleBatteryWarned = false
                        }
                        nextVehicleState = nextVehicleState.copy(
                            remainingSec = rem,
                            energyPercent = pct,
                            elapsedRidingSec = elapsed
                        )
                    }
                }
                VehicleRidePhase.DISMOUNTING -> {
                    val prog = (nextVehicleState.transitionProgress - dt * 3.8f).coerceAtLeast(0f)
                    if (prog <= 0f) {
                        // Early manual dismount earns a slightly shorter recharge wait
                        val cooldownFactor = (1f - (nextVehicleState.energyPercent / 250f)).coerceIn(0.45f, 1f)
                        nextVehicleCooldowns[activeVeh] = vehUpgrades.effectiveCooldownSec * cooldownFactor
                        nextVehicleState = ActiveVehicleRuntimeState()
                    } else {
                        nextVehicleState = nextVehicleState.copy(transitionProgress = prog)
                    }
                }
                VehicleRidePhase.INACTIVE -> Unit
            }
        }
        for (veh in EscapeVehicleType.entries) {
            val prevCd = nextVehicleCooldowns[veh] ?: 0f
            if (prevCd > 0f) {
                val updatedCd = (prevCd - dt).coerceAtLeast(0f)
                nextVehicleCooldowns[veh] = updatedCd
                if (updatedCd <= 0f && veh.owner == runner && !nextVehicleState.isActiveOrTransitioning) {
                    audioEngine.playSfx(SfxType.VEHICLE_READY)
                    newToasts += FloatingToast(
                        id = nextToastId++,
                        text = "${veh.emoji} ¡${veh.shortLabel} listo!",
                        lane = state.playerLane,
                        y = 0.56f,
                        color = veh.accentColor
                    )
                }
            }
        }

        val activeRidingVehicle = if (nextVehicleState.phase == VehicleRidePhase.RIDING ||
            nextVehicleState.phase == VehicleRidePhase.MOUNTING
        ) {
            nextVehicleState.vehicle
        } else {
            null
        }
        val activeVehicleUpgrades = activeRidingVehicle?.let { state.vehicleUpgradeFor(it) }
        val vehicleSpeedMult = activeVehicleUpgrades?.effectiveSpeedMultiplier ?: 1f

        val isStealthActive = nextActiveAbility == CharacterAbility.STEALTH_MODE
        val isMagnetActive = nextActiveAbility == CharacterAbility.WIFI_MAGNET
        val isCoffeeActive = nextActiveAbility == CharacterAbility.COFFEE_BOOST

        quoteTimer += dt
        var nextCaroQuote = state.caroQuote
        var nextCaroLane = state.caroLane
        if (quoteTimer > 3.2f) {
            quoteTimer = 0f
            nextCaroQuote = if (isStealthActive) {
                "¿Dónde se metió ${runner.displayName}?!"
            } else {
                chaser.chaseQuotes.random()
            }
        }
        if (!isStealthActive && Random.nextFloat() < dt * (0.95f + state.level * 0.25f) * chaser.trackSpeedMultiplier) {
            nextCaroLane = state.playerLane
        }

        val diffCfg = state.selectedDifficulty.config
        val wifiSpeedBoost = if (state.inWifiZone) 1.14f else 1f
        val turboSpeedBoost = if (speedBoostSec > 0f) 1.36f else 1f
        val coffeeSpeedBoost = if (isCoffeeActive) 1.34f else 1f
        val stageSpeedMult = activeStage?.speedMultiplier ?: 1f
        val bossSpeedMult = if (nextBossState.phase == BossBattlePhase.ACTIVE) {
            1f + (nextBossState.currentWavePhase - 1) * 0.05f
        } else {
            1f
        }
        val levelAccelCurve = 1f + (state.level - 1) * 0.05f * (diffCfg.accelerationFactor - 1f)
        val baseDifficultySpeed = (theme.roadSpeed * diffCfg.initialSpeedMultiplier * levelAccelCurve)
            .coerceIn(0.24f, diffCfg.maxSpeedCap)
        val effectiveSpeed = baseDifficultySpeed * wifiSpeedBoost * turboSpeedBoost * coffeeSpeedBoost * vehicleSpeedMult * stageSpeedMult * bossSpeedMult
        // Exact continuous road Z distance traveled (1:1 synced with obstacle approach entity.y += effectiveSpeed * dt)
        val nextScroll = state.scrollOffset + effectiveSpeed * dt
        val strideRate = 10.5f + effectiveSpeed * 9.5f +
            (if (speedBoostSec > 0f || isCoffeeActive) 4.2f else 0f) +
            (if (activeRidingVehicle != null) 3.4f else 0f)
        val nextRunPhase = (state.runAnimPhase + dt * strideRate) % (2f * PI.toFloat())

        var score = state.score
        var phones = state.phonesCollected
        var wifiZonesUsed = state.wifiZonesUsed
        var runCoins = state.runCoinsEarned
        var combo = state.combo
        var energy = state.energy
        var caroDistance = state.caroDistance
        var inWifi = false
        var inDead = false
        var triggerHomePortal = false

        val playerY = 0.72f
        val playerHitTop = playerY - 0.055f
        val playerHitBottom = playerY + 0.055f

        val movedEntities = mutableListOf<RoadEntity>()
        for (entity in state.entities) {
            val nextY = entity.y + effectiveSpeed * dt
            if (nextY - entity.height > 1.18f) continue

            var updated = entity.copy(y = nextY)

            // Ludma's 5G WiFi Magnet pulls collectibles from all 3 lanes into her lane!
            val isMagnetizable = updated.type == EntityType.PHONE ||
                updated.type == EntityType.GOLDEN_PHONE ||
                updated.type == EntityType.ALLY_BOOST ||
                updated.type == EntityType.SPEED_BOOST ||
                updated.type == EntityType.SHIELD_ITEM ||
                updated.type == EntityType.HYDRATION_PICKUP
            if (isMagnetActive && isMagnetizable && !updated.collected && nextY in 0.42f..0.82f) {
                updated = updated.copy(lane = state.playerLane)
            }

            val sameLane = abs(newVisualLane - updated.lane) < 0.45f
            val entityTop = updated.y - updated.height * 0.5f
            val entityBottom = updated.y + updated.height * 0.5f
            val overlapsY = entityBottom >= playerHitTop && entityTop <= playerHitBottom

            if (sameLane && overlapsY) {
                when (updated.type) {
                    EntityType.WIFI_ZONE -> {
                        inWifi = true
                        if (!updated.collected) {
                            updated = updated.copy(collected = true)
                            wifiZonesUsed += 1
                            unflushedWifi += 1
                            score += 10
                            runCoins += 4
                            newParticles += ParticleEmitter.emitWifiZonePickup(newVisualLane, playerY)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "📶 ¡Full WiFi! +4🪙",
                                lane = updated.lane,
                                y = playerY - 0.08f,
                                color = WifiCyan
                            )
                        }
                        energy = (energy + 25f * dt).coerceAtMost(100f)
                        caroDistance = (caroDistance + 8.5f * dt).coerceAtMost(100f)
                        if (wifiSoundCooldown <= 0f) {
                            audioEngine.playSfx(SfxType.WIFI_PULSE)
                            wifiSoundCooldown = 0.45f
                        }
                    }

                    EntityType.DEAD_ZONE -> {
                        if (!isStealthActive) {
                            inDead = true
                            val slideFactor = if (nextSlideSec > 0f) 0.5f else 1f
                            caroDistance = (caroDistance - 6f * slideFactor * dt).coerceAtLeast(0f)
                            energy = (energy - 3.5f * slideFactor * dt).coerceAtLeast(0f)
                        }
                    }

                    EntityType.PHONE -> if (!updated.collected) {
                        updated = updated.copy(collected = true)
                        phones += 1
                        unflushedPhones += 1
                        combo += 1
                        val pts = ((15 + minOf(combo, 10) * 2) * runner.phoneScoreMultiplier * diffCfg.scoreRewardMultiplier).toInt().coerceAtLeast(1)
                        val coinGain = (3f * diffCfg.coinRewardMultiplier).toInt().coerceAtLeast(1)
                        score += pts
                        runCoins += coinGain
                        energy = (energy + 6.5f).coerceAtMost(100f)
                        caroDistance = (caroDistance + 3.5f).coerceAtMost(100f)
                        val comboPitch = 1f + minOf(combo, 8) * 0.055f
                        audioEngine.playSfx(SfxType.PHONE_PICKUP, pitchScale = comboPitch)
                        if (combo == 3 || combo == 5 || combo == 8 || (combo >= 10 && combo % 5 == 0)) {
                            audioEngine.playSfx(SfxType.COMBO_STREAK, pitchScale = (0.95f + minOf(combo, 12) * 0.04f))
                        }
                        newParticles += ParticleEmitter.emitPhonePickup(updated.lane.toFloat(), playerY, isGolden = false)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "+$pts 📱 +${coinGain}🪙",
                            lane = updated.lane,
                            y = playerY - 0.06f,
                            color = EnergyHigh
                        )
                    }

                    EntityType.GOLDEN_PHONE -> if (!updated.collected) {
                        updated = updated.copy(collected = true)
                        phones += 1
                        unflushedPhones += 1
                        combo += 2
                        val pts = (40 * runner.phoneScoreMultiplier * diffCfg.scoreRewardMultiplier).toInt().coerceAtLeast(1)
                        val coinGain = (10f * diffCfg.coinRewardMultiplier).toInt().coerceAtLeast(1)
                        score += pts
                        runCoins += coinGain
                        energy = (energy + 14f).coerceAtMost(100f)
                        caroDistance = (caroDistance + 7f).coerceAtMost(100f)
                        audioEngine.playSfx(SfxType.GOLDEN_PHONE)
                        speakReaction(runner, VoiceReactionEvent.GOLDEN_PHONE_OR_COMBO)
                        newParticles += ParticleEmitter.emitPhonePickup(updated.lane.toFloat(), playerY, isGolden = true)
                        if (nextBossState.phase == BossBattlePhase.ACTIVE) {
                            val nextHp = (nextBossState.resistanceCurrent - 8).coerceAtLeast(0)
                            nextBossState = nextBossState.copy(
                                resistanceCurrent = nextHp,
                                hitFlashSec = 0.45f,
                                currentWavePhase = bossPhaseForHp(nextHp, nextBossState.resistanceMax)
                            )
                        }
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "+$pts ✨ +10🪙",
                            lane = updated.lane,
                            y = playerY - 0.08f,
                            color = MangoGold
                        )
                        if (activeRidingVehicle == EscapeVehicleType.BICYCLE && nextVehicleState.isRiding) {
                            val recoveredSec = (nextVehicleState.remainingSec + 0.85f).coerceAtMost(nextVehicleState.maxDurationSec)
                            nextVehicleState = nextVehicleState.copy(
                                remainingSec = recoveredSec,
                                energyPercent = (recoveredSec / nextVehicleState.maxDurationSec * 100f).coerceIn(0f, 100f)
                            )
                            audioEngine.playSfx(SfxType.VEHICLE_ENERGY_RECOVER)
                        }
                    }

                    EntityType.ALLY_BOOST -> if (!updated.collected) {
                        updated = updated.copy(collected = true)
                        val allyChar = updated.allyCharacter ?: FamilyCharacter.NESTOR
                        val allyName = allyChar.displayName
                        energy = (energy + 18f).coerceAtMost(100f)
                        caroDistance = (caroDistance + 12f).coerceAtMost(100f)
                        score += 25
                        runCoins += 6
                        audioEngine.playSfx(SfxType.ALLY_BOOST)
                        speakReaction(allyChar, VoiceReactionEvent.GOLDEN_PHONE_OR_COMBO)
                        newParticles += ParticleEmitter.emitWifiZonePickup(updated.lane.toFloat(), playerY)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "🔋 $allyName +6🪙",
                            lane = updated.lane,
                            y = playerY - 0.08f,
                            color = WifiCyan
                        )
                    }

                    EntityType.HOME_PORTAL -> if (!updated.collected) {
                        updated = updated.copy(collected = true)
                        triggerHomePortal = true
                    }

                    EntityType.SPEED_BOOST -> if (!updated.collected) {
                        updated = updated.copy(collected = true)
                        unflushedPowerUps += 1
                        speedBoostSec = state.speedBoostMaxSec
                        caroDistance = (caroDistance + 18f).coerceAtMost(100f)
                        energy = (energy + 10f).coerceAtMost(100f)
                        score += 30
                        audioEngine.playSfx(SfxType.SPEED_BOOST)
                        speakReaction(runner, VoiceReactionEvent.POWERUP_TURBO)
                        newParticles += ParticleEmitter.emitSpeedBoostPickup(newVisualLane, playerY)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "⚡ ¡TURBO VELOCIDAD!",
                            lane = updated.lane,
                            y = playerY - 0.09f,
                            color = MangoGold
                        )
                    }

                    EntityType.SHIELD_ITEM -> if (!updated.collected) {
                        updated = updated.copy(collected = true)
                        unflushedPowerUps += 1
                        shieldSec = state.shieldMaxSec
                        score += 25
                        nextPlayerCelebrate = maxOf(nextPlayerCelebrate, 0.65f)
                        audioEngine.playSfx(SfxType.SHIELD_PICKUP)
                        speakReaction(runner, VoiceReactionEvent.POWERUP_SHIELD)
                        newParticles += ParticleEmitter.emitShieldPickup(newVisualLane, playerY)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "🛡️ ¡ESCUDO ACTIVADO!",
                            lane = updated.lane,
                            y = playerY - 0.09f,
                            color = WifiCyan
                        )
                    }

                    EntityType.HYDRATION_PICKUP -> if (!updated.collected) {
                        updated = updated.copy(collected = true)
                        energy = (energy + 16f).coerceAtMost(100f)
                        caroDistance = (caroDistance + 11f).coerceAtMost(100f)
                        score += 30
                        runCoins += 5
                        nextPlayerCelebrate = maxOf(nextPlayerCelebrate, 0.85f)
                        audioEngine.playSfx(SfxType.HYDRATION_PICKUP)
                        speakChaserReaction(chaser, VoiceReactionEvent.HYDRATION_BONUS)
                        newParticles += ParticleEmitter.emitWifiZonePickup(newVisualLane, playerY)
                        if (nextBossState.phase == BossBattlePhase.ACTIVE) {
                            val nextHp = (nextBossState.resistanceCurrent - 8).coerceAtLeast(0)
                            nextBossState = nextBossState.copy(
                                resistanceCurrent = nextHp,
                                hitFlashSec = 0.45f,
                                currentWavePhase = bossPhaseForHp(nextHp, nextBossState.resistanceMax)
                            )
                            audioEngine.playSfx(SfxType.BOSS_HIT, pitchScale = 1.08f)
                        }
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "${updated.obstacleEmoji.ifEmpty { "💧" }} ¡${updated.label} +16⚡!",
                            lane = updated.lane,
                            y = playerY - 0.09f,
                            color = WifiCyan
                        )
                    }

                    EntityType.CHORE_OBSTACLE -> if (!updated.collected && nextInvuln <= 0f) {
                        updated = updated.copy(collected = true)
                        val jumpClearThreshold = when (activeRidingVehicle) {
                            EscapeVehicleType.BICYCLE -> 0.10f
                            EscapeVehicleType.ELECTRIC_SCOOTER -> 0.11f
                            else -> 0.15f
                        }
                        if (!updated.isHighObstacle && nextJumpHeight > jumpClearThreshold) {
                            // Stylish jump cleanly clears low ground barriers!
                            val scooterBonus = if (activeRidingVehicle == EscapeVehicleType.ELECTRIC_SCOOTER) 10 else 0
                            score += 15 + scooterBonus
                            nextStageDodges += 1
                            nextCaroMistakeStreak = 0
                            caroDistance = (caroDistance + 4f).coerceAtMost(100f)
                            nextPlayerDodge = 0.45f
                            nextPlayerCelebrate = maxOf(nextPlayerCelebrate, 0.55f)
                            nextChaserFrustrated = maxOf(nextChaserFrustrated, 0.95f)
                            if (activeRidingVehicle == EscapeVehicleType.BICYCLE && nextVehicleState.isRiding) {
                                val recSec = (nextVehicleState.remainingSec + activeRidingVehicle.energyRecoveryOnSkillSec)
                                    .coerceAtMost(nextVehicleState.maxDurationSec)
                                nextVehicleState = nextVehicleState.copy(
                                    remainingSec = recSec,
                                    energyPercent = (recSec / nextVehicleState.maxDurationSec * 100f).coerceIn(0f, 100f)
                                )
                                energy = (energy + 6f).coerceAtMost(100f)
                                audioEngine.playSfx(SfxType.VEHICLE_ENERGY_RECOVER)
                            }
                            if (nextBossState.phase == BossBattlePhase.ACTIVE) {
                                val nextHp = (nextBossState.resistanceCurrent - 10).coerceAtLeast(0)
                                nextBossState = nextBossState.copy(
                                    resistanceCurrent = nextHp,
                                    hitFlashSec = 0.5f,
                                    currentWavePhase = bossPhaseForHp(nextHp, nextBossState.resistanceMax)
                                )
                                audioEngine.playSfx(SfxType.BOSS_HIT, pitchScale = 1.1f)
                            } else {
                                audioEngine.playSfx(SfxType.BOING_SPRING, pitchScale = 1.08f)
                                audioEngine.playSfx(SfxType.NEAR_MISS_WHOOSH, pitchScale = 1.12f)
                            }
                            if (Random.nextFloat() < 0.48f) {
                                audioEngine.playSfx(SfxType.CHASER_GRUMBLE, pitchScale = chaserPitchScale(chaser))
                                val ev = if (Random.nextBoolean()) VoiceReactionEvent.CHASER_NEAR_MISS_REACT else VoiceReactionEvent.CHASER_ESCAPE
                                speakChaserReaction(chaser, ev)
                            }
                            newParticles += ParticleEmitter.emitJumpTakeoff(newVisualLane, playerY)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = when (activeRidingVehicle) {
                                    EscapeVehicleType.BICYCLE -> "🚲 ¡Salto Hábil! +Energía"
                                    EscapeVehicleType.ELECTRIC_SCOOTER -> "🛴 ¡Salto Eléctrico! +25"
                                    else -> "⬆️ ¡Salto Pro! +15"
                                },
                                lane = updated.lane,
                                y = playerY - 0.10f,
                                color = EnergyHigh
                            )
                        } else if (updated.isHighObstacle && nextSlideSec > 0f) {
                            // Stylish parkour slide slips cleanly underneath overhead barriers!
                            val scooterBonus = if (activeRidingVehicle == EscapeVehicleType.ELECTRIC_SCOOTER) 10 else 0
                            score += 15 + scooterBonus
                            nextStageDodges += 1
                            nextCaroMistakeStreak = 0
                            caroDistance = (caroDistance + 4f).coerceAtMost(100f)
                            nextPlayerDodge = 0.45f
                            nextPlayerCelebrate = maxOf(nextPlayerCelebrate, 0.55f)
                            nextChaserFrustrated = maxOf(nextChaserFrustrated, 0.95f)
                            if (activeRidingVehicle == EscapeVehicleType.BICYCLE && nextVehicleState.isRiding) {
                                val recSec = (nextVehicleState.remainingSec + activeRidingVehicle.energyRecoveryOnSkillSec)
                                    .coerceAtMost(nextVehicleState.maxDurationSec)
                                nextVehicleState = nextVehicleState.copy(
                                    remainingSec = recSec,
                                    energyPercent = (recSec / nextVehicleState.maxDurationSec * 100f).coerceIn(0f, 100f)
                                )
                                energy = (energy + 6f).coerceAtMost(100f)
                                audioEngine.playSfx(SfxType.VEHICLE_ENERGY_RECOVER)
                            }
                            if (nextBossState.phase == BossBattlePhase.ACTIVE) {
                                val nextHp = (nextBossState.resistanceCurrent - 10).coerceAtLeast(0)
                                nextBossState = nextBossState.copy(
                                    resistanceCurrent = nextHp,
                                    hitFlashSec = 0.5f,
                                    currentWavePhase = bossPhaseForHp(nextHp, nextBossState.resistanceMax)
                                )
                                audioEngine.playSfx(SfxType.BOSS_HIT, pitchScale = 1.05f)
                            } else {
                                audioEngine.playSfx(SfxType.NEAR_MISS_WHOOSH, pitchScale = 0.96f)
                                audioEngine.playSfx(SfxType.ESCAPE_CHEER, pitchScale = 1.05f)
                            }
                            if (Random.nextFloat() < 0.48f) {
                                audioEngine.playSfx(SfxType.CHASER_GRUMBLE, pitchScale = chaserPitchScale(chaser))
                                val ev = if (Random.nextBoolean()) VoiceReactionEvent.CHASER_NEAR_MISS_REACT else VoiceReactionEvent.CHASER_ESCAPE
                                speakChaserReaction(chaser, ev)
                            }
                            newParticles += ParticleEmitter.emitSlideSparks(newVisualLane, playerY)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = when (activeRidingVehicle) {
                                    EscapeVehicleType.BICYCLE -> "🚲 ¡Esquive Hábil! +Energía"
                                    EscapeVehicleType.ELECTRIC_SCOOTER -> "🛴 ¡Desliz Eléctrico! +25"
                                    else -> "⬇️ ¡Desliz Pro! +15"
                                },
                                lane = updated.lane,
                                y = playerY - 0.08f,
                                color = WifiCyan
                            )
                        } else if (!updated.isHighObstacle && activeRidingVehicle != null && nextVehicleState.armorHitsRemaining > 0) {
                            // Balanced vehicle armor: Compact Car (or Lv.3 protected vehicle) smashes minor LOW obstacles only!
                            // High barriers & zero-armor collisions remain dangerous (never permanent invulnerability).
                            val remainingArmor = (nextVehicleState.armorHitsRemaining - 1).coerceAtLeast(0)
                            nextVehicleState = nextVehicleState.copy(armorHitsRemaining = remainingArmor)
                            score += 25
                            nextStageDodges += 1
                            caroDistance = (caroDistance + 6f).coerceAtMost(100f)
                            nextChaserFrustrated = maxOf(nextChaserFrustrated, 1.15f)
                            nextPlayerCelebrate = maxOf(nextPlayerCelebrate, 0.55f)
                            audioEngine.playSfx(SfxType.VEHICLE_ARMOR_SMASH)
                            audioEngine.playSfx(SfxType.CHASER_GRUMBLE, pitchScale = chaserPitchScale(chaser))
                            speakChaserReaction(chaser, VoiceReactionEvent.CHASER_FRUSTRATED_BY_TRICK)
                            newParticles += ParticleEmitter.emitShieldImpact(newVisualLane, playerY, isClutchCaroBlock = false)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "${activeRidingVehicle.emoji} ¡Parachoques protegió! (${remainingArmor}🛡️)",
                                lane = updated.lane,
                                y = playerY - 0.09f,
                                color = activeVehicleUpgrades?.resolvedPrimaryColor ?: WifiCyan
                            )
                        } else if (isStealthActive) {
                            // Giuly phases invisibly right past obstacles!
                            score += 10
                            nextChaserFrustrated = maxOf(nextChaserFrustrated, 0.85f)
                            audioEngine.playSfx(SfxType.LANE_SWIPE, pitchScale = 1.35f)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "👻 ¡Sigilo! +10",
                                lane = updated.lane,
                                y = playerY - 0.08f,
                                color = CharacterAbility.STEALTH_MODE.accentColor
                            )
                        } else if (isCoffeeActive) {
                            // Néstor's Espresso Coffee Turbo smashes obstacles!
                            score += 20
                            nextChaserFrustrated = maxOf(nextChaserFrustrated, 1.0f)
                            audioEngine.playSfx(SfxType.SHIELD_BREAK, pitchScale = 1.25f)
                            newParticles += ParticleEmitter.emitSpeedBoostPickup(newVisualLane, playerY)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "☕ ¡Café imparable! +20",
                                lane = updated.lane,
                                y = playerY - 0.08f,
                                color = MangoGold
                            )
                        } else if (shieldSec > 0f) {
                            // Shield absorbs the obstacle hit and shatters in a crystalline burst!
                            shieldSec = 0f
                            caroDistance = (caroDistance + 12f).coerceAtMost(100f)
                            score += 20
                            nextPlayerCelebrate = maxOf(nextPlayerCelebrate, 0.70f)
                            nextChaserFrustrated = maxOf(nextChaserFrustrated, 1.15f)
                            audioEngine.playSfx(SfxType.SHIELD_BREAK)
                            speakReaction(runner, VoiceReactionEvent.POWERUP_SHIELD)
                            newParticles += ParticleEmitter.emitShieldImpact(newVisualLane, playerY, isClutchCaroBlock = false)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "🛡️ ¡Escudo bloqueó!",
                                lane = updated.lane,
                                y = playerY - 0.08f,
                                color = WifiCyan
                            )
                        } else if (speedBoostSec > 0f) {
                            // Turbo sprint smashes right past minor chore warnings!
                            score += 15
                            nextChaserFrustrated = maxOf(nextChaserFrustrated, 0.90f)
                            audioEngine.playSfx(SfxType.SHIELD_BREAK, pitchScale = 1.2f)
                            newParticles += ParticleEmitter.emitSpeedBoostPickup(newVisualLane, playerY)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "⚡ ¡Esquive Turbo!",
                                lane = updated.lane,
                                y = playerY - 0.08f,
                                color = MangoGold
                            )
                        } else {
                            combo = 0
                            val vehImpactMult = activeVehicleUpgrades?.impactPenaltyMultiplier ?: 1f
                            val damage = 15f * runner.caroResistanceMultiplier * vehImpactMult * diffCfg.damageMultiplier
                            energy = (energy - damage).coerceAtLeast(0f)
                            caroDistance = (caroDistance - updated.chaserSurgeMeters * vehImpactMult * diffCfg.damageMultiplier).coerceAtLeast(0f)
                            nextPlayerHit = 0.78f
                            val hitSfx = if (updated.obstacleTheme == ObstacleTheme.SCHOOL_HOMEWORK) {
                                SfxType.SCHOOL_OBSTACLE
                            } else {
                                SfxType.OBSTACLE_HIT
                            }
                            audioEngine.playSfx(hitSfx)
                            tripReactionToggle = !tripReactionToggle
                            if (updated.obstacleTheme == ObstacleTheme.NUTRITION_SNACK) {
                                nextChaserSurge = 2.0f
                                audioEngine.playSfx(SfxType.CHASER_LAUGH, pitchScale = chaserPitchScale(chaser))
                                speakChaserReaction(chaser, VoiceReactionEvent.SNACK_TEMPTATION)
                            } else if (chaser == ChaserType.CARO) {
                                // Caro accelerates progressively on repeated mistakes and emits fictional in-game alert!
                                nextCaroMistakeStreak += 1
                                nextChaserSurge = maxOf(nextChaserSurge, 2.2f + nextCaroMistakeStreak * 0.65f)
                                nextCaroNotifications += createCaroNotification()
                                audioEngine.playSfx(SfxType.CARO_NOTIFICATION)
                                if (tripReactionToggle) {
                                    audioEngine.playSfx(SfxType.CHASER_LAUGH, pitchScale = chaserPitchScale(chaser))
                                    speakChaserReaction(chaser, VoiceReactionEvent.CHASER_MOCK_TRIP)
                                } else {
                                    speakReaction(runner, VoiceReactionEvent.OBSTACLE_HIT)
                                }
                            } else {
                                if (chaser == ChaserType.LA_CANIVARE) {
                                    nextChaserSurge = 2.2f
                                }
                                if (tripReactionToggle || updated.obstacleTheme == ObstacleTheme.SCHOOL_HOMEWORK) {
                                    audioEngine.playSfx(SfxType.CHASER_LAUGH, pitchScale = chaserPitchScale(chaser))
                                    speakChaserReaction(chaser, VoiceReactionEvent.CHASER_MOCK_TRIP)
                                } else {
                                    speakReaction(runner, VoiceReactionEvent.OBSTACLE_HIT)
                                }
                            }
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "${updated.obstacleEmoji} ¡${updated.label}! -${damage.toInt()}⚡".trim(),
                                lane = updated.lane,
                                y = playerY - 0.08f,
                                color = EnergyLow
                            )
                        }
                    }
                }
            }

            val shouldKeep = when (updated.type) {
                EntityType.WIFI_ZONE, EntityType.DEAD_ZONE -> true
                else -> !updated.collected
            }
            if (shouldKeep) {
                movedEntities.add(updated)
            }
        }

        // Note: Active question challenges run exclusively in PAUSED_FOR_QUESTION via tickQuestionChallenge(dt).

        // Tick Final Boss state machine (Intro -> Active Phases -> Resistance Drain)
        var triggerBossAbilityBurst = false
        if (nextBossState.phase == BossBattlePhase.INTRO) {
            val introLeft = (nextBossState.introTimerSec - dt).coerceAtLeast(0f)
            nextBossState = if (introLeft <= 0f) {
                bannerTimer = 2.4f
                audioEngine.playSfx(SfxType.CHASER_ABILITY)
                newToasts += FloatingToast(
                    id = nextToastId++,
                    text = "⚔️ ¡A RESISTIR AL JEFE!",
                    lane = state.playerLane,
                    y = 0.52f,
                    color = MangoGold
                )
                nextBossState.copy(phase = BossBattlePhase.ACTIVE, introTimerSec = 0f)
            } else {
                nextBossState.copy(introTimerSec = introLeft)
            }
        } else if (nextBossState.phase == BossBattlePhase.ACTIVE) {
            val nextHitFlash = (nextBossState.hitFlashSec - dt).coerceAtLeast(0f)
            var nextBossCd = nextBossState.bossAttackCooldownSec - dt
            bossPassiveDamageAcc += dt * 2.8f
            var nextHp = nextBossState.resistanceCurrent
            if (bossPassiveDamageAcc >= 1f) {
                val passiveDmg = bossPassiveDamageAcc.toInt()
                bossPassiveDamageAcc -= passiveDmg
                nextHp = (nextHp - passiveDmg).coerceAtLeast(0)
            }
            val nextWavePhase = bossPhaseForHp(nextHp, nextBossState.resistanceMax)
            if (nextBossCd <= 0f && nextHp > 0) {
                triggerBossAbilityBurst = true
                nextBossCd = (9.6f - (nextWavePhase - 1) * 1.4f).coerceAtLeast(6.2f)
            }
            nextBossState = nextBossState.copy(
                resistanceCurrent = nextHp,
                hitFlashSec = nextHitFlash,
                currentWavePhase = nextWavePhase,
                bossAttackCooldownSec = nextBossCd
            )
        }

        // Trigger exclusive Chaser Special Ability periodically (or on Boss attack burst)
        var enterQuestionPause = false
        val allowAbilityCountdown = nextBossState.phase != BossBattlePhase.INTRO && nextChaserAbility == null
        if (allowAbilityCountdown) {
            chaserAbilityCooldownSec -= dt
        }
        val shouldFireChaserAbility = triggerBossAbilityBurst || (allowAbilityCountdown && chaserAbilityCooldownSec <= 0f)
        if (shouldFireChaserAbility && nextBossState.phase != BossBattlePhase.INTRO) {
            val ability = chaser.specialAbility
            val isBossActive = nextBossState.phase == BossBattlePhase.ACTIVE
            val difficultyTier = activeStage?.stageNumber ?: state.level.coerceIn(1, 4)
            nextChaserAbility = ability
            nextChaserAbilitySec = ability.durationSec
            nextChaserSurge = maxOf(nextChaserSurge, 2.3f)
            chaserAbilityCooldownSec = (if (isBossActive) 10.5f else ability.cooldownSec) * diffCfg.challengeCooldownMultiplier
            spawnChaserAbilitySequence(movedEntities, chaser, isBossActive)
            audioEngine.playSfx(SfxType.CHASER_ABILITY)
            audioEngine.playSfx(SfxType.CHASER_WHISTLE, pitchScale = chaserPitchScale(chaser))
            audioEngine.playSfx(
                SfxType.PROXIMITY_SIREN_BURST,
                pitchScale = chaserPitchScale(chaser),
                pan = ((newCaroVisualLane - newVisualLane) * 0.65f).coerceIn(-0.85f, 0.85f)
            )
            if (nextQuickChallenge == null) {
                nextQuickChallenge = CampaignCatalog.createQuickChallenge(
                    id = nextChallengeId++,
                    chaser = chaser,
                    difficultyTier = difficultyTier,
                    isBossPhase = isBossActive,
                    difficulty = state.selectedDifficulty
                )
                enterQuestionPause = true
            }
            if (chaser == ChaserType.CARO) {
                // Strictly in-game temporary runner ability lock + fictional notification
                nextRunnerAbilityBlockedSec = maxOf(nextRunnerAbilityBlockedSec, if (isBossActive) 5.2f else 4.0f)
                nextCaroNotifications += createCaroNotification()
                audioEngine.playSfx(SfxType.CARO_NOTIFICATION)
            }
            newToasts += FloatingToast(
                id = nextToastId++,
                text = "${ability.emoji} ¡${ability.title}!",
                lane = state.playerLane,
                y = 0.54f,
                color = ability.accentColor
            )
            speakChaserReaction(chaser, VoiceReactionEvent.CHASER_ABILITY)
        }

        spawnAccumulator -= dt
        if (spawnAccumulator <= 0f) {
            val densityMult = (activeStage?.obstacleDensityMultiplier ?: 1f) *
                diffCfg.obstacleFrequencyMultiplier *
                if (nextChaserAbility != null) 1.18f else 1f
            spawnAccumulator = (theme.spawnIntervalSec / densityMult).coerceAtLeast(0.36f) * Random.nextFloat().let { 0.82f + it * 0.36f }
            spawnWave(
                entities = movedEntities,
                level = state.level,
                currentEnergy = energy,
                caroDistance = caroDistance,
                activeRunner = runner,
                activeChaser = chaser,
                densityMultiplier = densityMult,
                difficultyConfig = diffCfg
            )
        }

        val scoreRateBoost = when {
            speedBoostSec > 0f -> 1.6f
            isCoffeeActive -> 1.5f
            activeRidingVehicle != null -> 1.28f
            else -> 1f
        }
        distanceScoreAccumulator += dt * (4.5f + state.level * 1.4f) * scoreRateBoost * diffCfg.scoreRewardMultiplier
        if (distanceScoreAccumulator >= 1f) {
            val add = distanceScoreAccumulator.toInt()
            score += add
            distanceScoreAccumulator -= add
        }

        val passiveDrain = (2.8f + state.level * 0.45f) * diffCfg.chaserPressureMultiplier * dt
        val surgeFactor = if (nextChaserSurge > 0f) 1.28f else 1f
        val stagePressureMult = activeStage?.pressureMultiplier ?: 1f
        val caroMistakeBoost = if (chaser == ChaserType.CARO) 1f + nextCaroMistakeStreak * 0.08f else 1f
        val vehicleChaserAdapt = if (activeRidingVehicle != null) 1.08f else 1f
        val caroClosingRate = (3.6f * theme.caroBasePressure * chaser.pressureMultiplier * stagePressureMult * diffCfg.chaserPressureMultiplier * caroMistakeBoost * surgeFactor * vehicleChaserAdapt + if (energy < 30f) 3.5f else 0f) * dt
        if (isMagnetActive) {
            energy = (energy + 8f * dt).coerceAtMost(100f)
        }
        if (isCoffeeActive) {
            caroDistance = (caroDistance + 14.0f * dt).coerceAtMost(100f)
        } else if (isStealthActive) {
            caroDistance = (caroDistance + 11.0f * dt).coerceAtMost(100f)
        } else if (speedBoostSec > 0f) {
            // Speed boost rapidly opens distance from chaser!
            caroDistance = (caroDistance + 12.5f * dt).coerceAtMost(100f)
        } else if (activeRidingVehicle != null) {
            // Vehicle speed pulls away from ALL 3 chasers while chaser dynamically adapts pursuit tension
            val escapeGain = ((vehicleSpeedMult - 1f) * 20f * dt - caroClosingRate * 0.55f)
            caroDistance = (caroDistance + escapeGain).coerceIn(0f, 100f)
            if (!inWifi && !isMagnetActive) {
                energy = (energy - passiveDrain * 0.65f).coerceAtLeast(0f)
            }
        } else if (!inWifi) {
            if (!isMagnetActive) {
                energy = (energy - passiveDrain).coerceAtLeast(0f)
            }
            caroDistance = (caroDistance - caroClosingRate).coerceAtLeast(0f)
        }

        // Enveloping Stereo Proximity Soundscape (sirens, radar pings, accelerated footsteps, device alerts)
        val chaserPan = ((newCaroVisualLane - newVisualLane) * 0.65f).coerceIn(-0.85f, 0.85f)
        val rawProximityTension = if (isStealthActive) {
            0f
        } else {
            (((46f - caroDistance) / 38f) + if (nextChaserSurge > 0f && caroDistance < 44f) 0.12f else 0f).coerceIn(0f, 1f)
        }
        audioEngine.updateProximityTension(
            tension = rawProximityTension,
            pan = chaserPan,
            chaserToneIndex = chaserToneIndex(chaser)
        )

        val caroDraining = caroDistance < 44f && shieldSec <= 0f && speedBoostSec <= 0f && !isStealthActive && !isCoffeeActive
        if (caroDraining && nextInvuln <= 0f) {
            val proximityFactor = ((44f - caroDistance) / 44f).coerceIn(0.15f, 1f)
            val momDrain = (11.5f * proximityFactor * runner.caroResistanceMultiplier * chaser.pressureMultiplier) * dt
            energy = (energy - momDrain).coerceAtLeast(0f)
            if (caroVoiceTauntCooldown <= 0f) {
                caroVoiceTauntCooldown = 6.2f
                audioEngine.playSfx(SfxType.CHASER_WHISTLE, pitchScale = chaserPitchScale(chaser), pan = chaserPan)
                speakChaserReaction(chaser, VoiceReactionEvent.CARO_CLOSE_TAUNT)
            }
        }

        // Device Wi-Fi Drop Alert when entering a Dead Zone or chaser begins draining signal
        deadZoneAlertCooldown = (deadZoneAlertCooldown - dt).coerceAtLeast(0f)
        if ((inDead || (caroDraining && !state.caroDrainingEnergy)) && deadZoneAlertCooldown <= 0f) {
            deadZoneAlertCooldown = 3.0f
            audioEngine.playSfx(SfxType.DEVICE_WIFI_DROP_ALERT, pitchScale = 1.0f, pan = chaserPan * 0.4f)
        }

        // Low-energy warning beep (with hysteresis so it never spams)
        if (energy < 25f && !lowEnergyWarned) {
            lowEnergyWarned = true
            audioEngine.playSfx(SfxType.LOW_ENERGY_BEEP)
        } else if (energy > 36f) {
            lowEnergyWarned = false
        }

        // Escalating proximity siren burst, radar warning pings, accelerated footsteps, and phone alerts
        proximitySirenCooldown = (proximitySirenCooldown - dt).coerceAtLeast(0f)
        proximityRadarCooldown = (proximityRadarCooldown - dt).coerceAtLeast(0f)
        chaserFootstepCooldown = (chaserFootstepCooldown - dt).coerceAtLeast(0f)
        deviceRingAlertCooldown = (deviceRingAlertCooldown - dt).coerceAtLeast(0f)
        criticalDeviceAlarmCooldown = (criticalDeviceAlarmCooldown - dt).coerceAtLeast(0f)

        val inCriticalProximity = caroDistance < 26f && !isStealthActive
        if (inCriticalProximity && !wasInCriticalProximity) {
            wasInCriticalProximity = true
            proximitySirenCooldown = 4.2f
            audioEngine.playSfx(SfxType.PROXIMITY_SIREN_BURST, pitchScale = chaserPitchScale(chaser), pan = chaserPan)
            audioEngine.playSfx(SfxType.CHASER_HEARTBEAT_THUMP, pitchScale = 1.08f)
        } else if (caroDistance > 33f || isStealthActive) {
            wasInCriticalProximity = false
        } else if (caroDistance < 24f && !isStealthActive && proximitySirenCooldown <= 0f) {
            proximitySirenCooldown = 4.2f
            audioEngine.playSfx(
                SfxType.PROXIMITY_SIREN_BURST,
                pitchScale = chaserPitchScale(chaser) * (1.0f + rawProximityTension * 0.14f),
                pan = chaserPan
            )
        }

        // Proximity radar sensor ping that speeds up and rises in pitch as chaser nears
        if (caroDistance < 42f && !isStealthActive && proximityRadarCooldown <= 0f) {
            val closeness = ((42f - caroDistance) / 34f).coerceIn(0f, 1f)
            proximityRadarCooldown = (1.30f - closeness * 0.96f).coerceIn(0.34f, 1.30f)
            audioEngine.playSfx(
                SfxType.PROXIMITY_RADAR_PING,
                pitchScale = 0.96f + closeness * 0.52f,
                pan = chaserPan
            )
        }

        // Accelerated pounding footsteps with alternating stereo stride as chaser closes in
        if (caroDistance < 38f && !isStealthActive && chaserFootstepCooldown <= 0f) {
            val closeness = ((38f - caroDistance) / 30f).coerceIn(0f, 1f)
            chaserFootstepCooldown = (0.62f - closeness * 0.41f).coerceIn(0.21f, 0.62f)
            footstepSideToggle = !footstepSideToggle
            val stridePan = (chaserPan + if (footstepSideToggle) -0.22f else 0.22f).coerceIn(-0.95f, 0.95f)
            val footSfx = if (caroDistance < 24f) SfxType.CHASER_FOOTSTEPS_FAST else SfxType.CHASER_FOOTSTEPS_CLOSE
            audioEngine.playSfx(
                footSfx,
                pitchScale = chaserPitchScale(chaser) * (0.98f + closeness * 0.24f),
                pan = stridePan
            )
        }

        // Smartphone vibrate/ring device alert when chaser gets close
        if (caroDistance < 32f && !isStealthActive && deviceRingAlertCooldown <= 0f) {
            deviceRingAlertCooldown = 4.8f
            audioEngine.playSfx(SfxType.DEVICE_RING_VIBRATE, pitchScale = chaserPitchScale(chaser), pan = chaserPan * 0.35f)
        }

        // Critical smartwatch/phone danger alarm when capture is imminent
        if (caroDistance < 16f && !isStealthActive && criticalDeviceAlarmCooldown <= 0f) {
            criticalDeviceAlarmCooldown = 2.2f
            audioEngine.playSfx(SfxType.DEVICE_ALARM_CRITICAL, pitchScale = 1.12f, pan = chaserPan * 0.3f)
        }

        // Periodic funny mid-chase chaser banter so chases feel lively and comedic
        chaserBanterTimer -= dt
        if (chaserBanterTimer <= 0f) {
            chaserBanterTimer = 9.5f + Random.nextFloat() * 3.5f
            if (state.activeVoiceBubble == null) {
                speakChaserReaction(chaser, VoiceReactionEvent.CHASER_FUNNY_BANTER)
            }
        }

        // Continuous particle trails while inside a Wi-Fi zone, blazing Turbo, riding a Vehicle, or sliding
        particleTrailAccumulator += dt
        if (particleTrailAccumulator >= 0.085f) {
            particleTrailAccumulator = 0f
            if (inWifi) {
                newParticles += ParticleEmitter.emitWifiZoneTrail(newVisualLane, playerY)
            }
            if (speedBoostSec > 0f || isCoffeeActive) {
                newParticles += ParticleEmitter.emitSpeedBoostTrail(newVisualLane, playerY, isCoffee = isCoffeeActive)
            }
            if (activeRidingVehicle != null) {
                when (activeRidingVehicle) {
                    EscapeVehicleType.ELECTRIC_SCOOTER ->
                        newParticles += ParticleEmitter.emitWifiZoneTrail(newVisualLane, playerY + 0.02f)
                    EscapeVehicleType.BICYCLE ->
                        newParticles += ParticleEmitter.emitSlideSparks(newVisualLane, playerY + 0.02f)
                    EscapeVehicleType.COMPACT_CAR ->
                        newParticles += ParticleEmitter.emitSpeedBoostTrail(newVisualLane, playerY + 0.03f, isCoffee = false)
                }
            }
            if (nextSlideSec > 0f && nextJumpHeight <= 0.04f) {
                newParticles += ParticleEmitter.emitSlideSparks(newVisualLane, playerY)
            }
        }

        // Clutch Shield Save if chaser reaches 0m while shield is active!
        if (caroDistance <= 0.5f && shieldSec > 0f) {
            shieldSec = 0f
            caroDistance = 46f
            nextChaserFrustrated = 1.5f
            nextPlayerCelebrate = 0.90f
            audioEngine.playSfx(SfxType.SHIELD_BREAK)
            audioEngine.playSfx(SfxType.CHASER_GRUMBLE, pitchScale = chaserPitchScale(chaser))
            speakChaserReaction(chaser, VoiceReactionEvent.CHASER_FRUSTRATED_BY_TRICK)
            newParticles += ParticleEmitter.emitShieldImpact(newVisualLane, playerY + 0.06f, isClutchCaroBlock = true)
            newToasts += FloatingToast(
                id = nextToastId++,
                text = "🛡️ ¡Escudo frenó a ${chaser.shortName}!",
                lane = state.playerLane,
                y = playerY - 0.10f,
                color = WifiCyan
            )
        }

        var nextLevel = state.level
        var nextLevelName = theme.name
        var nextBanner = if (bannerTimer > 0f) state.levelBannerText else null
        var nextHomeVisits = state.homeVisitsAvailable

        if (score >= theme.targetScoreForNext) {
            nextLevel += 1
            val newTheme = LevelCatalog.forLevel(nextLevel)
            nextLevelName = newTheme.name
            nextBanner = "¡Nivel $nextLevel: ${newTheme.name}! (+15🪙)"
            bannerTimer = 2.8f
            nextHomeVisits = (nextHomeVisits + 1).coerceAtMost(3)
            caroDistance = (caroDistance + 14f).coerceAtMost(95f)
            runCoins += 15
            audioEngine.playSfx(SfxType.LEVEL_UP)
            speakReaction(runner, VoiceReactionEvent.LEVEL_UP, forceImmediate = true)
        }

        // Dynamic Weather Cycle & Atmospheric Lightning Simulation
        val nextWeatherTime = (state.weatherTimeSec + dt) % 1000f
        var nextWeather = state.weatherPreference.forcedWeather ?: state.activeWeather
        if (state.weatherPreference == WeatherPreference.DYNAMIC) {
            weatherShiftTimer -= dt
            if (weatherShiftTimer <= 0f) {
                weatherShiftTimer = 17f + Random.nextFloat() * 6f
                val order = WeatherCondition.dynamicCycleOrder
                val nextIdx = (order.indexOf(nextWeather) + 1) % order.size
                nextWeather = order[nextIdx]
                audioEngine.playSfx(SfxType.WEATHER_SHIFT)
                newToasts += FloatingToast(
                    id = nextToastId++,
                    text = nextWeather.toastMessage,
                    lane = state.playerLane,
                    y = 0.50f,
                    color = nextWeather.accentColor
                )
            }
        }
        var nextLightning = (state.lightningFlash - dt * 2.5f).coerceAtLeast(0f)
        if (nextWeather.hasLightning) {
            lightningCooldown -= dt
            if (lightningCooldown <= 0f) {
                lightningCooldown = if (nextWeather == WeatherCondition.NIGHT_STORM) {
                    4.2f + Random.nextFloat() * 4.5f
                } else {
                    7.5f + Random.nextFloat() * 6.0f
                }
                nextLightning = 1f
                audioEngine.playSfx(SfxType.THUNDER, pitchScale = 0.90f + Random.nextFloat() * 0.25f)
            }
        } else {
            nextLightning = 0f
        }
        audioEngine.setRainAmbience(nextWeather.rainIntensity)

        // Update live challenge counters & notify immediately when any mission/achievement completes
        val scoreGain = (score - state.score).coerceAtLeast(0)
        unflushedScore += scoreGain
        if (nextLevel > runMaxLevel) runMaxLevel = nextLevel
        if (score > runPeakScore) runPeakScore = score
        checkNewChallengeCompletions(newToasts, state.playerLane)

        audioEngine.updateMusicState(
            newMood = if (nextBossState.isActiveOrIntro) MusicMood.BOSS_BATTLE else MusicMood.CITY_CHASE,
            level = nextLevel,
            isCaroClose = caroDraining
        )

        if (triggerHomePortal) {
            audioEngine.playSfx(SfxType.HOME_ENTER)
            _uiState.update { current ->
                current.copy(
                    phase = GamePhase.HOME_RECHARGE,
                    score = score,
                    phonesCollected = phones,
                    wifiZonesUsed = wifiZonesUsed,
                    runCoinsEarned = runCoins,
                    level = nextLevel,
                    levelName = nextLevelName,
                    levelBannerText = nextBanner,
                    energy = energy,
                    caroDistance = caroDistance,
                    playerVisualLane = newVisualLane,
                    caroVisualLane = newCaroVisualLane,
                    combo = combo,
                    entities = movedEntities,
                    toasts = newToasts,
                    homeVisitsAvailable = nextHomeVisits,
                    homeRechargeMode = HomeRechargeMode.NONE,
                    homeCaroSuspicion = 0f,
                    homeEnergyGained = 0f,
                    homeBustedByCaro = false,
                    activeVehicleState = ActiveVehicleRuntimeState(),
                    vehicleCooldowns = nextVehicleCooldowns
                )
            }
            syncMusicMood()
            speakReaction(runner, VoiceReactionEvent.HOME_RECHARGE_ENTER, forceImmediate = true)
            return
        }

        val caught = (caroDistance <= 0.5f || energy <= 0.5f) && nextInvuln <= 0f
        if (caught) {
            val remainingLives = state.lives - 1
            if (remainingLives <= 0) {
                audioEngine.playSfx(SfxType.GAME_OVER)
                val isNewRecord = score > state.bestScore
                flushRunProgressToDisk(
                    runScore = score,
                    runLevel = nextLevel,
                    runPhones = phones,
                    coinsToBank = runCoins
                )
                val updatedDaily = buildDailyMissionUiList()
                val updatedAch = buildAchievementUiList()
                _uiState.update { current ->
                    current.copy(
                        phase = GamePhase.GAME_OVER,
                        score = score,
                        phonesCollected = phones,
                        wifiZonesUsed = wifiZonesUsed,
                        runCoinsEarned = runCoins,
                        coins = current.coins + runCoins,
                        level = nextLevel,
                        levelName = nextLevelName,
                        lives = 0,
                        energy = 0f,
                        caroDistance = 0f,
                        caroDrainingEnergy = true,
                        isNewRecord = isNewRecord,
                        bestScore = maxOf(current.bestScore, score),
                        bestLevel = maxOf(current.bestLevel, nextLevel),
                        bestPhones = maxOf(current.bestPhones, phones),
                        dailyMissions = updatedDaily,
                        achievements = updatedAch
                    )
                }
                speakChaserReaction(chaser, VoiceReactionEvent.GAME_OVER, forceImmediate = true)
            } else {
                audioEngine.playSfx(SfxType.CAUGHT_BY_CARO)
                val chore = chaser.groundedActivities.random()
                _uiState.update { current ->
                    current.copy(
                        phase = GamePhase.GROUNDED_CHORE,
                        score = score,
                        phonesCollected = phones,
                        wifiZonesUsed = wifiZonesUsed,
                        runCoinsEarned = runCoins,
                        level = nextLevel,
                        levelName = nextLevelName,
                        lives = remainingLives,
                        energy = energy.coerceAtLeast(0f),
                        caroDistance = 0f,
                        caroDrainingEnergy = false,
                        currentChore = chore,
                        choreTapsDone = 0,
                        choreCompleted = false,
                        entities = movedEntities,
                        toasts = emptyList()
                    )
                }
                speakChaserReaction(chaser, VoiceReactionEvent.CAUGHT_BY_CARO, forceImmediate = true)
            }
            syncMusicMood()
            return
        }

        _uiState.update { current ->
            current.copy(
                phase = if (enterQuestionPause) GamePhase.PAUSED_FOR_QUESTION else current.phase,
                score = score,
                phonesCollected = phones,
                wifiZonesUsed = wifiZonesUsed,
                runCoinsEarned = runCoins,
                level = nextLevel,
                levelName = nextLevelName,
                levelBannerText = nextBanner,
                energy = energy,
                caroDistance = caroDistance,
                caroLane = nextCaroLane,
                caroVisualLane = newCaroVisualLane,
                caroQuote = nextCaroQuote,
                chaserEntranceProgress = nextChaserEntrance,
                chaserFrustratedSec = nextChaserFrustrated,
                chaserSurgeSec = nextChaserSurge,
                playerHitReactionSec = nextPlayerHit,
                playerCelebrateSec = nextPlayerCelebrate,
                playerDodgeSec = nextPlayerDodge,
                playerVisualLane = newVisualLane,
                playerLaneTilt = newLaneTilt,
                playerJumpHeight = nextJumpHeight,
                playerJumpVelocity = nextJumpVelocity,
                playerSlideSec = nextSlideSec,
                gestureHintSec = nextGestureHintSec,
                runAnimPhase = nextRunPhase,
                combo = combo,
                inWifiZone = inWifi,
                inDeadZone = inDead,
                caroDrainingEnergy = caroDraining,
                invulnerableSec = nextInvuln,
                speedBoostSec = speedBoostSec,
                shieldSec = shieldSec,
                activeAbility = nextActiveAbility,
                activeAbilityRemainingSec = nextActiveAbilitySec,
                abilityCooldowns = nextCooldowns,
                scrollOffset = nextScroll,
                entities = movedEntities,
                toasts = newToasts,
                particles = if (newParticles.size > 96) newParticles.takeLast(96) else newParticles,
                homeVisitsAvailable = nextHomeVisits,
                activeWeather = nextWeather,
                weatherTimeSec = nextWeatherTime,
                lightningFlash = nextLightning,
                stageDodgesDone = nextStageDodges,
                activeChaserAbility = nextChaserAbility,
                chaserAbilityRemainingSec = nextChaserAbilitySec,
                runnerAbilityBlockedSec = nextRunnerAbilityBlockedSec,
                caroNotifications = nextCaroNotifications.takeLast(2),
                caroMistakeStreak = nextCaroMistakeStreak,
                activeQuickChallenge = nextQuickChallenge,
                bossState = nextBossState,
                activeVehicleState = nextVehicleState,
                vehicleCooldowns = nextVehicleCooldowns
            )
        }

        if (enterQuestionPause) {
            syncMusicMood()
            return
        }

        val postTickState = _uiState.value
        if (postTickState.bossState.phase == BossBattlePhase.ACTIVE && postTickState.bossState.resistanceCurrent <= 0) {
            finishCampaignStageVictory(postTickState)
        } else {
            checkStandardCampaignStageCompletion(postTickState)
        }
    }

    private fun spawnWave(
        entities: MutableList<RoadEntity>,
        level: Int,
        currentEnergy: Float,
        caroDistance: Float,
        activeRunner: FamilyCharacter,
        activeChaser: ChaserType,
        densityMultiplier: Float = 1f,
        difficultyConfig: DifficultyConfig = GameDifficulty.NORMAL.config
    ) {
        val occupiedTopLanes = entities.filter { it.y < 0.24f }.map { it.lane }.toSet()
        val freeLanes = (0..2).filter { it !in occupiedTopLanes }.shuffled()
        if (freeLanes.isEmpty()) return

        val primaryLane = freeLanes.first()
        val roll = Random.nextFloat()

        val obstacleChance = ((0.19f + (level - 1) * 0.042f) * densityMultiplier).coerceAtMost(0.46f)
        val homePortalChance = if (currentEnergy < 58f) 0.10f else 0.04f
        // Power-ups spawn slightly more often when the chaser is pressing close!
        val powerUpBoost = if (caroDistance < 48f) 0.05f else 0f
        val speedBoostChance = 0.065f + powerUpBoost
        val shieldChance = 0.065f + powerUpBoost
        val hydrationChance = if (activeChaser == ChaserType.LA_NUTRIOLOGA) 0.105f else 0f

        var cursor = homePortalChance
        val primaryEntity = when {
            roll < cursor -> RoadEntity(
                id = nextEntityId++,
                type = EntityType.HOME_PORTAL,
                lane = primaryLane,
                y = 0.02f,
                height = 0.11f,
                label = "Casa: Cama/TV"
            )
            roll < (cursor + speedBoostChance).also { cursor = it } -> RoadEntity(
                id = nextEntityId++,
                type = EntityType.SPEED_BOOST,
                lane = primaryLane,
                y = 0.02f,
                height = 0.09f,
                label = "Turbo"
            )
            roll < (cursor + shieldChance).also { cursor = it } -> RoadEntity(
                id = nextEntityId++,
                type = EntityType.SHIELD_ITEM,
                lane = primaryLane,
                y = 0.02f,
                height = 0.09f,
                label = "Escudo"
            )
            hydrationChance > 0f && roll < (cursor + hydrationChance).also { cursor = it } -> {
                val isApple = Random.nextFloat() < 0.38f
                RoadEntity(
                    id = nextEntityId++,
                    type = EntityType.HYDRATION_PICKUP,
                    lane = primaryLane,
                    y = 0.02f,
                    height = 0.09f,
                    label = if (isApple) "Fruta Fresca" else "Hidratación",
                    obstacleTheme = ObstacleTheme.NUTRITION_FITNESS,
                    obstacleEmoji = if (isApple) "🍏" else "💧"
                )
            }
            roll < (cursor + 0.20f).also { cursor = it } -> RoadEntity(
                id = nextEntityId++,
                type = EntityType.WIFI_ZONE,
                lane = primaryLane,
                y = 0.0f,
                height = (0.27f - (level - 1) * 0.015f).coerceAtLeast(0.18f),
                label = if (level >= 3) "Fibra 5G" else "Zona WiFi"
            )
            roll < (cursor + obstacleChance).also { cursor = it } -> {
                val isHigh = Random.nextFloat() < 0.45f
                val spec = if (isHigh) activeChaser.highObstacles.random() else activeChaser.lowObstacles.random()
                RoadEntity(
                    id = nextEntityId++,
                    type = EntityType.CHORE_OBSTACLE,
                    lane = primaryLane,
                    y = 0.02f,
                    height = 0.09f,
                    label = spec.label,
                    isHighObstacle = spec.isHighObstacle,
                    obstacleTheme = spec.theme,
                    obstacleEmoji = spec.emoji,
                    chaserSurgeMeters = spec.chaserSurgeMeters
                )
            }
            roll < (cursor + 0.05f).also { cursor = it } -> RoadEntity(
                id = nextEntityId++,
                type = EntityType.DEAD_ZONE,
                lane = primaryLane,
                y = 0.0f,
                height = 0.19f,
                label = "Sin Señal"
            )
            roll < (cursor + 0.05f).also { cursor = it } -> {
                val allies = FamilyCharacter.playableRunners.filter { it != activeRunner }
                RoadEntity(
                    id = nextEntityId++,
                    type = EntityType.ALLY_BOOST,
                    lane = primaryLane,
                    y = 0.02f,
                    height = 0.09f,
                    label = "PowerBank",
                    allyCharacter = allies.random()
                )
            }
            roll < (cursor + 0.09f).also { cursor = it } -> RoadEntity(
                id = nextEntityId++,
                type = EntityType.GOLDEN_PHONE,
                lane = primaryLane,
                y = 0.02f,
                height = 0.08f,
                label = "Celu 5G"
            )
            else -> RoadEntity(
                id = nextEntityId++,
                type = EntityType.PHONE,
                lane = primaryLane,
                y = 0.02f,
                height = 0.08f,
                label = "Celular"
            )
        }
        entities.add(primaryEntity)

        if (freeLanes.size >= 2 && Random.nextFloat() < (0.36f + level * 0.05f)) {
            val secondLane = freeLanes[1]
            val existingObstaclesNearTop = entities.count { it.y < 0.25f && it.type == EntityType.CHORE_OBSTACLE }
            val dualObstacleProb = (0.45f * difficultyConfig.dualObstacleChanceMultiplier).coerceIn(0.12f, 0.72f)
            val secondaryType = if (existingObstaclesNearTop == 0 && primaryEntity.type != EntityType.CHORE_OBSTACLE && Random.nextFloat() < dualObstacleProb) {
                EntityType.CHORE_OBSTACLE
            } else {
                EntityType.PHONE
            }
            if (secondaryType == EntityType.CHORE_OBSTACLE) {
                val isHigh = Random.nextFloat() < 0.45f
                val spec = if (isHigh) activeChaser.highObstacles.random() else activeChaser.lowObstacles.random()
                entities.add(
                    RoadEntity(
                        id = nextEntityId++,
                        type = EntityType.CHORE_OBSTACLE,
                        lane = secondLane,
                        y = 0.02f,
                        height = 0.085f,
                        label = spec.label,
                        isHighObstacle = spec.isHighObstacle,
                        obstacleTheme = spec.theme,
                        obstacleEmoji = spec.emoji,
                        chaserSurgeMeters = spec.chaserSurgeMeters
                    )
                )
            } else {
                entities.add(
                    RoadEntity(
                        id = nextEntityId++,
                        type = EntityType.PHONE,
                        lane = secondLane,
                        y = 0.02f,
                        height = 0.085f,
                        label = "Celular"
                    )
                )
            }
        }
    }

    internal fun setChaserDistanceForTest(distance: Float, chaserVisualLane: Float = 1f) {
        _uiState.update {
            it.copy(
                caroDistance = distance.coerceIn(0f, 100f),
                caroVisualLane = chaserVisualLane.coerceIn(0f, 2f),
                invulnerableSec = 0f
            )
        }
    }

    internal fun getProximityTensionForTest(): Float = audioEngine.getProximityTensionSnapshot()
}
