package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CURRENT_APP_VERSION
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.MascotMood
import com.example.ui.components.NoirCoinIcon
import com.example.ui.components.NoirDetectiveBadgeIcon
import com.example.ui.components.NoirDetectiveMascot
import com.example.ui.components.NoirDiamondIcon
import com.example.ui.components.NoirPrimaryButton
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StartingInfoFlowOverlay(
    onSkipAll: () -> Unit,
    onStartFirstCase: () -> Unit
) {
    val s = LocalNoirStrings.current
    val visual = LocalNoirVisualConfig.current
    val scope = rememberCoroutineScope()
    var showSlides by remember { mutableStateOf(false) }

    Surface(
        color = NoirNight,
        modifier = Modifier
            .fillMaxSize()
            .testTag("starting_info_overlay")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!showSlides) {
                // Phase A: Sherlock silhouette fade-in + typewriter intro line + always-visible Skip
                val fadeAnim = remember { Animatable(if (visual.allowAnimations) 0f else 1f) }
                var typedCount by remember { mutableIntStateOf(if (visual.allowAnimations) 0 else s.splashCrimeLine.length) }

                LaunchedEffect(Unit) {
                    if (visual.allowAnimations) {
                        fadeAnim.animateTo(1f, tween(900))
                        for (i in 1..s.splashCrimeLine.length) {
                            typedCount = i
                            delay(26L)
                        }
                        delay(1100L)
                    } else {
                        delay(1400L)
                    }
                    showSlides = true
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp)
                ) {
                    Box(modifier = Modifier.graphicsLayer { alpha = fadeAnim.value }) {
                        SherlockCaseCrackerLogo(
                            emblemSize = 152.dp,
                            titleFontSize = 30.sp,
                            fadeInSlowly = false
                        )
                    }
                    Spacer(Modifier.height(26.dp))
                    Text(
                        text = s.splashCrimeLine.take(typedCount),
                        fontFamily = SpecialEliteFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 25.sp,
                        color = NoirPaperCream,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 360.dp)
                    )
                    Spacer(Modifier.height(28.dp))
                    OutlinedButton(
                        onClick = { showSlides = true },
                        border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.65f)),
                        modifier = Modifier.height(48.dp).testTag("onboarding_continue_to_slides_button")
                    ) {
                        Text(s.nextButton, color = NoirAmberBright)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = NoirAmberBright)
                    }
                }
            } else {
                // Phase B: 5 Intro Slides with swipeable pager, dots, Next, and Skip
                val pagerState = rememberPagerState(pageCount = { 5 })

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp, vertical = 56.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("onboarding_slides_pager")
                    ) { page ->
                        val title = s.slideTitles.getOrElse(page) { "Detective Briefing" }
                        val desc = s.slideDescriptions.getOrElse(page) { "" }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        ) {
                            DossierCaseFileCard(
                                agedPaperLight = true,
                                showConfidentialStamp = true,
                                showPaperClip = true,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 34.dp, bottom = 24.dp)
                                ) {
                                    Text(
                                        text = "BRIEFING 0${page + 1} / 05",
                                        fontFamily = SpecialEliteFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NoirCrimson
                                    )
                                    IntroSlideIllustration(page = page)
                                    CaseTitleStampText(
                                        title = title,
                                        color = NoirInk,
                                        tiltDegrees = -0.8f
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFF3E352A),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Dots indicator
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) { idx ->
                            val selected = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 12.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) NoirAmberBright else NoirAmber.copy(alpha = 0.35f))
                                    .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    val isLast = pagerState.currentPage == 4
                    NoirPrimaryButton(
                        text = if (isLast) s.startFirstCaseButton else s.nextButton,
                        testTag = if (isLast) "onboarding_start_first_case_button" else "onboarding_next_slide_button",
                        leadingIcon = {
                            Icon(
                                imageVector = if (isLast) Icons.Default.PlayArrow else Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (isLast) {
                                onStartFirstCase()
                            } else {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        }
                    )
                }
            }

            // Always-visible Skip button in the top-right corner
            TextButton(
                onClick = onSkipAll,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 18.dp, end = 12.dp)
                    .height(48.dp)
                    .testTag("onboarding_skip_button")
            ) {
                Text(
                    text = s.skipButton.uppercase(),
                    fontFamily = SpecialEliteFontFamily,
                    color = NoirAmberBright,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun IntroSlideIllustration(page: Int) {
    Surface(
        color = NoirNight,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, NoirAmber),
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            when (page) {
                0 -> NoirDetectiveMascot(
                    mood = MascotMood.GREETING,
                    size = 104.dp
                )
                1 -> Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    // Case board cards + red string
                    val c1 = Offset(size.width * 0.22f, size.height * 0.35f)
                    val c2 = Offset(size.width * 0.50f, size.height * 0.65f)
                    val c3 = Offset(size.width * 0.78f, size.height * 0.32f)
                    drawLine(NoirCrimson, c1, c2, strokeWidth = 4f)
                    drawLine(NoirCrimson, c2, c3, strokeWidth = 4f)
                    listOf(c1, c2, c3).forEachIndexed { i, pos ->
                        drawRoundRect(
                            color = NoirPaperCream,
                            topLeft = Offset(pos.x - 32f, pos.y - 24f),
                            size = Size(64f, 48f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawCircle(if (i == 2) NoirCrimson else NoirAmber, radius = 8f, center = Offset(pos.x, pos.y - 22f))
                    }
                }
                2 -> Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        NoirDetectiveBadgeIcon(tint = NoirCrimson, filled = true, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("Lives", style = MaterialTheme.typography.labelSmall, color = NoirPaperCream)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        NoirCoinIcon(sizeDp = 44.dp)
                        Spacer(Modifier.height(4.dp))
                        Text("Coins", style = MaterialTheme.typography.labelSmall, color = NoirPaperCream)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        NoirDiamondIcon(sizeDp = 44.dp)
                        Spacer(Modifier.height(4.dp))
                        Text("Diamonds", style = MaterialTheme.typography.labelSmall, color = NoirPaperCream)
                    }
                }
                3 -> Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    // Podium bars Rookie -> Inspector -> Legend
                    val w = size.width
                    val h = size.height
                    drawRoundRect(Color(0xFF7B4A21), Offset(w * 0.14f, h * 0.50f), Size(w * 0.20f, h * 0.44f), CornerRadius(8f, 8f))
                    drawRoundRect(NoirAmber, Offset(w * 0.40f, h * 0.18f), Size(w * 0.20f, h * 0.76f), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFFB5C7D8), Offset(w * 0.66f, h * 0.36f), Size(w * 0.20f, h * 0.58f), CornerRadius(8f, 8f))
                }
                else -> Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { day ->
                        Surface(
                            color = if (day == 4) NoirAmber else NoirSurface,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NoirAmber),
                            modifier = Modifier.size(46.dp, 58.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "D${day + 1}",
                                    fontFamily = SpecialEliteFontFamily,
                                    fontSize = 11.sp,
                                    color = if (day == 4) NoirNight else NoirPaperCream
                                )
                                NoirCoinIcon(sizeDp = 20.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WhatsNewDialog(onDismiss: () -> Unit) {
    val s = LocalNoirStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NoirAmberBright) },
        title = {
            Text(
                text = "${s.whatsNewTitle} • v$CURRENT_APP_VERSION",
                fontFamily = SpecialEliteFontFamily,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NoirDetectiveMascot(
                    mood = MascotMood.HAPPY,
                    size = 64.dp,
                    speechTitle = "Inspector Pip",
                    speechBody = "The Agency Office just got a major upgrade, Detective!"
                )
                s.whatsNewHighlights.forEach { bullet ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("•", color = NoirAmberBright, fontWeight = FontWeight.Bold)
                        Text(bullet, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("whats_new_got_it_button")
            ) {
                Text("Got It")
            }
        }
    )
}

@Composable
fun LevelUpCelebrationDialog(
    newLevel: Int,
    onDismiss: () -> Unit
) {
    val unlockNote = when (newLevel) {
        2 -> "Unlocked: Detective Agencies (Clans) & Season Pass!"
        3 -> "Unlocked: Hall of Fame Legends Vault!"
        else -> "Agency reputation increased! Keep cracking cases to climb the ranks."
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = NoirAmberBright) },
        title = {
            Text(
                text = "LEVEL $newLevel REACHED!",
                fontFamily = SpecialEliteFontFamily,
                color = NoirAmberBright,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NoirDetectiveMascot(
                    mood = MascotMood.HAPPY,
                    size = 80.dp,
                    speechTitle = "Promotion Notice",
                    speechBody = unlockNote
                )
                Surface(
                    color = NoirEmerald.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NoirEmerald)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = NoirAmberBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Detective Level $newLevel Active", style = MaterialTheme.typography.titleMedium, color = NoirEmerald)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirNight),
                modifier = Modifier.testTag("level_up_collect_button")
            ) {
                Text("Carry On", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ScreenInfoHelpDialog(
    screen: AppScreen,
    onDismiss: () -> Unit
) {
    val (title, body) = when (screen) {
        AppScreen.HOME -> "Agency Office" to "Tap objects in your Agency Office (Desk for Daily Case, Corkboard for Archives, Door for Pawn Shop, Trophy Shelf for Achievements, Phone for Missions) or open Detective HQ."
        AppScreen.DETECTIVE_HQ -> "Detective HQ" to "All 6 agency wings sit in collapsible folders. Expand one folder at a time or search above to jump straight to any mode."
        AppScreen.STORY_MODE -> "Story Mode" to "Solve 5 linked chapters of The Clockwork Syndicate in order. Each solved chapter unlocks the next and pays bonus Coins & Diamonds."
        AppScreen.SEASON_PASS -> "Season Pass" to "Earn Season XP from every case you play. Collect Free track rewards or unlock the Premium track for 80 Diamonds."
        AppScreen.CLANS -> "Detective Agencies (Clans)" to "Create or join an agency of up to 30 detectives, chat in real time, and clear 15 cases together weekly for bonus Diamonds."
        AppScreen.FRIENDS -> "Friends & Rivals" to "Track fellow detectives, copy your Agency Invite Code, and compare stats."
        AppScreen.CASE_INTRO -> "Case Briefing" to "Review the crime report and examine the 4 suspect Polaroids before accepting the case."
        AppScreen.CLUE_ROUND -> "Evidence Round" to "Answer clues before the pocket watch runs out to cross off innocent suspects. Use Hints, +10s, or Skip when needed."
        AppScreen.ACCUSATION -> "Final Accusation" to "Tap the suspect whose alibi doesn't hold up against your evidence board!"
        AppScreen.RESULT -> "Case Result" to "Inspect your XP, RP, and Coin earnings, generate a Noir Share Card, or send a Duel link to challenge a friend."
        AppScreen.MISSIONS -> "Daily & Weekly Missions" to "Complete 3 daily missions to unlock the Bonus Chest. Check the countdowns before daily and weekly resets."
        AppScreen.ACHIEVEMENTS -> "Achievements Showcase" to "Unlock 21 honors across Bronze, Silver, and Gold tiers, then pin your top 3 badges."
        AppScreen.LEADERBOARD -> "Most Wanted Rankings" to "Filter Global Top 100, Regional, or Friends leaderboards across Weekly and All-Time boards."
        AppScreen.HALL_OF_FAME -> "Hall of Fame" to "Past season champions immortalized in gold dossiers."
        AppScreen.DAILY_REWARDS -> "Daily Calendar & Spin" to "Claim 7-day check-in rewards and spin the Lucky Magnifier once every day."
        AppScreen.SHOP -> "Pawn Shop" to "Refill Lives, convert Diamonds to Coins, grab the 24-hour Starter Offer, or equip new Outfits & Noir Backdrops."
        AppScreen.PROFILE -> "Agent Dossier" to "Update your codename, bio, region, avatar, frame, and showcase badges."
        AppScreen.SETTINGS -> "Settings & Audio" to "Tune Graphics Quality (Auto/High/Normal/Medium/Low), Music & SFX sliders, Language, and Notifications."
        AppScreen.HOW_TO_PLAY -> "Field Manual" to "Browse all 7 handbook chapters, check What's New, or replay the Guided First Case tutorial."
        AppScreen.RANK_AND_SEASON -> "Rank & Season" to "Climb from Rookie III to Legend I. Every 30 days seasons award tier prizes and softly reset RP."
        else -> "Detective Guide" to "Tap any control to inspect options and collect your rewards."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.HelpOutline, contentDescription = null, tint = NoirAmberBright) },
        title = { Text(title, fontFamily = SpecialEliteFontFamily) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("screen_help_close_button")
            ) {
                Text("Got It")
            }
        }
    )
}
