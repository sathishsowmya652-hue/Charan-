package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CasePack
import com.example.model.MysteryCase
import com.example.network.NetworkStatus
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.LocalNoirTapFeedback
import com.example.ui.components.MascotMood
import com.example.ui.components.NoirDetectiveBadgeIcon
import com.example.ui.components.NoirDetectiveMascot
import com.example.ui.components.NoirDiamondIcon
import com.example.ui.components.NoirFingerprintIcon
import com.example.ui.components.NoirFootprintsIcon
import com.example.ui.components.NoirHandcuffsIcon
import com.example.ui.components.NoirKeyIcon
import com.example.ui.components.NoirMagnifierIcon
import com.example.ui.components.NoirPrimaryButton
import com.example.ui.components.RankEmblemBadge
import com.example.ui.components.SherlockCaseCrackerLogo
import com.example.ui.theme.LocalNoirStrings
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirInk
import com.example.ui.theme.NoirNight
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.NoirSurface
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CaseCrackerUiState

@Composable
fun HomeScreen(
    uiState: CaseCrackerUiState,
    onPlayCase: (MysteryCase, Boolean) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onLinkGoogleQuick: () -> Unit,
    onSubmitChallengeUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val player = uiState.player
    val visual = LocalNoirVisualConfig.current
    val s = LocalNoirStrings.current
    val tapFeedback = LocalNoirTapFeedback.current
    val isOffline = uiState.networkStatus == NetworkStatus.OFFLINE
    var expandedPackId by remember { mutableStateOf<String?>(CasePack.CRIME_SCENE.id) }
    var secretTapCount by remember { mutableIntStateOf(0) }
    var showChallengeInputDialog by remember { mutableStateOf(false) }
    var challengeInputText by remember { mutableStateOf("") }

    val flameSizeScale = (1f + (player.streakCount.coerceAtMost(15) * 0.035f))
    val flamePulse = if (visual.allowAnimations && player.streakCount > 0) {
        val inf = rememberInfiniteTransition(label = "flame")
        val p by inf.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "flame_pulse"
        )
        p
    } else 1f

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Centered Sherlock Logo + Rank/Streak Header
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                secretTapCount++
                                if (secretTapCount >= 5) {
                                    secretTapCount = 0
                                    onNavigate(AppScreen.ADMIN)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("home_logo_secret_admin_trigger")
                    ) {
                        SherlockCaseCrackerLogo(
                            emblemSize = 112.dp,
                            titleFontSize = 24.sp,
                            fadeInSlowly = true
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    tapFeedback()
                                    onNavigate(AppScreen.RANK_AND_SEASON)
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                RankEmblemBadge(rank = player.rank, division = player.rankDivision, size = 26.dp)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Season ${player.seasonNumber} • ${player.fullRankTitle}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NoirPaperCream
                                    )
                                    Text(
                                        text = "${player.rankPoints} RP • Lv.${player.level}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NoirAmber
                                    )
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.55f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Daily Streak",
                                    tint = if (player.streakCount > 0) Color(0xFFFF6B00) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = flameSizeScale * flamePulse
                                            scaleY = flameSizeScale * flamePulse
                                        }
                                )
                                Spacer(Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = "${player.streakCount}d",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Inspector Pip Mascot + Next Goal Briefing Strip
            item {
                DossierCaseFileCard(
                    showConfidentialStamp = false,
                    showPaperClip = false,
                    accentBorder = NoirAmber.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth().testTag("home_next_goal_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        NoirDetectiveMascot(
                            mood = if (!player.tutorialCompleted) MascotMood.GREETING else MascotMood.THINKING,
                            size = 64.dp,
                            speechTitle = "NEXT AGENCY GOAL",
                            speechBody = uiState.nextGoalTip()
                        )
                    }
                }
            }

            // Offline Mode Status Banner
            if (isOffline) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.CloudOff, contentDescription = null, tint = NoirAmber)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Offline Mode: 10 Starter Case Files & cached Daily Case ready (max 250 coins/day).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Guest Link Reminder Banner
            if (uiState.isGuestMode && !uiState.isAuthenticatedWithGoogle) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NoirAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Link your Google badge to back up your Agency.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            TextButton(
                                onClick = {
                                    tapFeedback()
                                    onLinkGoogleQuick()
                                },
                                modifier = Modifier.testTag("guest_link_banner_button")
                            ) {
                                Text("Link", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Interactive Agency Office Interactive Room Scene
            item {
                val daily = uiState.dailyCase
                val solvedToday = player.solvedCaseIds.contains(daily.id)
                val clansUnlocked = uiState.isScreenUnlocked(AppScreen.CLANS)
                val passUnlocked = uiState.isScreenUnlocked(AppScreen.SEASON_PASS)

                DossierCaseFileCard(
                    showConfidentialStamp = false,
                    showPaperClip = false,
                    accentBorder = NoirAmber,
                    modifier = Modifier.fillMaxWidth().testTag("agency_office_scene")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "AGENCY OFFICE",
                                    fontFamily = SpecialEliteFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NoirAmberBright
                                )
                                Text(
                                    text = "Tap any station in your headquarters",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = NoirNight,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "DESK LAMP ON",
                                    fontFamily = SpecialEliteFontFamily,
                                    fontSize = 10.sp,
                                    color = NoirAmberBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Subtle Noir Window / Desk Lamp Illustration Strip
                        if (visual.useTextures) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF0A0D14), Color(0xFF1E1912), Color(0xFF0D111B))
                                        )
                                    )
                                    .border(1.dp, NoirAmber.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Desk lamp glow pool
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(NoirAmber.copy(alpha = 0.32f), Color.Transparent),
                                            center = Offset(size.width * 0.5f, size.height * 0.65f),
                                            radius = size.width * 0.38f
                                        ),
                                        center = Offset(size.width * 0.5f, size.height * 0.65f),
                                        radius = size.width * 0.38f
                                    )
                                    // Venetian blind window bars on left & right
                                    for (i in 0..3) {
                                        val y = 10f + i * 11f
                                        drawRoundRect(
                                            color = NoirPaperCream.copy(alpha = 0.14f),
                                            topLeft = Offset(14f, y),
                                            size = Size(54f, 4f),
                                            cornerRadius = CornerRadius(2f, 2f)
                                        )
                                        drawRoundRect(
                                            color = NoirPaperCream.copy(alpha = 0.14f),
                                            topLeft = Offset(size.width - 68f, y),
                                            size = Size(54f, 4f),
                                            cornerRadius = CornerRadius(2f, 2f)
                                        )
                                    }
                                }
                                Text(
                                    text = "BUREAU ROOM 221B • MIDNIGHT SHIFT",
                                    fontFamily = SpecialEliteFontFamily,
                                    fontSize = 11.sp,
                                    color = NoirAmberBright,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }

                        // Row 1 of Interactive Office Objects: Case Desk & Evidence Board
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OfficeStationTile(
                                title = "Case Desk",
                                subtitle = if (solvedToday) "Replay Daily" else "Daily Case File",
                                icon = Icons.Default.FolderSpecial,
                                accentColor = NoirAmberBright,
                                showRedDot = !solvedToday,
                                testTag = "office_desk_station",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    tapFeedback()
                                    onPlayCase(daily, true)
                                }
                            )
                            OfficeStationTile(
                                title = "Rotary Phone",
                                subtitle = "Daily Missions",
                                icon = Icons.Default.PhoneInTalk,
                                accentColor = NoirEmerald,
                                showRedDot = uiState.hasClaimableMissions,
                                testTag = "office_phone_station",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    tapFeedback()
                                    onNavigate(AppScreen.MISSIONS)
                                }
                            )
                        }

                        // Row 2: Trophy Shelf, Pawn Shop Door, Corkboard
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OfficeStationTile(
                                title = "Trophy Shelf",
                                subtitle = "Achievements",
                                icon = Icons.Default.EmojiEvents,
                                accentColor = NoirAmber,
                                showRedDot = uiState.hasClaimableAchievements,
                                testTag = "office_trophy_station",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    tapFeedback()
                                    onNavigate(AppScreen.ACHIEVEMENTS)
                                }
                            )
                            OfficeStationTile(
                                title = "Shop Door",
                                subtitle = "Pawn Shop",
                                icon = Icons.Default.DoorFront,
                                accentColor = NoirAmberBright,
                                requiresOnline = isOffline,
                                testTag = "office_shop_door_station",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    tapFeedback()
                                    onNavigate(AppScreen.SHOP)
                                }
                            )
                        }

                        // Row 3: Story Campaign, Season Pass (Lv.2), Detective Agencies (Lv.2)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OfficeStationTile(
                                title = "Case Board",
                                subtitle = "Story Campaign",
                                icon = Icons.Default.Star,
                                accentColor = NoirCrimson,
                                testTag = "office_story_station",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    tapFeedback()
                                    onNavigate(AppScreen.STORY_MODE)
                                }
                            )
                            OfficeStationTile(
                                title = "Agency Hall",
                                subtitle = if (clansUnlocked) "Clans & Chat" else "Agency Guild",
                                icon = Icons.Default.Groups,
                                accentColor = NoirEmerald,
                                requiredLevel = if (!clansUnlocked) uiState.requiredLevelFor(AppScreen.CLANS) else null,
                                showRedDot = uiState.hasCommunityUpdates,
                                testTag = "office_clans_station",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    tapFeedback()
                                    onNavigate(AppScreen.CLANS)
                                }
                            )
                            OfficeStationTile(
                                title = "Season Pass",
                                subtitle = if (passUnlocked) "Track & Gems" else "Track Rewards",
                                icon = Icons.Default.WorkspacePremium,
                                accentColor = NoirAmberBright,
                                requiredLevel = if (!passUnlocked) uiState.requiredLevelFor(AppScreen.SEASON_PASS) else null,
                                showRedDot = uiState.hasClaimableSeasonPass,
                                testTag = "office_pass_station",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    tapFeedback()
                                    onNavigate(AppScreen.SEASON_PASS)
                                }
                            )
                        }
                    }
                }
            }

            // Detective HQ Quick Menu Brass Button (with Red Dot)
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    NoirPrimaryButton(
                        text = s.detectiveHqTitle,
                        testTag = "open_detective_hq_button",
                        leadingIcon = { Icon(Icons.Default.Apps, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigate(AppScreen.DETECTIVE_HQ) }
                    )
                    if (uiState.hasAnyHqUpdates) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 8.dp)
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(NoirCrimson)
                                .testTag("open_detective_hq_red_dot")
                        )
                    }
                }
            }

            // Today's Daily Case as Aged-Paper Case File Dossier
            item {
                val daily = uiState.dailyCase
                val solvedToday = player.solvedCaseIds.contains(daily.id)
                DossierCaseFileCard(
                    agedPaperLight = true,
                    showConfidentialStamp = true,
                    showPaperClip = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 18.dp)) {
                        Surface(
                            color = NoirNight,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, NoirAmber)
                        ) {
                            Text(
                                text = "TODAY'S DAILY DOSSIER • FREE",
                                fontFamily = SpecialEliteFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = NoirAmberBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        CaseTitleStampText(
                            title = daily.title,
                            color = NoirInk,
                            tiltDegrees = -1.2f
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${daily.pack.title} • ${daily.difficulty.label} • 5 Evidence Clues",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4A3F32)
                        )
                        Spacer(Modifier.height(14.dp))
                        NoirPrimaryButton(
                            text = if (solvedToday) "Replay Case File" else "Accept Daily Case",
                            testTag = "play_todays_case_button",
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                            onClick = { onPlayCase(daily, true) }
                        )
                    }
                }
            }

            // Quick Feature Navigation Row (Preserved for fast horizontal access)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        QuickNavChip(
                            label = "Missions",
                            leadingIcon = { NoirFootprintsIcon(tint = NoirAmber, modifier = Modifier.size(18.dp)) },
                            testTag = "nav_missions",
                            showRedDot = uiState.hasClaimableMissions
                        ) {
                            tapFeedback()
                            onNavigate(AppScreen.MISSIONS)
                        }
                    }
                    item {
                        QuickNavChip(
                            label = "Achievements",
                            leadingIcon = { NoirDetectiveBadgeIcon(tint = NoirAmber, filled = true, modifier = Modifier.size(18.dp)) },
                            testTag = "nav_achievements",
                            showRedDot = uiState.hasClaimableAchievements
                        ) {
                            tapFeedback()
                            onNavigate(AppScreen.ACHIEVEMENTS)
                        }
                    }
                    item {
                        QuickNavChip(
                            label = "Daily Spin",
                            leadingIcon = { Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp), tint = NoirAmber) },
                            testTag = "nav_daily_rewards",
                            showRedDot = uiState.hasDailyRewardsPending
                        ) {
                            tapFeedback()
                            onNavigate(AppScreen.DAILY_REWARDS)
                        }
                    }
                    item {
                        QuickNavChip(
                            label = "Most Wanted",
                            leadingIcon = { NoirHandcuffsIcon(tint = NoirAmber, modifier = Modifier.size(18.dp)) },
                            testTag = "nav_leaderboard",
                            lockedOffline = isOffline
                        ) {
                            tapFeedback()
                            onNavigate(AppScreen.LEADERBOARD)
                        }
                    }
                    item {
                        QuickNavChip(
                            label = "Pawn Shop",
                            leadingIcon = { NoirKeyIcon(tint = NoirAmber, modifier = Modifier.size(18.dp)) },
                            testTag = "nav_shop",
                            lockedOffline = isOffline
                        ) {
                            tapFeedback()
                            onNavigate(AppScreen.SHOP)
                        }
                    }
                    item {
                        QuickNavChip(
                            label = "Duel Link",
                            leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(18.dp), tint = NoirAmber) },
                            testTag = "nav_paste_challenge",
                            lockedOffline = false
                        ) {
                            tapFeedback()
                            showChallengeInputDialog = true
                        }
                    }
                    item {
                        QuickNavChip(
                            label = "Profile",
                            leadingIcon = { NoirFingerprintIcon(tint = NoirAmber, modifier = Modifier.size(18.dp)) },
                            testTag = "nav_profile"
                        ) {
                            tapFeedback()
                            onNavigate(AppScreen.PROFILE)
                        }
                    }
                    item {
                        QuickNavChip(
                            label = "Settings",
                            leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp), tint = NoirAmber) },
                            testTag = "nav_settings"
                        ) {
                            tapFeedback()
                            onNavigate(AppScreen.SETTINGS)
                        }
                    }
                }
            }

            // Case Archives Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NoirMagnifierIcon(tint = NoirAmber, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Case Archives", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.headlineMedium)
                    }
                    Text(
                        text = "${player.solvedCaseIds.size}/${uiState.allCases.size} Closed",
                        fontFamily = SpecialEliteFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        color = NoirAmber
                    )
                }
            }

            // Case Pack Dossier Cards
            items(CasePack.entries, key = { it.id }) { pack ->
                val packCases = uiState.allCases.filter { it.pack == pack }
                val unlocked = player.isPackAccessible(pack)
                val isExpanded = expandedPackId == pack.id

                Card(
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = if (unlocked) MaterialTheme.colorScheme.outline else NoirAmber.copy(alpha = 0.6f)
                    ),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(114.dp)
                                .clickable {
                                    tapFeedback()
                                    expandedPackId = if (isExpanded) null else pack.id
                                }
                                .testTag("case_pack_card_${pack.id}")
                        ) {
                            if (visual.useTextures) {
                                Image(
                                    painter = painterResource(id = pack.backgroundRes),
                                    contentDescription = pack.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0x44000000), Color(0xE00E0F14))
                                            )
                                        )
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(NoirNight)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pack.sceneLabel.uppercase(),
                                        fontFamily = SpecialEliteFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NoirAmberBright
                                    )
                                    CaseTitleStampText(
                                        title = pack.title,
                                        color = NoirPaperCream,
                                        tiltDegrees = -0.8f
                                    )
                                    Text(
                                        text = pack.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFD0D5E0),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = if (unlocked) NoirEmerald.copy(alpha = 0.22f) else NoirAmber.copy(alpha = 0.24f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, if (unlocked) NoirEmerald else NoirAmber)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        if (!unlocked) {
                                            Icon(
                                                Icons.Default.Lock,
                                                contentDescription = "Locked",
                                                tint = NoirAmber,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "${pack.diamondCost}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NoirAmberBright
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            NoirDiamondIcon(sizeDp = 14.dp)
                                        } else {
                                            Text(
                                                "${packCases.size} Files",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NoirPaperCream
                                            )
                                            Spacer(Modifier.width(2.dp))
                                            Icon(
                                                if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = "Toggle Pack",
                                                tint = NoirPaperCream,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                if (!unlocked) {
                                    FilledTonalButton(
                                        onClick = {
                                            tapFeedback()
                                            onNavigate(AppScreen.SHOP)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("unlock_pack_shop_${pack.id}")
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Unlock in Pawn Shop (${pack.diamondCost} Gems or All-Access)")
                                    }
                                }
                                packCases.forEach { mysteryCase ->
                                    val isSolved = player.solvedCaseIds.contains(mysteryCase.id)
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                tapFeedback()
                                                onPlayCase(mysteryCase, false)
                                            }
                                            .testTag("case_item_${mysteryCase.id}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = mysteryCase.title,
                                                    fontFamily = SpecialEliteFontFamily,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${mysteryCase.difficulty.label}${if (mysteryCase.customCreated) " • Agency File" else ""}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (isSolved) {
                                                Icon(
                                                    Icons.Default.CheckCircle,
                                                    contentDescription = "Case Closed",
                                                    tint = NoirEmerald
                                                )
                                            } else {
                                                Icon(
                                                    Icons.Default.PlayArrow,
                                                    contentDescription = "Accept Case File",
                                                    tint = NoirAmber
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

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showChallengeInputDialog) {
        AlertDialog(
            onDismissRequest = { showChallengeInputDialog = false },
            title = { Text("Accept Friend Duel", fontFamily = SpecialEliteFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Paste a Case Cracker duel link shared by your rival to race their time & score:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = challengeInputText,
                        onValueChange = { challengeInputText = it },
                        label = { Text("Duel Link") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("challenge_url_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        tapFeedback()
                        showChallengeInputDialog = false
                        onSubmitChallengeUrl(challengeInputText)
                        challengeInputText = ""
                    },
                    enabled = challengeInputText.isNotBlank(),
                    modifier = Modifier.testTag("submit_challenge_url_button")
                ) {
                    Text("Accept Duel")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChallengeInputDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun OfficeStationTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    showRedDot: Boolean = false,
    requiredLevel: Int? = null,
    requiresOnline: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        color = NoirSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            1.2.dp,
            if (requiredLevel != null) MaterialTheme.colorScheme.outline.copy(alpha = 0.55f) else accentColor.copy(alpha = 0.65f)
        ),
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (requiredLevel != null) Icons.Default.Lock else icon,
                        contentDescription = title,
                        tint = if (requiredLevel != null) NoirCrimson else accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    when {
                        requiredLevel != null -> {
                            Surface(
                                color = NoirCrimson.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "Lv.$requiredLevel",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NoirCrimson,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        requiresOnline -> {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Requires Internet",
                                tint = NoirCrimson,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        showRedDot -> {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(NoirCrimson)
                            )
                        }
                    }
                }
                Column {
                    Text(
                        text = title,
                        fontFamily = SpecialEliteFontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        color = NoirPaperCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (requiredLevel != null) NoirCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickNavChip(
    label: String,
    leadingIcon: @Composable () -> Unit,
    testTag: String,
    showRedDot: Boolean = false,
    lockedOffline: Boolean = false,
    onClick: () -> Unit
) {
    Box {
        AssistChip(
            onClick = onClick,
            label = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, style = MaterialTheme.typography.labelMedium)
                    if (lockedOffline) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Requires Internet",
                            tint = NoirCrimson,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            },
            leadingIcon = leadingIcon,
            modifier = Modifier
                .height(48.dp)
                .testTag(testTag)
        )
        if (showRedDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 4.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(NoirCrimson)
                    .testTag("${testTag}_red_dot")
            )
        }
    }
}
