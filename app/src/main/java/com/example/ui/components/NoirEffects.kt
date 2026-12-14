package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DetectiveAvatar
import com.example.model.DetectiveRank
import com.example.model.PlayerProfileState
import com.example.model.ProfileFrame
import com.example.model.Suspect
import com.example.ui.theme.LocalNoirStrings
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.MedalBronze
import com.example.ui.theme.MedalGold
import com.example.ui.theme.MedalPlatinum
import com.example.ui.theme.MedalSilver
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirAmberDark
import com.example.ui.theme.NoirCard
import com.example.ui.theme.NoirCardElevated
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirInk
import com.example.ui.theme.NoirLeather
import com.example.ui.theme.NoirLeatherEdge
import com.example.ui.theme.NoirLeatherStitch
import com.example.ui.theme.NoirNight
import com.example.ui.theme.NoirPaperBorder
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.NoirPaperShadow
import com.example.ui.theme.NoirSurface
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.CollectBurstEvent
import com.example.viewmodel.CollectBurstType
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalNoirTapFeedback = staticCompositionLocalOf<() -> Unit> { {} }

/**
 * Brass plate / beveled vintage press-down button with sound + haptic tap feedback.
 */
@Composable
fun NoirPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "primary_button",
    enabled: Boolean = true,
    containerColor: Color = NoirAmber,
    contentColor: Color = NoirNight,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val visual = LocalNoirVisualConfig.current
    val tapFeedback = LocalNoirTapFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateFloatAsState(
        targetValue = if (pressed && enabled && visual.allowAnimations) 3f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
        label = "brass_press"
    )

    val topFaceColor = if (enabled) containerColor else NoirCardElevated
    val bottomBevelColor = if (enabled) NoirAmberDark else Color(0xFF161A22)
    val highlightColor = if (enabled) NoirAmberBright else Color(0xFF2D3342)
    val inkColor = if (enabled) contentColor else Color(0xFF7B8396)

    Box(
        modifier = modifier
            .height(54.dp)
            .shadow(elevation = if (pressed) 1.dp else 3.dp, shape = RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(bottomBevelColor)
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
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (pressed && enabled) 1.dp else 4.dp)
                .graphicsLayer { translationY = pressOffset }
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (visual.useTextures && enabled) {
                        Brush.verticalGradient(listOf(highlightColor, topFaceColor))
                    } else {
                        Brush.verticalGradient(listOf(topFaceColor, topFaceColor))
                    }
                )
                .border(1.5.dp, highlightColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                .padding(horizontal = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text.uppercase(),
                    fontFamily = SpecialEliteFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = inkColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Stamped slightly rotated case title badge.
 */
@Composable
fun CaseTitleStampText(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = NoirAmberBright,
    tiltDegrees: Float = -1.4f
) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        fontFamily = SpecialEliteFontFamily,
        color = color,
        modifier = modifier.graphicsLayer { rotationZ = tiltDegrees }
    )
}

/**
 * Case-file dossier container with folded corner, paper clip, subtle paper texture (on High/Normal),
 * and an optional crimson "CONFIDENTIAL" stamp.
 */
