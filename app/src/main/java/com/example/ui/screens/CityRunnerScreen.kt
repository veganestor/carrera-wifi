package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CharacterAbility
import com.example.game.CityLevelTheme
import com.example.game.EntityType
import com.example.game.FamilyCharacter
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.game.LevelCatalog
import com.example.game.ObstacleTheme
import com.example.game.RoadEntity
import com.example.game.WeatherCondition
import com.example.game.WeatherPreference
import com.example.ui.components.ActiveVehicleHudBar
import com.example.ui.components.AnimatedChaserFigure
import com.example.ui.components.AnimatedRunnerFigure
import com.example.ui.components.BossIntroCinematicOverlay
import com.example.ui.components.CampaignOrBossHudStrip
import com.example.ui.components.CaroInGameNotificationsStack
import com.example.ui.components.CaroProximityBar
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.ChaserAbilityActiveBanner
import com.example.ui.components.EnergyMeterBar
import com.example.ui.components.Perspective3D
import com.example.ui.components.PerspectivePoint
import com.example.ui.components.QuestionChallengeModalOverlay
import com.example.ui.components.ResumingCountdownOverlay
import com.example.ui.components.VehicleControlButton
import com.example.ui.components.VehicleRunner3DComposite
import com.example.ui.components.VoiceReactionBubble
import com.example.ui.components.drawNightStars
import com.example.ui.components.drawParticles3D
import com.example.ui.components.drawRealisticSuburbanLot3D
import com.example.ui.components.drawSpeedLinesAndAmbientMotes
import com.example.ui.components.drawSunsetLightRays
import com.example.ui.components.drawWeatherAtmosphereOverlay
import com.example.ui.components.drawWetRoadReflections
import com.example.ui.theme.ArcadeIndigo
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.roundToInt

private fun lerpF(start: Float, end: Float, t: Float): Float = Perspective3D.lerpF(start, end, t)

