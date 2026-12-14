package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.data.GraphicsQuality
import com.example.data.ResolvedGraphicsTier
import com.example.model.AppLanguage
import com.example.model.CasePack
import com.example.model.ClueQuestion
import com.example.model.DetectiveAvatar
import com.example.model.DetectiveRank
import com.example.model.NoirBackdropTheme
import com.example.model.ProfileFrame
import com.example.model.Suspect
import com.example.network.NetworkStatus
import com.example.ui.components.CaseTitleStampText
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.LocalNoirTapFeedback
import com.example.ui.components.NoirCoinIcon
import com.example.ui.components.NoirDetectiveBadgeIcon
import com.example.ui.components.NoirDiamondIcon
import com.example.ui.components.NoirKeyIcon
import com.example.ui.components.NoirPrimaryButton
import com.example.ui.components.OfflineLockedNoticeCard
import com.example.ui.components.PawnShopCounterBackdrop
import com.example.ui.components.StampSlamBadge
import com.example.ui.components.formatMmSs
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirNight
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CaseCrackerUiState
import com.example.viewmodel.CaseCrackerViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun DailyRewardsScreen(
    uiState: CaseCrackerUiState,
    onClaimCheckIn: () -> Unit,
    onSpinLuckyMagnifier: () -> Int,
    onWatchAdCoins: () -> Unit,
    onClaimAchievement: (String, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val player = uiState.player
    val todayIso = LocalDate.now().toString()
    val claimedToday = player.lastCheckInDate == todayIso
    val spunToday = player.lastLuckySpinDate == todayIso
    val adsUsed = if (player.adRewardsDate == todayIso) player.adRewardsToday else 0

    val scope = rememberCoroutineScope()
    val wheelRotation = remember { Animatable(0f) }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("daily_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Daily Rewards & Spin", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.headlineMedium)
            }

            // 7-Day Login Calendar
            DossierCaseFileCard(
                showConfidentialStamp = false,
                showPaperClip = true,
                accentBorder = NoirAmber.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 16.dp)) {
                    Text("7-Day Detective Calendar", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleLarge, color = NoirAmber)
                    val rewards = listOf(
                        "40🪙", "60🪙", "90🪙+2💎", "120🪙", "150🪙+3💎", "200🪙", "250🪙+15💎+30m ∞"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(7) { idx ->
                            val dayNum = idx + 1
                            val done = dayNum <= player.dailyCheckInDay
                            val nextUp = dayNum == (player.dailyCheckInDay % 7) + 1 && !claimedToday
                            Surface(
                                color = when {
                                    done -> NoirEmerald.copy(alpha = 0.18f)
                                    nextUp -> NoirAmber.copy(alpha = 0.22f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (nextUp) NoirAmber else MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text("Day $dayNum", style = MaterialTheme.typography.labelLarge)
                                    Spacer(Modifier.height(4.dp))
                                    Text(rewards[idx], style = MaterialTheme.typography.labelSmall, color = NoirAmberBright)
                                }
                            }
                        }
                    }
                    NoirPrimaryButton(
                        text = if (claimedToday) "Today's Reward Collected ✓" else "Collect Day ${(player.dailyCheckInDay % 7) + 1} Reward",
                        enabled = !claimedToday,
                        testTag = "claim_daily_checkin_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onClaimCheckIn
                    )
                }
            }

            // Lucky Magnifier Daily Spin
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text("Lucky Magnifier Spin", style = MaterialTheme.typography.titleLarge, color = NoirAmber)
                    Text("Win Coins, Free Hints, Lives, or Diamonds once every day.", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape,
                        border = BorderStroke(2.5.dp, NoirAmber),
                        modifier = Modifier
                            .size(96.dp)
                            .graphicsLayer { rotationZ = wheelRotation.value }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Search, contentDescription = "Lucky Magnifier", tint = NoirAmber, modifier = Modifier.size(48.dp))
                        }
                    }
                    if (uiState.spinResultLabel != null) {
                        Text("Last Spin: ${uiState.spinResultLabel}", style = MaterialTheme.typography.titleMedium, color = NoirEmerald)
                    }
                    Button(
                        onClick = {
                            val slot = onSpinLuckyMagnifier()
                            if (slot >= 0) {
                                scope.launch {
                                    wheelRotation.animateTo(
                                        wheelRotation.value + 720f + slot * 60f,
                                        tween(1300, easing = FastOutSlowInEasing)
                                    )
                                }
                            }
                        },
                        enabled = !spunToday,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("spin_lucky_magnifier_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (spunToday) "Come Back Tomorrow" else "Spin Lucky Magnifier")
                    }
                }
            }

            // Watch Ad for Coins (5/day cap)
            val isOffline = uiState.networkStatus == NetworkStatus.OFFLINE
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Free Coins Video ($adsUsed/5 today)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (isOffline) "Internet connection required to stream rewarded video" else "Watch a brief demo spot for +35 Coins",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onWatchAdCoins,
                        enabled = adsUsed < 5 && !uiState.isWatchingAd && !isOffline,
                        modifier = Modifier.testTag("watch_ad_coins_button")
                    ) {
                        Icon(
                            if (isOffline) Icons.Default.Lock else Icons.Default.OndemandVideo,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isOffline) "Offline" else "+35🪙")
                    }
                }
            }

            // Achievement Diamond Milestones
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Detective Milestones", style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    AchievementRow(
                        title = "First Closed File",
                        subtitle = "Solve 1 mystery case (+10💎)",
                        unlocked = player.totalSolved >= 1,
                        claimed = player.claimedAchievements.contains("ach_first_solve"),
                        onClaim = { onClaimAchievement("ach_first_solve", 10) }
                    )
                    AchievementRow(
                        title = "Seasoned Sleuth",
                        subtitle = "Solve 5 mystery cases (+20💎)",
                        unlocked = player.totalSolved >= 5,
                        claimed = player.claimedAchievements.contains("ach_five_solved"),
                        onClaim = { onClaimAchievement("ach_five_solved", 20) }
                    )
                    AchievementRow(
                        title = "3-Day Precinct Streak",
                        subtitle = "Maintain a 3-day daily streak (+15💎)",
                        unlocked = player.bestStreak >= 3,
                        claimed = player.claimedAchievements.contains("ach_streak_3"),
                        onClaim = { onClaimAchievement("ach_streak_3", 15) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementRow(
    title: String,
    subtitle: String,
    unlocked: Boolean,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(
            onClick = onClaim,
            enabled = unlocked && !claimed
        ) {
            Text(
                when {
                    claimed -> "Claimed"
                    unlocked -> "Claim"
                    else -> "Locked"
                }
            )
        }
    }
}

@Composable
fun ShopScreen(
    uiState: CaseCrackerUiState,
    onClaimStarterPack: () -> Unit,
    onUnlockAllPacks: () -> Unit,
    onUnlockPack: (CasePack) -> Unit,
    onConvertDiamonds: (Int) -> Unit,
    onClaimPlaceholderDiamonds: (Int, String) -> Unit,
    onRefillLives: () -> Unit,
    onSelectOrBuyAvatar: (DetectiveAvatar) -> Unit,
    onSelectOrBuyFrame: (ProfileFrame) -> Unit,
    onSelectOrBuyBackdrop: (NoirBackdropTheme) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember(uiState.shopInitialTab) { mutableIntStateOf(uiState.shopInitialTab) }
    val tabs = listOf("Coins", "Diamonds", "Lives", "Packs")
    val player = uiState.player
    val visual = LocalNoirVisualConfig.current

    Box(modifier = Modifier.fillMaxSize()) {
        PawnShopCounterBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NoirPaperCream)
                    }
                    Column {
                        Text(
                            text = "PAWN SHOP COUNTER",
                            fontFamily = SpecialEliteFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = NoirAmber
                        )
                        CaseTitleStampText(
                            title = "Bureau Supply Vault",
                            color = NoirPaperCream,
                            tiltDegrees = -0.8f
                        )
                    }
                }
                NoirKeyIcon(tint = NoirAmber, modifier = Modifier.size(26.dp))
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xCC14100E)
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, fontFamily = SpecialEliteFontFamily) },
                        modifier = Modifier.testTag("shop_tab_${label.lowercase()}")
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (uiState.networkStatus == NetworkStatus.OFFLINE) {
                    OfflineLockedNoticeCard(featureName = "Shop purchases")
                }

                // One-Time Starter Pack Offer in Brass Showcase
                if (!player.starterPackClaimed && uiState.starterPackRemainingSec > 0) {
                    val hrs = uiState.starterPackRemainingSec / 3600
                    val mins = (uiState.starterPackRemainingSec % 3600) / 60
                    val secs = uiState.starterPackRemainingSec % 60
                    DossierCaseFileCard(
                        agedPaperLight = false,
                        showConfidentialStamp = false,
                        showPaperClip = false,
                        accentBorder = NoirAmber,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("STARTER PACK (ONE-TIME)", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.labelLarge, color = NoirAmberBright)
                                Text(
                                    text = "${hrs}h ${mins}m ${secs}s left",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NoirCrimson
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("+400 Coins, +35 Diamonds & +3 Free Hints", style = MaterialTheme.typography.titleMedium, color = NoirPaperCream)
                            Spacer(Modifier.height(10.dp))
                            NoirPrimaryButton(
                                text = "Activate Starter Pack ($1.99 Demo)",
                                testTag = "claim_starter_pack_button",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = onClaimStarterPack
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> { // Coins tab (Convert diamonds + Cosmetics + Backdrops)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF141210)),
                            border = BorderStroke(1.2.dp, NoirAmber.copy(alpha = 0.65f))
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    NoirDiamondIcon(sizeDp = 18.dp)
                                    Text("Convert Gems to Coins (1 = 20 Coins)", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                                    NoirCoinIcon(sizeDp = 18.dp)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onConvertDiamonds(5) }, modifier = Modifier.weight(1f).testTag("convert_5_diamonds")) {
                                        Text("5 Gems -> 100 Coins")
                                    }
                                    OutlinedButton(onClick = { onConvertDiamonds(25) }, modifier = Modifier.weight(1f).testTag("convert_25_diamonds")) {
                                        Text("25 Gems -> 500 Coins")
                                    }
                                }
                            }
                        }

                        Text("Noir Backdrops (300+ Coins)", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                        NoirBackdropTheme.entries.forEach { theme ->
                            val owned = theme.unlockedByDefault || player.unlockedCosmeticIds.contains(theme.id)
                            val equipped = player.backdropId == theme.id
                            PawnShopDisplayCaseCard(
                                title = theme.title,
                                subtitle = if (equipped) "Currently Active" else if (owned) "Owned" else "${theme.coinPrice} Coins",
                                buttonLabel = if (equipped) "Active" else if (owned) "Equip" else "${theme.coinPrice}",
                                currencyKind = if (!equipped && !owned) 1 else 0,
                                useGlass = visual.useTextures,
                                enabled = !equipped,
                                onClick = { onSelectOrBuyBackdrop(theme) }
                            )
                        }

                        Text("Avatars & Profile Frames (200+ Coins)", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                        DetectiveAvatar.entries.filter { it.coinPrice > 0 }.forEach { av ->
                            val owned = player.unlockedCosmeticIds.contains(av.id)
                            val equipped = player.avatarId == av.id
                            PawnShopDisplayCaseCard(
                                title = av.title,
                                subtitle = if (equipped) "Equipped" else if (owned) "Owned" else "${av.coinPrice} Coins",
                                buttonLabel = if (equipped) "Equipped" else if (owned) "Equip" else "${av.coinPrice}",
                                currencyKind = if (!equipped && !owned) 1 else 0,
                                useGlass = visual.useTextures,
                                enabled = !equipped,
                                onClick = { onSelectOrBuyAvatar(av) }
                            )
                        }
                        ProfileFrame.entries.filter { it.coinPrice > 0 }.forEach { fr ->
                            val owned = player.unlockedCosmeticIds.contains(fr.id)
                            val equipped = player.frameId == fr.id
                            PawnShopDisplayCaseCard(
                                title = fr.title,
                                subtitle = if (equipped) "Equipped" else if (owned) "Owned" else "${fr.coinPrice} Coins",
                                buttonLabel = if (equipped) "Equipped" else if (owned) "Equip" else "${fr.coinPrice}",
                                currencyKind = if (!equipped && !owned) 1 else 0,
                                useGlass = visual.useTextures,
                                enabled = !equipped,
                                onClick = { onSelectOrBuyFrame(fr) }
                            )
                        }
                    }

                    1 -> { // Diamonds tab (Placeholder IAP + Exclusive Diamond Cosmetics)
                        Text("Diamond Vault (Demo Store Placeholders)", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                        PawnShopDisplayCaseCard(
                            title = "Pouch of Diamonds (60)",
                            subtitle = "$1.99 Placeholder",
                            buttonLabel = "+60",
                            currencyKind = 2,
                            useGlass = visual.useTextures,
                            onClick = { onClaimPlaceholderDiamonds(60, "Pouch of Diamonds") }
                        )
                        PawnShopDisplayCaseCard(
                            title = "Briefcase of Diamonds (200)",
                            subtitle = "$4.99 Placeholder",
                            buttonLabel = "+200",
                            currencyKind = 2,
                            useGlass = visual.useTextures,
                            onClick = { onClaimPlaceholderDiamonds(200, "Briefcase of Diamonds") }
                        )
                        Text("Exclusive Diamond Outfits & Animated Frames", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                        DetectiveAvatar.entries.filter { it.diamondPrice > 0 }.forEach { av ->
                            val owned = player.unlockedCosmeticIds.contains(av.id)
                            val equipped = player.avatarId == av.id
                            PawnShopDisplayCaseCard(
                                title = av.title,
                                subtitle = if (equipped) "Equipped" else if (owned) "Owned" else "${av.diamondPrice} Diamonds",
                                buttonLabel = if (equipped) "Equipped" else if (owned) "Equip" else "${av.diamondPrice}",
                                currencyKind = if (!equipped && !owned) 2 else 0,
                                useGlass = visual.useTextures,
                                enabled = !equipped,
                                onClick = { onSelectOrBuyAvatar(av) }
                            )
                        }
                        ProfileFrame.entries.filter { it.diamondPrice > 0 }.forEach { fr ->
                            val owned = player.unlockedCosmeticIds.contains(fr.id)
                            val equipped = player.frameId == fr.id
                            PawnShopDisplayCaseCard(
                                title = "${fr.title} (Animated)",
                                subtitle = if (equipped) "Equipped" else if (owned) "Owned" else "${fr.diamondPrice} Diamonds",
                                buttonLabel = if (equipped) "Equipped" else if (owned) "Equip" else "${fr.diamondPrice}",
                                currencyKind = if (!equipped && !owned) 2 else 0,
                                useGlass = visual.useTextures,
                                enabled = !equipped,
                                onClick = { onSelectOrBuyFrame(fr) }
                            )
                        }
                    }

                    2 -> { // Lives tab
                        PawnShopDisplayCaseCard(
                            title = "Full Detective Badge Refill (5/5 Lives)",
                            subtitle = "Refills 1 life automatically every 20 minutes",
                            buttonLabel = "${CaseCrackerViewModel.REFILL_LIVES_DIAMOND_COST}",
                            currencyKind = 2,
                            useGlass = visual.useTextures,
                            enabled = player.lives < 5,
                            onClick = onRefillLives
                        )
                    }

                    else -> { // Packs tab
                        PawnShopDisplayCaseCard(
                            title = "All Case Packs + Ad-Free Pass",
                            subtitle = if (player.packsUnlocked) "Active on your account" else "Unlocks every pack & removes banner ads",
                            buttonLabel = if (player.packsUnlocked) "Active ✓" else "Unlock All",
                            currencyKind = 0,
                            useGlass = visual.useTextures,
                            enabled = !player.packsUnlocked,
                            onClick = onUnlockAllPacks
                        )
                        CasePack.entries.filter { it.premiumOnly }.forEach { pack ->
                            val owned = player.isPackAccessible(pack)
                            PawnShopDisplayCaseCard(
                                title = pack.title,
                                subtitle = pack.subtitle,
                                buttonLabel = if (owned) "Unlocked ✓" else "${pack.diamondCost}",
                                currencyKind = if (!owned) 2 else 0,
                                useGlass = visual.useTextures,
                                enabled = !owned,
                                onClick = { onUnlockPack(pack) }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PawnShopDisplayCaseCard(
    title: String,
    subtitle: String,
    buttonLabel: String,
    currencyKind: Int, // 0 = none, 1 = coin, 2 = diamond
    useGlass: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF141110))
            .border(1.5.dp, NoirAmber.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
    ) {
        if (useGlass) {
            Canvas(modifier = Modifier.matchParentSize()) {
                // Subtle diagonal glass case reflection sheen
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(size.width * 0.06f, size.height),
                    end = Offset(size.width * 0.24f, 0f),
                    strokeWidth = 24f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.04f),
                    start = Offset(size.width * 0.14f, size.height),
                    end = Offset(size.width * 0.32f, 0f),
                    strokeWidth = 10f
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = title,
                    fontFamily = SpecialEliteFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = NoirPaperCream
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB5ABA0)
                )
            }
            val tapFeedback = LocalNoirTapFeedback.current
            Button(
                onClick = {
                    tapFeedback()
                    onClick()
                },
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(containerColor = NoirAmber, contentColor = NoirNight),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(buttonLabel, fontWeight = FontWeight.Bold)
                if (currencyKind == 1) {
                    Spacer(Modifier.width(5.dp))
                    NoirCoinIcon(sizeDp = 16.dp)
                } else if (currencyKind == 2) {
                    Spacer(Modifier.width(5.dp))
                    NoirDiamondIcon(sizeDp = 16.dp)
                }
            }
        }
    }
}

@Composable
fun OutOfLivesDialog(
    nextLifeCountdownSec: Int,
    diamonds: Int,
    adsUsedToday: Int,
    isWatchingAd: Boolean,
    onWatchAdLife: () -> Unit,
    onRefillWithDiamonds: () -> Unit,
    onAskFriendAssist: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = NoirCrimson) },
        title = { Text("Out of Detective Lives!") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Next free life refills in ${formatMmSs(nextLifeCountdownSec)}. Choose how to jump back into the investigation:")
                Button(
                    onClick = onWatchAdLife,
                    enabled = adsUsedToday < 5 && !isWatchingAd,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("out_of_lives_watch_ad")
                ) {
                    if (isWatchingAd) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp), color = Color.Black)
                    } else {
                        Icon(Icons.Default.OndemandVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Watch Ad for +1 Life ($adsUsedToday/5)")
                    }
                }
                Button(
                    onClick = onRefillWithDiamonds,
                    enabled = diamonds >= CaseCrackerViewModel.REFILL_LIVES_DIAMOND_COST,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CC9F0), contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("out_of_lives_spend_diamonds")
                ) {
                    Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Refill All Lives (20💎)")
                }
                OutlinedButton(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Need backup in Case Cracker! Join me to crack today's noir mystery.")
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Ask a Friend"))
                        onAskFriendAssist()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("out_of_lives_ask_friend")
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ask a Friend (+1 Backup Life)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Wait for Timer") }
        }
    )
}

