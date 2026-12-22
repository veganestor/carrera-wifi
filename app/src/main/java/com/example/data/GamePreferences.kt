package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.AccessoryStyle
import com.example.game.CampaignProgress
import com.example.game.CharacterLoadout
import com.example.game.ChaserType
import com.example.game.ControlSizeMode
import com.example.game.EscapeVehicleType
import com.example.game.FamilyCharacter
import com.example.game.GameDifficulty
import com.example.game.GameRunMode
import com.example.game.MissionCatalog
import com.example.game.MissionProgressStats
import com.example.game.OutfitStyle
import com.example.game.VehicleSkinStyle
import com.example.game.VehicleUpgradeStat
import com.example.game.VehicleUpgradeState
import com.example.game.WeatherPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "carrera_wifi_prefs")

data class SavedRecords(
    val bestScore: Int = 0,
    val bestLevel: Int = 1,
    val bestPhones: Int = 0,
    val coins: Int = 60,
    val unlockedItemIds: Set<String> = setOf(OutfitStyle.ORIGINAL.id, AccessoryStyle.NONE.id),
    val characterLoadouts: Map<FamilyCharacter, CharacterLoadout> = FamilyCharacter.entries.associateWith { CharacterLoadout() },
    val dailyDayKey: String = MissionCatalog.currentDayKey(),
    val dailyStats: MissionProgressStats = MissionProgressStats(),
    val claimedDailyMissionIds: Set<String> = emptySet(),
    val dailyBonusChestClaimed: Boolean = false,
    val lifetimeStats: MissionProgressStats = MissionProgressStats(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val weatherPreference: WeatherPreference = WeatherPreference.DYNAMIC,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val voicesEnabled: Boolean = true,
    // Universal Chaser & Campaign Persistence (additive keys — preserves all prior player progress)
    val selectedRunner: FamilyCharacter = FamilyCharacter.GIULY,
    val selectedChaser: ChaserType = ChaserType.LA_NUTRIOLOGA,
    val runMode: GameRunMode = GameRunMode.CAMPAIGN,
    val campaignProgressMap: Map<ChaserType, CampaignProgress> = ChaserType.entries.associateWith { CampaignProgress(it) },
    // Vehicle Upgrades & Visual Skins (additive keys — preserves all prior player progress)
    val vehicleUpgrades: Map<EscapeVehicleType, VehicleUpgradeState> = EscapeVehicleType.entries.associateWith { VehicleUpgradeState(it) },
    val unlockedVehicleSkinIds: Set<String> = setOf(VehicleSkinStyle.CLASSIC.id),
    val gameDifficulty: GameDifficulty = GameDifficulty.NORMAL,
    val controlSizeMode: ControlSizeMode = ControlSizeMode.LARGE
)

class GamePreferences(
    private val context: Context,
    private val dataStore: DataStore<Preferences> = context.gameDataStore
) {
    private object Keys {
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_LEVEL = intPreferencesKey("best_level")
        val BEST_PHONES = intPreferencesKey("best_phones")
        val COINS = intPreferencesKey("wifi_coins")
        val UNLOCKED_ITEMS = stringSetPreferencesKey("unlocked_cosmetics")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VOICES_ENABLED = booleanPreferencesKey("voices_enabled")
        val WEATHER_PREFERENCE = stringPreferencesKey("weather_preference")

        // Daily Mission keys
        val DAILY_DATE_KEY = stringPreferencesKey("daily_date_key")
        val DAILY_PHONES = intPreferencesKey("daily_phones")
        val DAILY_WIFI = intPreferencesKey("daily_wifi")
        val DAILY_POWERUPS = intPreferencesKey("daily_powerups")
        val DAILY_HOME = intPreferencesKey("daily_home")
        val DAILY_CHORES = intPreferencesKey("daily_chores")
        val DAILY_SCORE = intPreferencesKey("daily_score")
        val DAILY_BEST_LEVEL = intPreferencesKey("daily_best_level")
        val DAILY_CLAIMED_IDS = stringSetPreferencesKey("daily_claimed_ids")
        val DAILY_BONUS_CLAIMED = booleanPreferencesKey("daily_bonus_claimed")

        // Lifetime Achievement keys
        val LIFE_PHONES = intPreferencesKey("life_phones")
        val LIFE_WIFI = intPreferencesKey("life_wifi")
        val LIFE_POWERUPS = intPreferencesKey("life_powerups")
        val LIFE_HOME = intPreferencesKey("life_home")
        val LIFE_CHORES = intPreferencesKey("life_chores")
        val LIFE_SCORE = intPreferencesKey("life_score")
        val CLAIMED_ACHIEVEMENTS = stringSetPreferencesKey("claimed_achievements")

        // Universal Chaser & Independent Campaign keys
        val SELECTED_RUNNER = stringPreferencesKey("selected_runner_universal")
        val SELECTED_CHASER = stringPreferencesKey("selected_chaser_universal")
        val SELECTED_RUN_MODE = stringPreferencesKey("selected_run_mode_universal")

        fun outfitKey(character: FamilyCharacter) = stringPreferencesKey("outfit_${character.name.lowercase()}")
        fun accessoryKey(character: FamilyCharacter) = stringPreferencesKey("accessory_${character.name.lowercase()}")

        fun campaignClearedKey(chaser: ChaserType) = intPreferencesKey("campaign_${chaser.id}_cleared")
        fun campaignMissionsKey(chaser: ChaserType) = intPreferencesKey("campaign_${chaser.id}_missions")
        fun campaignBossDefeatsKey(chaser: ChaserType) = intPreferencesKey("campaign_${chaser.id}_boss_defeats")
        fun campaignBestScoreKey(chaser: ChaserType) = intPreferencesKey("campaign_${chaser.id}_best_score")
        fun campaignCoinsKey(chaser: ChaserType) = intPreferencesKey("campaign_${chaser.id}_coins")
        fun campaignRewardsKey(chaser: ChaserType) = stringSetPreferencesKey("campaign_${chaser.id}_rewards")

        // Vehicle upgrade & skin keys
        val UNLOCKED_VEHICLE_SKINS = stringSetPreferencesKey("vehicle_unlocked_skins")
        fun vehicleStatKey(vehicle: EscapeVehicleType, stat: VehicleUpgradeStat) =
            intPreferencesKey("vehicle_${vehicle.id}_${stat.id}_lvl")
        fun vehicleSkinKey(vehicle: EscapeVehicleType) =
            stringPreferencesKey("vehicle_${vehicle.id}_skin")

        // Difficulty & ergonomic control sizing keys (additive)
        val GAME_DIFFICULTY = stringPreferencesKey("game_difficulty")
        val CONTROL_SIZE_MODE = stringPreferencesKey("control_size_mode")
    }

    val recordsFlow: Flow<SavedRecords> = dataStore.data.map { prefs ->
        val todayKey = MissionCatalog.currentDayKey()
        val storedDateKey = prefs[Keys.DAILY_DATE_KEY]
        val isSameDay = storedDateKey == todayKey

        val unlocked = (prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) +
            setOf(OutfitStyle.ORIGINAL.id, AccessoryStyle.NONE.id)
        val loadouts = FamilyCharacter.entries.associateWith { ch ->
            CharacterLoadout(
                outfit = OutfitStyle.fromId(prefs[Keys.outfitKey(ch)]),
                accessory = AccessoryStyle.fromId(prefs[Keys.accessoryKey(ch)])
            )
        }

        val bestScore = prefs[Keys.BEST_SCORE] ?: 0
        val bestLevel = prefs[Keys.BEST_LEVEL] ?: 1

        val dailyStats = if (isSameDay) {
            MissionProgressStats(
                phonesCollected = prefs[Keys.DAILY_PHONES] ?: 0,
                wifiZonesUsed = prefs[Keys.DAILY_WIFI] ?: 0,
                powerUpsCollected = prefs[Keys.DAILY_POWERUPS] ?: 0,
                homeRecharges = prefs[Keys.DAILY_HOME] ?: 0,
                choresCompleted = prefs[Keys.DAILY_CHORES] ?: 0,
                scoreAccumulated = prefs[Keys.DAILY_SCORE] ?: 0,
                bestLevelReached = prefs[Keys.DAILY_BEST_LEVEL] ?: 1,
                bestSingleRunScore = prefs[Keys.DAILY_SCORE] ?: 0
            )
        } else {
            MissionProgressStats()
        }

        val lifetimeStats = MissionProgressStats(
            phonesCollected = maxOf(prefs[Keys.LIFE_PHONES] ?: 0, prefs[Keys.BEST_PHONES] ?: 0),
            wifiZonesUsed = prefs[Keys.LIFE_WIFI] ?: 0,
            powerUpsCollected = prefs[Keys.LIFE_POWERUPS] ?: 0,
            homeRecharges = prefs[Keys.LIFE_HOME] ?: 0,
            choresCompleted = prefs[Keys.LIFE_CHORES] ?: 0,
            scoreAccumulated = prefs[Keys.LIFE_SCORE] ?: 0,
            bestLevelReached = bestLevel,
            bestSingleRunScore = bestScore
        )

        val savedRunner = FamilyCharacter.playableFromName(prefs[Keys.SELECTED_RUNNER]) ?: FamilyCharacter.GIULY
        val savedChaser = ChaserType.fromId(prefs[Keys.SELECTED_CHASER]) ?: ChaserType.forRunner(savedRunner)
        val savedRunMode = GameRunMode.entries.firstOrNull { it.id == prefs[Keys.SELECTED_RUN_MODE] } ?: GameRunMode.CAMPAIGN

        val campaignProgressMap = ChaserType.entries.associateWith { chaser ->
            CampaignProgress(
                chaser = chaser,
                highestStageCleared = (prefs[Keys.campaignClearedKey(chaser)] ?: 0).coerceIn(0, 4),
                missionsCompleted = prefs[Keys.campaignMissionsKey(chaser)] ?: 0,
                bossDefeats = prefs[Keys.campaignBossDefeatsKey(chaser)] ?: 0,
                bestScore = prefs[Keys.campaignBestScoreKey(chaser)] ?: 0,
                totalCoinsEarned = prefs[Keys.campaignCoinsKey(chaser)] ?: 0,
                unlockedRewards = prefs[Keys.campaignRewardsKey(chaser)] ?: emptySet()
            )
        }

        val unlockedVehicleSkins = (prefs[Keys.UNLOCKED_VEHICLE_SKINS] ?: emptySet()) +
            setOf(VehicleSkinStyle.CLASSIC.id)
        val vehicleUpgrades = EscapeVehicleType.entries.associateWith { v ->
            VehicleUpgradeState(
                vehicle = v,
                energyLevel = (prefs[Keys.vehicleStatKey(v, VehicleUpgradeStat.ENERGY_CAPACITY)] ?: 0).coerceIn(0, 3),
                rechargeLevel = (prefs[Keys.vehicleStatKey(v, VehicleUpgradeStat.RECHARGE_SPEED)] ?: 0).coerceIn(0, 3),
                accelerationLevel = (prefs[Keys.vehicleStatKey(v, VehicleUpgradeStat.ACCELERATION)] ?: 0).coerceIn(0, 3),
                handlingLevel = (prefs[Keys.vehicleStatKey(v, VehicleUpgradeStat.HANDLING)] ?: 0).coerceIn(0, 3),
                protectionLevel = (prefs[Keys.vehicleStatKey(v, VehicleUpgradeStat.PROTECTION)] ?: 0).coerceIn(0, 3),
                equippedSkin = VehicleSkinStyle.fromId(prefs[Keys.vehicleSkinKey(v)])
            )
        }

        SavedRecords(
            bestScore = bestScore,
            bestLevel = bestLevel,
            bestPhones = prefs[Keys.BEST_PHONES] ?: 0,
            coins = prefs[Keys.COINS] ?: 60,
            unlockedItemIds = unlocked,
            characterLoadouts = loadouts,
            dailyDayKey = todayKey,
            dailyStats = dailyStats,
            claimedDailyMissionIds = if (isSameDay) (prefs[Keys.DAILY_CLAIMED_IDS] ?: emptySet()) else emptySet(),
            dailyBonusChestClaimed = if (isSameDay) (prefs[Keys.DAILY_BONUS_CLAIMED] ?: false) else false,
            lifetimeStats = lifetimeStats,
            claimedAchievementIds = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet(),
            weatherPreference = WeatherPreference.fromId(prefs[Keys.WEATHER_PREFERENCE]),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            voicesEnabled = prefs[Keys.VOICES_ENABLED] ?: true,
            selectedRunner = savedRunner,
            selectedChaser = savedChaser,
            runMode = savedRunMode,
            campaignProgressMap = campaignProgressMap,
            vehicleUpgrades = vehicleUpgrades,
            unlockedVehicleSkinIds = unlockedVehicleSkins,
            gameDifficulty = GameDifficulty.fromId(prefs[Keys.GAME_DIFFICULTY]),
            controlSizeMode = ControlSizeMode.fromId(prefs[Keys.CONTROL_SIZE_MODE])
        )
    }

    private fun ensureTodayBucket(prefs: MutablePreferences, todayKey: String) {
        if (prefs[Keys.DAILY_DATE_KEY] != todayKey) {
            prefs[Keys.DAILY_DATE_KEY] = todayKey
            prefs[Keys.DAILY_PHONES] = 0
            prefs[Keys.DAILY_WIFI] = 0
            prefs[Keys.DAILY_POWERUPS] = 0
            prefs[Keys.DAILY_HOME] = 0
            prefs[Keys.DAILY_CHORES] = 0
            prefs[Keys.DAILY_SCORE] = 0
            prefs[Keys.DAILY_BEST_LEVEL] = 1
            prefs[Keys.DAILY_CLAIMED_IDS] = emptySet()
            prefs[Keys.DAILY_BONUS_CLAIMED] = false
        }
    }

    suspend fun saveRunAndMissionProgress(
        runScore: Int,
        runLevel: Int,
        runPhones: Int,
        coinsEarned: Int,
        deltaPhones: Int,
        deltaWifi: Int,
        deltaPowerUps: Int,
        deltaHomeRecharges: Int,
        deltaChores: Int,
        deltaScore: Int,
        chaserForCampaignScore: ChaserType? = null
    ) {
        val todayKey = MissionCatalog.currentDayKey()
        dataStore.edit { prefs ->
            ensureTodayBucket(prefs, todayKey)

            val currentScore = prefs[Keys.BEST_SCORE] ?: 0
            val currentLevel = prefs[Keys.BEST_LEVEL] ?: 1
            val currentPhones = prefs[Keys.BEST_PHONES] ?: 0
            val currentCoins = prefs[Keys.COINS] ?: 60

            if (runScore > currentScore) prefs[Keys.BEST_SCORE] = runScore
            if (runLevel > currentLevel) prefs[Keys.BEST_LEVEL] = runLevel
            if (runPhones > currentPhones) prefs[Keys.BEST_PHONES] = runPhones
            if (coinsEarned > 0) prefs[Keys.COINS] = currentCoins + coinsEarned

            if (chaserForCampaignScore != null) {
                val bestCampaignScore = prefs[Keys.campaignBestScoreKey(chaserForCampaignScore)] ?: 0
                if (runScore > bestCampaignScore) {
                    prefs[Keys.campaignBestScoreKey(chaserForCampaignScore)] = runScore
                }
                if (coinsEarned > 0) {
                    prefs[Keys.campaignCoinsKey(chaserForCampaignScore)] =
                        (prefs[Keys.campaignCoinsKey(chaserForCampaignScore)] ?: 0) + coinsEarned
                }
            }

            if (deltaPhones > 0) {
                prefs[Keys.DAILY_PHONES] = (prefs[Keys.DAILY_PHONES] ?: 0) + deltaPhones
                prefs[Keys.LIFE_PHONES] = (prefs[Keys.LIFE_PHONES] ?: 0) + deltaPhones
            }
            if (deltaWifi > 0) {
                prefs[Keys.DAILY_WIFI] = (prefs[Keys.DAILY_WIFI] ?: 0) + deltaWifi
                prefs[Keys.LIFE_WIFI] = (prefs[Keys.LIFE_WIFI] ?: 0) + deltaWifi
            }
            if (deltaPowerUps > 0) {
                prefs[Keys.DAILY_POWERUPS] = (prefs[Keys.DAILY_POWERUPS] ?: 0) + deltaPowerUps
                prefs[Keys.LIFE_POWERUPS] = (prefs[Keys.LIFE_POWERUPS] ?: 0) + deltaPowerUps
            }
            if (deltaHomeRecharges > 0) {
                prefs[Keys.DAILY_HOME] = (prefs[Keys.DAILY_HOME] ?: 0) + deltaHomeRecharges
                prefs[Keys.LIFE_HOME] = (prefs[Keys.LIFE_HOME] ?: 0) + deltaHomeRecharges
            }
            if (deltaChores > 0) {
                prefs[Keys.DAILY_CHORES] = (prefs[Keys.DAILY_CHORES] ?: 0) + deltaChores
                prefs[Keys.LIFE_CHORES] = (prefs[Keys.LIFE_CHORES] ?: 0) + deltaChores
            }
            if (deltaScore > 0) {
                prefs[Keys.DAILY_SCORE] = (prefs[Keys.DAILY_SCORE] ?: 0) + deltaScore
                prefs[Keys.LIFE_SCORE] = (prefs[Keys.LIFE_SCORE] ?: 0) + deltaScore
            }
            val currentDailyBestLevel = prefs[Keys.DAILY_BEST_LEVEL] ?: 1
            if (runLevel > currentDailyBestLevel) {
                prefs[Keys.DAILY_BEST_LEVEL] = runLevel
            }
        }
    }

    suspend fun saveCampaignStageCompletion(
        chaser: ChaserType,
        stageNumber: Int,
        runScore: Int,
        totalCoinsEarned: Int,
        isBossDefeat: Boolean,
        rewardBadgeId: String?
    ) {
        dataStore.edit { prefs ->
            val clearedKey = Keys.campaignClearedKey(chaser)
            val prevCleared = prefs[clearedKey] ?: 0
            if (stageNumber > prevCleared) {
                prefs[clearedKey] = stageNumber.coerceIn(1, 4)
            }
            val missionsKey = Keys.campaignMissionsKey(chaser)
            prefs[missionsKey] = (prefs[missionsKey] ?: 0) + 1

            if (isBossDefeat) {
                val bossKey = Keys.campaignBossDefeatsKey(chaser)
                prefs[bossKey] = (prefs[bossKey] ?: 0) + 1
            }

            val bestKey = Keys.campaignBestScoreKey(chaser)
            if (runScore > (prefs[bestKey] ?: 0)) {
                prefs[bestKey] = runScore
            }

            if (totalCoinsEarned > 0) {
                val campCoinsKey = Keys.campaignCoinsKey(chaser)
                prefs[campCoinsKey] = (prefs[campCoinsKey] ?: 0) + totalCoinsEarned
            }

            if (!rewardBadgeId.isNullOrBlank()) {
                val rewardsKey = Keys.campaignRewardsKey(chaser)
                prefs[rewardsKey] = (prefs[rewardsKey] ?: emptySet()) + rewardBadgeId
            }
        }
    }

    suspend fun setSelectedRunner(runner: FamilyCharacter) {
        if (!runner.isPlayableRunner) return
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_RUNNER] = runner.name
        }
    }

    suspend fun setSelectedChaser(chaser: ChaserType) {
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_CHASER] = chaser.id
        }
    }

    suspend fun setSelectedRunMode(mode: GameRunMode) {
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_RUN_MODE] = mode.id
        }
    }

    suspend fun claimDailyMission(dayKey: String, missionId: String, rewardCoins: Int) {
        dataStore.edit { prefs ->
            ensureTodayBucket(prefs, dayKey)
            val claimed = prefs[Keys.DAILY_CLAIMED_IDS] ?: emptySet()
            if (missionId !in claimed) {
                prefs[Keys.DAILY_CLAIMED_IDS] = claimed + missionId
                val currentCoins = prefs[Keys.COINS] ?: 60
                prefs[Keys.COINS] = currentCoins + rewardCoins
            }
        }
    }

    suspend fun claimDailyBonusChest(dayKey: String, rewardCoins: Int) {
        dataStore.edit { prefs ->
            ensureTodayBucket(prefs, dayKey)
            val alreadyClaimed = prefs[Keys.DAILY_BONUS_CLAIMED] ?: false
            if (!alreadyClaimed) {
                prefs[Keys.DAILY_BONUS_CLAIMED] = true
                val currentCoins = prefs[Keys.COINS] ?: 60
                prefs[Keys.COINS] = currentCoins + rewardCoins
            }
        }
    }

    suspend fun claimAchievement(achievementId: String, rewardCoins: Int, rewardOutfit: OutfitStyle?) {
        dataStore.edit { prefs ->
            val claimed = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet()
            if (achievementId !in claimed) {
                prefs[Keys.CLAIMED_ACHIEVEMENTS] = claimed + achievementId
                val currentCoins = prefs[Keys.COINS] ?: 60
                prefs[Keys.COINS] = currentCoins + rewardCoins
                if (rewardOutfit != null) {
                    val currentUnlocked = (prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) +
                        setOf(OutfitStyle.ORIGINAL.id, AccessoryStyle.NONE.id)
                    prefs[Keys.UNLOCKED_ITEMS] = currentUnlocked + rewardOutfit.id
                }
            }
        }
    }

    suspend fun unlockAndEquipOutfit(character: FamilyCharacter, outfit: OutfitStyle): Boolean {
        var success = false
        dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 60
            val currentUnlocked = (prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) +
                setOf(OutfitStyle.ORIGINAL.id, AccessoryStyle.NONE.id)
            if (outfit.id in currentUnlocked) {
                prefs[Keys.outfitKey(character)] = outfit.id
                success = true
            } else if (!outfit.isAchievementExclusive && currentCoins >= outfit.price) {
                prefs[Keys.COINS] = currentCoins - outfit.price
                prefs[Keys.UNLOCKED_ITEMS] = currentUnlocked + outfit.id
                prefs[Keys.outfitKey(character)] = outfit.id
                success = true
            }
        }
        return success
    }

    suspend fun unlockAndEquipAccessory(character: FamilyCharacter, accessory: AccessoryStyle): Boolean {
        var success = false
        dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 60
            val currentUnlocked = (prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) +
                setOf(OutfitStyle.ORIGINAL.id, AccessoryStyle.NONE.id)
            if (accessory.id in currentUnlocked) {
                prefs[Keys.accessoryKey(character)] = accessory.id
                success = true
            } else if (currentCoins >= accessory.price) {
                prefs[Keys.COINS] = currentCoins - accessory.price
                prefs[Keys.UNLOCKED_ITEMS] = currentUnlocked + accessory.id
                prefs[Keys.accessoryKey(character)] = accessory.id
                success = true
            }
        }
        return success
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setVoicesEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.VOICES_ENABLED] = enabled
        }
    }

    suspend fun upgradeVehicleStat(
        vehicle: EscapeVehicleType,
        stat: VehicleUpgradeStat
    ): Boolean {
        var success = false
        dataStore.edit { prefs ->
            val key = Keys.vehicleStatKey(vehicle, stat)
            val currentLvl = (prefs[key] ?: 0).coerceIn(0, stat.maxLevel)
            val cost = stat.costForNextLevel(currentLvl) ?: return@edit
            val currentCoins = prefs[Keys.COINS] ?: 60
            if (currentCoins >= cost) {
                prefs[Keys.COINS] = currentCoins - cost
                prefs[key] = currentLvl + 1
                success = true
            }
        }
        return success
    }

    suspend fun unlockOrEquipVehicleSkin(
        vehicle: EscapeVehicleType,
        skin: VehicleSkinStyle
    ): Boolean {
        var success = false
        dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 60
            val unlocked = (prefs[Keys.UNLOCKED_VEHICLE_SKINS] ?: emptySet()) +
                setOf(VehicleSkinStyle.CLASSIC.id)
            if (skin.id in unlocked) {
                prefs[Keys.vehicleSkinKey(vehicle)] = skin.id
                success = true
            } else if (currentCoins >= skin.price) {
                prefs[Keys.COINS] = currentCoins - skin.price
                prefs[Keys.UNLOCKED_VEHICLE_SKINS] = unlocked + skin.id
                prefs[Keys.vehicleSkinKey(vehicle)] = skin.id
                success = true
            }
        }
        return success
    }

    suspend fun setWeatherPreference(pref: WeatherPreference) {
        dataStore.edit { prefs ->
            prefs[Keys.WEATHER_PREFERENCE] = pref.id
        }
    }

    suspend fun setGameDifficulty(difficulty: GameDifficulty) {
        dataStore.edit { prefs ->
            prefs[Keys.GAME_DIFFICULTY] = difficulty.id
        }
    }

    suspend fun setControlSizeMode(mode: ControlSizeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.CONTROL_SIZE_MODE] = mode.id
        }
    }
}
