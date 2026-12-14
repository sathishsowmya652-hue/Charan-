package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.NoirAudioEngine
import com.example.audio.NoirMusicTrack
import com.example.data.AppSettings
import com.example.data.CaseCrackerRepository
import com.example.data.RegionMapper
import com.example.data.SettingsDataStore
import com.example.data.StarterCases
import com.example.model.AchievementCatalog
import com.example.model.AchievementDefinition
import com.example.model.AchievementTier
import com.example.model.AppLanguage
import com.example.model.CLAN_MAX_MEMBERS
import com.example.model.CLAN_WEEKLY_GOAL_CASES
import com.example.model.CURRENT_APP_VERSION
import com.example.model.CasePack
import com.example.model.ChallengeLinkCodec
import com.example.model.ClanDoc
import com.example.model.ClanMessageDoc
import com.example.model.ClueQuestion
import com.example.model.DetectiveAvatar
import com.example.model.DetectiveRank
import com.example.model.HallOfFameLegend
import com.example.model.IncomingChallenge
import com.example.model.LeaderboardEntry
import com.example.model.MissionCatalog
import com.example.model.MissionDefinition
import com.example.model.MissionPeriod
import com.example.model.MysteryCase
import com.example.model.NoirBackdropTheme
import com.example.model.OFFLINE_DAILY_COIN_CAP
import com.example.model.PlayerProfileState
import com.example.model.ProfileFrame
import com.example.model.ProfanityFilter
import com.example.model.SeasonPassCatalog
import com.example.model.StoryChapter
import com.example.model.Suspect
import com.example.network.NetworkMonitor
import com.example.network.NetworkStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.random.Random

enum class AppScreen {
    HOME,
    DETECTIVE_HQ,
    STORY_MODE,
    SEASON_PASS,
    CLANS,
    FRIENDS,
    HOW_TO_PLAY,
    RANK_AND_SEASON,
    CASE_INTRO,
    CLUE_ROUND,
    ACCUSATION,
    RESULT,
    MISSIONS,
    ACHIEVEMENTS,
    LEADERBOARD,
    HALL_OF_FAME,
    DAILY_REWARDS,
    SHOP,
    PROFILE,
    SETTINGS,
    ADMIN,
    PRIVACY_POLICY
}

enum class LeaderboardScope(val label: String) {
    GLOBAL("Global Top 100"),
    REGION("Region"),
    FRIENDS("Friends")
}

enum class LeaderboardPeriod(val label: String) {
    WEEKLY("Weekly"),
    ALL_TIME("All-Time")
}

enum class CollectBurstType { COINS, DIAMONDS, LIVES, XP }

enum class NoirErrorType {
    NO_INTERNET,
    SLOW_CONNECTION,
    SERVER_ERROR,
    LOGIN_FAILED
}

data class CollectBurstEvent(
    val id: Long,
    val type: CollectBurstType,
    val amount: Int
)

data class CloudLinkConflict(
    val uid: String,
    val cloudState: PlayerProfileState,
    val cloudSettings: AppSettings,
    val deviceState: PlayerProfileState
)

data class AchievementUnlockPopup(
    val definition: AchievementDefinition,
    val tier: AchievementTier,
    val rewardCoins: Int,
    val rewardDiamonds: Int
)

data class HeadToHeadResult(
    val challengerName: String,
    val challengerScore: Int,
    val challengerTimeSec: Int,
    val challengerBadgesLeft: Int,
    val playerScore: Int,
    val playerTimeSec: Int,
    val playerBadgesLeft: Int,
    val playerWon: Boolean,
    val isTie: Boolean,
    val bonusCoins: Int
)

data class ShareCardRequest(
    val kind: ShareCardKind,
    val title: String,
    val subtitle: String,
    val solved: Boolean = true,
    val score: Int = 0,
    val solveTimeSec: Int = 0,
    val badgesLeft: Int = 3,
    val shareUrl: String
)

enum class ShareCardKind { CASE_RESULT, RANK_UP, ACHIEVEMENT }

data class GameRoundState(
    val activeCase: MysteryCase? = null,
    val isDailyCase: Boolean = false,
    val isPracticeMode: Boolean = false,
    val isTutorial: Boolean = false,
    val storyChapterNumber: Int? = null,
    val activeChallenge: IncomingChallenge? = null,
    val questionIndex: Int = 0,
    val badgesRemaining: Int = 3,
    val lastCrackedBadgeIndex: Int? = null,
    val timeLeftSec: Int = 20,
    val eliminatedSuspectIndices: Set<Int> = emptySet(),
    val lastStampedSuspectIndex: Int? = null,
    val revealedClues: List<String> = emptyList(),
    val freeHintUsedThisCase: Boolean = false,
    val usedAnyHintOrPowerup: Boolean = false,
    val eliminatedOptionIndices: Set<Int> = emptySet(),
    val selectedOptionIndex: Int? = null,
    val lastAnswerCorrect: Boolean? = null,
    val wrongShakeNonce: Int = 0,
    val roundScore: Int = 0,
    val elapsedSeconds: Int = 0,
    val pausedForNetworkDrop: Boolean = false,
    val solved: Boolean? = null,
    val coinsEarned: Int = 0,
    val diamondsEarned: Int = 0,
    val streakBonusCoins: Int = 0,
    val rpDelta: Int = 0,
    val xpEarned: Int = 0,
    val rankUpTo: DetectiveRank? = null,
    val headToHead: HeadToHeadResult? = null,
    val tutorialWelcomeRewardGranted: Boolean = false
)

data class CaseCrackerUiState(
    val isInitializing: Boolean = true,
    val isAuthenticatedWithGoogle: Boolean = false,
    val isGuestMode: Boolean = false,
    val currentUserId: String? = null,
    val currentUserEmail: String? = null,
    val showLoginPrivacyPolicy: Boolean = false,
    val currentScreen: AppScreen = AppScreen.HOME,
    val screenStack: List<AppScreen> = listOf(AppScreen.HOME),
    val player: PlayerProfileState = PlayerProfileState(),
    val settings: AppSettings = AppSettings(),
    val networkStatus: NetworkStatus = NetworkStatus.ONLINE,
    val showBackOnlineBanner: Boolean = false,
    val activeErrorOverlay: NoirErrorType? = null,
    val errorRetryCooldownSec: Int = 0,
    val customCases: List<MysteryCase> = emptyList(),
    val cachedDailyCaseId: String = StarterCases.all.first().id,
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val leaderboardLoading: Boolean = false,
    val leaderboardError: String? = null,
    val leaderboardScope: LeaderboardScope = LeaderboardScope.GLOBAL,
    val leaderboardPeriod: LeaderboardPeriod = LeaderboardPeriod.WEEKLY,
    val selectedLeaderboardRegion: String = RegionMapper.detectCountryAndRegion().second,
    val inspectedPlayer: LeaderboardEntry? = null,
    val round: GameRoundState = GameRoundState(),
    val nextLifeCountdownSec: Int = 0,
    val unlimitedLivesRemainingSec: Int = 0,
    val starterPackRemainingSec: Int = 0,
    val dailyResetCountdownSec: Int = 0,
    val weeklyResetCountdownSec: Int = 0,
    val showOutOfLivesDialog: Boolean = false,
    val showFacebookSetupDialog: Boolean = false,
    val linkConflict: CloudLinkConflict? = null,
    val collectBurst: CollectBurstEvent? = null,
    val statusBanner: String? = null,
    val seasonEndSummary: String? = null,
    val isWatchingAd: Boolean = false,
    val adRewardTarget: String? = null,
    val spinResultLabel: String? = null,
    val unlockedAchievementPopup: AchievementUnlockPopup? = null,
    val pendingIncomingChallenge: IncomingChallenge? = null,
    val latestChallengeUrl: String? = null,
    val shareCardRequest: ShareCardRequest? = null,
    val hallOfFameLegends: List<HallOfFameLegend> = defaultSeasonLegends(),
    val shopInitialTab: Int = 0,
    val clans: List<ClanDoc> = emptyList(),
    val clanMessages: List<ClanMessageDoc> = emptyList(),
    val clansLoading: Boolean = false,
    val showFirstLaunchOnboarding: Boolean = false,
    val showWhatsNewPopup: Boolean = false,
    val activeHelpScreen: AppScreen? = null,
    val levelUpEvent: Int? = null
) {
    val allCases: List<MysteryCase>
        get() = StarterCases.all + customCases

    val dailyCase: MysteryCase
        get() = StarterCases.getDailyCase(allCases)

    val caseOfTheWeek: MysteryCase
        get() = StarterCases.getCaseOfTheWeek(allCases)

    val isInActiveSession: Boolean
        get() = isAuthenticatedWithGoogle || isGuestMode

    val effectiveReduceEffects: Boolean
        get() = settings.reduceEffects || settings.dataSaverMode

    val hasAnyModalOpen: Boolean
        get() = showOutOfLivesDialog ||
            showFacebookSetupDialog ||
            linkConflict != null ||
            inspectedPlayer != null ||
            seasonEndSummary != null ||
            unlockedAchievementPopup != null ||
            pendingIncomingChallenge != null ||
            shareCardRequest != null ||
            activeErrorOverlay != null ||
            showFirstLaunchOnboarding ||
            showWhatsNewPopup ||
            activeHelpScreen != null ||
            levelUpEvent != null

    val hasClaimableMissions: Boolean
        get() {
            val today = LocalDate.now().toString()
            val daily = MissionCatalog.dailyMissionsForDate(today)
            val dailyClaimable = daily.any { m ->
                val prog = if (player.missionDayKey == today) (player.dailyMissionProgress[m.id] ?: 0) else 0
                prog >= m.target && !player.claimedDailyMissions.contains(m.id)
            }
            val chestReady = player.missionDayKey == today &&
                player.claimedDailyMissions.size >= 3 &&
                !player.dailyChestClaimed
            val weeklyClaimable = MissionCatalog.weeklyMissions.any { m ->
                val prog = player.weeklyMissionProgress[m.id] ?: 0
                prog >= m.target && !player.claimedWeeklyMissions.contains(m.id)
            }
            return dailyClaimable || chestReady || weeklyClaimable
        }

    val hasClaimableSeasonPass: Boolean
        get() = SeasonPassCatalog.tiers.any { t ->
            player.seasonPassXp >= t.xpRequired && (
                !player.seasonPassClaimedFree.contains(t.tier) ||
                    (player.seasonPassPremium && !player.seasonPassClaimedPremium.contains(t.tier))
                )
        }

    val hasClaimableAchievements: Boolean
        get() = AchievementCatalog.all.any { def ->
            val prog = AchievementCatalog.progressFor(def, player, allCases)
            val tier = AchievementCatalog.currentTier(def, prog)
            tier != AchievementTier.LOCKED && !player.claimedAchievements.contains("${def.id}_${tier.name.lowercase()}")
        }

    val hasDailyRewardsPending: Boolean
        get() {
            val today = LocalDate.now().toString()
            return player.lastCheckInDate != today || player.lastLuckySpinDate != today
        }

    val hasPlayUpdates: Boolean
        get() = !player.solvedCaseIds.contains(dailyCase.id) ||
            player.storyChaptersSolved < StarterCases.storyChapters.size

    val hasRewardsUpdates: Boolean
        get() = hasClaimableMissions || hasClaimableSeasonPass || hasClaimableAchievements || hasDailyRewardsPending

    val hasCommunityUpdates: Boolean
        get() {
            val myClan = clans.firstOrNull { it.id == player.clanId } ?: return false
            return myClan.weeklyCasesSolved >= CLAN_WEEKLY_GOAL_CASES &&
                player.clanWeeklyGoalClaimedWeek != myClan.weekKey &&
                myClan.weekKey.isNotBlank()
        }

    val hasAnyHqUpdates: Boolean
        get() = hasPlayUpdates || hasRewardsUpdates || hasCommunityUpdates

    fun requiredLevelFor(screen: AppScreen): Int = when (screen) {
        AppScreen.SEASON_PASS -> 2
        AppScreen.CLANS -> 2
        AppScreen.HALL_OF_FAME -> 3
        else -> 1
    }

    fun isScreenUnlocked(screen: AppScreen): Boolean {
        val req = requiredLevelFor(screen)
        if (player.level >= req) return true
        return when (screen) {
            AppScreen.CLANS -> player.clanId.isNotBlank()
            AppScreen.SEASON_PASS -> player.seasonPassPremium
            else -> false
        }
    }

    fun nextGoalTip(): String {
        val p = player
        val ranks = DetectiveRank.entries
        val curIdx = ranks.indexOf(p.rank)
        val nextRank = ranks.getOrNull(curIdx + 1)
        return when {
            !p.tutorialCompleted -> "Complete your Guided First Case (+100 Coins & +100 XP)"
            p.level < 2 -> "Earn ${250 - (p.xp % 250)} XP to reach Lv.2 & unlock Agencies + Season Pass"
            nextRank != null -> {
                val neededRp = (nextRank.minRp - p.rankPoints).coerceAtLeast(0)
                val approxCases = ((neededRp + 59) / 60).coerceAtLeast(1)
                "Solve $approxCases more case${if (approxCases == 1) "" else "s"} to reach ${nextRank.label}!"
            }
            else -> "Defend your Legend rank & clear weekly Agency goals!"
        }
    }
}

private fun defaultSeasonLegends(): List<HallOfFameLegend> = listOf(
    HallOfFameLegend(1, "Vesper_Noir", DetectiveAvatar.LANTERN.id, "Legend I", 3640, "Europe", "Season 0: Velvet Rain"),
    HallOfFameLegend(2, "Inspector_Kade", DetectiveAvatar.BADGE.id, "Legend II", 3410, "North America", "Season 0: Velvet Rain"),
    HallOfFameLegend(3, "CrimsonMoth", DetectiveAvatar.NOIR_CAT.id, "Legend III", 3120, "Asia", "Season 0: Velvet Rain"),
    HallOfFameLegend(4, "AureliaCross", DetectiveAvatar.TRENCH.id, "Master Sleuth I", 2790, "Europe", "Season 0: Velvet Rain"),
    HallOfFameLegend(5, "Jackal_99", DetectiveAvatar.FEDORA.id, "Master Sleuth II", 2540, "Latin America", "Season 0: Velvet Rain"),
    HallOfFameLegend(6, "SableGlass", DetectiveAvatar.MAGNIFIER.id, "Master Sleuth III", 2320, "Oceania", "Season 0: Velvet Rain"),
    HallOfFameLegend(7, "DukeMarlowe", DetectiveAvatar.TRENCH.id, "Chief Inspector I", 2040, "North America", "Season 0: Velvet Rain"),
    HallOfFameLegend(8, "ElenaVane", DetectiveAvatar.LANTERN.id, "Chief Inspector II", 1890, "Asia", "Season 0: Velvet Rain"),
    HallOfFameLegend(9, "HarborGhost", DetectiveAvatar.FEDORA.id, "Chief Inspector III", 1710, "Middle East & Africa", "Season 0: Velvet Rain"),
    HallOfFameLegend(10, "BrassKey", DetectiveAvatar.MAGNIFIER.id, "Inspector I", 1480, "Europe", "Season 0: Velvet Rain")
)

class CaseCrackerViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsDataStore(application.applicationContext)
    private val repository = CaseCrackerRepository(application.applicationContext)
    private val networkMonitor = NetworkMonitor(application.applicationContext)
    val audioEngine = NoirAudioEngine(application.applicationContext)
    private val auth: FirebaseAuth = Firebase.auth

    private val _uiState = MutableStateFlow(CaseCrackerUiState())
    val uiState: StateFlow<CaseCrackerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var cloudListenersJob: Job? = null
    private var clanChatJob: Job? = null
    private var observedClanChatId: String? = null
    private var isForeground: Boolean = true
    private var cloudLoadedForUid: String? = null
    private val activeTransactions = mutableSetOf<String>()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        handleAuthUserChanged(
            firebaseAuth.currentUser?.uid,
            firebaseAuth.currentUser?.email,
            firebaseAuth.currentUser?.displayName
        )
    }

    init {
        viewModelScope.launch {
            settingsStore.ensureGuestIdentityInitialized()
            val initialSnapshot = settingsStore.snapshotFlow.first()
            val dailyCached = StarterCases.getDailyCase(StarterCases.all)
            settingsStore.cacheDailyCaseId(dailyCached.id)

            val refreshedPlayer = normalizeMissionBuckets(
                checkAndApplySeasonRollover(applyLifeRefills(initialSnapshot.guestState)).first
            )
            val isReturningGuest = initialSnapshot.guestModeActive && auth.currentUser == null
            val (showOnboarding, showWhatsNew) = computeStartupModals(refreshedPlayer, isReturningGuest)
            _uiState.update { state ->
                state.copy(
                    isInitializing = false,
                    isGuestMode = isReturningGuest,
                    player = refreshedPlayer,
                    settings = initialSnapshot.settings,
                    networkStatus = networkMonitor.status.value,
                    cachedDailyCaseId = dailyCached.id,
                    selectedLeaderboardRegion = refreshedPlayer.region,
                    showFirstLaunchOnboarding = showOnboarding,
                    showWhatsNewPopup = showWhatsNew
                )
            }
            audioEngine.updateSettings(
                sound = initialSnapshot.settings.soundEnabled,
                rain = initialSnapshot.settings.ambientRainEnabled,
                isForeground = isForeground,
                thunder = initialSnapshot.settings.thunderEnabled,
                musicVol = initialSnapshot.settings.musicVolume,
                sfxVol = initialSnapshot.settings.sfxVolume,
                muted = initialSnapshot.settings.audioMuted
            )
            syncAudioTrackForCurrentState()
            auth.addAuthStateListener(authListener)
            val user = auth.currentUser
            if (user != null) {
                handleAuthUserChanged(user.uid, user.email, user.displayName)
            }
        }
        observeNetworkChanges()
        startEconomyTicker()
    }

    private fun observeNetworkChanges() {
        viewModelScope.launch {
            var previousStatus = networkMonitor.status.value
            networkMonitor.status.collect { current ->
                _uiState.update { state ->
                    val shouldPauseCase = current == NetworkStatus.OFFLINE &&
                        state.currentScreen == AppScreen.CLUE_ROUND &&
                        state.round.selectedOptionIndex == null &&
                        !state.round.pausedForNetworkDrop
                    if (shouldPauseCase) {
                        timerJob?.cancel()
                    }
                    state.copy(
                        networkStatus = current,
                        round = if (shouldPauseCase) state.round.copy(pausedForNetworkDrop = true) else state.round
                    )
                }

                if (previousStatus != NetworkStatus.ONLINE && current == NetworkStatus.ONLINE) {
                    // Came back online -> show green banner for 2s + sync pending offline progress
                    _uiState.update {
                        it.copy(
                            showBackOnlineBanner = true,
                            activeErrorOverlay = if (it.activeErrorOverlay == NoirErrorType.NO_INTERNET ||
                                it.activeErrorOverlay == NoirErrorType.SLOW_CONNECTION
                            ) null else it.activeErrorOverlay
                        )
                    }
                    launch {
                        delay(2000L)
                        _uiState.update { it.copy(showBackOnlineBanner = false) }
                    }
                    syncPendingOfflineProgressIfSignedIn()
                    val uid = _uiState.value.currentUserId
                    if (uid != null && _uiState.value.round.pausedForNetworkDrop) {
                        resumePausedCase()
                    }
                }
                previousStatus = current
            }
        }
    }

    private suspend fun syncPendingOfflineProgressIfSignedIn() {
        val state = _uiState.value
        val uid = state.currentUserId ?: return
        if (!state.player.pendingOfflineSync) return
        val cloudRes = repository.fetchCloudProfile(uid)
        val cloudProfile = cloudRes.getOrNull()
        val merged = if (cloudProfile != null) {
            repository.mergeHighestOfflineAndCloud(state.player, cloudProfile.toPlayerState())
        } else {
            state.player.copy(pendingOfflineSync = false)
        }
        settingsStore.saveGuestState(merged)
        repository.saveFullCloudState(uid, merged, state.settings)
        _uiState.update {
            it.copy(
                player = merged,
                statusBanner = "Progress synced."
            )
        }
    }

    private fun normalizeMissionBuckets(
        player: PlayerProfileState,
        today: LocalDate = LocalDate.now()
    ): PlayerProfileState {
        val todayIso = today.toString()
        val weekKey = repository.currentWeekKey(today)
        var next = player
        if (next.missionDayKey != todayIso) {
            next = next.copy(
                missionDayKey = todayIso,
                dailyMissionProgress = emptyMap(),
                claimedDailyMissions = emptyList(),
                dailyChestClaimed = false
            )
        }
        if (next.missionWeekKey != weekKey) {
            val carryStreak = if (next.streakCount >= 5) 5 else next.streakCount
            next = next.copy(
                missionWeekKey = weekKey,
                weeklyMissionProgress = mapOf("w_streak_5" to carryStreak),
                claimedWeeklyMissions = emptyList()
            )
        }
        if (next.offlineCoinsDate != todayIso) {
            next = next.copy(offlineCoinsDate = todayIso, offlineCoinsToday = 0)
        }
        return next
    }

    private fun startEconomyTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val nowMs = System.currentTimeMillis()
                val nowDt = LocalDateTime.now()
                val nextMidnight = nowDt.toLocalDate().plusDays(1).atStartOfDay()
                val nextMonday = nowDt.toLocalDate().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atStartOfDay()
                val dailyResetSec = Duration.between(nowDt, nextMidnight).seconds.toInt().coerceAtLeast(0)
                val weeklyResetSec = Duration.between(nowDt, nextMonday).seconds.toInt().coerceAtLeast(0)

                _uiState.update { state ->
                    val updatedPlayer = applyLifeRefills(state.player, nowMs)
                    val nextRefillSec = if (updatedPlayer.lives >= 5 || updatedPlayer.hasUnlimitedLives(nowMs)) {
                        0
                    } else {
                        val elapsed = (nowMs - updatedPlayer.lastLifeRefillEpochMs).coerceAtLeast(0L)
                        ((LIFE_REFILL_MS - elapsed) / 1000L).toInt().coerceAtLeast(1)
                    }
                    val unlimitedSec = ((updatedPlayer.unlimitedLivesUntilEpochMs - nowMs) / 1000L)
                        .toInt().coerceAtLeast(0)
                    val starterEnd = (updatedPlayer.firstLaunchEpochMs.takeIf { it > 0L } ?: nowMs) + STARTER_WINDOW_MS
                    val starterRemSec = ((starterEnd - nowMs) / 1000L).toInt().coerceAtLeast(0)
                    val cooldown = (state.errorRetryCooldownSec - 1).coerceAtLeast(0)
                    state.copy(
                        player = updatedPlayer,
                        nextLifeCountdownSec = nextRefillSec,
                        unlimitedLivesRemainingSec = unlimitedSec,
                        starterPackRemainingSec = starterRemSec,
                        dailyResetCountdownSec = dailyResetSec,
                        weeklyResetCountdownSec = weeklyResetSec,
                        errorRetryCooldownSec = cooldown
                    )
                }
            }
        }
    }

    private fun checkAndApplySeasonRollover(
        player: PlayerProfileState,
        nowMs: Long = System.currentTimeMillis()
    ): Pair<PlayerProfileState, String?> {
        val startMs = player.seasonStartEpochMs
        if (startMs <= 0L) {
            return player.copy(seasonStartEpochMs = nowMs) to null
        }
        if (nowMs - startMs < SEASON_DURATION_MS) {
            return player to null
        }
        val oldRank = player.rank
        val (rewardCoins, rewardDiamonds) = when (oldRank) {
            DetectiveRank.ROOKIE -> 60 to 2
            DetectiveRank.CONSTABLE -> 100 to 5
            DetectiveRank.DETECTIVE -> 150 to 8
            DetectiveRank.INSPECTOR -> 220 to 12
            DetectiveRank.CHIEF_INSPECTOR -> 300 to 18
            DetectiveRank.MASTER_SLEUTH -> 400 to 25
            DetectiveRank.LEGEND -> 550 to 40
        }
        val softResetRp = maxOf(100, (player.rankPoints * 0.65f).toInt())
        val nextSeason = player.seasonNumber + 1
        val updated = player.copy(
            seasonNumber = nextSeason,
            seasonStartEpochMs = nowMs,
            rankPoints = softResetRp,
            coins = player.coins + rewardCoins,
            diamonds = player.diamonds + rewardDiamonds,
            totalCoinsEarned = player.totalCoinsEarned + rewardCoins
        )
        val note = "Season ${player.seasonNumber} ended at ${player.fullRankTitle}! Earned +$rewardCoins Coins & +$rewardDiamonds Diamonds. Soft reset to ${DetectiveRank.fullTitleForRp(softResetRp)}."
        return updated to note
    }

    private fun applyLifeRefills(player: PlayerProfileState, nowMs: Long = System.currentTimeMillis()): PlayerProfileState {
        if (player.lives >= 5) return player.copy(lastLifeRefillEpochMs = nowMs)
        val anchor = if (player.lastLifeRefillEpochMs <= 0L) nowMs else player.lastLifeRefillEpochMs
        val elapsed = (nowMs - anchor).coerceAtLeast(0L)
        val gained = (elapsed / LIFE_REFILL_MS).toInt()
        if (gained <= 0) return player
        val newLives = (player.lives + gained).coerceAtMost(5)
        val newAnchor = if (newLives >= 5) nowMs else anchor + gained * LIFE_REFILL_MS
        return player.copy(lives = newLives, lastLifeRefillEpochMs = newAnchor)
    }

    private fun handleAuthUserChanged(uid: String?, email: String?, displayName: String?) {
        if (uid == null) {
            cloudListenersJob?.cancel()
            cloudListenersJob = null
            cloudLoadedForUid = null
            _uiState.update {
                it.copy(
                    isAuthenticatedWithGoogle = false,
                    currentUserId = null,
                    currentUserEmail = null,
                    customCases = emptyList(),
                    leaderboard = emptyList(),
                    linkConflict = null
                )
            }
            return
        }

        if (cloudLoadedForUid == uid && cloudListenersJob?.isActive == true) return
        cloudLoadedForUid = uid
        cloudListenersJob?.cancel()

        viewModelScope.launch {
            if (networkMonitor.refresh() == NetworkStatus.SLOW) {
                _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.SLOW_CONNECTION) }
            }
            val localSnap = settingsStore.snapshotFlow.first()
            val wasGuestWithProgress = localSnap.guestModeActive && (
                localSnap.guestState.totalSolved > 0 ||
                    localSnap.guestState.streakCount > 0 ||
                    localSnap.guestState.packsUnlocked ||
                    localSnap.guestState.coins != 100
                )

            val cloudResult = repository.fetchCloudProfile(uid)
            if (cloudResult.isFailure && networkMonitor.refresh() != NetworkStatus.ONLINE) {
                _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.SERVER_ERROR) }
            }
            val cloudProfile = cloudResult.getOrNull()

            if (cloudProfile != null && wasGuestWithProgress) {
                _uiState.update {
                    it.copy(
                        isAuthenticatedWithGoogle = true,
                        isGuestMode = false,
                        currentUserId = uid,
                        currentUserEmail = email,
                        activeErrorOverlay = null,
                        linkConflict = CloudLinkConflict(
                            uid = uid,
                            cloudState = cloudProfile.toPlayerState(),
                            cloudSettings = AppSettings(
                                soundEnabled = cloudProfile.soundEnabled,
                                ambientRainEnabled = cloudProfile.ambientRainEnabled,
                                darkNoirMode = cloudProfile.darkNoirMode,
                                reduceEffects = cloudProfile.reduceEffects,
                                dataSaverMode = cloudProfile.dataSaverMode,
                                graphicsQuality = cloudProfile.graphicsQuality,
                                thunderEnabled = cloudProfile.thunderEnabled,
                                languageCode = cloudProfile.languageCode,
                                notifyDailyCase = cloudProfile.notifyDailyCase,
                                notifyLivesFull = cloudProfile.notifyLivesFull,
                                notifyStreakEnding = cloudProfile.notifyStreakEnding,
                                lastHqSectionIndex = localSnap.settings.lastHqSectionIndex,
                                musicVolume = cloudProfile.musicVolume.toFloat().coerceIn(0f, 1f),
                                sfxVolume = cloudProfile.sfxVolume.toFloat().coerceIn(0f, 1f),
                                audioMuted = cloudProfile.audioMuted
                            ),
                            deviceState = localSnap.guestState.copy(googleLinked = true)
                        )
                    )
                }
            } else if (cloudProfile != null) {
                val cloudPlayer = cloudProfile.toPlayerState()
                val resolved = if (localSnap.guestState.pendingOfflineSync) {
                    repository.mergeHighestOfflineAndCloud(localSnap.guestState, cloudPlayer)
                } else {
                    cloudPlayer.copy(googleLinked = true)
                }
                val normalized = normalizeMissionBuckets(checkAndApplySeasonRollover(applyLifeRefills(resolved)).first)
                val restoredSettings = AppSettings(
                    soundEnabled = cloudProfile.soundEnabled,
                    ambientRainEnabled = cloudProfile.ambientRainEnabled,
                    darkNoirMode = cloudProfile.darkNoirMode,
                    reduceEffects = cloudProfile.reduceEffects,
                    dataSaverMode = cloudProfile.dataSaverMode,
                    graphicsQuality = cloudProfile.graphicsQuality,
                    thunderEnabled = cloudProfile.thunderEnabled,
                    showFpsCounter = localSnap.settings.showFpsCounter,
                    fpsDeveloperUnlocked = localSnap.settings.fpsDeveloperUnlocked,
                    languageCode = cloudProfile.languageCode,
                    notifyDailyCase = cloudProfile.notifyDailyCase,
                    notifyLivesFull = cloudProfile.notifyLivesFull,
                    notifyStreakEnding = cloudProfile.notifyStreakEnding,
                    lastHqSectionIndex = localSnap.settings.lastHqSectionIndex,
                    musicVolume = cloudProfile.musicVolume.toFloat().coerceIn(0f, 1f),
                    sfxVolume = cloudProfile.sfxVolume.toFloat().coerceIn(0f, 1f),
                    audioMuted = cloudProfile.audioMuted
                )
                settingsStore.saveSettings(restoredSettings)
                settingsStore.saveGuestState(normalized)
                settingsStore.setGuestModeActive(false)
                if (localSnap.guestState.pendingOfflineSync) {
                    repository.saveFullCloudState(uid, normalized, restoredSettings)
                }
                val (showOnboarding, showWhatsNew) = computeStartupModals(normalized, isActive = true)
                _uiState.update {
                    it.copy(
                        isAuthenticatedWithGoogle = true,
                        isGuestMode = false,
                        currentUserId = uid,
                        currentUserEmail = email,
                        player = normalized,
                        settings = restoredSettings,
                        activeErrorOverlay = null,
                        selectedLeaderboardRegion = normalized.region,
                        showFirstLaunchOnboarding = showOnboarding,
                        showWhatsNewPopup = showWhatsNew,
                        statusBanner = if (localSnap.guestState.pendingOfflineSync) "Progress synced." else it.statusBanner
                    )
                }
                audioEngine.updateSettings(
                    sound = restoredSettings.soundEnabled,
                    rain = restoredSettings.ambientRainEnabled,
                    isForeground = isForeground,
                    thunder = restoredSettings.thunderEnabled,
                    musicVol = restoredSettings.musicVolume,
                    sfxVol = restoredSettings.sfxVolume,
                    muted = restoredSettings.audioMuted
                )
                syncAudioTrackForCurrentState()
            } else {
                val basePlayer = normalizeMissionBuckets(
                    if (localSnap.guestModeActive) {
                        localSnap.guestState.copy(googleLinked = true, pendingOfflineSync = false)
                    } else {
                        val chosenName = displayName
                            ?.takeIf { it.isNotBlank() && !ProfanityFilter.containsBlockedWord(it) }
                            ?.take(24)
                            ?: localSnap.guestState.codename
                        localSnap.guestState.copy(
                            codename = chosenName,
                            googleLinked = true,
                            pendingOfflineSync = false
                        )
                    }
                )
                val (showOnboarding, showWhatsNew) = computeStartupModals(basePlayer, isActive = true)
                settingsStore.setGuestModeActive(false)
                settingsStore.saveGuestState(basePlayer)
                _uiState.update {
                    it.copy(
                        isAuthenticatedWithGoogle = true,
                        isGuestMode = false,
                        currentUserId = uid,
                        currentUserEmail = email,
                        player = basePlayer,
                        activeErrorOverlay = null,
                        selectedLeaderboardRegion = basePlayer.region,
                        showFirstLaunchOnboarding = showOnboarding,
                        showWhatsNewPopup = showWhatsNew
                    )
                }
                repository.saveFullCloudState(uid, basePlayer, localSnap.settings)
            }

            attachCloudListeners(uid)
        }
    }

    private fun attachCloudListeners(uid: String) {
        cloudListenersJob?.cancel()
        cloudListenersJob = viewModelScope.launch {
            launch {
                _uiState.update { it.copy(leaderboardLoading = true, leaderboardError = null) }
                repository.observeLeaderboard()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        _uiState.update {
                            it.copy(
                                leaderboardLoading = false,
                                leaderboardError = (fsErr ?: error).localizedMessage ?: "Our evidence room is down. Please try again soon."
                            )
                        }
                    }
                    .collect { entries ->
                        val p = _uiState.value.player
                        val regionalSorted = entries.filter {
                            it.region.equals(p.region, ignoreCase = true)
                        }
                        val regionIdx = regionalSorted.indexOfFirst { it.userId == uid }
                        var updatedPlayer = p
                        if (regionIdx >= 0) {
                            val rankPos = regionIdx + 1
                            if (p.highestRegionRank == 0 || rankPos < p.highestRegionRank) {
                                updatedPlayer = p.copy(highestRegionRank = rankPos)
                                persistPlayerState(updatedPlayer)
                            }
                        }
                        _uiState.update {
                            it.copy(
                                player = updatedPlayer,
                                leaderboard = entries,
                                leaderboardLoading = false,
                                leaderboardError = null
                            )
                        }
                    }
            }
            launch {
                repository.observeCustomCases(uid)
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        Log.w(TAG, "Custom cases stream error", fsErr ?: error)
                    }
                    .collect { cases ->
                        _uiState.update { it.copy(customCases = cases) }
                    }
            }
            launch {
                repository.observeCompletedChallenges(uid)
                    .catch { /* non-fatal */ }
                    .collect { completed ->
                        if (completed.isNotEmpty()) {
                            var curPlayer = _uiState.value.player
                            var coinsGained = 0
                            completed.forEach { doc ->
                                if (repository.markChallengeRewardClaimed(doc.id).isSuccess) {
                                    coinsGained += 40
                                }
                            }
                            if (coinsGained > 0) {
                                curPlayer = curPlayer.copy(
                                    coins = curPlayer.coins + coinsGained,
                                    totalCoinsEarned = curPlayer.totalCoinsEarned + coinsGained,
                                    challengesCompletedCount = curPlayer.challengesCompletedCount + completed.size
                                )
                                persistPlayerState(curPlayer)
                                triggerCollectBurst(CollectBurstType.COINS, coinsGained)
                                _uiState.update {
                                    it.copy(
                                        player = curPlayer,
                                        statusBanner = "Friend completed your challenge! +$coinsGained Coins earned!"
                                    )
                                }
                            }
                        }
                    }
            }
            launch {
                val myCode = _uiState.value.player.playerCode
                repository.observeUnclaimedReferrals(myCode)
                    .catch { /* non-fatal */ }
                    .collect { refs ->
                        if (refs.isNotEmpty()) {
                            var curPlayer = _uiState.value.player
                            var coinsAdded = 0
                            var diamondsAdded = 0
                            var countAdded = 0
                            refs.forEach { ref ->
                                if (repository.markReferralRewardGranted(ref.id).isSuccess) {
                                    coinsAdded += 100
                                    diamondsAdded += 1
                                    countAdded += 1
                                }
                            }
                            if (countAdded > 0) {
                                curPlayer = curPlayer.copy(
                                    coins = curPlayer.coins + coinsAdded,
                                    totalCoinsEarned = curPlayer.totalCoinsEarned + coinsAdded,
                                    diamonds = curPlayer.diamonds + diamondsAdded,
                                    referralCount = curPlayer.referralCount + countAdded
                                )
                                persistPlayerState(curPlayer)
                                triggerCollectBurst(CollectBurstType.COINS, coinsAdded)
                                _uiState.update {
                                    it.copy(
                                        player = curPlayer,
                                        statusBanner = "Referral Bonus! +$coinsAdded Coins & +$diamondsAdded Diamond!"
                                    )
                                }
                            }
                        }
                    }
            }
            launch {
                _uiState.update { it.copy(clansLoading = true) }
                repository.observeClans()
                    .catch { _uiState.update { it.copy(clansLoading = false) } }
                    .collect { clans ->
                        val myClan = clans.firstOrNull { c -> c.memberUids.contains(uid) }
                        val resolvedClanId = myClan?.id ?: ""
                        if (resolvedClanId != _uiState.value.player.clanId && resolvedClanId.isNotBlank()) {
                            val updatedP = _uiState.value.player.copy(clanId = resolvedClanId)
                            persistPlayerState(updatedP)
                            _uiState.update { it.copy(player = updatedP) }
                        }
                        attachClanChatListener(resolvedClanId)
                        _uiState.update { it.copy(clans = clans, clansLoading = false) }
                    }
            }
        }
        attachClanChatListener(_uiState.value.player.clanId)
    }

    private fun attachClanChatListener(clanId: String) {
        if (observedClanChatId == clanId && clanChatJob?.isActive == true) return
        observedClanChatId = clanId
        clanChatJob?.cancel()
        if (clanId.isBlank() || _uiState.value.currentUserId == null) {
            _uiState.update { it.copy(clanMessages = emptyList()) }
            return
        }
        clanChatJob = viewModelScope.launch {
            repository.observeClanMessages(clanId)
                .catch { /* non-fatal */ }
                .collect { msgs ->
                    _uiState.update { it.copy(clanMessages = msgs) }
                }
        }
    }

    // --- Network Error & Retry Handling ---

    fun showErrorOverlay(type: NoirErrorType) {
        _uiState.update { it.copy(activeErrorOverlay = type) }
    }

    fun dismissErrorOverlay() {
        _uiState.update { it.copy(activeErrorOverlay = null) }
    }

    fun retryFromErrorOverlay(onRetryOnlineAction: (() -> Unit)? = null) {
        val state = _uiState.value
        if (state.errorRetryCooldownSec > 0) return
        audioEngine.playClick()
        _uiState.update { it.copy(errorRetryCooldownSec = 3) }
        val status = networkMonitor.refresh()
        if (status == NetworkStatus.ONLINE) {
            _uiState.update { it.copy(activeErrorOverlay = null) }
            onRetryOnlineAction?.invoke()
            viewModelScope.launch { syncPendingOfflineProgressIfSignedIn() }
        } else {
            _uiState.update {
                it.copy(
                    networkStatus = status,
                    activeErrorOverlay = if (status == NetworkStatus.SLOW) NoirErrorType.SLOW_CONNECTION else NoirErrorType.NO_INTERNET
                )
            }
        }
    }

    fun playOfflineFromErrorOverlay() {
        audioEngine.playClick()
        _uiState.update {
            it.copy(
                activeErrorOverlay = null,
                statusBanner = "Playing in Offline Mode (10 Starter Cases + Daily Case cached)."
            )
        }
        if (!_uiState.value.isInActiveSession) {
            enterGuestMode()
        }
    }

    fun reportLoginFailed() {
        _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.LOGIN_FAILED) }
    }

    fun resumePausedCase() {
        audioEngine.playClick()
        _uiState.update { it.copy(round = it.round.copy(pausedForNetworkDrop = false)) }
        if (_uiState.value.currentScreen == AppScreen.CLUE_ROUND && _uiState.value.round.selectedOptionIndex == null) {
            startQuestionTimer()
        }
    }

    // --- Challenge Link Handling ---

    fun handleChallengeUrlOrCode(raw: String) {
        val parsed = ChallengeLinkCodec.parseUri(raw)
        if (parsed == null) {
            _uiState.update { it.copy(statusBanner = "Invalid Challenge link.") }
            return
        }
        _uiState.update { it.copy(pendingIncomingChallenge = parsed) }
    }

    fun dismissPendingChallenge() {
        _uiState.update { it.copy(pendingIncomingChallenge = null) }
    }

    fun acceptAndPlayChallenge() {
        val ch = _uiState.value.pendingIncomingChallenge ?: return
        val targetCase = _uiState.value.allCases.firstOrNull { it.id == ch.caseId } ?: _uiState.value.dailyCase
        if (!_uiState.value.isInActiveSession) {
            viewModelScope.launch {
                val guestId = settingsStore.ensureGuestIdentityInitialized()
                settingsStore.setGuestModeActive(true)
                val snap = settingsStore.snapshotFlow.first()
                val refreshed = normalizeMissionBuckets(applyLifeRefills(snap.guestState.copy(guestId = guestId)))
                _uiState.update {
                    it.copy(
                        isGuestMode = true,
                        player = refreshed,
                        pendingIncomingChallenge = null,
                        round = GameRoundState(activeCase = targetCase, activeChallenge = ch),
                        currentScreen = AppScreen.CASE_INTRO,
                        screenStack = listOf(AppScreen.HOME, AppScreen.CASE_INTRO)
                    )
                }
            }
        } else {
            _uiState.update { it.copy(pendingIncomingChallenge = null) }
            openCaseIntro(targetCase, isDaily = false, challenge = ch)
        }
    }

    fun createFriendChallengeLink(onLinkReady: (String) -> Unit) {
        val state = _uiState.value
        val round = state.round
        val activeCase = round.activeCase ?: return
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        val uid = state.currentUserId
        if (uid == null) {
            val url = ChallengeLinkCodec.buildShareUrl(
                challengeId = "local_${System.currentTimeMillis()}",
                caseId = activeCase.id,
                challengerUid = "guest",
                challengerName = state.player.codename,
                score = round.roundScore,
                timeSec = round.elapsedSeconds.coerceAtLeast(5),
                badgesLeft = round.badgesRemaining
            )
            _uiState.update { it.copy(latestChallengeUrl = url) }
            onLinkReady(url)
            return
        }
        viewModelScope.launch {
            val res = repository.createChallengeRecord(
                challengerUid = uid,
                challengerName = state.player.codename,
                caseId = activeCase.id,
                score = round.roundScore,
                timeSec = round.elapsedSeconds.coerceAtLeast(5),
                badgesLeft = round.badgesRemaining
            )
            val id = res.getOrNull() ?: "local_${System.currentTimeMillis()}"
            val url = ChallengeLinkCodec.buildShareUrl(
                challengeId = id,
                caseId = activeCase.id,
                challengerUid = uid,
                challengerName = state.player.codename,
                score = round.roundScore,
                timeSec = round.elapsedSeconds.coerceAtLeast(5),
                badgesLeft = round.badgesRemaining
            )
            _uiState.update { it.copy(latestChallengeUrl = url) }
            onLinkReady(url)
        }
    }

    // --- Referral ---

    fun redeemReferralCode(rawCode: String) {
        val clean = rawCode.trim().uppercase(Locale.US)
        val state = _uiState.value
        if (state.player.referredByCode.isNotBlank()) {
            _uiState.update { it.copy(statusBanner = "Referral code already redeemed on this account.") }
            return
        }
        if (clean.length < 4 || clean == state.player.playerCode.uppercase(Locale.US)) {
            _uiState.update { it.copy(statusBanner = "Enter a valid friend's invite code.") }
            return
        }
        if (!runSingleFlight("redeem_ref_$clean")) return

        viewModelScope.launch {
            try {
                val uid = state.currentUserId
                if (uid != null && state.networkStatus == NetworkStatus.ONLINE) {
                    repository.submitReferralClaim(uid, clean)
                }
                val bonusCoins = awardCoinsWithOfflineCap(100, state.player)
                val updated = state.player.copy(
                    coins = state.player.coins + bonusCoins,
                    totalCoinsEarned = state.player.totalCoinsEarned + bonusCoins,
                    diamonds = state.player.diamonds + 1,
                    referredByCode = clean,
                    pendingOfflineSync = state.player.pendingOfflineSync || state.networkStatus != NetworkStatus.ONLINE
                )
                persistPlayerState(updated)
                audioEngine.playVictory()
                triggerCollectBurst(CollectBurstType.COINS, bonusCoins)
                _uiState.update {
                    it.copy(
                        player = updated,
                        statusBanner = "Invite redeemed! +$bonusCoins Coins & +1 Diamond!"
                    )
                }
            } finally {
                activeTransactions.remove("redeem_ref_$clean")
            }
        }
    }

    // --- Auth / Session ---

    fun resolveLinkConflict(loadCloud: Boolean) {
        val conflict = _uiState.value.linkConflict ?: return
        viewModelScope.launch {
            if (loadCloud) {
                val restored = normalizeMissionBuckets(applyLifeRefills(conflict.cloudState.copy(googleLinked = true)))
                settingsStore.saveSettings(conflict.cloudSettings)
                settingsStore.saveGuestState(restored)
                settingsStore.setGuestModeActive(false)
                _uiState.update {
                    it.copy(
                        player = restored,
                        settings = conflict.cloudSettings,
                        linkConflict = null,
                        selectedLeaderboardRegion = restored.region,
                        statusBanner = "Cloud save restored!"
                    )
                }
                audioEngine.updateSettings(
                    sound = conflict.cloudSettings.soundEnabled,
                    rain = conflict.cloudSettings.ambientRainEnabled,
                    isForeground = isForeground,
                    thunder = conflict.cloudSettings.thunderEnabled,
                    musicVol = conflict.cloudSettings.musicVolume,
                    sfxVol = conflict.cloudSettings.sfxVolume,
                    muted = conflict.cloudSettings.audioMuted
                )
                syncAudioTrackForCurrentState()
            } else {
                val keepState = normalizeMissionBuckets(conflict.deviceState.copy(googleLinked = true, pendingOfflineSync = false))
                val settings = _uiState.value.settings
                settingsStore.saveGuestState(keepState)
                settingsStore.setGuestModeActive(false)
                repository.saveFullCloudState(conflict.uid, keepState, settings)
                _uiState.update {
                    it.copy(
                        player = keepState,
                        linkConflict = null,
                        selectedLeaderboardRegion = keepState.region,
                        statusBanner = "Device progress synced to Google account!"
                    )
                }
            }
        }
    }

    fun enterGuestMode() {
        audioEngine.playClick()
        viewModelScope.launch {
            val guestId = settingsStore.ensureGuestIdentityInitialized()
            settingsStore.setGuestModeActive(true)
            val snap = settingsStore.snapshotFlow.first()
            val refreshed = normalizeMissionBuckets(applyLifeRefills(snap.guestState.copy(guestId = guestId)))
            val (showOnboarding, showWhatsNew) = computeStartupModals(refreshed, isActive = true)
            _uiState.update {
                it.copy(
                    isGuestMode = true,
                    player = refreshed,
                    activeErrorOverlay = null,
                    selectedLeaderboardRegion = refreshed.region,
                    showFirstLaunchOnboarding = showOnboarding,
                    showWhatsNewPopup = showWhatsNew,
                    currentScreen = AppScreen.HOME,
                    screenStack = listOf(AppScreen.HOME)
                )
            }
            syncAudioTrackForCurrentState()
        }
    }

    fun setShowLoginPrivacyPolicy(show: Boolean) {
        audioEngine.playClick()
        _uiState.update { it.copy(showLoginPrivacyPolicy = show) }
    }

    fun setShowFacebookSetupDialog(show: Boolean) {
        audioEngine.playClick()
        _uiState.update { it.copy(showFacebookSetupDialog = show) }
    }

    fun dismissSeasonSummary() {
        audioEngine.playClick()
        _uiState.update { it.copy(seasonEndSummary = null) }
    }

    // --- Game Starting Info (Onboarding, What's New & Screen Help) ---

    private fun computeStartupModals(player: PlayerProfileState, isActive: Boolean): Pair<Boolean, Boolean> {
        if (!isActive) return false to false
        val isBrandNewPlayer = !player.hasSeenOnboarding && !player.tutorialCompleted && player.totalSolved == 0
        val showOnboarding = isBrandNewPlayer
        val showWhatsNew = !isBrandNewPlayer &&
            player.lastSeenAppVersion.isNotBlank() &&
            player.lastSeenAppVersion != CURRENT_APP_VERSION
        return showOnboarding to showWhatsNew
    }

    fun completeOnboarding(launchTutorial: Boolean) {
        audioEngine.playClick()
        val updated = _uiState.value.player.copy(
            hasSeenOnboarding = true,
            lastSeenAppVersion = CURRENT_APP_VERSION
        )
        persistPlayerState(updated)
        _uiState.update {
            it.copy(
                player = updated,
                showFirstLaunchOnboarding = false
            )
        }
        if (launchTutorial) {
            startTutorialCase(isReplay = false)
        }
    }

    fun openWhatsNew() {
        audioEngine.playClick()
        _uiState.update { it.copy(showWhatsNewPopup = true) }
    }

    fun dismissWhatsNew() {
        audioEngine.playClick()
        val updated = _uiState.value.player.copy(
            hasSeenOnboarding = true,
            lastSeenAppVersion = CURRENT_APP_VERSION
        )
        persistPlayerState(updated)
        _uiState.update {
            it.copy(
                player = updated,
                showWhatsNewPopup = false
            )
        }
    }

    fun openScreenHelp(screen: AppScreen) {
        audioEngine.playClick()
        _uiState.update { it.copy(activeHelpScreen = screen) }
    }

    fun dismissScreenHelp() {
        audioEngine.playClick()
        _uiState.update { it.copy(activeHelpScreen = null) }
    }

    fun dismissLevelUpDialog() {
        audioEngine.playClick()
        _uiState.update { it.copy(levelUpEvent = null) }
    }

    fun toggleAudioMute() {
        val cur = _uiState.value.settings
        updateSettings { it.copy(audioMuted = !cur.audioMuted) }
    }

    fun setMusicVolume(volume: Float) {
        updateSettings { it.copy(musicVolume = volume.coerceIn(0f, 1f)) }
    }

    fun setSfxVolume(volume: Float) {
        updateSettings { it.copy(sfxVolume = volume.coerceIn(0f, 1f)) }
    }

    private fun syncAudioTrackForCurrentState() {
        val s = _uiState.value
        val track = if (!s.isInActiveSession || s.isInitializing) {
            NoirMusicTrack.NONE
        } else {
            when (s.currentScreen) {
                AppScreen.CASE_INTRO, AppScreen.CLUE_ROUND, AppScreen.ACCUSATION -> NoirMusicTrack.TENSE_CASE
                AppScreen.SHOP -> NoirMusicTrack.PAWN_SHOP
                AppScreen.RESULT -> NoirMusicTrack.NONE
                else -> NoirMusicTrack.CALM_OFFICE
            }
        }
        audioEngine.setMusicTrack(track, isForeground)
    }

    // --- Navigation ---

    fun navigateTo(screen: AppScreen) {
        val state = _uiState.value
        if (!state.isScreenUnlocked(screen)) {
            audioEngine.playError()
            val req = state.requiredLevelFor(screen)
            _uiState.update {
                it.copy(statusBanner = "Unlocks at Detective Level $req — solve cases to earn XP!")
            }
            return
        }
        audioEngine.playClick()
        _uiState.update { st ->
            if (st.currentScreen == screen) st
            else st.copy(
                currentScreen = screen,
                screenStack = st.screenStack + screen
            )
        }
        syncAudioTrackForCurrentState()
    }

    fun navigateBack() {
        audioEngine.playClick()
        timerJob?.cancel()
        _uiState.update { state ->
            if (state.screenStack.size <= 1) {
                state.copy(currentScreen = AppScreen.HOME, screenStack = listOf(AppScreen.HOME))
            } else {
                val trimmed = state.screenStack.dropLast(1)
                state.copy(currentScreen = trimmed.last(), screenStack = trimmed)
            }
        }
        syncAudioTrackForCurrentState()
    }

    fun navigateHome() {
        audioEngine.playClick()
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.HOME,
                screenStack = listOf(AppScreen.HOME)
            )
        }
        syncAudioTrackForCurrentState()
    }

    fun openShopTab(tabIndex: Int) {
        audioEngine.playClick()
        _uiState.update { state ->
            state.copy(
                shopInitialTab = tabIndex.coerceIn(0, 3),
                currentScreen = AppScreen.SHOP,
                screenStack = if (state.currentScreen == AppScreen.SHOP) state.screenStack else state.screenStack + AppScreen.SHOP
            )
        }
        syncAudioTrackForCurrentState()
    }

    fun setLastHqSection(index: Int) {
        val safe = index.coerceIn(0, 5)
        updateSettings { it.copy(lastHqSectionIndex = safe) }
    }

    fun setAppLanguage(language: AppLanguage) {
        updateSettings { it.copy(languageCode = language.code) }
        _uiState.update { it.copy(statusBanner = "Language set to ${language.displayName}") }
    }

    fun startTutorialCase(isReplay: Boolean = false) {
        openCaseIntro(
            mysteryCase = StarterCases.tutorialCase,
            isDaily = false,
            challenge = null,
            isPractice = true,
            isTutorial = true,
            storyChapterNumber = null
        )
    }

    fun startPracticeCase(mysteryCase: MysteryCase) {
        openCaseIntro(
            mysteryCase = mysteryCase,
            isDaily = false,
            challenge = null,
            isPractice = true,
            isTutorial = false,
            storyChapterNumber = null
        )
    }

    fun startStoryChapter(chapter: StoryChapter) {
        val unlockedLimit = _uiState.value.player.storyChaptersSolved + 1
        if (chapter.chapterNumber > unlockedLimit) {
            _uiState.update { it.copy(statusBanner = "Solve Chapter ${chapter.chapterNumber - 1} first to unlock this chapter!") }
            return
        }
        openCaseIntro(
            mysteryCase = chapter.mysteryCase,
            isDaily = false,
            challenge = null,
            isPractice = false,
            isTutorial = false,
            storyChapterNumber = chapter.chapterNumber
        )
    }

    // --- Gameplay Flow ---

    fun openCaseIntro(
        mysteryCase: MysteryCase,
        isDaily: Boolean,
        challenge: IncomingChallenge? = null,
        isPractice: Boolean = false,
        isTutorial: Boolean = false,
        storyChapterNumber: Int? = null
    ) {
        audioEngine.playClick()
        val state = _uiState.value
        val nowMs = System.currentTimeMillis()
        if (!state.player.isPackAccessible(mysteryCase.pack) && !isDaily && challenge == null && !isPractice && !isTutorial && storyChapterNumber == null) {
            _uiState.update {
                it.copy(
                    statusBanner = "Unlock ${mysteryCase.pack.title} in the Shop first!",
                    shopInitialTab = 3,
                    currentScreen = AppScreen.SHOP,
                    screenStack = it.screenStack + AppScreen.SHOP
                )
            }
            return
        }
        val playerRefilled = applyLifeRefills(state.player, nowMs)
        if (!isPractice && !isTutorial && playerRefilled.lives <= 0 && !playerRefilled.hasUnlimitedLives(nowMs)) {
            _uiState.update {
                it.copy(
                    player = playerRefilled,
                    showOutOfLivesDialog = true
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                player = playerRefilled,
                round = GameRoundState(
                    activeCase = mysteryCase,
                    isDailyCase = isDaily,
                    isPracticeMode = isPractice,
                    isTutorial = isTutorial,
                    storyChapterNumber = storyChapterNumber,
                    activeChallenge = challenge
                ),
                currentScreen = AppScreen.CASE_INTRO,
                screenStack = it.screenStack + AppScreen.CASE_INTRO
            )
        }
        syncAudioTrackForCurrentState()
    }

    fun startClueRound() {
        audioEngine.playClick()
        val state = _uiState.value
        val nowMs = System.currentTimeMillis()
        val refilled = applyLifeRefills(state.player, nowMs)
        val noLifeCost = state.round.isPracticeMode || state.round.isTutorial
        if (!noLifeCost && refilled.lives <= 0 && !refilled.hasUnlimitedLives(nowMs)) {
            _uiState.update { it.copy(player = refilled, showOutOfLivesDialog = true) }
            return
        }

        val updatedPlayer = if (noLifeCost || refilled.hasUnlimitedLives(nowMs)) {
            refilled
        } else {
            val nextLives = (refilled.lives - 1).coerceAtLeast(0)
            val anchor = if (refilled.lives == 5) nowMs else refilled.lastLifeRefillEpochMs
            refilled.copy(lives = nextLives, lastLifeRefillEpochMs = anchor)
        }
        persistPlayerState(updatedPlayer)

        _uiState.update {
            it.copy(
                player = updatedPlayer,
                round = it.round.copy(
                    questionIndex = 0,
                    badgesRemaining = 3,
                    lastCrackedBadgeIndex = null,
                    timeLeftSec = QUESTION_TIMER_SEC,
                    eliminatedSuspectIndices = emptySet(),
                    lastStampedSuspectIndex = null,
                    revealedClues = emptyList(),
                    freeHintUsedThisCase = false,
                    usedAnyHintOrPowerup = false,
                    eliminatedOptionIndices = emptySet(),
                    selectedOptionIndex = null,
                    lastAnswerCorrect = null,
                    roundScore = 0,
                    elapsedSeconds = 0,
                    pausedForNetworkDrop = false,
                    solved = null,
                    rpDelta = 0,
                    xpEarned = 0,
                    rankUpTo = null,
                    headToHead = null
                ),
                currentScreen = AppScreen.CLUE_ROUND,
                screenStack = it.screenStack + AppScreen.CLUE_ROUND
            )
        }
        syncAudioTrackForCurrentState()
        startQuestionTimer()
    }

    private fun startQuestionTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val round = _uiState.value.round
                if (_uiState.value.currentScreen != AppScreen.CLUE_ROUND) break
                if (round.selectedOptionIndex != null || round.pausedForNetworkDrop) continue
                val nextTime = round.timeLeftSec - 1
                if (nextTime <= 0) {
                    handleWrongOrTimeout(selectedIdx = -1)
                    break
                } else {
                    _uiState.update {
                        it.copy(
                            round = it.round.copy(
                                timeLeftSec = nextTime,
                                elapsedSeconds = it.round.elapsedSeconds + 1
                            )
                        )
                    }
                }
            }
        }
    }

    fun submitAnswer(optionIndex: Int) {
        val round = _uiState.value.round
        val activeCase = round.activeCase ?: return
        if (round.selectedOptionIndex != null || round.pausedForNetworkDrop) return
        if (round.eliminatedOptionIndices.contains(optionIndex)) return
        val question = activeCase.questions.getOrNull(round.questionIndex) ?: return

        timerJob?.cancel()
        if (optionIndex == question.correctIndex) {
            audioEngine.playCorrect()
            val candidates = (0..3).filter {
                it != activeCase.culpritIndex && !round.eliminatedSuspectIndices.contains(it)
            }
            val stampedIdx = candidates.firstOrNull()
            if (stampedIdx != null) {
                viewModelScope.launch {
                    delay(220L)
                    audioEngine.playStamp(withVibration = true)
                }
            }
            val newEliminated = if (stampedIdx != null) {
                round.eliminatedSuspectIndices + stampedIdx
            } else round.eliminatedSuspectIndices
            val speedPoints = 120 + round.timeLeftSec * 12

            _uiState.update {
                it.copy(
                    round = it.round.copy(
                        selectedOptionIndex = optionIndex,
                        lastAnswerCorrect = true,
                        eliminatedSuspectIndices = newEliminated,
                        lastStampedSuspectIndex = stampedIdx,
                        revealedClues = it.round.revealedClues + question.revealedClue,
                        roundScore = it.round.roundScore + speedPoints
                    )
                )
            }

            viewModelScope.launch {
                delay(1250L)
                advanceAfterQuestion()
            }
        } else {
            handleWrongOrTimeout(optionIndex)
        }
    }

    private fun handleWrongOrTimeout(selectedIdx: Int) {
        audioEngine.playWrong()
        val round = _uiState.value.round
        if (round.isTutorial) {
            // Guided tutorial never fails the player: show a gentle nudge and let them retry
            _uiState.update {
                it.copy(
                    round = it.round.copy(
                        selectedOptionIndex = null,
                        lastAnswerCorrect = false,
                        timeLeftSec = QUESTION_TIMER_SEC,
                        wrongShakeNonce = it.round.wrongShakeNonce + 1
                    ),
                    statusBanner = "Follow the highlighted gold clue button, Detective!"
                )
            }
            if (selectedIdx == -1) {
                startQuestionTimer()
            }
            return
        }
        val nextBadges = (round.badgesRemaining - 1).coerceAtLeast(0)
        val crackedIdx = nextBadges
        _uiState.update {
            it.copy(
                round = it.round.copy(
                    selectedOptionIndex = selectedIdx,
                    lastAnswerCorrect = false,
                    badgesRemaining = nextBadges,
                    lastCrackedBadgeIndex = crackedIdx,
                    wrongShakeNonce = it.round.wrongShakeNonce + 1
                )
            )
        }

        viewModelScope.launch {
            delay(1150L)
            if (nextBadges <= 0) {
                finalizeCase(solved = false)
            } else {
                advanceAfterQuestion()
            }
        }
    }

    private fun advanceAfterQuestion() {
        val round = _uiState.value.round
        val activeCase = round.activeCase ?: return
        val nextQ = round.questionIndex + 1
        if (nextQ >= activeCase.questions.size) {
            _uiState.update {
                it.copy(
                    round = it.round.copy(
                        selectedOptionIndex = null,
                        lastAnswerCorrect = null,
                        lastStampedSuspectIndex = null
                    ),
                    currentScreen = AppScreen.ACCUSATION,
                    screenStack = it.screenStack + AppScreen.ACCUSATION
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    round = it.round.copy(
                        questionIndex = nextQ,
                        timeLeftSec = QUESTION_TIMER_SEC,
                        eliminatedOptionIndices = emptySet(),
                        selectedOptionIndex = null,
                        lastAnswerCorrect = null,
                        lastStampedSuspectIndex = null
                    )
                )
            }
            startQuestionTimer()
        }
    }

    fun useHintPowerup() {
        val state = _uiState.value
        val round = state.round
        val activeCase = round.activeCase ?: return
        if (round.selectedOptionIndex != null || round.eliminatedOptionIndices.isNotEmpty() || round.pausedForNetworkDrop) return
        val q = activeCase.questions.getOrNull(round.questionIndex) ?: return

        val wrongOptions = (0..3).filter { it != q.correctIndex }.shuffled().take(2).toSet()
        if (!round.freeHintUsedThisCase) {
            audioEngine.playClick()
            _uiState.update {
                it.copy(
                    round = it.round.copy(
                        freeHintUsedThisCase = true,
                        usedAnyHintOrPowerup = true,
                        eliminatedOptionIndices = wrongOptions
                    )
                )
            }
        } else if (state.player.freeHintTokens > 0) {
            audioEngine.playClick()
            val updated = state.player.copy(freeHintTokens = state.player.freeHintTokens - 1)
            persistPlayerState(updated)
            _uiState.update {
                it.copy(
                    player = updated,
                    round = it.round.copy(usedAnyHintOrPowerup = true, eliminatedOptionIndices = wrongOptions)
                )
            }
        } else if (state.player.coins >= HINT_COIN_COST) {
            audioEngine.playClick()
            val updated = state.player.copy(coins = state.player.coins - HINT_COIN_COST)
            persistPlayerState(updated)
            _uiState.update {
                it.copy(
                    player = updated,
                    round = it.round.copy(usedAnyHintOrPowerup = true, eliminatedOptionIndices = wrongOptions)
                )
            }
        } else {
            _uiState.update { it.copy(statusBanner = "Need $HINT_COIN_COST coins for an extra Hint!") }
        }
    }

    fun useExtraTimePowerup() {
        val state = _uiState.value
        if (state.round.selectedOptionIndex != null || state.round.pausedForNetworkDrop) return
        if (state.player.coins < EXTRA_TIME_COIN_COST) {
            _uiState.update { it.copy(statusBanner = "Need $EXTRA_TIME_COIN_COST coins for +10s!") }
            return
        }
        audioEngine.playClick()
        val updated = state.player.copy(coins = state.player.coins - EXTRA_TIME_COIN_COST)
        persistPlayerState(updated)
        _uiState.update {
            it.copy(
                player = updated,
                round = it.round.copy(
                    usedAnyHintOrPowerup = true,
                    timeLeftSec = (it.round.timeLeftSec + 10).coerceAtMost(35)
                )
            )
        }
    }

    fun useSkipQuestionPowerup() {
        val state = _uiState.value
        if (state.round.selectedOptionIndex != null || state.round.pausedForNetworkDrop) return
        if (state.player.coins < SKIP_QUESTION_COIN_COST) {
            _uiState.update { it.copy(statusBanner = "Need $SKIP_QUESTION_COIN_COST coins to skip!") }
            return
        }
        timerJob?.cancel()
        audioEngine.playClick()
        val updated = state.player.copy(coins = state.player.coins - SKIP_QUESTION_COIN_COST)
        persistPlayerState(updated)
        _uiState.update {
            it.copy(
                player = updated,
                round = it.round.copy(usedAnyHintOrPowerup = true)
            )
        }
        advanceAfterQuestion()
    }

    fun accuseSuspect(suspectIndex: Int) {
        val round = _uiState.value.round
        val activeCase = round.activeCase ?: return
        if (round.isTutorial && suspectIndex != activeCase.culpritIndex) {
            _uiState.update {
                it.copy(
                    round = it.round.copy(wrongShakeNonce = it.round.wrongShakeNonce + 1),
                    statusBanner = "Check the uncovered clues — tap ${activeCase.suspects[activeCase.culpritIndex].name}!"
                )
            }
            return
        }
        val solved = suspectIndex == activeCase.culpritIndex
        finalizeCase(solved = solved)
    }

    private fun awardCoinsWithOfflineCap(rawCoins: Int, player: PlayerProfileState): Int {
        if (rawCoins <= 0) return 0
        if (_uiState.value.networkStatus != NetworkStatus.OFFLINE) return rawCoins
        val todayIso = LocalDate.now().toString()
        val used = if (player.offlineCoinsDate == todayIso) player.offlineCoinsToday else 0
        val remaining = (OFFLINE_DAILY_COIN_CAP - used).coerceAtLeast(0)
        return rawCoins.coerceAtMost(remaining)
    }

    private fun finalizeCase(solved: Boolean) {
        timerJob?.cancel()
        val state = _uiState.value
        val round = state.round
        val activeCase = round.activeCase ?: return
        val nowMs = System.currentTimeMillis()
        val today = LocalDate.now()
        val todayIso = today.toString()
        val yesterdayIso = today.minusDays(1).toString()
        val weekKey = repository.currentWeekKey(today)
        val isOffline = state.networkStatus == NetworkStatus.OFFLINE

        val prevPlayer = normalizeMissionBuckets(applyLifeRefills(state.player, nowMs), today)
        val oldRank = prevPlayer.rank
        val solveSec = round.elapsedSeconds.coerceIn(5, 3600)

        // Practice / Tutorial rounds never cost lives or penalize RP/streaks
        if (round.isPracticeMode || round.isTutorial) {
            val effectiveSolved = if (round.isTutorial) true else solved
            if (effectiveSolved) audioEngine.playVictory() else {
                audioEngine.playStamp(withVibration = true)
                audioEngine.playWrong()
            }
            val isFirstTutorialClear = round.isTutorial && !prevPlayer.tutorialCompleted
            val tutorialCoins = if (isFirstTutorialClear) awardCoinsWithOfflineCap(100, prevPlayer) else 0
            val tutorialHints = if (isFirstTutorialClear) 1 else 0
            val tutorialLives = if (isFirstTutorialClear) (prevPlayer.lives + 10).coerceAtMost(15) else prevPlayer.lives
            val practiceXp = if (isFirstTutorialClear) 100 else if (effectiveSolved) 25 else 5
            val passXpAdd = if (effectiveSolved) 15 else 5
            val updatedPlayer = prevPlayer.copy(
                lives = tutorialLives,
                coins = prevPlayer.coins + tutorialCoins,
                totalCoinsEarned = prevPlayer.totalCoinsEarned + tutorialCoins,
                freeHintTokens = prevPlayer.freeHintTokens + tutorialHints,
                xp = prevPlayer.xp + practiceXp,
                seasonPassXp = prevPlayer.seasonPassXp + passXpAdd,
                tutorialCompleted = prevPlayer.tutorialCompleted || round.isTutorial,
                hasSeenOnboarding = prevPlayer.hasSeenOnboarding || round.isTutorial,
                lastSeenAppVersion = prevPlayer.lastSeenAppVersion.ifBlank { CURRENT_APP_VERSION },
                pendingOfflineSync = prevPlayer.pendingOfflineSync || isOffline
            )
            persistPlayerState(updatedPlayer)
            val leveledUpTo = if (updatedPlayer.level > prevPlayer.level) updatedPlayer.level else null
            if (leveledUpTo != null) audioEngine.playLevelUp()
            if (tutorialCoins > 0) {
                triggerCollectBurst(CollectBurstType.COINS, tutorialCoins)
            } else {
                triggerCollectBurst(CollectBurstType.XP, practiceXp)
            }
            _uiState.update {
                it.copy(
                    player = updatedPlayer,
                    levelUpEvent = leveledUpTo ?: it.levelUpEvent,
                    round = it.round.copy(
                        solved = effectiveSolved,
                        roundScore = if (effectiveSolved) round.roundScore else 0,
                        coinsEarned = tutorialCoins,
                        diamondsEarned = 0,
                        streakBonusCoins = 0,
                        rpDelta = 0,
                        xpEarned = practiceXp,
                        rankUpTo = null,
                        headToHead = null,
                        tutorialWelcomeRewardGranted = isFirstTutorialClear
                    ),
                    statusBanner = when {
                        isFirstTutorialClear -> "Welcome Reward: +$tutorialCoins Coins, +1 Hint & +10 Free Lives!"
                        round.isTutorial -> "Guided tutorial complete!"
                        else -> "Practice Round complete (No lives or RP affected)."
                    },
                    currentScreen = AppScreen.RESULT,
                    screenStack = it.screenStack + AppScreen.RESULT
                )
            }
            syncAudioTrackForCurrentState()
            return
        }

        val nextCasesPlayed = maxOf(prevPlayer.casesPlayed, prevPlayer.totalSolved) + 1

        if (solved) {
            audioEngine.playVictory()
            val speedBonus = ((100 - round.elapsedSeconds).coerceIn(0, 80) / 4)
            val badgeBonus = round.badgesRemaining * 8
            val baseCoins = (10 + speedBonus + badgeBonus).coerceIn(10, 50)

            var newStreak = prevPlayer.streakCount
            var newLastDaily = prevPlayer.lastDailySolvedDate
            var streakMilestoneCoins = 0
            if (round.isDailyCase) {
                when (newLastDaily) {
                    todayIso -> Unit
                    yesterdayIso -> {
                        newStreak += 1
                        newLastDaily = todayIso
                    }
                    else -> {
                        newStreak = 1
                        newLastDaily = todayIso
                    }
                }
                streakMilestoneCoins = when (newStreak) {
                    3 -> 50
                    7 -> 120
                    14 -> 250
                    30 -> 600
                    else -> 0
                }
            }

            // Story Mode first-time chapter completion rewards
            val chNum = round.storyChapterNumber
            val isNewStoryClear = chNum != null && chNum > prevPlayer.storyChaptersSolved
            val storyChapterDef = chNum?.let { n -> StarterCases.storyChapters.firstOrNull { it.chapterNumber == n } }
            val storyCoins = if (isNewStoryClear && storyChapterDef != null) storyChapterDef.rewardCoins else 0
            val storyDiamonds = if (isNewStoryClear && storyChapterDef != null) storyChapterDef.rewardDiamonds else 0
            val nextStoryChapters = if (chNum != null) maxOf(prevPlayer.storyChaptersSolved, chNum) else prevPlayer.storyChaptersSolved

            val rpGain = (45 + speedBonus + round.badgesRemaining * 10).coerceIn(35, 100)
            val nextRp = (prevPlayer.rankPoints + rpGain).coerceAtMost(100000)
            val xpGain = 50 + round.badgesRemaining * 15
            val passXpGain = 40 + (if (round.isDailyCase) 15 else 0)
            val newRank = DetectiveRank.fromRp(nextRp)
            val didRankUp = newRank.ordinal > oldRank.ordinal
            val rankUpDiamonds = (if (didRankUp) 15 else 0) + storyDiamonds
            val rankUpBonusCoins = if (didRankUp) 50 else 0

            val finalScore = (round.roundScore + round.badgesRemaining * 150 + 250).coerceAtMost(2400)
            val sameWeek = prevPlayer.weeklyWeekKey == weekKey
            val newWeeklySolved = (if (sameWeek) prevPlayer.weeklySolved else 0) + 1
            val newWeeklyScore = (if (sameWeek) prevPlayer.weeklyScore else 0) + finalScore

            // Head-to-Head Challenge Resolution
            val h2h = round.activeChallenge?.let { ch ->
                val playerBetter = finalScore > ch.challengerScore ||
                    (finalScore == ch.challengerScore && solveSec < ch.challengerTimeSec)
                val tie = finalScore == ch.challengerScore && solveSec == ch.challengerTimeSec
                val bonus = if (playerBetter) 50 else if (tie) 25 else 15
                HeadToHeadResult(
                    challengerName = ch.challengerName,
                    challengerScore = ch.challengerScore,
                    challengerTimeSec = ch.challengerTimeSec,
                    challengerBadgesLeft = ch.challengerBadgesLeft,
                    playerScore = finalScore,
                    playerTimeSec = solveSec,
                    playerBadgesLeft = round.badgesRemaining,
                    playerWon = playerBetter,
                    isTie = tie,
                    bonusCoins = bonus
                )
            }
            if (h2h != null && round.activeChallenge.challengeId.isNotBlank() && state.currentUserId != null && !isOffline) {
                viewModelScope.launch {
                    repository.completeChallengeRecord(
                        challengeId = round.activeChallenge.challengeId,
                        responderUid = state.currentUserId,
                        responderCodename = prevPlayer.codename,
                        responderScore = finalScore,
                        responderTimeSec = solveSec,
                        responderBadgesLeft = round.badgesRemaining
                    )
                }
            }

            if (prevPlayer.clanId.isNotBlank() && state.currentUserId != null && !isOffline) {
                viewModelScope.launch {
                    repository.incrementClanProgress(prevPlayer.clanId, rpGain)
                }
            }

            val rawRoundCoins = baseCoins + streakMilestoneCoins + rankUpBonusCoins + storyCoins + (h2h?.bonusCoins ?: 0)
            val grantedCoins = awardCoinsWithOfflineCap(rawRoundCoins, prevPlayer)
            val nextOfflineUsed = if (isOffline) {
                ((if (prevPlayer.offlineCoinsDate == todayIso) prevPlayer.offlineCoinsToday else 0) + grantedCoins)
                    .coerceAtMost(OFFLINE_DAILY_COIN_CAP)
            } else prevPlayer.offlineCoinsToday

            val refundedLives = if (prevPlayer.hasUnlimitedLives(nowMs)) {
                prevPlayer.lives
            } else {
                (prevPlayer.lives + 1).coerceAtMost(5)
            }

            val updatedSolvedIds = if (prevPlayer.solvedCaseIds.contains(activeCase.id)) {
                prevPlayer.solvedCaseIds
            } else {
                (prevPlayer.solvedCaseIds + activeCase.id).takeLast(200)
            }

            // Update Missions Progress
            val nextWinStreakInRow = prevPlayer.winStreakInRow + 1
            val dailyMap = prevPlayer.dailyMissionProgress.toMutableMap()
            dailyMap["d_solve_3"] = (dailyMap["d_solve_3"] ?: 0) + 1
            if (round.badgesRemaining == 3) {
                dailyMap["d_no_badge_lost"] = (dailyMap["d_no_badge_lost"] ?: 0) + 1
            }
            if (solveSec < 90) {
                dailyMap["d_under_90"] = (dailyMap["d_under_90"] ?: 0) + 1
            }
            if (!round.usedAnyHintOrPowerup) {
                dailyMap["d_zero_hints"] = (dailyMap["d_zero_hints"] ?: 0) + 1
            }

            val weeklyMap = prevPlayer.weeklyMissionProgress.toMutableMap()
            weeklyMap["w_solve_15"] = (weeklyMap["w_solve_15"] ?: 0) + 1
            weeklyMap["w_streak_5"] = maxOf(weeklyMap["w_streak_5"] ?: 0, newStreak)
            weeklyMap["w_win_streak_5"] = maxOf(weeklyMap["w_win_streak_5"] ?: 0, nextWinStreakInRow)

            val updatedPlayer = prevPlayer.copy(
                lives = refundedLives,
                coins = prevPlayer.coins + grantedCoins,
                diamonds = prevPlayer.diamonds + rankUpDiamonds,
                totalCoinsEarned = prevPlayer.totalCoinsEarned + grantedCoins,
                offlineCoinsDate = todayIso,
                offlineCoinsToday = nextOfflineUsed,
                pendingOfflineSync = prevPlayer.pendingOfflineSync || isOffline,
                rankPoints = nextRp,
                xp = prevPlayer.xp + xpGain,
                seasonPassXp = prevPlayer.seasonPassXp + passXpGain,
                storyChaptersSolved = nextStoryChapters,
                streakCount = newStreak,
                bestStreak = maxOf(prevPlayer.bestStreak, newStreak),
                lastDailySolvedDate = newLastDaily,
                totalSolved = prevPlayer.totalSolved + 1,
                casesPlayed = nextCasesPlayed,
                fastestSolveSec = if (prevPlayer.fastestSolveSec <= 0) solveSec else minOf(prevPlayer.fastestSolveSec, solveSec),
                totalScore = prevPlayer.totalScore + finalScore,
                weeklySolved = newWeeklySolved,
                weeklyScore = newWeeklyScore,
                weeklyWeekKey = weekKey,
                solvedCaseIds = updatedSolvedIds,
                badgesEarned = prevPlayer.badgesEarned + round.badgesRemaining,
                dailyMissionProgress = dailyMap,
                weeklyMissionProgress = weeklyMap,
                winStreakInRow = nextWinStreakInRow,
                perfectCasesCount = prevPlayer.perfectCasesCount + if (round.badgesRemaining == 3) 1 else 0,
                under90Count = prevPlayer.under90Count + if (solveSec < 90) 1 else 0,
                under60Count = prevPlayer.under60Count + if (solveSec < 60) 1 else 0,
                under40Count = prevPlayer.under40Count + if (solveSec < 40) 1 else 0,
                zeroHintWinsCount = prevPlayer.zeroHintWinsCount + if (!round.usedAnyHintOrPowerup) 1 else 0,
                challengesCompletedCount = prevPlayer.challengesCompletedCount + if (h2h != null) 1 else 0
            )
            persistPlayerState(updatedPlayer)
            val leveledUpTo = if (updatedPlayer.level > prevPlayer.level) updatedPlayer.level else null
            if (leveledUpTo != null) audioEngine.playLevelUp()
            triggerCollectBurst(CollectBurstType.COINS, grantedCoins)
            checkNewAchievementPopup(prevPlayer, updatedPlayer)

            _uiState.update {
                it.copy(
                    player = updatedPlayer,
                    levelUpEvent = leveledUpTo ?: it.levelUpEvent,
                    round = it.round.copy(
                        solved = true,
                        roundScore = finalScore,
                        coinsEarned = grantedCoins,
                        diamondsEarned = rankUpDiamonds,
                        streakBonusCoins = streakMilestoneCoins,
                        rpDelta = rpGain,
                        xpEarned = xpGain,
                        rankUpTo = if (didRankUp) newRank else null,
                        headToHead = h2h
                    ),
                    statusBanner = when {
                        isNewStoryClear -> "Story Chapter $chNum solved! +$storyCoins Coins & +$storyDiamonds Gems!"
                        isOffline && grantedCoins < rawRoundCoins -> "Offline daily coin cap (${OFFLINE_DAILY_COIN_CAP}/day) reached."
                        else -> it.statusBanner
                    },
                    currentScreen = AppScreen.RESULT,
                    screenStack = it.screenStack + AppScreen.RESULT
                )
            }
            syncAudioTrackForCurrentState()
        } else {
            audioEngine.playStamp(withVibration = true)
            audioEngine.playWrong()
            val rpLoss = 15
            val floorRp = if (oldRank.floorProtected) oldRank.minRp else 0
            val nextRp = (prevPlayer.rankPoints - rpLoss).coerceAtLeast(floorRp)
            val actualDelta = nextRp - prevPlayer.rankPoints
            val h2h = round.activeChallenge?.let { ch ->
                HeadToHeadResult(
                    challengerName = ch.challengerName,
                    challengerScore = ch.challengerScore,
                    challengerTimeSec = ch.challengerTimeSec,
                    challengerBadgesLeft = ch.challengerBadgesLeft,
                    playerScore = round.roundScore,
                    playerTimeSec = solveSec,
                    playerBadgesLeft = 0,
                    playerWon = false,
                    isTie = false,
                    bonusCoins = 0
                )
            }
            val updatedPlayer = prevPlayer.copy(
                rankPoints = nextRp,
                xp = prevPlayer.xp + 15,
                seasonPassXp = prevPlayer.seasonPassXp + 10,
                casesPlayed = nextCasesPlayed,
                winStreakInRow = 0,
                pendingOfflineSync = prevPlayer.pendingOfflineSync || isOffline
            )
            persistPlayerState(updatedPlayer)
            _uiState.update {
                it.copy(
                    player = updatedPlayer,
                    round = it.round.copy(
                        solved = false,
                        coinsEarned = 0,
                        diamondsEarned = 0,
                        rpDelta = actualDelta,
                        xpEarned = 15,
                        rankUpTo = null,
                        headToHead = h2h
                    ),
                    currentScreen = AppScreen.RESULT,
                    screenStack = it.screenStack + AppScreen.RESULT
                )
            }
            syncAudioTrackForCurrentState()
        }
    }

    // --- Missions & Achievements ---

    fun claimMissionReward(mission: MissionDefinition) {
        val state = _uiState.value
        val today = LocalDate.now().toString()
        val p = normalizeMissionBuckets(state.player)
        val isDaily = mission.period == MissionPeriod.DAILY
        val claimedList = if (isDaily) p.claimedDailyMissions else p.claimedWeeklyMissions
        if (claimedList.contains(mission.id)) return
        val prog = if (isDaily) (p.dailyMissionProgress[mission.id] ?: 0) else (p.weeklyMissionProgress[mission.id] ?: 0)
        if (prog < mission.target) return
        if (!runSingleFlight("mission_${mission.id}_$today")) return

        try {
            val coinsAdded = awardCoinsWithOfflineCap(mission.coinReward, p)
            val updated = p.copy(
                coins = p.coins + coinsAdded,
                totalCoinsEarned = p.totalCoinsEarned + coinsAdded,
                diamonds = p.diamonds + mission.diamondReward,
                claimedDailyMissions = if (isDaily) p.claimedDailyMissions + mission.id else p.claimedDailyMissions,
                claimedWeeklyMissions = if (!isDaily) p.claimedWeeklyMissions + mission.id else p.claimedWeeklyMissions,
                pendingOfflineSync = p.pendingOfflineSync || state.networkStatus != NetworkStatus.ONLINE
            )
            persistPlayerState(updated)
            audioEngine.playVictory()
            triggerCollectBurst(CollectBurstType.COINS, coinsAdded)
            _uiState.update {
                it.copy(
                    player = updated,
                    statusBanner = "Mission Claimed: +$coinsAdded Coins${if (mission.diamondReward > 0) " + ${mission.diamondReward}💎" else ""}!"
                )
            }
        } finally {
            activeTransactions.remove("mission_${mission.id}_$today")
        }
    }

    fun claimDailyBonusChest() {
        val state = _uiState.value
        val p = normalizeMissionBuckets(state.player)
        if (p.dailyChestClaimed || p.claimedDailyMissions.size < 3) return
        if (!runSingleFlight("daily_chest_${p.missionDayKey}")) return

        try {
            val coinsAdd = awardCoinsWithOfflineCap(120, p)
            val updated = p.copy(
                dailyChestClaimed = true,
                coins = p.coins + coinsAdd,
                totalCoinsEarned = p.totalCoinsEarned + coinsAdd,
                freeHintTokens = p.freeHintTokens + 1,
                lives = (p.lives + 1).coerceAtMost(5),
                pendingOfflineSync = p.pendingOfflineSync || state.networkStatus != NetworkStatus.ONLINE
            )
            persistPlayerState(updated)
            audioEngine.playVictory()
            triggerCollectBurst(CollectBurstType.COINS, coinsAdd)
            _uiState.update {
                it.copy(
                    player = updated,
                    statusBanner = "Daily Bonus Chest: +$coinsAdd Coins, +1 Free Hint & +1 Life!"
                )
            }
        } finally {
            activeTransactions.remove("daily_chest_${p.missionDayKey}")
        }
    }

    private fun checkNewAchievementPopup(prev: PlayerProfileState, next: PlayerProfileState) {
        val cases = _uiState.value.allCases
        for (def in AchievementCatalog.all) {
            val prevTier = AchievementCatalog.currentTier(def, AchievementCatalog.progressFor(def, prev, cases))
            val nextTier = AchievementCatalog.currentTier(def, AchievementCatalog.progressFor(def, next, cases))
            if (nextTier.ordinal > prevTier.ordinal && nextTier != AchievementTier.LOCKED) {
                val claimKey = "${def.id}_${nextTier.name.lowercase()}"
                if (!next.claimedAchievements.contains(claimKey)) {
                    val (cReward, dReward) = when (nextTier) {
                        AchievementTier.BRONZE -> def.bronzeCoins to 0
                        AchievementTier.SILVER -> def.silverCoins to 0
                        AchievementTier.GOLD -> 0 to def.goldDiamonds
                        AchievementTier.LOCKED -> 0 to 0
                    }
                    _uiState.update {
                        it.copy(
                            unlockedAchievementPopup = AchievementUnlockPopup(
                                definition = def,
                                tier = nextTier,
                                rewardCoins = cReward,
                                rewardDiamonds = dReward
                            )
                        )
                    }
                    break
                }
            }
        }
    }

    fun claimAchievementTier(def: AchievementDefinition, tier: AchievementTier) {
        if (tier == AchievementTier.LOCKED) return
        val key = "${def.id}_${tier.name.lowercase()}"
        val state = _uiState.value
        if (state.player.claimedAchievements.contains(key)) return
        if (!runSingleFlight("ach_$key")) return

        try {
            val (cReward, dReward) = when (tier) {
                AchievementTier.BRONZE -> def.bronzeCoins to 0
                AchievementTier.SILVER -> def.silverCoins to 0
                AchievementTier.GOLD -> 0 to def.goldDiamonds
                AchievementTier.LOCKED -> 0 to 0
            }
            val actualCoins = awardCoinsWithOfflineCap(cReward, state.player)
            val updated = state.player.copy(
                coins = state.player.coins + actualCoins,
                totalCoinsEarned = state.player.totalCoinsEarned + actualCoins,
                diamonds = state.player.diamonds + dReward,
                claimedAchievements = state.player.claimedAchievements + key,
                pendingOfflineSync = state.player.pendingOfflineSync || state.networkStatus != NetworkStatus.ONLINE
            )
            persistPlayerState(updated)
            audioEngine.playVictory()
            triggerCollectBurst(
                if (dReward > 0) CollectBurstType.DIAMONDS else CollectBurstType.COINS,
                if (dReward > 0) dReward else actualCoins
            )
            _uiState.update {
                it.copy(
                    player = updated,
                    unlockedAchievementPopup = null,
                    statusBanner = "${def.title} (${tier.label}) Claimed!"
                )
            }
        } finally {
            activeTransactions.remove("ach_$key")
        }
    }

    fun dismissAchievementPopup() {
        _uiState.update { it.copy(unlockedAchievementPopup = null) }
    }

    // --- Share Cards ---

    fun openShareCardSheet(request: ShareCardRequest) {
        audioEngine.playClick()
        _uiState.update { it.copy(shareCardRequest = request) }
    }

    fun dismissShareCardSheet() {
        _uiState.update { it.copy(shareCardRequest = null) }
    }

    // --- Economy, Shop & Daily Rewards ---

    fun dismissOutOfLivesDialog() {
        _uiState.update { it.copy(showOutOfLivesDialog = false) }
    }

    fun refillLivesWithDiamonds() {
        val state = _uiState.value
        if (state.player.diamonds < REFILL_LIVES_DIAMOND_COST) {
            _uiState.update { it.copy(statusBanner = "Need $REFILL_LIVES_DIAMOND_COST Diamonds to refill all lives!") }
            return
        }
        audioEngine.playVictory()
        val updated = state.player.copy(
            diamonds = state.player.diamonds - REFILL_LIVES_DIAMOND_COST,
            lives = 5,
            lastLifeRefillEpochMs = System.currentTimeMillis()
        )
        persistPlayerState(updated)
        triggerCollectBurst(CollectBurstType.LIVES, 5)
        _uiState.update {
            it.copy(
                player = updated,
                showOutOfLivesDialog = false,
                statusBanner = "All 5 Detective Lives refilled!"
            )
        }
    }

    fun grantFriendInviteAssist() {
        val state = _uiState.value
        val updated = state.player.copy(lives = (state.player.lives + 1).coerceAtMost(5))
        persistPlayerState(updated)
        triggerCollectBurst(CollectBurstType.LIVES, 1)
        _uiState.update {
            it.copy(
                player = updated,
                showOutOfLivesDialog = false,
                statusBanner = "+1 Backup Life dispatched!"
            )
        }
    }

    fun watchAdForReward(target: String) {
        val state = _uiState.value
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        val todayIso = LocalDate.now().toString()
        val usedToday = if (state.player.adRewardsDate == todayIso) state.player.adRewardsToday else 0
        if (usedToday >= 5) {
            _uiState.update { it.copy(statusBanner = "Daily limit reached (5/5 ad rewards today).") }
            return
        }
        if (!runSingleFlight("watch_ad_$target")) return
        audioEngine.playClick()
        _uiState.update { it.copy(isWatchingAd = true, adRewardTarget = target) }
        viewModelScope.launch {
            try {
                delay(1800L)
                if (networkMonitor.refresh() == NetworkStatus.OFFLINE) {
                    _uiState.update {
                        it.copy(
                            isWatchingAd = false,
                            adRewardTarget = null,
                            activeErrorOverlay = NoirErrorType.NO_INTERNET,
                            statusBanner = "Connection dropped during ad. No reward granted twice."
                        )
                    }
                    return@launch
                }
                val current = _uiState.value.player
                val nextCount = (if (current.adRewardsDate == todayIso) current.adRewardsToday else 0) + 1
                val updated = if (target == "life") {
                    current.copy(
                        lives = (current.lives + 1).coerceAtMost(5),
                        adRewardsDate = todayIso,
                        adRewardsToday = nextCount
                    )
                } else {
                    current.copy(
                        coins = current.coins + 35,
                        totalCoinsEarned = current.totalCoinsEarned + 35,
                        adRewardsDate = todayIso,
                        adRewardsToday = nextCount
                    )
                }
                persistPlayerState(updated)
                audioEngine.playCorrect()
                triggerCollectBurst(
                    if (target == "life") CollectBurstType.LIVES else CollectBurstType.COINS,
                    if (target == "life") 1 else 35
                )
                _uiState.update {
                    it.copy(
                        player = updated,
                        isWatchingAd = false,
                        adRewardTarget = null,
                        showOutOfLivesDialog = false,
                        statusBanner = if (target == "life") "+1 Life earned (Demo Ad)!" else "+35 Coins earned (Demo Ad)!"
                    )
                }
            } finally {
                activeTransactions.remove("watch_ad_$target")
            }
        }
    }

    fun claimDailyCheckIn() {
        val state = _uiState.value
        val todayIso = LocalDate.now().toString()
        if (state.player.lastCheckInDate == todayIso) {
            _uiState.update { it.copy(statusBanner = "Today's calendar reward already claimed!") }
            return
        }
        if (!runSingleFlight("checkin_$todayIso")) return
        try {
            val nextDay = (state.player.dailyCheckInDay % 7) + 1
            val nowMs = System.currentTimeMillis()
            val (coinsAdd, diamondsAdd, unlimitedMin) = when (nextDay) {
                1 -> Triple(40, 0, 0)
                2 -> Triple(60, 0, 0)
                3 -> Triple(90, 2, 0)
                4 -> Triple(120, 0, 0)
                5 -> Triple(150, 3, 0)
                6 -> Triple(200, 0, 0)
                else -> Triple(250, 15, 30)
            }
            val actualCoins = awardCoinsWithOfflineCap(coinsAdd, state.player)
            val newUnlimited = if (unlimitedMin > 0) nowMs + unlimitedMin * 60_000L else state.player.unlimitedLivesUntilEpochMs
            val updated = state.player.copy(
                dailyCheckInDay = nextDay,
                lastCheckInDate = todayIso,
                coins = state.player.coins + actualCoins,
                totalCoinsEarned = state.player.totalCoinsEarned + actualCoins,
                diamonds = state.player.diamonds + diamondsAdd,
                unlimitedLivesUntilEpochMs = newUnlimited,
                lives = if (unlimitedMin > 0) 5 else state.player.lives,
                pendingOfflineSync = state.player.pendingOfflineSync || state.networkStatus != NetworkStatus.ONLINE
            )
            persistPlayerState(updated)
            audioEngine.playVictory()
            triggerCollectBurst(
                if (diamondsAdd > 0) CollectBurstType.DIAMONDS else CollectBurstType.COINS,
                if (diamondsAdd > 0) diamondsAdd else actualCoins
            )
            _uiState.update {
                it.copy(
                    player = updated,
                    statusBanner = if (nextDay == 7) "Day 7 Bonus: +$actualCoins Coins, +15 Diamonds & 30m Unlimited Lives!" else "Day $nextDay Claimed: +$actualCoins Coins!"
                )
            }
        } finally {
            activeTransactions.remove("checkin_$todayIso")
        }
    }

    fun spinLuckyMagnifier(): Int {
        val state = _uiState.value
        val todayIso = LocalDate.now().toString()
        if (state.player.lastLuckySpinDate == todayIso) {
            _uiState.update { it.copy(statusBanner = "Lucky Magnifier already spun today!") }
            return -1
        }
        if (!runSingleFlight("spin_$todayIso")) return -1
        val slot = Random.nextInt(6)
        val p = state.player
        val (updated, label, burst) = when (slot) {
            0 -> {
                val c = awardCoinsWithOfflineCap(35, p)
                Triple(p.copy(coins = p.coins + c, totalCoinsEarned = p.totalCoinsEarned + c, lastLuckySpinDate = todayIso), "+$c Coins", CollectBurstEvent(System.nanoTime(), CollectBurstType.COINS, c))
            }
            1 -> Triple(p.copy(freeHintTokens = p.freeHintTokens + 1, lastLuckySpinDate = todayIso), "+1 Free Hint", CollectBurstEvent(System.nanoTime(), CollectBurstType.COINS, 1))
            2 -> {
                val c = awardCoinsWithOfflineCap(75, p)
                Triple(p.copy(coins = p.coins + c, totalCoinsEarned = p.totalCoinsEarned + c, lastLuckySpinDate = todayIso), "+$c Coins", CollectBurstEvent(System.nanoTime(), CollectBurstType.COINS, c))
            }
            3 -> Triple(p.copy(lives = (p.lives + 1).coerceAtMost(5), lastLuckySpinDate = todayIso), "+1 Detective Life", CollectBurstEvent(System.nanoTime(), CollectBurstType.LIVES, 1))
            4 -> {
                val c = awardCoinsWithOfflineCap(120, p)
                Triple(p.copy(coins = p.coins + c, totalCoinsEarned = p.totalCoinsEarned + c, lastLuckySpinDate = todayIso), "+$c Coins", CollectBurstEvent(System.nanoTime(), CollectBurstType.COINS, c))
            }
            else -> Triple(p.copy(diamonds = p.diamonds + 5, lastLuckySpinDate = todayIso), "+5 Diamonds", CollectBurstEvent(System.nanoTime(), CollectBurstType.DIAMONDS, 5))
        }
        persistPlayerState(updated)
        viewModelScope.launch {
            try {
                delay(1300L)
                audioEngine.playVictory()
                _uiState.update {
                    it.copy(
                        player = updated,
                        spinResultLabel = label,
                        collectBurst = burst,
                        statusBanner = "Lucky Magnifier won $label!"
                    )
                }
            } finally {
                activeTransactions.remove("spin_$todayIso")
            }
        }
        return slot
    }

    fun claimStarterPack() {
        val state = _uiState.value
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        if (state.player.starterPackClaimed || state.starterPackRemainingSec <= 0) return
        if (!runSingleFlight("starter_pack")) return
        try {
            val updated = state.player.copy(
                starterPackClaimed = true,
                coins = state.player.coins + 400,
                totalCoinsEarned = state.player.totalCoinsEarned + 400,
                diamonds = state.player.diamonds + 35,
                freeHintTokens = state.player.freeHintTokens + 3
            )
            persistPlayerState(updated)
            audioEngine.playVictory()
            triggerCollectBurst(CollectBurstType.DIAMONDS, 35)
            _uiState.update {
                it.copy(
                    player = updated,
                    statusBanner = "Starter Pack Activated (Demo): +400 Coins, +35 Diamonds, +3 Hints!"
                )
            }
        } finally {
            activeTransactions.remove("starter_pack")
        }
    }

    fun unlockAllPacksAndRemoveAds() {
        val state = _uiState.value
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        val updated = state.player.copy(
            packsUnlocked = true,
            unlockedPackIds = CasePack.entries.map { it.id }
        )
        persistPlayerState(updated)
        audioEngine.playVictory()
        _uiState.update {
            it.copy(
                player = updated,
                statusBanner = "All Case Packs unlocked & Ads removed!"
            )
        }
    }

    fun unlockPackWithDiamonds(pack: CasePack) {
        val state = _uiState.value
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        if (state.player.isPackAccessible(pack)) return
        if (state.player.diamonds < pack.diamondCost) {
            _uiState.update { it.copy(statusBanner = "Need ${pack.diamondCost} Diamonds to unlock ${pack.title}.") }
            return
        }
        if (!runSingleFlight("unlock_pack_${pack.id}")) return
        try {
            audioEngine.playVictory()
            val updated = state.player.copy(
                diamonds = state.player.diamonds - pack.diamondCost,
                unlockedPackIds = (state.player.unlockedPackIds + pack.id).distinct()
            )
            persistPlayerState(updated)
            _uiState.update { it.copy(player = updated, statusBanner = "${pack.title} unlocked!") }
        } finally {
            activeTransactions.remove("unlock_pack_${pack.id}")
        }
    }

    fun convertDiamondsToCoins(diamondAmount: Int) {
        val state = _uiState.value
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        if (diamondAmount <= 0 || state.player.diamonds < diamondAmount) {
            _uiState.update { it.copy(statusBanner = "Not enough Diamonds.") }
            return
        }
        val coinsAdded = diamondAmount * 20
        val updated = state.player.copy(
            diamonds = state.player.diamonds - diamondAmount,
            coins = state.player.coins + coinsAdded,
            totalCoinsEarned = state.player.totalCoinsEarned + coinsAdded
        )
        persistPlayerState(updated)
        audioEngine.playCorrect()
        triggerCollectBurst(CollectBurstType.COINS, coinsAdded)
        _uiState.update { it.copy(player = updated, statusBanner = "Converted $diamondAmount💎 -> $coinsAdded🪙") }
    }

    fun claimPlaceholderDiamondPack(diamonds: Int, label: String) {
        val state = _uiState.value
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        val updated = state.player.copy(diamonds = state.player.diamonds + diamonds)
        persistPlayerState(updated)
        audioEngine.playVictory()
        triggerCollectBurst(CollectBurstType.DIAMONDS, diamonds)
        _uiState.update { it.copy(player = updated, statusBanner = "$label ($diamonds Diamonds) added (Demo Placeholder).") }
    }

    fun claimWeeklyLeaderboardReward(rankPosition: Int) {
        val state = _uiState.value
        val weekKey = repository.currentWeekKey()
        val achievementKey = "weekly_reward_$weekKey"
        if (state.player.claimedAchievements.contains(achievementKey)) {
            _uiState.update { it.copy(statusBanner = "This week's leaderboard reward already claimed.") }
            return
        }
        if (rankPosition <= 0 || rankPosition > 100) {
            _uiState.update { it.copy(statusBanner = "Place in the Top 100 to claim weekly rewards!") }
            return
        }
        val isTop10 = rankPosition <= 10
        val diamonds = if (isTop10) 20 else 0
        val coins = if (isTop10) 150 else 80
        val unlockedCosmetics = if (isTop10) {
            (state.player.unlockedCosmeticIds + ProfileFrame.GOLDEN_SPOTLIGHT.id).distinct()
        } else state.player.unlockedCosmeticIds

        val updated = state.player.copy(
            coins = state.player.coins + coins,
            totalCoinsEarned = state.player.totalCoinsEarned + coins,
            diamonds = state.player.diamonds + diamonds,
            unlockedCosmeticIds = unlockedCosmetics,
            claimedAchievements = state.player.claimedAchievements + achievementKey
        )
        persistPlayerState(updated)
        audioEngine.playVictory()
        triggerCollectBurst(if (diamonds > 0) CollectBurstType.DIAMONDS else CollectBurstType.COINS, if (diamonds > 0) diamonds else coins)
        _uiState.update {
            it.copy(
                player = updated,
                statusBanner = if (isTop10) "Top 10 Reward: +$diamonds💎, +$coins🪙 & Spotlight Frame!" else "Top 100 Reward: +$coins🪙!"
            )
        }
    }

    fun selectOrBuyAvatar(avatar: DetectiveAvatar) {
        val state = _uiState.value
        val p = state.player
        if (avatar.unlockedByDefault || p.unlockedCosmeticIds.contains(avatar.id)) {
            audioEngine.playClick()
            val updated = p.copy(avatarId = avatar.id)
            persistPlayerState(updated)
            _uiState.update { it.copy(player = updated) }
            return
        }
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        if (avatar.coinPrice > 0) {
            if (p.coins < avatar.coinPrice) {
                _uiState.update { it.copy(statusBanner = "Need ${avatar.coinPrice} Coins for ${avatar.title}.") }
                return
            }
            audioEngine.playVictory()
            val updated = p.copy(
                coins = p.coins - avatar.coinPrice,
                avatarId = avatar.id,
                unlockedCosmeticIds = (p.unlockedCosmeticIds + avatar.id).distinct()
            )
            persistPlayerState(updated)
            _uiState.update { it.copy(player = updated, statusBanner = "Equipped ${avatar.title}!") }
        } else if (avatar.diamondPrice > 0) {
            if (p.diamonds < avatar.diamondPrice) {
                _uiState.update { it.copy(statusBanner = "Need ${avatar.diamondPrice} Diamonds for ${avatar.title}.") }
                return
            }
            audioEngine.playVictory()
            val updated = p.copy(
                diamonds = p.diamonds - avatar.diamondPrice,
                avatarId = avatar.id,
                unlockedCosmeticIds = (p.unlockedCosmeticIds + avatar.id).distinct()
            )
            persistPlayerState(updated)
            _uiState.update { it.copy(player = updated, statusBanner = "Equipped ${avatar.title}!") }
        }
    }

    fun selectOrBuyFrame(frame: ProfileFrame) {
        val state = _uiState.value
        val p = state.player
        if (frame.unlockedByDefault || p.unlockedCosmeticIds.contains(frame.id)) {
            audioEngine.playClick()
            val updated = p.copy(frameId = frame.id)
            persistPlayerState(updated)
            _uiState.update { it.copy(player = updated) }
            return
        }
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        if (frame.coinPrice > 0 && p.coins >= frame.coinPrice) {
            audioEngine.playVictory()
            val updated = p.copy(
                coins = p.coins - frame.coinPrice,
                frameId = frame.id,
                unlockedCosmeticIds = (p.unlockedCosmeticIds + frame.id).distinct()
            )
            persistPlayerState(updated)
            _uiState.update { it.copy(player = updated, statusBanner = "Equipped ${frame.title} frame!") }
        } else if (frame.diamondPrice > 0 && p.diamonds >= frame.diamondPrice) {
            audioEngine.playVictory()
            val updated = p.copy(
                diamonds = p.diamonds - frame.diamondPrice,
                frameId = frame.id,
                unlockedCosmeticIds = (p.unlockedCosmeticIds + frame.id).distinct()
            )
            persistPlayerState(updated)
            _uiState.update { it.copy(player = updated, statusBanner = "Equipped ${frame.title} frame!") }
        } else {
            _uiState.update { it.copy(statusBanner = "Insufficient balance for ${frame.title}.") }
        }
    }

    fun selectOrBuyBackdrop(theme: NoirBackdropTheme) {
        val state = _uiState.value
        val p = state.player
        if (theme.unlockedByDefault || p.unlockedCosmeticIds.contains(theme.id)) {
            audioEngine.playClick()
            val updated = p.copy(backdropId = theme.id)
            persistPlayerState(updated)
            _uiState.update { it.copy(player = updated) }
            return
        }
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        if (p.coins < theme.coinPrice) {
            _uiState.update { it.copy(statusBanner = "Need ${theme.coinPrice} Coins for ${theme.title}.") }
            return
        }
        audioEngine.playVictory()
        val updated = p.copy(
            coins = p.coins - theme.coinPrice,
            backdropId = theme.id,
            unlockedCosmeticIds = (p.unlockedCosmeticIds + theme.id).distinct()
        )
        persistPlayerState(updated)
        _uiState.update { it.copy(player = updated, statusBanner = "Active backdrop: ${theme.title}!") }
    }

    fun claimMilestoneAchievement(achievementId: String, diamondReward: Int) {
        val state = _uiState.value
        if (state.player.claimedAchievements.contains(achievementId)) return
        val updated = state.player.copy(
            diamonds = state.player.diamonds + diamondReward,
            claimedAchievements = state.player.claimedAchievements + achievementId
        )
        persistPlayerState(updated)
        audioEngine.playVictory()
        triggerCollectBurst(CollectBurstType.DIAMONDS, diamondReward)
        _uiState.update { it.copy(player = updated, statusBanner = "Achievement claimed: +$diamondReward Diamonds!") }
    }

    // --- Profile, Leaderboard Filters, Friends & Moderation ---

    fun updateCodename(newName: String) {
        val clean = newName.trim().replace(Regex("\\s+"), " ").take(24)
        if (clean.length < 2) {
            _uiState.update { it.copy(statusBanner = "Codename must be at least 2 characters.") }
            return
        }
        if (ProfanityFilter.containsBlockedWord(clean)) {
            _uiState.update { it.copy(statusBanner = "Codename blocked by Detective Bureau profanity filter.") }
            return
        }
        audioEngine.playClick()
        val updated = _uiState.value.player.copy(codename = clean)
        persistPlayerState(updated)
        _uiState.update { it.copy(player = updated, statusBanner = "Codename updated to $clean") }
    }

    fun updateBio(newBio: String) {
        val clean = newBio.trim().take(60)
        if (ProfanityFilter.containsBlockedWord(clean)) {
            _uiState.update { it.copy(statusBanner = "Bio blocked by profanity filter.") }
            return
        }
        audioEngine.playClick()
        val updated = _uiState.value.player.copy(bio = clean)
        persistPlayerState(updated)
        _uiState.update { it.copy(player = updated, statusBanner = "Bio updated!") }
    }

    fun toggleRegionVisibility(show: Boolean) {
        audioEngine.playClick()
        val updated = _uiState.value.player.copy(showRegionPublic = show)
        persistPlayerState(updated)
        _uiState.update { it.copy(player = updated) }
    }

    fun changePlayerRegion(region: String) {
        audioEngine.playClick()
        val updated = _uiState.value.player.copy(region = region)
        persistPlayerState(updated)
        _uiState.update { it.copy(player = updated, selectedLeaderboardRegion = region) }
    }

    fun toggleShowcaseBadge(badgeId: String) {
        audioEngine.playClick()
        val current = _uiState.value.player.showcaseBadges
        val next = when {
            current.contains(badgeId) -> current - badgeId
            current.size < 3 -> current + badgeId
            else -> current.drop(1) + badgeId
        }
        val updated = _uiState.value.player.copy(showcaseBadges = next)
        persistPlayerState(updated)
        _uiState.update { it.copy(player = updated) }
    }

    fun setLeaderboardScope(scope: LeaderboardScope) {
        audioEngine.playClick()
        _uiState.update { it.copy(leaderboardScope = scope) }
    }

    fun setLeaderboardPeriod(period: LeaderboardPeriod) {
        audioEngine.playClick()
        _uiState.update { it.copy(leaderboardPeriod = period) }
    }

    fun setSelectedLeaderboardRegion(region: String) {
        audioEngine.playClick()
        _uiState.update { it.copy(selectedLeaderboardRegion = region) }
    }

    fun inspectPlayer(entry: LeaderboardEntry?) {
        audioEngine.playClick()
        _uiState.update { it.copy(inspectedPlayer = entry) }
    }

    fun toggleFriend(targetUid: String) {
        val myUid = _uiState.value.currentUserId
        if (targetUid == myUid) return
        audioEngine.playClick()
        val current = _uiState.value.player.friendIds
        val added = !current.contains(targetUid)
        val next = if (added) (current + targetUid).take(100) else current - targetUid
        val updated = _uiState.value.player.copy(friendIds = next)
        persistPlayerState(updated)
        _uiState.update {
            it.copy(
                player = updated,
                statusBanner = if (added) "Detective added to Friends!" else "Removed from Friends."
            )
        }
    }

    fun reportPlayer(reportedUid: String, reportedCodename: String, reason: String) {
        val myUid = _uiState.value.currentUserId
        if (myUid == null) {
            _uiState.update { it.copy(statusBanner = "Sign in with Google to submit moderation reports.") }
            return
        }
        if (_uiState.value.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        audioEngine.playClick()
        viewModelScope.launch {
            val res = repository.submitPlayerReport(myUid, reportedUid, reportedCodename, reason)
            _uiState.update {
                it.copy(
                    inspectedPlayer = null,
                    statusBanner = if (res.isSuccess) {
                        "Report submitted against $reportedCodename."
                    } else {
                        res.exceptionOrNull()?.localizedMessage ?: "Failed to submit report."
                    }
                )
            }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        audioEngine.playClick()
        val next = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = next) }
        audioEngine.updateSettings(
            sound = next.soundEnabled,
            rain = next.ambientRainEnabled,
            isForeground = isForeground,
            thunder = next.thunderEnabled,
            musicVol = next.musicVolume,
            sfxVol = next.sfxVolume,
            muted = next.audioMuted
        )
        syncAudioTrackForCurrentState()
        viewModelScope.launch {
            settingsStore.saveSettings(next)
            val uid = _uiState.value.currentUserId
            if (uid != null && _uiState.value.networkStatus == NetworkStatus.ONLINE) {
                repository.saveFullCloudState(uid, _uiState.value.player, next)
            }
        }
    }

    fun saveAdminCase(
        title: String,
        pack: CasePack,
        story: String,
        suspects: List<Suspect>,
        questions: List<ClueQuestion>,
        culpritIndex: Int,
        difficulty: DetectiveRank,
        onResult: (Boolean, String) -> Unit
    ) {
        val uid = _uiState.value.currentUserId
        if (uid == null) {
            onResult(false, "Sign in with Google first to publish custom cases to Cloud Firestore.")
            return
        }
        if (_uiState.value.networkStatus == NetworkStatus.OFFLINE) {
            onResult(false, "Internet connection required to publish custom cases.")
            return
        }
        viewModelScope.launch {
            val res = repository.saveCustomCase(
                userId = uid,
                title = title,
                pack = pack,
                story = story,
                suspects = suspects,
                questions = questions,
                culpritIndex = culpritIndex,
                difficulty = difficulty
            )
            if (res.isSuccess) {
                audioEngine.playVictory()
                onResult(true, "Case \"$title\" published!")
            } else {
                onResult(false, res.exceptionOrNull()?.localizedMessage ?: "Failed to save case.")
            }
        }
    }

    fun signOutSession(clearCredentialCache: suspend () -> Unit) {
        audioEngine.playClick()
        timerJob?.cancel()
        viewModelScope.launch {
            withContext(NonCancellable) {
                cloudListenersJob?.cancel()
                cloudListenersJob = null
                runCatching { clearCredentialCache() }
                auth.signOut()
                settingsStore.setGuestModeActive(false)
            }
            _uiState.update {
                it.copy(
                    isAuthenticatedWithGoogle = false,
                    isGuestMode = false,
                    currentUserId = null,
                    currentUserEmail = null,
                    currentScreen = AppScreen.HOME,
                    screenStack = listOf(AppScreen.HOME)
                )
            }
        }
    }

    fun deleteAccountAndClearAll(clearCredentialCache: suspend () -> Unit) {
        timerJob?.cancel()
        viewModelScope.launch {
            withContext(NonCancellable) {
                cloudListenersJob?.cancel()
                cloudListenersJob = null
                val uid = _uiState.value.currentUserId
                if (uid != null && _uiState.value.networkStatus == NetworkStatus.ONLINE) {
                    repository.deleteAccountData(uid)
                }
                runCatching { clearCredentialCache() }
                auth.signOut()
                settingsStore.clearGuestSessionAndProgress()
            }
            val fresh = settingsStore.snapshotFlow.first()
            _uiState.update {
                it.copy(
                    isAuthenticatedWithGoogle = false,
                    isGuestMode = false,
                    currentUserId = null,
                    currentUserEmail = null,
                    player = fresh.guestState,
                    settings = fresh.settings,
                    customCases = emptyList(),
                    leaderboard = emptyList(),
                    currentScreen = AppScreen.HOME,
                    screenStack = listOf(AppScreen.HOME),
                    statusBanner = "Account and all saved data deleted."
                )
            }
        }
    }

    fun autoSaveOnLifecycle(foreground: Boolean) {
        isForeground = foreground
        val s = _uiState.value.settings
        audioEngine.updateSettings(
            sound = s.soundEnabled,
            rain = s.ambientRainEnabled,
            isForeground = foreground,
            thunder = s.thunderEnabled,
            musicVol = s.musicVolume,
            sfxVol = s.sfxVolume,
            muted = s.audioMuted
        )
        syncAudioTrackForCurrentState()
        if (!foreground && _uiState.value.isInActiveSession) {
            viewModelScope.launch {
                withContext(NonCancellable) {
                    settingsStore.saveGuestState(_uiState.value.player)
                    settingsStore.saveSettings(_uiState.value.settings)
                    val uid = _uiState.value.currentUserId
                    if (uid != null && _uiState.value.networkStatus == NetworkStatus.ONLINE) {
                        repository.saveFullCloudState(uid, _uiState.value.player, _uiState.value.settings)
                    }
                }
            }
        }
    }

    fun showStatusMessage(msg: String) {
        _uiState.update { it.copy(statusBanner = msg) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun runSingleFlight(key: String): Boolean {
        if (activeTransactions.contains(key)) return false
        activeTransactions.add(key)
        return true
    }

    private fun triggerCollectBurst(type: CollectBurstType, amount: Int) {
        audioEngine.playCoinFly()
        _uiState.update { it.copy(collectBurst = CollectBurstEvent(System.nanoTime(), type, amount)) }
    }

    private fun persistPlayerState(updated: PlayerProfileState) {
        viewModelScope.launch {
            settingsStore.saveGuestState(updated)
            val uid = _uiState.value.currentUserId
            if (uid != null && _uiState.value.networkStatus == NetworkStatus.ONLINE) {
                val res = repository.saveFullCloudState(uid, updated, _uiState.value.settings)
                if (res.isFailure) {
                    val flagged = updated.copy(pendingOfflineSync = true)
                    settingsStore.saveGuestState(flagged)
                    _uiState.update { it.copy(player = flagged) }
                }
            } else if (uid != null) {
                val flagged = updated.copy(pendingOfflineSync = true)
                settingsStore.saveGuestState(flagged)
                _uiState.update { it.copy(player = flagged) }
            }
        }
    }

    // --- Season Pass & Clans / Agencies ---

    fun unlockPremiumSeasonPass() {
        val state = _uiState.value
        val p = state.player
        if (p.seasonPassPremium) return
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        val cost = SeasonPassCatalog.PREMIUM_UNLOCK_DIAMONDS
        if (p.diamonds < cost) {
            _uiState.update { it.copy(statusBanner = "Need $cost Diamonds for the Premium Season Pass.") }
            return
        }
        audioEngine.playVictory()
        val updated = p.copy(
            diamonds = p.diamonds - cost,
            seasonPassPremium = true
        )
        persistPlayerState(updated)
        _uiState.update {
            it.copy(
                player = updated,
                statusBanner = "Premium Season Pass unlocked!"
            )
        }
    }

    fun claimSeasonPassTier(tierNumber: Int, premiumTrack: Boolean) {
        val state = _uiState.value
        val p = state.player
        val tier = SeasonPassCatalog.tiers.firstOrNull { it.tier == tierNumber } ?: return
        if (p.seasonPassXp < tier.xpRequired) return
        if (premiumTrack && !p.seasonPassPremium) {
            _uiState.update { it.copy(statusBanner = "Unlock the Premium Track first!") }
            return
        }
        val alreadyClaimed = if (premiumTrack) {
            p.seasonPassClaimedPremium.contains(tierNumber)
        } else {
            p.seasonPassClaimedFree.contains(tierNumber)
        }
        if (alreadyClaimed) return

        val rawCoins = if (premiumTrack) tier.premiumCoins else tier.freeCoins
        val diamondsAdd = if (premiumTrack) tier.premiumDiamonds else tier.freeDiamonds
        val hintsAdd = if (premiumTrack) tier.premiumHints else tier.freeHints
        val actualCoins = awardCoinsWithOfflineCap(rawCoins, p)

        val updated = p.copy(
            coins = p.coins + actualCoins,
            totalCoinsEarned = p.totalCoinsEarned + actualCoins,
            diamonds = p.diamonds + diamondsAdd,
            freeHintTokens = p.freeHintTokens + hintsAdd,
            seasonPassClaimedFree = if (!premiumTrack) (p.seasonPassClaimedFree + tierNumber).distinct() else p.seasonPassClaimedFree,
            seasonPassClaimedPremium = if (premiumTrack) (p.seasonPassClaimedPremium + tierNumber).distinct() else p.seasonPassClaimedPremium,
            pendingOfflineSync = p.pendingOfflineSync || state.networkStatus != NetworkStatus.ONLINE
        )
        persistPlayerState(updated)
        audioEngine.playVictory()
        triggerCollectBurst(
            if (diamondsAdd > 0) CollectBurstType.DIAMONDS else CollectBurstType.COINS,
            if (diamondsAdd > 0) diamondsAdd else maxOf(actualCoins, hintsAdd)
        )
        _uiState.update {
            it.copy(
                player = updated,
                statusBanner = "Season Pass Tier $tierNumber claimed!"
            )
        }
    }

    fun createClan(name: String, tag: String, description: String) {
        val state = _uiState.value
        val uid = state.currentUserId
        if (uid == null) {
            _uiState.update { it.copy(statusBanner = "Sign in with Google to create a Detective Agency.") }
            return
        }
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        if (ProfanityFilter.containsBlockedWord(name) || ProfanityFilter.containsBlockedWord(description)) {
            _uiState.update { it.copy(statusBanner = "Agency name/description blocked by profanity filter.") }
            return
        }
        audioEngine.playClick()
        viewModelScope.launch {
            val res = repository.createClan(
                userId = uid,
                codename = state.player.codename,
                name = name,
                tag = tag,
                description = description,
                playerRp = state.player.rankPoints
            )
            res.onSuccess { clanId ->
                val updated = state.player.copy(clanId = clanId)
                persistPlayerState(updated)
                attachClanChatListener(clanId)
                audioEngine.playVictory()
                _uiState.update { it.copy(player = updated, statusBanner = "Detective Agency created!") }
            }.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.localizedMessage ?: "Could not create agency.") }
            }
        }
    }

    fun joinClan(clanId: String) {
        val state = _uiState.value
        val uid = state.currentUserId
        if (uid == null) {
            _uiState.update { it.copy(statusBanner = "Sign in with Google to join an Agency.") }
            return
        }
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        audioEngine.playClick()
        viewModelScope.launch {
            val res = repository.joinClan(uid, state.player.codename, clanId)
            res.onSuccess {
                val updated = state.player.copy(clanId = clanId)
                persistPlayerState(updated)
                attachClanChatListener(clanId)
                audioEngine.playVictory()
                _uiState.update { it.copy(player = updated, statusBanner = "Joined Detective Agency!") }
            }.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.localizedMessage ?: "Failed to join agency.") }
            }
        }
    }

    fun leaveClan() {
        val state = _uiState.value
        val uid = state.currentUserId ?: return
        val clanId = state.player.clanId
        if (clanId.isBlank()) return
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        audioEngine.playClick()
        viewModelScope.launch {
            val res = repository.leaveClan(uid, clanId)
            res.onSuccess {
                val updated = state.player.copy(clanId = "")
                persistPlayerState(updated)
                attachClanChatListener("")
                _uiState.update { it.copy(player = updated, clanMessages = emptyList(), statusBanner = "Left agency.") }
            }.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.localizedMessage ?: "Failed to leave agency.") }
            }
        }
    }

    fun sendClanMessage(text: String) {
        val state = _uiState.value
        val uid = state.currentUserId ?: return
        val clanId = state.player.clanId
        if (clanId.isBlank() || text.isBlank()) return
        if (state.networkStatus == NetworkStatus.OFFLINE) {
            _uiState.update { it.copy(activeErrorOverlay = NoirErrorType.NO_INTERNET) }
            return
        }
        if (ProfanityFilter.containsBlockedWord(text)) {
            _uiState.update { it.copy(statusBanner = "Message blocked by profanity filter.") }
            return
        }
        viewModelScope.launch {
            val res = repository.sendClanMessage(
                userId = uid,
                codename = state.player.codename,
                rankTitle = state.player.fullRankTitle,
                clanId = clanId,
                text = text
            )
            res.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.localizedMessage ?: "Failed to send message.") }
            }
        }
    }

    fun claimClanWeeklyGoalReward() {
        val state = _uiState.value
        val p = state.player
        val myClan = state.clans.firstOrNull { it.id == p.clanId } ?: return
        val curWeek = myClan.weekKey.ifBlank { repository.currentWeekKey() }
        if (myClan.weeklyCasesSolved < CLAN_WEEKLY_GOAL_CASES) {
            _uiState.update { it.copy(statusBanner = "Reach $CLAN_WEEKLY_GOAL_CASES agency solves this week first!") }
            return
        }
        if (p.clanWeeklyGoalClaimedWeek == curWeek) {
            _uiState.update { it.copy(statusBanner = "Weekly agency reward already claimed!") }
            return
        }
        val coinsAdd = awardCoinsWithOfflineCap(120, p)
        val updated = p.copy(
            coins = p.coins + coinsAdd,
            totalCoinsEarned = p.totalCoinsEarned + coinsAdd,
            diamonds = p.diamonds + 10,
            clanWeeklyGoalClaimedWeek = curWeek
        )
        persistPlayerState(updated)
        audioEngine.playVictory()
        triggerCollectBurst(CollectBurstType.DIAMONDS, 10)
        _uiState.update {
            it.copy(
                player = updated,
                statusBanner = "Agency Weekly Goal Claimed: +$coinsAdd Coins & +10 Diamonds!"
            )
        }
    }

    fun submitSupportProblem(description: String) {
        val clean = description.trim().take(120)
        if (clean.length < 3) {
            _uiState.update { it.copy(statusBanner = "Describe the problem in at least 3 characters.") }
            return
        }
        val state = _uiState.value
        val uid = state.currentUserId
        if (uid != null && state.networkStatus == NetworkStatus.ONLINE) {
            viewModelScope.launch {
                repository.submitPlayerReport(uid, "support_issue", "CaseCrackerApp", clean)
                _uiState.update { it.copy(statusBanner = "Problem report sent. Thank you, Detective!") }
            }
        } else {
            _uiState.update { it.copy(statusBanner = "Problem logged locally. Thank you for the feedback!") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
        networkMonitor.release()
        timerJob?.cancel()
        cloudListenersJob?.cancel()
        clanChatJob?.cancel()
        audioEngine.release()
    }

    companion object {
        private const val TAG = "CaseCrackerVM"
        const val QUESTION_TIMER_SEC = 20
        const val LIFE_REFILL_MS = 20L * 60L * 1000L
        const val STARTER_WINDOW_MS = 24L * 60L * 60L * 1000L
        const val SEASON_DURATION_MS = 30L * 24L * 60L * 60L * 1000L
        const val HINT_COIN_COST = 50
        const val EXTRA_TIME_COIN_COST = 30
        const val SKIP_QUESTION_COIN_COST = 80
        const val REFILL_LIVES_DIAMOND_COST = 20
    }
}