@Composable
fun SettingsScreen(
    uiState: CaseCrackerUiState,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onLinkGoogle: () -> Unit,
    onShowFacebookSetup: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenAdmin: () -> Unit,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit = { lang -> onUpdateSettings { cur -> cur.copy(languageCode = lang.code) } },
    onReplayTutorial: () -> Unit = {},
    onOpenHowToPlay: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val s = uiState.settings
    val visual = LocalNoirVisualConfig.current
    val selectedQuality = GraphicsQuality.fromId(s.graphicsQuality)
    val tapFeedback = LocalNoirTapFeedback.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Settings", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.headlineMedium)
            }

            // Graphics Quality Selector with Auto option, descriptions, and Live Effect Preview
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.2.dp, NoirAmber.copy(alpha = 0.65f))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Graphics Quality", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                        Text(
                            text = "Active: ${visual.tier.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NoirEmerald
                        )
                    }

                    // Live Preview Strip
                    Surface(
                        color = if (visual.useTextures) NoirNight else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, NoirAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Live Preview (${visual.tier.label})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NoirAmberBright
                                )
                                Text(
                                    text = if (visual.useTextures) {
                                        "Textures, film grain, rain (${visual.homeRainCount}) & confetti (${visual.confettiCount}) ON"
                                    } else {
                                        "Flat solid colors (no heavy textures or particles)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StampSlamBadge(
                                text = visual.tier.label.uppercase(),
                                color = if (visual.useTextures) NoirAmber else NoirEmerald,
                                visible = true,
                                tiltDegrees = -4f
                            )
                        }
                    }

                    GraphicsQuality.entries.forEach { quality ->
                        val isSelected = selectedQuality == quality
                        Surface(
                            color = if (isSelected) NoirAmber.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isSelected) NoirAmber else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateSettings { cur -> cur.copy(graphicsQuality = quality.id) }
                                }
                                .testTag("graphics_quality_${quality.id.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = quality.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) NoirAmberBright else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = quality.shortDescription,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = NoirAmber)
                                }
                            }
                        }
                    }
                }
            }

            // Audio & Music Mixer Card
            DossierCaseFileCard(
                showConfidentialStamp = false,
                showPaperClip = false,
                accentBorder = NoirAmber.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Music & Sound Studio", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (s.audioMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = if (s.audioMuted) NoirCrimson else NoirAmber
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Mute All Game Audio", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = s.audioMuted,
                            onCheckedChange = {
                                tapFeedback()
                                onUpdateSettings { cur -> cur.copy(audioMuted = it) }
                            },
                            modifier = Modifier.testTag("setting_audio_mute_switch")
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Music Volume", style = MaterialTheme.typography.labelLarge)
                        }
                        Text("${(s.musicVolume * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = NoirAmberBright)
                    }
                    Slider(
                        value = s.musicVolume,
                        onValueChange = { onUpdateSettings { cur -> cur.copy(musicVolume = it) } },
                        enabled = !s.audioMuted,
                        colors = SliderDefaults.colors(thumbColor = NoirAmberBright, activeTrackColor = NoirAmber),
                        modifier = Modifier.testTag("setting_music_volume_slider")
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = NoirAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SFX Volume", style = MaterialTheme.typography.labelLarge)
                        }
                        Text("${(s.sfxVolume * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = NoirAmberBright)
                    }
                    Slider(
                        value = s.sfxVolume,
                        onValueChange = { onUpdateSettings { cur -> cur.copy(sfxVolume = it) } },
                        enabled = !s.audioMuted,
                        colors = SliderDefaults.colors(thumbColor = NoirAmberBright, activeTrackColor = NoirAmber),
                        modifier = Modifier.testTag("setting_sfx_volume_slider")
                    )
                }
            }

            SettingToggleRow("Sound Effects", "Clicks, red stamps & victory cues", Icons.Default.VolumeUp, s.soundEnabled, "setting_sound_switch") {
                onUpdateSettings { cur -> cur.copy(soundEnabled = it) }
            }
            SettingToggleRow("Ambient Rain & City Hum", "Procedural noir night atmosphere", Icons.Default.WaterDrop, s.ambientRainEnabled, "setting_rain_switch") {
                onUpdateSettings { cur -> cur.copy(ambientRainEnabled = it) }
            }
            SettingToggleRow("Thunder Sound Cues", "Distant storm rumble in High Quality mode", Icons.Default.VolumeUp, s.thunderEnabled, "setting_thunder_switch") {
                onUpdateSettings { cur -> cur.copy(thunderEnabled = it) }
            }
            SettingToggleRow("Noir Dark Mode", "Toggle between Dark Noir & Daylight Dossier", Icons.Default.DarkMode, s.darkNoirMode, "setting_dark_mode_switch") {
                onUpdateSettings { cur -> cur.copy(darkNoirMode = it) }
            }
            SettingToggleRow("Reduce Effects (Performance)", "Disable heavy rain, fog & confetti for low-end phones", Icons.Default.Speed, s.reduceEffects, "setting_reduce_effects_switch") {
                onUpdateSettings { cur -> cur.copy(reduceEffects = it) }
            }
            SettingToggleRow("Data saver", "Turn off animated backgrounds & heavy motion on slow networks", Icons.Default.DataSaverOn, s.dataSaverMode, "setting_data_saver_switch") {
                onUpdateSettings { cur -> cur.copy(dataSaverMode = it) }
            }

            // Notifications & Language Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = NoirAmber)
                        Spacer(Modifier.width(8.dp))
                        Text("Agency Language", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppLanguage.entries, key = { it.code }) { lang ->
                            FilterChip(
                                selected = s.languageCode == lang.code,
                                onClick = {
                                    tapFeedback()
                                    onSelectLanguage(lang)
                                },
                                label = { Text(lang.displayName) },
                                modifier = Modifier.testTag("setting_lang_${lang.code}")
                            )
                        }
                    }
                }
            }

            SettingToggleRow("Daily Case Alerts", "Remind me when a new Daily File drops", Icons.Default.Notifications, s.notifyDailyCase, "setting_notify_daily_switch") {
                onUpdateSettings { cur -> cur.copy(notifyDailyCase = it) }
            }
            SettingToggleRow("Lives Refilled Alerts", "Notify when all 5 Detective Badges recover", Icons.Default.Favorite, s.notifyLivesFull, "setting_notify_lives_switch") {
                onUpdateSettings { cur -> cur.copy(notifyLivesFull = it) }
            }
            SettingToggleRow("Streak Saver Alerts", "Warn before midnight to guard your streak", Icons.Default.Notifications, s.notifyStreakEnding, "setting_notify_streak_switch") {
                onUpdateSettings { cur -> cur.copy(notifyStreakEnding = it) }
            }

            // Field Manual & Replay Tutorial
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        tapFeedback()
                        onOpenHowToPlay()
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_how_to_play_button")
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("How to Play")
                }
                OutlinedButton(
                    onClick = {
                        tapFeedback()
                        onReplayTutorial()
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_replay_tutorial_button")
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tutorial")
                }
            }

            // Account Linking
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Account Linking", fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = NoirAmber)
                    Button(
                        onClick = {
                            tapFeedback()
                            onLinkGoogle()
                        },
                        enabled = !uiState.isAuthenticatedWithGoogle,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_link_google_button")
                    ) {
                        Text(if (uiState.isAuthenticatedWithGoogle) "Google Linked ✓" else "Link Google Account")
                    }
                    OutlinedButton(
                        onClick = {
                            tapFeedback()
                            onShowFacebookSetup()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_link_facebook_button")
                    ) {
                        Text("Link Facebook")
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    tapFeedback()
                    onOpenPrivacyPolicy()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_privacy_button")
            ) {
                Icon(Icons.Default.Policy, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Privacy Policy")
            }

            TextButton(
                onClick = {
                    tapFeedback()
                    onOpenAdmin()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally).testTag("settings_admin_portal_button")
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Case Authoring (/admin)")
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = NoirAmber)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
        }
    }
}

