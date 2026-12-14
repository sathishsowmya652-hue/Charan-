package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CLAN_MAX_MEMBERS
import com.example.model.CasePack
import com.example.model.ChallengeDoc
import com.example.model.ClanDoc
import com.example.model.ClanMessageDoc
import com.example.model.CustomCaseDoc
import com.example.model.DetectiveAvatar
import com.example.model.DetectiveRank
import com.example.model.LeaderboardEntry
import com.example.model.MysteryCase
import com.example.model.OFFLINE_DAILY_COIN_CAP
import com.example.model.PlayerProfileState
import com.example.model.ProfileFrame
import com.example.model.ReferralDoc
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

class CaseCrackerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun currentWeekKey(date: LocalDate = LocalDate.now()): String {
        val wf = WeekFields.ISO
        val week = date.get(wf.weekOfWeekBasedYear())
        val year = date.get(wf.weekBasedYear())
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    fun mergeHighestOfflineAndCloud(
        offline: PlayerProfileState,
        cloud: PlayerProfileState
    ): PlayerProfileState {
        val fastest = when {
            offline.fastestSolveSec <= 0 -> cloud.fastestSolveSec
            cloud.fastestSolveSec <= 0 -> offline.fastestSolveSec
            else -> minOf(offline.fastestSolveSec, cloud.fastestSolveSec)
        }
        val mergedDailyMap = (offline.dailyMissionProgress.keys + cloud.dailyMissionProgress.keys).associateWith { key ->
            maxOf(offline.dailyMissionProgress[key] ?: 0, cloud.dailyMissionProgress[key] ?: 0)
        }
        val mergedWeeklyMap = (offline.weeklyMissionProgress.keys + cloud.weeklyMissionProgress.keys).associateWith { key ->
            maxOf(offline.weeklyMissionProgress[key] ?: 0, cloud.weeklyMissionProgress[key] ?: 0)
        }
        val regionRank = when {
            offline.highestRegionRank <= 0 -> cloud.highestRegionRank
            cloud.highestRegionRank <= 0 -> offline.highestRegionRank
            else -> minOf(offline.highestRegionRank, cloud.highestRegionRank)
        }
        return cloud.copy(
            codename = offline.codename.ifBlank { cloud.codename },
            bio = offline.bio.ifBlank { cloud.bio },
            rankPoints = maxOf(offline.rankPoints, cloud.rankPoints),
            xp = maxOf(offline.xp, cloud.xp),
            streakCount = maxOf(offline.streakCount, cloud.streakCount),
            bestStreak = maxOf(offline.bestStreak, cloud.bestStreak),
            lastDailySolvedDate = maxOf(offline.lastDailySolvedDate, cloud.lastDailySolvedDate),
            totalSolved = maxOf(offline.totalSolved, cloud.totalSolved),
            casesPlayed = maxOf(offline.casesPlayed, cloud.casesPlayed, maxOf(offline.totalSolved, cloud.totalSolved)),
            fastestSolveSec = fastest,
            totalCoinsEarned = maxOf(offline.totalCoinsEarned, cloud.totalCoinsEarned),
            totalScore = maxOf(offline.totalScore, cloud.totalScore),
            weeklySolved = maxOf(offline.weeklySolved, cloud.weeklySolved),
            weeklyScore = maxOf(offline.weeklyScore, cloud.weeklyScore),
            solvedCaseIds = (cloud.solvedCaseIds + offline.solvedCaseIds).distinct().takeLast(200),
            badgesEarned = maxOf(offline.badgesEarned, cloud.badgesEarned),
            friendIds = (cloud.friendIds + offline.friendIds).distinct().take(100),
            packsUnlocked = cloud.packsUnlocked || offline.packsUnlocked,
            unlockedPackIds = (cloud.unlockedPackIds + offline.unlockedPackIds).distinct(),
            unlockedCosmeticIds = (cloud.unlockedCosmeticIds + offline.unlockedCosmeticIds).distinct(),
            coins = maxOf(offline.coins, cloud.coins),
            diamonds = maxOf(offline.diamonds, cloud.diamonds),
            freeHintTokens = maxOf(offline.freeHintTokens, cloud.freeHintTokens),
            claimedAchievements = (cloud.claimedAchievements + offline.claimedAchievements).distinct(),
            dailyMissionProgress = mergedDailyMap,
            claimedDailyMissions = (cloud.claimedDailyMissions + offline.claimedDailyMissions).distinct(),
            dailyChestClaimed = cloud.dailyChestClaimed || offline.dailyChestClaimed,
            weeklyMissionProgress = mergedWeeklyMap,
            claimedWeeklyMissions = (cloud.claimedWeeklyMissions + offline.claimedWeeklyMissions).distinct(),
            winStreakInRow = maxOf(offline.winStreakInRow, cloud.winStreakInRow),
            perfectCasesCount = maxOf(offline.perfectCasesCount, cloud.perfectCasesCount),
            under90Count = maxOf(offline.under90Count, cloud.under90Count),
            under60Count = maxOf(offline.under60Count, cloud.under60Count),
            under40Count = maxOf(offline.under40Count, cloud.under40Count),
            zeroHintWinsCount = maxOf(offline.zeroHintWinsCount, cloud.zeroHintWinsCount),
            challengesCompletedCount = maxOf(offline.challengesCompletedCount, cloud.challengesCompletedCount),
            referralCount = maxOf(offline.referralCount, cloud.referralCount),
            referredByCode = cloud.referredByCode.ifBlank { offline.referredByCode },
            highestRegionRank = regionRank,
            offlineCoinsDate = offline.offlineCoinsDate.ifBlank { cloud.offlineCoinsDate },
            offlineCoinsToday = maxOf(offline.offlineCoinsToday, cloud.offlineCoinsToday).coerceIn(0, OFFLINE_DAILY_COIN_CAP),
            pendingOfflineSync = false,
            googleLinked = true,
            storyChaptersSolved = maxOf(offline.storyChaptersSolved, cloud.storyChaptersSolved),
            seasonPassXp = maxOf(offline.seasonPassXp, cloud.seasonPassXp),
            seasonPassPremium = cloud.seasonPassPremium || offline.seasonPassPremium,
            seasonPassClaimedFree = (cloud.seasonPassClaimedFree + offline.seasonPassClaimedFree).distinct(),
            seasonPassClaimedPremium = (cloud.seasonPassClaimedPremium + offline.seasonPassClaimedPremium).distinct(),
            clanId = offline.clanId.ifBlank { cloud.clanId },
            clanWeeklyGoalClaimedWeek = offline.clanWeeklyGoalClaimedWeek.ifBlank { cloud.clanWeeklyGoalClaimedWeek },
            tutorialCompleted = cloud.tutorialCompleted || offline.tutorialCompleted,
            hasSeenOnboarding = cloud.hasSeenOnboarding || offline.hasSeenOnboarding,
            lastSeenAppVersion = offline.lastSeenAppVersion.ifBlank { cloud.lastSeenAppVersion }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereGreaterThanOrEqualTo("rankPoints", 0)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<LeaderboardEntry> { it.rankPoints }
                                .thenByDescending { it.weeklyScore }
                                .thenByDescending { it.totalSolved }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCustomCases(userId: String): Flow<List<MysteryCase>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user custom case observation." }
        val globalFlow = db.collection("custom_cases")
            .whereEqualTo("globalCase", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(CustomCaseDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .mapNotNull { it.toMysteryCase() }
            }
        val personalFlow = db.collection("custom_cases")
            .whereEqualTo("createdByUid", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(CustomCaseDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .mapNotNull { it.toMysteryCase() }
            }

        emitAll(
            combine(globalFlow, personalFlow) { globalList, personalList ->
                (globalList + personalList).distinctBy { it.id }
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val toLog = firestoreError ?: (error as? Exception)
                if (toLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(toLog, OperationType.LIST, "custom_cases")
                }
                throw error
            }
        )
    }

    fun observeCompletedChallenges(userId: String): Flow<List<ChallengeDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("challenges")
                .whereEqualTo("challengerUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChallengeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.responderUid.isNotBlank() && !it.challengerRewardClaimed }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, "challenges")
                    }
                    throw error
                }
        )
    }

