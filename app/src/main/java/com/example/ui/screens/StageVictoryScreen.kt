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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ShoppingBag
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiState
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.ChaserAvatar
import com.example.ui.theme.ArcadeIndigo
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan

/**
 * Celebration screen displayed when a player clears a Campaign Stage or defeats a Final Boss.
 */
@Composable
fun StageVictoryScreen(
    state: GameUiState,
    onNextStage: () -> Unit,
    onReplayStage: () -> Unit,
    onOpenShop: () -> Unit,
    onBackToLobby: () -> Unit
) {
    BackHandler { onBackToLobby() }

    val summary = state.stageVictorySummary
    val chaser = summary?.chaser ?: state.activeChaser
    val runner = summary?.runner ?: state.selectedRunner
    val isBoss = summary?.isBossVictory == true
    val bossSpec = summary?.stage?.bossSpec

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF141B34),
                        chaser.accentColor.copy(alpha = 0.45f),
                        ArcadeIndigoDark
                    )
                )
            )
            .testTag("stage_victory_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isBoss) MangoGold else EnergyHigh,
                border = BorderStroke(2.dp, Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isBoss) Icons.Rounded.EmojiEvents else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ArcadeIndigoDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isBoss) "¡JEFE FINAL DERROTADO!" else "¡NIVEL DE CAMPAÑA SUPERADO!",
                        style = MaterialTheme.typography.labelLarge,
                        color = ArcadeIndigoDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Winner vs Defeated Chaser Avatars
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CharacterAvatar(
                        character = runner,
                        size = 86.dp,
                        borderWidth = 3.dp,
                        borderColor = EnergyHigh,
                        glowingWifi = true
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${runner.displayName} 🏆",
                        style = MaterialTheme.typography.labelLarge,
                        color = EnergyHigh,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Text(
                    text = "VS",
                    style = MaterialTheme.typography.titleLarge,
                    color = MangoGold,
                    fontWeight = FontWeight.ExtraBold
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ChaserAvatar(
                        chaser = chaser,
                        size = 76.dp,
                        borderWidth = 2.5.dp,
                        borderColor = chaser.accentColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = chaser.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Title & Boss Victory Quote
            Text(
                text = if (isBoss && bossSpec != null) {
                    "${bossSpec.emoji} ${bossSpec.title}"
                } else {
                    "${chaser.campaign.emoji} Nv.${summary?.stage?.stageNumber ?: 1}: ${summary?.stage?.title ?: "Victoria"}"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            if (isBoss && bossSpec != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ArcadeIndigo.copy(alpha = 0.85f),
                    border = BorderStroke(1.5.dp, chaser.secondaryColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "«${bossSpec.victoryLine}»",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Stats & Rewards Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ArcadeIndigoDark.copy(alpha = 0.88f)),
                border = BorderStroke(1.5.dp, MangoGold.copy(alpha = 0.75f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        VictoryStatItem(label = "Puntos", value = "${summary?.score ?: state.score}", color = MangoGold)
                        VictoryStatItem(label = "Esquives", value = "${summary?.dodgesCompleted ?: state.stageDodgesDone}", color = WifiCyan)
                        VictoryStatItem(label = "Desafíos", value = "${summary?.challengesSolved ?: state.stageChallengesSolved}", color = EnergyHigh)
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MangoGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, MangoGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recompensa total ganada",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            val totalEarnedCoins = (summary?.baseRunCoins ?: 0) + (summary?.stageRewardCoins ?: 0)
                            Text(
                                text = "+$totalEarnedCoins 🪙",
                                style = MaterialTheme.typography.titleMedium,
                                color = MangoGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    summary?.unlockedBadgeLabel?.let { badgeLabel ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EnergyHigh.copy(alpha = 0.20f),
                            border = BorderStroke(1.5.dp, EnergyHigh),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("boss_reward_badge_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = "🏅", fontSize = 22.sp)
                                Column {
                                    Text(
                                        text = "INSIGNIA DESBLOQUEADA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EnergyHigh,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons
            val hasNextStage = (summary?.stage?.stageNumber ?: 4) < 4
            Button(
                onClick = if (hasNextStage) onNextStage else onReplayStage,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EnergyHigh,
                    contentColor = ArcadeIndigoDark
                ),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("victory_primary_action_button")
            ) {
                Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasNextStage) {
                        val nextNum = (summary?.stage?.stageNumber ?: 1) + 1
                        if (nextNum == 4) "¡ENFRENTAR AL JEFE FINAL!" else "¡SIGUIENTE NIVEL (Nv.$nextNum)!"
                    } else {
                        "¡REPETIR JEFE FINAL!"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenShop,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MangoGold,
                        contentColor = ArcadeIndigoDark
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("victory_shop_button")
                ) {
                    Icon(imageVector = Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "TIENDA", fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = onBackToLobby,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("victory_lobby_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "INICIO", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun VictoryStatItem(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = color,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
    }
}