@Composable
fun DossierCaseFileCard(
    modifier: Modifier = Modifier,
    agedPaperLight: Boolean = false,
    showConfidentialStamp: Boolean = true,
    showPaperClip: Boolean = true,
    accentBorder: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val visual = LocalNoirVisualConfig.current
    val usePaper = agedPaperLight || !visual.isDarkNoir
    val baseFill = if (usePaper) NoirPaperCream else NoirSurface
    val foldFill = if (usePaper) NoirPaperShadow else NoirCardElevated
    val borderCol = accentBorder ?: if (usePaper) NoirPaperBorder else NoirAmber.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(baseFill)
            .border(1.2.dp, borderCol, RoundedCornerShape(8.dp))
    ) {
        if (visual.useTextures) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                // Ruled subtle dossier lines
                val lineColor = if (usePaper) NoirInk.copy(alpha = 0.055f) else NoirPaperCream.copy(alpha = 0.03f)
                var y = 36f
                while (y < h - 16f) {
                    drawLine(lineColor, Offset(18f, y), Offset(w - 18f, y), strokeWidth = 1f)
                    y += 32f
                }
                // Folded dog-ear corner top-right
                val earSize = 26f
                val earPath = Path().apply {
                    moveTo(w - earSize, 0f)
                    lineTo(w, earSize)
                    lineTo(w - earSize, earSize)
                    close()
                }
                drawPath(earPath, color = foldFill)
                drawLine(borderCol, Offset(w - earSize, 0f), Offset(w - earSize, earSize), strokeWidth = 1.5f)
                drawLine(borderCol, Offset(w - earSize, earSize), Offset(w, earSize), strokeWidth = 1.5f)
            }
        }

        content()

        if (showPaperClip) {
            NoirPaperClipIcon(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp)
                    .offset(y = (-4).dp)
            )
        }
        if (showConfidentialStamp) {
            Surface(
                color = NoirCrimson.copy(alpha = 0.12f),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.5.dp, NoirCrimson.copy(alpha = 0.85f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 24.dp)
                    .graphicsLayer { rotationZ = 7f }
            ) {
                Text(
                    text = "CONFIDENTIAL",
                    fontFamily = SpecialEliteFontFamily,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                    color = NoirCrimson,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * Suspect Polaroid Photo card pinned onto cork/dark board with subtle tilt & push pin.
 */
@Composable
fun PolaroidSuspectCard(
    suspect: Suspect,
    index: Int,
    eliminated: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val visual = LocalNoirVisualConfig.current
    val tilt = when (index % 4) {
        0 -> -2.2f
        1 -> 1.8f
        2 -> -1.4f
        else -> 2.1f
    }
    val toneColor = when (suspect.portraitTone.lowercase()) {
        "crimson" -> NoirCrimson
        "emerald" -> NoirEmerald
        "slate" -> Color(0xFF6B8FD4)
        else -> NoirAmber
    }
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }
    val avatarChoice = DetectiveAvatar.entries[index % DetectiveAvatar.entries.size]

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationZ = if (visual.allowAnimations) tilt else 0f
                scaleX = if (eliminated) 0.94f else 1f
                scaleY = if (eliminated) 0.94f else 1f
                translationY = if (eliminated) 4f else 0f
                alpha = if (eliminated) 0.68f else 1f
            }
    ) {
        Surface(
            color = if (visual.useTextures || !visual.isDarkNoir) NoirPaperCream else Color(0xFFD9CEB2),
            shape = RoundedCornerShape(4.dp),
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, if (eliminated) NoirCrimson else NoirPaperBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(
                    start = if (compact) 7.dp else 9.dp,
                    end = if (compact) 7.dp else 9.dp,
                    top = if (compact) 14.dp else 16.dp,
                    bottom = if (compact) 8.dp else 11.dp
                )
            ) {
                // Photo print square
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compact) 54.dp else 72.dp)
                        .background(if (eliminated) Color(0xFF1D1E22) else Color(0xFF141822))
                        .border(1.dp, Color(0xFF2E3444))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (!eliminated && visual.useTextures) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(toneColor.copy(alpha = 0.25f), Color.Transparent)
                                ),
                                radius = size.minDimension * 0.65f,
                                center = Offset(size.width / 2f, size.height * 0.48f)
                            )
                        }
                    }
                    Box(modifier = Modifier.size(if (compact) 46.dp else 62.dp)) {
                        DetectiveSilhouettePortrait(
                            avatar = avatarChoice,
                            accentColor = if (eliminated) Color(0xFF7D828C) else toneColor
                        )
                    }
                }
                Spacer(Modifier.height(if (compact) 5.dp else 7.dp))
                Text(
                    text = suspect.name,
                    fontFamily = SpecialEliteFontFamily,
                    fontSize = if (compact) 12.sp else 14.sp,
                    color = NoirInk,
                    textDecoration = if (eliminated) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = suspect.role,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (eliminated) NoirCrimson else Color(0xFF5A4E3E),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compact) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = suspect.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = NoirInk.copy(alpha = 0.85f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Red push pin at top center
        Canvas(
            modifier = Modifier
                .size(14.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-4).dp)
        ) {
            drawCircle(Color.Black.copy(alpha = 0.35f), radius = 6.5f, center = Offset(size.width / 2f + 1f, size.height / 2f + 2f))
            drawCircle(NoirCrimson, radius = 6.5f, center = Offset(size.width / 2f, size.height / 2f))
            drawCircle(Color.White.copy(alpha = 0.55f), radius = 2f, center = Offset(size.width * 0.40f, size.height * 0.36f))
        }

        // Slamming ELIMINATED stamp
        if (eliminated) {
            Box(modifier = Modifier.align(Alignment.Center)) {
                StampSlamBadge(text = "ELIMINATED", color = NoirCrimson, visible = true)
            }
        }
        val _unused = grayscaleFilter
    }
}

