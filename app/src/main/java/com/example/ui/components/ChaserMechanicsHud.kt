package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BossBattlePhase
import com.example.game.BossBattleState
import com.example.game.CampaignStageSpec
import com.example.game.ChaserSpecialAbility
import com.example.game.ChaserType
import com.example.game.GameUiState
import com.example.game.InGameNotificationPopup
import com.example.game.QuickChallengeState
import com.example.ui.theme.ArcadeIndigo
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan
import java.util.Locale

/**
 * Top HUD strip shown inside CityRunnerScreen for either:
 * 1) Active Final Boss resistance bar, or
 * 2) Active Campaign stage progress tracker.
 */
@Composable
fun CampaignOrBossHudStrip(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val boss = state.bossState
    val stage = state.activeCampaignStage

    if (boss.isActiveOrIntro && boss.spec != null) {
        val spec = boss.spec
        val isHitFlash = boss.hitFlashSec > 0f
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isHitFlash) SunsetCoral.copy(alpha = 0.48f) else spec.accentColor.copy(alpha = 0.28f),
            border = BorderStroke(
                width = if (isHitFlash) 2.5.dp else 1.5.dp,
                color = if (isHitFlash) MangoGold else spec.accentColor
            ),
            modifier = modifier
                .fillMaxWidth()
                .testTag("boss_resistance_hud")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${spec.emoji} JEFE: ${spec.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MangoGold
                    ) {
                        Text(
                            text = "FASE ${boss.currentWavePhase}/3 · ${boss.resistanceCurrent}/${boss.resistanceMax}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcadeIndigoDark,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { boss.resistanceFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (boss.resistanceFraction < 0.34f) EnergyHigh else MangoGold,
                    trackColor = ArcadeIndigoDark.copy(alpha = 0.8f)
                )
            }
        }
    } else if (stage != null && !stage.isBossStage) {
        CampaignStageObjectiveStrip(
            chaser = state.activeChaser,
            stage = stage,
            score = state.score,
            dodges = state.stageDodgesDone,
            challenges = state.stageChallengesSolved,
            modifier = modifier
        )
    }
}

@Composable
private fun CampaignStageObjectiveStrip(
    chaser: ChaserType,
    stage: CampaignStageSpec,
    score: Int,
    dodges: Int,
    challenges: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = chaser.accentColor.copy(alpha = 0.22f),
        border = BorderStroke(1.2.dp, chaser.accentColor.copy(alpha = 0.85f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("campaign_objective_hud")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${chaser.campaign.emoji} Nv.${stage.stageNumber}",
                style = MaterialTheme.typography.labelMedium,
                color = chaser.secondaryColor,
                fontWeight = FontWeight.ExtraBold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ObjectiveChip(
                    label = "⭐ ${minOf(score, stage.targetScore)}/${stage.targetScore}",
                    completed = score >= stage.targetScore
                )
                if (stage.targetDodges > 0) {
                    ObjectiveChip(
                        label = "🏃 ${minOf(dodges, stage.targetDodges)}/${stage.targetDodges}",
                        completed = dodges >= stage.targetDodges
                    )
                }
                if (stage.targetChallenges > 0) {
                    ObjectiveChip(
                        label = "🧠 ${minOf(challenges, stage.targetChallenges)}/${stage.targetChallenges}",
                        completed = challenges >= stage.targetChallenges
                    )
                }
            }
        }
    }
}

@Composable
private fun ObjectiveChip(
    label: String,
    completed: Boolean
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (completed) EnergyHigh.copy(alpha = 0.28f) else ArcadeIndigoDark.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, if (completed) EnergyHigh else Color.White.copy(alpha = 0.28f))
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (completed) EnergyHigh else Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

/**
 * Active Chaser Special Ability alert strip (Régimen Estricto / Tarea Urgente / Control Parental).
 */
