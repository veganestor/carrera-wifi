package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GamePhase
import com.example.game.GameViewModel
import com.example.ui.components.VoiceReactionBubble
import com.example.ui.screens.CityRunnerScreen
import com.example.ui.screens.CustomizationShopScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GroundedChoreScreen
import com.example.ui.screens.HomeRechargeScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.PauseOverlay
import com.example.ui.screens.StageVictoryScreen
import com.example.ui.theme.CarreraWiFiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CarreraWiFiApp()
            }
        }
    }
}

@Composable
fun CarreraWiFiApp(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Crossfade(
        targetState = when (state.phase) {
            GamePhase.PAUSED,
            GamePhase.PAUSED_FOR_QUESTION,
            GamePhase.RESUMING -> GamePhase.RUNNING
            else -> state.phase
        },
        label = "game_phase_transition"
    ) { phase ->
        when (phase) {
            GamePhase.LOBBY -> {
                LobbyScreen(
                    state = state,
                    onSelectRunner = viewModel::selectRunner,
                    onSelectChaser = viewModel::selectChaser,
                    onSelectRunMode = viewModel::selectRunMode,
                    onSelectCampaignStage = viewModel::selectCampaignStage,
                    onStartBossBattle = viewModel::startBossBattle,
                    onSelectWeather = viewModel::selectWeatherPreference,
                    onStartGame = viewModel::startGame,
                    onOpenShop = viewModel::openShop,
                    onOpenMissions = { viewModel.openMissions(startOnAchievements = false) },
                    onToggleSound = viewModel::toggleSound,
                    onToggleMusic = viewModel::toggleMusic,
                    onToggleVoices = viewModel::toggleVoices,
                    onSelectDifficulty = viewModel::selectDifficulty,
                    onOpenDifficultyModal = viewModel::openDifficultyModal,
                    onDismissDifficultyModal = viewModel::dismissDifficultyModal,
                    onConfirmDifficultyAndStart = viewModel::confirmDifficultyAndStart,
                    onSelectControlSize = viewModel::setControlSizeMode
                )
            }

            GamePhase.SHOP -> {
                CustomizationShopScreen(
                    state = state,
                    onUnlockOrEquipOutfit = viewModel::unlockOrEquipOutfit,
                    onUnlockOrEquipAccessory = viewModel::unlockOrEquipAccessory,
                    onBackToLobby = viewModel::returnToLobby,
                    onStartGame = viewModel::startGame,
                    onUpgradeVehicleStat = viewModel::upgradeVehicleStat,
                    onUnlockOrEquipVehicleSkin = viewModel::unlockOrEquipVehicleSkin
                )
            }

            GamePhase.MISSIONS -> {
                MissionsScreen(
                    state = state,
                    onClaimDailyMission = viewModel::claimDailyMission,
                    onClaimDailyBonusChest = viewModel::claimDailyBonusChest,
                    onClaimAchievement = viewModel::claimAchievement,
                    onDismissOutfitBanner = viewModel::dismissUnlockedOutfitBanner,
                    onOpenShop = viewModel::openShop,
                    onBackToLobby = viewModel::returnToLobby,
                    onStartGame = viewModel::startGame
                )
            }

            GamePhase.RUNNING -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    CityRunnerScreen(
                        state = state,
                        onMoveLeft = viewModel::moveLeft,
                        onMoveRight = viewModel::moveRight,
                        onJump = viewModel::triggerJump,
                        onSlide = viewModel::triggerSlide,
                        onPlayfieldTap = viewModel::onPlayfieldTap,
                        onSwitchRunner = viewModel::switchRunnerMidRun,
                        onActivateAbility = viewModel::activateCharacterAbility,
                        onEnterHomeShelter = viewModel::enterHomeShelterFromButton,
                        onCycleWeather = viewModel::cycleWeatherMode,
                        onPause = viewModel::pauseGame,
                        onToggleSound = viewModel::toggleSound,
                        onToggleMusic = viewModel::toggleMusic,
                        onAnswerQuickChallenge = viewModel::answerQuickChallenge,
                        onActivateOrDismountVehicle = viewModel::activateOrDismountVehicle,
                        onContinueAfterQuestionFeedback = viewModel::continueAfterQuestionFeedback
                    )
                    if (state.phase == GamePhase.PAUSED) {
                        PauseOverlay(
                            state = state,
                            onResume = viewModel::resumeGame,
                            onRestart = viewModel::startGame,
                            onBackToLobby = viewModel::returnToLobby,
                            onToggleMusic = viewModel::toggleMusic,
                            onToggleSound = viewModel::toggleSound,
                            onToggleVoices = viewModel::toggleVoices,
                            onCycleWeather = viewModel::cycleWeatherMode,
                            onToggleControlSize = viewModel::toggleControlSizeMode
                        )
                    }
                }
            }

            GamePhase.HOME_RECHARGE -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    HomeRechargeScreen(
                        state = state,
                        onSelectMode = viewModel::selectHomeRechargeMode,
                        onTapBoost = viewModel::tapHomeBoost,
                        onLeaveHome = viewModel::leaveHomeRecharge
                    )
                    VoiceReactionBubble(
                        bubble = state.activeVoiceBubble,
                        voicesEnabled = state.voicesEnabled,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 8.dp, start = 14.dp, end = 14.dp)
                    )
                }
            }

            GamePhase.GROUNDED_CHORE -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    GroundedChoreScreen(
                        state = state,
                        onTapChore = viewModel::tapHouseChore,
                        onResumeAfterChore = viewModel::resumeAfterChore
                    )
                    VoiceReactionBubble(
                        bubble = state.activeVoiceBubble,
                        voicesEnabled = state.voicesEnabled,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 8.dp, start = 14.dp, end = 14.dp)
                    )
                }
            }

            GamePhase.GAME_OVER -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    GameOverScreen(
                        state = state,
                        onPlayAgain = viewModel::startGame,
                        onOpenShop = viewModel::openShop,
                        onOpenMissions = { viewModel.openMissions(startOnAchievements = false) },
                        onBackToLobby = viewModel::returnToLobby
                    )
                    VoiceReactionBubble(
                        bubble = state.activeVoiceBubble,
                        voicesEnabled = state.voicesEnabled,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 8.dp, start = 14.dp, end = 14.dp)
                    )
                }
            }

            GamePhase.STAGE_VICTORY -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    StageVictoryScreen(
                        state = state,
                        onNextStage = viewModel::startNextCampaignStage,
                        onReplayStage = viewModel::startGame,
                        onOpenShop = viewModel::openShop,
                        onBackToLobby = viewModel::returnToLobby
                    )
                    VoiceReactionBubble(
                        bubble = state.activeVoiceBubble,
                        voicesEnabled = state.voicesEnabled,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 8.dp, start = 14.dp, end = 14.dp)
                    )
                }
            }

            GamePhase.PAUSED,
            GamePhase.PAUSED_FOR_QUESTION,
            GamePhase.RESUMING -> Unit
        }
    }
}