@Composable
fun CityRunnerScreen(
    state: GameUiState,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onJump: () -> Unit,
    onSlide: () -> Unit,
    onPlayfieldTap: () -> Unit,
    onSwitchRunner: (FamilyCharacter) -> Unit,
    onActivateAbility: () -> Unit,
    onEnterHomeShelter: () -> Unit,
    onCycleWeather: () -> Unit,
    onPause: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onAnswerQuickChallenge: (Int) -> Unit = {},
    onActivateOrDismountVehicle: () -> Unit = {},
    onContinueAfterQuestionFeedback: () -> Unit = {}
) {
    BackHandler {
        if (state.phase == GamePhase.RUNNING) {
            onPause()
        }
    }

    val controlsEnabled = state.phase == GamePhase.RUNNING
    val controlSize = state.controlSizeMode
    val theme = remember(state.level) { LevelCatalog.forLevel(state.level) }
    val weather = state.activeWeather

    // Smooth cinematic 1.2s weather & time-of-day crossfades
    val weatherTweenColor = tween<Color>(durationMillis = 1200, easing = FastOutSlowInEasing)
    val weatherTweenFloat = tween<Float>(durationMillis = 1200, easing = FastOutSlowInEasing)

    val skyTop by animateColorAsState(weather.skyTop, weatherTweenColor, label = "w_sky_top")
    val skyBottom by animateColorAsState(weather.skyBottom, weatherTweenColor, label = "w_sky_bot")
    val orbColor by animateColorAsState(weather.orbColor, weatherTweenColor, label = "w_orb")
    val grassLight by animateColorAsState(weather.grassLight, weatherTweenColor, label = "w_grass_l")
    val grassDark by animateColorAsState(weather.grassDark, weatherTweenColor, label = "w_grass_d")
    val roadColor by animateColorAsState(weather.roadColor, weatherTweenColor, label = "w_road")
    val sidewalkColor by animateColorAsState(weather.sidewalkColor, weatherTweenColor, label = "w_walk")

    val nightFactor by animateFloatAsState(weather.nightFactor, weatherTweenFloat, label = "w_night")
    val sunsetFactor by animateFloatAsState(weather.sunsetFactor, weatherTweenFloat, label = "w_sunset")
    val rainIntensity by animateFloatAsState(weather.rainIntensity, weatherTweenFloat, label = "w_rain")
    val streetLightsAlpha by animateFloatAsState(weather.streetLightsAlpha, weatherTweenFloat, label = "w_lamps")

    val infiniteTransition = rememberInfiniteTransition(label = "runner_3d_anim")
    val wifiPulse by infiniteTransition.animateFloat(
        initialValue = 0.68f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wifi_pulse"
    )

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeIndigoDark)
    ) {
        // Top HUD
        Surface(
            color = ArcadeIndigoDark.copy(alpha = 0.96f),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArcadeIndigo,
                            border = BorderStroke(1.dp, WifiCyan.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${state.score} pts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MangoGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Nv.${state.level} · ${state.levelName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Smartphone,
                                    contentDescription = null,
                                    tint = WifiCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${state.phonesCollected}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }

                        // Live Weather Indicator & Tap-to-Switch Pill
                        Surface(
                            onClick = onCycleWeather,
                            enabled = controlsEnabled,
                            shape = RoundedCornerShape(12.dp),
                            color = weather.accentColor.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, weather.accentColor.copy(alpha = 0.75f)),
                            modifier = Modifier.testTag("hud_weather_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = weather.emoji,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = weather.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            repeat(state.maxLives) { idx ->
                                Icon(
                                    imageVector = if (idx < state.lives) {
                                        Icons.Rounded.Favorite
                                    } else {
                                        Icons.Rounded.FavoriteBorder
                                    },
                                    contentDescription = null,
                                    tint = if (idx < state.lives) SunsetCoral else Color.White.copy(alpha = 0.3f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleMusic,
                            modifier = Modifier.testTag("hud_music_toggle")
                        ) {
                            Icon(
                                imageVector = if (state.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                contentDescription = "Alternar música de fondo",
                                tint = if (state.musicEnabled) MangoGold else Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("hud_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (state.soundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(id = R.string.cd_sound_toggle),
                                tint = if (state.soundEnabled) WifiCyan else Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        IconButton(
                            onClick = onPause,
                            modifier = Modifier.testTag("hud_pause_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(id = R.string.cd_pause_game),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EnergyMeterBar(
                        energy = state.energy,
                        inWifiZone = state.inWifiZone,
                        caroDraining = state.caroDrainingEnergy,
                        modifier = Modifier.weight(1f),
                        chaserName = state.activeChaser.shortName
                    )
                    CaroProximityBar(
                        caroDistance = state.caroDistance,
                        modifier = Modifier.weight(1f),
                        chaser = state.activeChaser
                    )
                }

                // Non-interfering Top Difficulty Badge + Family Relay Selector (relocated out of bottom thumb zone!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("top_relay_bar"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Active Difficulty Indicator Pill (always visible even on 320dp compact screens)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = state.selectedDifficulty.accentColor.copy(alpha = 0.22f),
                        border = BorderStroke(1.2.dp, state.selectedDifficulty.accentColor.copy(alpha = 0.90f)),
                        modifier = Modifier.testTag("hud_difficulty_badge")
                    ) {
                        Text(
                            text = "${state.selectedDifficulty.emoji} ${state.selectedDifficulty.shortLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = state.selectedDifficulty.accentColor,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FamilyCharacter.playableRunners.forEach { member ->
                            val isActive = member == state.selectedRunner
                            val memberAbility = CharacterAbility.forCharacter(member)
                            val memberCooldown = state.abilityCooldowns[member] ?: 0f
                            val memberAbilityReady = memberCooldown <= 0.05f &&
                                !(state.activeAbility == memberAbility && state.activeAbilityRemainingSec > 0f)
                            Surface(
                                onClick = { onSwitchRunner(member) },
                                enabled = controlsEnabled,
                                shape = RoundedCornerShape(14.dp),
                                color = if (isActive) member.accentColor.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.07f),
                                border = BorderStroke(
                                    width = if (isActive) 1.8.dp else 1.dp,
                                    color = if (isActive) member.accentColor else Color.White.copy(alpha = 0.20f)
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("relay_${member.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        CharacterAvatar(
                                            character = member,
                                            size = if (isActive) 28.dp else 24.dp,
                                            borderWidth = if (isActive) 2.dp else 1.dp,
                                            borderColor = if (isActive) member.accentColor else Color.White.copy(alpha = 0.45f)
                                        )
                                        if (memberAbility != null && memberAbilityReady) {
                                            Surface(
                                                shape = CircleShape,
                                                color = memberAbility.accentColor,
                                                border = BorderStroke(1.dp, Color.White),
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(8.dp)
                                            ) {}
                                        }
                                    }
                                    Text(
                                        text = member.displayName,
                                        fontSize = 9.5.sp,
                                        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isActive) Color.White else Color.White.copy(alpha = 0.78f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Campaign Stage Objectives or Final Boss Resistance Bar
                CampaignOrBossHudStrip(state = state)

                // Active Escape Vehicle Battery & Armor Bar
                if (state.isVehicleRidingOrTransitioning) {
                    ActiveVehicleHudBar(
                        vehicleState = state.activeVehicleState,
                        upgrades = state.activeVehicleState.vehicle?.let { state.vehicleUpgradeFor(it) }
                    )
                }

                // Active Power-Up & Special Ability Countdown Pills
                val activeAbilityNow = if (state.isSelectedAbilityActive) state.activeAbility else null
                if (state.speedBoostSec > 0f || state.shieldSec > 0f || activeAbilityNow != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (activeAbilityNow != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = activeAbilityNow.accentColor.copy(alpha = 0.24f),
                                border = BorderStroke(1.5.dp, activeAbilityNow.accentColor),
                                modifier = Modifier.testTag("hud_ability_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = activeAbilityNow.emoji,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "${activeAbilityNow.shortButtonLabel} ${String.format(Locale.US, "%.1f", state.activeAbilityRemainingSec)}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = activeAbilityNow.accentColor,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        if (state.speedBoostSec > 0f) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MangoGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.5.dp, MangoGold),
                                modifier = Modifier.testTag("hud_turbo_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = MangoGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "TURBO ${String.format(Locale.US, "%.1f", state.speedBoostSec)}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MangoGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        if (state.shieldSec > 0f) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = WifiCyan.copy(alpha = 0.20f),
                                border = BorderStroke(1.5.dp, WifiCyan),
                                modifier = Modifier.testTag("hud_shield_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = WifiCyan,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "ESCUDO ${String.format(Locale.US, "%.1f", state.shieldSec)}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WifiCyan,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Main 3D Perspective Suburban Neighborhood Street Playfield
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val density = LocalDensity.current
            val playfieldHeightDp = maxHeight
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { playfieldHeightDp.toPx() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("runner_playfield_gesture_surface")
                    .pointerInput(controlsEnabled) {
                        var dragX = 0f
                        var dragY = 0f
                        var gestureFired = false
                        detectDragGestures(
                            onDragStart = {
                                dragX = 0f
                                dragY = 0f
                                gestureFired = false
                            },
                            onDragEnd = {
                                dragX = 0f
                                dragY = 0f
                                gestureFired = false
                            },
                            onDragCancel = {
                                dragX = 0f
                                dragY = 0f
                                gestureFired = false
                            },
                            onDrag = { change, dragAmount ->
                                if (!controlsEnabled) return@detectDragGestures
                                change.consume()
                                if (gestureFired) return@detectDragGestures
                                dragX += dragAmount.x
                                dragY += dragAmount.y
                                val threshold = 38f
                                if (abs(dragX) >= threshold || abs(dragY) >= threshold) {
                                    gestureFired = true
                                    if (abs(dragX) >= abs(dragY)) {
                                        if (dragX > 0f) onMoveRight() else onMoveLeft()
                                    } else {
                                        if (dragY < 0f) onJump() else onSlide()
                                    }
                                }
                            }
                        )
                    }
                    .pointerInput(controlsEnabled) {
                        detectTapGestures(
                            onTap = { if (controlsEnabled) onPlayfieldTap() }
                        )
                    }
            ) {
                val cameraShiftX = Perspective3D.cameraShiftX(state.playerVisualLane, widthPx)

                // Layer 1: Realistic Eye-Level Panoramic Suburban Skyline & Sky Backdrop
                Image(
                    painter = painterResource(id = R.drawable.img_suburbs_skyline_backdrop_1797787907530),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(playfieldHeightDp * (Perspective3D.HORIZON_FRAC + 0.11f))
                        .align(Alignment.TopCenter)
                        .offset { IntOffset((cameraShiftX * 0.35f).roundToInt(), 0) }
                        .scale(1.12f)
                )

                // Layer 2: Low-Angle 3D Perspective Suburban Boulevard, Towering Realistic Houses & Road FX
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    if (w <= 1f || h <= 1f) return@Canvas
                    val horizonY = Perspective3D.horizonY(h)
                    val cxTop = w * 0.5f + cameraShiftX
                    val cxBot = w * 0.5f + cameraShiftX * 0.35f

                    // 1. Dynamic Weather Sky Glaze over the Realistic Skyline Backdrop
                    val skyOverlayAlpha = (0.18f + sunsetFactor * 0.42f + rainIntensity * 0.46f + nightFactor * 0.68f)
                        .coerceIn(0.14f, 0.86f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                skyTop.copy(alpha = skyOverlayAlpha),
                                skyBottom.copy(alpha = skyOverlayAlpha * 0.82f),
                                skyBottom.copy(alpha = 0.25f)
                            ),
                            startY = 0f,
                            endY = horizonY + 18f
                        ),
                        size = Size(w, horizonY + 20f)
                    )

                    // Twinkling Night Sky Stars
                    drawNightStars(
                        horizonY = horizonY,
                        nightFactor = nightFactor,
                        weatherTimeSec = state.weatherTimeSec
                    )

                    // Sun or Moon with atmospheric halo (sinks closer to horizon during Sunset!)
                    val orbYFrac = lerpF(0.32f, 0.72f, sunsetFactor)
                    val orbCenter = Offset(w * 0.78f + cameraShiftX * 0.2f, horizonY * orbYFrac)
                    val orbVisibility = (1f - rainIntensity * 0.65f).coerceIn(0.25f, 1f)
                    val orbHaloRadius = (w * lerpF(0.15f, 0.24f, sunsetFactor)).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                orbColor.copy(alpha = 0.88f * orbVisibility),
                                orbColor.copy(alpha = 0.24f * orbVisibility),
                                Color.Transparent
                            ),
                            center = orbCenter,
                            radius = orbHaloRadius
                        ),
                        radius = orbHaloRadius,
                        center = orbCenter
                    )
                    drawCircle(
                        color = orbColor.copy(alpha = orbVisibility),
                        radius = w * lerpF(0.038f, 0.054f, sunsetFactor),
                        center = orbCenter
                    )
                    if (nightFactor > 0.65f && rainIntensity < 0.3f) {
                        drawCircle(
                            color = skyTop.copy(alpha = 0.90f * nightFactor),
                            radius = w * 0.032f,
                            center = Offset(orbCenter.x + w * 0.014f, orbCenter.y - w * 0.007f)
                        )
                    }

                    // Diagonal golden sunset sunbeams
                    drawSunsetLightRays(
                        orbCenter = orbCenter,
                        horizonY = horizonY,
                        sunsetFactor = sunsetFactor,
                        weatherTimeSec = state.weatherTimeSec
                    )

                    // Extra animated storm clouds when raining/stormy
                    val cloudShift = (state.scrollOffset * w * 0.04f) + state.weatherTimeSec * w * 0.015f
                    if (rainIntensity > 0.25f) {
                        drawSoftCloud(
                            center = Offset((w * 0.22f + cloudShift) % (w * 1.15f), horizonY * 0.26f),
                            radius = w * lerpF(0.085f, 0.135f, rainIntensity),
                            nightFactor = nightFactor,
                            stormy = true,
                            sunsetFactor = sunsetFactor
                        )
                        drawSoftCloud(
                            center = Offset((w * 0.76f + cloudShift * 0.8f) % (w * 1.15f), horizonY * 0.34f),
                            radius = w * 0.125f,
                            nightFactor = nightFactor,
                            stormy = true,
                            sunsetFactor = sunsetFactor
                        )
                    }

                    // 2. Lush Suburban Grass Lawn Ground Plane (below eye-level horizon)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(grassDark, grassLight, grassDark),
                            startY = horizonY,
                            endY = h
                        ),
                        topLeft = Offset(0f, horizonY),
                        size = Size(w, h - horizonY)
                    )

                    // 3. Eye-Level 3D Perspective Sidewalks + Raised Curbs + Wide 3-Lane Asphalt Boulevard
                    val roadTopHalf = w * Perspective3D.ROAD_TOP_HALF_FRAC
                    val roadBotHalf = w * Perspective3D.ROAD_BOT_HALF_FRAC
                    val walkTopHalf = w * Perspective3D.WALK_TOP_HALF_FRAC
                    val walkBotHalf = w * Perspective3D.WALK_BOT_HALF_FRAC

                    // Concrete sidewalks trapezoid
                    val sidewalkPath = Path().apply {
                        moveTo(cxTop - walkTopHalf, horizonY)
                        lineTo(cxTop + walkTopHalf, horizonY)
                        lineTo(cxBot + walkBotHalf, h)
                        lineTo(cxBot - walkBotHalf, h)
                        close()
                    }
                    drawPath(
                        sidewalkPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(sidewalkColor.copy(alpha = 0.88f), sidewalkColor),
                            startY = horizonY,
                            endY = h
                        )
                    )

                    // Asphalt road trapezoid with realistic atmospheric depth & weather shading
                    val roadPath = Path().apply {
                        moveTo(cxTop - roadTopHalf, horizonY)
                        lineTo(cxTop + roadTopHalf, horizonY)
                        lineTo(cxBot + roadBotHalf, h)
                        lineTo(cxBot - roadBotHalf, h)
                        close()
                    }
                    drawPath(
                        roadPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                roadColor.copy(alpha = 0.88f),
                                roadColor,
                                Color(0xFF131722)
                            ),
                            startY = horizonY,
                            endY = h
                        )
                    )

                    // Wet glistening reflections & raindrop ripples on the asphalt when raining
                    drawWetRoadReflections(
                        horizonY = horizonY,
                        roadTopHalf = roadTopHalf,
                        roadBotHalf = roadBotHalf,
                        scrollOffset = state.scrollOffset,
                        rainIntensity = rainIntensity,
                        streetLightsAlpha = streetLightsAlpha,
                        weatherTimeSec = state.weatherTimeSec,
                        cameraShiftX = cameraShiftX
                    )

                    // Raised 3D concrete curbs along left and right avenue edges
                    val curbAlpha = lerpF(0.84f, 0.48f, nightFactor)
                    drawLine(
                        color = Color(0xFFECE9E2).copy(alpha = curbAlpha),
                        start = Offset(cxTop - roadTopHalf, horizonY),
                        end = Offset(cxBot - roadBotHalf, h),
                        strokeWidth = 5.5.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFF2B2F3A).copy(alpha = 0.55f),
                        start = Offset(cxTop - roadTopHalf + 2.dp.toPx(), horizonY),
                        end = Offset(cxBot - roadBotHalf + 3.dp.toPx(), h),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFFECE9E2).copy(alpha = curbAlpha),
                        start = Offset(cxTop + roadTopHalf, horizonY),
                        end = Offset(cxBot + roadBotHalf, h),
                        strokeWidth = 5.5.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFF2B2F3A).copy(alpha = 0.55f),
                        start = Offset(cxTop + roadTopHalf - 2.dp.toPx(), horizonY),
                        end = Offset(cxBot + roadBotHalf - 3.dp.toPx(), h),
                        strokeWidth = 2.dp.toPx()
                    )

                    // Perspective Scrolling Lane Dashes, Asphalt Expansion Seams & Sidewalk Slab Joints
                    // Strictly synced 1:1 to scrollOffset (exact same Z speed as approaching obstacles!)
                    val numSegments = 10
                    for (seg in 0 until numSegments) {
                        val z0 = Perspective3D.roadSegmentZ(seg, numSegments, state.scrollOffset)
                        val z1 = (z0 + 0.052f).coerceAtMost(1.12f)
                        val p0 = Perspective3D.depthProgress(z0)
                        val p1 = Perspective3D.depthProgress(z1)
                        val y0 = Perspective3D.groundYAt(p0, h)
                        val y1 = Perspective3D.groundYAt(p1, h)
                        val rh0 = Perspective3D.roadHalfWidthAt(p0, w)
                        val rh1 = Perspective3D.roadHalfWidthAt(p1, w)
                        val wh0 = Perspective3D.walkHalfWidthAt(p0, w)
                        val cx0 = w * 0.5f + cameraShiftX * (1f - p0 * 0.65f)
                        val cx1 = w * 0.5f + cameraShiftX * (1f - p1 * 0.65f)

                        // Subtle transverse asphalt seam band reinforcing forward surface flow
                        drawLine(
                            color = Color.White.copy(alpha = lerpF(0.02f, 0.08f, p0)),
                            start = Offset(cx0 - rh0 * 0.96f, y0),
                            end = Offset(cx0 + rh0 * 0.96f, y0),
                            strokeWidth = lerpF(0.7f, 2.2f, p0)
                        )

                        // Left & Right Lane Dividers (lanes 0 | 1 | 2) growing smoothly toward camera
                        for (divSign in listOf(-0.333f, 0.333f)) {
                            drawLine(
                                color = Color(0xFFF9E79F).copy(alpha = lerpF(0.24f, 0.94f, p0)),
                                start = Offset(cx0 + rh0 * divSign, y0),
                                end = Offset(cx1 + rh1 * divSign, y1),
                                strokeWidth = lerpF(1.3f, 7.8f, p0),
                                cap = StrokeCap.Round
                            )
                        }

                        // Concrete sidewalk slab joints
                        drawLine(
                            color = Color.Black.copy(alpha = lerpF(0.10f, 0.24f, p0)),
                            start = Offset(cx0 - wh0, y0),
                            end = Offset(cx0 - rh0, y0),
                            strokeWidth = lerpF(0.9f, 3.0f, p0)
                        )
                        drawLine(
                            color = Color.Black.copy(alpha = lerpF(0.10f, 0.24f, p0)),
                            start = Offset(cx0 + rh0, y0),
                            end = Offset(cx0 + wh0, y0),
                            strokeWidth = lerpF(0.9f, 3.0f, p0)
                        )
                    }

                    // Soft atmospheric distance haze right along the vanishing horizon band
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                skyBottom.copy(alpha = 0.42f),
                                Color.Transparent
                            ),
                            startY = horizonY - 4.dp.toPx(),
                            endY = horizonY + 42.dp.toPx()
                        ),
                        topLeft = Offset(0f, horizonY - 4.dp.toPx()),
                        size = Size(w, 46.dp.toPx())
                    )

                    // 4. Large, Realistic 2-Story 3D Suburban Houses, Yards, Trees & Streetlamps (back-to-front!)
                    // Continuous world-Z slot mapping: zero backward wrap snaps and stable architectural IDs!
                    val houseList = Perspective3D.houseSlotPositions(
                        houseSlots = 7,
                        scrollOffset = state.scrollOffset,
                        zMin = 0.04f,
                        zSpan = 1.10f
                    )

                    for ((zPos, seed) in houseList) {
                        if (zPos < 0.07f) continue
                        drawRealisticSuburbanLot3D(
                            isLeft = true,
                            zCenter = zPos,
                            theme = theme,
                            variant = seed,
                            cameraShiftX = cameraShiftX,
                            skyHazeColor = skyBottom,
                            streetLightsAlpha = streetLightsAlpha,
                            sunsetFactor = sunsetFactor,
                            nightFactor = nightFactor
                        )
                        drawRealisticSuburbanLot3D(
                            isLeft = false,
                            zCenter = zPos,
                            theme = theme,
                            variant = seed + 3,
                            cameraShiftX = cameraShiftX,
                            skyHazeColor = skyBottom,
                            streetLightsAlpha = streetLightsAlpha,
                            sunsetFactor = sunsetFactor,
                            nightFactor = nightFactor
                        )
                    }

                    // 5. Perspective 3D WiFi & Dead Zones projected onto the asphalt trapezoid
                    state.entities.forEach { entity ->
                        if (entity.type == EntityType.WIFI_ZONE || entity.type == EntityType.DEAD_ZONE) {
                            val zTop = (entity.y - entity.height * 0.5f).coerceIn(0.03f, 1.05f)
                            val zBot = (entity.y + entity.height * 0.5f).coerceIn(0.05f, 1.14f)
                            val pTop = Perspective3D.depthProgress(zTop)
                            val pBot = Perspective3D.depthProgress(zBot)
                            val yTop = Perspective3D.groundYAt(pTop, h)
                            val yBot = Perspective3D.groundYAt(pBot, h)
                            val rhTop = Perspective3D.roadHalfWidthAt(pTop, w)
                            val rhBot = Perspective3D.roadHalfWidthAt(pBot, w)
                            val cxTopZone = w * 0.5f + cameraShiftX * (1f - pTop * 0.65f)
                            val cxBotZone = w * 0.5f + cameraShiftX * (1f - pBot * 0.65f)

                            val laneLeftFrac = -1f + entity.lane * (2f / 3f) + 0.06f
                            val laneRightFrac = -1f + (entity.lane + 1) * (2f / 3f) - 0.06f

                            val zonePath = Path().apply {
                                moveTo(cxTopZone + rhTop * laneLeftFrac, yTop)
                                lineTo(cxTopZone + rhTop * laneRightFrac, yTop)
                                lineTo(cxBotZone + rhBot * laneRightFrac, yBot)
                                lineTo(cxBotZone + rhBot * laneLeftFrac, yBot)
                                close()
                            }

                            if (entity.type == EntityType.WIFI_ZONE) {
                                drawPath(
                                    zonePath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            WifiCyan.copy(alpha = 0.25f * wifiPulse),
                                            EnergyHigh.copy(alpha = 0.58f * wifiPulse),
                                            WifiCyan.copy(alpha = 0.30f * wifiPulse)
                                        ),
                                        startY = yTop,
                                        endY = yBot
                                    )
                                )
                                drawPath(
                                    zonePath,
                                    color = WifiCyan.copy(alpha = 0.92f),
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            } else {
                                drawPath(zonePath, color = Color(0xFF141824).copy(alpha = 0.85f))
                                drawPath(
                                    zonePath,
                                    color = EnergyLow.copy(alpha = 0.65f),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                    }

                    // Turbo Speed Streaks rushing along road edges during Speed Boost or Néstor's Coffee Boost
                    val isCoffeeTurbo = state.activeAbility == CharacterAbility.COFFEE_BOOST && state.activeAbilityRemainingSec > 0f
                    if (state.speedBoostSec > 0f || isCoffeeTurbo) {
                        for (s in 0..5) {
                            val sz = (((s / 6f) + state.scrollOffset * 2.4f) % 1f + 1f) % 1f
                            val p0 = Perspective3D.depthProgress(sz)
                            val p1 = Perspective3D.depthProgress((sz + 0.14f).coerceAtMost(1f))
                            val sy0 = Perspective3D.groundYAt(p0, h)
                            val sy1 = Perspective3D.groundYAt(p1, h)
                            val xSpread0 = Perspective3D.roadHalfWidthAt(p0, w) * 1.06f
                            val xSpread1 = Perspective3D.roadHalfWidthAt(p1, w) * 1.06f
                            val cx0 = w * 0.5f + cameraShiftX * (1f - p0 * 0.65f)
                            val cx1 = w * 0.5f + cameraShiftX * (1f - p1 * 0.65f)
                            val streakColor = if (isCoffeeTurbo) {
                                if (s % 2 == 0) MangoGold.copy(alpha = 0.72f) else Color(0xFFFF8F00).copy(alpha = 0.62f)
                            } else {
                                if (s % 2 == 0) MangoGold.copy(alpha = 0.65f) else WifiCyan.copy(alpha = 0.55f)
                            }
                            drawLine(
                                color = streakColor,
                                start = Offset(cx0 - xSpread0, sy0),
                                end = Offset(cx1 - xSpread1, sy1),
                                strokeWidth = lerpF(1.5f, 5.0f, p0)
                            )
                            drawLine(
                                color = streakColor,
                                start = Offset(cx0 + xSpread0, sy0),
                                end = Offset(cx1 + xSpread1, sy1),
                                strokeWidth = lerpF(1.5f, 5.0f, p0)
                            )
                        }
                    }

                    // Soft violet stealth border glow while Giuly's Stealth Mode is active
                    if (state.activeAbility == CharacterAbility.STEALTH_MODE && state.activeAbilityRemainingSec > 0f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFB388FF).copy(alpha = 0.16f * wifiPulse),
                                    Color.Transparent,
                                    Color(0xFFB388FF).copy(alpha = 0.22f * wifiPulse)
                                ),
                                startY = 0f,
                                endY = h
                            )
                        )
                    }

                    // Danger red vignette glow when Caro is draining energy
                    if (state.caroDrainingEnergy) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    EnergyLow.copy(alpha = 0.36f * wifiPulse)
                                ),
                                startY = h * 0.55f,
                                endY = h
                            )
                        )
                    }
                }

                // Layer 3A: Depth-sorted 3D Road Entities AHEAD of the runner (back-to-front occlusion!)
                val playerZ = 0.75f
                val sortedEntities = state.entities.sortedBy { it.y }
                sortedEntities.forEach { entity ->
                    if (entity.y in 0.05f..playerZ) {
                        val pt = Perspective3D.projectRoadPoint(
                            lane = entity.lane.toFloat(),
                            z = entity.y,
                            widthPx = widthPx,
                            heightPx = heightPx,
                            cameraShiftX = cameraShiftX
                        )
                        RoadEntity3DSprite(
                            entity = entity,
                            point = pt
                        )
                    }
                }

                // Layer 3B: Active 3D Runner seen FROM BEHIND (Subway Surfers third-person chase perspective!)
                val playerPt = Perspective3D.projectRoadPoint(
                    lane = state.playerVisualLane,
                    z = playerZ,
                    widthPx = widthPx,
                    heightPx = heightPx,
                    cameraShiftX = cameraShiftX
                )
                val invulnAlpha = if (state.invulnerableSec > 0f && ((state.invulnerableSec * 12).toInt() % 2 == 0)) 0.55f else 1f
                val runnerHeightDp = 150.dp

                Box(
                    modifier = Modifier
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                            val badgeBelowFeetPx = 18.dp.roundToPx()
                            layout(placeable.width, placeable.height) {
                                placeable.placeRelative(
                                    x = (playerPt.x - placeable.width * 0.5f).roundToInt(),
                                    y = (playerPt.y - placeable.height + badgeBelowFeetPx).roundToInt()
                                )
                            }
                        },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val runnerLoadout = state.loadoutFor(state.selectedRunner)
                        val isStealthActive = state.activeAbility == CharacterAbility.STEALTH_MODE && state.activeAbilityRemainingSec > 0f
                        val isMagnetActive = state.activeAbility == CharacterAbility.WIFI_MAGNET && state.activeAbilityRemainingSec > 0f
                        val isCoffeeActive = state.activeAbility == CharacterAbility.COFFEE_BOOST && state.activeAbilityRemainingSec > 0f
                        val activeVehUpgrades = state.activeVehicleState.vehicle?.let { state.vehicleUpgradeFor(it) }
                        VehicleRunner3DComposite(
                            character = state.selectedRunner,
                            runPhase = state.runAnimPhase,
                            height = runnerHeightDp,
                            vehicleState = state.activeVehicleState,
                            vehicleUpgrades = activeVehUpgrades,
                            leanTilt = state.playerLaneTilt,
                            holdingPhone = true,
                            inWifiZone = state.inWifiZone,
                            warningAura = state.caroDrainingEnergy,
                            speedBoostActive = state.speedBoostSec > 0f || isCoffeeActive,
                            shieldActive = state.shieldSec > 0f,
                            stealthActive = isStealthActive,
                            coffeeBoostActive = isCoffeeActive,
                            wifiMagnetActive = isMagnetActive,
                            outfitStyle = runnerLoadout.outfit,
                            accessoryStyle = runnerLoadout.accessory,
                            showDust = true,
                            jumpHeight = state.playerJumpHeight,
                            isSliding = state.playerSlideSec > 0f,
                            chasePerspective = true,
                            isHitReacting = state.playerHitReactionSec > 0f,
                            isCelebrating = state.playerCelebrateSec > 0f,
                            isDodging = state.playerDodgeSec > 0f,
                            visualAlpha = invulnAlpha
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = state.selectedRunner.accentColor,
                            shadowElevation = 4.dp
                        ) {
                            val badgeVehicleEmoji = if (state.isVehicleRidingOrTransitioning) {
                                "${state.activeVehicleState.vehicle?.emoji.orEmpty()} "
                            } else {
                                ""
                            }
                            Text(
                                text = "$badgeVehicleEmoji${state.selectedRunner.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                // Layer 3C: Road Entities that just passed BEHIND the runner (authentic 3D foreground occlusion!)
                sortedEntities.forEach { entity ->
                    if (entity.y > playerZ) {
                        val pt = Perspective3D.projectRoadPoint(
                            lane = entity.lane.toFloat(),
                            z = entity.y,
                            widthPx = widthPx,
                            heightPx = heightPx,
                            cameraShiftX = cameraShiftX
                        )
                        RoadEntity3DSprite(
                            entity = entity,
                            point = pt
                        )
                    }
                }

                // Layer 3D: Active 3D Chaser seen FROM BEHIND pursuing right on the runner's heels!
                val activeChaser = state.activeChaser
                val caroCloseness = (1f - state.caroDistance / 100f).coerceIn(0f, 1f)
                val caroZ = (0.99f - caroCloseness * 0.135f).coerceIn(0.855f, 0.99f)
                val caroPt = Perspective3D.projectRoadPoint(
                    lane = state.caroVisualLane,
                    z = caroZ,
                    widthPx = widthPx,
                    heightPx = heightPx,
                    cameraShiftX = cameraShiftX
                )
                val caroHeightDp = (138f + caroCloseness * 22f).dp

                Box(
                    modifier = Modifier
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                            val footPaddingPx = (caroHeightDp * 0.07f).roundToPx()
                            layout(placeable.width, placeable.height) {
                                placeable.placeRelative(
                                    x = (caroPt.x - placeable.width * 0.5f).roundToInt(),
                                    y = (caroPt.y - placeable.height + footPaddingPx).roundToInt()
                                )
                            }
                        }
                        .testTag("active_chaser_${activeChaser.id}"),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.5.dp, activeChaser.accentColor),
                            shadowElevation = 5.dp
                        ) {
                            Text(
                                text = state.caroQuote,
                                style = MaterialTheme.typography.labelSmall,
                                color = activeChaser.accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        val caroLoadout = state.loadoutFor(FamilyCharacter.CARO)
                        AnimatedChaserFigure(
                            chaser = activeChaser,
                            runPhase = state.runAnimPhase * 1.18f + 1.2f,
                            height = caroHeightDp,
                            leanTilt = (state.playerVisualLane - state.caroVisualLane).coerceIn(-0.6f, 0.6f),
                            warningAura = state.caroDrainingEnergy,
                            isFrustrated = state.chaserFrustratedSec > 0f,
                            isSurging = state.chaserSurgeSec > 0f,
                            entranceProgress = state.chaserEntranceProgress,
                            caroOutfitStyle = caroLoadout.outfit,
                            caroAccessoryStyle = caroLoadout.accessory,
                            showDust = true,
                            chasePerspective = true
                        )
                    }
                }

                // Layer 4: 3D Perspective Particle Emissions synced to the low-angle camera!
                if (state.particles.isNotEmpty()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawParticles3D(state.particles, cameraShiftX = cameraShiftX)
                    }
                }

                // Foreground 3D Atmospheric Weather Overlay + Radial Speed Lines & Floating Motes!
                val isCoffeeTurboOverlay = state.activeAbility == CharacterAbility.COFFEE_BOOST && state.activeAbilityRemainingSec > 0f
                val speedIntensity = when {
                    state.speedBoostSec > 0f || isCoffeeTurboOverlay -> 0.95f
                    state.isVehicleRidingOrTransitioning -> 0.74f
                    state.chaserSurgeSec > 0f || state.caroDrainingEnergy -> 0.62f
                    state.inWifiZone -> 0.48f
                    else -> (0.22f + (state.level - 1) * 0.07f).coerceIn(0.22f, 0.48f)
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawSpeedLinesAndAmbientMotes(
                        timeSec = state.weatherTimeSec,
                        speedIntensity = speedIntensity,
                        nightFactor = nightFactor,
                        sunsetFactor = sunsetFactor,
                        accentColor = if (state.chaserSurgeSec > 0f) activeChaser.accentColor else WifiCyan
                    )
                    drawWeatherAtmosphereOverlay(
                        horizonY = Perspective3D.horizonY(size.height),
                        rainIntensity = rainIntensity,
                        nightFactor = nightFactor,
                        sunsetFactor = sunsetFactor,
                        lightningFlash = state.lightningFlash,
                        weatherTimeSec = state.weatherTimeSec
                    )
                }

                // Floating 3D feedback toasts
                state.toasts.forEach { toast ->
                    val pt = Perspective3D.projectRoadPoint(
                        lane = toast.lane.toFloat(),
                        z = toast.y.coerceIn(0.18f, 0.96f),
                        widthPx = widthPx,
                        heightPx = heightPx,
                        cameraShiftX = cameraShiftX
                    )
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (pt.x - 68.dp.toPx()).roundToInt(),
                                    y = (pt.y - 42.dp.toPx()).roundToInt()
                                )
                            }
                            .width(136.dp)
                            .alpha(toast.life.coerceIn(0f, 1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ArcadeIndigoDark.copy(alpha = 0.88f),
                            border = BorderStroke(1.5.dp, toast.color),
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = toast.text,
                                style = MaterialTheme.typography.labelMedium,
                                color = toast.color,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Level-Up Celebration Banner
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.levelBannerText != null,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MangoGold,
                        shadowElevation = 8.dp,
                        border = BorderStroke(2.dp, Color.White)
                    ) {
                        Text(
                            text = state.levelBannerText.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            color = ArcadeIndigoDark,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                }

                // Comic Voice Reaction Speech Bubble (Nestor, Caro, Giuly, Ludma)
                VoiceReactionBubble(
                    bubble = state.activeVoiceBubble,
                    voicesEnabled = state.voicesEnabled,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(
                            top = if (state.levelBannerText != null) 58.dp else 10.dp,
                            start = 12.dp,
                            end = 12.dp
                        )
                )

                // Brief Startup Swipe & Tap Gesture Guide Pill (fades out automatically)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.gestureHintSec > 0f,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 96.dp, end = 104.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ArcadeIndigoDark.copy(alpha = 0.86f),
                        border = BorderStroke(1.2.dp, WifiCyan.copy(alpha = 0.72f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.testTag("gesture_hint_pill")
                    ) {
                        Text(
                            text = "⬅️➡️ Carril · ⬆️ Saltar · ⬇️ Deslizar · 🛴 Vehículo · 👆 Poder",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Active Chaser Special Ability Banner (Régimen Estricto / Tarea Urgente / Control Parental)
                ChaserAbilityActiveBanner(
                    ability = state.activeChaserAbility,
                    remainingSec = state.chaserAbilityRemainingSec,
                    runnerBlockedSec = state.runnerAbilityBlockedSec,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 10.dp, top = if (state.levelBannerText != null) 58.dp else 10.dp)
                )

                // Caro's strictly IN-GAME fictional notification stack
                CaroInGameNotificationsStack(
                    notifications = state.caroNotifications,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = if (state.levelBannerText != null) 62.dp else 12.dp)
                )

                // Floating Circular Exclusive Escape Vehicle Button (bottom-left edge of playfield)
                state.selectedVehicle?.let { vehicle ->
                    val vehUpgrades = state.vehicleUpgradeFor(vehicle)
                    VehicleControlButton(
                        vehicle = vehicle,
                        upgrades = vehUpgrades,
                        vehicleState = state.activeVehicleState,
                        cooldownRemainingSec = state.selectedVehicleCooldownSec,
                        pulse = wifiPulse,
                        onClick = onActivateOrDismountVehicle,
                        buttonSizeDp = controlSize.floatingActionDp,
                        enabled = controlsEnabled,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 12.dp, bottom = 12.dp)
                    )
                }

                // Floating Circular Active Ability Button (bottom-right edge of playfield)
                state.selectedAbility?.let { ability ->
                    ActiveAbilityButton(
                        ability = ability,
                        isActive = state.isSelectedAbilityActive,
                        activeRemainingSec = state.activeAbilityRemainingSec,
                        cooldownRemainingSec = state.selectedAbilityCooldownSec,
                        isBlockedByCaro = state.isRunnerAbilityBlockedByCaro,
                        blockedRemainingSec = state.runnerAbilityBlockedSec,
                        pulse = wifiPulse,
                        onClick = onActivateAbility,
                        buttonSizeDp = controlSize.floatingActionDp,
                        controlsEnabled = controlsEnabled,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 12.dp, bottom = 12.dp)
                    )
                }

                // Final Boss Dramatic Intro Presentation Overlay
                BossIntroCinematicOverlay(
                    bossState = state.bossState,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Ergonomic Split Bottom Control Dock:
        // Left Thumb: Lateral Lane Arrows (◀ ▶) | Center: Safe Home Shelter | Right Thumb: Jump (⬆️) & Slide (⬇️)
        Surface(
            color = ArcadeIndigoDark,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ergonomic_control_dock")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                val isNarrowScreen = maxWidth < 360.dp
                val btnSize = if (isNarrowScreen) minOf(controlSize.primaryButtonDp, 50).dp else controlSize.primaryButtonDp.dp
                val btnGap = if (isNarrowScreen) 6.dp else controlSize.buttonSpacingDp.dp
                val iconSize = if (isNarrowScreen) 24.dp else 28.dp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // LEFT CLUSTER: Lateral Movement Controls (◀ / ▶) side-by-side for left thumb
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(btnGap),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("left_movement_controls")
                    ) {
                        Button(
                            onClick = onMoveLeft,
                            enabled = controlsEnabled,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcadeIndigo,
                                contentColor = Color.White,
                                disabledContainerColor = ArcadeIndigo.copy(alpha = 0.45f),
                                disabledContentColor = Color.White.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(1.5.dp, WifiCyan.copy(alpha = if (controlsEnabled) 0.72f else 0.25f)),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .height(btnSize)
                                .widthIn(min = btnSize)
                                .testTag("move_left_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = stringResource(id = R.string.cd_move_left),
                                modifier = Modifier.size(iconSize)
                            )
                        }

                        Button(
                            onClick = onMoveRight,
                            enabled = controlsEnabled,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcadeIndigo,
                                contentColor = Color.White,
                                disabledContainerColor = ArcadeIndigo.copy(alpha = 0.45f),
                                disabledContentColor = Color.White.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(1.5.dp, WifiCyan.copy(alpha = if (controlsEnabled) 0.72f else 0.25f)),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .height(btnSize)
                                .widthIn(min = btnSize)
                                .testTag("move_right_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = stringResource(id = R.string.cd_move_right),
                                modifier = Modifier.size(iconSize)
                            )
                        }
                    }

                    // CENTER UTILITY: Home Shelter Recharge Button (safely separated from steering & jump/slide)
                    val lowEnergyUrgent = state.energy < 55f && state.homeVisitsAvailable > 0
                    Button(
                        onClick = onEnterHomeShelter,
                        enabled = controlsEnabled && state.homeVisitsAvailable > 0,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (lowEnergyUrgent) MangoGold else WifiCyan,
                            contentColor = ArcadeIndigoDark,
                            disabledContainerColor = Color.White.copy(alpha = 0.14f),
                            disabledContentColor = Color.White.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(horizontal = if (isNarrowScreen) 8.dp else 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("home_shelter_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = "Entrar a casa a recargar energía",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Casa (${state.homeVisitsAvailable})",
                                fontSize = if (isNarrowScreen) 9.5.sp else 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }

                    // RIGHT CLUSTER: Dedicated Jump (⬆️) & Slide (⬇️) Action Buttons for right thumb
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(btnGap),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("right_action_controls")
                    ) {
                        Button(
                            onClick = onSlide,
                            enabled = controlsEnabled,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4A1936),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF4A1936).copy(alpha = 0.40f),
                                disabledContentColor = Color.White.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(1.8.dp, SunsetCoral.copy(alpha = if (controlsEnabled) 0.90f else 0.30f)),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .height(btnSize)
                                .widthIn(min = btnSize)
                                .testTag("slide_button")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Deslizarse debajo de obstáculos altos",
                                    tint = SunsetCoral,
                                    modifier = Modifier.size(iconSize - 2.dp)
                                )
                                Text(
                                    text = "BAJAR",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        Button(
                            onClick = onJump,
                            enabled = controlsEnabled,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0E3E3B),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF0E3E3B).copy(alpha = 0.40f),
                                disabledContentColor = Color.White.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(1.8.dp, EnergyHigh.copy(alpha = if (controlsEnabled) 0.92f else 0.30f)),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .height(btnSize)
                                .widthIn(min = btnSize)
                                .testTag("jump_button")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Saltar obstáculos bajos",
                                    tint = EnergyHigh,
                                    modifier = Modifier.size(iconSize - 2.dp)
                                )
                                Text(
                                    text = "SALTAR",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Smart-Pause Full-Screen Question Challenge Modal (rendered ABOVE all HUD & race controls)
    QuestionChallengeModalOverlay(
        challenge = state.activeQuickChallenge,
        phase = state.phase,
        onSelectOption = onAnswerQuickChallenge,
        onContinueNow = onContinueAfterQuestionFeedback,
        modifier = Modifier.fillMaxSize()
    )

    // Brief Safe Transition Overlay after closing a Question Challenge (GamePhase.RESUMING)
    ResumingCountdownOverlay(
        phase = state.phase,
        remainingSec = state.resumingCountdownSec,
        modifier = Modifier.fillMaxSize()
    )
    }
}

