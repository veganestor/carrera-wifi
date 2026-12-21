package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PhonelinkErase
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.ChaserAvatar
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan

@Composable
fun GroundedChoreScreen(
    state: GameUiState,
    onTapChore: () -> Unit,
    onResumeAfterChore: () -> Unit
) {
    val chaser = state.activeChaser
    val progress by animateFloatAsState(
        targetValue = (state.choreTapsDone.toFloat() / state.currentChore.requiredTaps.coerceAtLeast(1)).coerceIn(0f, 1f),
        label = "chore_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF3A0F28),
                        Color(0xFF1F122D),
                        ArcadeIndigoDark
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status: Lost 1 Life & Confiscated Phone
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EnergyLow,
                    border = BorderStroke(1.5.dp, Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhonelinkErase,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "¡SIN CELULAR! (-1 VIDA · QUEDAN ${state.lives})",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Text(
                    text = chaser.captureTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MangoGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = chaser.captureSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center
                )
            }

            // Active chaser supervising the caught runner
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.09f)),
                border = BorderStroke(1.5.dp, chaser.accentColor.copy(alpha = 0.78f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ChaserAvatar(
                                chaser = chaser,
                                size = 86.dp,
                                borderWidth = 3.5.dp,
                                borderColor = chaser.accentColor,
                                warningGlow = !state.choreCompleted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = chaser.supervisingLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = chaser.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                CharacterAvatar(
                                    character = state.selectedRunner,
                                    size = 86.dp,
                                    borderWidth = 3.5.dp,
                                    borderColor = if (state.choreCompleted) EnergyHigh else state.selectedRunner.accentColor
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (state.choreCompleted) EnergyHigh else EnergyLow,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (state.choreCompleted) {
                                                Icons.Rounded.CheckCircle
                                            } else {
                                                Icons.Rounded.PhonelinkErase
                                            },
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${state.selectedRunner.displayName} castigado",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    // Chaser quote
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = chaser.accentColor.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, chaser.accentColor)
                    ) {
                        Text(
                            text = "\"${state.currentChore.caroQuote}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }

                    // Chore details & progress bar
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${state.currentChore.emoji} Tarea: ${state.currentChore.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MangoGold
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progress)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(MangoGold, EnergyHigh))
                                    )
                            )
                        }
                        Text(
                            text = "${state.choreTapsDone} / ${state.currentChore.requiredTaps} pasos completados",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.choreCompleted) EnergyHigh else Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Action Button: Tap rapidly to finish chore, OR return to city once done!
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!state.choreCompleted) {
                    Text(
                        text = stringResource(id = R.string.chore_action_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = WifiCyan,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onTapChore,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MangoGold,
                            contentColor = ArcadeIndigoDark
                        ),
                        contentPadding = PaddingValues(vertical = 18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chore_tap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "¡${state.currentChore.title.uppercase()}!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        )
                    }
                } else {
                    Text(
                        text = chaser.returnedPhoneMessage,
                        style = MaterialTheme.typography.titleMedium,
                        color = EnergyHigh,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onResumeAfterChore,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EnergyHigh,
                            contentColor = ArcadeIndigoDark
                        ),
                        contentPadding = PaddingValues(vertical = 18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chore_resume_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "¡VOLVER A CORRER CON CELULAR!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
