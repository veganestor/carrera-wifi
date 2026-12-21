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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.EscapeVehicleType
import com.example.game.FamilyCharacter
import com.example.game.GameUiState
import com.example.game.VehicleSkinStyle
import com.example.game.VehicleUpgradeStat
import com.example.game.VehicleUpgradeState
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan
import java.util.Locale

/**
 * Dedicated "Vehículos" garage section inside CustomizationShopScreen:
 * displays per-character exclusive vehicle specs, 5 coin-upgradeable stats,
 * and 4 unlockable/equippable visual styles.
 */
@Composable
fun VehicleShopSection(
    state: GameUiState,
    selectedVehicle: EscapeVehicleType,
    onSelectVehicle: (EscapeVehicleType) -> Unit,
    onUpgradeStat: (EscapeVehicleType, VehicleUpgradeStat) -> Unit,
    onUnlockOrEquipSkin: (EscapeVehicleType, VehicleSkinStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val upgrades = state.vehicleUpgradeFor(selectedVehicle)

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vehicle_shop_section"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Exclusive Vehicle Selector Row (Giuly 🛴 / Ludma 🚲 / Néstor 🚗)
        item(key = "vehicle_selector_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EscapeVehicleType.entries.forEach { vehicle ->
                    val isSelected = vehicle == selectedVehicle
                    Surface(
                        onClick = { onSelectVehicle(vehicle) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) vehicle.accentColor.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) vehicle.accentColor else Color.White.copy(alpha = 0.18f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_vehicle_select_${vehicle.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(text = vehicle.emoji, fontSize = 20.sp)
                            Text(
                                text = vehicle.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = vehicle.owner.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = vehicle.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Vehicle Profile & Live Effective Stats Card
        item(key = "vehicle_profile_card") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                border = BorderStroke(1.2.dp, upgrades.resolvedPrimaryColor.copy(alpha = 0.7f))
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
                        Text(
                            text = "${selectedVehicle.emoji} ${selectedVehicle.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = upgrades.resolvedPrimaryColor.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = upgrades.equippedSkin.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = upgrades.resolvedPrimaryColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = selectedVehicle.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VehicleStatBadge(
                            label = "🔋 ${String.format(Locale.US, "%.1f", upgrades.effectiveDurationSec)}s",
                            modifier = Modifier.weight(1f)
                        )
                        VehicleStatBadge(
                            label = "⚡ ${String.format(Locale.US, "%.0f", upgrades.effectiveCooldownSec)}s",
                            modifier = Modifier.weight(1f)
                        )
                        VehicleStatBadge(
                            label = "🚀 +${((upgrades.effectiveSpeedMultiplier - 1f) * 100).toInt()}%",
                            modifier = Modifier.weight(1f)
                        )
                        VehicleStatBadge(
                            label = "🛡️ ${upgrades.effectiveArmorHits}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Section Header: 5 Performance Upgrades
        item(key = "upgrades_header") {
            Text(
                text = "🔧 Mejoras con Monedas",
                style = MaterialTheme.typography.titleSmall,
                color = MangoGold,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(VehicleUpgradeStat.entries, key = { "stat_${selectedVehicle.id}_${it.id}" }) { stat ->
            VehicleUpgradeRow(
                vehicle = selectedVehicle,
                stat = stat,
                upgrades = upgrades,
                coins = state.coins,
                onUpgrade = { onUpgradeStat(selectedVehicle, stat) }
            )
        }

        // Section Header: 4 Visual Skins
        item(key = "skins_header") {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "🎨 Personalización Visual",
                style = MaterialTheme.typography.titleSmall,
                color = WifiCyan,
                fontWeight = FontWeight.ExtraBold
            )
        }

        item(key = "skins_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VehicleSkinStyle.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { skin ->
                            val unlocked = skin.id in state.unlockedVehicleSkinIds
                            val equipped = upgrades.equippedSkin == skin
                            val canAfford = state.coins >= skin.price
                            VehicleSkinCard(
                                vehicle = selectedVehicle,
                                skin = skin,
                                unlocked = unlocked,
                                equipped = equipped,
                                canAfford = canAfford,
                                onClick = { onUnlockOrEquipSkin(selectedVehicle, skin) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleStatBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ArcadeIndigoDark.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VehicleUpgradeRow(
    vehicle: EscapeVehicleType,
    stat: VehicleUpgradeStat,
    upgrades: VehicleUpgradeState,
    coins: Int,
    onUpgrade: () -> Unit
) {
    val level = upgrades.levelFor(stat)
    val nextCost = stat.costForNextLevel(level)
    val isMaxed = nextCost == null
    val canAfford = nextCost != null && coins >= nextCost

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
        border = BorderStroke(
            width = 1.dp,
            color = if (isMaxed) EnergyHigh.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f)
        )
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
                color = vehicle.accentColor.copy(alpha = 0.20f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = stat.emoji, fontSize = 18.sp)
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
                        text = stat.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Nv.$level/${stat.maxLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMaxed) EnergyHigh else MangoGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = stat.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(stat.maxLevel) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (idx < level) EnergyHigh else Color.White.copy(alpha = 0.16f)
                                )
                        )
                    }
                }
            }

            Button(
                onClick = onUpgrade,
                enabled = !isMaxed,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isMaxed -> EnergyHigh.copy(alpha = 0.25f)
                        canAfford -> MangoGold
                        else -> Color.White.copy(alpha = 0.14f)
                    },
                    contentColor = when {
                        canAfford -> ArcadeIndigoDark
                        else -> Color.White
                    },
                    disabledContainerColor = EnergyHigh.copy(alpha = 0.22f),
                    disabledContentColor = EnergyHigh
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier.testTag("upgrade_vehicle_${vehicle.id}_${stat.id}")
            ) {
                Text(
                    text = if (isMaxed) "MÁX ✓" else "$nextCost 🪙",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun VehicleSkinCard(
    vehicle: EscapeVehicleType,
    skin: VehicleSkinStyle,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatchPrimary = skin.primaryColor ?: vehicle.accentColor
    val swatchAccent = skin.accentColor ?: vehicle.secondaryColor

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (equipped) swatchPrimary.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f)
        ),
        border = BorderStroke(
            width = if (equipped) 2.dp else 1.dp,
            color = if (equipped) swatchPrimary else Color.White.copy(alpha = 0.16f)
        ),
        modifier = modifier.testTag("vehicle_skin_${vehicle.id}_${skin.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(swatchPrimary, swatchAccent)))
                )
                Text(
                    text = skin.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = skin.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.74f),
                maxLines = 2
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when {
                    equipped -> EnergyHigh
                    unlocked -> WifiCyan.copy(alpha = 0.22f)
                    canAfford -> MangoGold
                    else -> Color.White.copy(alpha = 0.12f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            equipped -> "EQUIPADO ✓"
                            unlocked -> "EQUIPAR"
                            else -> "${skin.price} 🪙"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            equipped || (!unlocked && canAfford) -> ArcadeIndigoDark
                            unlocked -> WifiCyan
                            else -> Color.White.copy(alpha = 0.65f)
                        },
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