@Composable
fun AdminScreen(
    uiState: CaseCrackerUiState,
    onSaveCase: (
        title: String,
        pack: CasePack,
        story: String,
        suspects: List<Suspect>,
        questions: List<ClueQuestion>,
        culpritIndex: Int,
        difficulty: DetectiveRank,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var title by remember { mutableStateOf("") }
    var story by remember { mutableStateOf("") }
    var pack by remember { mutableStateOf(CasePack.CRIME_SCENE) }
    var culpritIndex by remember { mutableIntStateOf(0) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    val suspectNames = remember { mutableStateListOf("Victor Hale", "Mira Vance", "Leo Marsh", "Nora Finch") }
    val suspectRoles = remember { mutableStateListOf("Accountant", "Singer", "Bartender", "Reporter") }
    val questionPrompts = remember {
        mutableStateListOf(
            "What chemical symbol represents Gold?",
            "Which planet is known as the Red Planet?",
            "How many minutes are in two hours?",
            "Which ocean lies west of California?",
            "What instrument measures atmospheric pressure?"
        )
    }
    val questionAnswers = remember { mutableStateListOf("Au", "Mars", "120", "Pacific", "Barometer") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("/admin", style = MaterialTheme.typography.labelLarge, color = NoirAmber)
                    Text("Add Mystery Case", style = MaterialTheme.typography.headlineMedium)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text("Case Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_case_title_input")
            )
            OutlinedTextField(
                value = story,
                onValueChange = { story = it.take(800) },
                label = { Text("Mystery Story (3-4 sentences)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("admin_case_story_input")
            )

            Text("Case Pack", style = MaterialTheme.typography.labelLarge, color = NoirAmber)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CasePack.entries, key = { it.id }) { p ->
                    FilterChip(
                        selected = pack == p,
                        onClick = { pack = p },
                        label = { Text(p.title) }
                    )
                }
            }

            Text("4 Suspects & Culprit Selection", style = MaterialTheme.typography.labelLarge, color = NoirAmber)
            repeat(4) { idx ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = culpritIndex == idx,
                        onClick = { culpritIndex = idx },
                        label = { Text(if (culpritIndex == idx) "Culprit" else "S${idx + 1}") }
                    )
                    OutlinedTextField(
                        value = suspectNames[idx],
                        onValueChange = { suspectNames[idx] = it },
                        label = { Text("Suspect ${idx + 1}") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = suspectRoles[idx],
                        onValueChange = { suspectRoles[idx] = it },
                        label = { Text("Role") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }

            Text("5 Clue Questions (Answer A is correct)", style = MaterialTheme.typography.labelLarge, color = NoirAmber)
            repeat(5) { idx ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(10.dp)) {
                        OutlinedTextField(
                            value = questionPrompts[idx],
                            onValueChange = { questionPrompts[idx] = it },
                            label = { Text("Question ${idx + 1}") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = questionAnswers[idx],
                            onValueChange = { questionAnswers[idx] = it },
                            label = { Text("Correct Answer") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (statusMsg != null) {
                Text(statusMsg!!, style = MaterialTheme.typography.bodyMedium, color = NoirAmber)
            }

            NoirPrimaryButton(
                text = if (saving) "Publishing Case..." else "Publish Case",
                enabled = !saving,
                testTag = "admin_publish_case_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    saving = true
                    val suspects = (0..3).map { i ->
                        Suspect(
                            name = suspectNames[i].ifBlank { "Suspect ${i + 1}" },
                            role = suspectRoles[i].ifBlank { "Witness" },
                            bio = "Recorded statement on file.",
                            portraitTone = listOf("amber", "crimson", "slate", "emerald")[i]
                        )
                    }
                    val questions = (0..4).map { i ->
                        val ans = questionAnswers[i].ifBlank { "Evidence" }
                        ClueQuestion(
                            prompt = questionPrompts[i].ifBlank { "Clue Question ${i + 1}" },
                            options = listOf(ans, "Red Herring", "False Alibi", "Unclear"),
                            correctIndex = 0,
                            revealedClue = "Forensic match confirmed: $ans."
                        )
                    }
                    onSaveCase(title, pack, story, suspects, questions, culpritIndex, DetectiveRank.INSPECTOR) { ok, msg ->
                        saving = false
                        statusMsg = msg
                        if (ok) {
                            title = ""
                            story = ""
                        }
                    }
                }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
