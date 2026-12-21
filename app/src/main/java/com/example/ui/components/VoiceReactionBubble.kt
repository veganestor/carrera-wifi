package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SynthVoiceContour
import com.example.audio.VoiceBubbleState
import com.example.ui.theme.ArcadeIndigoDark

@Composable
fun VoiceReactionBubble(
    bubble: VoiceBubbleState?,
    voicesEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_wave_anim")
    val waveA by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(220, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_a"
    )
    val waveB by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(
            animation = tween(260, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_b"
    )

    AnimatedVisibility(
        visible = bubble != null,
        enter = slideInVertically { -it / 2 } + scaleIn(initialScale = 0.88f) + fadeIn(),
        exit = slideOutVertically { -it / 2 } + scaleOut(targetScale = 0.90f) + fadeOut(),
        modifier = modifier
    ) {
        if (bubble != null) {
            val accent = bubble.speakerAccentColor
            val emotionEmoji = when (bubble.emotion) {
                SynthVoiceContour.EXCITED -> "⚡"
                SynthVoiceContour.SCOLDING -> "📢"
                SynthVoiceContour.SNEAKY -> "👻"
                SynthVoiceContour.PANIC -> "😱"
                SynthVoiceContour.COZY -> "🛋️"
                SynthVoiceContour.TRIUMPHANT -> "🎉"
                SynthVoiceContour.GIGGLING -> "😂"
                SynthVoiceContour.GRUMPY -> "😤"
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ArcadeIndigoDark.copy(alpha = 0.93f),
                border = BorderStroke(2.dp, accent),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .widthIn(max = 328.dp)
                    .testTag("voice_reaction_bubble")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .scale(if (voicesEnabled) 0.95f + waveA * 0.14f else 1f)
                                .background(accent.copy(alpha = 0.25f), CircleShape)
                        )
                        if (bubble.chaserSpeaker != null) {
                            ChaserAvatar(
                                chaser = bubble.chaserSpeaker,
                                size = 38.dp,
                                borderWidth = 2.dp,
                                borderColor = accent
                            )
                        } else {
                            CharacterAvatar(
                                character = bubble.speaker,
                                size = 38.dp,
                                borderWidth = 2.dp,
                                borderColor = accent
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "${bubble.speakerName} $emotionEmoji",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (bubble.chaserSpeaker != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = accent.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "PERSEGUIDOR",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        color = accent,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            if (voicesEnabled) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.height(11.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height((4f + 7f * waveA).dp)
                                            .background(accent, RoundedCornerShape(2.dp))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height((4f + 7f * waveB).dp)
                                            .background(Color.White, RoundedCornerShape(2.dp))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height((4f + 6f * waveA).dp)
                                            .background(accent, RoundedCornerShape(2.dp))
                                    )
                                }
                            }
                        }

                        Text(
                            text = "«${bubble.text}»",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.5.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
