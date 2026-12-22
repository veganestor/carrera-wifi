package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.FamilyCharacter
import com.example.game.GameUiState
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.ChaserAvatar
import com.example.ui.theme.ArcadeIndigo
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan

@Composable
fun PauseOverlay(
    state: GameUiState,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onBackToLobby: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVoices: () -> Unit,
    onCycleWeather: () -> Unit,
    onToggleControlSize: () -> Unit = {}
) {
    BackHandler { onResume() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeIndigoDark.copy(alpha = 0.86f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = ArcadeIndigo),
            border = BorderStroke(2.dp, WifiCyan.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.pause_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Nivel ${state.level}: ${state.levelName} · ${state.score} pts",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WifiCyan
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = state.selectedDifficulty.accentColor.copy(alpha = 0.20f),
                    border = BorderStroke(1.2.dp, state.selectedDifficulty.accentColor),
                    modifier = Modifier.testTag("pause_difficulty_badge")
                ) {
                    Text(
                        text = "${state.selectedDifficulty.emoji} Dificultad: ${state.selectedDifficulty.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = state.selectedDifficulty.accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                // Audio Controls Row (Music & Sound Effects)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleMusic,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.5.dp,
                            if (state.musicEnabled) MangoGold else Color.White.copy(alpha = 0.35f)
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pause_music_toggle")
                    ) {
                        Text(
                            text = if (state.musicEnabled) "🎵 Música: SÍ" else "🔇 Música: NO",
                            color = if (state.musicEnabled) MangoGold else Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onToggleSound,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.5.dp,
                            if (state.soundEnabled) WifiCyan else Color.White.copy(alpha = 0.35f)
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pause_sfx_toggle")
                    ) {
                        Text(
                            text = if (state.soundEnabled) "🔊 Efectos: SÍ" else "🔈 Efectos: NO",
                            color = if (state.soundEnabled) WifiCyan else Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Voice Reactions Toggle Button
                OutlinedButton(
                    onClick = onToggleVoices,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (state.voicesEnabled) EnergyHigh else Color.White.copy(alpha = 0.35f)
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_voice_toggle")
                ) {
                    Text(
                        text = if (state.voicesEnabled) "🗣️ Voces y Frases: ACTIVADAS" else "🔇 Voces y Frases: SILENCIADAS",
                        color = if (state.voicesEnabled) EnergyHigh else Color.White.copy(alpha = 0.65f),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Weather Mode Toggle Button
                OutlinedButton(
                    onClick = onCycleWeather,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, state.activeWeather.accentColor),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_weather_toggle")
                ) {
                    Text(
                        text = "${state.weatherPreference.emoji} Clima: ${state.weatherPreference.displayName} (tocar para cambiar)",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Ergonomic Control Size Toggle Button
                OutlinedButton(
                    onClick = onToggleControlSize,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, WifiCyan),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_control_size_toggle")
                ) {
                    Text(
                        text = "🎮 Controles: ${state.controlSizeMode.shortLabel} (tocar para cambiar)",
                        color = WifiCyan,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onResume,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EnergyHigh,
                        contentColor = ArcadeIndigoDark
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_resume_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.resume_game),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                OutlinedButton(
                    onClick = onRestart,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, MangoGold),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_restart_button")
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, tint = MangoGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Reiniciar Carrera",
                        color = MangoGold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                OutlinedButton(
                    onClick = onBackToLobby,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_lobby_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.back_to_lobby),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
fun GameOverScreen(
    state: GameUiState,
    onPlayAgain: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenMissions: () -> Unit,
    onBackToLobby: () -> Unit
) {
    BackHandler { onBackToLobby() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2E0B22),
                        ArcadeIndigoDark,
                        Color(0xFF0E1430)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.isNewRecord) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MangoGold
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = ArcadeIndigoDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "¡NUEVO RÉCORD FAMILIAR!",
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcadeIndigoDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Victorious active chaser avatar (Caro, La Nutrióloga, or La Canívare)
                val chaser = state.activeChaser
                ChaserAvatar(
                    chaser = chaser,
                    size = 96.dp,
                    borderWidth = 4.dp,
                    borderColor = chaser.accentColor,
                    warningGlow = true
                )

                Text(
                    text = chaser.gameOverTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = MangoGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = chaser.gameOverSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }

            // Scoreboard Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.09f)),
                border = BorderStroke(1.5.dp, WifiCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "${state.score} PUNTOS",
                        style = MaterialTheme.typography.displaySmall,
                        color = WifiCyan
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatBadge(
                            icon = Icons.Rounded.Smartphone,
                            tint = EnergyHigh,
                            value = "${state.phonesCollected}",
                            label = "Celulares"
                        )
                        StatBadge(
                            icon = Icons.Rounded.Wifi,
                            tint = WifiCyan,
                            value = "${state.wifiZonesUsed}",
                            label = "Zonas WiFi"
                        )
                        StatBadge(
                            icon = Icons.Rounded.EmojiEvents,
                            tint = MangoGold,
                            value = "Nv.${state.level}",
                            label = "Nivel"
                        )
                    }

                    // Family squad row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FamilyCharacter.playableRunners.forEach { member ->
                            CharacterAvatar(
                                character = member,
                                size = 46.dp,
                                borderWidth = 2.dp
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF4A3100),
                        border = BorderStroke(1.dp, MangoGold)
                    ) {
                        Text(
                            text = "+${state.runCoinsEarned} 🪙 ganadas · Total: ${state.coins} 🪙",
                            style = MaterialTheme.typography.labelMedium,
                            color = MangoGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = "Récord Histórico: ${state.bestScore} pts · Mejor Nivel: ${state.bestLevel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }

            // Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPlayAgain,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EnergyHigh,
                        contentColor = ArcadeIndigoDark
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gameover_play_again_button")
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.play_again),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenShop,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MangoGold,
                            contentColor = ArcadeIndigoDark
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gameover_shop_button")
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tienda (${state.coins}🪙)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    val readyRewards = state.totalClaimableRewardsCount
                    Button(
                        onClick = onOpenMissions,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (readyRewards > 0) WifiCyan else Color.White.copy(alpha = 0.16f),
                            contentColor = if (readyRewards > 0) ArcadeIndigoDark else Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gameover_missions_button")
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (readyRewards > 0) "Premios ($readyRewards)" else "Misiones",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = onBackToLobby,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gameover_lobby_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.back_to_lobby),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f)
        )
    }
}
