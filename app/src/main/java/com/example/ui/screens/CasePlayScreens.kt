package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdUnits
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DetectiveAvatar
import com.example.model.Suspect
import com.example.share.ScoreCardSharer
import com.example.ui.components.CaseIntroDeskBackdrop
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.ClueBoardBackdrop
import com.example.ui.components.CrackingDetectiveBadgeRow
import com.example.ui.components.DetectiveSilhouettePortrait
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.LocalNoirTapFeedback
import com.example.ui.components.MascotMood
import com.example.ui.components.NoirCoinIcon
import com.example.ui.components.NoirDetectiveMascot
import com.example.ui.components.NoirDiamondIcon
import com.example.ui.components.NoirMagnifierIcon
import com.example.ui.components.NoirPrimaryButton
import com.example.ui.components.PolaroidSuspectCard
import com.example.ui.components.RankEmblemBadge
import com.example.ui.components.ResultCelebrationOverlay
import com.example.ui.components.StampSlamBadge
import com.example.ui.components.VintageStopwatchTimer
import com.example.ui.theme.LocalNoirStrings
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirAmberDark
import com.example.ui.theme.NoirCard
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirInk
import com.example.ui.theme.NoirNight
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.NoirSurface
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.CaseCrackerUiState
import com.example.viewmodel.CaseCrackerViewModel
import com.example.viewmodel.ShareCardKind
import com.example.viewmodel.ShareCardRequest
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private fun suspectToneColor(tone: String): Color = when (tone.lowercase()) {
    "crimson" -> NoirCrimson
    "emerald" -> NoirEmerald
    "slate" -> Color(0xFF648DE5)
    else -> NoirAmber
}