@Composable
fun ChaserAbilityActiveBanner(
    ability: ChaserSpecialAbility?,
    remainingSec: Float,
    runnerBlockedSec: Float,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = ability != null && remainingSec > 0f,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        if (ability != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ArcadeIndigoDark.copy(alpha = 0.92f),
                border = BorderStroke(2.dp, ability.accentColor),
                shadowElevation = 8.dp,
                modifier = Modifier.testTag("chaser_ability_active_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = ability.emoji, fontSize = 16.sp)
                    Column {
                        Text(
                            text = "${ability.title} · ${String.format(Locale.US, "%.1f", remainingSec)}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = ability.accentColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (runnerBlockedSec > 0.05f) {
                            Text(
                                text = "🔒 Poder bloqueado en juego (${String.format(Locale.US, "%.1f", runnerBlockedSec)}s)",
                                fontSize = 10.sp,
                                color = SunsetCoral,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Strictly fictional IN-GAME notification popups triggered by Caro's Control Parental.
 */
@Composable
fun CaroInGameNotificationsStack(
    notifications: List<InGameNotificationPopup>,
    modifier: Modifier = Modifier
) {
    if (notifications.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("caro_ingame_notifications_stack"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.End
    ) {
        notifications.forEach { popup ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF28102D).copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, popup.accentColor),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = popup.emoji, fontSize = 16.sp)
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = popup.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MangoGold,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = popup.body,
                            fontSize = 10.5.sp,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = popup.accentColor.copy(alpha = 0.28f)
                    ) {
                        Text(
                            text = "EN JUEGO",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive 3-option live Quick Challenge overlay card for:
 * - La Nutrióloga (Healthy Nutrition Choice)
 * - La Canívare (Quick Mental Math Quiz)
 * - Caro (In-Game Focus Alert / Control Parental Override)
 */
@Composable
fun QuickChallengeOverlayCard(
    challenge: QuickChallengeState?,
    onSelectOption: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = challenge != null,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        if (challenge != null) {
            val chaser = challenge.chaser
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ArcadeIndigoDark.copy(alpha = 0.95f),
                border = BorderStroke(2.dp, chaser.accentColor),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .testTag("quick_challenge_card")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${chaser.specialAbility.emoji} ${challenge.prompt}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.1f", challenge.remainingSec)}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (challenge.remainingSec < 2.2f) EnergyLow else MangoGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    val timerFraction = if (challenge.maxDurationSec > 0f) {
                        (challenge.remainingSec / challenge.maxDurationSec).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    LinearProgressIndicator(
                        progress = { timerFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (challenge.remainingSec < 2.2f) EnergyLow else chaser.secondaryColor,
                        trackColor = Color.White.copy(alpha = 0.16f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        challenge.options.forEachIndexed { idx, option ->
                            Button(
                                onClick = { onSelectOption(idx) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcadeIndigo,
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(1.2.dp, chaser.accentColor.copy(alpha = 0.85f)),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_challenge_option_$idx")
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dramatic animated Final Boss presentation overlay during BossBattlePhase.INTRO.
 */
@Composable
fun BossIntroCinematicOverlay(
    bossState: BossBattleState,
    modifier: Modifier = Modifier
) {
    val visible = bossState.phase == BossBattlePhase.INTRO && bossState.spec != null
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.86f),
        exit = fadeOut() + scaleOut(targetScale = 1.06f),
        modifier = modifier
    ) {
        val spec = bossState.spec ?: return@AnimatedVisibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.72f),
                            spec.accentColor.copy(alpha = 0.35f),
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
                .testTag("boss_intro_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = ArcadeIndigoDark.copy(alpha = 0.96f),
                border = BorderStroke(2.5.dp, MangoGold),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SunsetCoral
                    ) {
                        Text(
                            text = "⚔️ ENFRENTAMIENTO DE JEFE FINAL",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    ChaserAvatar(
                        chaser = spec.chaser,
                        size = 86.dp,
                        borderWidth = 3.dp,
                        borderColor = MangoGold
                    )

                    Text(
                        text = "${spec.emoji} ${spec.title}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MangoGold,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = spec.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WifiCyan,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "«${spec.introLine}»",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "¡Esquiva y resuelve desafíos para vencer!",
                        style = MaterialTheme.typography.labelMedium,
                        color = EnergyHigh,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
