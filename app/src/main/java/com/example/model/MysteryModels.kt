package com.example.model

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val GAME_SHARE_URL = "https://ais-pre-veegbbxcct27yix2e5inpy-985616888465.asia-northeast1.run.app"
const val OFFLINE_DAILY_COIN_CAP = 250
const val CLAN_MAX_MEMBERS = 30
const val CLAN_WEEKLY_GOAL_CASES = 15
const val CURRENT_APP_VERSION = "2.4.0"

enum class AppLanguage(val code: String, val displayName: String, val flag: String) {
    EN("en", "English", "🇺🇸"),
    ES("es", "Español", "🇪🇸"),
    FR("fr", "Français", "🇫🇷"),
    DE("de", "Deutsch", "🇩🇪");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class CasePack(
    val id: String,
    val title: String,
    val subtitle: String,
    val sceneLabel: String,
    val premiumOnly: Boolean,
    val diamondCost: Int,
    @DrawableRes val backgroundRes: Int
) {
    CRIME_SCENE(
        id = "crime_scene",
        title = "Crime Scene",
        subtitle = "Rain-slicked alleys & wet cobblestones",
        sceneLabel = "Alley Noir",
        premiumOnly = false,
        diamondCost = 0,
        backgroundRes = R.drawable.img_pack_crime_scene_1797264918333
    ),
    MUSEUM(
        id = "museum",
        title = "Midnight Museum",
        subtitle = "Shattered vitrines & vanished relics",
        sceneLabel = "Gallery Heist",
        premiumOnly = false,
        diamondCost = 0,
        backgroundRes = R.drawable.img_pack_museum_1797264918781
    ),
    MANSION(
        id = "mansion",
        title = "Stormy Mansion",
        subtitle = "Locked studies & inherited secrets",
        sceneLabel = "Gothic Manor",
        premiumOnly = true,
        diamondCost = 120,
        backgroundRes = R.drawable.img_pack_mansion_1797264917493
    ),
    TRAIN(
        id = "train",
        title = "Noir Express",
        subtitle = "Sleeper cars & midnight rails",
        sceneLabel = "Overnight Rail",
        premiumOnly = true,
        diamondCost = 160,
        backgroundRes = R.drawable.img_pack_train_1797264919076
    );

    companion object {
        fun fromId(id: String): CasePack =
            entries.firstOrNull { it.id == id } ?: CRIME_SCENE
    }
}

enum class DetectiveRank(
    val label: String,
    val minRp: Int,
    val floorProtected: Boolean
) {
    ROOKIE("Rookie", 0, true),
    CONSTABLE("Constable", 300, true),
    DETECTIVE("Detective", 600, false),
    INSPECTOR("Inspector", 1000, false),
    CHIEF_INSPECTOR("Chief Inspector", 1500, false),
    MASTER_SLEUTH("Master Sleuth", 2100, false),
    LEGEND("Legend", 2800, false);

    companion object {
        fun fromRp(rp: Int): DetectiveRank {
            val safe = rp.coerceAtLeast(0)
            return entries.lastOrNull { safe >= it.minRp } ?: ROOKIE
        }

        fun divisionForRp(rp: Int): String {
            val tier = fromRp(rp)
            val idx = entries.indexOf(tier)
            val nextMin = entries.getOrNull(idx + 1)?.minRp ?: (tier.minRp + 900)
            val span = (nextMin - tier.minRp).coerceAtLeast(1)
            val progress = (rp - tier.minRp).coerceAtLeast(0)
            val third = span / 3
            return when {
                progress >= third * 2 -> "I"
                progress >= third -> "II"
                else -> "III"
            }
        }

        fun fullTitleForRp(rp: Int): String = "${fromRp(rp).label} ${divisionForRp(rp)}"

        fun fromLabel(label: String): DetectiveRank =
            entries.firstOrNull {
                it.label.equals(label, ignoreCase = true) ||
                    label.startsWith(it.label, ignoreCase = true)
            } ?: ROOKIE
    }
}

enum class DetectiveAvatar(
    val id: String,
    val title: String,
    val coinPrice: Int,
    val diamondPrice: Int,
    val unlockedByDefault: Boolean
) {
    FEDORA("fedora", "Shadow Fedora", 0, 0, true),
    MAGNIFIER("magnifier", "Brass Lens", 0, 0, true),
    TRENCH("trench", "Midnight Trench", 220, 0, false),
    NOIR_CAT("noir_cat", "Alley Panther", 280, 0, false),
    BADGE("badge", "Gold Precinct", 0, 150, false),
    LANTERN("lantern", "Crimson Lantern", 0, 180, false);

    companion object {
        fun fromId(id: String): DetectiveAvatar =
            entries.firstOrNull { it.id == id } ?: FEDORA
    }
}

enum class ProfileFrame(
    val id: String,
    val title: String,
    val coinPrice: Int,
    val diamondPrice: Int,
    val animated: Boolean,
    val unlockedByDefault: Boolean
) {
    CLASSIC("classic", "Standard Dossier", 0, 0, false, true),
    AMBER_EDGE("amber_edge", "Amber Brass", 200, 0, false, false),
    CRIMSON_SEAL("crimson_seal", "Crimson Seal", 300, 0, false, false),
    GOLDEN_SPOTLIGHT("golden_spotlight", "Animated Spotlight", 0, 160, true, false);

    companion object {
        fun fromId(id: String): ProfileFrame =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class NoirBackdropTheme(
    val id: String,
    val title: String,
    val coinPrice: Int,
    val unlockedByDefault: Boolean
) {
    CITY_RAIN("city_rain", "Midnight Skyline", 0, true),
    NEON_FOG("neon_fog", "Amber Fog Boulevard", 320, false),
    CRIMSON_PRECINCT("crimson_precinct", "Crimson Precinct", 400, false);

    companion object {
        fun fromId(id: String): NoirBackdropTheme =
            entries.firstOrNull { it.id == id } ?: CITY_RAIN
    }
}

// --- Daily & Weekly Missions ---

enum class MissionPeriod { DAILY, WEEKLY }

data class MissionDefinition(
    val id: String,
    val period: MissionPeriod,
    val title: String,
    val description: String,
    val target: Int,
    val coinReward: Int,
    val diamondReward: Int = 0
)

object MissionCatalog {
    val dailyPool = listOf(
        MissionDefinition("d_solve_3", MissionPeriod.DAILY, "Case Sweeper", "Solve 3 cases today", 3, 60),
        MissionDefinition("d_no_badge_lost", MissionPeriod.DAILY, "Untouched Shield", "Win a case without losing a badge", 1, 50),
        MissionDefinition("d_under_90", MissionPeriod.DAILY, "Beat the Clock", "Solve a case in under 90 seconds", 1, 55),
        MissionDefinition("d_zero_hints", MissionPeriod.DAILY, "Pure Deduction", "Use 0 hints in a won case", 1, 50)
    )

    val weeklyMissions = listOf(
        MissionDefinition("w_solve_15", MissionPeriod.WEEKLY, "Weekly Closer", "Solve 15 cases this week", 15, 250, 5),
        MissionDefinition("w_streak_5", MissionPeriod.WEEKLY, "Five-Night Watch", "Reach a 5-day daily streak", 5, 200, 5),
        MissionDefinition("w_win_streak_5", MissionPeriod.WEEKLY, "Unstoppable Sleuth", "Win 5 cases in a row", 5, 300, 8)
    )

    fun dailyMissionsForDate(dateIso: String): List<MissionDefinition> {
        val hash = kotlin.math.abs(dateIso.hashCode())
        val rotated = List(dailyPool.size) { idx -> dailyPool[(hash + idx) % dailyPool.size] }
        return rotated.take(3)
    }
}

// --- 21 Bronze / Silver / Gold Achievements ---

enum class AchievementTier(val label: String) {
    LOCKED("Locked"),
    BRONZE("Bronze"),
    SILVER("Silver"),
    GOLD("Gold")
}

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val bronzeTarget: Int,
    val silverTarget: Int,
    val goldTarget: Int,
    val bronzeCoins: Int,
    val silverCoins: Int,
    val goldDiamonds: Int
)

object AchievementCatalog {
    val all = listOf(
        AchievementDefinition("ach_first_solve", "First Case Solved", "Close criminal dossiers", 1, 5, 15, 40, 80, 5),
        AchievementDefinition("ach_10_cases", "10 Cases Solved", "Solve cases across packs", 10, 25, 50, 75, 140, 10),
        AchievementDefinition("ach_100_cases", "100 Cases Solved", "Master precinct files", 25, 60, 100, 100, 200, 20),
        AchievementDefinition("ach_streak_3", "Rain Runner", "Maintain daily solve streaks", 3, 5, 10, 50, 90, 6),
        AchievementDefinition("ach_streak_7", "7-Day Streak", "Unbroken daily dedication", 7, 14, 30, 90, 180, 15),
        AchievementDefinition("ach_speed_60", "Solved in Under 60s", "Rapid deduction solves", 1, 5, 15, 60, 120, 8),
        AchievementDefinition("ach_speed_40", "Flash Deduction", "Solve under 40 seconds", 1, 3, 10, 75, 140, 10),
        AchievementDefinition("ach_perfect_case", "Perfect Case", "Win with 0 wrong answers", 1, 5, 15, 60, 120, 10),
        AchievementDefinition("ach_inspector_rank", "Reached Inspector Rank", "Climb detective rank tiers", 600, 1000, 2100, 80, 160, 15),
        AchievementDefinition("ach_region_top100", "Top 100 in My Region", "Place high in regional rank", 1, 1, 1, 100, 150, 12),
        AchievementDefinition("ach_rp_contender", "Legend Contender", "Accumulate Rank Points", 300, 1200, 2800, 70, 150, 18),
        AchievementDefinition("ach_no_hints", "Zero-Hint Purist", "Solve cases using 0 hints", 1, 5, 15, 50, 100, 8),
        AchievementDefinition("ach_crime_scene", "Alley Specialist", "Solve Crime Scene cases", 2, 4, 8, 45, 90, 6),
        AchievementDefinition("ach_museum", "Gallery Guardian", "Solve Midnight Museum cases", 2, 4, 8, 45, 90, 6),
        AchievementDefinition("ach_mansion", "Manor Detective", "Solve Stormy Mansion cases", 1, 3, 6, 60, 110, 8),
        AchievementDefinition("ach_train", "Express Tracker", "Solve Noir Express cases", 1, 3, 6, 60, 110, 8),
        AchievementDefinition("ach_coins_earned", "Coin Magnet", "Earn cumulative coins", 300, 1500, 5000, 50, 120, 10),
        AchievementDefinition("ach_cosmetics", "Dossier Style", "Unlock avatars, frames, or themes", 5, 7, 10, 60, 110, 8),
        AchievementDefinition("ach_friends", "Bureau Network", "Add detective friends", 1, 3, 5, 50, 100, 8),
        AchievementDefinition("ach_challenges", "Rival Duelist", "Complete friend challenges", 1, 3, 10, 60, 120, 10),
        AchievementDefinition("ach_referrals", "Precinct Recruiter", "Invite new detectives", 1, 3, 5, 100, 180, 15)
    )

    fun titleForId(id: String): String {
        all.firstOrNull { it.id == id }?.let { return it.title }
        return ShowcaseBadge.entries.firstOrNull { it.id == id }?.title ?: "Detective Honor"
    }

    fun progressFor(def: AchievementDefinition, player: PlayerProfileState, cases: List<MysteryCase>): Int {
        val solvedSet = player.solvedCaseIds.toSet()
        fun countPack(pack: CasePack): Int = cases.count { it.pack == pack && solvedSet.contains(it.id) }
        return when (def.id) {
            "ach_first_solve", "ach_10_cases", "ach_100_cases" -> player.totalSolved
            "ach_streak_3", "ach_streak_7" -> player.bestStreak
            "ach_speed_60" -> player.under60Count
            "ach_speed_40" -> player.under40Count
            "ach_perfect_case" -> player.perfectCasesCount
            "ach_inspector_rank", "ach_rp_contender" -> player.rankPoints
            "ach_region_top100" -> if (player.highestRegionRank in 1..100) 1 else 0
            "ach_no_hints" -> player.zeroHintWinsCount
            "ach_crime_scene" -> countPack(CasePack.CRIME_SCENE)
            "ach_museum" -> countPack(CasePack.MUSEUM)
            "ach_mansion" -> countPack(CasePack.MANSION)
            "ach_train" -> countPack(CasePack.TRAIN)
            "ach_coins_earned" -> player.totalCoinsEarned
            "ach_cosmetics" -> player.unlockedCosmeticIds.size
            "ach_friends" -> player.friendIds.size
            "ach_challenges" -> player.challengesCompletedCount
            "ach_referrals" -> player.referralCount
            else -> 0
        }
    }

    fun currentTier(def: AchievementDefinition, progress: Int): AchievementTier = when {
        progress >= def.goldTarget -> AchievementTier.GOLD
        progress >= def.silverTarget -> AchievementTier.SILVER
        progress >= def.bronzeTarget -> AchievementTier.BRONZE
        else -> AchievementTier.LOCKED
    }
}

enum class ShowcaseBadge(val id: String, val title: String, val description: String) {
    FIRST_SOLVE("first_solve", "Case Closer", "Solved your first mystery"),
    STREAK_3("streak_3", "Rain Runner", "Reached a 3-day daily streak"),
    STREAK_7("streak_7", "Midnight Owl", "Reached a 7-day daily streak"),
    SPEED_DEMON("speed_demon", "Flash Deduction", "Solved a case under 35s"),
    PERFECT_BADGES("perfect_badges", "Untouched Badge", "Solved with all 3 badges"),
    TOP_SLEUTH("top_sleuth", "Precinct Elite", "Reached Inspector rank or higher")
}

object ProfanityFilter {
    private val blocked = setOf(
        "fuck", "shit", "bitch", "asshole", "bastard", "cunt", "dick", "slut", "whore", "nigger", "faggot"
    )

    fun containsBlockedWord(text: String): Boolean {
        val lower = text.lowercase()
        return blocked.any { lower.contains(it) }
    }
}

data class Suspect(
    val name: String,
    val role: String,
    val bio: String,
    val portraitTone: String = "amber"
)

data class ClueQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val revealedClue: String
)

data class MysteryCase(
    val id: String,
    val title: String,
    val pack: CasePack,
    val story: String,
    val suspects: List<Suspect>,
    val questions: List<ClueQuestion>,
    val culpritIndex: Int,
    val difficulty: DetectiveRank = DetectiveRank.INSPECTOR,
    val customCreated: Boolean = false
)

data class StoryChapter(
    val id: String,
    val chapterNumber: Int,
    val title: String,
    val synopsis: String,
    val rewardCoins: Int,
    val rewardDiamonds: Int,
    val mysteryCase: MysteryCase
)

data class SeasonPassTier(
    val tier: Int,
    val xpRequired: Int,
    val freeLabel: String,
    val freeCoins: Int,
    val freeDiamonds: Int,
    val freeHints: Int,
    val premiumLabel: String,
    val premiumCoins: Int,
    val premiumDiamonds: Int,
    val premiumHints: Int
)

object SeasonPassCatalog {
    const val PREMIUM_UNLOCK_DIAMONDS = 80
    val tiers = listOf(
        SeasonPassTier(1, 50, "40 Coins", 40, 0, 0, "100 Coins + 1 Hint", 100, 0, 1),
        SeasonPassTier(2, 120, "1 Free Hint", 0, 0, 1, "5 Diamonds", 0, 5, 0),
        SeasonPassTier(3, 210, "75 Coins", 75, 0, 0, "150 Coins + 5 Gems", 150, 5, 0),
        SeasonPassTier(4, 320, "3 Diamonds", 0, 3, 0, "200 Coins + 2 Hints", 200, 0, 2),
        SeasonPassTier(5, 450, "120 Coins", 120, 0, 0, "12 Diamonds", 0, 12, 0),
        SeasonPassTier(6, 600, "2 Free Hints", 0, 0, 2, "250 Coins + 8 Gems", 250, 8, 0),
        SeasonPassTier(7, 780, "150 Coins", 150, 0, 0, "15 Diamonds + 2 Hints", 0, 15, 2),
        SeasonPassTier(8, 980, "6 Diamonds", 0, 6, 0, "350 Coins + 12 Gems", 350, 12, 0)
    )
}

data class HallOfFameLegend(
    val rank: Int,
    val codename: String,
    val avatarId: String,
    val rankTitle: String,
    val seasonRp: Int,
    val region: String,
    val seasonName: String
)

// --- Friend Challenge Parsing & Head-to-Head ---

data class IncomingChallenge(
    val challengeId: String,
    val caseId: String,
    val challengerUid: String,
    val challengerName: String,
    val challengerScore: Int,
    val challengerTimeSec: Int,
    val challengerBadgesLeft: Int
)

object ChallengeLinkCodec {
    fun buildShareUrl(
        challengeId: String,
        caseId: String,
        challengerUid: String,
        challengerName: String,
        score: Int,
        timeSec: Int,
        badgesLeft: Int
    ): String {
        return Uri.parse("$GAME_SHARE_URL/challenge")
            .buildUpon()
            .appendQueryParameter("id", challengeId)
            .appendQueryParameter("case", caseId)
            .appendQueryParameter("uid", challengerUid)
            .appendQueryParameter("name", challengerName)
            .appendQueryParameter("score", score.toString())
            .appendQueryParameter("time", timeSec.coerceAtLeast(5).toString())
            .appendQueryParameter("badges", badgesLeft.coerceIn(0, 3).toString())
            .build()
            .toString()
    }

