package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AchievementCatalog
import com.example.model.AchievementDefinition
import com.example.model.AchievementTier
import com.example.model.MissionCatalog
import com.example.model.MissionDefinition
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.LocalNoirTapFeedback
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.CaseCrackerUiState
import java.time.LocalDate
import java.util.Locale

private fun formatHms(totalSec: Int): String {
    val s = totalSec.coerceAtLeast(0)
    val d = s / 86400
    val h = (s % 86400) / 3600
    val m = (s % 3600) / 60
    val rem = s % 60
    return if (d > 0) String.format(Locale.US, "%dd %02dh %02dm", d, h, m)
    else String.format(Locale.US, "%02d:%02d:%02d", h, m, rem)
}

@Composable
fun MissionsScreen(
    uiState: CaseCrackerUiState,
    onClaimMission: (MissionDefinition) -> Unit,
    onClaimDailyChest: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val player = uiState.player
    val todayIso = LocalDate.now().toString()
    val dailyMissions = MissionCatalog.dailyMissionsForDate(todayIso)
    val claimedDailyCount = if (player.missionDayKey == todayIso) player.claimedDailyMissions.size else 0
    val chestUnlocked = claimedDailyCount >= 3 && !player.dailyChestClaimed

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("missions_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        CaseTitleStampText(title = "Detective Missions", color = NoirAmberBright, tiltDegrees = -0.6f)
                    }
                }
            }

            // Daily Reset Header & Bonus Chest
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Daily Missions (3)", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleLarge, color = NoirAmber)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Resets ${formatHms(uiState.dailyResetCountdownSec)}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            // Daily Bonus Chest Card
            item {
                val tapFeedback = LocalNoirTapFeedback.current
                DossierCaseFileCard(
                    showConfidentialStamp = false,
                    showPaperClip = true,
                    accentBorder = if (chestUnlocked) NoirAmber else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 22.dp, bottom = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = "Bonus Chest", tint = NoirAmber, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Daily Bonus Chest ($claimedDailyCount/3)", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "+120 Coins, +1 Free Hint & +1 Detective Life",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                tapFeedback()
                                onClaimDailyChest()
                            },
                            enabled = chestUnlocked,
                            modifier = Modifier.height(48.dp).testTag("claim_daily_chest_button")
                        ) {
                            Text(if (player.dailyChestClaimed) "Collected ✓" else if (chestUnlocked) "Collect Reward" else "$claimedDailyCount/3")
                        }
                    }
                }
            }

            items(dailyMissions, key = { it.id }) { mission ->
                val progress = if (player.missionDayKey == todayIso) (player.dailyMissionProgress[mission.id] ?: 0) else 0
                val claimed = player.missionDayKey == todayIso && player.claimedDailyMissions.contains(mission.id)
                MissionProgressCard(
                    mission = mission,
                    progress = progress,
                    claimed = claimed,
                    onClaim = { onClaimMission(mission) }
                )
            }

            // Weekly Missions Header
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Weekly Missions (3)", style = MaterialTheme.typography.titleLarge, color = NoirAmber)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Resets ${formatHms(uiState.weeklyResetCountdownSec)}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            items(MissionCatalog.weeklyMissions, key = { it.id }) { mission ->
                val progress = player.weeklyMissionProgress[mission.id] ?: 0
                val claimed = player.claimedWeeklyMissions.contains(mission.id)
                MissionProgressCard(
                    mission = mission,
                    progress = progress,
                    claimed = claimed,
                    onClaim = { onClaimMission(mission) }
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun MissionProgressCard(
    mission: MissionDefinition,
    progress: Int,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val clamped = progress.coerceIn(0, mission.target)
    val ready = clamped >= mission.target && !claimed
    val tapFeedback = LocalNoirTapFeedback.current
    DossierCaseFileCard(
        showConfidentialStamp = false,
        showPaperClip = false,
        accentBorder = if (ready) NoirEmerald else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(mission.title, fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium)
                    Text(mission.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        tapFeedback()
                        onClaim()
                    },
                    enabled = ready,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (ready) NoirEmerald else MaterialTheme.colorScheme.primary,
                        contentColor = if (ready) Color.Black else MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(48.dp).testTag("claim_mission_${mission.id}")
                ) {
                    Text(
                        when {
                            claimed -> "Collected"
                            ready -> "Collect Reward"
                            else -> "+${mission.coinReward}🪙"
                        }
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("$clamped / ${mission.target}", style = MaterialTheme.typography.labelSmall, color = NoirAmber)
                Text(
                    text = "Reward: +${mission.coinReward}🪙${if (mission.diamondReward > 0) " +${mission.diamondReward}💎" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { (clamped.toFloat() / mission.target.toFloat()).coerceIn(0f, 1f) },
                color = if (ready || claimed) NoirEmerald else NoirAmber,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun AchievementsScreen(
    uiState: CaseCrackerUiState,
    onClaimTier: (AchievementDefinition, AchievementTier) -> Unit,
    onToggleShowcase: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val player = uiState.player
    val cases = uiState.allCases

    val unlockedCount = AchievementCatalog.all.count { def ->
        AchievementCatalog.currentTier(def, AchievementCatalog.progressFor(def, player, cases)) != AchievementTier.LOCKED
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("achievements_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("Achievements", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "$unlockedCount / ${AchievementCatalog.all.size} Unlocked • ${player.showcaseBadges.size}/3 Showcased",
                            style = MaterialTheme.typography.labelSmall,
                            color = NoirAmber
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 166.dp),
                contentPadding = PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(AchievementCatalog.all, key = { it.id }) { def ->
                    val progress = AchievementCatalog.progressFor(def, player, cases)
                    val tier = AchievementCatalog.currentTier(def, progress)
                    val isLocked = tier == AchievementTier.LOCKED
                    val isShowcased = player.showcaseBadges.contains(def.id)

                    // Find lowest unlocked & unclaimed tier
                    val claimableTier = listOf(AchievementTier.BRONZE, AchievementTier.SILVER, AchievementTier.GOLD)
                        .firstOrNull { t ->
                            tier.ordinal >= t.ordinal && !player.claimedAchievements.contains("${def.id}_${t.name.lowercase()}")
                        }

                    val nextTarget = when (tier) {
                        AchievementTier.LOCKED -> def.bronzeTarget
                        AchievementTier.BRONZE -> def.silverTarget
                        AchievementTier.SILVER -> def.goldTarget
                        AchievementTier.GOLD -> def.goldTarget
                    }.coerceAtLeast(1)

                    val tierColor = when (tier) {
                        AchievementTier.LOCKED -> MaterialTheme.colorScheme.outline
                        AchievementTier.BRONZE -> Color(0xFFCD7F32)
                        AchievementTier.SILVER -> Color(0xFFC5CEDB)
                        AchievementTier.GOLD -> NoirAmberBright
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, if (claimableTier != null) NoirEmerald else tierColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (isLocked) 0.58f else 1f)
                            .testTag("achievement_card_${def.id}")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = tierColor.copy(alpha = 0.2f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, tierColor),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.EmojiEvents,
                                            contentDescription = tier.label,
                                            tint = tierColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Surface(
                                    color = tierColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = tier.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tierColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = def.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = def.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            LinearProgressIndicator(
                                progress = { (progress.toFloat() / nextTarget.toFloat()).coerceIn(0f, 1f) },
                                color = tierColor,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                            )
                            Text(
                                text = "${progress.coerceAtMost(nextTarget)}/$nextTarget",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (claimableTier != null) {
                                val rLabel = when (claimableTier) {
                                    AchievementTier.BRONZE -> "+${def.bronzeCoins}🪙"
                                    AchievementTier.SILVER -> "+${def.silverCoins}🪙"
                                    AchievementTier.GOLD -> "+${def.goldDiamonds}💎"
                                    AchievementTier.LOCKED -> ""
                                }
                                val tapAch = LocalNoirTapFeedback.current
                                Button(
                                    onClick = {
                                        tapAch()
                                        onClaimTier(def, claimableTier)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NoirEmerald, contentColor = Color.Black),
                                    modifier = Modifier.fillMaxWidth().height(40.dp).testTag("claim_ach_${def.id}")
                                ) {
                                    Text("Collect $rLabel", fontWeight = FontWeight.Bold)
                                }
                            } else if (!isLocked) {
                                FilterChip(
                                    selected = isShowcased,
                                    onClick = { onToggleShowcase(def.id) },
                                    leadingIcon = {
                                        Icon(
                                            if (isShowcased) Icons.Default.CheckCircle else Icons.Default.Star,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    label = { Text(if (isShowcased) "Showcased" else "Showcase", maxLines = 1) },
                                    modifier = Modifier.fillMaxWidth().testTag("showcase_ach_${def.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
