package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CasePack
import com.example.model.DetectiveAvatar
import com.example.model.NoirBackdropTheme
import com.example.model.OFFLINE_DAILY_COIN_CAP
import com.example.model.PlayerProfileState
import com.example.model.ProfileFrame
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import kotlin.random.Random

private val Context.caseCrackerDataStore by preferencesDataStore(name = "case_cracker_settings")

enum class ResolvedGraphicsTier(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    NORMAL("Normal"),
    HIGH("High")
}

enum class GraphicsQuality(
    val id: String,
    val title: String,
    val shortDescription: String
) {
    AUTO(
        id = "AUTO",
        title = "Auto",
        shortDescription = "Picks the best level for your device and lowers automatically if FPS drops."
    ),
    HIGH(
        id = "HIGH",
        title = "High",
        shortDescription = "All VFX: 40 confetti, rain, fog, lightning, spotlights, glow & shimmer (60 FPS)."
    ),
    NORMAL(
        id = "NORMAL",
        title = "Normal",
        shortDescription = "Main VFX: stamps, correct/wrong, coin fly, timer pulse, 20 confetti & light Home rain."
    ),
    MEDIUM(
        id = "MEDIUM",
        title = "Medium",
        shortDescription = "Important effects only: stamp slam, flashes, coin counter & subtle drift. No particles."
    ),
    LOW(
        id = "LOW",
        title = "Low",
        shortDescription = "No particles or background animation. Static backdrops & simple fades for battery."
    );

    companion object {
        fun fromId(id: String?): GraphicsQuality =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AUTO
    }
}

data class AppSettings(
    val soundEnabled: Boolean = true,
    val ambientRainEnabled: Boolean = true,
    val darkNoirMode: Boolean = true,
    val reduceEffects: Boolean = false,
    val dataSaverMode: Boolean = false,
    val graphicsQuality: String = GraphicsQuality.AUTO.id,
    val thunderEnabled: Boolean = true,
    val showFpsCounter: Boolean = false,
    val fpsDeveloperUnlocked: Boolean = false,
    val languageCode: String = "en",
    val notifyDailyCase: Boolean = true,
    val notifyLivesFull: Boolean = true,
    val notifyStreakEnding: Boolean = true,
    val lastHqSectionIndex: Int = 0,
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.85f,
    val audioMuted: Boolean = false
)

data class LocalStorageSnapshot(
    val settings: AppSettings,
    val guestModeActive: Boolean,
    val guestState: PlayerProfileState,
    val cachedDailyCaseId: String,
    val qualityTipSeen: Boolean = false
)

object RegionMapper {
    val allRegions = listOf("North America", "Europe", "Asia", "Latin America", "Middle East & Africa", "Oceania")

    fun detectCountryAndRegion(): Pair<String, String> {
        val cc = Locale.getDefault().country.uppercase(Locale.US).ifBlank { "US" }
        val region = when (cc) {
            "US", "CA", "MX" -> "North America"
            "GB", "FR", "DE", "IT", "ES", "NL", "SE", "NO", "PL", "PT", "CH" -> "Europe"
            "IN", "JP", "KR", "SG", "ID", "PH", "TH", "VN", "MY", "TW", "CN" -> "Asia"
            "BR", "AR", "CL", "CO", "PE" -> "Latin America"
            "AU", "NZ" -> "Oceania"
            else -> "Middle East & Africa"
        }
        return cc to region
    }

    fun flagEmoji(countryCode: String): String {
        val clean = countryCode.uppercase(Locale.US).take(2)
        if (clean.length != 2 || clean.any { it !in 'A'..'Z' }) return "🕵️"
        val first = Character.codePointAt(clean, 0) - 'A'.code + 0x1F1E6
        val second = Character.codePointAt(clean, 1) - 'A'.code + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }
}

private fun encodeProgressMap(map: Map<String, Int>): String =
    map.entries.joinToString("|") { "${it.key}=${it.value}" }

