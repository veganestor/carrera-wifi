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
                _uiState.update { state ->
                    val nextActiveWeather = records.weatherPreference.forcedWeather ?: state.activeWeather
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
                        voicesEnabled = records.voicesEnabled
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
        coinsToBank: Int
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
                deltaScore = dScore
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

    fun selectRunner(character: FamilyCharacter) {
        if (!character.isPlayableRunner) return
        audioEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { it.copy(selectedRunner = character) }
        speakReaction(character, VoiceReactionEvent.RUNNER_SELECTED, forceImmediate = true)
    }

    fun switchRunnerMidRun(character: FamilyCharacter) {
        if (!character.isPlayableRunner) return
        val current = _uiState.value
        if (current.phase != GamePhase.RUNNING || current.selectedRunner == character) return
        audioEngine.playSfx(SfxType.RUNNER_SWITCH)
        val updatedCooldowns = current.abilityCooldowns.toMutableMap()
        if (current.activeAbility != null && current.activeAbilityRemainingSec > 0f) {
            updatedCooldowns[current.activeAbility.owner] = current.activeAbility.cooldownSec
        }
        _uiState.update { state ->
            state.copy(
                selectedRunner = character,
                activeAbility = null,
                activeAbilityRemainingSec = 0f,
                abilityCooldowns = updatedCooldowns,
                toasts = state.toasts + FloatingToast(
                    id = nextToastId++,
                    text = "¡Relevo: ${character.displayName}!",
                    lane = state.playerLane,
                    y = 0.70f,
                    color = character.accentColor
                )
            )
        }
        speakReaction(character, VoiceReactionEvent.RELAY_SWITCH, forceImmediate = true)
    }

    fun activateCharacterAbility() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING || !state.isSelectedAbilityReady) return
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
            GamePhase.RUNNING -> MusicMood.CITY_CHASE
            GamePhase.GROUNDED_CHORE -> MusicMood.GROUNDED_CHORE
            GamePhase.GAME_OVER -> MusicMood.GAME_OVER
            GamePhase.LOBBY, GamePhase.SHOP, GamePhase.MISSIONS, GamePhase.HOME_RECHARGE, GamePhase.PAUSED -> MusicMood.LOBBY_HOME
        }
        audioEngine.updateMusicState(
            newMood = mood,
            level = state.level,
            isCaroClose = state.phase == GamePhase.RUNNING && state.caroDistance < 42f
        )
        val rainLevel = if (state.phase == GamePhase.RUNNING) state.activeWeather.rainIntensity else 0f
        audioEngine.setRainAmbience(rainLevel)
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

    fun startGame() {
        spawnAccumulator = 0.25f
        quoteTimer = 0f
        wifiSoundCooldown = 0f
        caroVoiceTauntCooldown = 4.2f
        bannerTimer = 2.2f
        distanceScoreAccumulator = 0f
        weatherShiftTimer = 17f
        lightningCooldown = 4.8f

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

        audioEngine.playSfx(SfxType.RUNNER_SWITCH)

        val runner = _uiState.value.selectedRunner
        val weatherPref = _uiState.value.weatherPreference
        val initialWeather = weatherPref.forcedWeather ?: WeatherCondition.SUNNY_DAY
        val level1 = LevelCatalog.forLevel(1)

        _uiState.update { state ->
            state.copy(
                phase = GamePhase.RUNNING,
                selectedRunner = runner,
                score = 0,
                phonesCollected = 0,
                wifiZonesUsed = 0,
                level = 1,
                levelName = level1.name,
                levelBannerText = "¡Nivel 1: ${level1.name}!",
                lives = 3,
                energy = 100f,
                caroDistance = 74f,
                caroLane = 1,
                caroVisualLane = 1f,
                caroQuote = LevelCatalog.caroChasingQuotes.first(),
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
                invulnerableSec = 1.2f,
                speedBoostSec = 0f,
                shieldSec = 0f,
                activeAbility = null,
                activeAbilityRemainingSec = 0f,
                abilityCooldowns = FamilyCharacter.playableRunners.associateWith { 0f },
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
        speakReaction(runner, VoiceReactionEvent.RUN_START, forceImmediate = true)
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
            audioEngine.playSfx(SfxType.LANE_SWIPE, pitchScale = 0.94f)
            _uiState.update { it.copy(playerLane = nextLane) }
        }
    }

    fun moveRight() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        val nextLane = (state.playerLane + 1).coerceIn(0, 2)
        if (nextLane != state.playerLane) {
            audioEngine.playSfx(SfxType.LANE_SWIPE, pitchScale = 1.08f)
            _uiState.update { it.copy(playerLane = nextLane) }
        }
    }

    fun moveToLane(lane: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING) return
        val target = lane.coerceIn(0, 2)
        if (target != state.playerLane) {
            val pitch = if (target > state.playerLane) 1.08f else 0.94f
            audioEngine.playSfx(SfxType.LANE_SWIPE, pitchScale = pitch)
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
        if (current.phase == GamePhase.PAUSED) {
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
                recentlyUnlockedOutfitBanner = null
            )
        }
        syncMusicMood()
    }

    fun enterHomeShelterFromButton() {
        val state = _uiState.value
        if (state.phase != GamePhase.RUNNING || state.homeVisitsAvailable <= 0) return
        audioEngine.playSfx(SfxType.HOME_ENTER)
        _uiState.update {
            it.copy(
                phase = GamePhase.HOME_RECHARGE,
                homeVisitsAvailable = (it.homeVisitsAvailable - 1).coerceAtLeast(0),
                homeRechargeMode = HomeRechargeMode.NONE,
                homeCaroSuspicion = 0f,
                homeEnergyGained = 0f,
                homeBustedByCaro = false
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
            text = if (state.homeBustedByCaro) "¡A correr que viene Caro!" else "¡Recargado en Casa! ⚡",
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
                    GamePhase.HOME_RECHARGE -> tickHomeRecharge(dt)
                    else -> {
                        loopJob = null
                        break
                    }
                }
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
            speakReaction(FamilyCharacter.CARO, VoiceReactionEvent.HOME_BUSTED_BY_CARO, forceImmediate = true)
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

        val laneDiff = state.playerLane - state.playerVisualLane
        val laneLerp = 1f - exp(-15.5f * dt)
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

        val nextInvuln = (state.invulnerableSec - dt).coerceAtLeast(0f)
        var speedBoostSec = (state.speedBoostSec - dt).coerceAtLeast(0f)
        var shieldSec = (state.shieldSec - dt).coerceAtLeast(0f)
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

        val isStealthActive = nextActiveAbility == CharacterAbility.STEALTH_MODE
        val isMagnetActive = nextActiveAbility == CharacterAbility.WIFI_MAGNET
        val isCoffeeActive = nextActiveAbility == CharacterAbility.COFFEE_BOOST

        quoteTimer += dt
        var nextCaroQuote = state.caroQuote
        var nextCaroLane = state.caroLane
        if (quoteTimer > 3.2f) {
            quoteTimer = 0f
            nextCaroQuote = if (isStealthActive) "¿Dónde se metió Giuly?!" else LevelCatalog.caroChasingQuotes.random()
        }
        if (!isStealthActive && Random.nextFloat() < dt * (0.95f + state.level * 0.25f)) {
            nextCaroLane = state.playerLane
        }

        val wifiSpeedBoost = if (state.inWifiZone) 1.14f else 1f
        val turboSpeedBoost = if (speedBoostSec > 0f) 1.36f else 1f
        val coffeeSpeedBoost = if (isCoffeeActive) 1.34f else 1f
        val effectiveSpeed = theme.roadSpeed * wifiSpeedBoost * turboSpeedBoost * coffeeSpeedBoost
        val nextScroll = (state.scrollOffset + effectiveSpeed * dt * 2.2f) % 1f
        val strideRate = 10.5f + effectiveSpeed * 9.5f + if (speedBoostSec > 0f || isCoffeeActive) 4.2f else 0f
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
                updated.type == EntityType.SHIELD_ITEM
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
                        val pts = ((15 + minOf(combo, 10) * 2) * runner.phoneScoreMultiplier).toInt()
                        score += pts
                        runCoins += 3
                        energy = (energy + 6.5f).coerceAtMost(100f)
                        caroDistance = (caroDistance + 3.5f).coerceAtMost(100f)
                        val comboPitch = 1f + minOf(combo, 8) * 0.055f
                        audioEngine.playSfx(SfxType.PHONE_PICKUP, pitchScale = comboPitch)
                        newParticles += ParticleEmitter.emitPhonePickup(updated.lane.toFloat(), playerY, isGolden = false)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "+$pts 📱 +3🪙",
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
                        val pts = (40 * runner.phoneScoreMultiplier).toInt()
                        score += pts
                        runCoins += 10
                        energy = (energy + 14f).coerceAtMost(100f)
                        caroDistance = (caroDistance + 7f).coerceAtMost(100f)
                        audioEngine.playSfx(SfxType.GOLDEN_PHONE)
                        speakReaction(runner, VoiceReactionEvent.GOLDEN_PHONE_OR_COMBO)
                        newParticles += ParticleEmitter.emitPhonePickup(updated.lane.toFloat(), playerY, isGolden = true)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "+$pts ✨ +10🪙",
                            lane = updated.lane,
                            y = playerY - 0.08f,
                            color = MangoGold
                        )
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
                        audioEngine.playSfx(SfxType.SHIELD_PICKUP)
                        speakReaction(runner, VoiceReactionEvent.POWERUP_SHIELD)
                        newParticles += ParticleEmitter.emitShieldPickup(newVisualLane, playerY)
                        newToasts += FloatingToast(
                            id = nextToastId++,
                            text = "🛡️ ¡ESCUDO ANTI-CARO!",
                            lane = updated.lane,
                            y = playerY - 0.09f,
                            color = WifiCyan
                        )
                    }

                    EntityType.CHORE_OBSTACLE -> if (!updated.collected && nextInvuln <= 0f) {
                        updated = updated.copy(collected = true)
                        if (!updated.isHighObstacle && nextJumpHeight > 0.15f) {
                            // Stylish jump cleanly clears low ground barriers!
                            score += 15
                            caroDistance = (caroDistance + 3f).coerceAtMost(100f)
                            audioEngine.playSfx(SfxType.PHONE_PICKUP, pitchScale = 1.28f)
                            newParticles += ParticleEmitter.emitJumpTakeoff(newVisualLane, playerY)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "⬆️ ¡Salto Pro! +15",
                                lane = updated.lane,
                                y = playerY - 0.10f,
                                color = EnergyHigh
                            )
                        } else if (updated.isHighObstacle && nextSlideSec > 0f) {
                            // Stylish parkour slide slips cleanly underneath overhead barriers!
                            score += 15
                            caroDistance = (caroDistance + 3f).coerceAtMost(100f)
                            audioEngine.playSfx(SfxType.LANE_SWIPE, pitchScale = 1.32f)
                            newParticles += ParticleEmitter.emitSlideSparks(newVisualLane, playerY)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "⬇️ ¡Desliz Pro! +15",
                                lane = updated.lane,
                                y = playerY - 0.08f,
                                color = WifiCyan
                            )
                        } else if (isStealthActive) {
                            // Giuly phases invisibly right past obstacles!
                            score += 10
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
                            val damage = 15f * runner.caroResistanceMultiplier
                            energy = (energy - damage).coerceAtLeast(0f)
                            caroDistance = (caroDistance - 17f).coerceAtLeast(0f)
                            audioEngine.playSfx(SfxType.OBSTACLE_HIT)
                            speakReaction(runner, VoiceReactionEvent.OBSTACLE_HIT)
                            newToasts += FloatingToast(
                                id = nextToastId++,
                                text = "¡${updated.label}! -${damage.toInt()}⚡",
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

        spawnAccumulator -= dt
        if (spawnAccumulator <= 0f) {
            spawnAccumulator = theme.spawnIntervalSec * Random.nextFloat().let { 0.82f + it * 0.36f }
            spawnWave(movedEntities, state.level, energy, caroDistance, runner)
        }

        val scoreRateBoost = when {
            speedBoostSec > 0f -> 1.6f
            isCoffeeActive -> 1.5f
            else -> 1f
        }
        distanceScoreAccumulator += dt * (4.5f + state.level * 1.4f) * scoreRateBoost
        if (distanceScoreAccumulator >= 1f) {
            val add = distanceScoreAccumulator.toInt()
            score += add
            distanceScoreAccumulator -= add
        }

        val passiveDrain = (2.8f + state.level * 0.45f) * dt
        val caroClosingRate = (3.6f * theme.caroBasePressure + if (energy < 30f) 3.5f else 0f) * dt
        if (isMagnetActive) {
            energy = (energy + 8f * dt).coerceAtMost(100f)
        }
        if (isCoffeeActive) {
            caroDistance = (caroDistance + 14.0f * dt).coerceAtMost(100f)
        } else if (isStealthActive) {
            caroDistance = (caroDistance + 11.0f * dt).coerceAtMost(100f)
        } else if (speedBoostSec > 0f) {
            // Speed boost rapidly opens distance from Caro!
            caroDistance = (caroDistance + 12.5f * dt).coerceAtMost(100f)
        } else if (!inWifi) {
            if (!isMagnetActive) {
                energy = (energy - passiveDrain).coerceAtLeast(0f)
            }
            caroDistance = (caroDistance - caroClosingRate).coerceAtLeast(0f)
        }

        val caroDraining = caroDistance < 44f && shieldSec <= 0f && speedBoostSec <= 0f && !isStealthActive && !isCoffeeActive
        if (caroDraining && nextInvuln <= 0f) {
            val proximityFactor = ((44f - caroDistance) / 44f).coerceIn(0.15f, 1f)
            val momDrain = (11.5f * proximityFactor * runner.caroResistanceMultiplier) * dt
            energy = (energy - momDrain).coerceAtLeast(0f)
            if (caroVoiceTauntCooldown <= 0f) {
                caroVoiceTauntCooldown = 6.5f
                speakReaction(FamilyCharacter.CARO, VoiceReactionEvent.CARO_CLOSE_TAUNT)
            }
        }

        // Continuous particle trails while inside a Wi-Fi zone, blazing Turbo, or crouch-sliding
        particleTrailAccumulator += dt
        if (particleTrailAccumulator >= 0.085f) {
            particleTrailAccumulator = 0f
            if (inWifi) {
                newParticles += ParticleEmitter.emitWifiZoneTrail(newVisualLane, playerY)
            }
            if (speedBoostSec > 0f || isCoffeeActive) {
                newParticles += ParticleEmitter.emitSpeedBoostTrail(newVisualLane, playerY, isCoffee = isCoffeeActive)
            }
            if (nextSlideSec > 0f && nextJumpHeight <= 0.04f) {
                newParticles += ParticleEmitter.emitSlideSparks(newVisualLane, playerY)
            }
        }

        // Clutch Shield Save if Caro reaches 0m while shield is active!
        if (caroDistance <= 0.5f && shieldSec > 0f) {
            shieldSec = 0f
            caroDistance = 46f
            audioEngine.playSfx(SfxType.SHIELD_BREAK)
            speakReaction(runner, VoiceReactionEvent.POWERUP_SHIELD)
            newParticles += ParticleEmitter.emitShieldImpact(newVisualLane, playerY + 0.06f, isClutchCaroBlock = true)
            newToasts += FloatingToast(
                id = nextToastId++,
                text = "🛡️ ¡Escudo frenó a Caro!",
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
            newMood = MusicMood.CITY_CHASE,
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
                    homeBustedByCaro = false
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
                speakReaction(FamilyCharacter.CARO, VoiceReactionEvent.GAME_OVER, forceImmediate = true)
            } else {
                audioEngine.playSfx(SfxType.CAUGHT_BY_CARO)
                val chore = LevelCatalog.chores.random()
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
                speakReaction(FamilyCharacter.CARO, VoiceReactionEvent.CAUGHT_BY_CARO, forceImmediate = true)
            }
            syncMusicMood()
            return
        }

        _uiState.update { current ->
            current.copy(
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
                lightningFlash = nextLightning
            )
        }
    }

    private fun spawnWave(
        entities: MutableList<RoadEntity>,
        level: Int,
        currentEnergy: Float,
        caroDistance: Float,
        activeRunner: FamilyCharacter
    ) {
        val occupiedTopLanes = entities.filter { it.y < 0.24f }.map { it.lane }.toSet()
        val freeLanes = (0..2).filter { it !in occupiedTopLanes }.shuffled()
        if (freeLanes.isEmpty()) return

        val primaryLane = freeLanes.first()
        val roll = Random.nextFloat()

        val obstacleChance = (0.19f + (level - 1) * 0.042f).coerceAtMost(0.38f)
        val homePortalChance = if (currentEnergy < 58f) 0.10f else 0.04f
        // Power-ups spawn slightly more often when Caro is pressing close!
        val powerUpBoost = if (caroDistance < 48f) 0.05f else 0f
        val speedBoostChance = 0.065f + powerUpBoost
        val shieldChance = 0.065f + powerUpBoost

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
                val obstacleLabels = if (isHigh) {
                    listOf("¡Modo Avión!", "¡A Estudiar!", "¡Sin WiFi Alto!")
                } else {
                    listOf("¡Sin Pantallas!", "¡Escoba!", "¡A Ordenar!")
                }
                RoadEntity(
                    id = nextEntityId++,
                    type = EntityType.CHORE_OBSTACLE,
                    lane = primaryLane,
                    y = 0.02f,
                    height = 0.09f,
                    label = obstacleLabels.random(),
                    isHighObstacle = isHigh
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
            val secondaryType = if (existingObstaclesNearTop == 0 && primaryEntity.type != EntityType.CHORE_OBSTACLE && Random.nextFloat() < 0.45f) {
                EntityType.CHORE_OBSTACLE
            } else {
                EntityType.PHONE
            }
            val secondaryIsHigh = secondaryType == EntityType.CHORE_OBSTACLE && Random.nextFloat() < 0.45f
            entities.add(
                RoadEntity(
                    id = nextEntityId++,
                    type = secondaryType,
                    lane = secondLane,
                    y = 0.02f,
                    height = 0.085f,
                    label = when {
                        secondaryType != EntityType.CHORE_OBSTACLE -> "Celular"
                        secondaryIsHigh -> "¡Modo Avión!"
                        else -> "¡Sin Pantallas!"
                    },
                    isHighObstacle = secondaryIsHigh
                )
            )
        }
    }
}
