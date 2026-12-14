package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AchievementTier
import com.example.model.IncomingChallenge
import com.example.model.PlayerProfileState
import com.example.network.NetworkStatus
import com.example.share.ScoreCardSharer
import com.example.share.ShareAspectRatio
import com.example.share.ShareTargetPlatform
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.viewmodel.AchievementUnlockPopup
import com.example.viewmodel.NoirErrorType
import com.example.viewmodel.ShareCardRequest
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NetworkTopStatusBanner(
    networkStatus: NetworkStatus,
    showBackOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val visible = networkStatus == NetworkStatus.OFFLINE ||
        networkStatus == NetworkStatus.SLOW ||
        showBackOnline

    val (bgColor, label) = when {
        showBackOnline -> NoirEmerald to "Back online"
        networkStatus == NetworkStatus.OFFLINE -> NoirCrimson to "No internet connection"
        networkStatus == NetworkStatus.SLOW -> Color(0xFFD97706) to "Connection is slow..."
        else -> Color.Transparent to ""
    }

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            color = bgColor,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("network_status_banner")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (showBackOnline) Icons.Default.CheckCircle else Icons.Default.WifiOff,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun NoirErrorOverlayScreen(
    errorType: NoirErrorType,
    cooldownSec: Int,
    onRetry: () -> Unit,
    onPlayOffline: () -> Unit,
    onCancel: () -> Unit,
    onPlayAsGuest: () -> Unit
) {
    val visual = LocalNoirVisualConfig.current
    val inf = rememberInfiniteTransition(label = "error_magnifier")
    val orbit by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "orbit"
    )
    val questionBob by inf.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "qbob"
    )

    val title: String
    val subtitle: String
    when (errorType) {
        NoirErrorType.NO_INTERNET -> {
            title = "Oops, detective! No connection."
            subtitle = "You can retry or switch to Offline Mode to play the 10 starter cases and cached daily case."
        }
        NoirErrorType.SLOW_CONNECTION -> {
            title = "Connection is slow..."
            subtitle = "Reaching the precinct evidence room is taking longer than expected."
        }
        NoirErrorType.SERVER_ERROR -> {
            title = "Our evidence room is down. Please try again soon."
            subtitle = "Cloud sync is temporarily unreachable. Your progress remains safe on this device."
        }
        NoirErrorType.LOGIN_FAILED -> {
            title = "Couldn't sign you in. Check your connection and try again."
            subtitle = "Or jump straight in as a Guest detective and link your account later."
        }
    }

    Surface(
        color = Color(0xEC07090F),
        modifier = Modifier
            .fillMaxSize()
            .testTag("noir_error_overlay_${errorType.name.lowercase()}")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, NoirAmber.copy(alpha = 0.7f)),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Friendly Detective Mascot searching with "?"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        NoirDetectiveMascot(
                            mood = if (errorType == NoirErrorType.SERVER_ERROR) MascotMood.WORRIED else MascotMood.SEARCHING,
                            size = 94.dp
                        )
                        if (errorType == NoirErrorType.SLOW_CONNECTION) {
                            Spacer(Modifier.width(12.dp))
                            CircularProgressIndicator(
                                color = NoirAmber,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(4.dp))

                    when (errorType) {
                        NoirErrorType.NO_INTERNET -> {
                            Button(
                                onClick = onRetry,
                                enabled = cooldownSec <= 0,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("error_retry_button")
                            ) {
                                Text(if (cooldownSec > 0) "Retry (${cooldownSec}s)" else "Retry")
                            }
                            OutlinedButton(
                                onClick = onPlayOffline,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("error_play_offline_button")
                            ) {
                                Text("Play Offline")
                            }
                        }
                        NoirErrorType.SLOW_CONNECTION -> {
                            OutlinedButton(
                                onClick = onCancel,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("error_cancel_button")
                            ) {
                                Text("Cancel")
                            }
                        }
                        NoirErrorType.SERVER_ERROR -> {
                            Button(
                                onClick = onRetry,
                                enabled = cooldownSec <= 0,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("error_retry_button")
                            ) {
                                Text(if (cooldownSec > 0) "Retry (${cooldownSec}s)" else "Retry")
                            }
                            TextButton(onClick = onCancel) {
                                Text("Close")
                            }
                        }
                        NoirErrorType.LOGIN_FAILED -> {
                            Button(
                                onClick = onRetry,
                                enabled = cooldownSec <= 0,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("error_retry_button")
                            ) {
                                Text(if (cooldownSec > 0) "Retry (${cooldownSec}s)" else "Retry")
                            }
                            OutlinedButton(
                                onClick = onPlayAsGuest,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("error_play_guest_button")
                            ) {
                                Text("Play as Guest")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementUnlockDialog(
    popup: AchievementUnlockPopup,
    onClaim: () -> Unit,
    onShareCard: () -> Unit,
    onDismiss: () -> Unit
) {
    val visual = LocalNoirVisualConfig.current
    val inf = rememberInfiniteTransition(label = "ach_shine")
    val spin by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing)),
        label = "shine_spin"
    )
    val tierColor = when (popup.tier) {
        AchievementTier.BRONZE -> Color(0xFFCD7F32)
        AchievementTier.SILVER -> Color(0xFFD0D8E8)
        AchievementTier.GOLD -> NoirAmberBright
        AchievementTier.LOCKED -> Color.Gray
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ACHIEVEMENT UNLOCKED!",
                style = MaterialTheme.typography.labelLarge,
                color = tierColor
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { if (!visual.reduceEffects) rotationZ = spin }
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension / 2f
                        for (i in 0 until 12) {
                            val angle = (i * 30.0) * Math.PI / 180.0
                            drawLine(
                                color = tierColor.copy(alpha = 0.45f),
                                start = center,
                                end = Offset(
                                    center.x + cos(angle).toFloat() * r,
                                    center.y + sin(angle).toFloat() * r
                                ),
                                strokeWidth = 4f
                            )
                        }
                    }
                    Surface(
                        color = tierColor.copy(alpha = 0.22f),
                        shape = CircleShape,
                        border = BorderStroke(2.5.dp, tierColor),
                        modifier = Modifier.size(66.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = popup.tier.label,
                                tint = tierColor,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${popup.definition.title} (${popup.tier.label})",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = popup.definition.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = NoirEmerald.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NoirEmerald)
                ) {
                    val rewardText = if (popup.rewardDiamonds > 0) {
                        "Reward: +${popup.rewardDiamonds} Diamonds"
                    } else {
                        "Reward: +${popup.rewardCoins} Coins"
                    }
                    Text(
                        text = rewardText,
                        style = MaterialTheme.typography.titleMedium,
                        color = NoirEmerald,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onClaim,
                modifier = Modifier.testTag("popup_claim_achievement_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Claim")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onShareCard,
                modifier = Modifier.testTag("popup_share_achievement_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Share")
            }
        }
    )
}

@Composable
fun IncomingChallengeDialog(
    challenge: IncomingChallenge,
    caseTitle: String,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    val timeStr = ScoreCardSharer.formatTimeMmSs(challenge.challengerTimeSec)
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Gavel, contentDescription = null, tint = NoirAmber) },
        title = { Text("Detective Challenge!", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${challenge.challengerName} solved this in $timeStr. Can you beat it?",
                    style = MaterialTheme.typography.titleMedium,
                    color = NoirAmberBright
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("Case: $caseTitle", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Target Score: ${challenge.challengerScore} pts • Badges Left: ${challenge.challengerBadgesLeft}/3",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Win to earn +50 Bonus Coins in Head-to-Head!",
                            style = MaterialTheme.typography.labelMedium,
                            color = NoirEmerald
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                modifier = Modifier.testTag("accept_challenge_button")
            ) {
                Text("Accept Challenge")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Maybe Later") }
        }
    )
}