    fun observeUnclaimedReferrals(playerCode: String): Flow<List<ReferralDoc>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("referrals")
                .whereEqualTo("referrerCode", playerCode)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ReferralDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.rewardGrantedToReferrer && it.referredUid != uid }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, "referrals")
                    }
                    throw error
                }
        )
    }

    suspend fun fetchCloudProfile(userId: String): Result<UserProfile?> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val snap = db.collection("users").document(uid).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun saveFullCloudState(
        userId: String,
        state: PlayerProfileState,
        settings: AppSettings
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val weekKey = state.weeklyWeekKey.ifBlank { currentWeekKey() }
            val cleanName = sanitizeCodename(state.codename)
            val cleanBio = state.bio.trim().take(60)
            val nowMs = System.currentTimeMillis()
            val firstLaunch = if (state.firstLaunchEpochMs > 0L) state.firstLaunchEpochMs else nowMs
            val lastRefill = if (state.lastLifeRefillEpochMs > 0L) state.lastLifeRefillEpochMs else nowMs
            val seasonStart = if (state.seasonStartEpochMs > 0L) state.seasonStartEpochMs else nowMs
            val safeFastest = if (state.fastestSolveSec <= 0) 0L else state.fastestSolveSec.coerceIn(5, 3600).toLong()
            val safeCasesPlayed = maxOf(state.casesPlayed, state.totalSolved).toLong().coerceIn(0L, 200000L)

            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()

            val commonFields = mutableMapOf<String, Any>(
                "codename" to cleanName,
                "playerCode" to state.playerCode.ifBlank { "CC-10492" }.take(20),
                "bio" to cleanBio,
                "countryCode" to state.countryCode.ifBlank { "US" }.take(4),
                "region" to state.region.ifBlank { "North America" }.take(40),
                "showRegionPublic" to state.showRegionPublic,
                "avatarId" to DetectiveAvatar.fromId(state.avatarId).id,
                "frameId" to ProfileFrame.fromId(state.frameId).id,
                "backdropId" to state.backdropId,
                "rankPoints" to state.rankPoints.toLong().coerceIn(0L, 100000L),
                "xp" to state.xp.toLong().coerceIn(0L, 10000000L),
                "seasonNumber" to state.seasonNumber.toLong().coerceIn(1L, 1000L),
                "seasonStartEpochMs" to seasonStart,
                "streakCount" to state.streakCount.toLong().coerceIn(0L, 5000L),
                "bestStreak" to state.bestStreak.toLong().coerceIn(0L, 5000L),
                "lastDailySolvedDate" to state.lastDailySolvedDate.take(20),
                "totalSolved" to state.totalSolved.toLong().coerceIn(0L, 100000L),
                "casesPlayed" to safeCasesPlayed,
                "fastestSolveSec" to safeFastest,
                "totalCoinsEarned" to state.totalCoinsEarned.toLong().coerceIn(0L, 10000000L),
                "totalScore" to state.totalScore.toLong().coerceIn(0L, 100000000L),
                "weeklySolved" to state.weeklySolved.toLong().coerceIn(0L, 5000L),
                "weeklyScore" to state.weeklyScore.toLong().coerceIn(0L, 10000000L),
                "weeklyWeekKey" to weekKey,
                "solvedCaseIds" to state.solvedCaseIds.takeLast(200),
                "badgesEarned" to state.badgesEarned.toLong().coerceIn(0L, 300000L),
                "showcaseBadges" to state.showcaseBadges.take(3),
                "friendIds" to state.friendIds.take(100),
                "packsUnlocked" to state.packsUnlocked,
                "unlockedPackIds" to state.unlockedPackIds.take(10),
                "unlockedCosmeticIds" to state.unlockedCosmeticIds.take(30),
                "lives" to state.lives.toLong().coerceIn(0L, 15L),
                "lastLifeRefillEpochMs" to lastRefill,
                "unlimitedLivesUntilEpochMs" to state.unlimitedLivesUntilEpochMs.coerceAtLeast(0L),
                "coins" to state.coins.toLong().coerceIn(0L, if (!snap.exists()) 15000L else 5000000L),
                "diamonds" to state.diamonds.toLong().coerceIn(0L, if (!snap.exists()) 500L else 100000L),
                "freeHintTokens" to state.freeHintTokens.toLong().coerceIn(0L, 1000L),
                "dailyCheckInDay" to state.dailyCheckInDay.toLong().coerceIn(0L, 7L),
                "lastCheckInDate" to state.lastCheckInDate.take(20),
                "lastLuckySpinDate" to state.lastLuckySpinDate.take(20),
                "adRewardsDate" to state.adRewardsDate.take(20),
                "adRewardsToday" to state.adRewardsToday.toLong().coerceIn(0L, 5L),
                "offlineCoinsDate" to state.offlineCoinsDate.take(20),
                "offlineCoinsToday" to state.offlineCoinsToday.toLong().coerceIn(0L, OFFLINE_DAILY_COIN_CAP.toLong()),
                "starterPackClaimed" to state.starterPackClaimed,
                "firstLaunchEpochMs" to firstLaunch,
                "claimedAchievements" to state.claimedAchievements.take(100),
                "missionDayKey" to state.missionDayKey.take(20),
                "dailyMissionProgress" to state.dailyMissionProgress.mapValues { it.value.toLong() },
                "claimedDailyMissions" to state.claimedDailyMissions.take(10),
                "dailyChestClaimed" to state.dailyChestClaimed,
                "missionWeekKey" to state.missionWeekKey.take(20),
                "weeklyMissionProgress" to state.weeklyMissionProgress.mapValues { it.value.toLong() },
                "claimedWeeklyMissions" to state.claimedWeeklyMissions.take(10),
                "winStreakInRow" to state.winStreakInRow.toLong().coerceAtLeast(0L),
                "perfectCasesCount" to state.perfectCasesCount.toLong().coerceAtLeast(0L),
                "under90Count" to state.under90Count.toLong().coerceAtLeast(0L),
                "under60Count" to state.under60Count.toLong().coerceAtLeast(0L),
                "under40Count" to state.under40Count.toLong().coerceAtLeast(0L),
                "zeroHintWinsCount" to state.zeroHintWinsCount.toLong().coerceAtLeast(0L),
                "challengesCompletedCount" to state.challengesCompletedCount.toLong().coerceAtLeast(0L),
                "referralCount" to state.referralCount.toLong().coerceAtLeast(0L),
                "referredByCode" to state.referredByCode.take(20),
                "highestRegionRank" to state.highestRegionRank.toLong().coerceAtLeast(0L),
                "soundEnabled" to settings.soundEnabled,
                "ambientRainEnabled" to settings.ambientRainEnabled,
                "darkNoirMode" to settings.darkNoirMode,
                "reduceEffects" to settings.reduceEffects,
                "dataSaverMode" to settings.dataSaverMode,
                "graphicsQuality" to GraphicsQuality.fromId(settings.graphicsQuality).id,
                "thunderEnabled" to settings.thunderEnabled,
                "googleLinked" to true,
                "facebookLinked" to state.facebookLinked,
                "storyChaptersSolved" to state.storyChaptersSolved.toLong().coerceAtLeast(0L),
                "seasonPassXp" to state.seasonPassXp.toLong().coerceAtLeast(0L),
                "seasonPassPremium" to state.seasonPassPremium,
                "seasonPassClaimedFree" to state.seasonPassClaimedFree.map { it.toLong() },
                "seasonPassClaimedPremium" to state.seasonPassClaimedPremium.map { it.toLong() },
                "clanId" to state.clanId.take(128),
                "clanWeeklyGoalClaimedWeek" to state.clanWeeklyGoalClaimedWeek.take(20),
                "tutorialCompleted" to state.tutorialCompleted,
                "hasSeenOnboarding" to state.hasSeenOnboarding,
                "lastSeenAppVersion" to state.lastSeenAppVersion.take(24),
                "languageCode" to settings.languageCode.take(8),
                "notifyDailyCase" to settings.notifyDailyCase,
                "notifyLivesFull" to settings.notifyLivesFull,
                "notifyStreakEnding" to settings.notifyStreakEnding,
                "musicVolume" to settings.musicVolume.coerceIn(0f, 1f).toDouble(),
                "sfxVolume" to settings.sfxVolume.coerceIn(0f, 1f).toDouble(),
                "audioMuted" to settings.audioMuted,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (!snap.exists()) {
                commonFields["userId"] = uid
                commonFields["createdAt"] = FieldValue.serverTimestamp()
                userRef.set(commonFields).await()
            } else {
                userRef.update(commonFields).await()
            }

            upsertLeaderboard(
                uid = uid,
                codename = cleanName,
                state = state,
                safeCasesPlayed = safeCasesPlayed.toInt(),
                safeFastest = safeFastest,
                weekKey = weekKey
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun upsertLeaderboard(
        uid: String,
        codename: String,
        state: PlayerProfileState,
        safeCasesPlayed: Int,
        safeFastest: Long,
        weekKey: String
    ) {
        val lbRef = db.collection("leaderboard").document(uid)
        val snap = lbRef.get().await()
        val safeAvatar = DetectiveAvatar.fromId(state.avatarId).id
        val safeFrame = ProfileFrame.fromId(state.frameId).id
        val winRate = if (safeCasesPlayed <= 0) 0L else ((state.totalSolved * 100f) / safeCasesPlayed).toLong().coerceIn(0L, 100L)

        val fields = mutableMapOf<String, Any>(
            "codename" to codename,
            "playerCode" to state.playerCode.ifBlank { "CC-10492" }.take(20),
            "bio" to state.bio.trim().take(60),
            "countryCode" to state.countryCode.ifBlank { "US" }.take(4),
            "region" to state.region.ifBlank { "North America" }.take(40),
            "showRegionPublic" to state.showRegionPublic,
            "avatarId" to safeAvatar,
            "frameId" to safeFrame,
            "rankPoints" to state.rankPoints.toLong().coerceIn(0L, 100000L),
            "level" to state.level.toLong().coerceIn(1L, 5000L),
            "weeklySolved" to state.weeklySolved.toLong().coerceIn(0L, 5000L),
            "weeklyScore" to state.weeklyScore.toLong().coerceIn(0L, 10000000L),
            "totalSolved" to state.totalSolved.toLong().coerceIn(0L, 100000L),
            "totalScore" to state.totalScore.toLong().coerceIn(0L, 100000000L),
            "winRatePercent" to winRate,
            "fastestSolveSec" to safeFastest,
            "streakCount" to state.streakCount.toLong().coerceIn(0L, 5000L),
            "bestStreak" to state.bestStreak.toLong().coerceIn(0L, 5000L),
            "totalCoinsEarned" to state.totalCoinsEarned.toLong().coerceIn(0L, 10000000L),
            "showcaseBadges" to state.showcaseBadges.take(3),
            "rankTitle" to state.fullRankTitle,
            "weekKey" to weekKey,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!snap.exists()) {
            fields["userId"] = uid
            fields["createdAt"] = FieldValue.serverTimestamp()
            lbRef.set(fields).await()
        } else {
            lbRef.update(fields).await()
        }
    }

    suspend fun createChallengeRecord(
        challengerUid: String,
        challengerName: String,
        caseId: String,
        score: Int,
        timeSec: Int,
        badgesLeft: Int
    ): Result<String> {
        val docRef = db.collection("challenges").document()
        return try {
            val uid = requireUserId()
            check(uid == challengerUid)
            docRef.set(
                mapOf(
                    "challengerUid" to uid,
                    "challengerName" to sanitizeCodename(challengerName),
                    "caseId" to caseId,
                    "challengerScore" to score.coerceIn(0, 3000).toLong(),
                    "challengerTimeSec" to timeSec.coerceIn(5, 3600).toLong(),
                    "challengerBadgesLeft" to badgesLeft.coerceIn(0, 3).toLong(),
                    "responderUid" to "",
                    "responderCodename" to "",
                    "responderScore" to 0L,
                    "responderTimeSec" to 0L,
                    "responderBadgesLeft" to 0L,
                    "challengerRewardClaimed" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun completeChallengeRecord(
        challengeId: String,
        responderUid: String,
        responderCodename: String,
        responderScore: Int,
        responderTimeSec: Int,
        responderBadgesLeft: Int
    ): Result<Unit> {
        val docRef = db.collection("challenges").document(challengeId)
        return try {
            val uid = requireUserId()
            check(uid == responderUid)
            docRef.update(
                mapOf(
                    "responderUid" to uid,
                    "responderCodename" to sanitizeCodename(responderCodename),
                    "responderScore" to responderScore.coerceIn(0, 3000).toLong(),
                    "responderTimeSec" to responderTimeSec.coerceIn(5, 3600).toLong(),
                    "responderBadgesLeft" to responderBadgesLeft.coerceIn(0, 3).toLong()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markChallengeRewardClaimed(challengeId: String): Result<Unit> {
        val docRef = db.collection("challenges").document(challengeId)
        return try {
            requireUserId()
            docRef.update("challengerRewardClaimed", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitReferralClaim(referredUid: String, referrerCode: String): Result<Unit> {
        val docRef = db.collection("referrals").document("ref_$referredUid")
        return try {
            val uid = requireUserId()
            check(uid == referredUid)
            docRef.set(
                mapOf(
                    "referredUid" to uid,
                    "referrerCode" to referrerCode.trim().uppercase(Locale.US).take(20),
                    "rewardGrantedToReferrer" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markReferralRewardGranted(referralDocId: String): Result<Unit> {
        val docRef = db.collection("referrals").document(referralDocId)
        return try {
            requireUserId()
            docRef.update("rewardGrantedToReferrer", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitPlayerReport(
        reporterUid: String,
        reportedUid: String,
        reportedCodename: String,
        reason: String
    ): Result<Unit> {
        val docRef = db.collection("reports").document()
        return try {
            val uid = requireUserId()
            check(uid == reporterUid)
            val cleanReason = reason.trim().take(120)
            require(cleanReason.length >= 3) { "Report reason must be at least 3 characters." }
            docRef.set(
                mapOf(
                    "reporterUid" to uid,
                    "reportedUid" to reportedUid.take(128),
                    "reportedCodename" to reportedCodename.trim().take(24).ifBlank { "Player" },
                    "reason" to cleanReason,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).delete().await()
            db.collection("leaderboard").document(uid).delete().await()
            runCatching { auth.currentUser?.delete()?.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomCase(
        userId: String,
        title: String,
        pack: CasePack,
        story: String,
        suspects: List<com.example.model.Suspect>,
        questions: List<com.example.model.ClueQuestion>,
        culpritIndex: Int,
        difficulty: DetectiveRank
    ): Result<Unit> {
        val docRef = db.collection("custom_cases").document()
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanTitle = title.trim().take(80)
            val cleanStory = story.trim().take(800)
            require(cleanTitle.length >= 3) { "Case title must be at least 3 characters." }
            require(cleanStory.length >= 15) { "Story must be at least 15 characters." }
            require(suspects.size == 4) { "Exactly 4 suspects are required." }
            require(questions.size == 5) { "Exactly 5 questions are required." }
            require(culpritIndex in 0..3) { "Culprit index must be 0..3." }

            val isVerifiedAdmin = auth.currentUser?.let {
                it.email.equals("sathishsowmya652@gmail.com", ignoreCase = true) && it.isEmailVerified
            } ?: false

            val payload = mapOf(
                "title" to cleanTitle,
                "packId" to pack.id,
                "story" to cleanStory,
                "suspects" to suspects.map { s ->
                    mapOf(
                        "name" to s.name.trim().ifBlank { "Suspect" },
                        "role" to s.role.trim().ifBlank { "Witness" },
                        "bio" to s.bio.trim().ifBlank { "No alibi recorded." },
                        "portraitTone" to s.portraitTone
                    )
                },
                "questions" to questions.map { q ->
                    mapOf(
                        "prompt" to q.prompt.trim().ifBlank { "Mystery Clue" },
                        "options" to q.options.map { opt -> opt.trim().ifBlank { "Option" } },
                        "correctIndex" to q.correctIndex.coerceIn(0, 3),
                        "revealedClue" to q.revealedClue.trim().ifBlank { "Evidence documented." }
                    )
                },
                "culpritIndex" to culpritIndex,
                "difficulty" to difficulty.label,
                "globalCase" to isVerifiedAdmin,
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private fun sanitizeCodename(raw: String): String {
        val trimmed = raw.trim().replace(Regex("\\s+"), " ")
        return when {
            trimmed.length < 2 -> "Detective"
            trimmed.length > 24 -> trimmed.take(24)
            else -> trimmed
        }
    }

    // --- Clans / Detective Agencies ---

    fun observeClans(): Flow<List<ClanDoc>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("clans")
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ClanDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<ClanDoc> { it.totalRankPoints }
                                .thenByDescending { it.weeklyCasesSolved }
                        )
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, "clans")
                    }
                    throw error
                }
        )
    }

    fun observeClanMessages(clanId: String): Flow<List<ClanMessageDoc>> = flow {
        val uid = requireUserId()
        val path = "clans/$clanId/messages"
        emitAll(
            db.collection("clans").document(clanId).collection("messages")
                .limit(60)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ClanMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createClan(
        userId: String,
        codename: String,
        name: String,
        tag: String,
        description: String,
        playerRp: Int
    ): Result<String> {
        val docRef = db.collection("clans").document()
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanName = name.trim().replace(Regex("\\s+"), " ").take(28)
            val cleanTag = tag.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(5)
            val cleanDesc = description.trim().take(100)
            require(cleanName.length >= 3) { "Agency name must be at least 3 characters." }
            require(cleanTag.length >= 2) { "Agency tag must be 2–5 letters/numbers." }
            val safeCodename = sanitizeCodename(codename)
            docRef.set(
                mapOf(
                    "name" to cleanName,
                    "tag" to cleanTag,
                    "description" to cleanDesc,
                    "leaderUid" to uid,
                    "leaderName" to safeCodename,
                    "memberUids" to listOf(uid),
                    "memberNames" to mapOf(uid to safeCodename),
                    "memberCount" to 1L,
                    "weeklyCasesSolved" to 0L,
                    "totalRankPoints" to playerRp.toLong().coerceAtLeast(0L),
                    "weekKey" to currentWeekKey(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun joinClan(userId: String, codename: String, clanId: String): Result<Unit> {
        val docRef = db.collection("clans").document(clanId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeCodename = sanitizeCodename(codename)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val clan = snap.toObject(ClanDoc::class.java)
                    ?: throw IllegalStateException("Agency no longer exists.")
                if (clan.memberUids.contains(uid)) return@runTransaction null
                if (clan.memberUids.size >= CLAN_MAX_MEMBERS) {
                    throw IllegalStateException("Agency is full ($CLAN_MAX_MEMBERS/$CLAN_MAX_MEMBERS members).")
                }
                val nextUids = clan.memberUids + uid
                val nextNames = clan.memberNames.toMutableMap().apply { put(uid, safeCodename) }
                tx.update(
                    docRef,
                    mapOf(
                        "memberUids" to nextUids,
                        "memberNames" to nextNames,
                        "memberCount" to nextUids.size.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun leaveClan(userId: String, clanId: String): Result<Unit> {
        val docRef = db.collection("clans").document(clanId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val clan = snap.toObject(ClanDoc::class.java) ?: return@runTransaction null
                val nextUids = clan.memberUids.filterNot { it == uid }
                val nextNames = clan.memberNames.toMutableMap().apply { remove(uid) }
                if (nextUids.isEmpty()) {
                    tx.delete(docRef)
                } else {
                    val nextLeader = if (clan.leaderUid == uid) nextUids.first() else clan.leaderUid
                    val nextLeaderName = nextNames[nextLeader] ?: clan.leaderName
                    tx.update(
                        docRef,
                        mapOf(
                            "leaderUid" to nextLeader,
                            "leaderName" to nextLeaderName,
                            "memberUids" to nextUids,
                            "memberNames" to nextNames,
                            "memberCount" to nextUids.size.toLong(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendClanMessage(
        userId: String,
        codename: String,
        rankTitle: String,
        clanId: String,
        text: String
    ): Result<Unit> {
        val msgRef = db.collection("clans").document(clanId).collection("messages").document()
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val clean = text.trim().take(200)
            require(clean.isNotEmpty()) { "Message cannot be empty." }
            msgRef.set(
                mapOf(
                    "senderUid" to uid,
                    "senderCodename" to sanitizeCodename(codename),
                    "senderRankTitle" to rankTitle.take(32),
                    "text" to clean,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun incrementClanProgress(clanId: String, rpDelta: Int): Result<Unit> {
        if (clanId.isBlank()) return Result.success(Unit)
        val docRef = db.collection("clans").document(clanId)
        return try {
            requireUserId()
            val curWeek = currentWeekKey()
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val clan = snap.toObject(ClanDoc::class.java) ?: return@runTransaction null
                val nextWeekly = if (clan.weekKey == curWeek) clan.weeklyCasesSolved + 1L else 1L
                tx.update(
                    docRef,
                    mapOf(
                        "weekKey" to curWeek,
                        "weeklyCasesSolved" to nextWeekly,
                        "totalRankPoints" to (clan.totalRankPoints + rpDelta.coerceAtLeast(0).toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
