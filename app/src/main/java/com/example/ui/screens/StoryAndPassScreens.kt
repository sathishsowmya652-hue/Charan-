package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StarterCases
import com.example.model.DetectiveRank
import com.example.model.SeasonPassCatalog
import com.example.model.StoryChapter
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.NoirCoinIcon
import com.example.ui.components.NoirDiamondIcon
import com.example.ui.components.NoirPrimaryButton
import com.example.ui.components.RankEmblemBadge
import com.example.ui.theme.LocalNoirStrings
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirInk
import com.example.ui.theme.NoirNight
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.CaseCrackerUiState

@Composable
fun StoryModeScreen(
    uiState: CaseCrackerUiState,
    onStartChapter: (StoryChapter) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val chapters = StarterCases.storyChapters
    val solvedCount = uiState.player.storyChaptersSolved.coerceIn(0, chapters.size)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .testTag("story_mode_screen")
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("story_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        CaseTitleStampText(title = "The Clockwork Syndicate", color = NoirAmberBright, tiltDegrees = -0.6f)
                        Text(
                            "Story Campaign • $solvedCount / ${chapters.size} Chapters Solved",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                LinearProgressIndicator(
                    progress = { solvedCount.toFloat() / chapters.size.toFloat() },
                    color = NoirAmberBright,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                )
            }

            items(chapters, key = { it.id }) { chapter ->
                val isCompleted = chapter.chapterNumber <= solvedCount
                val isUnlocked = chapter.chapterNumber <= solvedCount + 1

                DossierCaseFileCard(
                    agedPaperLight = isUnlocked,
                    showConfidentialStamp = !isCompleted,
                    showPaperClip = true,
                    accentBorder = if (isCompleted) NoirEmerald else if (isUnlocked) NoirAmber else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 16.dp)
                    ) {
                        val inkColor = if (isUnlocked) NoirInk else MaterialTheme.colorScheme.onSurface
                        val mutedColor = if (isUnlocked) Color(0xFF4F4436) else MaterialTheme.colorScheme.onSurfaceVariant
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "CHAPTER ${chapter.chapterNumber}",
                                fontFamily = SpecialEliteFontFamily,
                                color = NoirCrimson,
                                style = MaterialTheme.typography.labelLarge
                            )
                            if (isCompleted) {
                                Surface(color = NoirEmerald.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, NoirEmerald)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NoirEmerald, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Closed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NoirEmerald)
                                    }
                                }
                            }
                        }

                        Text(chapter.title, fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleLarge, color = inkColor)
                        Text(chapter.synopsis, style = MaterialTheme.typography.bodyMedium, color = mutedColor)

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NoirCoinIcon(sizeDp = 15.dp)
                                Spacer(Modifier.width(4.dp))
                                Text("+${chapter.rewardCoins}", style = MaterialTheme.typography.labelMedium, color = inkColor)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NoirDiamondIcon(sizeDp = 15.dp)
                                Spacer(Modifier.width(4.dp))
                                Text("+${chapter.rewardDiamonds}", style = MaterialTheme.typography.labelMedium, color = inkColor)
                            }
                        }

                        if (isUnlocked) {
                            NoirPrimaryButton(
                                text = if (isCompleted) "Replay Case File" else "Accept Chapter ${chapter.chapterNumber}",
                                testTag = "story_chapter_play_${chapter.chapterNumber}",
                                leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onStartChapter(chapter) }
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = NoirCrimson, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Solve Chapter ${chapter.chapterNumber - 1} to unlock", style = MaterialTheme.typography.labelLarge, color = NoirCrimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeasonPassScreen(
    uiState: CaseCrackerUiState,
    onUnlockPremium: () -> Unit,
    onClaimTier: (Int, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val p = uiState.player
    val maxXp = SeasonPassCatalog.tiers.last().xpRequired

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .testTag("season_pass_screen")
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("season_pass_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        CaseTitleStampText(title = "Season ${p.seasonNumber} Pass", color = NoirAmberBright, tiltDegrees = -0.6f)
                        Text("Season XP: ${p.seasonPassXp} / $maxXp", style = MaterialTheme.typography.bodyMedium, color = NoirAmber)
                    }
                }
            }

            item {
                DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = true, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                        LinearProgressIndicator(
                            progress = { (p.seasonPassXp.toFloat() / maxXp.toFloat()).coerceIn(0f, 1f) },
                            color = NoirAmberBright,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        if (!p.seasonPassPremium) {
                            NoirPrimaryButton(
                                text = "Unlock Premium Track (${SeasonPassCatalog.PREMIUM_UNLOCK_DIAMONDS} Gems)",
                                testTag = "unlock_premium_pass_button",
                                leadingIcon = { NoirDiamondIcon(sizeDp = 18.dp) },
                                modifier = Modifier.fillMaxWidth(),
                                onClick = onUnlockPremium
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NoirEmerald)
                                Spacer(Modifier.width(6.dp))
                                Text("Premium Track Active!", style = MaterialTheme.typography.titleMedium, color = NoirEmerald)
                            }
                        }
                    }
                }
            }

            items(SeasonPassCatalog.tiers, key = { it.tier }) { tier ->
                val unlocked = p.seasonPassXp >= tier.xpRequired
                val freeClaimed = p.seasonPassClaimedFree.contains(tier.tier)
                val premClaimed = p.seasonPassClaimedPremium.contains(tier.tier)

                DossierCaseFileCard(
                    showConfidentialStamp = false,
                    showPaperClip = false,
                    accentBorder = if (unlocked) NoirAmber else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Tier ${tier.tier}", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmberBright)
                            Text("${tier.xpRequired} XP", style = MaterialTheme.typography.labelLarge, color = if (unlocked) NoirEmerald else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (freeClaimed) NoirEmerald else MaterialTheme.colorScheme.outline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(10.dp)) {
                                    Text("FREE TRACK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(tier.freeLabel, style = MaterialTheme.typography.titleSmall)
                                    Button(
                                        onClick = { onClaimTier(tier.tier, false) },
                                        enabled = unlocked && !freeClaimed,
                                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("claim_pass_free_${tier.tier}")
                                    ) {
                                        Text(if (freeClaimed) "Collected" else if (unlocked) "Collect Reward" else "Locked", fontSize = 11.sp)
                                    }
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (premClaimed) NoirEmerald else NoirAmber.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(10.dp)) {
                                    Text("PREMIUM TRACK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NoirAmberBright)
                                    Text(tier.premiumLabel, style = MaterialTheme.typography.titleSmall)
                                    Button(
                                        onClick = { onClaimTier(tier.tier, true) },
                                        enabled = unlocked && p.seasonPassPremium && !premClaimed,
                                        colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirNight),
                                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("claim_pass_prem_${tier.tier}")
                                    ) {
                                        Text(
                                            text = when {
                                                premClaimed -> "Collected"
                                                !p.seasonPassPremium -> "Premium"
                                                unlocked -> "Collect Reward"
                                                else -> "Locked"
                                            },
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HowToPlayScreen(
    onReplayTutorial: () -> Unit,
    onOpenWhatsNew: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalNoirStrings.current
    var expandedIndex by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .testTag("how_to_play_screen")
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("how_to_play_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = NoirAmberBright)
                        Spacer(Modifier.width(8.dp))
                        CaseTitleStampText(title = s.itemHowToPlay, color = NoirAmberBright, tiltDegrees = -0.6f)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    NoirPrimaryButton(
                        text = s.replayTutorialButton,
                        testTag = "replay_tutorial_button",
                        leadingIcon = { Icon(Icons.Default.Replay, contentDescription = null) },
                        modifier = Modifier.weight(1.2f),
                        onClick = onReplayTutorial
                    )
                    OutlinedButton(
                        onClick = onOpenWhatsNew,
                        modifier = Modifier.weight(1f).height(54.dp).testTag("open_whats_new_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.whatsNewTitle)
                    }
                }
            }

            items(s.howToPlaySections.size) { idx ->
                val sec = s.howToPlaySections[idx]
                val expanded = expandedIndex == idx
                DossierCaseFileCard(
                    showConfidentialStamp = false,
                    showPaperClip = expanded,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clickable { expandedIndex = if (expanded) -1 else idx }
                                .padding(horizontal = 16.dp)
                                .testTag("help_section_$idx")
                        ) {
                            Text(sec.title, fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium)
                            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = NoirAmber)
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                text = sec.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RankAndSeasonScreen(
    uiState: CaseCrackerUiState,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val p = uiState.player
    val ranks = DetectiveRank.entries
    val curIdx = ranks.indexOf(p.rank)
    val nextRank = ranks.getOrNull(curIdx + 1)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .testTag("rank_and_season_screen")
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("rank_season_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    CaseTitleStampText(title = "Rank & Season ${p.seasonNumber}", color = NoirAmberBright, tiltDegrees = -0.6f)
                }
            }

            item {
                DossierCaseFileCard(agedPaperLight = true, showConfidentialStamp = true, showPaperClip = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 18.dp)
                    ) {
                        RankEmblemBadge(rank = p.rank, division = p.rankDivision, size = 64.dp, spinReveal = true)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.fullRankTitle, fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.headlineSmall, color = NoirInk)
                            Text("${p.rankPoints} Rank Points • Detective Lv.${p.level}", style = MaterialTheme.typography.titleSmall, color = NoirCrimson)
                            if (nextRank != null) {
                                Text("Next tier: ${nextRank.label} at ${nextRank.minRp} RP", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4A3F32))
                            } else {
                                Text("Maximum rank tier reached!", style = MaterialTheme.typography.bodySmall, color = NoirEmerald)
                            }
                        }
                    }
                }
            }

            items(ranks) { tier ->
                val reached = p.rankPoints >= tier.minRp
                val isCurrent = p.rank == tier
                DossierCaseFileCard(
                    showConfidentialStamp = false,
                    showPaperClip = false,
                    accentBorder = if (isCurrent) NoirAmberBright else if (reached) NoirEmerald else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        RankEmblemBadge(rank = tier, division = if (isCurrent) p.rankDivision else "I", size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tier.label, fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${tier.minRp}+ RP${if (tier.floorProtected) " • Floor Protected" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isCurrent) {
                            Icon(Icons.Default.Star, contentDescription = "Current Rank", tint = NoirAmberBright)
                        } else if (reached) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Reached", tint = NoirEmerald)
                        }
                    }
                }
            }
        }
    }
}
