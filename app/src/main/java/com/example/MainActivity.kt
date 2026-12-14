package com.example

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GraphicsQuality
import com.example.data.ResolvedGraphicsTier
import com.example.model.GAME_SHARE_URL
import com.example.model.NoirBackdropTheme
import com.example.network.NetworkStatus
import com.example.ui.components.AchievementUnlockDialog
import com.example.ui.components.CollectBurstOverlay
import com.example.ui.components.HomeNoirBackdrop
import com.example.ui.components.IncomingChallengeDialog
import com.example.ui.components.MagnifierLoadingScreen
import com.example.ui.components.NetworkTopStatusBanner
import com.example.ui.components.NoirErrorOverlayScreen
import com.example.ui.components.PersistentEconomyTopBar
import com.example.ui.components.ShareCardSheetDialog
import com.example.ui.components.StaticFilmGrainVignetteOverlay
import com.example.ui.screens.AccusationScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CaseIntroScreen
import com.example.ui.screens.CloudLinkConflictDialog
import com.example.ui.screens.ClueRoundScreen
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.FacebookSetupDialog
import com.example.ui.screens.GoogleSignInHelper
import com.example.ui.screens.HallOfFameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.NoirLoginScreen
import com.example.ui.screens.OutOfLivesDialog
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PublicProfileSheetDialog
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.CaseCrackerTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CaseCrackerViewModel
import com.example.viewmodel.ShareCardKind
import com.example.viewmodel.ShareCardRequest
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    private val viewModel: CaseCrackerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLinkIntent(intent)
        setContent {
            CaseCrackerAppRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (intent.action == Intent.ACTION_VIEW) {
            viewModel.handleChallengeUrlOrCode(data.toString())
        }
    }
}

