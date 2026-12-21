package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.ChaserType
import com.example.game.FamilyCharacter
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.EnergyMid
import com.example.ui.theme.WifiCyan

@Composable
fun CharacterAvatar(
    character: FamilyCharacter,
    size: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 3.dp,
    borderColor: Color = character.accentColor,
    glowingWifi: Boolean = false,
    warningGlow: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (glowingWifi || warningGlow) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatar_pulse"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (glowingWifi || warningGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                (if (warningGlow) EnergyLow else WifiCyan).copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        Image(
            painter = painterResource(id = character.imageRes),
            contentDescription = "${character.displayName} - ${character.roleLabel}",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(if (glowingWifi || warningGlow) 3.dp else 0.dp)
                .clip(CircleShape)
                .border(borderWidth, borderColor, CircleShape)
        )
    }
}

@Composable
fun ChaserAvatar(
    chaser: ChaserType,
    size: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 3.dp,
    borderColor: Color = chaser.accentColor,
    warningGlow: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "chaser_avatar_glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (warningGlow) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chaser_avatar_pulse"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (warningGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                chaser.accentColor.copy(alpha = 0.68f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        Image(
            painter = painterResource(id = chaser.portraitRes),
            contentDescription = "${chaser.displayName} - ${chaser.roleLabel}",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(if (warningGlow) 3.dp else 0.dp)
                .clip(CircleShape)
                .border(borderWidth, borderColor, CircleShape)
        )
    }
}

@Composable
fun EnergyMeterBar(
    energy: Float,
    inWifiZone: Boolean,
    caroDraining: Boolean,
    modifier: Modifier = Modifier,
    chaserName: String = "Caro"
) {
    val fraction = (energy / 100f).coerceIn(0f, 1f)
    val barColor by animateColorAsState(
        targetValue = when {
            inWifiZone -> WifiCyan
            energy > 55f -> EnergyHigh
            energy > 28f -> EnergyMid
            else -> EnergyLow
        },
        label = "energy_bar_color"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (inWifiZone) Icons.Rounded.Wifi else Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = when {
                        inWifiZone -> "¡Recargando WiFi!"
                        caroDraining -> "¡$chaserName baja energía!"
                        else -> "Energía"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (caroDraining) EnergyLow else Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${energy.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = barColor,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(barColor, barColor.copy(alpha = 0.8f))
                        )
                    )
            )
        }
    }
}

@Composable
fun CaroProximityBar(
    caroDistance: Float,
    modifier: Modifier = Modifier,
    chaser: ChaserType = ChaserType.CARO
) {
    // 0m = chaser caught you (bar full danger), 100m = safe
    val dangerFraction = (1f - (caroDistance / 100f)).coerceIn(0f, 1f)
    val isCritical = caroDistance < 26f
    val dangerColor by animateColorAsState(
        targetValue = when {
            isCritical -> EnergyLow
            caroDistance < 42f -> EnergyMid
            else -> chaser.accentColor.copy(alpha = 0.88f)
        },
        label = "caro_bar_color"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                    contentDescription = null,
                    tint = dangerColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = when {
                        isCritical -> "🚨 ¡${chaser.shortName} AL LÍMITE!"
                        caroDistance < 38f -> "¡${chaser.shortName} muy cerca!"
                        else -> "${chaser.shortName} atrás"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCritical) EnergyLow else Color.White,
                    fontWeight = if (isCritical) FontWeight.ExtraBold else FontWeight.Bold
                )
            }
            Text(
                text = "${caroDistance.toInt()}m",
                style = MaterialTheme.typography.labelSmall,
                color = dangerColor,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .border(
                    width = if (isCritical) 1.5.dp else 1.dp,
                    color = if (isCritical) EnergyLow else Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(dangerFraction)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(chaser.accentColor, dangerColor)
                        )
                    )
            )
        }
    }
}