    fun parseUri(uriString: String): IncomingChallenge? {
        return try {
            val uri = Uri.parse(uriString.trim())
            val caseId = uri.getQueryParameter("case")?.takeIf { it.isNotBlank() } ?: return null
            val name = uri.getQueryParameter("name")?.takeIf { it.isNotBlank() } ?: "Detective"
            val score = uri.getQueryParameter("score")?.toIntOrNull() ?: 900
            val timeSec = (uri.getQueryParameter("time")?.toIntOrNull() ?: 60).coerceAtLeast(5)
            val badges = (uri.getQueryParameter("badges")?.toIntOrNull() ?: 3).coerceIn(0, 3)
            val challengeId = uri.getQueryParameter("id")?.takeIf { it.isNotBlank() } ?: ""
            val challengerUid = uri.getQueryParameter("uid")?.takeIf { it.isNotBlank() } ?: ""
            IncomingChallenge(
                challengeId = challengeId,
                caseId = caseId,
                challengerUid = challengerUid,
                challengerName = name,
                challengerScore = score,
                challengerTimeSec = timeSec,
                challengerBadgesLeft = badges
            )
        } catch (_: Exception) {
            null
        }
    }
}

// --- Unified Player Progress & Economy Model ---

data class PlayerProfileState(
    val codename: String = "Detective_10492",
    val guestId: String = "Detective_10492",
    val playerCode: String = "CC-10492",
    val bio: String = "Midnight investigator on the trail.",
    val countryCode: String = "US",
    val region: String = "North America",
    val showRegionPublic: Boolean = true,
    val avatarId: String = DetectiveAvatar.FEDORA.id,
    val frameId: String = ProfileFrame.CLASSIC.id,
    val backdropId: String = NoirBackdropTheme.CITY_RAIN.id,
    val rankPoints: Int = 100,
    val xp: Int = 0,
    val seasonNumber: Int = 1,
    val seasonStartEpochMs: Long = 0L,
    val streakCount: Int = 0,
    val bestStreak: Int = 0,
    val lastDailySolvedDate: String = "",
    val totalSolved: Int = 0,
    val casesPlayed: Int = 0,
    val fastestSolveSec: Int = 0,
    val totalCoinsEarned: Int = 100,
    val totalScore: Int = 0,
    val weeklySolved: Int = 0,
    val weeklyScore: Int = 0,
    val weeklyWeekKey: String = "",
    val solvedCaseIds: List<String> = emptyList(),
    val badgesEarned: Int = 0,
    val showcaseBadges: List<String> = listOf("ach_first_solve"),
    val friendIds: List<String> = emptyList(),
    val packsUnlocked: Boolean = false,
    val unlockedPackIds: List<String> = listOf(CasePack.CRIME_SCENE.id, CasePack.MUSEUM.id),
    val unlockedCosmeticIds: List<String> = listOf(
        DetectiveAvatar.FEDORA.id,
        DetectiveAvatar.MAGNIFIER.id,
        ProfileFrame.CLASSIC.id,
        NoirBackdropTheme.CITY_RAIN.id
    ),
    val lives: Int = 5,
    val lastLifeRefillEpochMs: Long = 0L,
    val unlimitedLivesUntilEpochMs: Long = 0L,
    val coins: Int = 100,
    val diamonds: Int = 10,
    val freeHintTokens: Int = 1,
    val dailyCheckInDay: Int = 0,
    val lastCheckInDate: String = "",
    val lastLuckySpinDate: String = "",
    val adRewardsDate: String = "",
    val adRewardsToday: Int = 0,
    val offlineCoinsDate: String = "",
    val offlineCoinsToday: Int = 0,
    val pendingOfflineSync: Boolean = false,
    val starterPackClaimed: Boolean = false,
    val firstLaunchEpochMs: Long = 0L,
    val claimedAchievements: List<String> = emptyList(),
    // Missions & Lifetime Metrics
    val missionDayKey: String = "",
    val dailyMissionProgress: Map<String, Int> = emptyMap(),
    val claimedDailyMissions: List<String> = emptyList(),
    val dailyChestClaimed: Boolean = false,
    val missionWeekKey: String = "",
    val weeklyMissionProgress: Map<String, Int> = emptyMap(),
    val claimedWeeklyMissions: List<String> = emptyList(),
    val winStreakInRow: Int = 0,
    val perfectCasesCount: Int = 0,
    val under90Count: Int = 0,
    val under60Count: Int = 0,
    val under40Count: Int = 0,
    val zeroHintWinsCount: Int = 0,
    val challengesCompletedCount: Int = 0,
    val referralCount: Int = 0,
    val referredByCode: String = "",
    val highestRegionRank: Int = 0,
    val googleLinked: Boolean = false,
    val facebookLinked: Boolean = false,
    // Story Mode, Season Pass, Clans & Tutorial
    val storyChaptersSolved: Int = 0,
    val seasonPassXp: Int = 0,
    val seasonPassPremium: Boolean = false,
    val seasonPassClaimedFree: List<Int> = emptyList(),
    val seasonPassClaimedPremium: List<Int> = emptyList(),
    val clanId: String = "",
    val clanWeeklyGoalClaimedWeek: String = "",
    val tutorialCompleted: Boolean = false,
    val hasSeenOnboarding: Boolean = false,
    val lastSeenAppVersion: String = ""
) {
    val rank: DetectiveRank get() = DetectiveRank.fromRp(rankPoints)
    val rankDivision: String get() = DetectiveRank.divisionForRp(rankPoints)
    val fullRankTitle: String get() = DetectiveRank.fullTitleForRp(rankPoints)
    val level: Int get() = (xp / 250) + 1
    val levelProgress: Float get() = ((xp % 250) / 250f).coerceIn(0f, 1f)
    val winRatePercent: Int
        get() = if (casesPlayed <= 0) 0 else ((totalSolved * 100f) / casesPlayed).toInt().coerceIn(0, 100)

    fun isPackAccessible(pack: CasePack): Boolean {
        return !pack.premiumOnly || packsUnlocked || unlockedPackIds.contains(pack.id)
    }

    fun hasUnlimitedLives(nowMs: Long): Boolean = unlimitedLivesUntilEpochMs > nowMs
}

// --- Firestore Serialized Models ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val codename: String = "Detective",
    val playerCode: String = "CC-00001",
    val bio: String = "Midnight investigator on the trail.",
    val countryCode: String = "US",
    val region: String = "North America",
    val showRegionPublic: Boolean = true,
    val avatarId: String = DetectiveAvatar.FEDORA.id,
    val frameId: String = ProfileFrame.CLASSIC.id,
    val backdropId: String = NoirBackdropTheme.CITY_RAIN.id,
    val rankPoints: Long = 100L,
    val xp: Long = 0L,
    val seasonNumber: Long = 1L,
    val seasonStartEpochMs: Long = 0L,
    val streakCount: Long = 0L,
    val bestStreak: Long = 0L,
    val lastDailySolvedDate: String = "",
    val totalSolved: Long = 0L,
    val casesPlayed: Long = 0L,
    val fastestSolveSec: Long = 0L,
    val totalCoinsEarned: Long = 100L,
    val totalScore: Long = 0L,
    val weeklySolved: Long = 0L,
    val weeklyScore: Long = 0L,
    val weeklyWeekKey: String = "",
    val solvedCaseIds: List<String> = emptyList(),
    val badgesEarned: Long = 0L,
    val showcaseBadges: List<String> = listOf("ach_first_solve"),
    val friendIds: List<String> = emptyList(),
    val packsUnlocked: Boolean = false,
    val unlockedPackIds: List<String> = listOf(CasePack.CRIME_SCENE.id, CasePack.MUSEUM.id),
    val unlockedCosmeticIds: List<String> = listOf(
        DetectiveAvatar.FEDORA.id,
        DetectiveAvatar.MAGNIFIER.id,
        ProfileFrame.CLASSIC.id,
        NoirBackdropTheme.CITY_RAIN.id
    ),
    val lives: Long = 5L,
    val lastLifeRefillEpochMs: Long = 0L,
    val unlimitedLivesUntilEpochMs: Long = 0L,
    val coins: Long = 100L,
    val diamonds: Long = 10L,
    val freeHintTokens: Long = 1L,
    val dailyCheckInDay: Long = 0L,
    val lastCheckInDate: String = "",
    val lastLuckySpinDate: String = "",
    val adRewardsDate: String = "",
    val adRewardsToday: Long = 0L,
    val offlineCoinsDate: String = "",
    val offlineCoinsToday: Long = 0L,
    val starterPackClaimed: Boolean = false,
    val firstLaunchEpochMs: Long = 0L,
    val claimedAchievements: List<String> = emptyList(),
    val missionDayKey: String = "",
    val dailyMissionProgress: Map<String, Long> = emptyMap(),
    val claimedDailyMissions: List<String> = emptyList(),
    val dailyChestClaimed: Boolean = false,
    val missionWeekKey: String = "",
    val weeklyMissionProgress: Map<String, Long> = emptyMap(),
    val claimedWeeklyMissions: List<String> = emptyList(),
    val winStreakInRow: Long = 0L,
    val perfectCasesCount: Long = 0L,
    val under90Count: Long = 0L,
    val under60Count: Long = 0L,
    val under40Count: Long = 0L,
    val zeroHintWinsCount: Long = 0L,
    val challengesCompletedCount: Long = 0L,
    val referralCount: Long = 0L,
    val referredByCode: String = "",
    val highestRegionRank: Long = 0L,
    val soundEnabled: Boolean = true,
    val ambientRainEnabled: Boolean = true,
    val darkNoirMode: Boolean = true,
    val reduceEffects: Boolean = false,
    val dataSaverMode: Boolean = false,
    val graphicsQuality: String = "AUTO",
    val thunderEnabled: Boolean = true,
    val googleLinked: Boolean = true,
    val facebookLinked: Boolean = false,
    val storyChaptersSolved: Long = 0L,
    val seasonPassXp: Long = 0L,
    val seasonPassPremium: Boolean = false,
    val seasonPassClaimedFree: List<Long> = emptyList(),
    val seasonPassClaimedPremium: List<Long> = emptyList(),
    val clanId: String = "",
    val clanWeeklyGoalClaimedWeek: String = "",
    val tutorialCompleted: Boolean = false,
    val hasSeenOnboarding: Boolean = false,
    val lastSeenAppVersion: String = "",
    val languageCode: String = "en",
    val notifyDailyCase: Boolean = true,
    val notifyLivesFull: Boolean = true,
    val notifyStreakEnding: Boolean = true,
    val musicVolume: Double = 0.65,
    val sfxVolume: Double = 0.85,
    val audioMuted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toPlayerState(): PlayerProfileState = PlayerProfileState(
        codename = codename.ifBlank { "Detective" },
        guestId = codename.ifBlank { "Detective" },
        playerCode = playerCode.ifBlank { "CC-00001" },
        bio = bio.take(60),
        countryCode = countryCode.ifBlank { "US" },
        region = region.ifBlank { "North America" },
        showRegionPublic = showRegionPublic,
        avatarId = avatarId,
        frameId = frameId,
        backdropId = backdropId,
        rankPoints = rankPoints.toInt().coerceAtLeast(0),
        xp = xp.toInt().coerceAtLeast(0),
        seasonNumber = seasonNumber.toInt().coerceAtLeast(1),
        seasonStartEpochMs = seasonStartEpochMs,
        streakCount = streakCount.toInt().coerceAtLeast(0),
        bestStreak = bestStreak.toInt().coerceAtLeast(0),
        lastDailySolvedDate = lastDailySolvedDate,
        totalSolved = totalSolved.toInt().coerceAtLeast(0),
        casesPlayed = casesPlayed.toInt().coerceAtLeast(totalSolved.toInt()),
        fastestSolveSec = fastestSolveSec.toInt().coerceAtLeast(0),
        totalCoinsEarned = totalCoinsEarned.toInt().coerceAtLeast(0),
        totalScore = totalScore.toInt().coerceAtLeast(0),
        weeklySolved = weeklySolved.toInt().coerceAtLeast(0),
        weeklyScore = weeklyScore.toInt().coerceAtLeast(0),
        weeklyWeekKey = weeklyWeekKey,
        solvedCaseIds = solvedCaseIds,
        badgesEarned = badgesEarned.toInt().coerceAtLeast(0),
        showcaseBadges = showcaseBadges.take(3),
        friendIds = friendIds,
        packsUnlocked = packsUnlocked,
        unlockedPackIds = unlockedPackIds.ifEmpty { listOf(CasePack.CRIME_SCENE.id, CasePack.MUSEUM.id) },
        unlockedCosmeticIds = unlockedCosmeticIds.ifEmpty {
            listOf(DetectiveAvatar.FEDORA.id, DetectiveAvatar.MAGNIFIER.id, ProfileFrame.CLASSIC.id, NoirBackdropTheme.CITY_RAIN.id)
        },
        lives = lives.toInt().coerceIn(0, 15),
        lastLifeRefillEpochMs = lastLifeRefillEpochMs,
        unlimitedLivesUntilEpochMs = unlimitedLivesUntilEpochMs,
        coins = coins.toInt().coerceAtLeast(0),
        diamonds = diamonds.toInt().coerceAtLeast(0),
        freeHintTokens = freeHintTokens.toInt().coerceAtLeast(0),
        dailyCheckInDay = dailyCheckInDay.toInt().coerceIn(0, 7),
        lastCheckInDate = lastCheckInDate,
        lastLuckySpinDate = lastLuckySpinDate,
        adRewardsDate = adRewardsDate,
        adRewardsToday = adRewardsToday.toInt().coerceIn(0, 5),
        offlineCoinsDate = offlineCoinsDate,
        offlineCoinsToday = offlineCoinsToday.toInt().coerceIn(0, OFFLINE_DAILY_COIN_CAP),
        starterPackClaimed = starterPackClaimed,
        firstLaunchEpochMs = firstLaunchEpochMs,
        claimedAchievements = claimedAchievements,
        missionDayKey = missionDayKey,
        dailyMissionProgress = dailyMissionProgress.mapValues { it.value.toInt() },
        claimedDailyMissions = claimedDailyMissions,
        dailyChestClaimed = dailyChestClaimed,
        missionWeekKey = missionWeekKey,
        weeklyMissionProgress = weeklyMissionProgress.mapValues { it.value.toInt() },
        claimedWeeklyMissions = claimedWeeklyMissions,
        winStreakInRow = winStreakInRow.toInt().coerceAtLeast(0),
        perfectCasesCount = perfectCasesCount.toInt().coerceAtLeast(0),
        under90Count = under90Count.toInt().coerceAtLeast(0),
        under60Count = under60Count.toInt().coerceAtLeast(0),
        under40Count = under40Count.toInt().coerceAtLeast(0),
        zeroHintWinsCount = zeroHintWinsCount.toInt().coerceAtLeast(0),
        challengesCompletedCount = challengesCompletedCount.toInt().coerceAtLeast(0),
        referralCount = referralCount.toInt().coerceAtLeast(0),
        referredByCode = referredByCode,
        highestRegionRank = highestRegionRank.toInt().coerceAtLeast(0),
        googleLinked = googleLinked,
        facebookLinked = facebookLinked,
        storyChaptersSolved = storyChaptersSolved.toInt().coerceAtLeast(0),
        seasonPassXp = seasonPassXp.toInt().coerceAtLeast(0),
        seasonPassPremium = seasonPassPremium,
        seasonPassClaimedFree = seasonPassClaimedFree.map { it.toInt() },
        seasonPassClaimedPremium = seasonPassClaimedPremium.map { it.toInt() },
        clanId = clanId,
        clanWeeklyGoalClaimedWeek = clanWeeklyGoalClaimedWeek,
        tutorialCompleted = tutorialCompleted,
        hasSeenOnboarding = hasSeenOnboarding,
        lastSeenAppVersion = lastSeenAppVersion
    )
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val codename: String = "Detective",
    val playerCode: String = "CC-00001",
    val bio: String = "",
    val countryCode: String = "US",
    val region: String = "North America",
    val showRegionPublic: Boolean = true,
    val avatarId: String = DetectiveAvatar.FEDORA.id,
    val frameId: String = ProfileFrame.CLASSIC.id,
    val rankPoints: Long = 100L,
    val level: Long = 1L,
    val weeklySolved: Long = 0L,
    val weeklyScore: Long = 0L,
    val totalSolved: Long = 0L,
    val totalScore: Long = 0L,
    val winRatePercent: Long = 0L,
    val fastestSolveSec: Long = 0L,
    val streakCount: Long = 0L,
    val bestStreak: Long = 0L,
    val totalCoinsEarned: Long = 0L,
    val showcaseBadges: List<String> = emptyList(),
    val rankTitle: String = DetectiveRank.ROOKIE.label,
    val weekKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeDoc(
    @DocumentId val id: String = "",
    val challengerUid: String = "",
    val challengerName: String = "",
    val caseId: String = "",
    val challengerScore: Long = 0L,
    val challengerTimeSec: Long = 0L,
    val challengerBadgesLeft: Long = 3L,
    val responderUid: String = "",
    val responderCodename: String = "",
    val responderScore: Long = 0L,
    val responderTimeSec: Long = 0L,
    val responderBadgesLeft: Long = 0L,
    val challengerRewardClaimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralDoc(
    @DocumentId val id: String = "",
    val referredUid: String = "",
    val referrerCode: String = "",
    val rewardGrantedToReferrer: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SuspectDoc(
    val name: String = "",
    val role: String = "",
    val bio: String = "",
    val portraitTone: String = "amber"
)

@Keep
@IgnoreExtraProperties
data class QuestionDoc(
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val revealedClue: String = ""
)

@Keep
@IgnoreExtraProperties
data class CustomCaseDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val packId: String = CasePack.CRIME_SCENE.id,
    val story: String = "",
    val suspects: List<SuspectDoc> = emptyList(),
    val questions: List<QuestionDoc> = emptyList(),
    val culpritIndex: Long = 0L,
    val difficulty: String = DetectiveRank.INSPECTOR.label,
    val globalCase: Boolean = false,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toMysteryCase(): MysteryCase? {
        if (title.isBlank() || suspects.size != 4 || questions.size != 5) return null
        return MysteryCase(
            id = id.ifBlank { "custom_${title.hashCode()}" },
            title = title,
            pack = CasePack.fromId(packId),
            story = story,
            suspects = suspects.map {
                Suspect(
                    name = it.name,
                    role = it.role,
                    bio = it.bio,
                    portraitTone = it.portraitTone
                )
            },
            questions = questions.map {
                ClueQuestion(
                    prompt = it.prompt,
                    options = it.options.take(4),
                    correctIndex = it.correctIndex.toInt().coerceIn(0, 3),
                    revealedClue = it.revealedClue
                )
            },
            culpritIndex = culpritIndex.toInt().coerceIn(0, 3),
            difficulty = DetectiveRank.fromLabel(difficulty),
            customCreated = true
        )
    }
}

@Keep
@IgnoreExtraProperties
data class ClanDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val tag: String = "",
    val description: String = "",
    val leaderUid: String = "",
    val leaderName: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val memberCount: Long = 1L,
    val weeklyCasesSolved: Long = 0L,
    val totalRankPoints: Long = 0L,
    val weekKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClanMessageDoc(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderCodename: String = "",
    val senderRankTitle: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
