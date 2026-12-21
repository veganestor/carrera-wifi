package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.FamilyCharacter
import com.example.game.GameUiState
import com.example.game.HomeRechargeMode
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.ChaserAvatar
import com.example.ui.components.EnergyMeterBar
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan

@Composable
fun HomeRechargeScreen(
    state: GameUiState,
    onSelectMode: (HomeRechargeMode) -> Unit,
    onTapBoost: () -> Unit,
    onLeaveHome: () -> Unit
) {
    BackHandler { onLeaveHome() }
    val chaser = state.activeChaser

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1D1528))
    ) {
        // Realistic 3D suburban bedroom & TV illustration backdrop
        Image(
            painter = painterResource(id = R.drawable.img_suburbs_home_1797782309988),
            contentDescription = stringResource(id = R.string.cd_home_room),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF191026).copy(alpha = 0.88f),
                            Color(0xFF191026).copy(alpha = 0.65f),
                            Color(0xFF191026).copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header with active runner + Giuly & Ludma chilling
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.home_recharge_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MangoGold
                        )
                        Text(
                            text = stringResource(id = R.string.home_recharge_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CharacterAvatar(
                            character = FamilyCharacter.GIULY,
                            size = 46.dp,
                            glowingWifi = state.homeRechargeMode != HomeRechargeMode.NONE
                        )
                        CharacterAvatar(
                            character = FamilyCharacter.LUDMA,
                            size = 46.dp,
                            glowingWifi = state.homeRechargeMode != HomeRechargeMode.NONE
                        )
                    }
                }

                // Live Energy & Caro Footsteps Suspicion meters
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ArcadeIndigoDark.copy(alpha = 0.88f)
                    ),
                    border = BorderStroke(1.5.dp, WifiCyan.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EnergyMeterBar(
                            energy = state.energy,
                            inWifiZone = state.homeRechargeMode != HomeRechargeMode.NONE && !state.homeBustedByCaro,
                            caroDraining = state.homeBustedByCaro,
                            chaserName = chaser.shortName
                        )

                        // Chaser peeking / footsteps suspicion gauge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ChaserAvatar(
                                chaser = chaser,
                                size = 44.dp,
                                borderColor = chaser.accentColor,
                                warningGlow = state.homeCaroSuspicion > 65f
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (state.homeBustedByCaro) {
                                            "¡${chaser.displayName} abrió la puerta!"
                                        } else {
                                            "Pasos de ${chaser.shortName} en el pasillo"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.homeCaroSuspicion > 70f) EnergyLow else Color.White
                                    )
                                    Text(
                                        text = "${state.homeCaroSuspicion.toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = chaser.accentColor,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(alpha = 0.45f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth((state.homeCaroSuspicion / 100f).coerceIn(0f, 1f))
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.horizontalGradient(listOf(MangoGold, chaser.accentColor, EnergyLow))
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // Busted Alert OR Choice Cards (Bed with Phone vs Watch TV)
                if (state.homeBustedByCaro) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = chaser.accentColor.copy(alpha = 0.92f)),
                        border = BorderStroke(2.dp, MangoGold)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = MangoGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "¡${chaser.displayName.uppercase()} TE DESCUBRIÓ!",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "\"${chaser.signatureIntroQuote}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.95f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Option 1: Bed with Phone
                    RechargeOptionCard(
                        title = stringResource(id = R.string.bed_option_title),
                        description = stringResource(id = R.string.bed_option_desc),
                        badge = "⚡ Recarga Súper Rápida",
                        selected = state.homeRechargeMode == HomeRechargeMode.BED_WITH_PHONE,
                        accent = WifiCyan,
                        icon = {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Rounded.Bed, contentDescription = null, tint = WifiCyan, modifier = Modifier.size(28.dp))
                                Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = MangoGold, modifier = Modifier.size(22.dp))
                            }
                        },
                        onClick = { onSelectMode(HomeRechargeMode.BED_WITH_PHONE) },
                        testTag = "home_option_bed"
                    )

                    // Option 2: Watching TV
                    RechargeOptionCard(
                        title = stringResource(id = R.string.tv_option_title),
                        description = stringResource(id = R.string.tv_option_desc),
                        badge = "🛡️ Calma y aleja a ${chaser.shortName}",
                        selected = state.homeRechargeMode == HomeRechargeMode.WATCHING_TV,
                        accent = MangoGold,
                        icon = {
                            Icon(Icons.Rounded.Tv, contentDescription = null, tint = MangoGold, modifier = Modifier.size(30.dp))
                        },
                        onClick = { onSelectMode(HomeRechargeMode.WATCHING_TV) },
                        testTag = "home_option_tv"
                    )

                    // Active Tap-Boost interaction when a mode is selected!
                    if (state.homeRechargeMode != HomeRechargeMode.NONE) {
                        Button(
                            onClick = onTapBoost,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WifiCyan,
                                contentColor = ArcadeIndigoDark
                            ),
                            contentPadding = PaddingValues(vertical = 15.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_boost_tap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.homeRechargeMode == HomeRechargeMode.BED_WITH_PHONE) {
                                    "¡TOCA PARA SCROLLEAR BAJO LA FRAZADA! (+⚡)"
                                } else {
                                    "¡TOCA PARA SUBIR EL VOLUMEN DE LA TELE! (+⚡)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Escape back to the City Runner button
            Button(
                onClick = onLeaveHome,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EnergyHigh,
                    contentColor = ArcadeIndigoDark
                ),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("return_to_city_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.homeBustedByCaro) {
                        "¡ESCAPAR A LA CIUDAD AHORA!"
                    } else {
                        "¡VOLVER A LA CIUDAD CON ${state.energy.toInt()}% ENERGÍA!"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun RechargeOptionCard(
    title: String,
    description: String,
    badge: String,
    selected: Boolean,
    accent: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                accent.copy(alpha = 0.24f)
            } else {
                ArcadeIndigoDark.copy(alpha = 0.82f)
            }
        ),
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.2.dp,
            color = if (selected) accent else Color.White.copy(alpha = 0.22f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    icon()
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.84f)
                )
            }
        }
    }
}
