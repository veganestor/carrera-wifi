package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GamePhase
import com.example.game.QuestionChallengeOutcome
import com.example.game.QuickChallengeState
import com.example.ui.theme.ArcadeIndigo
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan
import java.util.Locale
import kotlin.math.ceil

/**
 * Full-screen smart-pause modal overlay rendered above ALL race controls when a Question Challenge
 * triggers. Freezes the race cleanly underneath, blocks any accidental taps to playfield/buttons,
 * displays 4 selectable answer options, countdown timer, difficulty badge, reward badge, and
 * brief post-answer feedback before resuming.
 */
@Composable
fun QuestionChallengeModalOverlay(
    challenge: QuickChallengeState?,
    phase: GamePhase,
    onSelectOption: (Int) -> Unit,
    onContinueNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = challenge != null && (phase == GamePhase.PAUSED_FOR_QUESTION || phase == GamePhase.RUNNING)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f),
        modifier = modifier
    ) {
        val active = challenge ?: return@AnimatedVisibility
        val chaser = active.chaser
        val difficulty = active.difficulty
        val isUrgent = active.outcome == QuestionChallengeOutcome.PENDING && active.remainingSec <= 4.0f
        val timerFraction = if (active.maxDurationSec > 0f) {
            (active.remainingSec / active.maxDurationSec).coerceIn(0f, 1f)
        } else {
            0f
        }
        val timerColor by animateColorAsState(
            targetValue = when {
                active.outcome == QuestionChallengeOutcome.CORRECT -> EnergyHigh
                active.outcome == QuestionChallengeOutcome.WRONG || active.outcome == QuestionChallengeOutcome.TIMEOUT -> EnergyLow
                isUrgent -> EnergyLow
                else -> difficulty.accentColor
            },
            label = "q_timer_color"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070C1E).copy(alpha = 0.82f))
                .pointerInput(Unit) {
                    // Consume all taps on the backdrop so race controls underneath cannot be triggered
                    detectTapGestures { }
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("question_modal_scrim"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ArcadeIndigoDark.copy(alpha = 0.98f),
                border = BorderStroke(2.2.dp, timerColor),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .testTag("quick_challenge_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header: Chaser Avatar + Challenge Title + Smart Pause & Difficulty Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChaserAvatar(
                            chaser = chaser,
                            size = 46.dp,
                            borderWidth = 2.dp,
                            borderColor = chaser.accentColor
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = active.badgeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MangoGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = WifiCyan.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, WifiCyan.copy(alpha = 0.7f)),
                                    modifier = Modifier.testTag("question_pause_indicator")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PauseCircle,
                                            contentDescription = null,
                                            tint = WifiCyan,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "CARRERA PAUSADA",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = WifiCyan
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = difficulty.accentColor.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, difficulty.accentColor),
                                    modifier = Modifier.testTag("question_difficulty_badge")
                                ) {
                                    Text(
                                        text = "${difficulty.emoji} ${difficulty.shortLabel}",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = difficulty.accentColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Timer + Potential Reward Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF422C00).copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, MangoGold.copy(alpha = 0.75f)),
                            modifier = Modifier.testTag("question_reward_badge")
                        ) {
                            Text(
                                text = "🎁 +${active.rewardScore} pts · +${active.rewardCoins}🪙",
                                style = MaterialTheme.typography.labelSmall,
                                color = MangoGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = timerColor.copy(alpha = 0.20f),
                            border = BorderStroke(1.2.dp, timerColor),
                            modifier = Modifier.testTag("question_timer_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "Tiempo restante",
                                    tint = timerColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (active.outcome == QuestionChallengeOutcome.PENDING) {
                                        "${ceil(active.remainingSec).toInt()}s"
                                    } else {
                                        "0s"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = timerColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // Animated Countdown Progress Bar
                    LinearProgressIndicator(
                        progress = { timerFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .testTag("question_timer_progress"),
                        color = timerColor,
                        trackColor = Color.White.copy(alpha = 0.16f)
                    )

                    // Question Prompt Box
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ArcadeIndigo.copy(alpha = 0.90f),
                        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = active.prompt,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }

                    // 4 Distinct Selectable Answer Options (A, B, C, D) with >= 48.dp Touch Targets
                    val optionLetters = listOf("A", "B", "C", "D")
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        active.options.forEachIndexed { idx, optionText ->
                            val isSelected = active.selectedOptionIndex == idx
                            val isCorrectOption = idx == active.correctIndex
                            val showCorrectHighlight = active.isLocked && isCorrectOption
                            val showWrongHighlight = active.isLocked && isSelected && !isCorrectOption

                            val containerColor = when {
                                showCorrectHighlight -> EnergyHigh.copy(alpha = 0.26f)
                                showWrongHighlight -> EnergyLow.copy(alpha = 0.28f)
                                active.isLocked -> ArcadeIndigo.copy(alpha = 0.45f)
                                else -> ArcadeIndigo
                            }
                            val borderColor = when {
                                showCorrectHighlight -> EnergyHigh
                                showWrongHighlight -> EnergyLow
                                isSelected -> MangoGold
                                else -> chaser.accentColor.copy(alpha = 0.72f)
                            }
                            val letterBg = when {
                                showCorrectHighlight -> EnergyHigh
                                showWrongHighlight -> EnergyLow
                                else -> chaser.accentColor
                            }

                            Surface(
                                onClick = { if (!active.isLocked) onSelectOption(idx) },
                                enabled = !active.isLocked,
                                shape = RoundedCornerShape(14.dp),
                                color = containerColor,
                                border = BorderStroke(
                                    width = if (showCorrectHighlight || showWrongHighlight || isSelected) 2.2.dp else 1.2.dp,
                                    color = borderColor
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("quick_challenge_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = letterBg,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ArcadeIndigoDark,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (active.isLocked && !showCorrectHighlight && !showWrongHighlight) {
                                            Color.White.copy(alpha = 0.62f)
                                        } else {
                                            Color.White
                                        },
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (showCorrectHighlight) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Respuesta correcta",
                                            tint = EnergyHigh,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else if (showWrongHighlight) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Respuesta incorrecta",
                                            tint = EnergyLow,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Brief Visual Feedback Banner + Optional Instant Continue Button
                    if (active.outcome != QuestionChallengeOutcome.PENDING) {
                        val isRight = active.outcome == QuestionChallengeOutcome.CORRECT
                        val feedbackAccent = if (isRight) EnergyHigh else EnergyLow
                        val headline = when (active.outcome) {
                            QuestionChallengeOutcome.CORRECT -> "🎉 ¡Correcto! +${active.rewardScore} pts · +${active.rewardCoins}🪙"
                            QuestionChallengeOutcome.WRONG -> "❌ Incorrecto · Correcta: ${active.correctAnswerText}"
                            QuestionChallengeOutcome.TIMEOUT -> "⏰ ¡Tiempo agotado! · Correcta: ${active.correctAnswerText}"
                            QuestionChallengeOutcome.PENDING -> ""
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = feedbackAccent.copy(alpha = 0.18f),
                            border = BorderStroke(1.5.dp, feedbackAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("question_feedback_banner")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = headline,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = feedbackAccent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (active.explanationText.isNotBlank()) {
                                    Text(
                                        text = active.explanationText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.90f)
                                    )
                                }
                                Button(
                                    onClick = onContinueNow,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = feedbackAccent,
                                        contentColor = ArcadeIndigoDark
                                    ),
                                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("question_continue_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Reanudar carrera (${String.format(Locale.US, "%.1f", active.feedbackRemainingSec)}s)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Brief safe transition banner shown during GamePhase.RESUMING right after closing a Question Challenge,
 * letting the player re-focus on the lanes before obstacles resume moving.
 */
@Composable
fun ResumingCountdownOverlay(
    phase: GamePhase,
    remainingSec: Float,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = phase == GamePhase.RESUMING,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A1024).copy(alpha = 0.42f))
                .pointerInput(Unit) { detectTapGestures { } }
                .testTag("resuming_countdown_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ArcadeIndigoDark.copy(alpha = 0.95f),
                border = BorderStroke(2.dp, EnergyHigh),
                shadowElevation = 14.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "⚡ ¡A CORRER!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = EnergyHigh,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Reanudando en ${String.format(Locale.US, "%.1f", remainingSec.coerceAtLeast(0f))}s · Escudo breve activo",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.90f),
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { (1f - (remainingSec / 0.85f)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .width(180.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = EnergyHigh,
                        trackColor = Color.White.copy(alpha = 0.18f)
                    )
                }
            }
        }
    }
}
