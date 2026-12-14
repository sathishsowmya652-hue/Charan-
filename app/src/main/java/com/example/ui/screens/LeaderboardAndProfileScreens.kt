package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RegionMapper
import com.example.model.AchievementCatalog
import com.example.model.AchievementTier
import com.example.model.DetectiveAvatar
import com.example.model.DetectiveRank
import com.example.model.GAME_SHARE_URL
import com.example.model.LeaderboardEntry
import com.example.model.ProfileFrame
import com.example.model.ShowcaseBadge
import com.example.network.NetworkStatus
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.DetectiveAvatarBadge
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.LocalNoirTapFeedback
import com.example.ui.components.NoirHandcuffsIcon
import com.example.ui.components.OfflineLockedNoticeCard
import com.example.ui.components.RankEmblemBadge
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.MedalBronze
import com.example.ui.theme.MedalGold
import com.example.ui.theme.MedalSilver
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirInk
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.CaseCrackerUiState
import com.example.viewmodel.LeaderboardPeriod
import com.example.viewmodel.LeaderboardScope

@Composable
fun LeaderboardScreen(
    uiState: CaseCrackerUiState,
    onScopeChange: (LeaderboardScope) -> Unit,
    onPeriodChange: (LeaderboardPeriod) -> Unit,
    onRegionChange: (String) -> Unit,
    onInspectPlayer: (LeaderboardEntry) -> Unit,
    onClaimWeeklyReward: (Int) -> Unit,
    onOpenHallOfFame: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showRegionMenu by remember { mutableStateOf(false) }

    val filtered = remember(
        uiState.leaderboard,
        uiState.leaderboardScope,
        uiState.leaderboardPeriod,
        uiState.selectedLeaderboardRegion,
        uiState.player.friendIds,
        uiState.currentUserId
    ) {
        val scoped = when (uiState.leaderboardScope) {
            LeaderboardScope.GLOBAL -> uiState.leaderboard
            LeaderboardScope.REGION -> uiState.leaderboard.filter {
                it.showRegionPublic && it.region.equals(uiState.selectedLeaderboardRegion, ignoreCase = true)
            }
            LeaderboardScope.FRIENDS -> uiState.leaderboard.filter {
                it.userId == uiState.currentUserId || uiState.player.friendIds.contains(it.userId)
            }
        }
        val sorted = when (uiState.leaderboardPeriod) {
            LeaderboardPeriod.WEEKLY -> scoped.sortedWith(
                compareByDescending<LeaderboardEntry> { it.weeklySolved }
                    .thenByDescending { it.weeklyScore }
                    .thenByDescending { it.rankPoints }
            )
            LeaderboardPeriod.ALL_TIME -> scoped.sortedWith(
                compareByDescending<LeaderboardEntry> { it.rankPoints }
                    .thenByDescending { it.totalSolved }
                    .thenByDescending { it.totalScore }
            )
        }
        sorted.take(100)
    }

    val myRankIndex = filtered.indexOfFirst { it.userId == uiState.currentUserId }
    val myRankNumber = if (myRankIndex >= 0) myRankIndex + 1 else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    NoirHandcuffsIcon(tint = NoirAmber, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "MOST WANTED",
                            fontFamily = SpecialEliteFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = NoirCrimson
                        )
                        CaseTitleStampText(
                            title = "Precinct Bounties",
                            color = NoirPaperCream,
                            tiltDegrees = -0.8f
                        )
                    }
                }
                val hofUnlocked = uiState.isScreenUnlocked(com.example.viewmodel.AppScreen.HALL_OF_FAME)
                TextButton(
                    onClick = onOpenHallOfFame,
                    modifier = Modifier.testTag("open_hall_of_fame_button")
                ) {
                    Icon(
                        if (hofUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (hofUnlocked) NoirAmber else NoirCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (hofUnlocked) "Hall of Fame" else "Hall of Fame (Lv.3)",
                        color = if (hofUnlocked) NoirAmber else NoirCrimson
                    )
                }
            }

            // Scope Tabs (Global / Region / Friends)
            TabRow(selectedTabIndex = uiState.leaderboardScope.ordinal) {
                LeaderboardScope.entries.forEach { scope ->
                    Tab(
                        selected = uiState.leaderboardScope == scope,
                        onClick = { onScopeChange(scope) },
                        text = { Text(scope.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("lb_scope_${scope.name.lowercase()}")
                    )
                }
            }

            // Weekly vs All-Time + Region Switcher + Weekly Reward Claim
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                LeaderboardPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = uiState.leaderboardPeriod == period,
                        onClick = { onPeriodChange(period) },
                        label = { Text(period.label) },
                        modifier = Modifier.testTag("lb_period_${period.name.lowercase()}")
                    )
                }
                if (uiState.leaderboardScope == LeaderboardScope.REGION) {
                    Box {
                        FilterChip(
                            selected = true,
                            onClick = { showRegionMenu = true },
                            leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(uiState.selectedLeaderboardRegion, maxLines = 1) },
                            modifier = Modifier.testTag("lb_region_picker")
                        )
                        DropdownMenu(expanded = showRegionMenu, onDismissRequest = { showRegionMenu = false }) {
                            RegionMapper.allRegions.forEach { region ->
                                DropdownMenuItem(
                                    text = { Text(region) },
                                    onClick = {
                                        showRegionMenu = false
                                        onRegionChange(region)
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                if (myRankNumber != null && myRankNumber <= 100 && uiState.leaderboardPeriod == LeaderboardPeriod.WEEKLY) {
                    TextButton(
                        onClick = { onClaimWeeklyReward(myRankNumber) },
                        modifier = Modifier.testTag("claim_weekly_lb_reward_button")
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reward", color = NoirAmber)
                    }
                }
            }

            // Main Leaderboard Content
            Box(modifier = Modifier.weight(1f)) {
                when {
                    uiState.networkStatus == NetworkStatus.OFFLINE -> {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(20.dp)) {
                            OfflineLockedNoticeCard(featureName = "Live Leaderboards")
                        }
                    }
                    !uiState.isAuthenticatedWithGoogle -> {
                        EmptyLeaderboardNotice(
                            title = "Sign In With Google for Live Rankings",
                            subtitle = "Global Top 100, Regional ladders, and Friends leaderboards sync securely once you link or sign in with Google."
                        )
                    }
                    uiState.leaderboardLoading -> {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            CircularProgressIndicator(color = NoirAmber)
                        }
                    }
                    uiState.leaderboardError != null -> {
                        EmptyLeaderboardNotice(
                            title = "Could not load leaderboard",
                            subtitle = uiState.leaderboardError
                        )
                    }
                    filtered.isEmpty() -> {
                        EmptyLeaderboardNotice(
                            title = "No Detectives Found Here Yet",
                            subtitle = "Solve a mystery case to claim #1 on this board!"
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Top 3 Gold/Silver/Bronze Podium with Animated Crowns
                            item {
                                TopThreePodium(
                                    topThree = filtered.take(3),
                                    period = uiState.leaderboardPeriod,
                                    onInspect = onInspectPlayer
                                )
                            }
                            itemsIndexed(filtered, key = { _, e -> e.userId }) { idx, entry ->
                                val pos = idx + 1
                                val isMe = entry.userId == uiState.currentUserId
                                LeaderboardRowCard(
                                    position = pos,
                                    entry = entry,
                                    isMe = isMe,
                                    period = uiState.leaderboardPeriod,
                                    onClick = { onInspectPlayer(entry) }
                                )
                            }
                            item { Spacer(Modifier.height(64.dp)) }
                        }
                    }
                }
            }

            // Pinned Own Rank Bar at Bottom
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = if (myRankNumber != null) "You are #$myRankNumber" else "Your rank: Unranked",
                        style = MaterialTheme.typography.titleMedium,
                        color = NoirAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${uiState.player.fullRankTitle} • ${uiState.player.rankPoints} RP",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun TopThreePodium(
    topThree: List<LeaderboardEntry>,
    period: LeaderboardPeriod,
    onInspect: (LeaderboardEntry) -> Unit
) {
    val visual = LocalNoirVisualConfig.current
    val crownFloat = if (visual.allowParticles) {
        val inf = rememberInfiniteTransition(label = "podium_crowns")
        val offset by inf.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
            label = "bob"
        )
        offset
    } else 0f

    val order = listOfNotNull(
        topThree.getOrNull(1)?.let { 2 to it },
        topThree.getOrNull(0)?.let { 1 to it },
        topThree.getOrNull(2)?.let { 3 to it }
    )
    if (order.isEmpty()) return

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        order.forEach { (place, entry) ->
            val medalColor = when (place) {
                1 -> MedalGold
                2 -> MedalSilver
                else -> MedalBronze
            }
            val heightPad = if (place == 1) 18.dp else 6.dp
            val posterFill = if (visual.useTextures) NoirPaperCream else MaterialTheme.colorScheme.surfaceContainer
            val inkText = if (visual.useTextures) NoirInk else MaterialTheme.colorScheme.onSurface
            Card(
                colors = CardDefaults.cardColors(containerColor = posterFill),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(2.2.dp, medalColor),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onInspect(entry) }
                    .testTag("podium_place_$place")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "WANTED #$place",
                        fontFamily = SpecialEliteFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = NoirCrimson,
                        modifier = Modifier.graphicsLayer { translationY = crownFloat }
                    )
                    Spacer(Modifier.height(4.dp))
                    DetectiveAvatarBadge(
                        avatarId = entry.avatarId,
                        frameId = entry.frameId,
                        size = if (place == 1) 52.dp else 44.dp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = entry.codename,
                        fontFamily = SpecialEliteFontFamily,
                        fontSize = 12.sp,
                        color = inkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        color = medalColor,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (period == LeaderboardPeriod.WEEKLY) "${entry.weeklySolved} solved" else "${entry.rankPoints} RP",
                            style = MaterialTheme.typography.labelSmall,
                            color = NoirInk,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(heightPad))
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    position: Int,
    entry: LeaderboardEntry,
    isMe: Boolean,
    period: LeaderboardPeriod,
    onClick: () -> Unit
) {
    Surface(
        color = if (isMe) NoirAmber.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isMe) NoirAmber else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("leaderboard_row_$position")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = "#$position",
                style = MaterialTheme.typography.titleMedium,
                color = if (position <= 3) NoirAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(38.dp)
            )
            DetectiveAvatarBadge(avatarId = entry.avatarId, frameId = entry.frameId, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.codename,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.showRegionPublic) {
                        Spacer(Modifier.width(6.dp))
                        Text(RegionMapper.flagEmoji(entry.countryCode), fontSize = 13.sp)
                    }
                }
                Text(
                    text = "${entry.rankTitle} • Lv.${entry.level}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (period == LeaderboardPeriod.WEEKLY) "${entry.weeklySolved} cases" else "${entry.rankPoints} RP",
                    style = MaterialTheme.typography.labelLarge,
                    color = NoirAmber
                )
                Text(
                    text = if (period == LeaderboardPeriod.WEEKLY) "${entry.weeklyScore} pts" else "${entry.totalSolved} solved",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyLeaderboardNotice(title: String, subtitle: String) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(28.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.FilterList, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun PublicProfileSheetDialog(
    entry: LeaderboardEntry,
    isSelf: Boolean,
    isFriend: Boolean,
    onToggleFriend: () -> Unit,
    onReport: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var reporting by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("Offensive name or bio") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DetectiveAvatarBadge(avatarId = entry.avatarId, frameId = entry.frameId, size = 48.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(entry.codename, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${entry.playerCode} • ${entry.rankTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NoirAmber
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (entry.bio.isNotBlank()) {
                    Text("\"${entry.bio}\"", style = MaterialTheme.typography.bodyMedium)
                }
                if (entry.showRegionPublic) {
                    Text(
                        text = "Region: ${RegionMapper.flagEmoji(entry.countryCode)} ${entry.region}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Region: Hidden by player",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                    ) {
                        Text("Solved: ${entry.totalSolved} • Win Rate: ${entry.winRatePercent}%", style = MaterialTheme.typography.bodyMedium)
                        Text("Best Streak: ${entry.bestStreak}d • Fastest: ${if (entry.fastestSolveSec > 0) "${entry.fastestSolveSec}s" else "—"}", style = MaterialTheme.typography.bodyMedium)
                        Text("RP: ${entry.rankPoints} • Level ${entry.level}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (entry.showcaseBadges.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        entry.showcaseBadges.forEach { bId ->
                            val title = AchievementCatalog.titleForId(bId)
                            Surface(
                                color = NoirAmber.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NoirAmber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                if (reporting) {
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it.take(120) },
                        label = { Text("Reason for report") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (!isSelf) {
                if (reporting) {
                    Button(
                        onClick = { onReport(reportReason) },
                        colors = ButtonDefaults.buttonColors(containerColor = NoirCrimson),
                        modifier = Modifier.testTag("submit_player_report_button")
                    ) {
                        Text("Submit Report")
                    }
                } else {
                    Button(
                        onClick = onToggleFriend,
                        modifier = Modifier.testTag("toggle_friend_button")
                    ) {
                        Icon(
                            if (isFriend) Icons.Default.Check else Icons.Default.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isFriend) "Friend ✓" else "Add Friend")
                    }
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            if (!isSelf && !reporting) {
                TextButton(
                    onClick = { reporting = true },
                    modifier = Modifier.testTag("open_report_player_button")
                ) {
                    Icon(Icons.Default.Flag, contentDescription = null, tint = NoirCrimson, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Report", color = NoirCrimson)
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun HallOfFameScreen(
    uiState: CaseCrackerUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("hof_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("HALL OF FAME", style = MaterialTheme.typography.labelLarge, color = NoirAmber)
                        Text("Previous Season Top 10", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
            items(uiState.hallOfFameLegends, key = { it.rank }) { legend ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (legend.rank <= 3) NoirAmber else MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    ) {
                        Text(
                            text = "#${legend.rank}",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (legend.rank <= 3) NoirAmberBright else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(42.dp)
                        )
                        DetectiveAvatarBadge(
                            avatarId = legend.avatarId,
                            frameId = if (legend.rank <= 3) ProfileFrame.GOLDEN_SPOTLIGHT.id else ProfileFrame.AMBER_EDGE.id,
                            size = 44.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(legend.codename, style = MaterialTheme.typography.titleMedium)
                            Text("${legend.rankTitle} • ${legend.region}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${legend.seasonRp} RP", style = MaterialTheme.typography.labelLarge, color = NoirAmber)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    uiState: CaseCrackerUiState,
    onUpdateCodename: (String) -> Unit,
    onUpdateBio: (String) -> Unit,
    onSelectAvatar: (DetectiveAvatar) -> Unit,
    onSelectFrame: (ProfileFrame) -> Unit,
    onToggleRegionVisibility: (Boolean) -> Unit,
    onChangeRegion: (String) -> Unit,
    onToggleShowcaseBadge: (String) -> Unit,
    onRedeemReferralCode: (String) -> Unit,
    onCopyIdFeedback: (String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val player = uiState.player
    var draftName by remember(player.codename) { mutableStateOf(player.codename) }
    var draftBio by remember(player.bio) { mutableStateOf(player.bio) }
    var referralInput by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showRegionDropdown by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                CaseTitleStampText(title = "Agent Dossier", color = NoirAmberBright, tiltDegrees = -0.5f)
            }

            // Header Card: Avatar + Rank Badge + Level/XP + Copyable ID
            DossierCaseFileCard(
                showConfidentialStamp = false,
                showPaperClip = true,
                accentBorder = NoirAmber.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DetectiveAvatarBadge(avatarId = player.avatarId, frameId = player.frameId, size = 64.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(player.codename, style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.width(6.dp))
                                Text(RegionMapper.flagEmoji(player.countryCode), fontSize = 16.sp)
                            }
                            Text(
                                text = "${player.fullRankTitle} • ${player.rankPoints} RP",
                                style = MaterialTheme.typography.labelLarge,
                                color = NoirAmber
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Player ID", player.playerCode))
                                        onCopyIdFeedback("Player ID ${player.playerCode} copied!")
                                    }
                                    .padding(vertical = 2.dp)
                                    .testTag("copy_player_id_button")
                            ) {
                                Text(
                                    text = "ID: ${player.playerCode}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy ID", modifier = Modifier.size(14.dp), tint = NoirAmber)
                            }
                        }
                        RankEmblemBadge(rank = player.rank, division = player.rankDivision, size = 50.dp)
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Level ${player.level}", style = MaterialTheme.typography.labelLarge)
                        Text("${player.xp % 250}/250 XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { player.levelProgress },
                        color = NoirEmerald,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            // Stats Grid
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Career Dossier Stats", style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    StatLine("Cases Solved", "${player.totalSolved} (${player.winRatePercent}% win rate)")
                    StatLine("Fastest Solve", if (player.fastestSolveSec > 0) "${player.fastestSolveSec}s" else "—")
                    StatLine("Current / Best Streak", "${player.streakCount}d / ${player.bestStreak}d")
                    StatLine("Total Coins Earned", "${player.totalCoinsEarned} 🪙")
                }
            }

            // Edit Codename & Bio
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Identity & Bio", style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it.take(24) },
                            label = { Text("Detective Codename") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("profile_name_input")
                        )
                        Button(
                            onClick = { onUpdateCodename(draftName) },
                            modifier = Modifier.height(52.dp).testTag("profile_save_name_button")
                        ) {
                            Text("Save")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draftBio,
                            onValueChange = { draftBio = it.take(60) },
                            label = { Text("Bio (${draftBio.length}/60)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("profile_bio_input")
                        )
                        Button(
                            onClick = { onUpdateBio(draftBio) },
                            modifier = Modifier.height(52.dp).testTag("profile_save_bio_button")
                        ) {
                            Text("Save")
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Region: ${player.region}", style = MaterialTheme.typography.bodyMedium)
                            Text("Show region on public profile", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box {
                            TextButton(onClick = { showRegionDropdown = true }) { Text("Change") }
                            DropdownMenu(expanded = showRegionDropdown, onDismissRequest = { showRegionDropdown = false }) {
                                RegionMapper.allRegions.forEach { reg ->
                                    DropdownMenuItem(text = { Text(reg) }, onClick = {
                                        showRegionDropdown = false
                                        onChangeRegion(reg)
                                    })
                                }
                            }
                        }
                        Switch(
                            checked = player.showRegionPublic,
                            onCheckedChange = onToggleRegionVisibility,
                            modifier = Modifier.testTag("profile_region_privacy_switch")
                        )
                    }
                }
            }

            // Invite Friends & Referral Bonus Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.55f))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Invite Friends (+100🪙 & +1💎 Both)", style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    Text(
                        text = "Share your invite code ${player.playerCode}. When a friend joins and enters it, you both earn +100 Coins & +1 Diamond!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Invite Code", player.playerCode))
                                onCopyIdFeedback("Invite code ${player.playerCode} copied!")
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("copy_referral_code_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy Code")
                        }
                        Button(
                            onClick = {
                                val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        android.content.Intent.EXTRA_TEXT,
                                        "Join me in Case Cracker! Use my invite code ${player.playerCode} so we both get +100 Coins & +1 Diamond: $GAME_SHARE_URL"
                                    )
                                }
                                context.startActivity(android.content.Intent.createChooser(sendIntent, "Invite Detective"))
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("share_referral_code_button")
                        ) {
                            Text("Share Invite")
                        }
                    }

                    if (player.referredByCode.isBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = referralInput,
                                onValueChange = { referralInput = it.take(16) },
                                label = { Text("Enter Friend's Code") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("redeem_referral_input")
                            )
                            Button(
                                onClick = {
                                    onRedeemReferralCode(referralInput)
                                    referralInput = ""
                                },
                                enabled = referralInput.trim().length >= 4,
                                modifier = Modifier.height(52.dp).testTag("redeem_referral_button")
                            ) {
                                Text("Claim")
                            }
                        }
                    } else {
                        Text(
                            text = "Invited by ${player.referredByCode} • ${player.referralCount} friends joined",
                            style = MaterialTheme.typography.labelMedium,
                            color = NoirEmerald
                        )
                    }
                }
            }

            // Showcase 3 Favorite Achievements / Badges
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Showcase Achievements (Pick up to 3)", style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    val unlockedAchievements = AchievementCatalog.all.filter { def ->
                        AchievementCatalog.currentTier(
                            def,
                            AchievementCatalog.progressFor(def, player, uiState.allCases)
                        ) != AchievementTier.LOCKED
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (unlockedAchievements.isNotEmpty()) {
                            items(unlockedAchievements, key = { it.id }) { def ->
                                val selected = player.showcaseBadges.contains(def.id)
                                FilterChip(
                                    selected = selected,
                                    onClick = { onToggleShowcaseBadge(def.id) },
                                    leadingIcon = { Icon(Icons.Default.MilitaryTech, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(def.title) },
                                    modifier = Modifier.testTag("showcase_badge_${def.id}")
                                )
                            }
                        } else {
                            items(ShowcaseBadge.entries, key = { it.id }) { badge ->
                                val selected = player.showcaseBadges.contains(badge.id)
                                FilterChip(
                                    selected = selected,
                                    onClick = { onToggleShowcaseBadge(badge.id) },
                                    leadingIcon = { Icon(Icons.Default.MilitaryTech, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(badge.title) },
                                    modifier = Modifier.testTag("showcase_badge_${badge.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Avatar & Frame Quick Picker
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Avatar & Frame", style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(DetectiveAvatar.entries, key = { it.id }) { avatar ->
                            val owned = avatar.unlockedByDefault || player.unlockedCosmeticIds.contains(avatar.id)
                            val equipped = player.avatarId == avatar.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectAvatar(avatar) }
                                    .padding(6.dp)
                                    .testTag("avatar_pick_${avatar.id}")
                            ) {
                                DetectiveAvatarBadge(avatarId = avatar.id, frameId = player.frameId, size = 48.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = when {
                                        equipped -> "Equipped"
                                        owned -> avatar.title
                                        avatar.coinPrice > 0 -> "${avatar.coinPrice}🪙"
                                        else -> "${avatar.diamondPrice}💎"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (equipped) NoirEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ProfileFrame.entries, key = { it.id }) { frame ->
                            val owned = frame.unlockedByDefault || player.unlockedCosmeticIds.contains(frame.id)
                            val equipped = player.frameId == frame.id
                            FilterChip(
                                selected = equipped,
                                onClick = { onSelectFrame(frame) },
                                label = {
                                    Text(
                                        when {
                                            equipped -> "${frame.title} ✓"
                                            owned -> frame.title
                                            frame.coinPrice > 0 -> "${frame.title} (${frame.coinPrice}🪙)"
                                            else -> "${frame.title} (${frame.diamondPrice}💎)"
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Linked Accounts & Security Actions
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Account Security", style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Default.Verified,
                            contentDescription = null,
                            tint = if (uiState.isAuthenticatedWithGoogle) NoirEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (uiState.isAuthenticatedWithGoogle) {
                                "Google Linked (${uiState.currentUserEmail ?: "Active"})"
                            } else {
                                "Guest Account (Local Only)"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Log Out")
                    }
                    Button(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = NoirCrimson),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_delete_account_button")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Delete My Account")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account & Data?") },
            text = { Text("This permanently deletes your cloud profile, leaderboard record, and device progress. This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NoirCrimson),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