@Composable
fun CaseIntroScreen(
    uiState: CaseCrackerUiState,
    onStartRound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val mysteryCase = uiState.round.activeCase ?: return
    val visual = LocalNoirVisualConfig.current
    val story = mysteryCase.story
    var revealedChars by remember(mysteryCase.id) {
        mutableIntStateOf(if (!visual.allowAnimations) story.length else 0)
    }

    LaunchedEffect(mysteryCase.id, visual.allowAnimations) {
        if (!visual.allowAnimations) {
            revealedChars = story.length
            return@LaunchedEffect
        }
        revealedChars = 0
        while (revealedChars < story.length) {
            revealedChars = (revealedChars + 2).coerceAtMost(story.length)
            delay(20L)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CaseIntroDeskBackdrop(pack = mysteryCase.pack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("intro_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NoirPaperCream)
                }
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = mysteryCase.pack.title.uppercase(),
                        fontFamily = SpecialEliteFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = NoirAmberBright
                    )
                    CaseTitleStampText(
                        title = mysteryCase.title,
                        color = NoirPaperCream,
                        tiltDegrees = -1.1f
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Aged-Paper Case File Briefing with Typewriter Story
            DossierCaseFileCard(
                agedPaperLight = true,
                showConfidentialStamp = true,
                showPaperClip = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { revealedChars = story.length }
            ) {
                Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 18.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "CASE BRIEFING",
                            fontFamily = SpecialEliteFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            color = NoirCrimson
                        )
                        if (revealedChars < story.length) {
                            Text(
                                text = "Tap to skip",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF5A4E3E)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = story.substring(0, revealedChars),
                        style = MaterialTheme.typography.bodyLarge,
                        color = NoirInk,
                        lineHeight = 23.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Suspect Polaroids",
                fontFamily = SpecialEliteFontFamily,
                style = MaterialTheme.typography.titleLarge,
                color = NoirPaperCream
            )
            Spacer(Modifier.height(8.dp))

            // 2x2 Polaroid Suspect Photos Connected with Red String
            Box(modifier = Modifier.fillMaxWidth()) {
                if (visual.useTextures) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        val tl = Offset(w * 0.25f, h * 0.05f)
                        val tr = Offset(w * 0.75f, h * 0.05f)
                        val bl = Offset(w * 0.25f, h * 0.54f)
                        val br = Offset(w * 0.75f, h * 0.54f)
                        listOf(tl to tr, tr to bl, bl to br, tl to br).forEach { (a, b) ->
                            drawLine(NoirCrimson.copy(alpha = 0.65f), a, b, strokeWidth = 3f)
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    mysteryCase.suspects.chunked(2).forEachIndexed { rowIdx, pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEachIndexed { colIdx, suspect ->
                                val idx = rowIdx * 2 + colIdx
                                FlippingPolaroidIntroCard(
                                    suspect = suspect,
                                    index = idx,
                                    allowAnimations = visual.allowAnimations,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            val s = LocalNoirStrings.current
            if (uiState.round.isTutorial) {
                Surface(
                    color = NoirSurface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, NoirAmberBright),
                    modifier = Modifier.fillMaxWidth().testTag("tutorial_intro_coach")
                ) {
                    Box(modifier = Modifier.padding(12.dp)) {
                        NoirDetectiveMascot(
                            mood = MascotMood.GREETING,
                            size = 58.dp,
                            speechTitle = "GUIDED FIRST CASE",
                            speechBody = s.tutorialIntroCoach
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            } else {
                Surface(
                    color = NoirSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(10.dp)) {
                        NoirDetectiveMascot(
                            mood = MascotMood.THINKING,
                            size = 52.dp,
                            speechTitle = "INSPECTOR PIP",
                            speechBody = if (uiState.round.isPracticeMode) {
                                "Practice Briefing active — no Detective Lives will be spent!"
                            } else {
                                "Study every suspect's alibi carefully before accepting the Case File."
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            val hasUnlimited = uiState.player.hasUnlimitedLives(System.currentTimeMillis())
            val acceptLabel = when {
                uiState.round.isTutorial -> "Accept Guided Case (Free)"
                uiState.round.isPracticeMode -> "Accept Practice Case (Free)"
                hasUnlimited -> "Accept Case (Unlimited)"
                else -> "Accept Case (-1 Life)"
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                NoirPrimaryButton(
                    text = acceptLabel,
                    onClick = onStartRound,
                    testTag = "start_clue_round_button",
                    modifier = Modifier.fillMaxWidth()
                )
                if (uiState.round.isTutorial) {
                    TutorialPointingHand(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 14.dp, top = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TutorialPointingHand(modifier: Modifier = Modifier) {
    val visual = LocalNoirVisualConfig.current
    val bob = if (visual.allowAnimations) {
        val inf = rememberInfiniteTransition(label = "tut_hand")
        val y by inf.animateFloat(
            initialValue = -4f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
            label = "bob"
        )
        y
    } else 0f
    Surface(
        color = NoirAmberBright,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, NoirNight),
        modifier = modifier.graphicsLayer { translationY = bob }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.TouchApp,
                contentDescription = "Tutorial Tap Here",
                tint = NoirNight,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = "TAP",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NoirNight
            )
        }
    }
}

@Composable
private fun FlippingPolaroidIntroCard(
    suspect: Suspect,
    index: Int,
    allowAnimations: Boolean,
    modifier: Modifier = Modifier
) {
    val flipAnim = remember { Animatable(if (!allowAnimations) 0f else 90f) }
    LaunchedEffect(suspect.name, allowAnimations) {
        if (allowAnimations) {
            delay(index * 150L)
            flipAnim.animateTo(0f, tween(450, easing = FastOutSlowInEasing))
        } else {
            flipAnim.snapTo(0f)
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            rotationY = flipAnim.value
            cameraDistance = 12f * density
            alpha = if (flipAnim.value > 85f) 0f else 1f
        }
    ) {
        PolaroidSuspectCard(
            suspect = suspect,
            index = index,
            eliminated = false,
            compact = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ClueRoundScreen(
    uiState: CaseCrackerUiState,
    onSubmitAnswer: (Int) -> Unit,
    onUseHint: () -> Unit,
    onUseExtraTime: () -> Unit,
    onUseSkip: () -> Unit,
    onResumePausedCase: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val round = uiState.round
    val activeCase = round.activeCase ?: return
    val question = activeCase.questions.getOrNull(round.questionIndex) ?: return
    val visual = LocalNoirVisualConfig.current

    // Screen shake on wrong answer
    val screenShake = remember { Animatable(0f) }
    LaunchedEffect(round.wrongShakeNonce) {
        if (round.wrongShakeNonce > 0 && visual.allowImportantEffects) {
            listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                screenShake.animateTo(target, tween(45))
            }
        }
    }

    val isUrgent = round.timeLeftSec <= 5 && round.selectedOptionIndex == null
    val isWarning = round.timeLeftSec in 6..10 && round.selectedOptionIndex == null
    val timerColor = when {
        isUrgent -> NoirCrimson
        isWarning -> Color(0xFFE07A22)
        else -> NoirAmber
    }
    val urgentScale = if (isUrgent && visual.allowParticles) {
        val inf = rememberInfiniteTransition(label = "urgent_timer")
        val s by inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
            label = "pulse"
        )
        s
    } else 1f

    // Heartbeat vignette pulse in final 3 seconds on High/Normal
    val heartbeatAlpha = if (round.timeLeftSec in 1..3 && round.selectedOptionIndex == null && visual.allowParticles) {
        val inf = rememberInfiniteTransition(label = "hb")
        val a by inf.animateFloat(
            initialValue = 0.04f,
            targetValue = 0.22f,
            animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse),
            label = "hb_alpha"
        )
        a
    } else 0f

    // Magnifying glass scans across options 0..3 as timer counts down
    val scanIndex = ((CaseCrackerViewModel.QUESTION_TIMER_SEC - round.timeLeftSec) % 4).coerceIn(0, 3)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(screenShake.value.roundToInt(), 0) }
    ) {
        ClueBoardBackdrop()

        if (heartbeatAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NoirCrimson.copy(alpha = heartbeatAlpha))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Top Clue Round HUD
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("clue_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Leave Case")
                    }
                    Text(
                        text = "CLUE ${round.questionIndex + 1}/${activeCase.questions.size}",
                        fontFamily = SpecialEliteFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        color = NoirAmber
                    )
                }
                CrackingDetectiveBadgeRow(
                    remaining = round.badgesRemaining,
                    lastCrackedIndex = round.lastCrackedBadgeIndex
                )
            }

            Spacer(Modifier.height(8.dp))

            // Vintage Pocket Watch Timer + Progress Strip
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.2.dp, timerColor.copy(alpha = 0.85f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = urgentScale
                        scaleY = urgentScale
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    VintageStopwatchTimer(
                        timeLeftSec = round.timeLeftSec,
                        maxTimeSec = CaseCrackerViewModel.QUESTION_TIMER_SEC
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${round.timeLeftSec}s remaining",
                                fontFamily = SpecialEliteFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isUrgent) NoirCrimson else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Score: ${round.roundScore}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NoirAmberBright
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (round.timeLeftSec / 20f).coerceIn(0f, 1f) },
                            color = timerColor,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 4 Polaroid Suspect Photos Pinned on Board with Red String
            Box(modifier = Modifier.fillMaxWidth()) {
                if (visual.useTextures) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val yPin = 12f
                        drawLine(
                            color = NoirCrimson.copy(alpha = 0.65f),
                            start = Offset(40f, yPin),
                            end = Offset(size.width - 40f, yPin + 6f),
                            strokeWidth = 2.6f
                        )
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(activeCase.suspects.size) { idx ->
                        val suspect = activeCase.suspects[idx]
                        val eliminated = round.eliminatedSuspectIndices.contains(idx)
                        PolaroidSuspectCard(
                            suspect = suspect,
                            index = idx,
                            eliminated = eliminated,
                            compact = true,
                            modifier = Modifier.width(134.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Pinned Aged-Paper Question Note
            DossierCaseFileCard(
                agedPaperLight = true,
                showConfidentialStamp = false,
                showPaperClip = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 26.dp, bottom = 16.dp)) {
                    Text(
                        text = question.prompt,
                        fontFamily = SpecialEliteFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = NoirInk,
                        lineHeight = 26.sp
                    )
                    if (round.lastAnswerCorrect == true && round.revealedClues.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = NoirEmerald.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.2.dp, NoirEmerald)
                        ) {
                            Text(
                                text = "CLUE FOUND: ${round.revealedClues.last()}",
                                fontFamily = SpecialEliteFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF0E4F48),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Guided First Case Coach Banner
            if (round.isTutorial) {
                val s = LocalNoirStrings.current
                Surface(
                    color = NoirSurface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, NoirAmberBright),
                    modifier = Modifier.fillMaxWidth().testTag("tutorial_clue_coach")
                ) {
                    Box(modifier = Modifier.padding(10.dp)) {
                        NoirDetectiveMascot(
                            mood = MascotMood.THINKING,
                            size = 52.dp,
                            speechTitle = "INSPECTOR PIP • STEP ${round.questionIndex + 1}",
                            speechBody = s.tutorialClueCoach
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // 4 Beveled Typewriter-Key / Brass Plate Option Buttons + Moving Magnifier
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEachIndexed { idx, optionText ->
                    val eliminatedOpt = round.eliminatedOptionIndices.contains(idx)
                    val isSelected = round.selectedOptionIndex == idx
                    val isCorrectSelection = isSelected && round.lastAnswerCorrect == true
                    val isWrongSelection = isSelected && round.lastAnswerCorrect == false
                    val revealCorrect = round.selectedOptionIndex != null && idx == question.correctIndex
                    val showTutorialPointer = round.isTutorial && idx == question.correctIndex && round.selectedOptionIndex == null

                    Box(modifier = Modifier.fillMaxWidth()) {
                        TypewriterKeyOptionButton(
                            letter = 'A' + idx,
                            text = optionText,
                            eliminated = eliminatedOpt,
                            isCorrect = isCorrectSelection || revealCorrect,
                            isWrong = isWrongSelection,
                            isScanning = (scanIndex == idx && round.selectedOptionIndex == null && !eliminatedOpt && visual.allowParticles) || showTutorialPointer,
                            enabled = !eliminatedOpt && round.selectedOptionIndex == null,
                            onClick = { onSubmitAnswer(idx) },
                            testTag = "clue_option_$idx"
                        )
                        if (showTutorialPointer) {
                            TutorialPointingHand(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Powerups Bar (Hint, +10s, Skip)
            val tapFeedback = LocalNoirTapFeedback.current
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val hintLabel = when {
                    !round.freeHintUsedThisCase -> "Hint (Free)"
                    uiState.player.freeHintTokens > 0 -> "Hint (${uiState.player.freeHintTokens} Free)"
                    else -> "Hint (${CaseCrackerViewModel.HINT_COIN_COST})"
                }
                AssistChip(
                    onClick = {
                        tapFeedback()
                        onUseHint()
                    },
                    label = { Text(hintLabel, maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.Lightbulb, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("powerup_hint_button")
                )
                AssistChip(
                    onClick = {
                        tapFeedback()
                        onUseExtraTime()
                    },
                    label = { Text("+10s (${CaseCrackerViewModel.EXTRA_TIME_COIN_COST})", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.MoreTime, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("powerup_time_button")
                )
                AssistChip(
                    onClick = {
                        tapFeedback()
                        onUseSkip()
                    },
                    label = { Text("Skip (${CaseCrackerViewModel.SKIP_QUESTION_COIN_COST})", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.FastForward, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("powerup_skip_button")
                )
            }

            if (round.revealedClues.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Evidence Notes",
                    fontFamily = SpecialEliteFontFamily,
                    style = MaterialTheme.typography.labelLarge,
                    color = NoirAmber
                )
                Spacer(Modifier.height(6.dp))
                round.revealedClues.forEachIndexed { i, clue ->
                    Text(
                        text = "• Clue ${i + 1}: $clue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        if (round.pausedForNetworkDrop) {
            Surface(
                color = Color(0xE607090F),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("clue_round_paused_overlay")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, NoirAmber),
                        modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(22.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(40.dp))
                            Text(
                                text = "Connection lost. Your case is paused.",
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Your question timer is frozen safely. You can continue solving offline anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onResumePausedCase,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_paused_case_button")
                            ) {
                                Text("Continue Offline")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypewriterKeyOptionButton(
    letter: Char,
    text: String,
    eliminated: Boolean,
    isCorrect: Boolean,
    isWrong: Boolean,
    isScanning: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val visual = LocalNoirVisualConfig.current
    val tapFeedback = LocalNoirTapFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressY by animateFloatAsState(
        targetValue = if (pressed && enabled && visual.allowAnimations) 3f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
        label = "key_press"
    )

    val optionShake = remember { Animatable(0f) }
    LaunchedEffect(isWrong, visual.allowImportantEffects) {
        if (isWrong && visual.allowImportantEffects) {
            listOf(-14f, 14f, -8f, 8f, 0f).forEach {
                optionShake.animateTo(it, tween(40))
            }
        }
    }

    val faceColor = when {
        isCorrect -> Color(0xFF134841)
        isWrong -> Color(0xFF4C141A)
        eliminated -> NoirCard.copy(alpha = 0.45f)
        else -> NoirSurface
    }
    val bevelColor = when {
        isCorrect -> Color(0xFF092824)
        isWrong -> Color(0xFF28080C)
        else -> Color(0xFF090B10)
    }
    val borderColor = when {
        isCorrect -> NoirEmerald
        isWrong -> NoirCrimson
        isScanning -> NoirAmberBright
        else -> NoirAmber.copy(alpha = 0.55f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(optionShake.value.roundToInt(), 0) }
            .alpha(if (eliminated) 0.40f else 1f)
            .shadow(elevation = if (pressed) 1.dp else 3.dp, shape = RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(bevelColor)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    tapFeedback()
                    onClick()
                }
            )
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (pressed && enabled) 1.dp else 4.dp)
                .graphicsLayer { translationY = pressY }
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (visual.useTextures && !eliminated) {
                        Brush.verticalGradient(listOf(faceColor.copy(alpha = 0.96f), faceColor))
                    } else {
                        Brush.verticalGradient(listOf(faceColor, faceColor))
                    }
                )
                .border(1.4.dp, borderColor, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Keycap letter disk
                    Surface(
                        color = if (isCorrect) NoirEmerald else if (isWrong) NoirCrimson else NoirAmber,
                        contentColor = NoirNight,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NoirAmberDark),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = letter.toString(),
                                fontFamily = SpecialEliteFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect || isWrong) NoirPaperCream else NoirNight
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = NoirPaperCream,
                        textDecoration = if (eliminated) TextDecoration.LineThrough else TextDecoration.None
                    )
                }
                if (isScanning) {
                    NoirMagnifierIcon(
                        tint = NoirAmberBright,
                        contentDescription = "Scanning",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AccusationScreen(
    uiState: CaseCrackerUiState,
    onAccuse: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val round = uiState.round
    val activeCase = round.activeCase ?: return

    Box(modifier = Modifier.fillMaxSize()) {
        ClueBoardBackdrop()

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("accusation_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            text = "FINAL ACCUSATION",
                            fontFamily = SpecialEliteFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            color = NoirAmber
                        )
                        CaseTitleStampText(
                            title = "Name the Culprit",
                            color = NoirPaperCream,
                            tiltDegrees = -0.8f
                        )
                    }
                }
            }

            if (round.revealedClues.isNotEmpty()) {
                item {
                    DossierCaseFileCard(
                        agedPaperLight = true,
                        showConfidentialStamp = false,
                        showPaperClip = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 26.dp, bottom = 14.dp)) {
                            Text(
                                text = "Uncovered Clues",
                                fontFamily = SpecialEliteFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = NoirCrimson
                            )
                            Spacer(Modifier.height(6.dp))
                            round.revealedClues.forEach { clue ->
                                Text("• $clue", style = MaterialTheme.typography.bodyMedium, color = NoirInk)
                            }
                        }
                    }
                }
            }

            if (round.isTutorial) {
                item {
                    val s = LocalNoirStrings.current
                    Surface(
                        color = NoirSurface.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, NoirAmberBright),
                        modifier = Modifier.fillMaxWidth().testTag("tutorial_accuse_coach")
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            NoirDetectiveMascot(
                                mood = MascotMood.THINKING,
                                size = 54.dp,
                                speechTitle = "INSPECTOR PIP • FINAL STEP",
                                speechBody = s.tutorialAccuseCoach
                            )
                        }
                    }
                }
            }

            items(activeCase.suspects.size) { idx ->
                val suspect = activeCase.suspects[idx]
                val eliminated = round.eliminatedSuspectIndices.contains(idx)
                val tone = suspectToneColor(suspect.portraitTone)
                val avatarChoice = DetectiveAvatar.entries[idx % DetectiveAvatar.entries.size]
                val highlightCulpritTutorial = round.isTutorial && idx == activeCase.culpritIndex && !eliminated
                val tapFeedback = LocalNoirTapFeedback.current

                Box(modifier = Modifier.fillMaxWidth()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (eliminated) 0.55f else 0.96f)
                        ),
                        border = BorderStroke(
                            if (highlightCulpritTutorial) 2.5.dp else 1.5.dp,
                            when {
                                highlightCulpritTutorial -> NoirAmberBright
                                eliminated -> NoirCrimson.copy(alpha = 0.5f)
                                else -> tone
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF141822))
                                    .border(1.dp, tone)
                            ) {
                                DetectiveSilhouettePortrait(
                                    avatar = avatarChoice,
                                    accentColor = if (eliminated) Color.Gray else tone
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = suspect.name,
                                    fontFamily = SpecialEliteFontFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    textDecoration = if (eliminated) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(suspect.role, style = MaterialTheme.typography.labelMedium, color = tone)
                                Spacer(Modifier.height(4.dp))
                                Text(suspect.bio, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.width(10.dp))
                            if (!eliminated) {
                                Button(
                                    onClick = {
                                        tapFeedback()
                                        onAccuse(idx)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NoirCrimson, contentColor = NoirPaperCream),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("accuse_suspect_$idx")
                                ) {
                                    Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Accuse")
                                }
                            }
                        }
                    }
                    if (eliminated) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 16.dp)
                        ) {
                            StampSlamBadge(text = "ELIMINATED", color = NoirCrimson, visible = true)
                        }
                    } else if (highlightCulpritTutorial) {
                        TutorialPointingHand(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResultScreen(
    uiState: CaseCrackerUiState,
    onUnlockAllPacks: () -> Unit,
    onOpenShareCard: (ShareCardRequest) -> Unit,
    onChallengeFriend: ((String) -> Unit) -> Unit,
    onLinkGoogleQuick: () -> Unit,
    onPlayAnother: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onPlayAnother)
    val context = LocalContext.current
    val round = uiState.round
    val activeCase = round.activeCase ?: return
    val solved = round.solved == true
    val visual = LocalNoirVisualConfig.current
    val failShake = remember { Animatable(0f) }

    LaunchedEffect(solved, visual.allowImportantEffects) {
        if (!solved && visual.allowImportantEffects) {
            listOf(-22f, 22f, -15f, 15f, -7f, 0f).forEach {
                failShake.animateTo(it, tween(50))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(failShake.value.roundToInt(), 0) }
    ) {
        ClueBoardBackdrop()
        ResultCelebrationOverlay(solved = solved)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Spacer(Modifier.height(6.dp))

            // Aged-Paper Official Precinct Verdict Dossier
            DossierCaseFileCard(
                agedPaperLight = true,
                showConfidentialStamp = false,
                showPaperClip = true,
                accentBorder = if (solved) NoirAmber else NoirCrimson,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 18.dp)
                ) {
                    StampSlamBadge(
                        text = if (solved) "CASE SOLVED" else "CASE FAILED",
                        color = if (solved) Color(0xFF0E6B62) else NoirCrimson,
                        visible = true,
                        tiltDegrees = if (solved) -5f else 5f
                    )
                    CaseTitleStampText(
                        title = activeCase.title,
                        color = NoirInk,
                        tiltDegrees = -0.8f
                    )
                    Text(
                        text = "Culprit: ${activeCase.suspects[activeCase.culpritIndex].name}",
                        fontFamily = SpecialEliteFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = NoirCrimson
                    )

                    // Metallic Rank Medal Display
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        RankEmblemBadge(
                            rank = uiState.player.rank,
                            division = uiState.player.rankDivision,
                            size = 54.dp,
                            spinReveal = round.rankUpTo != null
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = uiState.player.fullRankTitle,
                                fontFamily = SpecialEliteFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = NoirInk
                            )
                            Text(
                                text = "${uiState.player.rankPoints} RP (${if (round.rpDelta >= 0) "+${round.rpDelta}" else "${round.rpDelta}"})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (round.rpDelta >= 0) Color(0xFF0E6B62) else NoirCrimson
                            )
                        }
                    }

                    ResultStatRow("Round Score", "${round.roundScore}", darkInk = true)
                    ResultStatRow("Solve Time", ScoreCardSharer.formatTimeMmSs(round.elapsedSeconds), darkInk = true)
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Coins Earned", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4A3F32))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("+${round.coinsEarned}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NoirInk)
                            Spacer(Modifier.width(5.dp))
                            NoirCoinIcon(sizeDp = 18.dp)
                        }
                    }
                    if (round.diamondsEarned > 0) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Diamonds Earned", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4A3F32))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("+${round.diamondsEarned}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NoirInk)
                                Spacer(Modifier.width(5.dp))
                                NoirDiamondIcon(sizeDp = 18.dp)
                            }
                        }
                    }
                    if (round.xpEarned > 0) {
                        ResultStatRow("Agency XP Earned", "+${round.xpEarned} XP (Lv.${uiState.player.level})", darkInk = true)
                    }
                    if (round.streakBonusCoins > 0) {
                        ResultStatRow("Streak Milestone Bonus", "+${round.streakBonusCoins} Coins", darkInk = true)
                    }
                    Spacer(Modifier.height(4.dp))
                    NoirDetectiveMascot(
                        mood = if (solved) MascotMood.HAPPY else MascotMood.WORRIED,
                        size = 54.dp,
                        speechTitle = "INSPECTOR PIP",
                        speechBody = when {
                            round.isTutorial -> "Outstanding work, Detective! Welcome gift credited: +100 Coins, +1 Free Hint, and +10 Free Lives."
                            solved -> "Clean arrest, Detective! Collect your dossier rewards and pick the next Case File."
                            else -> "That suspect slipped away—review the evidence notes and try another Case File!"
                        }
                    )
                }
            }

            if (round.tutorialWelcomeRewardGranted) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = NoirEmerald.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, NoirEmerald),
                    modifier = Modifier.fillMaxWidth().testTag("tutorial_welcome_reward_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "AGENCY WELCOME REWARD COLLECTED",
                            fontFamily = SpecialEliteFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            color = NoirEmerald
                        )
                        Text(
                            text = "+100 Coins • +1 Free Hint • +10 Free Lives • +100 XP",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NoirPaperCream
                        )
                    }
                }
            }

            // Head-to-Head Friend Challenge Comparison
            round.headToHead?.let { h2h ->
                Spacer(Modifier.height(14.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (h2h.playerWon) NoirEmerald.copy(alpha = 0.16f) else NoirAmber.copy(alpha = 0.14f)
                    ),
                    border = BorderStroke(1.5.dp, if (h2h.playerWon) NoirEmerald else NoirAmber),
                    modifier = Modifier.fillMaxWidth().testTag("head_to_head_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = when {
                                h2h.playerWon -> "HEAD-TO-HEAD VICTORY! (+${h2h.bonusCoins} Coins)"
                                h2h.isTie -> "HEAD-TO-HEAD TIE! (+${h2h.bonusCoins} Coins)"
                                else -> "HEAD-TO-HEAD RESULT"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (h2h.playerWon) NoirEmerald else NoirAmberBright
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("YOU", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${h2h.playerScore} pts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${ScoreCardSharer.formatTimeMmSs(h2h.playerTimeSec)} • ${h2h.playerBadgesLeft}/3 badges",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text("VS", style = MaterialTheme.typography.headlineMedium, color = NoirAmber)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(h2h.challengerName.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${h2h.challengerScore} pts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${ScoreCardSharer.formatTimeMmSs(h2h.challengerTimeSec)} • ${h2h.challengerBadgesLeft}/3 badges",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        if (uiState.isGuestMode && !uiState.isAuthenticatedWithGoogle) {
                            OutlinedButton(
                                onClick = onLinkGoogleQuick,
                                modifier = Modifier.fillMaxWidth().testTag("h2h_guest_save_progress_button")
                            ) {
                                Text("Save Challenge Progress with Google")
                            }
                        }
                    }
                }
            }

            if (round.rankUpTo != null) {
                Spacer(Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = NoirAmber.copy(alpha = 0.16f)),
                    border = BorderStroke(1.5.dp, NoirAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        RankEmblemBadge(
                            rank = round.rankUpTo,
                            division = uiState.player.rankDivision,
                            size = 64.dp,
                            spinReveal = true
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("RANK PROMOTION!", style = MaterialTheme.typography.labelLarge, color = NoirAmberBright)
                            Text(
                                text = "Promoted to ${uiState.player.fullRankTitle}",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "+50 Coins & +15 Diamonds awarded!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NoirEmerald
                            )
                        }
                        IconButton(
                            onClick = {
                                onOpenShareCard(
                                    ShareCardRequest(
                                        kind = ShareCardKind.RANK_UP,
                                        title = uiState.player.fullRankTitle,
                                        subtitle = "Promoted from ${activeCase.title}",
                                        solved = true,
                                        score = round.roundScore,
                                        solveTimeSec = round.elapsedSeconds,
                                        shareUrl = com.example.model.GAME_SHARE_URL
                                    )
                                )
                            },
                            modifier = Modifier.testTag("share_rank_up_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share Rank Card", tint = NoirAmber)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            NoirPrimaryButton(
                text = "Share 9:16 / 1:1 Card",
                testTag = "result_share_button",
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                onClick = {
                    onOpenShareCard(
                        ShareCardRequest(
                            kind = ShareCardKind.CASE_RESULT,
                            title = activeCase.title,
                            subtitle = if (solved) "Case Solved" else "Case Failed",
                            solved = solved,
                            score = round.roundScore,
                            solveTimeSec = round.elapsedSeconds,
                            badgesLeft = round.badgesRemaining,
                            shareUrl = uiState.latestChallengeUrl ?: com.example.model.GAME_SHARE_URL
                        )
                    )
                }
            )

            if (solved) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onChallengeFriend { challengeUrl ->
                            val timeStr = ScoreCardSharer.formatTimeMmSs(round.elapsedSeconds.coerceAtLeast(5))
                            val shareText = "${uiState.player.codename} solved '${activeCase.title}' in $timeStr! Can you beat it? $challengeUrl"
                            ScoreCardSharer.copyToClipboard(context, "Case Cracker Challenge", challengeUrl)
                            val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(android.content.Intent.createChooser(sendIntent, "Challenge a Friend"))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NoirAmber.copy(alpha = 0.22f), contentColor = NoirAmberBright),
                    border = BorderStroke(1.dp, NoirAmber),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("challenge_friend_button")
                ) {
                    NoirMagnifierIcon(tint = NoirAmberBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Challenge a Friend", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(10.dp))

            val tapFeedbackResult = LocalNoirTapFeedback.current
            OutlinedButton(
                onClick = {
                    tapFeedbackResult()
                    onPlayAnother()
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("result_back_home_button")
            ) {
                Text("Back to Agency Office")
            }

            // Monetization Placeholders (hidden if user unlocked ad-free packs)
            if (!uiState.player.packsUnlocked) {
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(Icons.Default.AdUnits, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Banner Ad Placement (Demo Placeholder)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onUnlockAllPacks,
                    colors = ButtonDefaults.buttonColors(containerColor = NoirEmerald, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("remove_ads_unlock_packs_button")
                ) {
                    Icon(Icons.Default.LockOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Remove ads + unlock all case packs", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ResultStatRow(label: String, value: String, darkInk: Boolean = false) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (darkInk) Color(0xFF4A3F32) else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (darkInk) NoirInk else MaterialTheme.colorScheme.onSurface
        )
    }
}
