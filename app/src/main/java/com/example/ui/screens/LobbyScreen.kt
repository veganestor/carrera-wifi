package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.CharacterAbility
import com.example.game.ChaserType
import com.example.game.ControlSizeMode
import com.example.game.FamilyCharacter
import com.example.game.GameDifficulty
import com.example.game.GameRunMode
import com.example.game.GameUiState
import com.example.game.WeatherPreference
import com.example.ui.components.AnimatedRunnerFigure
import com.example.ui.components.ChaserCampaignLobbySection
import com.example.ui.components.DifficultySelectionModal
import com.example.ui.components.LobbyDifficultyAndControlsSection
import com.example.ui.components.VoiceReactionBubble
import com.example.ui.theme.ArcadeIndigo
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan
import kotlin.math.PI

@Composable
fun LobbyScreen(
    state: GameUiState,
    onSelectRunner: (FamilyCharacter) -> Unit,
    onSelectChaser: (ChaserType) -> Unit = {},
    onSelectRunMode: (GameRunMode) -> Unit = {},
    onSelectCampaignStage: (ChaserType, Int) -> Unit = { _, _ -> },
    onStartBossBattle: (ChaserType) -> Unit = {},
    onSelectWeather: (WeatherPreference) -> Unit,
    onStartGame: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenMissions: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVoices: () -> Unit,
    onSelectDifficulty: (GameDifficulty) -> Unit = {},
    onOpenDifficultyModal: () -> Unit = {},
    onDismissDifficultyModal: () -> Unit = {},
    onConfirmDifficultyAndStart: (GameDifficulty) -> Unit = {},
    onSelectControlSize: (ControlSizeMode) -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "lobby_preview_run")
    val previewPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lobby_stride"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF141B34),
                        ArcadeIndigo,
                        Color(0xFF131932)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Realistic 3D Suburban Neighborhood Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_suburbs_hero_1797782312283),
                        contentDescription = stringResource(id = R.string.cd_city_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF101528).copy(alpha = 0.60f),
                                        Color.Transparent,
                                        Color(0xFF141B34).copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )

                    // Top bar with Record pill + Music & SFX toggles
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ArcadeIndigoDark.copy(alpha = 0.84f),
                                border = BorderStroke(1.dp, MangoGold.copy(alpha = 0.75f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = MangoGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${state.bestScore}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }

                            Surface(
                                onClick = onOpenShop,
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF4A3100).copy(alpha = 0.90f),
                                border = BorderStroke(1.5.dp, MangoGold),
                                modifier = Modifier.testTag("lobby_coins_pill")
                            ) {
                                Text(
                                    text = "${state.coins} 🪙",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MangoGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = ArcadeIndigoDark.copy(alpha = 0.84f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                IconButton(
                                    onClick = onToggleVoices,
                                    modifier = Modifier.testTag("lobby_voice_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (state.voicesEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                                        contentDescription = "Alternar voces y frases divertidas",
                                        tint = if (state.voicesEnabled) EnergyHigh else Color.White.copy(alpha = 0.55f)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = ArcadeIndigoDark.copy(alpha = 0.84f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                IconButton(
                                    onClick = onToggleMusic,
                                    modifier = Modifier.testTag("lobby_music_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (state.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                        contentDescription = "Alternar música de fondo",
                                        tint = if (state.musicEnabled) MangoGold else Color.White.copy(alpha = 0.55f)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = ArcadeIndigoDark.copy(alpha = 0.84f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                IconButton(
                                    onClick = onToggleSound,
                                    modifier = Modifier.testTag("lobby_sound_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (state.soundEnabled) {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeOff
                                        },
                                        contentDescription = stringResource(id = R.string.cd_sound_toggle),
                                        tint = if (state.soundEnabled) WifiCyan else Color.White.copy(alpha = 0.55f)
                                    )
                                }
                            }
                        }
                    }

                    // Title + Live Animated 3D Runner Preview on the Suburban Street!
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = WifiCyan
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Wifi,
                                        contentDescription = null,
                                        tint = ArcadeIndigoDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "3D SUBURBIOS · FAMILIA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArcadeIndigoDark,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(id = R.string.game_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WifiCyan
                            )
                        }

                        // Live moving 3D preview of the selected character with equipped cosmetics!
                        val runnerLoadout = state.loadoutFor(state.selectedRunner)
                        AnimatedRunnerFigure(
                            character = state.selectedRunner,
                            runPhase = previewPhase,
                            height = 106.dp,
                            holdingPhone = true,
                            inWifiZone = true,
                            outfitStyle = runnerLoadout.outfit,
                            accessoryStyle = runnerLoadout.accessory,
                            showDust = true
                        )
                    }
                }

                // Daily Missions & Achievements Quick-Access Card
                val claimableCount = state.totalClaimableRewardsCount
                val dailyDoneCount = state.dailyMissions.count { it.isCompleted }
                Card(
                    onClick = onOpenMissions,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (claimableCount > 0) {
                            EnergyHigh.copy(alpha = 0.20f)
                        } else {
                            WifiCyan.copy(alpha = 0.14f)
                        }
                    ),
                    border = BorderStroke(
                        width = if (claimableCount > 0) 2.dp else 1.2.dp,
                        color = if (claimableCount > 0) EnergyHigh else WifiCyan.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("lobby_open_missions_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (claimableCount > 0) EnergyHigh else MangoGold.copy(alpha = 0.24f),
                                border = BorderStroke(1.5.dp, if (claimableCount > 0) Color.White else MangoGold),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = if (claimableCount > 0) ArcadeIndigoDark else MangoGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Misiones Diarias y Logros",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (claimableCount > 0) {
                                        "¡Tienes $claimableCount premio${if (claimableCount > 1) "s" else ""} listo${if (claimableCount > 1) "s" else ""} para reclamar!"
                                    } else {
                                        "Hoy: $dailyDoneCount/${state.dailyMissions.size} misiones · Gana 🪙 y trajes exclusivos"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (claimableCount > 0) EnergyHigh else Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (claimableCount > 0) SunsetCoral else WifiCyan
                        ) {
                            Text(
                                text = if (claimableCount > 0) "🎁 +$claimableCount" else "VER",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (claimableCount > 0) Color.White else ArcadeIndigoDark,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Runner Selection Section (Giuly, Ludma, Nestor)
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.choose_runner_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Puedes cambiar entre Giuly, Ludma y Nestor en plena corrida por el barrio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.74f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FamilyCharacter.playableRunners.forEach { character ->
                            RunnerSelectionCard(
                                character = character,
                                selected = state.selectedRunner == character,
                                onClick = { onSelectRunner(character) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val selectedAbility = CharacterAbility.forCharacter(state.selectedRunner)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = state.selectedRunner.accentColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, state.selectedRunner.accentColor.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = state.selectedRunner.accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${state.selectedRunner.displayName} (${state.selectedRunner.roleLabel}) — ${state.selectedRunner.perkLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = state.selectedRunner.bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f)
                                    )
                                }
                            }

                            if (selectedAbility != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ArcadeIndigoDark.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, selectedAbility.accentColor.copy(alpha = 0.75f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("lobby_ability_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = selectedAbility.accentColor.copy(alpha = 0.24f),
                                            border = BorderStroke(1.5.dp, selectedAbility.accentColor),
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(text = selectedAbility.emoji)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Poder Activo: ${selectedAbility.displayName}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = selectedAbility.accentColor,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                                Text(
                                                    text = "⏱ ${selectedAbility.cooldownSec.toInt()}s",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.78f),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = selectedAbility.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.88f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Difficulty Level (Fácil / Normal / Difícil) & Ergonomic Control Size Selector
                LobbyDifficultyAndControlsSection(
                    selectedDifficulty = state.selectedDifficulty,
                    controlSizeMode = state.controlSizeMode,
                    onSelectDifficulty = onSelectDifficulty,
                    onOpenDifficultyModal = onOpenDifficultyModal,
                    onSelectControlSize = onSelectControlSize
                )

                // Dynamic Weather & Lighting Mode Selector
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Clima y Luz del Barrio 3D",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${state.weatherPreference.emoji} ${state.weatherPreference.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = WifiCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WeatherPreference.entries.forEach { pref ->
                            val selected = state.weatherPreference == pref
                            Surface(
                                onClick = { onSelectWeather(pref) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) WifiCyan else Color.White.copy(alpha = 0.09f),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) WifiCyan else Color.White.copy(alpha = 0.20f)
                                ),
                                modifier = Modifier.testTag("weather_chip_${pref.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(text = pref.emoji)
                                    Text(
                                        text = pref.shortLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) ArcadeIndigoDark else Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Universal Chaser Selector (PERSEGUIDOR), Campaigns & Final Boss Launcher
                ChaserCampaignLobbySection(
                    state = state,
                    previewPhase = previewPhase,
                    onSelectChaser = onSelectChaser,
                    onSelectRunMode = onSelectRunMode,
                    onSelectCampaignStage = onSelectCampaignStage,
                    onStartBossBattle = onStartBossBattle
                )

                // How to Play Tips Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.how_to_play),
                            style = MaterialTheme.typography.titleLarge,
                            color = MangoGold
                        )
                        HowToPlayRow(
                            icon = Icons.Rounded.Smartphone,
                            tint = EnergyHigh,
                            text = "Desliza ⬅️➡️ para cambiar de carril, ⬆️ para saltar obstáculos bajos y ⬇️ para deslizarte por debajo de barreras altas (o usa los botones)."
                        )
                        HowToPlayRow(
                            icon = Icons.Rounded.Bolt,
                            tint = MangoGold,
                            text = "Toca la pantalla o el botón de poder para activar la habilidad especial (👻 Sigilo, 🧲 Imán 5G o ☕ Café Turbo)."
                        )
                        HowToPlayRow(
                            icon = Icons.Rounded.Bed,
                            tint = WifiCyan,
                            text = "Entra a Casa para recargar energía en la cama con el celular o mirando televisión."
                        )
                        HowToPlayRow(
                            icon = Icons.Rounded.CleaningServices,
                            tint = SunsetCoral,
                            text = "¡Elige libremente a cualquier perseguidor para cualquier corredor, supera sus 3 campañas temáticas y derrota a sus Jefes Finales!"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Bottom Primary CTA + Customization Shop Button
            Surface(
                color = ArcadeIndigoDark.copy(alpha = 0.96f),
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenShop,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MangoGold,
                            contentColor = ArcadeIndigoDark
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                        modifier = Modifier.testTag("open_shop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TIENDA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Button(
                        onClick = onStartGame,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EnergyHigh,
                            contentColor = ArcadeIndigoDark
                        ),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val ctaLabel = if (state.runMode == GameRunMode.CAMPAIGN) {
                            val st = state.selectedCampaignStageSpec
                            if (st.isBossStage) {
                                "¡JEFE: ${state.selectedRunner.displayName.uppercase()} VS ${state.activeChaser.shortName.uppercase()}!"
                            } else {
                                "¡NV.${st.stageNumber}: ${state.selectedRunner.displayName.uppercase()} VS ${state.activeChaser.shortName.uppercase()}!"
                            }
                        } else {
                            "¡CORRER: ${state.selectedRunner.displayName.uppercase()} VS ${state.activeChaser.shortName.uppercase()}!"
                        }
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Character voice preview bubble when selecting a family runner in the Lobby
        VoiceReactionBubble(
            bubble = state.activeVoiceBubble,
            voicesEnabled = state.voicesEnabled,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 92.dp, start = 16.dp, end = 16.dp)
        )

        // Full-Detail Difficulty Comparison & Launch Modal
        if (state.showDifficultyModal) {
            DifficultySelectionModal(
                selectedDifficulty = state.selectedDifficulty,
                onSelectDifficulty = onSelectDifficulty,
                onConfirmStart = onConfirmDifficultyAndStart,
                onDismiss = onDismissDifficultyModal
            )
        }
    }
}

@Composable
private fun RunnerSelectionCard(
    character: FamilyCharacter,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag("select_runner_${character.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                character.accentColor.copy(alpha = 0.28f)
            } else {
                Color.White.copy(alpha = 0.08f)
            }
        ),
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) character.accentColor else Color.White.copy(alpha = 0.18f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = character.imageRes),
                    contentDescription = "${character.displayName} - ${character.roleLabel}",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
                val cardAbility = CharacterAbility.forCharacter(character)
                if (cardAbility != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArcadeIndigoDark.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, cardAbility.accentColor),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(5.dp)
                    ) {
                        Text(
                            text = cardAbility.emoji,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = character.accentColor,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .padding(2.dp)
                                .size(16.dp)
                        )
                    }
                }
            }
            val rival = ChaserType.forRunner(character)
            Text(
                text = character.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = character.roleLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) character.accentColor else Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = rival.accentColor.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, rival.accentColor.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "vs ${rival.shortName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun HowToPlayRow(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = tint.copy(alpha = 0.2f),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.weight(1f)
        )
    }
}
