package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.AccessoryStyle
import com.example.game.ActiveVehicleRuntimeState
import com.example.game.EscapeVehicleType
import com.example.game.FamilyCharacter
import com.example.game.GameUiState
import com.example.game.OutfitStyle
import com.example.game.VehicleRidePhase
import com.example.game.VehicleSkinStyle
import com.example.game.VehicleUpgradeStat
import com.example.ui.components.AnimatedRunnerFigure
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.VehicleRunner3DComposite
import com.example.ui.components.VehicleShopSection
import com.example.ui.theme.ArcadeIndigo
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan
import kotlin.math.PI

private enum class ShopCategory {
    OUTFITS,
    ACCESSORIES,
    VEHICLES
}

@Composable
fun CustomizationShopScreen(
    state: GameUiState,
    onUnlockOrEquipOutfit: (FamilyCharacter, OutfitStyle) -> Unit,
    onUnlockOrEquipAccessory: (FamilyCharacter, AccessoryStyle) -> Unit,
    onBackToLobby: () -> Unit,
    onStartGame: () -> Unit,
    onUpgradeVehicleStat: (EscapeVehicleType, VehicleUpgradeStat) -> Unit = { _, _ -> },
    onUnlockOrEquipVehicleSkin: (EscapeVehicleType, VehicleSkinStyle) -> Unit = { _, _ -> }
) {
    BackHandler { onBackToLobby() }

    var inspectedCharacter by remember { mutableStateOf(state.selectedRunner) }
    var activeCategory by remember { mutableStateOf(ShopCategory.OUTFITS) }
    var inspectedVehicle by remember {
        mutableStateOf(EscapeVehicleType.forRunner(state.selectedRunner) ?: EscapeVehicleType.ELECTRIC_SCOOTER)
    }

    val loadout = state.loadoutFor(inspectedCharacter)

    val infiniteTransition = rememberInfiniteTransition(label = "shop_preview_run")
    val previewPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 740, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shop_stride"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ArcadeIndigoDark,
                        Color(0xFF1D2658),
                        Color(0xFF11162E)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar: Back, Title, Coin Wallet
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToLobby,
                        modifier = Modifier.testTag("shop_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver al inicio",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Tienda Familiar",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "Viste a Giuly, Ludma, Nestor y Caro",
                            style = MaterialTheme.typography.bodySmall,
                            color = WifiCyan
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF4A3100),
                    border = BorderStroke(1.5.dp, MangoGold),
                    modifier = Modifier.testTag("shop_coin_balance")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = MangoGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${state.coins} 🪙",
                            style = MaterialTheme.typography.titleMedium,
                            color = MangoGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // 4 Family Character Selector Tabs (Giuly, Ludma, Nestor, Caro) — hidden in Vehicles tab
            // since VehicleShopSection provides its own dedicated 3-runner vehicle selector
            if (activeCategory != ShopCategory.VEHICLES) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                FamilyCharacter.entries.forEach { character ->
                    val selected = inspectedCharacter == character
                    Surface(
                        onClick = {
                            inspectedCharacter = character
                            EscapeVehicleType.forRunner(character)?.let { inspectedVehicle = it }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            character.accentColor.copy(alpha = 0.28f)
                        } else {
                            Color.White.copy(alpha = 0.08f)
                        },
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) character.accentColor else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_char_${character.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CharacterAvatar(
                                character = character,
                                size = 40.dp,
                                borderWidth = if (selected) 2.5.dp else 1.5.dp
                            )
                            Text(
                                text = character.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            }

            // Live 3D Animated Preview Stage
            val isVehiclesTab = activeCategory == ShopCategory.VEHICLES
            Card(
                shape = RoundedCornerShape(if (isVehiclesTab) 20.dp else 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.07f)),
                border = BorderStroke(1.5.dp, inspectedCharacter.accentColor.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = if (isVehiclesTab) 4.dp else 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    inspectedCharacter.accentColor.copy(alpha = 0.20f),
                                    Color.Transparent,
                                    WifiCyan.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(
                            horizontal = if (isVehiclesTab) 12.dp else 16.dp,
                            vertical = if (isVehiclesTab) 8.dp else 12.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isVehiclesTab) 12.dp else 16.dp)
                ) {
                    val previewBoxHeight = if (isVehiclesTab) 84.dp else 146.dp
                    val previewFigureHeight = if (isVehiclesTab) 80.dp else 140.dp
                    Box(
                        modifier = Modifier.size(width = if (isVehiclesTab) 104.dp else 128.dp, height = previewBoxHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        if (activeCategory == ShopCategory.VEHICLES) {
                            val vehOwner = inspectedVehicle.owner
                            val vehUpgrades = state.vehicleUpgradeFor(inspectedVehicle)
                            val vehOwnerLoadout = state.loadoutFor(vehOwner)
                            VehicleRunner3DComposite(
                                character = vehOwner,
                                runPhase = previewPhase,
                                height = previewFigureHeight,
                                vehicleState = ActiveVehicleRuntimeState(
                                    vehicle = inspectedVehicle,
                                    phase = VehicleRidePhase.RIDING,
                                    transitionProgress = 1f,
                                    energyPercent = 100f,
                                    remainingSec = vehUpgrades.effectiveDurationSec,
                                    maxDurationSec = vehUpgrades.effectiveDurationSec,
                                    armorHitsRemaining = vehUpgrades.effectiveArmorHits,
                                    armorHitsMax = vehUpgrades.effectiveArmorHits
                                ),
                                vehicleUpgrades = vehUpgrades,
                                holdingPhone = inspectedVehicle != EscapeVehicleType.COMPACT_CAR,
                                outfitStyle = vehOwnerLoadout.outfit,
                                accessoryStyle = vehOwnerLoadout.accessory,
                                showDust = true,
                                chasePerspective = false
                            )
                        } else {
                            AnimatedRunnerFigure(
                                character = inspectedCharacter,
                                runPhase = previewPhase,
                                height = previewFigureHeight,
                                holdingPhone = inspectedCharacter != FamilyCharacter.CARO,
                                outfitStyle = loadout.outfit,
                                accessoryStyle = loadout.accessory,
                                showDust = true
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(if (isVehiclesTab) 3.dp else 6.dp)
                    ) {
                        val previewChar = if (isVehiclesTab) inspectedVehicle.owner else inspectedCharacter
                        val previewVehicle = EscapeVehicleType.forRunner(previewChar)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = previewChar.accentColor
                        ) {
                            Text(
                                text = if (isVehiclesTab) {
                                    "VEHÍCULO EXCLUSIVO"
                                } else {
                                    previewChar.roleLabel.uppercase()
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = if (isVehiclesTab) {
                                "${inspectedVehicle.emoji} ${inspectedVehicle.displayName}"
                            } else {
                                previewChar.displayName
                            },
                            style = if (isVehiclesTab) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isVehiclesTab) {
                            val vehUpg = state.vehicleUpgradeFor(inspectedVehicle)
                            Text(
                                text = "👤 ${inspectedVehicle.owner.displayName} · 🎨 ${vehUpg.equippedSkin.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MangoGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = inspectedVehicle.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = "👕 Ropa: ${loadout.outfit.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MangoGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "✨ Accesorio: ${loadout.accessory.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = WifiCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (previewVehicle != null) {
                                    "${previewVehicle.emoji} Vehículo: ${previewVehicle.displayName}"
                                } else {
                                    "Los objetos desbloqueados sirven para los 4 personajes."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.76f)
                            )
                        }
                    }
                }
            }

            // Category Switcher (Outfits vs Accessories vs Vehicles)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShopCategoryChip(
                    label = "👕 Ropa",
                    selected = activeCategory == ShopCategory.OUTFITS,
                    onClick = { activeCategory = ShopCategory.OUTFITS },
                    testTag = "shop_tab_outfits",
                    modifier = Modifier.weight(1f)
                )
                ShopCategoryChip(
                    label = "🕶️ Accesorios",
                    selected = activeCategory == ShopCategory.ACCESSORIES,
                    onClick = { activeCategory = ShopCategory.ACCESSORIES },
                    testTag = "shop_tab_accessories",
                    modifier = Modifier.weight(1f)
                )
                ShopCategoryChip(
                    label = "🚗 Vehículos",
                    selected = activeCategory == ShopCategory.VEHICLES,
                    onClick = { activeCategory = ShopCategory.VEHICLES },
                    testTag = "shop_tab_vehicles",
                    modifier = Modifier.weight(1f)
                )
            }

            if (activeCategory == ShopCategory.VEHICLES) {
                VehicleShopSection(
                    state = state,
                    selectedVehicle = inspectedVehicle,
                    onSelectVehicle = { vehicle ->
                        inspectedVehicle = vehicle
                        inspectedCharacter = vehicle.owner
                    },
                    onUpgradeStat = onUpgradeVehicleStat,
                    onUnlockOrEquipSkin = onUnlockOrEquipVehicleSkin,
                    modifier = Modifier.weight(1f)
                )
            } else {
                // Cosmetic Items 2-Column Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (activeCategory == ShopCategory.OUTFITS) {
                        items(OutfitStyle.entries, key = { it.id }) { outfit ->
                            val unlocked = outfit.id in state.unlockedItemIds
                            val equipped = loadout.outfit == outfit
                            val canAfford = !outfit.isAchievementExclusive && state.coins >= outfit.price
                            CosmeticItemCard(
                                title = outfit.displayName,
                                subtitle = if (!unlocked && outfit.exclusiveAchievementHint != null) {
                                    outfit.exclusiveAchievementHint
                                } else {
                                    outfit.subtitle
                                },
                                price = outfit.price,
                                accent = outfit.previewColor,
                                isOutfit = true,
                                unlocked = unlocked,
                                equipped = equipped,
                                canAfford = canAfford,
                                isAchievementExclusive = outfit.isAchievementExclusive,
                                onClick = { onUnlockOrEquipOutfit(inspectedCharacter, outfit) },
                                testTag = "shop_item_${outfit.id}"
                            )
                        }
                    } else {
                        items(AccessoryStyle.entries, key = { it.id }) { accessory ->
                            val unlocked = accessory.id in state.unlockedItemIds
                            val equipped = loadout.accessory == accessory
                            val canAfford = state.coins >= accessory.price
                            CosmeticItemCard(
                                title = accessory.displayName,
                                subtitle = accessory.subtitle,
                                price = accessory.price,
                                accent = accessory.previewColor,
                                isOutfit = false,
                                unlocked = unlocked,
                                equipped = equipped,
                                canAfford = canAfford,
                                onClick = { onUnlockOrEquipAccessory(inspectedCharacter, accessory) },
                                testTag = "shop_item_${accessory.id}"
                            )
                        }
                    }
                }
            }

            // Bottom Action Bar
            Surface(
                color = ArcadeIndigoDark.copy(alpha = 0.96f),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onStartGame,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EnergyHigh,
                            contentColor = ArcadeIndigoDark
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shop_play_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "¡PROBAR LOOKS EN EL BARRIO!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) WifiCyan else Color.White.copy(alpha = 0.09f),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (selected) WifiCyan else Color.White.copy(alpha = 0.18f)
        ),
        modifier = modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) ArcadeIndigoDark else Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun CosmeticItemCard(
    title: String,
    subtitle: String,
    price: Int,
    accent: Color,
    isOutfit: Boolean,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    isAchievementExclusive: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val borderColor = when {
        equipped -> EnergyHigh
        unlocked -> accent.copy(alpha = 0.75f)
        isAchievementExclusive -> MangoGold.copy(alpha = 0.75f)
        canAfford -> MangoGold.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.16f)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (equipped) {
                EnergyHigh.copy(alpha = 0.16f)
            } else {
                Color.White.copy(alpha = 0.08f)
            }
        ),
        border = BorderStroke(if (equipped) 2.5.dp else 1.2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.22f),
                border = BorderStroke(2.dp, accent),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isOutfit) Icons.Rounded.Checkroom else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (!unlocked && isAchievementExclusive) MangoGold else Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2
            )

            // Action / Status Pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    equipped -> EnergyHigh
                    unlocked -> WifiCyan
                    isAchievementExclusive -> Color(0xFF4A3100)
                    canAfford -> MangoGold
                    else -> Color.White.copy(alpha = 0.14f)
                },
                border = if (!unlocked && isAchievementExclusive) BorderStroke(1.dp, MangoGold) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when {
                        equipped -> {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ArcadeIndigoDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "EQUIPADO",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcadeIndigoDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        unlocked -> {
                            Text(
                                text = "EQUIPAR",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcadeIndigoDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        isAchievementExclusive -> {
                            Text(
                                text = "🏆 VER LOGRO",
                                style = MaterialTheme.typography.labelSmall,
                                color = MangoGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (canAfford) ArcadeIndigoDark else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$price 🪙",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (canAfford) ArcadeIndigoDark else Color.White.copy(alpha = 0.65f),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
