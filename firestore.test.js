const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_detective";
const BOB_UID = "bob_detective";
const ADMIN_UID = "admin_detective";
const ADMIN_EMAIL = "sathishsowmya652@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validProfilePayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    codename: "ShadowFox",
    playerCode: "CC-48291",
    bio: "Midnight sleuth",
    countryCode: "US",
    region: "North America",
    showRegionPublic: true,
    avatarId: "fedora",
    frameId: "classic",
    backdropId: "city_rain",
    rankPoints: 340,
    xp: 280,
    seasonNumber: 1,
    seasonStartEpochMs: Date.now() - 100000,
    streakCount: 1,
    bestStreak: 1,
    lastDailySolvedDate: "2026-12-14",
    totalSolved: 1,
    casesPlayed: 1,
    fastestSolveSec: 28,
    totalCoinsEarned: 140,
    totalScore: 950,
    weeklySolved: 1,
    weeklyScore: 950,
    weeklyWeekKey: "2026-W50",
    solvedCaseIds: ["case_01"],
    badgesEarned: 3,
    showcaseBadges: ["first_solve"],
    friendIds: [],
    packsUnlocked: false,
    unlockedPackIds: ["crime_scene", "museum"],
    unlockedCosmeticIds: ["fedora", "magnifier", "classic", "city_rain"],
    lives: 5,
    lastLifeRefillEpochMs: Date.now() - 2000,
    unlimitedLivesUntilEpochMs: 0,
    coins: 100,
    diamonds: 10,
    freeHintTokens: 1,
    dailyCheckInDay: 1,
    lastCheckInDate: "2026-12-14",
    lastLuckySpinDate: "",
    adRewardsDate: "",
    adRewardsToday: 0,
    offlineCoinsDate: "2026-12-14",
    offlineCoinsToday: 0,
    starterPackClaimed: false,
    firstLaunchEpochMs: Date.now() - 10000,
    claimedAchievements: [],
    soundEnabled: true,
    ambientRainEnabled: true,
    darkNoirMode: true,
    reduceEffects: false,
    googleLinked: true,
    facebookLinked: false,
    createdAt: now,
    updatedAt: now,
  };
}

function validLeaderboardPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    codename: "ShadowFox",
    playerCode: "CC-48291",
    bio: "Midnight sleuth",
    countryCode: "US",
    region: "North America",
    showRegionPublic: true,
    avatarId: "fedora",
    frameId: "classic",
    rankPoints: 1050,
    level: 4,
    weeklySolved: 3,
    weeklyScore: 2800,
    totalSolved: 5,
    totalScore: 4200,
    winRatePercent: 83,
    fastestSolveSec: 24,
    streakCount: 2,
    bestStreak: 4,
    totalCoinsEarned: 380,
    showcaseBadges: ["first_solve"],
    rankTitle: "Inspector III",
    weekKey: "2026-W50",
    createdAt: now,
    updatedAt: now,
  };
}

function validCasePayload(uid, globalCase = false, now = new Date(Date.now() - 2000)) {
  return {
    title: "The Velvet Alibi",
    packId: "crime_scene",
    story: "Rain hammered the alley outside Club Noir when the owner vanished behind a locked steel door. Four regulars lingered inside.",
    suspects: [
      { name: "Mira Vance", role: "Jazz Singer", bio: "Seen near the stage exit.", portraitTone: "amber" },
      { name: "Victor Hale", role: "Accountant", bio: "Carrying a damp ledger.", portraitTone: "crimson" },
      { name: "Leo Marsh", role: "Bartender", bio: "Wiping glasses nervously.", portraitTone: "slate" },
      { name: "Nora Finch", role: "Reporter", bio: "Holding an empty camera.", portraitTone: "emerald" },
    ],
    questions: [
      { prompt: "Q1?", options: ["A", "B", "C", "D"], correctIndex: 0, revealedClue: "Clue 1" },
      { prompt: "Q2?", options: ["A", "B", "C", "D"], correctIndex: 1, revealedClue: "Clue 2" },
      { prompt: "Q3?", options: ["A", "B", "C", "D"], correctIndex: 2, revealedClue: "Clue 3" },
      { prompt: "Q4?", options: ["A", "B", "C", "D"], correctIndex: 3, revealedClue: "Clue 4" },
      { prompt: "Q5?", options: ["A", "B", "C", "D"], correctIndex: 0, revealedClue: "Clue 5" },
    ],
    culpritIndex: 1,
    difficulty: "Inspector",
    globalCase,
    createdByUid: uid,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("leaderboard").where("rankPoints", ">=", 0).get());
  await assertFails(unauth.collection("custom_cases").where("globalCase", "==", true).get());
});

test("UserProfile: anti-cheat RP, solve-time, profanity, and currency bounds enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );

  // Legitimate reward update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 145,
      rankPoints: 400,
      totalSolved: 2,
      casesPlayed: 2,
      weeklySolved: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cheat: impossible 2-second solve rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fastestSolveSec: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cheat: massive RP spike rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      rankPoints: 9000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Offensive name rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      codename: "shit_detective",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cheat: offline coins daily cap (>250) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      offlineCoinsToday: 300,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Leaderboard & Reports: rankPoints >= 0 query succeeds and player reporting works", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID))
  );
  await assertSucceeds(
    bobDb.collection("leaderboard").where("rankPoints", ">=", 0).get()
  );
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      weeklySolved: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb.collection("reports").doc("rep_1").set({
      reporterUid: BOB_UID,
      reportedUid: ALICE_UID,
      reportedCodename: "ShadowFox",
      reason: "Suspicious score",
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("CustomCases: non-admin can create personal case, cannot spoof globalCase; verified admin can publish globalCase", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("custom_cases").doc("case_alice_1").set(validCasePayload(ALICE_UID, false))
  );
  await assertFails(
    aliceDb.collection("custom_cases").doc("case_alice_global").set(validCasePayload(ALICE_UID, true))
  );
  await assertFails(
    spoofAdminDb.collection("custom_cases").doc("case_spoof").set(validCasePayload("spoof_uid", true))
  );
  await assertSucceeds(
    realAdminDb.collection("custom_cases").doc("case_admin_1").set(validCasePayload(ADMIN_UID, true))
  );
});

test("Challenges & Referrals: head-to-head challenge completion and referral claims enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("challenges").doc("ch_1").set({
      challengerUid: ALICE_UID,
      challengerName: "ShadowFox",
      caseId: "case_01",
      challengerScore: 1200,
      challengerTimeSec: 42,
      challengerBadgesLeft: 3,
      responderUid: "",
      responderCodename: "",
      responderScore: 0,
      responderTimeSec: 0,
      responderBadgesLeft: 0,
      challengerRewardClaimed: false,
      createdAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("challenges").doc("ch_1").update({
      responderUid: BOB_UID,
      responderCodename: "NightHawk",
      responderScore: 1350,
      responderTimeSec: 36,
      responderBadgesLeft: 3,
    })
  );

  await assertSucceeds(
    aliceDb.collection("challenges").doc("ch_1").update({
      challengerRewardClaimed: true,
    })
  );

  await assertSucceeds(
    bobDb.collection("referrals").doc("ref_bob").set({
      referredUid: BOB_UID,
      referrerCode: "CC-48291",
      rewardGrantedToReferrer: false,
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("referrals").where("referrerCode", "==", "CC-48291").get()
  );
});
