package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.game.ChallengeItemUi
import com.example.game.GameUiState
import com.example.game.MissionCatalog
import com.example.game.OutfitStyle
import com.example.ui.components.AnimatedRunnerFigure
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan
import kotlin.math.PI

private enum class MissionsTab {
    DAILY,
    ACHIEVEMENTS
}

@Composable
fun MissionsScreen(
    state: GameUiState,
    onClaimDailyMission: (String) -> Unit,
    onClaimDailyBonusChest: () -> Unit,
    onClaimAchievement: (String) -> Unit,
    onDismissOutfitBanner: () -> Unit,
    onOpenShop: () -> Unit,
    onBackToLobby: () -> Unit,
    onStartGame: () -> Unit
) {
    BackHandler { onBackToLobby() }

    var activeTab by remember {
        mutableStateOf(
            if (state.missionsInitialTabIsAchievements) MissionsTab.ACHIEVEMENTS else MissionsTab.DAILY
        )
    }

    LaunchedEffect(state.missionsInitialTabIsAchievements) {
        if (state.missionsInitialTabIsAchievements) {
            activeTab = MissionsTab.ACHIEVEMENTS
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "missions_preview_run")
    val previewPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 740, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "missions_stride"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ArcadeIndigoDark,
                        Color(0xFF1C2352),
                        Color(0xFF10152B)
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
            // Top Bar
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
                        modifier = Modifier.testTag("missions_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver al inicio",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Misiones y Logros",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "Gana monedas extra y trajes exclusivos",
                            style = MaterialTheme.typography.bodySmall,
                            color = WifiCyan
                        )
                    }
                }

                Surface(
                    onClick = onOpenShop,
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF4A3100),
                    border = BorderStroke(1.5.dp, MangoGold),
                    modifier = Modifier.testTag("missions_coin_balance")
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

            // Celebratory Exclusive Outfit Unlocked Banner!
            AnimatedVisibility(visible = state.recentlyUnlockedOutfitBanner != null) {
                state.recentlyUnlockedOutfitBanner?.let { unlockedOutfit ->
                    UnlockedOutfitCelebrationBanner(
                        outfit = unlockedOutfit,
                        state = state,
                        previewPhase = previewPhase,
                        onOpenShop = onOpenShop,
                        onDismiss = onDismissOutfitBanner
                    )
                }
            }

            // Tab Switcher: Daily Missions vs Achievements
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MissionsTabButton(
                    label = "📅 Misiones Diarias",
                    badgeCount = state.claimableDailyCount,
                    selected = activeTab == MissionsTab.DAILY,
                    onClick = { activeTab = MissionsTab.DAILY },
                    testTag = "missions_tab_daily",
                    modifier = Modifier.weight(1f)
                )
                MissionsTabButton(
                    label = "🏆 Logros",
                    badgeCount = state.claimableAchievementsCount,
                    selected = activeTab == MissionsTab.ACHIEVEMENTS,
                    onClick = { activeTab = MissionsTab.ACHIEVEMENTS },
                    testTag = "missions_tab_achievements",
                    modifier = Modifier.weight(1f)
                )
            }

            // Content List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (activeTab == MissionsTab.DAILY) {
                    item(key = "daily_bonus_chest") {
                        DailyBonusChestCard(
                            claimedCount = state.dailyMissionsClaimedCount,
                            requiredCount = MissionCatalog.DAILY_BONUS_CHEST_REQUIRED,
                            chestReady = state.dailyBonusChestReady,
                            chestClaimed = state.dailyBonusChestClaimed,
                            dayKey = state.missionDayKey,
                            onClaimChest = onClaimDailyBonusChest
                        )
                    }

                    items(state.dailyMissions, key = { it.id }) { mission ->
                        ChallengeCard(
                            item = mission,
                            onClaim = { onClaimDailyMission(mission.id) },
                            testTag = "daily_mission_${mission.id}"
                        )
                    }
                } else {
                    item(key = "achievements_summary") {
                        val completedAch = state.achievements.count { it.claimed }
                        val exclusiveUnlocked = OutfitStyle.entries.count {
                            it.isAchievementExclusive && it.id in state.unlockedItemIds
                        }
                        val totalExclusive = OutfitStyle.entries.count { it.isAchievementExclusive }
                        AchievementsSummaryCard(
                            completedCount = completedAch,
                            totalCount = state.achievements.size,
                            unlockedOutfits = exclusiveUnlocked,
                            totalExclusiveOutfits = totalExclusive
                        )
                    }

                    items(state.achievements, key = { it.id }) { achievement ->
                        ChallengeCard(
                            item = achievement,
                            onClaim = { onClaimAchievement(achievement.id) },
                            testTag = "achievement_${achievement.id}"
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenShop,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MangoGold,
                            contentColor = ArcadeIndigoDark
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("missions_open_shop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TIENDA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Button(
                        onClick = onStartGame,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EnergyHigh,
                            contentColor = ArcadeIndigoDark
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("missions_play_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "¡CORRER Y COMPLETAR!",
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
}

@Composable
private fun MissionsTabButton(
    label: String,
    badgeCount: Int,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) WifiCyan else Color.White.copy(alpha = 0.09f),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (selected) WifiCyan else Color.White.copy(alpha = 0.18f)
        ),
        modifier = modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) ArcadeIndigoDark else Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = SunsetCoral
                ) {
                    Text(
                        text = "$badgeCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyBonusChestCard(
    claimedCount: Int,
    requiredCount: Int,
    chestReady: Boolean,
    chestClaimed: Boolean,
    dayKey: String,
    onClaimChest: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = (claimedCount.toFloat() / requiredCount).coerceIn(0f, 1f),
        label = "chest_progress"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (chestReady) {
                MangoGold.copy(alpha = 0.22f)
            } else {
                Color.White.copy(alpha = 0.08f)
            }
        ),
        border = BorderStroke(
            width = if (chestReady) 2.dp else 1.2.dp,
            color = if (chestReady) MangoGold else MangoGold.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MangoGold.copy(alpha = 0.24f),
                        border = BorderStroke(1.5.dp, MangoGold),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = MangoGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Cofre Diario de la Familia",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Reclama $requiredCount misiones hoy ($dayKey)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF4A3100),
                    border = BorderStroke(1.dp, MangoGold)
                ) {
                    Text(
                        text = "+${MissionCatalog.DAILY_BONUS_CHEST_COINS} 🪙",
                        style = MaterialTheme.typography.labelMedium,
                        color = MangoGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (chestClaimed) EnergyHigh else MangoGold,
                trackColor = Color.White.copy(alpha = 0.14f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${claimedCount.coerceAtMost(requiredCount)} / $requiredCount misiones reclamadas",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (chestReady) MangoGold else Color.White.copy(alpha = 0.8f)
                )

                when {
                    chestClaimed -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EnergyHigh,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "¡Abierto hoy!",
                                style = MaterialTheme.typography.labelMedium,
                                color = EnergyHigh,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    chestReady -> {
                        Button(
                            onClick = onClaimChest,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MangoGold,
                                contentColor = ArcadeIndigoDark
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("claim_daily_bonus_chest")
                        ) {
                            Text(
                                text = "¡ABRIR COFRE!",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = "Sigue corriendo",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsSummaryCard(
    completedCount: Int,
    totalCount: Int,
    unlockedOutfits: Int,
    totalExclusiveOutfits: Int
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = BerryMom.copy(alpha = 0.16f)),
        border = BorderStroke(1.5.dp, BerryMom.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MangoGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, MangoGold),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MangoGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Sala de Trofeos Familiar",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "$completedCount/$totalCount logros · $unlockedOutfits/$totalExclusiveOutfits trajes exclusivos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MangoGold
                    )
                }
            }
        }
    }
}

@Composable
private fun ChallengeCard(
    item: ChallengeItemUi,
    onClaim: () -> Unit,
    testTag: String
) {
    val animatedProgress by animateFloatAsState(
        targetValue = item.progress,
        label = "challenge_progress_${item.id}"
    )

    val borderColor = when {
        item.isClaimable -> EnergyHigh
        item.claimed -> Color.White.copy(alpha = 0.16f)
        else -> item.accentColor.copy(alpha = 0.45f)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                item.isClaimable -> EnergyHigh.copy(alpha = 0.16f)
                item.claimed -> Color.White.copy(alpha = 0.05f)
                else -> Color.White.copy(alpha = 0.09f)
            }
        ),
        border = BorderStroke(if (item.isClaimable) 2.dp else 1.2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = item.accentColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, item.accentColor),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = item.emoji, fontSize = 22.sp)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (item.isCompleted) EnergyHigh else item.accentColor,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${item.current} / ${item.target}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.isCompleted) EnergyHigh else Color.White.copy(alpha = 0.82f),
                        fontWeight = FontWeight.Bold
                    )

                    // Rewards + Claim action
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF4A3100),
                            border = BorderStroke(1.dp, MangoGold.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = "+${item.rewardCoins} 🪙",
                                style = MaterialTheme.typography.labelSmall,
                                color = MangoGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        item.rewardOutfit?.let { outfit ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = outfit.previewColor.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, outfit.previewColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Checkroom,
                                        contentDescription = null,
                                        tint = outfit.previewColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = outfit.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action Footer when Claimable or Claimed
            if (item.isClaimable) {
                Button(
                    onClick = onClaim,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EnergyHigh,
                        contentColor = ArcadeIndigoDark
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_btn_${item.id}")
                ) {
                    Text(
                        text = if (item.rewardOutfit != null) {
                            "🎁 RECLAMAR +${item.rewardCoins} 🪙 Y TRAJE ${item.rewardOutfit.displayName.uppercase()}"
                        } else {
                            "🎁 RECLAMAR +${item.rewardCoins} 🪙"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (item.claimed) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EnergyHigh,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Recompensa reclamada",
                        style = MaterialTheme.typography.labelSmall,
                        color = EnergyHigh,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun UnlockedOutfitCelebrationBanner(
    outfit: OutfitStyle,
    state: GameUiState,
    previewPhase: Float,
    onOpenShop: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = outfit.previewColor.copy(alpha = 0.22f)),
        border = BorderStroke(2.dp, MangoGold),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedRunnerFigure(
                character = state.selectedRunner,
                runPhase = previewPhase,
                height = 88.dp,
                holdingPhone = true,
                outfitStyle = outfit,
                accessoryStyle = state.loadoutFor(state.selectedRunner).accessory,
                showDust = false
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "🎉 ¡TRAJE EXCLUSIVO DESBLOQUEADO!",
                    style = MaterialTheme.typography.labelSmall,
                    color = MangoGold,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = outfit.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Ya puedes equiparlo en los 4 personajes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Button(
                    onClick = onOpenShop,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MangoGold,
                        contentColor = ArcadeIndigoDark
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("banner_equip_in_shop")
                ) {
                    Text(
                        text = "Equipar en Tienda",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Cerrar aviso",
                    tint = Color.White.copy(alpha = 0.75f)
                )
            }
        }
    }
}
