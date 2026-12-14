package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.model.AppLanguage
import com.example.model.MysteryCase
import com.example.network.NetworkStatus
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.LocalNoirTapFeedback
import com.example.ui.theme.LocalNoirStrings
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirInk
import com.example.ui.theme.NoirNight
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CaseCrackerUiState

private data class HqMenuItem(
    val id: String,
    val title: String,
    val description: String,
    val hasDot: Boolean = false,
    val requiredLevel: Int = 1,
    val unlockedOverride: Boolean = false,
    val requiresOnline: Boolean = false,
    val onClick: () -> Unit
)

private data class HqSection(
    val index: Int,
    val title: String,
    val icon: ImageVector,
    val hasRedDot: Boolean,
    val items: List<HqMenuItem>
)

@Composable
fun DetectiveHqScreen(
    uiState: CaseCrackerUiState,
    onRememberSection: (Int) -> Unit,
    onPlayCase: (MysteryCase, Boolean) -> Unit,
    onStartPracticeCase: (MysteryCase) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenShopTab: (Int) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onSubmitProblemReport: (String) -> Unit,
    onOpenChallengeDialog: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val s = LocalNoirStrings.current
    val visual = LocalNoirVisualConfig.current
    val tapFeedback = LocalNoirTapFeedback.current
    val isOffline = uiState.networkStatus == NetworkStatus.OFFLINE
    val player = uiState.player

    var searchQuery by remember { mutableStateOf("") }
    var expandedSectionIndex by remember(uiState.settings.lastHqSectionIndex) {
        mutableIntStateOf(uiState.settings.lastHqSectionIndex.coerceIn(0, 5))
    }

    var showPracticePicker by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showReportProblemDialog by remember { mutableStateOf(false) }
    var problemInput by remember { mutableStateOf("") }

    val sections = listOf(
        HqSection(
            index = 0,
            title = s.sectionPlay,
            icon = Icons.Default.PlayArrow,
            hasRedDot = uiState.hasPlayUpdates,
            items = listOf(
                HqMenuItem(
                    id = "hq_daily_case",
                    title = s.itemDailyCase,
                    description = s.itemDailyCaseDesc,
                    hasDot = !player.solvedCaseIds.contains(uiState.dailyCase.id),
                    onClick = { onPlayCase(uiState.dailyCase, true) }
                ),
                HqMenuItem(
                    id = "hq_story_mode",
                    title = s.itemStoryMode,
                    description = s.itemStoryModeDesc,
                    hasDot = player.storyChaptersSolved < 5,
                    onClick = { onNavigate(AppScreen.STORY_MODE) }
                ),
                HqMenuItem(
                    id = "hq_case_week",
                    title = s.itemCaseOfWeek,
                    description = s.itemCaseOfWeekDesc,
                    onClick = { onPlayCase(uiState.caseOfTheWeek, false) }
                ),
                HqMenuItem(
                    id = "hq_practice",
                    title = s.itemPracticeMode,
                    description = s.itemPracticeModeDesc,
                    onClick = { showPracticePicker = true }
                ),
                HqMenuItem(
                    id = "hq_duel",
                    title = s.itemDuel,
                    description = s.itemDuelDesc,
                    onClick = onOpenChallengeDialog
                )
            )
        ),
        HqSection(
            index = 1,
            title = s.sectionRewards,
            icon = Icons.Default.CardGiftcard,
            hasRedDot = uiState.hasRewardsUpdates,
            items = listOf(
                HqMenuItem("hq_daily_missions", s.itemDailyMissions, s.itemDailyMissionsDesc, hasDot = uiState.hasClaimableMissions) { onNavigate(AppScreen.MISSIONS) },
                HqMenuItem("hq_weekly_missions", s.itemWeeklyMissions, s.itemWeeklyMissionsDesc, hasDot = uiState.hasClaimableMissions) { onNavigate(AppScreen.MISSIONS) },
                HqMenuItem("hq_achievements", s.itemAchievements, s.itemAchievementsDesc, hasDot = uiState.hasClaimableAchievements) { onNavigate(AppScreen.ACHIEVEMENTS) },
                HqMenuItem("hq_login_calendar", s.itemLoginCalendar, s.itemLoginCalendarDesc, hasDot = uiState.hasDailyRewardsPending) { onNavigate(AppScreen.DAILY_REWARDS) },
                HqMenuItem("hq_lucky_spin", s.itemLuckySpin, s.itemLuckySpinDesc, hasDot = uiState.hasDailyRewardsPending) { onNavigate(AppScreen.DAILY_REWARDS) },
                HqMenuItem(
                    id = "hq_season_pass",
                    title = s.itemSeasonPass,
                    description = s.itemSeasonPassDesc,
                    hasDot = uiState.hasClaimableSeasonPass,
                    requiredLevel = uiState.requiredLevelFor(AppScreen.SEASON_PASS),
                    unlockedOverride = uiState.isScreenUnlocked(AppScreen.SEASON_PASS)
                ) { onNavigate(AppScreen.SEASON_PASS) }
            )
        ),
        HqSection(
            index = 2,
            title = s.sectionProfileRank,
            icon = Icons.Default.Person,
            hasRedDot = false,
            items = listOf(
                HqMenuItem("hq_profile", s.itemMyProfile, s.itemMyProfileDesc) { onNavigate(AppScreen.PROFILE) },
                HqMenuItem("hq_rank_season", s.itemRankAndSeason, s.itemRankAndSeasonDesc) { onNavigate(AppScreen.RANK_AND_SEASON) },
                HqMenuItem("hq_badges_showcase", s.itemBadgesShowcase, s.itemBadgesShowcaseDesc) { onNavigate(AppScreen.ACHIEVEMENTS) },
                HqMenuItem("hq_avatars_frames", s.itemAvatarsFrames, s.itemAvatarsFramesDesc) { onOpenShopTab(2) },
                HqMenuItem("hq_stats", s.itemStats, s.itemStatsDesc) { onNavigate(AppScreen.PROFILE) }
            )
        ),
        HqSection(
            index = 3,
            title = s.sectionCommunity,
            icon = Icons.Default.Groups,
            hasRedDot = uiState.hasCommunityUpdates,
            items = listOf(
                HqMenuItem("hq_leaderboards", s.itemLeaderboards, s.itemLeaderboardsDesc, requiresOnline = isOffline) { onNavigate(AppScreen.LEADERBOARD) },
                HqMenuItem("hq_friends", s.itemFriendsList, s.itemFriendsListDesc, requiresOnline = isOffline) { onNavigate(AppScreen.FRIENDS) },
                HqMenuItem(
                    id = "hq_clans",
                    title = s.itemClans,
                    description = s.itemClansDesc,
                    hasDot = uiState.hasCommunityUpdates,
                    requiredLevel = uiState.requiredLevelFor(AppScreen.CLANS),
                    unlockedOverride = uiState.isScreenUnlocked(AppScreen.CLANS),
                    requiresOnline = isOffline
                ) { onNavigate(AppScreen.CLANS) },
                HqMenuItem("hq_challenge_friend", s.itemChallengeFriend, s.itemChallengeFriendDesc, onClick = onOpenChallengeDialog)
            )
        ),
        HqSection(
            index = 4,
            title = s.sectionShop,
            icon = Icons.Default.Storefront,
            hasRedDot = !player.starterPackClaimed && uiState.starterPackRemainingSec > 0,
            items = listOf(
                HqMenuItem("hq_coins", s.itemCoins, s.itemCoinsDesc) { onOpenShopTab(1) },
                HqMenuItem("hq_diamonds", s.itemDiamonds, s.itemDiamondsDesc) { onOpenShopTab(1) },
                HqMenuItem("hq_lives", s.itemLives, s.itemLivesDesc) { onOpenShopTab(0) },
                HqMenuItem("hq_case_packs", s.itemCasePacks, s.itemCasePacksDesc) { onOpenShopTab(3) },
                HqMenuItem("hq_outfits", s.itemOutfits, s.itemOutfitsDesc) { onOpenShopTab(2) },
                HqMenuItem("hq_starter_offer", s.itemStarterOffer, s.itemStarterOfferDesc, hasDot = !player.starterPackClaimed) { onOpenShopTab(0) }
            )
        ),
        HqSection(
            index = 5,
            title = s.sectionSettingsHelp,
            icon = Icons.Default.Settings,
            hasRedDot = false,
            items = listOf(
                HqMenuItem("hq_graphics", s.itemGraphicsQuality, s.itemGraphicsQualityDesc) { onNavigate(AppScreen.SETTINGS) },
                HqMenuItem("hq_sound", s.itemSoundMusic, s.itemSoundMusicDesc) { onNavigate(AppScreen.SETTINGS) },
                HqMenuItem("hq_language", s.itemLanguage, s.itemLanguageDesc) { showLanguageDialog = true },
                HqMenuItem("hq_notifications", s.itemNotifications, s.itemNotificationsDesc) { showNotificationsDialog = true },
                HqMenuItem("hq_account", s.itemAccount, s.itemAccountDesc) { onNavigate(AppScreen.SETTINGS) },
                HqMenuItem("hq_how_to_play", s.itemHowToPlay, s.itemHowToPlayDesc) { onNavigate(AppScreen.HOW_TO_PLAY) },
                HqMenuItem("hq_privacy", s.itemPrivacyPolicy, s.itemPrivacyPolicyDesc) { onNavigate(AppScreen.PRIVACY_POLICY) },
                HqMenuItem("hq_support", s.itemSupport, s.itemSupportDesc) { showSupportDialog = true },
                HqMenuItem("hq_report", s.itemReportProblem, s.itemReportProblemDesc) { showReportProblemDialog = true }
            )
        )
    )

    val slideDurationMs = if (visual.allowAnimations) 200 else 0

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .testTag("detective_hq_screen")
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("hq_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        CaseTitleStampText(title = s.detectiveHq, color = NoirAmberBright, tiltDegrees = -0.6f)
                        Text(s.hqSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onNavigate(AppScreen.HOW_TO_PLAY) }, modifier = Modifier.testTag("hq_help_shortcut_button")) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = NoirAmber)
                    }
                }
            }

            // Instant feature search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(s.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NoirAmber) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hq_search_input")
                )
            }

            val trimmed = searchQuery.trim()
            if (trimmed.isNotEmpty()) {
                val matched = sections.flatMap { sec ->
                    sec.items.filter {
                        it.title.contains(trimmed, ignoreCase = true) ||
                            it.description.contains(trimmed, ignoreCase = true) ||
                            sec.title.contains(trimmed, ignoreCase = true)
                    }.map { sec.title to it }
                }
                if (matched.isEmpty()) {
                    item {
                        DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = false, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = s.noSearchMatches,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(matched.size, key = { matched[it].second.id }) { idx ->
                        val (secName, menuItem) = matched[idx]
                        HqMenuRow(
                            item = menuItem,
                            sectionLabel = secName,
                            playerLevel = player.level,
                            onTapFeedback = tapFeedback
                        )
                    }
                }
            } else {
                items(sections.size, key = { sections[it].index }) { idx ->
                    val sec = sections[idx]
                    val isExpanded = expandedSectionIndex == sec.index
                    val arrowRot by animateFloatAsState(
                        targetValue = if (isExpanded) 180f else 0f,
                        animationSpec = tween(slideDurationMs),
                        label = "hq_arrow"
                    )

                    DossierCaseFileCard(
                        showConfidentialStamp = false,
                        showPaperClip = isExpanded,
                        accentBorder = if (isExpanded) NoirAmber else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .clickable {
                                        tapFeedback()
                                        val next = if (isExpanded) -1 else sec.index
                                        expandedSectionIndex = next
                                        if (next >= 0) onRememberSection(next)
                                    }
                                    .padding(horizontal = 16.dp)
                                    .testTag("hq_section_${sec.index}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = NoirAmber.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.55f)),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(sec.icon, contentDescription = null, tint = NoirAmberBright, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = sec.title,
                                        fontFamily = SpecialEliteFontFamily,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (sec.hasRedDot) {
                                        Spacer(Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(NoirCrimson)
                                                .testTag("hq_section_dot_${sec.index}")
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ExpandMore,
                                    contentDescription = "Expand or Collapse",
                                    tint = NoirAmber,
                                    modifier = Modifier.graphicsLayer { rotationZ = arrowRot }
                                )
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically(tween(slideDurationMs)) + fadeIn(tween(slideDurationMs)),
                                exit = shrinkVertically(tween(slideDurationMs)) + fadeOut(tween(slideDurationMs))
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 14.dp)
                                ) {
                                    sec.items.forEach { menuItem ->
                                        HqMenuRow(
                                            item = menuItem,
                                            sectionLabel = null,
                                            playerLevel = player.level,
                                            onTapFeedback = tapFeedback
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showPracticePicker) {
        val unlockedCases = uiState.allCases.filter { player.isPackAccessible(it.pack) }
        AlertDialog(
            onDismissRequest = { showPracticePicker = false },
            title = { Text(s.itemPracticeMode, fontFamily = SpecialEliteFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Pick any unlocked dossier to sharpen your deduction skills with 0 lives used:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    unlockedCases.take(6).forEach { mystery ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tapFeedback()
                                    showPracticePicker = false
                                    onStartPracticeCase(mystery)
                                }
                                .testTag("practice_case_${mystery.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mystery.title, style = MaterialTheme.typography.titleSmall, fontFamily = SpecialEliteFontFamily)
                                    Text(mystery.pack.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = NoirAmber)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPracticePicker = false }) { Text("Close") }
            }
        )
    }

    if (showLanguageDialog) {
        val curCode = uiState.settings.languageCode
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(s.languageDialogTitle, fontFamily = SpecialEliteFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable {
                                    tapFeedback()
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .testTag("language_option_${lang.code}")
                        ) {
                            RadioButton(selected = curCode.equals(lang.code, ignoreCase = true), onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text("${lang.flag}  ${lang.displayName}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Done") }
            }
        )
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text(s.notificationsDialogTitle, fontFamily = SpecialEliteFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(s.notifyDailyLabel, modifier = Modifier.weight(1f))
                        Switch(checked = uiState.settings.notifyDailyCase, onCheckedChange = { c -> onUpdateSettings { it.copy(notifyDailyCase = c) } })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(s.notifyLivesLabel, modifier = Modifier.weight(1f))
                        Switch(checked = uiState.settings.notifyLivesFull, onCheckedChange = { c -> onUpdateSettings { it.copy(notifyLivesFull = c) } })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(s.notifyStreakLabel, modifier = Modifier.weight(1f))
                        Switch(checked = uiState.settings.notifyStreakEnding, onCheckedChange = { c -> onUpdateSettings { it.copy(notifyStreakEnding = c) } })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) { Text("Done") }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text(s.itemSupport, fontFamily = SpecialEliteFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Lost connection mid-case? Progress and cached starter cases remain safe offline.", style = MaterialTheme.typography.bodyMedium)
                    Text("• Progress sync: Link your Google account under Settings to back up across devices.", style = MaterialTheme.typography.bodyMedium)
                    Text("• Performance tip: Switch Graphics Quality to Medium or Low under Settings for older devices.", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) { Text("Close") }
            }
        )
    }

    if (showReportProblemDialog) {
        AlertDialog(
            onDismissRequest = { showReportProblemDialog = false },
            title = { Text(s.itemReportProblem, fontFamily = SpecialEliteFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Describe what happened and our bureau engineers will review it:", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = problemInput,
                        onValueChange = { problemInput = it.take(120) },
                        label = { Text("Details") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("hq_report_problem_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitProblemReport(problemInput)
                        problemInput = ""
                        showReportProblemDialog = false
                    },
                    enabled = problemInput.trim().length >= 3,
                    modifier = Modifier.testTag("hq_report_problem_submit")
                ) {
                    Text("Send Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportProblemDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HqMenuRow(
    item: HqMenuItem,
    sectionLabel: String?,
    playerLevel: Int,
    onTapFeedback: () -> Unit
) {
    val levelLocked = !item.unlockedOverride && playerLevel < item.requiredLevel
    Surface(
        color = if (levelLocked) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            if (levelLocked) Color(0xFF474E5D) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable {
                onTapFeedback()
                item.onClick()
            }
            .testTag(item.id)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (sectionLabel != null) {
                        Text(sectionLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = NoirAmber)
                    }
                    Text(
                        text = item.title,
                        fontFamily = SpecialEliteFontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (levelLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    if (item.hasDot && !levelLocked) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NoirCrimson)
                        )
                    }
                }
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            when {
                levelLocked -> {
                    Surface(
                        color = NoirCrimson.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NoirCrimson.copy(alpha = 0.7f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = NoirCrimson, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Lv.${item.requiredLevel}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NoirCrimson)
                        }
                    }
                }
                item.requiresOnline -> {
                    Icon(Icons.Default.Lock, contentDescription = "Online required", tint = NoirCrimson, modifier = Modifier.size(18.dp))
                }
                else -> {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