/**
 * Vintage Pocket Watch / Stopwatch timer component.
 */
@Composable
fun VintageStopwatchTimer(
    timeLeftSec: Int,
    maxTimeSec: Int = 20,
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    val urgent = timeLeftSec <= 5
    val warning = timeLeftSec in 6..10
    val dialColor = when {
        urgent -> NoirCrimson
        warning -> Color(0xFFE07A22)
        else -> NoirAmber
    }
    val frac = (timeLeftSec.toFloat() / maxTimeSec.toFloat()).coerceIn(0f, 1f)

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(62.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h * 0.55f)
            val radius = w * 0.38f

            // Top crown ring & stem
            drawCircle(
                color = dialColor,
                radius = w * 0.085f,
                center = Offset(w / 2f, h * 0.11f),
                style = Stroke(width = 3f)
            )
            drawRect(
                color = dialColor,
                topLeft = Offset(w * 0.44f, h * 0.14f),
                size = Size(w * 0.12f, h * 0.07f)
            )
            // Watch face
            drawCircle(
                color = NoirNight,
                radius = radius,
                center = center
            )
            drawCircle(
                color = dialColor,
                radius = radius,
                center = center,
                style = Stroke(width = 4.5f)
            )
            // Progress arc
            drawArc(
                color = dialColor.copy(alpha = 0.32f),
                startAngle = -90f,
                sweepAngle = 360f * frac,
                useCenter = true,
                topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 0.85f),
                size = Size(radius * 1.7f, radius * 1.7f)
            )
            // 12 tick marks
            for (i in 0 until 12) {
                val angle = (i * 30.0) * PI / 180.0
                val inner = radius * 0.78f
                val outer = radius * 0.92f
                drawLine(
                    color = NoirPaperCream.copy(alpha = 0.6f),
                    start = Offset(center.x + cos(angle).toFloat() * inner, center.y + sin(angle).toFloat() * inner),
                    end = Offset(center.x + cos(angle).toFloat() * outer, center.y + sin(angle).toFloat() * outer),
                    strokeWidth = 1.6f
                )
            }
            // Sweeping watch hand
            val handAngle = (-90.0 + (1f - frac) * 360.0) * PI / 180.0
            if (visual.allowAnimations) {
                drawLine(
                    color = dialColor,
                    start = center,
                    end = Offset(
                        center.x + cos(handAngle).toFloat() * (radius * 0.68f),
                        center.y + sin(handAngle).toFloat() * (radius * 0.68f)
                    ),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
            }
        }
        Text(
            text = "${timeLeftSec}s",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = NoirPaperCream,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/**
 * Custom Avatar Badge displaying detective silhouette (hat, trench coat, glasses/monocle).
 */
@Composable
fun DetectiveAvatarBadge(
    avatarId: String,
    frameId: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val avatar = DetectiveAvatar.fromId(avatarId)
    val frame = ProfileFrame.fromId(frameId)
    val visual = LocalNoirVisualConfig.current

    val rotation = if (frame.animated && visual.allowHighVfx) {
        val infinite = rememberInfiniteTransition(label = "frame_spin")
        val angle by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "angle"
        )
        angle
    } else 0f

    val borderBrush = when (frame) {
        ProfileFrame.CLASSIC -> Brush.linearGradient(listOf(Color(0xFF4F596E), Color(0xFF283042)))
        ProfileFrame.AMBER_EDGE -> Brush.linearGradient(listOf(NoirAmberBright, NoirAmberDark))
        ProfileFrame.CRIMSON_SEAL -> Brush.linearGradient(listOf(NoirCrimson, Color(0xFF6B1018)))
        ProfileFrame.GOLDEN_SPOTLIGHT -> Brush.sweepGradient(
            listOf(NoirAmberBright, NoirPaperCream, NoirCrimson, NoirAmberBright)
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = rotation }
                .clip(CircleShape)
                .border(width = if (frame == ProfileFrame.CLASSIC) 2.dp else 3.dp, brush = borderBrush, shape = CircleShape)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size - 6.dp)
                .clip(CircleShape)
                .background(NoirSurface)
        ) {
            DetectiveSilhouettePortrait(
                avatar = avatar,
                accentColor = NoirAmber
            )
        }
    }
}