@Composable
fun ShareCardSheetDialog(
    request: ShareCardRequest,
    player: PlayerProfileState,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var ratio by remember { mutableStateOf(ShareAspectRatio.PORTRAIT_9_16) }

    val previewBitmap = remember(request, player.codename, player.rankPoints, ratio) {
        ScoreCardSharer.renderShareCardBitmap(context, request, player, ratio)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.5.dp, NoirAmber.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .padding(vertical = 16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Share Noir Card", style = MaterialTheme.typography.headlineMedium, color = NoirAmber)
                    TextButton(onClick = onDismiss) { Text("Close") }
                }

                // 9:16 vs 1:1 Selector
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShareAspectRatio.entries.forEach { option ->
                        FilterChip(
                            selected = ratio == option,
                            onClick = { ratio = option },
                            label = { Text(option.label) },
                            modifier = Modifier.testTag("share_ratio_${option.name.lowercase()}")
                        )
                    }
                }

                // Live Preview
                val aspect = if (ratio == ShareAspectRatio.PORTRAIT_9_16) 9f / 16f else 1f
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Share Card Preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .widthIn(max = if (ratio == ShareAspectRatio.PORTRAIT_9_16) 240.dp else 300.dp)
                            .fillMaxWidth()
                            .aspectRatio(aspect)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                Text("Share Directly To", style = MaterialTheme.typography.labelLarge, color = NoirAmber)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PlatformShareChip("WhatsApp", Color(0xFF25D366), Modifier.weight(1f)) {
                        ScoreCardSharer.shareCardToPlatform(context, request, player, ratio, ShareTargetPlatform.WHATSAPP)
                    }
                    PlatformShareChip("Instagram", Color(0xFFE1306C), Modifier.weight(1f)) {
                        ScoreCardSharer.shareCardToPlatform(context, request, player, ratio, ShareTargetPlatform.INSTAGRAM)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PlatformShareChip("TikTok", Color(0xFF111827), Modifier.weight(1f)) {
                        ScoreCardSharer.shareCardToPlatform(context, request, player, ratio, ShareTargetPlatform.TIKTOK)
                    }
                    PlatformShareChip("Facebook", Color(0xFF1877F2), Modifier.weight(1f)) {
                        ScoreCardSharer.shareCardToPlatform(context, request, player, ratio, ShareTargetPlatform.FACEBOOK)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            ScoreCardSharer.copyToClipboard(
                                context,
                                "Case Cracker Share",
                                ScoreCardSharer.buildShareText(request, player)
                            )
                            onFeedback("Share message & link copied!")
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("share_copy_link_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Link")
                    }
                    Button(
                        onClick = {
                            ScoreCardSharer.shareCardToPlatform(context, request, player, ratio, ShareTargetPlatform.MORE)
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("share_more_apps_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("More Apps")
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformShareChip(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(48.dp).testTag("share_platform_${label.lowercase()}")
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun OfflineLockedNoticeCard(
    featureName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NoirCrimson.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, NoirCrimson.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            NoirDetectiveMascot(mood = MascotMood.SEARCHING, size = 46.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = "$featureName requires an active bureau connection. Reconnect to unlock this online feature.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