private fun decodeProgressMap(raw: String?): Map<String, Int> {
    if (raw.isNullOrBlank()) return emptyMap()
    return raw.split("|").mapNotNull { entry ->
        val parts = entry.split("=")
        if (parts.size == 2) {
            val v = parts[1].toIntOrNull()
            if (parts[0].isNotBlank() && v != null) parts[0] to v else null
        } else null
    }.toMap()
}

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val AMBIENT_RAIN = booleanPreferencesKey("ambient_rain_enabled")
        val DARK_NOIR_MODE = booleanPreferencesKey("dark_noir_mode")
        val REDUCE_EFFECTS = booleanPreferencesKey("reduce_effects")
        val DATA_SAVER_MODE = booleanPreferencesKey("data_saver_mode")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val THUNDER_ENABLED = booleanPreferencesKey("thunder_enabled")
        val SHOW_FPS_COUNTER = booleanPreferencesKey("show_fps_counter")
        val FPS_DEV_UNLOCKED = booleanPreferencesKey("fps_dev_unlocked")
        val QUALITY_TIP_SEEN = booleanPreferencesKey("quality_tip_seen")

        val GUEST_ACTIVE = booleanPreferencesKey("guest_active")
        val GUEST_ID = stringPreferencesKey("guest_id")
        val PLAYER_CODE = stringPreferencesKey("player_code")
        val CODENAME = stringPreferencesKey("codename")
        val BIO = stringPreferencesKey("bio")
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val REGION = stringPreferencesKey("region")
        val SHOW_REGION = booleanPreferencesKey("show_region")
        val AVATAR_ID = stringPreferencesKey("avatar_id")
        val FRAME_ID = stringPreferencesKey("frame_id")
        val BACKDROP_ID = stringPreferencesKey("backdrop_id")
        val RANK_POINTS = intPreferencesKey("rank_points")
        val XP = intPreferencesKey("xp")
        val SEASON_NUMBER = intPreferencesKey("season_number")
        val SEASON_START_MS = longPreferencesKey("season_start_ms")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val LAST_DAILY_DATE = stringPreferencesKey("last_daily_date")
        val TOTAL_SOLVED = intPreferencesKey("total_solved")
        val CASES_PLAYED = intPreferencesKey("cases_played")
        val FASTEST_SOLVE_SEC = intPreferencesKey("fastest_solve_sec")
        val TOTAL_COINS_EARNED = intPreferencesKey("total_coins_earned")
        val TOTAL_SCORE = intPreferencesKey("total_score")
        val WEEKLY_SOLVED = intPreferencesKey("weekly_solved")
        val WEEKLY_SCORE = intPreferencesKey("weekly_score")
        val WEEKLY_KEY = stringPreferencesKey("weekly_key")
        val SOLVED_IDS = stringSetPreferencesKey("solved_ids")
        val BADGES_EARNED = intPreferencesKey("badges_earned")
        val SHOWCASE_BADGES = stringSetPreferencesKey("showcase_badges")
        val FRIEND_IDS = stringSetPreferencesKey("friend_ids")
        val PACKS_UNLOCKED = booleanPreferencesKey("packs_unlocked")
        val UNLOCKED_PACKS = stringSetPreferencesKey("unlocked_packs")
        val UNLOCKED_COSMETICS = stringSetPreferencesKey("unlocked_cosmetics")
        val LIVES = intPreferencesKey("lives")
        val LAST_LIFE_REFILL_MS = longPreferencesKey("last_life_refill_ms")
        val UNLIMITED_LIVES_UNTIL_MS = longPreferencesKey("unlimited_lives_until_ms")
        val COINS = intPreferencesKey("coins")
        val DIAMONDS = intPreferencesKey("diamonds")
        val FREE_HINT_TOKENS = intPreferencesKey("free_hint_tokens")
        val DAILY_CHECKIN_DAY = intPreferencesKey("daily_checkin_day")
        val LAST_CHECKIN_DATE = stringPreferencesKey("last_checkin_date")
        val LAST_LUCKY_SPIN_DATE = stringPreferencesKey("last_lucky_spin_date")
        val AD_REWARDS_DATE = stringPreferencesKey("ad_rewards_date")
        val AD_REWARDS_TODAY = intPreferencesKey("ad_rewards_today")
        val OFFLINE_COINS_DATE = stringPreferencesKey("offline_coins_date")
        val OFFLINE_COINS_TODAY = intPreferencesKey("offline_coins_today")
        val PENDING_OFFLINE_SYNC = booleanPreferencesKey("pending_offline_sync")
        val STARTER_PACK_CLAIMED = booleanPreferencesKey("starter_pack_claimed")
        val FIRST_LAUNCH_MS = longPreferencesKey("first_launch_ms")
        val CLAIMED_ACHIEVEMENTS = stringSetPreferencesKey("claimed_achievements")
        val MISSION_DAY_KEY = stringPreferencesKey("mission_day_key")
        val DAILY_MISSION_PROGRESS = stringPreferencesKey("daily_mission_progress")
        val CLAIMED_DAILY_MISSIONS = stringSetPreferencesKey("claimed_daily_missions")
        val DAILY_CHEST_CLAIMED = booleanPreferencesKey("daily_chest_claimed")
        val MISSION_WEEK_KEY = stringPreferencesKey("mission_week_key")
        val WEEKLY_MISSION_PROGRESS = stringPreferencesKey("weekly_mission_progress")
        val CLAIMED_WEEKLY_MISSIONS = stringSetPreferencesKey("claimed_weekly_missions")
        val WIN_STREAK_IN_ROW = intPreferencesKey("win_streak_in_row")
        val PERFECT_CASES = intPreferencesKey("perfect_cases")
        val UNDER_90 = intPreferencesKey("under_90")
        val UNDER_60 = intPreferencesKey("under_60")
        val UNDER_40 = intPreferencesKey("under_40")
        val ZERO_HINT_WINS = intPreferencesKey("zero_hint_wins")
        val CHALLENGES_COMPLETED = intPreferencesKey("challenges_completed")
        val REFERRAL_COUNT = intPreferencesKey("referral_count")
        val REFERRED_BY_CODE = stringPreferencesKey("referred_by_code")
        val HIGHEST_REGION_RANK = intPreferencesKey("highest_region_rank")
        val CACHED_DAILY_CASE_ID = stringPreferencesKey("cached_daily_case_id")

        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val NOTIFY_DAILY_CASE = booleanPreferencesKey("notify_daily_case")
        val NOTIFY_LIVES_FULL = booleanPreferencesKey("notify_lives_full")
        val NOTIFY_STREAK_ENDING = booleanPreferencesKey("notify_streak_ending")
        val LAST_HQ_SECTION = intPreferencesKey("last_hq_section")

        val STORY_CHAPTERS_SOLVED = intPreferencesKey("story_chapters_solved")
        val SEASON_PASS_XP = intPreferencesKey("season_pass_xp")
        val SEASON_PASS_PREMIUM = booleanPreferencesKey("season_pass_premium")
        val SEASON_PASS_CLAIMED_FREE = stringSetPreferencesKey("season_pass_claimed_free")
        val SEASON_PASS_CLAIMED_PREMIUM = stringSetPreferencesKey("season_pass_claimed_premium")
        val CLAN_ID = stringPreferencesKey("clan_id")
        val CLAN_GOAL_CLAIMED_WEEK = stringPreferencesKey("clan_goal_claimed_week")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val LAST_SEEN_APP_VERSION = stringPreferencesKey("last_seen_app_version")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val AUDIO_MUTED = booleanPreferencesKey("audio_muted")
    }

    val snapshotFlow: Flow<LocalStorageSnapshot> = context.caseCrackerDataStore.data.map { prefs ->
        val settings = AppSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            ambientRainEnabled = prefs[Keys.AMBIENT_RAIN] ?: true,
            darkNoirMode = prefs[Keys.DARK_NOIR_MODE] ?: true,
            reduceEffects = prefs[Keys.REDUCE_EFFECTS] ?: false,
            dataSaverMode = prefs[Keys.DATA_SAVER_MODE] ?: false,
            graphicsQuality = prefs[Keys.GRAPHICS_QUALITY] ?: GraphicsQuality.AUTO.id,
            thunderEnabled = prefs[Keys.THUNDER_ENABLED] ?: true,
            showFpsCounter = prefs[Keys.SHOW_FPS_COUNTER] ?: false,
            fpsDeveloperUnlocked = prefs[Keys.FPS_DEV_UNLOCKED] ?: false,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            notifyDailyCase = prefs[Keys.NOTIFY_DAILY_CASE] ?: true,
            notifyLivesFull = prefs[Keys.NOTIFY_LIVES_FULL] ?: true,
            notifyStreakEnding = prefs[Keys.NOTIFY_STREAK_ENDING] ?: true,
            lastHqSectionIndex = (prefs[Keys.LAST_HQ_SECTION] ?: 0).coerceIn(0, 5),
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.65f).coerceIn(0f, 1f),
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            audioMuted = prefs[Keys.AUDIO_MUTED] ?: false
        )
        val num = Random.nextInt(10000, 99999)
        val defaultGuestId = prefs[Keys.GUEST_ID] ?: "Detective_$num"
        val defaultCode = prefs[Keys.PLAYER_CODE] ?: "CC-$num"
        val (detectedCc, detectedRegion) = RegionMapper.detectCountryAndRegion()
        val nowMs = System.currentTimeMillis()
        val guestState = PlayerProfileState(
            codename = prefs[Keys.CODENAME] ?: defaultGuestId,
            guestId = defaultGuestId,
            playerCode = defaultCode,
            bio = prefs[Keys.BIO] ?: "Midnight investigator on the trail.",
            countryCode = prefs[Keys.COUNTRY_CODE] ?: detectedCc,
            region = prefs[Keys.REGION] ?: detectedRegion,
            showRegionPublic = prefs[Keys.SHOW_REGION] ?: true,
            avatarId = prefs[Keys.AVATAR_ID] ?: DetectiveAvatar.FEDORA.id,
            frameId = prefs[Keys.FRAME_ID] ?: ProfileFrame.CLASSIC.id,
            backdropId = prefs[Keys.BACKDROP_ID] ?: NoirBackdropTheme.CITY_RAIN.id,
            rankPoints = prefs[Keys.RANK_POINTS] ?: 100,
            xp = prefs[Keys.XP] ?: 0,
            seasonNumber = prefs[Keys.SEASON_NUMBER] ?: 1,
            seasonStartEpochMs = prefs[Keys.SEASON_START_MS] ?: nowMs,
            streakCount = prefs[Keys.STREAK_COUNT] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            lastDailySolvedDate = prefs[Keys.LAST_DAILY_DATE] ?: "",
            totalSolved = prefs[Keys.TOTAL_SOLVED] ?: 0,
            casesPlayed = prefs[Keys.CASES_PLAYED] ?: 0,
            fastestSolveSec = prefs[Keys.FASTEST_SOLVE_SEC] ?: 0,
            totalCoinsEarned = prefs[Keys.TOTAL_COINS_EARNED] ?: 100,
            totalScore = prefs[Keys.TOTAL_SCORE] ?: 0,
            weeklySolved = prefs[Keys.WEEKLY_SOLVED] ?: 0,
            weeklyScore = prefs[Keys.WEEKLY_SCORE] ?: 0,
            weeklyWeekKey = prefs[Keys.WEEKLY_KEY] ?: "",
            solvedCaseIds = prefs[Keys.SOLVED_IDS]?.toList() ?: emptyList(),
            badgesEarned = prefs[Keys.BADGES_EARNED] ?: 0,
            showcaseBadges = prefs[Keys.SHOWCASE_BADGES]?.toList()?.take(3) ?: listOf("ach_first_solve"),
            friendIds = prefs[Keys.FRIEND_IDS]?.toList() ?: emptyList(),
            packsUnlocked = prefs[Keys.PACKS_UNLOCKED] ?: false,
            unlockedPackIds = prefs[Keys.UNLOCKED_PACKS]?.toList() ?: listOf(CasePack.CRIME_SCENE.id, CasePack.MUSEUM.id),
            unlockedCosmeticIds = prefs[Keys.UNLOCKED_COSMETICS]?.toList() ?: listOf(
                DetectiveAvatar.FEDORA.id,
                DetectiveAvatar.MAGNIFIER.id,
                ProfileFrame.CLASSIC.id,
                NoirBackdropTheme.CITY_RAIN.id
            ),
            lives = (prefs[Keys.LIVES] ?: 5).coerceIn(0, 15),
            lastLifeRefillEpochMs = prefs[Keys.LAST_LIFE_REFILL_MS] ?: nowMs,
            unlimitedLivesUntilEpochMs = prefs[Keys.UNLIMITED_LIVES_UNTIL_MS] ?: 0L,
            coins = prefs[Keys.COINS] ?: 100,
            diamonds = prefs[Keys.DIAMONDS] ?: 10,
            freeHintTokens = prefs[Keys.FREE_HINT_TOKENS] ?: 1,
            dailyCheckInDay = prefs[Keys.DAILY_CHECKIN_DAY] ?: 0,
            lastCheckInDate = prefs[Keys.LAST_CHECKIN_DATE] ?: "",
            lastLuckySpinDate = prefs[Keys.LAST_LUCKY_SPIN_DATE] ?: "",
            adRewardsDate = prefs[Keys.AD_REWARDS_DATE] ?: "",
            adRewardsToday = prefs[Keys.AD_REWARDS_TODAY] ?: 0,
            offlineCoinsDate = prefs[Keys.OFFLINE_COINS_DATE] ?: "",
            offlineCoinsToday = (prefs[Keys.OFFLINE_COINS_TODAY] ?: 0).coerceIn(0, OFFLINE_DAILY_COIN_CAP),
            pendingOfflineSync = prefs[Keys.PENDING_OFFLINE_SYNC] ?: false,
            starterPackClaimed = prefs[Keys.STARTER_PACK_CLAIMED] ?: false,
            firstLaunchEpochMs = prefs[Keys.FIRST_LAUNCH_MS] ?: nowMs,
            claimedAchievements = prefs[Keys.CLAIMED_ACHIEVEMENTS]?.toList() ?: emptyList(),
            missionDayKey = prefs[Keys.MISSION_DAY_KEY] ?: "",
            dailyMissionProgress = decodeProgressMap(prefs[Keys.DAILY_MISSION_PROGRESS]),
            claimedDailyMissions = prefs[Keys.CLAIMED_DAILY_MISSIONS]?.toList() ?: emptyList(),
            dailyChestClaimed = prefs[Keys.DAILY_CHEST_CLAIMED] ?: false,
            missionWeekKey = prefs[Keys.MISSION_WEEK_KEY] ?: "",
            weeklyMissionProgress = decodeProgressMap(prefs[Keys.WEEKLY_MISSION_PROGRESS]),
            claimedWeeklyMissions = prefs[Keys.CLAIMED_WEEKLY_MISSIONS]?.toList() ?: emptyList(),
            winStreakInRow = prefs[Keys.WIN_STREAK_IN_ROW] ?: 0,
            perfectCasesCount = prefs[Keys.PERFECT_CASES] ?: 0,
            under90Count = prefs[Keys.UNDER_90] ?: 0,
            under60Count = prefs[Keys.UNDER_60] ?: 0,
            under40Count = prefs[Keys.UNDER_40] ?: 0,
            zeroHintWinsCount = prefs[Keys.ZERO_HINT_WINS] ?: 0,
            challengesCompletedCount = prefs[Keys.CHALLENGES_COMPLETED] ?: 0,
            referralCount = prefs[Keys.REFERRAL_COUNT] ?: 0,
            referredByCode = prefs[Keys.REFERRED_BY_CODE] ?: "",
            highestRegionRank = prefs[Keys.HIGHEST_REGION_RANK] ?: 0,
            googleLinked = false,
            facebookLinked = false,
            storyChaptersSolved = prefs[Keys.STORY_CHAPTERS_SOLVED] ?: 0,
            seasonPassXp = prefs[Keys.SEASON_PASS_XP] ?: 0,
            seasonPassPremium = prefs[Keys.SEASON_PASS_PREMIUM] ?: false,
            seasonPassClaimedFree = prefs[Keys.SEASON_PASS_CLAIMED_FREE]?.mapNotNull { it.toIntOrNull() } ?: emptyList(),
            seasonPassClaimedPremium = prefs[Keys.SEASON_PASS_CLAIMED_PREMIUM]?.mapNotNull { it.toIntOrNull() } ?: emptyList(),
            clanId = prefs[Keys.CLAN_ID] ?: "",
            clanWeeklyGoalClaimedWeek = prefs[Keys.CLAN_GOAL_CLAIMED_WEEK] ?: "",
            tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
            lastSeenAppVersion = prefs[Keys.LAST_SEEN_APP_VERSION] ?: ""
        )
        LocalStorageSnapshot(
            settings = settings,
            guestModeActive = prefs[Keys.GUEST_ACTIVE] ?: false,
            guestState = guestState,
            cachedDailyCaseId = prefs[Keys.CACHED_DAILY_CASE_ID] ?: StarterCases.all.first().id,
            qualityTipSeen = prefs[Keys.QUALITY_TIP_SEEN] ?: false
        )
    }

    suspend fun ensureGuestIdentityInitialized(): String {
        var assigned = ""
        context.caseCrackerDataStore.edit { prefs ->
            val existing = prefs[Keys.GUEST_ID]
            val nowMs = System.currentTimeMillis()
            val num = Random.nextInt(10000, 99999)
            if (existing.isNullOrBlank()) {
                assigned = "Detective_$num"
                prefs[Keys.GUEST_ID] = assigned
                if (prefs[Keys.CODENAME].isNullOrBlank()) {
                    prefs[Keys.CODENAME] = assigned
                }
            } else {
                assigned = existing
            }
            if (prefs[Keys.PLAYER_CODE].isNullOrBlank()) {
                prefs[Keys.PLAYER_CODE] = "CC-$num"
            }
            if ((prefs[Keys.FIRST_LAUNCH_MS] ?: 0L) == 0L) {
                prefs[Keys.FIRST_LAUNCH_MS] = nowMs
            }
            if ((prefs[Keys.SEASON_START_MS] ?: 0L) == 0L) {
                prefs[Keys.SEASON_START_MS] = nowMs
            }
            if ((prefs[Keys.LAST_LIFE_REFILL_MS] ?: 0L) == 0L) {
                prefs[Keys.LAST_LIFE_REFILL_MS] = nowMs
            }
            if (prefs[Keys.CACHED_DAILY_CASE_ID].isNullOrBlank()) {
                prefs[Keys.CACHED_DAILY_CASE_ID] = StarterCases.getDailyCase(StarterCases.all).id
            }
        }
        return assigned
    }

    suspend fun cacheDailyCaseId(caseId: String) {
        context.caseCrackerDataStore.edit { it[Keys.CACHED_DAILY_CASE_ID] = caseId }
    }

    suspend fun setGuestModeActive(active: Boolean) {
        ensureGuestIdentityInitialized()
        context.caseCrackerDataStore.edit { it[Keys.GUEST_ACTIVE] = active }
    }

    suspend fun saveGuestState(state: PlayerProfileState) {
        context.caseCrackerDataStore.edit { prefs ->
            prefs[Keys.GUEST_ID] = state.guestId.ifBlank { state.codename }
            prefs[Keys.PLAYER_CODE] = state.playerCode
            prefs[Keys.CODENAME] = state.codename
            prefs[Keys.BIO] = state.bio.take(60)
            prefs[Keys.COUNTRY_CODE] = state.countryCode
            prefs[Keys.REGION] = state.region
            prefs[Keys.SHOW_REGION] = state.showRegionPublic
            prefs[Keys.AVATAR_ID] = state.avatarId
            prefs[Keys.FRAME_ID] = state.frameId
            prefs[Keys.BACKDROP_ID] = state.backdropId
            prefs[Keys.RANK_POINTS] = state.rankPoints.coerceAtLeast(0)
            prefs[Keys.XP] = state.xp.coerceAtLeast(0)
            prefs[Keys.SEASON_NUMBER] = state.seasonNumber.coerceAtLeast(1)
            if (state.seasonStartEpochMs > 0L) {
                prefs[Keys.SEASON_START_MS] = state.seasonStartEpochMs
            }
            prefs[Keys.STREAK_COUNT] = state.streakCount
            prefs[Keys.BEST_STREAK] = state.bestStreak
            prefs[Keys.LAST_DAILY_DATE] = state.lastDailySolvedDate
            prefs[Keys.TOTAL_SOLVED] = state.totalSolved
            prefs[Keys.CASES_PLAYED] = state.casesPlayed
            prefs[Keys.FASTEST_SOLVE_SEC] = state.fastestSolveSec
            prefs[Keys.TOTAL_COINS_EARNED] = state.totalCoinsEarned
            prefs[Keys.TOTAL_SCORE] = state.totalScore
            prefs[Keys.WEEKLY_SOLVED] = state.weeklySolved
            prefs[Keys.WEEKLY_SCORE] = state.weeklyScore
            prefs[Keys.WEEKLY_KEY] = state.weeklyWeekKey
            prefs[Keys.SOLVED_IDS] = state.solvedCaseIds.toSet()
            prefs[Keys.BADGES_EARNED] = state.badgesEarned
            prefs[Keys.SHOWCASE_BADGES] = state.showcaseBadges.take(3).toSet()
            prefs[Keys.FRIEND_IDS] = state.friendIds.toSet()
            prefs[Keys.PACKS_UNLOCKED] = state.packsUnlocked
            prefs[Keys.UNLOCKED_PACKS] = state.unlockedPackIds.toSet()
            prefs[Keys.UNLOCKED_COSMETICS] = state.unlockedCosmeticIds.toSet()
            prefs[Keys.LIVES] = state.lives.coerceIn(0, 15)
            prefs[Keys.LAST_LIFE_REFILL_MS] = state.lastLifeRefillEpochMs
            prefs[Keys.UNLIMITED_LIVES_UNTIL_MS] = state.unlimitedLivesUntilEpochMs
            prefs[Keys.COINS] = state.coins.coerceAtLeast(0)
            prefs[Keys.DIAMONDS] = state.diamonds.coerceAtLeast(0)
            prefs[Keys.FREE_HINT_TOKENS] = state.freeHintTokens.coerceAtLeast(0)
            prefs[Keys.DAILY_CHECKIN_DAY] = state.dailyCheckInDay
            prefs[Keys.LAST_CHECKIN_DATE] = state.lastCheckInDate
            prefs[Keys.LAST_LUCKY_SPIN_DATE] = state.lastLuckySpinDate
            prefs[Keys.AD_REWARDS_DATE] = state.adRewardsDate
            prefs[Keys.AD_REWARDS_TODAY] = state.adRewardsToday
            prefs[Keys.OFFLINE_COINS_DATE] = state.offlineCoinsDate
            prefs[Keys.OFFLINE_COINS_TODAY] = state.offlineCoinsToday.coerceIn(0, OFFLINE_DAILY_COIN_CAP)
            prefs[Keys.PENDING_OFFLINE_SYNC] = state.pendingOfflineSync
            prefs[Keys.STARTER_PACK_CLAIMED] = state.starterPackClaimed
            if (state.firstLaunchEpochMs > 0L) {
                prefs[Keys.FIRST_LAUNCH_MS] = state.firstLaunchEpochMs
            }
            prefs[Keys.CLAIMED_ACHIEVEMENTS] = state.claimedAchievements.toSet()
            prefs[Keys.MISSION_DAY_KEY] = state.missionDayKey
            prefs[Keys.DAILY_MISSION_PROGRESS] = encodeProgressMap(state.dailyMissionProgress)
            prefs[Keys.CLAIMED_DAILY_MISSIONS] = state.claimedDailyMissions.toSet()
            prefs[Keys.DAILY_CHEST_CLAIMED] = state.dailyChestClaimed
            prefs[Keys.MISSION_WEEK_KEY] = state.missionWeekKey
            prefs[Keys.WEEKLY_MISSION_PROGRESS] = encodeProgressMap(state.weeklyMissionProgress)
            prefs[Keys.CLAIMED_WEEKLY_MISSIONS] = state.claimedWeeklyMissions.toSet()
            prefs[Keys.WIN_STREAK_IN_ROW] = state.winStreakInRow
            prefs[Keys.PERFECT_CASES] = state.perfectCasesCount
            prefs[Keys.UNDER_90] = state.under90Count
            prefs[Keys.UNDER_60] = state.under60Count
            prefs[Keys.UNDER_40] = state.under40Count
            prefs[Keys.ZERO_HINT_WINS] = state.zeroHintWinsCount
            prefs[Keys.CHALLENGES_COMPLETED] = state.challengesCompletedCount
            prefs[Keys.REFERRAL_COUNT] = state.referralCount
            prefs[Keys.REFERRED_BY_CODE] = state.referredByCode
            prefs[Keys.HIGHEST_REGION_RANK] = state.highestRegionRank
            prefs[Keys.STORY_CHAPTERS_SOLVED] = state.storyChaptersSolved
            prefs[Keys.SEASON_PASS_XP] = state.seasonPassXp
            prefs[Keys.SEASON_PASS_PREMIUM] = state.seasonPassPremium
            prefs[Keys.SEASON_PASS_CLAIMED_FREE] = state.seasonPassClaimedFree.map { it.toString() }.toSet()
            prefs[Keys.SEASON_PASS_CLAIMED_PREMIUM] = state.seasonPassClaimedPremium.map { it.toString() }.toSet()
            prefs[Keys.CLAN_ID] = state.clanId
            prefs[Keys.CLAN_GOAL_CLAIMED_WEEK] = state.clanWeeklyGoalClaimedWeek
            prefs[Keys.TUTORIAL_COMPLETED] = state.tutorialCompleted
            prefs[Keys.HAS_SEEN_ONBOARDING] = state.hasSeenOnboarding
            prefs[Keys.LAST_SEEN_APP_VERSION] = state.lastSeenAppVersion
        }
    }

    suspend fun clearGuestSessionAndProgress() {
        val num = Random.nextInt(10000, 99999)
        val freshId = "Detective_$num"
        val nowMs = System.currentTimeMillis()
        val (cc, reg) = RegionMapper.detectCountryAndRegion()
        context.caseCrackerDataStore.edit { prefs ->
            prefs[Keys.GUEST_ACTIVE] = false
            prefs[Keys.GUEST_ID] = freshId
            prefs[Keys.PLAYER_CODE] = "CC-$num"
            prefs[Keys.CODENAME] = freshId
            prefs[Keys.BIO] = "Midnight investigator on the trail."
            prefs[Keys.COUNTRY_CODE] = cc
            prefs[Keys.REGION] = reg
            prefs[Keys.SHOW_REGION] = true
            prefs[Keys.AVATAR_ID] = DetectiveAvatar.FEDORA.id
            prefs[Keys.FRAME_ID] = ProfileFrame.CLASSIC.id
            prefs[Keys.BACKDROP_ID] = NoirBackdropTheme.CITY_RAIN.id
            prefs[Keys.RANK_POINTS] = 100
            prefs[Keys.XP] = 0
            prefs[Keys.SEASON_NUMBER] = 1
            prefs[Keys.SEASON_START_MS] = nowMs
            prefs[Keys.STREAK_COUNT] = 0
            prefs[Keys.BEST_STREAK] = 0
            prefs[Keys.LAST_DAILY_DATE] = ""
            prefs[Keys.TOTAL_SOLVED] = 0
            prefs[Keys.CASES_PLAYED] = 0
            prefs[Keys.FASTEST_SOLVE_SEC] = 0
            prefs[Keys.TOTAL_COINS_EARNED] = 100
            prefs[Keys.TOTAL_SCORE] = 0
            prefs[Keys.WEEKLY_SOLVED] = 0
            prefs[Keys.WEEKLY_SCORE] = 0
            prefs[Keys.WEEKLY_KEY] = ""
            prefs[Keys.SOLVED_IDS] = emptySet()
            prefs[Keys.BADGES_EARNED] = 0
            prefs[Keys.SHOWCASE_BADGES] = setOf("ach_first_solve")
            prefs[Keys.FRIEND_IDS] = emptySet()
            prefs[Keys.PACKS_UNLOCKED] = false
            prefs[Keys.UNLOCKED_PACKS] = setOf(CasePack.CRIME_SCENE.id, CasePack.MUSEUM.id)
            prefs[Keys.UNLOCKED_COSMETICS] = setOf(
                DetectiveAvatar.FEDORA.id,
                DetectiveAvatar.MAGNIFIER.id,
                ProfileFrame.CLASSIC.id,
                NoirBackdropTheme.CITY_RAIN.id
            )
            prefs[Keys.LIVES] = 5
            prefs[Keys.LAST_LIFE_REFILL_MS] = nowMs
            prefs[Keys.UNLIMITED_LIVES_UNTIL_MS] = 0L
            prefs[Keys.COINS] = 100
            prefs[Keys.DIAMONDS] = 10
            prefs[Keys.FREE_HINT_TOKENS] = 1
            prefs[Keys.DAILY_CHECKIN_DAY] = 0
            prefs[Keys.LAST_CHECKIN_DATE] = ""
            prefs[Keys.LAST_LUCKY_SPIN_DATE] = ""
            prefs[Keys.AD_REWARDS_DATE] = ""
            prefs[Keys.AD_REWARDS_TODAY] = 0
            prefs[Keys.OFFLINE_COINS_DATE] = ""
            prefs[Keys.OFFLINE_COINS_TODAY] = 0
            prefs[Keys.PENDING_OFFLINE_SYNC] = false
            prefs[Keys.STARTER_PACK_CLAIMED] = false
            prefs[Keys.FIRST_LAUNCH_MS] = nowMs
            prefs[Keys.CLAIMED_ACHIEVEMENTS] = emptySet()
            prefs[Keys.MISSION_DAY_KEY] = ""
            prefs[Keys.DAILY_MISSION_PROGRESS] = ""
            prefs[Keys.CLAIMED_DAILY_MISSIONS] = emptySet()
            prefs[Keys.DAILY_CHEST_CLAIMED] = false
            prefs[Keys.MISSION_WEEK_KEY] = ""
            prefs[Keys.WEEKLY_MISSION_PROGRESS] = ""
            prefs[Keys.CLAIMED_WEEKLY_MISSIONS] = emptySet()
            prefs[Keys.WIN_STREAK_IN_ROW] = 0
            prefs[Keys.PERFECT_CASES] = 0
            prefs[Keys.UNDER_90] = 0
            prefs[Keys.UNDER_60] = 0
            prefs[Keys.UNDER_40] = 0
            prefs[Keys.ZERO_HINT_WINS] = 0
            prefs[Keys.CHALLENGES_COMPLETED] = 0
            prefs[Keys.REFERRAL_COUNT] = 0
            prefs[Keys.REFERRED_BY_CODE] = ""
            prefs[Keys.HIGHEST_REGION_RANK] = 0
            prefs[Keys.STORY_CHAPTERS_SOLVED] = 0
            prefs[Keys.SEASON_PASS_XP] = 0
            prefs[Keys.SEASON_PASS_PREMIUM] = false
            prefs[Keys.SEASON_PASS_CLAIMED_FREE] = emptySet()
            prefs[Keys.SEASON_PASS_CLAIMED_PREMIUM] = emptySet()
            prefs[Keys.CLAN_ID] = ""
            prefs[Keys.CLAN_GOAL_CLAIMED_WEEK] = ""
            prefs[Keys.TUTORIAL_COMPLETED] = false
            prefs[Keys.HAS_SEEN_ONBOARDING] = false
            prefs[Keys.LAST_SEEN_APP_VERSION] = ""
        }
    }

    suspend fun markQualityTipSeen() {
        context.caseCrackerDataStore.edit { it[Keys.QUALITY_TIP_SEEN] = true }
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.caseCrackerDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = settings.soundEnabled
            prefs[Keys.AMBIENT_RAIN] = settings.ambientRainEnabled
            prefs[Keys.DARK_NOIR_MODE] = settings.darkNoirMode
            prefs[Keys.REDUCE_EFFECTS] = settings.reduceEffects
            prefs[Keys.DATA_SAVER_MODE] = settings.dataSaverMode
            prefs[Keys.GRAPHICS_QUALITY] = settings.graphicsQuality
            prefs[Keys.THUNDER_ENABLED] = settings.thunderEnabled
            prefs[Keys.SHOW_FPS_COUNTER] = settings.showFpsCounter
            prefs[Keys.FPS_DEV_UNLOCKED] = settings.fpsDeveloperUnlocked
            prefs[Keys.LANGUAGE_CODE] = settings.languageCode
            prefs[Keys.NOTIFY_DAILY_CASE] = settings.notifyDailyCase
            prefs[Keys.NOTIFY_LIVES_FULL] = settings.notifyLivesFull
            prefs[Keys.NOTIFY_STREAK_ENDING] = settings.notifyStreakEnding
            prefs[Keys.LAST_HQ_SECTION] = settings.lastHqSectionIndex.coerceIn(0, 5)
            prefs[Keys.MUSIC_VOLUME] = settings.musicVolume.coerceIn(0f, 1f)
            prefs[Keys.SFX_VOLUME] = settings.sfxVolume.coerceIn(0f, 1f)
            prefs[Keys.AUDIO_MUTED] = settings.audioMuted
        }
    }
}