private fun DrawScope.drawSoftCloud(
    center: Offset,
    radius: Float,
    nightFactor: Float,
    stormy: Boolean,
    sunsetFactor: Float
) {
    val cloudColor = when {
        stormy -> Color(0xFF2B354A).copy(alpha = 0.72f)
        nightFactor > 0.55f -> Color(0xFF3A456A).copy(alpha = 0.45f)
        sunsetFactor > 0.45f -> Color(0xFFFFC196).copy(alpha = 0.72f)
        else -> Color.White.copy(alpha = 0.80f)
    }
    drawCircle(color = cloudColor, radius = radius * 0.75f, center = Offset(center.x - radius * 0.65f, center.y + radius * 0.1f))
    drawCircle(color = cloudColor, radius = radius, center = center)
    drawCircle(color = cloudColor, radius = radius * 0.72f, center = Offset(center.x + radius * 0.68f, center.y + radius * 0.12f))
}

@Composable
private fun RoadEntity3DSprite(
    entity: RoadEntity,
    point: PerspectivePoint
) {
    val itemScale = point.scale.coerceIn(0.18f, 1.24f)

    when (entity.type) {
        EntityType.WIFI_ZONE -> {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (point.x - 42.dp.toPx()).roundToInt(),
                            y = (point.y - 18.dp.toPx()).roundToInt()
                        )
                    }
                    .scale(itemScale)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ArcadeIndigoDark.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, WifiCyan),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = WifiCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = entity.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = WifiCyan,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        EntityType.DEAD_ZONE -> {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (point.x - 42.dp.toPx()).roundToInt(),
                            y = (point.y - 15.dp.toPx()).roundToInt()
                        )
                    }
                    .scale(itemScale)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, EnergyLow)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SignalWifiOff,
                            contentDescription = null,
                            tint = EnergyLow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Sin Señal",
                            style = MaterialTheme.typography.labelSmall,
                            color = EnergyLow
                        )
                    }
                }
            }
        }

        EntityType.PHONE, EntityType.GOLDEN_PHONE -> {
            val isGold = entity.type == EntityType.GOLDEN_PHONE
            val badgeColor = if (isGold) MangoGold else WifiCyan
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (point.x - 27.dp.toPx()).roundToInt(),
                            y = (point.y - 34.dp.toPx()).roundToInt()
                        )
                    }
                    .scale(itemScale),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isGold) Color(0xFF4A3100) else ArcadeIndigo,
                        border = BorderStroke(2.5.dp, badgeColor),
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Smartphone,
                                contentDescription = entity.label,
                                tint = badgeColor,
                                modifier = Modifier.size(27.dp)
                            )
                            Text(
                                text = if (isGold) "5G★" else "+1",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    // Contact shadow on asphalt
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(width = 36.dp, height = 7.dp)
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    )
                }
            }
        }

        EntityType.CHORE_OBSTACLE -> {
            val highBg = when (entity.obstacleTheme) {
                ObstacleTheme.NUTRITION_SNACK -> Color(0xFF880E4F)
                ObstacleTheme.NUTRITION_FITNESS -> Color(0xFF00695C)
                ObstacleTheme.SCHOOL_HOMEWORK -> Color(0xFF283593)
                ObstacleTheme.DIGITAL_DISTRACTION -> Color(0xFF880E4F)
                ObstacleTheme.FAMILY_CHORE -> Color(0xFF7B1FA2)
            }
            val highBorder = when (entity.obstacleTheme) {
                ObstacleTheme.NUTRITION_SNACK -> Color(0xFFFF80AB)
                ObstacleTheme.NUTRITION_FITNESS -> Color(0xFF69F0AE)
                ObstacleTheme.SCHOOL_HOMEWORK -> Color(0xFFFFB74D)
                ObstacleTheme.DIGITAL_DISTRACTION -> Color(0xFFFF4081)
                ObstacleTheme.FAMILY_CHORE -> WifiCyan
            }
            val lowBg = when (entity.obstacleTheme) {
                ObstacleTheme.NUTRITION_SNACK -> Color(0xFFAD1457)
                ObstacleTheme.NUTRITION_FITNESS -> Color(0xFF00796B)
                ObstacleTheme.SCHOOL_HOMEWORK -> Color(0xFFBF360C)
                ObstacleTheme.DIGITAL_DISTRACTION -> Color(0xFFC2185B)
                ObstacleTheme.FAMILY_CHORE -> Color(0xFFB71C1C)
            }
            val lowBorder = when (entity.obstacleTheme) {
                ObstacleTheme.NUTRITION_SNACK -> Color(0xFFFFD54F)
                ObstacleTheme.NUTRITION_FITNESS -> Color(0xFF69F0AE)
                ObstacleTheme.SCHOOL_HOMEWORK -> Color(0xFFFFD54F)
                ObstacleTheme.DIGITAL_DISTRACTION -> MangoGold
                ObstacleTheme.FAMILY_CHORE -> MangoGold
            }
            val badgeEmoji = entity.obstacleEmoji.ifEmpty { "⚠️" }

            if (entity.isHighObstacle) {
                // Overhead Street Barrier Gantry (clear gap underneath to slide through!)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (point.x - 54.dp.toPx()).roundToInt(),
                                y = (point.y - 76.dp.toPx()).roundToInt()
                            )
                        }
                        .scale(itemScale)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = highBg,
                            border = BorderStroke(2.dp, highBorder),
                            shadowElevation = 10.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = badgeEmoji,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = entity.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = "⬇️ DESLIZA",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = highBorder
                                )
                            }
                        }
                        // Two vertical support posts framing the open crawl/slide clearance underneath
                        Row(
                            modifier = Modifier.width(86.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(34.dp)
                                    .background(Color(0xFF263238))
                            )
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(34.dp)
                                    .background(Color(0xFF263238))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 86.dp, height = 6.dp)
                                .background(Color.Black.copy(alpha = 0.36f), CircleShape)
                        )
                    }
                }
            } else {
                // Low Ground Street Hurdle (swipe up to jump cleanly over!)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (point.x - 50.dp.toPx()).roundToInt(),
                                y = (point.y - 38.dp.toPx()).roundToInt()
                            )
                        }
                        .scale(itemScale)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = lowBg,
                            border = BorderStroke(2.dp, lowBorder),
                            shadowElevation = 8.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = badgeEmoji,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = entity.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = "⬆️ SALTA",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = lowBorder
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(width = 66.dp, height = 7.dp)
                                .background(Color.Black.copy(alpha = 0.42f), CircleShape)
                        )
                    }
                }
            }
        }

        EntityType.HOME_PORTAL -> {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (point.x - 48.dp.toPx()).roundToInt(),
                            y = (point.y - 32.dp.toPx()).roundToInt()
                        )
                    }
                    .scale(itemScale)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF4A2511),
                    border = BorderStroke(2.5.dp, MangoGold),
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = MangoGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "CASA",
                                style = MaterialTheme.typography.labelSmall,
                                color = MangoGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Cama/TV",
                                fontSize = 10.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        EntityType.ALLY_BOOST -> {
            val ally = entity.allyCharacter ?: FamilyCharacter.NESTOR
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (point.x - 28.dp.toPx()).roundToInt(),
                            y = (point.y - 34.dp.toPx()).roundToInt()
                        )
                    }
                    .scale(itemScale)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    CharacterAvatar(
                        character = ally,
                        size = 54.dp,
                        borderWidth = 2.5.dp,
                        borderColor = EnergyHigh,
                        glowingWifi = true
                    )
                    Surface(
                        shape = CircleShape,
                        color = EnergyHigh,
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.BatteryChargingFull,
                                contentDescription = null,
                                tint = ArcadeIndigoDark,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        EntityType.SPEED_BOOST -> {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (point.x - 30.dp.toPx()).roundToInt(),
                            y = (point.y - 36.dp.toPx()).roundToInt()
                        )
                    }
                    .scale(itemScale),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF5A2500),
                        border = BorderStroke(3.dp, MangoGold),
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(58.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Turbo Velocidad",
                                tint = MangoGold,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "TURBO",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(width = 40.dp, height = 7.dp)
                            .background(Color.Black.copy(alpha = 0.42f), CircleShape)
                    )
                }
            }
        }

        EntityType.SHIELD_ITEM -> {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (point.x - 30.dp.toPx()).roundToInt(),
                            y = (point.y - 36.dp.toPx()).roundToInt()
                        )
                    }
                    .scale(itemScale),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF0B2C52),
                        border = BorderStroke(3.dp, WifiCyan),
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(58.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Escudo Anti-Caro",
                                tint = WifiCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "ESCUDO",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(width = 40.dp, height = 7.dp)
                            .background(Color.Black.copy(alpha = 0.42f), CircleShape)
                    )
                }
            }
        }

        EntityType.HYDRATION_PICKUP -> {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (point.x - 30.dp.toPx()).roundToInt(),
                            y = (point.y - 36.dp.toPx()).roundToInt()
                        )
                    }
                    .scale(itemScale),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF004D40),
                        border = BorderStroke(3.dp, Color(0xFF69F0AE)),
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(58.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = entity.obstacleEmoji.ifEmpty { "💧" },
                                fontSize = 22.sp
                            )
                            Text(
                                text = "+⚡",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF69F0AE)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(width = 40.dp, height = 7.dp)
                            .background(Color.Black.copy(alpha = 0.42f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveAbilityButton(
    ability: CharacterAbility,
    isActive: Boolean,
    activeRemainingSec: Float,
    cooldownRemainingSec: Float,
    isBlockedByCaro: Boolean = false,
    blockedRemainingSec: Float = 0f,
    pulse: Float,
    onClick: () -> Unit,
    buttonSizeDp: Int = 72,
    controlsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isReady = !isActive && !isBlockedByCaro && cooldownRemainingSec <= 0.05f
    val progress = when {
        isBlockedByCaro -> 0f
        isActive -> (activeRemainingSec / ability.durationSec).coerceIn(0f, 1f)
        isReady -> 1f
        else -> (1f - cooldownRemainingSec / ability.cooldownSec).coerceIn(0f, 1f)
    }

    val statusDescription = when {
        isBlockedByCaro -> "${ability.displayName} bloqueado temporalmente por Control Parental en el juego"
        isActive -> "${ability.displayName} activo, quedan ${String.format(Locale.US, "%.1f", activeRemainingSec)} segundos"
        isReady -> "Activar ${ability.displayName}, habilidad lista"
        else -> "${ability.displayName} recargando, ${ceil(cooldownRemainingSec).toInt()} segundos restantes"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size((buttonSizeDp + 10).dp)
        ) {
            // Pulsing halo glow when ready or active
            if (isReady || isActive) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val glowR = (size.minDimension * 0.5f).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ability.accentColor.copy(alpha = if (isActive) 0.48f else 0.34f * pulse),
                                Color.Transparent
                            ),
                            center = center,
                            radius = glowR
                        ),
                        radius = glowR
                    )
                }
            }

            Surface(
                onClick = onClick,
                enabled = controlsEnabled && (isReady || isBlockedByCaro),
                shape = CircleShape,
                color = when {
                    isBlockedByCaro -> Color(0xFF4A0E2E).copy(alpha = 0.92f)
                    isActive -> ability.accentColor.copy(alpha = 0.32f)
                    isReady -> ArcadeIndigoDark.copy(alpha = 0.94f)
                    else -> ArcadeIndigoDark.copy(alpha = 0.84f)
                },
                shadowElevation = if (isReady || isActive) 10.dp else 4.dp,
                modifier = Modifier
                    .size(buttonSizeDp.dp)
                    .scale(if (isReady && controlsEnabled) lerpF(0.97f, 1.04f, pulse) else 1f)
                    .testTag("activate_ability_button")
                    .semantics { contentDescription = statusDescription }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Radial Cooldown / Active Duration Meter Ring
                    Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                        val strokePx = 4.5.dp.toPx()
                        val inset = strokePx * 0.5f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        val arcTopLeft = Offset(inset, inset)

                        // Track background ring
                        drawArc(
                            color = if (isBlockedByCaro) SunsetCoral.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        // Progress arc (drains while active, fills up while cooling down, full glow when ready)
                        drawArc(
                            color = when {
                                isActive -> Color.White
                                isReady -> ability.accentColor
                                else -> ability.accentColor.copy(alpha = 0.85f)
                            },
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isBlockedByCaro) "🔒" else ability.emoji,
                            fontSize = 22.sp,
                            modifier = Modifier.alpha(if (isReady || isActive || isBlockedByCaro) 1f else 0.45f)
                        )
                        Text(
                            text = when {
                                isBlockedByCaro -> "${ceil(blockedRemainingSec).toInt()}s"
                                isActive -> "${String.format(Locale.US, "%.1f", activeRemainingSec)}s"
                                isReady -> ability.shortButtonLabel
                                else -> "${ceil(cooldownRemainingSec).toInt()}s"
                            },
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when {
                                isBlockedByCaro -> SunsetCoral
                                isActive -> Color.White
                                isReady -> ability.accentColor
                                else -> Color.White.copy(alpha = 0.85f)
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Compact status badge below button ("🔒 BLOQ" / "¡LISTO!" / "ACTIVO" / "RECARGA")
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = when {
                isBlockedByCaro -> SunsetCoral
                isActive -> ability.accentColor
                isReady -> ability.accentColor
                else -> ArcadeIndigoDark.copy(alpha = 0.85f)
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (isReady || isActive || isBlockedByCaro) Color.White.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.25f)
            )
        ) {
            Text(
                text = when {
                    isBlockedByCaro -> "🔒 BLOQ"
                    isActive -> "ACTIVO"
                    isReady -> "¡LISTO!"
                    else -> ability.shortButtonLabel
                },
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isBlockedByCaro) Color.White else if (isReady || isActive) ArcadeIndigoDark else Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
            )
        }
    }
}
