package com.example.ui.components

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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ControlSizeMode
import com.example.game.GameDifficulty
import com.example.ui.theme.ArcadeIndigo
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan

/**
 * Prominent Lobby selector for choosing Difficulty (Fácil / Normal / Difícil) and
 * ergonomic Control Size (Compacto / Grande) before launching a run.
 */
@Composable
fun LobbyDifficultyAndControlsSection(
    selectedDifficulty: GameDifficulty,
    controlSizeMode: ControlSizeMode,
    onSelectDifficulty: (GameDifficulty) -> Unit,
    onOpenDifficultyModal: () -> Unit,
    onSelectControlSize: (ControlSizeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("lobby_difficulty_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dificultad y Controles",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Surface(
                onClick = onOpenDifficultyModal,
                shape = RoundedCornerShape(12.dp),
                color = selectedDifficulty.accentColor.copy(alpha = 0.20f),
                border = BorderStroke(1.2.dp, selectedDifficulty.accentColor),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("open_difficulty_modal_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Ver detalles de dificultad",
                        tint = selectedDifficulty.accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Comparar",
                        style = MaterialTheme.typography.labelMedium,
                        color = selectedDifficulty.accentColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Three clear Difficulty Selection Cards: Fácil, Normal, Difícil
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GameDifficulty.entries.forEach { diff ->
                val isSelected = diff == selectedDifficulty
                Card(
                    onClick = { onSelectDifficulty(diff) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            diff.accentColor.copy(alpha = 0.26f)
                        } else {
                            Color.White.copy(alpha = 0.08f)
                        }
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.2.dp else 1.dp,
                        color = if (isSelected) diff.accentColor else Color.White.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 76.dp)
                        .testTag("difficulty_card_${diff.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(text = diff.emoji, fontSize = 18.sp)
                        Text(
                            text = diff.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) diff.accentColor else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = "⏱ ${diff.config.questionTimeLimitSec.toInt()}s reto",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.80f),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Active Difficulty Summary Pill
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ArcadeIndigoDark.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, selectedDifficulty.accentColor.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "${selectedDifficulty.emoji} Modo ${selectedDifficulty.displayName}: ${selectedDifficulty.highlights}",
                    style = MaterialTheme.typography.labelMedium,
                    color = selectedDifficulty.accentColor,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = selectedDifficulty.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f)
                )
            }
        }

        // Ergonomic Control Size Selector (Compacto / Grande)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Botones:",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
                fontWeight = FontWeight.Bold
            )
            ControlSizeMode.entries.forEach { mode ->
                val active = controlSizeMode == mode
                Surface(
                    onClick = { onSelectControlSize(mode) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) WifiCyan else Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) WifiCyan else Color.White.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("control_size_${mode.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = if (mode == ControlSizeMode.LARGE) "🎮 Grandes" else "📱 Compactos",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) ArcadeIndigoDark else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-detail Difficulty Selection modal allowing the player to compare Fácil, Normal, and Difícil
 * parameters side-by-side and launch directly into the run.
 */
@Composable
fun DifficultySelectionModal(
    selectedDifficulty: GameDifficulty,
    onSelectDifficulty: (GameDifficulty) -> Unit,
    onConfirmStart: (GameDifficulty) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070C1E).copy(alpha = 0.84f))
            .pointerInput(Unit) { detectTapGestures { } }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
            .testTag("difficulty_selection_modal"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ArcadeIndigoDark,
            border = BorderStroke(2.dp, selectedDifficulty.accentColor),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Elegir Nivel de Dificultad",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Ajusta velocidad, obstáculos, preguntas y premios.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WifiCyan
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("difficulty_modal_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar selector de dificultad",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameDifficulty.entries.forEach { diff ->
                        val isSelected = diff == selectedDifficulty
                        val cfg = diff.config
                        Card(
                            onClick = { onSelectDifficulty(diff) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) diff.accentColor.copy(alpha = 0.24f) else ArcadeIndigo
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.4.dp else 1.2.dp,
                                color = if (isSelected) diff.accentColor else Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("modal_difficulty_option_${diff.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = diff.accentColor.copy(alpha = 0.26f),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(text = diff.emoji, fontSize = 18.sp)
                                            }
                                        }
                                        Text(
                                            text = diff.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isSelected) diff.accentColor else Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Seleccionado",
                                            tint = diff.accentColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = diff.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    DifficultyStatChip(
                                        text = "🏃 ${(cfg.initialSpeedMultiplier * 100).toInt()}%",
                                        modifier = Modifier.weight(1f)
                                    )
                                    DifficultyStatChip(
                                        text = "⏱ ${cfg.questionTimeLimitSec.toInt()}s",
                                        modifier = Modifier.weight(1f)
                                    )
                                    DifficultyStatChip(
                                        text = "🪙 x${cfg.coinRewardMultiplier}",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { onConfirmStart(selectedDifficulty) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EnergyHigh,
                        contentColor = ArcadeIndigoDark
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("difficulty_modal_start_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "¡CORRER EN ${selectedDifficulty.displayName.uppercase()}!",
                        style = MaterialTheme.typography.titleMedium,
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
private fun DifficultyStatChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ArcadeIndigoDark.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MangoGold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}