@Composable
fun CaseCrackerAppRoot(viewModel: CaseCrackerViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLoginChallengeDialog by remember { mutableStateOf(false) }
    var loginChallengeInput by remember { mutableStateOf("") }

    var isForeground by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    isForeground = true
                    viewModel.autoSaveOnLifecycle(foreground = true)
                }
                Lifecycle.Event.ON_STOP -> {
                    isForeground = false
                    viewModel.autoSaveOnLifecycle(foreground = false)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val deviceReduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }

    val hardwareAutoTier = remember(context, deviceReduceMotion) {
        if (deviceReduceMotion) {
            ResolvedGraphicsTier.LOW
        } else {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)
            val totalGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
            if (am?.isLowRamDevice == true) ResolvedGraphicsTier.MEDIUM
            else if (totalGb >= 3.5 && Runtime.getRuntime().availableProcessors() >= 6) ResolvedGraphicsTier.HIGH
            else ResolvedGraphicsTier.NORMAL
        }
    }

    val resolvedTier = when {
        uiState.effectiveReduceEffects -> ResolvedGraphicsTier.LOW
        else -> when (GraphicsQuality.fromId(uiState.settings.graphicsQuality)) {
            GraphicsQuality.AUTO -> hardwareAutoTier
            GraphicsQuality.HIGH -> ResolvedGraphicsTier.HIGH
            GraphicsQuality.NORMAL -> ResolvedGraphicsTier.NORMAL
            GraphicsQuality.MEDIUM -> ResolvedGraphicsTier.MEDIUM
            GraphicsQuality.LOW -> ResolvedGraphicsTier.LOW
        }
    }
    val vfxPaused = !isForeground || uiState.hasAnyModalOpen || showLoginChallengeDialog

    // Attempt silent Credential Manager auto sign-in once initialization finishes
    LaunchedEffect(uiState.isInitializing) {
        if (!uiState.isInitializing && !uiState.isInActiveSession) {
            GoogleSignInHelper.attemptSilentSignIn(context)
        }
    }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    val launchInteractiveGoogle: () -> Unit = {
        if (uiState.networkStatus == NetworkStatus.OFFLINE) {
            viewModel.reportLoginFailed()
        } else {
            scope.launch {
                val res = GoogleSignInHelper.signInInteractive(context)
                res.onFailure { err ->
                    if (err !is GetCredentialCancellationException) {
                        viewModel.reportLoginFailed()
                    }
                }
            }
        }
    }

    CaseCrackerTheme(
        darkTheme = uiState.settings.darkNoirMode,
        reduceEffects = uiState.effectiveReduceEffects,
        tier = resolvedTier,
        vfxPaused = vfxPaused
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isInitializing -> {
                    MagnifierLoadingScreen()
                }

                !uiState.isInActiveSession -> {
                    if (uiState.showLoginPrivacyPolicy) {
                        PrivacyPolicyScreen(onBack = { viewModel.setShowLoginPrivacyPolicy(false) })
                    } else {
                        NoirLoginScreen(
                            onContinueWithGuest = { viewModel.enterGuestMode() },
                            onShowFacebookSetup = { viewModel.setShowFacebookSetupDialog(true) },
                            onOpenPrivacyPolicy = { viewModel.setShowLoginPrivacyPolicy(true) },
                            onOpenChallengeLink = { showLoginChallengeDialog = true },
                            onSignInError = { viewModel.reportLoginFailed() }
                        )
                    }
                }

                else -> {
                    val activeBackdrop = NoirBackdropTheme.fromId(uiState.player.backdropId)
                    Box(modifier = Modifier.fillMaxSize()) {
                        HomeNoirBackdrop(backdropTheme = activeBackdrop)

                        Scaffold(
                            containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            topBar = {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    NetworkTopStatusBanner(
                                        networkStatus = uiState.networkStatus,
                                        showBackOnline = uiState.showBackOnlineBanner
                                    )
                                    PersistentEconomyTopBar(
                                        player = uiState.player,
                                        nextLifeCountdownSec = uiState.nextLifeCountdownSec,
                                        unlimitedLivesRemainingSec = uiState.unlimitedLivesRemainingSec,
                                        onOpenShop = { viewModel.navigateTo(AppScreen.SHOP) },
                                        onOpenProfile = { viewModel.navigateTo(AppScreen.PROFILE) }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            AnimatedContent(
                                targetState = uiState.currentScreen,
                                transitionSpec = {
                                    val duration = when {
                                        resolvedTier == ResolvedGraphicsTier.LOW || uiState.effectiveReduceEffects -> 120
                                        resolvedTier == ResolvedGraphicsTier.MEDIUM -> 190
                                        else -> 270
                                    }
                                    (fadeIn(tween(duration)) + slideInHorizontally(tween(duration)) { it / 12 })
                                        .togetherWith(
                                            fadeOut(tween(duration)) + slideOutHorizontally(tween(duration)) { -it / 12 }
                                        )
                                },
                                label = "screen_transition",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) { screen ->
                                when (screen) {
                                    AppScreen.HOME -> HomeScreen(
                                        uiState = uiState,
                                        onPlayCase = { c, isDaily -> viewModel.openCaseIntro(c, isDaily) },
                                        onNavigate = { target -> viewModel.navigateTo(target) },
                                        onLinkGoogleQuick = launchInteractiveGoogle,
                                        onSubmitChallengeUrl = { url -> viewModel.handleChallengeUrlOrCode(url) }
                                    )

                                    AppScreen.CASE_INTRO -> CaseIntroScreen(
                                        uiState = uiState,
                                        onStartRound = { viewModel.startClueRound() },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.CLUE_ROUND -> ClueRoundScreen(
                                        uiState = uiState,
                                        onSubmitAnswer = { idx -> viewModel.submitAnswer(idx) },
                                        onUseHint = { viewModel.useHintPowerup() },
                                        onUseExtraTime = { viewModel.useExtraTimePowerup() },
                                        onUseSkip = { viewModel.useSkipQuestionPowerup() },
                                        onResumePausedCase = { viewModel.resumePausedCase() },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.ACCUSATION -> AccusationScreen(
                                        uiState = uiState,
                                        onAccuse = { idx -> viewModel.accuseSuspect(idx) },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.RESULT -> ResultScreen(
                                        uiState = uiState,
                                        onUnlockAllPacks = { viewModel.unlockAllPacksAndRemoveAds() },
                                        onOpenShareCard = { req -> viewModel.openShareCardSheet(req) },
                                        onChallengeFriend = { onReady -> viewModel.createFriendChallengeLink(onReady) },
                                        onLinkGoogleQuick = launchInteractiveGoogle,
                                        onPlayAnother = { viewModel.navigateHome() }
                                    )

                                    AppScreen.MISSIONS -> MissionsScreen(
                                        uiState = uiState,
                                        onClaimMission = { mission -> viewModel.claimMissionReward(mission) },
                                        onClaimDailyChest = { viewModel.claimDailyBonusChest() },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.ACHIEVEMENTS -> AchievementsScreen(
                                        uiState = uiState,
                                        onClaimTier = { def, tier -> viewModel.claimAchievementTier(def, tier) },
                                        onToggleShowcase = { id -> viewModel.toggleShowcaseBadge(id) },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.LEADERBOARD -> LeaderboardScreen(
                                        uiState = uiState,
                                        onScopeChange = { viewModel.setLeaderboardScope(it) },
                                        onPeriodChange = { viewModel.setLeaderboardPeriod(it) },
                                        onRegionChange = { viewModel.setSelectedLeaderboardRegion(it) },
                                        onInspectPlayer = { viewModel.inspectPlayer(it) },
                                        onClaimWeeklyReward = { pos -> viewModel.claimWeeklyLeaderboardReward(pos) },
                                        onOpenHallOfFame = { viewModel.navigateTo(AppScreen.HALL_OF_FAME) },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.HALL_OF_FAME -> HallOfFameScreen(
                                        uiState = uiState,
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.DAILY_REWARDS -> DailyRewardsScreen(
                                        uiState = uiState,
                                        onClaimCheckIn = { viewModel.claimDailyCheckIn() },
                                        onSpinLuckyMagnifier = { viewModel.spinLuckyMagnifier() },
                                        onWatchAdCoins = { viewModel.watchAdForReward("coins") },
                                        onClaimAchievement = { id, diamonds -> viewModel.claimMilestoneAchievement(id, diamonds) },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.SHOP -> ShopScreen(
                                        uiState = uiState,
                                        onClaimStarterPack = { viewModel.claimStarterPack() },
                                        onUnlockAllPacks = { viewModel.unlockAllPacksAndRemoveAds() },
                                        onUnlockPack = { viewModel.unlockPackWithDiamonds(it) },
                                        onConvertDiamonds = { viewModel.convertDiamondsToCoins(it) },
                                        onClaimPlaceholderDiamonds = { d, lbl -> viewModel.claimPlaceholderDiamondPack(d, lbl) },
                                        onRefillLives = { viewModel.refillLivesWithDiamonds() },
                                        onSelectOrBuyAvatar = { viewModel.selectOrBuyAvatar(it) },
                                        onSelectOrBuyFrame = { viewModel.selectOrBuyFrame(it) },
                                        onSelectOrBuyBackdrop = { viewModel.selectOrBuyBackdrop(it) },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.PROFILE -> ProfileScreen(
                                        uiState = uiState,
                                        onUpdateCodename = { viewModel.updateCodename(it) },
                                        onUpdateBio = { viewModel.updateBio(it) },
                                        onSelectAvatar = { viewModel.selectOrBuyAvatar(it) },
                                        onSelectFrame = { viewModel.selectOrBuyFrame(it) },
                                        onToggleRegionVisibility = { viewModel.toggleRegionVisibility(it) },
                                        onChangeRegion = { viewModel.changePlayerRegion(it) },
                                        onToggleShowcaseBadge = { viewModel.toggleShowcaseBadge(it) },
                                        onRedeemReferralCode = { code -> viewModel.redeemReferralCode(code) },
                                        onCopyIdFeedback = { msg -> viewModel.showStatusMessage(msg) },
                                        onSignOut = {
                                            viewModel.signOutSession { GoogleSignInHelper.clearCredentialCache(context) }
                                        },
                                        onDeleteAccount = {
                                            viewModel.deleteAccountAndClearAll { GoogleSignInHelper.clearCredentialCache(context) }
                                        },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.SETTINGS -> SettingsScreen(
                                        uiState = uiState,
                                        onUpdateSettings = { viewModel.updateSettings(it) },
                                        onLinkGoogle = launchInteractiveGoogle,
                                        onShowFacebookSetup = { viewModel.setShowFacebookSetupDialog(true) },
                                        onOpenPrivacyPolicy = { viewModel.navigateTo(AppScreen.PRIVACY_POLICY) },
                                        onOpenAdmin = { viewModel.navigateTo(AppScreen.ADMIN) },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.ADMIN -> AdminScreen(
                                        uiState = uiState,
                                        onSaveCase = { title, pack, story, suspects, questions, culpritIdx, diff, onRes ->
                                            viewModel.saveAdminCase(title, pack, story, suspects, questions, culpritIdx, diff, onRes)
                                        },
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    AppScreen.PRIVACY_POLICY -> PrivacyPolicyScreen(
                                        onBack = { viewModel.navigateBack() }
                                    )
                                }
                            }
                        }

                        CollectBurstOverlay(event = uiState.collectBurst)
                    }
                }
            }

            // Network Top Banner when on Login Screen
            if (!uiState.isInActiveSession) {
                NetworkTopStatusBanner(
                    networkStatus = uiState.networkStatus,
                    showBackOnline = uiState.showBackOnlineBanner,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // Global Overlays & Dialogs
            if (uiState.showFacebookSetupDialog) {
                FacebookSetupDialog(
                    onDismiss = { viewModel.setShowFacebookSetupDialog(false) },
                    onUseGoogleInstead = launchInteractiveGoogle
                )
            }

            if (showLoginChallengeDialog) {
                AlertDialog(
                    onDismissRequest = { showLoginChallengeDialog = false },
                    title = { Text("Enter Challenge Link") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Paste a friend's challenge link to play immediately as a Guest!", style = MaterialTheme.typography.bodyMedium)
                            OutlinedTextField(
                                value = loginChallengeInput,
                                onValueChange = { loginChallengeInput = it },
                                label = { Text("Challenge URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("login_challenge_url_input")
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showLoginChallengeDialog = false
                                viewModel.handleChallengeUrlOrCode(loginChallengeInput)
                                loginChallengeInput = ""
                            },
                            enabled = loginChallengeInput.isNotBlank()
                        ) {
                            Text("Open")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLoginChallengeDialog = false }) { Text("Cancel") }
                    }
                )
            }

            uiState.pendingIncomingChallenge?.let { ch ->
                val caseTitle = uiState.allCases.firstOrNull { it.id == ch.caseId }?.title ?: "Mystery Dossier"
                IncomingChallengeDialog(
                    challenge = ch,
                    caseTitle = caseTitle,
                    onAccept = { viewModel.acceptAndPlayChallenge() },
                    onDismiss = { viewModel.dismissPendingChallenge() }
                )
            }

            uiState.unlockedAchievementPopup?.let { popup ->
                AchievementUnlockDialog(
                    popup = popup,
                    onClaim = { viewModel.claimAchievementTier(popup.definition, popup.tier) },
                    onShareCard = {
                        viewModel.claimAchievementTier(popup.definition, popup.tier)
                        viewModel.openShareCardSheet(
                            ShareCardRequest(
                                kind = ShareCardKind.ACHIEVEMENT,
                                title = popup.definition.title,
                                subtitle = "${popup.tier.label} Tier Unlocked",
                                solved = true,
                                shareUrl = GAME_SHARE_URL
                            )
                        )
                    },
                    onDismiss = { viewModel.dismissAchievementPopup() }
                )
            }

            uiState.shareCardRequest?.let { req ->
                ShareCardSheetDialog(
                    request = req,
                    player = uiState.player,
                    onDismiss = { viewModel.dismissShareCardSheet() },
                    onFeedback = { msg -> viewModel.showStatusMessage(msg) }
                )
            }

            uiState.linkConflict?.let { conflict ->
                CloudLinkConflictDialog(
                    conflict = conflict,
                    onChooseCloud = { viewModel.resolveLinkConflict(loadCloud = true) },
                    onChooseDevice = { viewModel.resolveLinkConflict(loadCloud = false) }
                )
            }

            if (uiState.showOutOfLivesDialog) {
                val todayIso = LocalDate.now().toString()
                val usedToday = if (uiState.player.adRewardsDate == todayIso) uiState.player.adRewardsToday else 0
                OutOfLivesDialog(
                    nextLifeCountdownSec = uiState.nextLifeCountdownSec,
                    diamonds = uiState.player.diamonds,
                    adsUsedToday = usedToday,
                    isWatchingAd = uiState.isWatchingAd,
                    onWatchAdLife = { viewModel.watchAdForReward("life") },
                    onRefillWithDiamonds = { viewModel.refillLivesWithDiamonds() },
                    onAskFriendAssist = { viewModel.grantFriendInviteAssist() },
                    onDismiss = { viewModel.dismissOutOfLivesDialog() }
                )
            }

            uiState.inspectedPlayer?.let { target ->
                PublicProfileSheetDialog(
                    entry = target,
                    isSelf = target.userId == uiState.currentUserId,
                    isFriend = uiState.player.friendIds.contains(target.userId),
                    onToggleFriend = { viewModel.toggleFriend(target.userId) },
                    onReport = { reason -> viewModel.reportPlayer(target.userId, target.codename, reason) },
                    onDismiss = { viewModel.inspectPlayer(null) }
                )
            }

            uiState.seasonEndSummary?.let { summary ->
                AlertDialog(
                    onDismissRequest = { viewModel.dismissSeasonSummary() },
                    title = { Text("New Detective Season!") },
                    text = { Text(summary) },
                    confirmButton = {
                        Button(onClick = { viewModel.dismissSeasonSummary() }) {
                            Text("Continue")
                        }
                    }
                )
            }

            uiState.activeErrorOverlay?.let { errorType ->
                NoirErrorOverlayScreen(
                    errorType = errorType,
                    cooldownSec = uiState.errorRetryCooldownSec,
                    onRetry = {
                        viewModel.retryFromErrorOverlay(onRetryOnlineAction = launchInteractiveGoogle)
                    },
                    onPlayOffline = { viewModel.playOfflineFromErrorOverlay() },
                    onCancel = { viewModel.dismissErrorOverlay() },
                    onPlayAsGuest = { viewModel.playOfflineFromErrorOverlay() }
                )
            }

            // Static non-animated film grain & vignette overlay (skipped on Medium/Low quality)
            StaticFilmGrainVignetteOverlay()
        }
    }
}
