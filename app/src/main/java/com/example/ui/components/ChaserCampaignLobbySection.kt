package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CampaignCatalog
import com.example.game.CampaignProgress
import com.example.game.ChaserType
import com.example.game.FamilyCharacter
import com.example.game.GameRunMode
import com.example.game.GameUiState
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan

/**
 * Universal Chaser Selection ("PERSEGUIDOR"), Campaign Progress, Stage Selector,
 * and Final Boss Launcher shown in the Lobby.
 * Decouples runner selection from chaser selection so all 9 combinations work freely.
 */
@Composable
fun ChaserCampaignLobbySection(
    state: GameUiState,
    previewPhase: Float,
    onSelectChaser: (ChaserType) -> Unit,
    onSelectRunMode: (GameRunMode) -> Unit,
    onSelectCampaignStage: (ChaserType, Int) -> Unit,
    onStartBossBattle: (ChaserType) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeChaser = state.activeChaser
    val activeCampaign = activeChaser.campaign
    val activeProgress = state.campaignProgressFor(activeChaser)
    val selectedStageNumber = state.selectedStageNumberFor(activeChaser)
    val selectedStage = CampaignCatalog.stageFor(activeChaser, selectedStageNumber)
    val bossSpec = activeChaser.bossSpec

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Header: PERSEGUIDOR
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PERSEGUIDOR",
                    style = MaterialTheme.typography.titleLarge,
                    color = MangoGold,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Elige libremente quién persigue a ${state.selectedRunner.displayName} (9 combinaciones).",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = activeChaser.accentColor.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, activeChaser.accentColor)
            ) {
                Text(
                    text = "${state.selectedRunner.displayName} vs ${activeChaser.shortName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // 3 Selectable Chaser Cards (La Nutrióloga, La Canívare, Caro)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChaserType.entries.forEach { chaser ->
                val progress = state.campaignProgressFor(chaser)
                ChaserSelectionCard(
                    chaser = chaser,
                    progress = progress,
                    selected = activeChaser == chaser,
                    onClick = { onSelectChaser(chaser) }
                )
            }
        }

        // Active Chaser Live 3D Spotlight Card (compatible with existing lobby_chaser_spotlight_card tag)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lobby_chaser_spotlight_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = activeChaser.accentColor.copy(alpha = 0.20f)
            ),
            border = BorderStroke(1.5.dp, activeChaser.accentColor.copy(alpha = 0.85f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val caroLoadout = state.loadoutFor(FamilyCharacter.CARO)
                    AnimatedChaserFigure(
                        chaser = activeChaser,
                        runPhase = previewPhase,
                        height = 94.dp,
                        warningAura = true,
                        caroOutfitStyle = caroLoadout.outfit,
                        caroAccessoryStyle = caroLoadout.accessory,
                        showDust = false,
                        chasePerspective = false
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = activeChaser.accentColor
                            ) {
                                Text(
                                    text = activeChaser.badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            ChaserAvatar(
                                chaser = activeChaser,
                                size = 36.dp,
                                borderWidth = 2.dp,
                                borderColor = activeChaser.secondaryColor
                            )
                        }
                        Text(
                            text = "${activeChaser.displayName} · ${activeChaser.roleLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = activeChaser.personalityBio,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                // Special Pursuit Ability + Personalized Quote Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ArcadeIndigoDark.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, activeChaser.accentColor.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${activeChaser.specialAbility.emoji} Habilidad: ${activeChaser.specialAbility.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = activeChaser.secondaryColor,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "👑 ${bossSpec.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MangoGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = activeChaser.specialAbility.shortSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                        Text(
                            text = "«${activeChaser.personalizedIntroQuote(state.selectedRunner)}»",
                            style = MaterialTheme.typography.labelSmall,
                            color = WifiCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Campaign & Boss Battle Selector Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lobby_campaign_panel"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.08f)
            ),
            border = BorderStroke(1.5.dp, activeChaser.accentColor.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = activeChaser.secondaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${activeCampaign.emoji} ${activeCampaign.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MangoGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, MangoGold)
                    ) {
                        Text(
                            text = "${activeProgress.highestStageCleared}/4 · 🏆 ${activeProgress.bossDefeats}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MangoGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Mode Switcher: CAMPAÑA vs CARRERA LIBRE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameRunMode.entries.forEach { mode ->
                        val isSelected = state.runMode == mode
                        Surface(
                            onClick = { onSelectRunMode(mode) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) WifiCyan else ArcadeIndigoDark.copy(alpha = 0.72f),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) WifiCyan else Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("run_mode_${mode.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val modeEmoji = if (mode == GameRunMode.CAMPAIGN) "🏆" else "🏃"
                                Text(
                                    text = "$modeEmoji ${mode.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) ArcadeIndigoDark else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (state.runMode == GameRunMode.CAMPAIGN) {
                    // 4 Stage Pills (Stages 1..3 + Stage 4 Final Boss)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeCampaign.stages.forEach { stage ->
                            val isSelected = selectedStageNumber == stage.stageNumber
                            val isCleared = activeProgress.highestStageCleared >= stage.stageNumber
                            val pillColor = when {
                                isSelected && stage.isBossStage -> SunsetCoral
                                isSelected -> activeChaser.accentColor
                                isCleared -> EnergyHigh.copy(alpha = 0.22f)
                                else -> ArcadeIndigoDark.copy(alpha = 0.72f)
                            }
                            val borderColor = when {
                                isSelected -> Color.White
                                stage.isBossStage -> MangoGold.copy(alpha = 0.85f)
                                isCleared -> EnergyHigh
                                else -> Color.White.copy(alpha = 0.24f)
                            }
                            Surface(
                                onClick = { onSelectCampaignStage(activeChaser, stage.stageNumber) },
                                shape = RoundedCornerShape(12.dp),
                                color = pillColor,
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("campaign_stage_${activeChaser.id}_${stage.stageNumber}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (stage.isBossStage) "👑 JEFE" else "Nv.${stage.stageNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (isCleared) "✓ Listo" else "+${stage.rewardCoins}🪙",
                                        fontSize = 10.sp,
                                        color = if (isCleared) EnergyHigh else MangoGold,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Selected Stage Objective Detail Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ArcadeIndigoDark.copy(alpha = 0.82f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selectedStage.isBossStage) MangoGold else activeChaser.accentColor.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (selectedStage.isBossStage) {
                                        "${bossSpec.emoji} ${bossSpec.title}"
                                    } else {
                                        "Nivel ${selectedStage.stageNumber}: ${selectedStage.title}"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selectedStage.isBossStage) MangoGold else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "🎁 +${selectedStage.rewardCoins}🪙",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MangoGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = selectedStage.missionGoalText,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Récord campaña: ${activeProgress.bestScore} pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WifiCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                if (activeProgress.unlockedRewards.isNotEmpty()) {
                                    Text(
                                        text = "🏅 ${bossSpec.rewardBadgeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EnergyHigh,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Modo Carrera Libre: corre sin límite de distancia contra ${activeChaser.displayName} con sus obstáculos y habilidad ${activeChaser.specialAbility.title}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                }

                // Direct Final Boss Battle CTA
                Button(
                    onClick = { onStartBossBattle(activeChaser) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SunsetCoral,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lobby_start_boss_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "JEFE FINAL: ${bossSpec.title} (+${activeCampaign.stages.last().rewardCoins}🪙)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ChaserSelectionCard(
    chaser: ChaserType,
    progress: CampaignProgress,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                chaser.accentColor.copy(alpha = 0.28f)
            } else {
                Color.White.copy(alpha = 0.08f)
            }
        ),
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) chaser.accentColor else Color.White.copy(alpha = 0.20f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("select_chaser_${chaser.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                ChaserAvatar(
                    chaser = chaser,
                    size = 62.dp,
                    borderWidth = if (selected) 3.dp else 1.5.dp,
                    borderColor = if (selected) chaser.secondaryColor else Color.White.copy(alpha = 0.35f)
                )
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = EnergyHigh,
                        border = BorderStroke(1.5.dp, ArcadeIndigoDark),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Perseguidor seleccionado",
                                tint = ArcadeIndigoDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = chaser.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = chaser.accentColor.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = "Nv.${progress.currentLevel}/4",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "${chaser.personalityTag} · ${chaser.specialTrait}",
                    style = MaterialTheme.typography.bodySmall,
                    color = chaser.secondaryColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${chaser.specialAbility.emoji} ${chaser.specialAbility.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.90f),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${chaser.campaign.emoji} ${progress.highestStageCleared}/4",
                        style = MaterialTheme.typography.labelSmall,
                        color = MangoGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                LinearProgressIndicator(
                    progress = { progress.completionFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (progress.isCampaignCompleted) EnergyHigh else chaser.secondaryColor,
                    trackColor = Color.White.copy(alpha = 0.16f)
                )
            }
        }
    }
}
