package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RegionMapper
import com.example.model.CLAN_MAX_MEMBERS
import com.example.model.CLAN_WEEKLY_GOAL_CASES
import com.example.network.NetworkStatus
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.DetectiveAvatarBadge
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.NoirPrimaryButton
import com.example.ui.components.OfflineLockedNoticeCard
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.CaseCrackerUiState

@Composable
fun ClansScreen(
    uiState: CaseCrackerUiState,
    onCreateClan: (String, String, String) -> Unit,
    onJoinClan: (String) -> Unit,
    onLeaveClan: () -> Unit,
    onSendMessage: (String) -> Unit,
    onClaimWeeklyGoal: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val p = uiState.player
    val isOffline = uiState.networkStatus == NetworkStatus.OFFLINE
    val myClan = uiState.clans.firstOrNull { it.id == p.clanId }
    var showCreateDialog by remember { mutableStateOf(false) }
    var clanName by remember { mutableStateOf("") }
    var clanTag by remember { mutableStateOf("") }
    var clanDesc by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .testTag("clans_screen")
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("clans_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            CaseTitleStampText(title = "Detective Agencies", color = NoirAmberBright, tiltDegrees = -0.6f)
                            Text("Up to $CLAN_MAX_MEMBERS agents • Chat & Weekly Goals", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (myClan == null && !isOffline) {
                        OutlinedButton(onClick = { showCreateDialog = true }, modifier = Modifier.testTag("open_create_clan_button")) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Create")
                        }
                    }
                }
            }

            if (isOffline) {
                item { OfflineLockedNoticeCard(featureName = "Detective Agencies & Chat") }
            } else if (myClan != null) {
                item {
                    val weeklyCases = myClan.weeklyCasesSolved.toInt()
                    val goalDone = weeklyCases >= CLAN_WEEKLY_GOAL_CASES
                    val goalClaimed = p.clanWeeklyGoalClaimedWeek == myClan.weekKey && myClan.weekKey.isNotBlank()
                    DossierCaseFileCard(showConfidentialStamp = true, showPaperClip = true, accentBorder = NoirAmber, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 26.dp, bottom = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[${myClan.tag}] ${myClan.name}", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleLarge, color = NoirAmberBright)
                                    Text("${myClan.memberCount}/$CLAN_MAX_MEMBERS Members • ${myClan.totalRankPoints} Agency RP", style = MaterialTheme.typography.bodySmall)
                                }
                                TextButton(onClick = onLeaveClan, modifier = Modifier.testTag("leave_clan_button")) {
                                    Text("Leave", color = NoirCrimson)
                                }
                            }
                            if (myClan.description.isNotBlank()) {
                                Text(myClan.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("Weekly Agency Goal: $weeklyCases / $CLAN_WEEKLY_GOAL_CASES Cases", style = MaterialTheme.typography.titleSmall, color = NoirAmber)
                            LinearProgressIndicator(
                                progress = { (weeklyCases.toFloat() / CLAN_WEEKLY_GOAL_CASES.toFloat()).coerceIn(0f, 1f) },
                                color = if (goalDone) NoirEmerald else NoirAmber,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            NoirPrimaryButton(
                                text = when {
                                    goalClaimed -> "Weekly Bonus Collected"
                                    goalDone -> "Collect +120 Coins & +10 Gems"
                                    else -> "Solve ${CLAN_WEEKLY_GOAL_CASES - weeklyCases} more together"
                                },
                                enabled = goalDone && !goalClaimed,
                                testTag = "claim_clan_weekly_goal_button",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = onClaimWeeklyGoal
                            )
                        }
                    }
                }

                // Agency Chat Box
                item {
                    DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = false, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                            Text("AGENCY DISPATCH CHAT", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.labelLarge, color = NoirAmber)
                            if (uiState.clanMessages.isEmpty()) {
                                Text("No dispatches yet. Say hello to your fellow detectives!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                uiState.clanMessages.takeLast(12).forEach { msg ->
                                    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("${msg.senderCodename} (${msg.senderRankTitle})", style = MaterialTheme.typography.labelSmall, color = NoirAmber)
                                            Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it.take(200) },
                                    placeholder = { Text("Send agency dispatch...") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("clan_chat_input")
                                )
                                IconButton(
                                    onClick = {
                                        onSendMessage(chatInput)
                                        chatInput = ""
                                    },
                                    enabled = chatInput.isNotBlank(),
                                    modifier = Modifier.testTag("clan_chat_send_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = NoirAmberBright)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("TOP DETECTIVE AGENCIES", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.labelLarge, color = NoirAmber)
            }

            if (uiState.clans.isEmpty()) {
                item {
                    DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = false, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "No agencies formed yet. Tap Create to found the first Detective Agency!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.clans, key = { it.id }) { clan ->
                    val isMine = clan.id == p.clanId
                    DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = false, accentBorder = if (isMine) NoirEmerald else null, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.padding(14.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("[${clan.tag}] ${clan.name}", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium)
                                Text("${clan.memberCount}/$CLAN_MAX_MEMBERS members • ${clan.totalRankPoints} RP • ${clan.weeklyCasesSolved} weekly cases", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isMine) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Member", tint = NoirEmerald)
                            } else if (myClan == null && clan.memberCount < CLAN_MAX_MEMBERS && !isOffline) {
                                Button(onClick = { onJoinClan(clan.id) }, modifier = Modifier.testTag("join_clan_${clan.id}")) {
                                    Text("Join")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Found Detective Agency", fontFamily = SpecialEliteFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = clanName, onValueChange = { clanName = it.take(28) }, label = { Text("Agency Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("create_clan_name"))
                    OutlinedTextField(value = clanTag, onValueChange = { clanTag = it.uppercase().take(5) }, label = { Text("Tag (2-5 chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("create_clan_tag"))
                    OutlinedTextField(value = clanDesc, onValueChange = { clanDesc = it.take(100) }, label = { Text("Motto / Description") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateClan(clanName, clanTag, clanDesc)
                        showCreateDialog = false
                    },
                    enabled = clanName.trim().length >= 3 && clanTag.trim().length >= 2,
                    modifier = Modifier.testTag("confirm_create_clan_button")
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun FriendsListScreen(
    uiState: CaseCrackerUiState,
    onToggleFriend: (String) -> Unit,
    onChallengeFriend: () -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val p = uiState.player
    val friends = uiState.leaderboard.filter { p.friendIds.contains(it.userId) }
    val suggested = uiState.leaderboard.filter { !p.friendIds.contains(it.userId) && it.userId != uiState.currentUserId }.take(8)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .testTag("friends_list_screen")
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("friends_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    CaseTitleStampText(title = "Bureau Friends (${friends.size})", color = NoirAmberBright, tiltDegrees = -0.6f)
                }
            }

            item {
                DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = true, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Text("YOUR AGENT INVITE CODE", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.labelLarge, color = NoirAmber)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(p.playerCode, fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.headlineSmall, color = NoirAmberBright)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Agent Code", p.playerCode))
                                    onFeedback("Copied Agent Code ${p.playerCode}")
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Copy")
                                }
                                Button(onClick = onChallengeFriend, modifier = Modifier.testTag("friends_challenge_button")) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Duel")
                                }
                            }
                        }
                    }
                }
            }

            if (friends.isEmpty()) {
                item {
                    DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = false, modifier = Modifier.fillMaxWidth()) {
                        Text("No friends added yet. Add active agents below or from the Leaderboard!", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(friends, key = { it.userId }) { f ->
                    DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = false, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(12.dp)) {
                            DetectiveAvatarBadge(avatarId = f.avatarId, frameId = f.frameId, size = 44.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${RegionMapper.flagEmoji(f.countryCode)} ${f.codename}", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium)
                                Text("${f.rankTitle} • ${f.rankPoints} RP", style = MaterialTheme.typography.bodySmall, color = NoirAmber)
                            }
                            TextButton(onClick = { onToggleFriend(f.userId) }) {
                                Text("Remove", color = NoirCrimson)
                            }
                        }
                    }
                }
            }

            if (suggested.isNotEmpty()) {
                item {
                    Text("SUGGESTED DETECTIVES", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.labelLarge, color = NoirAmber)
                }
                items(suggested, key = { "sug_${it.userId}" }) { candidate ->
                    DossierCaseFileCard(showConfidentialStamp = false, showPaperClip = false, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(12.dp)) {
                            DetectiveAvatarBadge(avatarId = candidate.avatarId, frameId = candidate.frameId, size = 40.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${RegionMapper.flagEmoji(candidate.countryCode)} ${candidate.codename}", style = MaterialTheme.typography.titleSmall)
                                Text("${candidate.rankTitle} • ${candidate.rankPoints} RP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = { onToggleFriend(candidate.userId) }, modifier = Modifier.testTag("add_friend_${candidate.userId}")) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    }
                }
            }
        }
    }
}