/**
 * Metallic rank shield with distinct Bronze, Silver, Gold, and Platinum alloys per tier.
 */
@Composable
fun RankEmblemBadge(
    rank: DetectiveRank,
    division: String = "I",
    size: Dp = 56.dp,
    spinReveal: Boolean = false
) {
    val visual = LocalNoirVisualConfig.current
    val spin = remember { Animatable(if (spinReveal && visual.allowAnimations) 0f else 1f) }
    LaunchedEffect(spinReveal, rank, visual.allowAnimations) {
        if (spinReveal && visual.allowAnimations) {
            spin.snapTo(0f)
            spin.animateTo(1f, animationSpec = tween(900, easing = FastOutSlowInEasing))
        } else {
            spin.snapTo(1f)
        }
    }

    val (metalHighlight, metalMain, metalShadow) = when (rank) {
        DetectiveRank.ROOKIE, DetectiveRank.CONSTABLE -> Triple(Color(0xFFE0A46C), MedalBronze, Color(0xFF6E3D16))
        DetectiveRank.DETECTIVE -> Triple(Color(0xFFF0F4FA), MedalSilver, Color(0xFF6D7685))
        DetectiveRank.INSPECTOR, DetectiveRank.CHIEF_INSPECTOR -> Triple(NoirAmberBright, MedalGold, NoirAmberDark)
        DetectiveRank.MASTER_SLEUTH, DetectiveRank.LEGEND -> Triple(Color(0xFFFFFFFF), MedalPlatinum, Color(0xFF7D9BB8))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                rotationY = (1f - spin.value) * 360f
                scaleX = 0.6f + 0.4f * spin.value
                scaleY = 0.6f + 0.4f * spin.value
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.06f)
                lineTo(w * 0.88f, h * 0.22f)
                lineTo(w * 0.82f, h * 0.68f)
                lineTo(w * 0.5f, h * 0.94f)
                lineTo(w * 0.18f, h * 0.68f)
                lineTo(w * 0.12f, h * 0.22f)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.linearGradient(listOf(metalHighlight, metalMain, metalShadow))
            )
            drawPath(
                path = shield,
                color = metalHighlight,
                style = Stroke(width = 3.5f)
            )
            // Inner shield ridge
            val inner = Path().apply {
                moveTo(w * 0.5f, h * 0.16f)
                lineTo(w * 0.78f, h * 0.28f)
                lineTo(w * 0.73f, h * 0.64f)
                lineTo(w * 0.5f, h * 0.84f)
                lineTo(w * 0.27f, h * 0.64f)
                lineTo(w * 0.22f, h * 0.28f)
                close()
            }
            drawPath(
                path = inner,
                color = NoirNight.copy(alpha = 0.62f)
            )
        }
        Text(
            text = division,
            fontFamily = SpecialEliteFontFamily,
            color = metalHighlight,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StampSlamBadge(
    text: String,
    color: Color,
    visible: Boolean,
    tiltDegrees: Float = -10f,
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    val scale = remember { Animatable(if (visual.allowImportantEffects) 2.1f else 1f) }
    LaunchedEffect(visible, text, visual.allowImportantEffects) {
        if (visible && visual.allowImportantEffects) {
            scale.snapTo(2.1f)
            scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f))
        } else if (visible) {
            scale.snapTo(1f)
        }
    }
    AnimatedVisibility(visible = visible, enter = fadeIn(tween(90)), exit = fadeOut()) {
        Surface(
            color = color.copy(alpha = 0.15f),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(2.5.dp, color),
            modifier = modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = tiltDegrees
            }
        ) {
            Text(
                text = text,
                fontFamily = SpecialEliteFontFamily,
                color = color,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
fun CrackingDetectiveBadgeRow(
    remaining: Int,
    lastCrackedIndex: Int?,
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        repeat(3) { idx ->
            val intact = idx < remaining
            val justCracked = idx == lastCrackedIndex && !intact
            val crackScale = remember { Animatable(1f) }
            val crackProgress = remember { Animatable(if (intact) 0f else 1f) }
            LaunchedEffect(justCracked, intact, visual.allowImportantEffects) {
                if (intact) {
                    crackProgress.snapTo(0f)
                } else if (justCracked && visual.allowImportantEffects) {
                    crackScale.snapTo(1.25f)
                    crackScale.animateTo(0.90f, spring(dampingRatio = 0.45f))
                    crackProgress.snapTo(0f)
                    crackProgress.animateTo(1f, tween(240))
                } else {
                    crackProgress.snapTo(1f)
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .scale(if (intact) 1f else crackScale.value)
            ) {
                NoirDetectiveBadgeIcon(
                    tint = if (intact) NoirAmber else NoirCrimson.copy(alpha = 0.35f),
                    filled = intact,
                    contentDescription = if (intact) "Detective Badge Intact" else "Detective Badge Cracked",
                    modifier = Modifier.size(26.dp)
                )
                if (!intact) {
                    val p = crackProgress.value
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = NoirCrimson,
                            start = Offset(size.width * 0.25f, size.height * 0.25f),
                            end = Offset(
                                size.width * (0.25f + 0.47f * p),
                                size.height * (0.25f + 0.53f * p)
                            ),
                            strokeWidth = 3f
                        )
                        if (p > 0.4f) {
                            drawLine(
                                color = NoirCrimson,
                                start = Offset(size.width * 0.65f, size.height * 0.32f),
                                end = Offset(size.width * 0.35f, size.height * 0.68f),
                                strokeWidth = 2.5f
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Top bar styled like a stitched leather wallet strip with horizontal Sherlock logo,
 * player profile badge, and custom detective badge / gold coin / faceted diamond pills.
 */
@Composable
fun PersistentEconomyTopBar(
    player: PlayerProfileState,
    nextLifeCountdownSec: Int,
    unlimitedLivesRemainingSec: Int,
    onOpenShop: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    audioMuted: Boolean = false,
    onToggleMute: (() -> Unit)? = null,
    onOpenHelp: (() -> Unit)? = null
) {
    val visual = LocalNoirVisualConfig.current
    val tapFeedback = LocalNoirTapFeedback.current
    val nowMs = System.currentTimeMillis()
    val isUnlimited = player.hasUnlimitedLives(nowMs) || unlimitedLivesRemainingSec > 0
    val lifeTimerLabel = when {
        isUnlimited -> formatMmSs(unlimitedLivesRemainingSec)
        player.lives >= 5 -> "FULL"
        else -> formatMmSs(nextLifeCountdownSec)
    }

    val stitchColor = NoirLeatherStitch.copy(alpha = 0.72f)
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp)
            .background(
                if (visual.useTextures) {
                    Brush.verticalGradient(listOf(NoirLeatherEdge, NoirLeather, Color(0xFF130E0C)))
                } else {
                    Brush.verticalGradient(listOf(NoirLeather, NoirLeather))
                }
            )
            .drawBehind {
                drawLine(
                    color = stitchColor,
                    start = Offset(8f, 4f),
                    end = Offset(size.width - 8f, 4f),
                    strokeWidth = 1.6f,
                    pathEffect = dashEffect
                )
                drawLine(
                    color = stitchColor,
                    start = Offset(8f, size.height - 4f),
                    end = Offset(size.width - 8f, size.height - 4f),
                    strokeWidth = 1.6f,
                    pathEffect = dashEffect
                )
            }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            // Top strip: Horizontal Sherlock Logo + Audio/Help buttons + Player Profile badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                SherlockHorizontalLogo(
                    emblemSize = 30.dp,
                    titleFontSize = 14.sp,
                    showTagline = true
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (onToggleMute != null) {
                        Surface(
                            color = NoirNight.copy(alpha = 0.85f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, if (audioMuted) NoirCrimson else NoirAmber.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    tapFeedback()
                                    onToggleMute()
                                }
                                .testTag("top_bar_mute_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (audioMuted) "Unmute Audio" else "Mute Audio",
                                    tint = if (audioMuted) NoirCrimson else NoirAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (onOpenHelp != null) {
                        Surface(
                            color = NoirNight.copy(alpha = 0.85f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    tapFeedback()
                                    onOpenHelp()
                                }
                                .testTag("top_bar_help_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.HelpOutline,
                                    contentDescription = "Screen Help",
                                    tint = NoirAmberBright,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                tapFeedback()
                                onOpenProfile()
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("top_bar_profile_button")
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = player.codename,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 11.sp,
                                color = NoirPaperCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(74.dp)
                            )
                            Text(
                                text = player.fullRankTitle,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = NoirAmber
                            )
                        }
                        Spacer(Modifier.width(5.dp))
                        DetectiveAvatarBadge(avatarId = player.avatarId, frameId = player.frameId, size = 32.dp)
                    }
                }
            }

            // Economy Chips row: Lives (Detective Badge), Gold Coin, Faceted Diamond + '+' Brass Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                EconomyPill(
                    icon = {
                        if (isUnlimited) {
                            Icon(Icons.Default.AllInclusive, contentDescription = "Unlimited Lives", tint = NoirCrimson, modifier = Modifier.size(16.dp))
                        } else {
                            NoirDetectiveBadgeIcon(tint = NoirCrimson, filled = true, contentDescription = "Lives", modifier = Modifier.size(16.dp))
                        }
                    },
                    value = if (isUnlimited) "∞" else "${player.lives}/5",
                    subLabel = lifeTimerLabel,
                    onClick = {
                        tapFeedback()
                        onOpenShop()
                    },
                    testTag = "top_bar_lives_pill",
                    modifier = Modifier.weight(1f)
                )
                EconomyPill(
                    icon = { NoirCoinIcon(sizeDp = 17.dp) },
                    value = "${player.coins}",
                    subLabel = "Coins",
                    onClick = {
                        tapFeedback()
                        onOpenShop()
                    },
                    testTag = "top_bar_coins_pill",
                    modifier = Modifier.weight(1f)
                )
                EconomyPill(
                    icon = { NoirDiamondIcon(sizeDp = 17.dp) },
                    value = "${player.diamonds}",
                    subLabel = "Gems",
                    onClick = {
                        tapFeedback()
                        onOpenShop()
                    },
                    testTag = "top_bar_diamonds_pill",
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = NoirAmber,
                    contentColor = NoirNight,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, NoirAmberBright),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable {
                            tapFeedback()
                            onOpenShop()
                        }
                        .testTag("top_bar_shop_plus_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Open Pawn Shop",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Permanent Detective Level + XP Progress Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("top_bar_xp_row")
            ) {
                Surface(
                    color = NoirAmber.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "LV.${player.level}",
                        fontFamily = SpecialEliteFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NoirAmberBright,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
                LinearProgressIndicator(
                    progress = { player.levelProgress },
                    color = NoirAmberBright,
                    trackColor = NoirNight.copy(alpha = 0.8f),
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Text(
                    text = "${player.xp % 250}/250 XP",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = NoirPaperCream.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun EconomyPill(
    icon: @Composable () -> Unit,
    value: String,
    subLabel: String?,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NoirNight.copy(alpha = 0.85f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, NoirLeatherStitch.copy(alpha = 0.55f)),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        ) {
            icon()
            Spacer(Modifier.width(4.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NoirPaperCream
                )
                if (subLabel != null) {
                    Text(
                        text = subLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = NoirPaperCream.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

@Composable
fun CollectBurstOverlay(
    event: CollectBurstEvent?,
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    var activeEvent by remember { mutableStateOf<CollectBurstEvent?>(null) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(event?.id, visual.allowImportantEffects) {
        if (event != null && visual.allowImportantEffects) {
            activeEvent = event
            progress.snapTo(0f)
            progress.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
            delay(80L)
            activeEvent = null
        }
    }

    val shown = activeEvent ?: return
    if (!visual.allowParticles) return

    Box(modifier = modifier.fillMaxSize()) {
        val p = progress.value
        repeat(6) { idx ->
            val angle = (idx * 0.65f) - 1.5f
            val startX = 0.5f + sin(angle) * 0.14f
            val startY = 0.55f
            val targetX = when (shown.type) {
                CollectBurstType.LIVES -> 0.25f
                CollectBurstType.COINS -> 0.54f
                CollectBurstType.DIAMONDS -> 0.82f
                CollectBurstType.XP -> 0.35f
            }
            val targetY = if (shown.type == CollectBurstType.XP) 0.13f else 0.08f
            val curX = startX + (targetX - startX) * p
            val curY = startY + (targetY - startY) * p
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .graphicsLayer {
                        translationX = curX * 900f
                        translationY = curY * 1800f
                        scaleX = 1.1f - p * 0.4f
                        scaleY = 1.1f - p * 0.4f
                        alpha = (1f - p * 0.65f).coerceIn(0f, 1f)
                    }
            ) {
                when (shown.type) {
                    CollectBurstType.COINS -> NoirCoinIcon(sizeDp = 24.dp)
                    CollectBurstType.DIAMONDS -> NoirDiamondIcon(sizeDp = 24.dp)
                    CollectBurstType.LIVES -> NoirDetectiveBadgeIcon(tint = NoirCrimson, filled = true, modifier = Modifier.size(24.dp))
                    CollectBurstType.XP -> Icon(Icons.Default.Star, contentDescription = "XP", tint = NoirAmberBright, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

@Composable
fun MagnifierLoadingScreen(
    message: String = "Scanning Fingerprints & Dossier...",
    modifier: Modifier = Modifier
) {
    val tips = LocalNoirStrings.current.loadingTips
    var tipIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(tips) {
        if (tips.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(2600L)
            tipIndex = (tipIndex + 1) % tips.size
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(NoirNight)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            SherlockCaseCrackerLogo(
                emblemSize = 124.dp,
                titleFontSize = 26.sp,
                fadeInSlowly = false
            )
            Spacer(Modifier.height(22.dp))
            FingerprintLoadingSpinner(sizeDp = 76.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                text = message,
                fontFamily = SpecialEliteFontFamily,
                style = MaterialTheme.typography.titleMedium,
                color = NoirAmber
            )
            if (tips.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = NoirSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "Tip: ${tips[tipIndex % tips.size]}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NoirPaperCream,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

fun formatMmSs(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}
