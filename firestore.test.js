const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CHARLIE_UID = "charlie_789";
const INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboard").where("eloRating", ">=", 0).get());
  await assertFails(unauthDb.collection("rooms").where("status", "==", "waiting").get());
  await assertFails(unauthDb.collection("tournaments").where("openForJoin", "==", true).get());
  await assertFails(unauthDb.collection("reports").where("reporterUid", "==", ALICE_UID).get());
});

test("User profile isolation, region, presence, blocking, and strict schema enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Grandmaster Alice",
      eloRating: 1350,
      puzzleRating: 1280,
      wins: 5,
      losses: 2,
      draws: 1,
      coins: 250,
      region: "IN",
      onlineStatus: "online",
      avatarId: "queen_star",
      frameId: "royal_gold",
      blockedUids: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ eloRating: 2500, updatedAt: now }));

  // Ghost field blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid partial update (including blocking a user & onlineStatus) succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      eloRating: 1375,
      wins: 6,
      onlineStatus: "playing",
      blockedUids: [CHARLIE_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Leaderboard public read for signed-in users and owner-only write with region", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      eloRating: 1400,
      wins: 10,
      losses: 3,
      draws: 2,
      region: "IN",
      avatarId: "king_crown",
      frameId: "royal_gold",
      updatedAt: now,
    })
  );

  // Bob can query leaderboard using aligned query
  await assertSucceeds(
    bobDb.collection("leaderboard").where("eloRating", ">=", 0).get()
  );

  // Unfiltered query rejected
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      eloRating: 100,
      updatedAt: now,
    })
  );
});

test("Online room create, join, spectator read, move, rematch request, and non-member rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_001").set({
      roomCode: "CHESS1",
      hostUid: ALICE_UID,
      hostName: "Alice",
      guestUid: "",
      guestName: "",
      memberUids: [ALICE_UID],
      privateRoom: false,
      allowSpectators: true,
      timeControl: "5+0",
      whiteTimeMs: 300000,
      blackTimeMs: 300000,
      fen: INITIAL_FEN,
      turn: "WHITE",
      lastMoveUci: "",
      movesSan: [],
      status: "waiting",
      winnerUid: "",
      resultReason: "",
      rematchRequestedBy: "",
      rematchRoomId: "",
      fairPlayStatus: "clean",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob joins room
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_001").update({
      guestUid: BOB_UID,
      guestName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      status: "active",
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Charlie CAN spectate active spectatable room (read-only), and list active spectatable rooms
  await assertSucceeds(charlieDb.collection("rooms").doc("room_001").get());
  await assertSucceeds(
    charlieDb.collection("rooms").where("allowSpectators", "==", true).where("status", "==", "active").get()
  );

  // Charlie (spectator / non-member) STILL CANNOT mutate the room
  await assertFails(
    charlieDb.collection("rooms").doc("room_001").update({
      fen: INITIAL_FEN,
      turn: "BLACK",
      lastMoveUci: "e2e4",
      movesSan: ["e4"],
      whiteTimeMs: 298000,
      blackTimeMs: 300000,
      status: "active",
      winnerUid: "",
      resultReason: "",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Alice makes a move and finishes the game
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_001").update({
      fen: "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
      turn: "BLACK",
      lastMoveUci: "e2e4",
      movesSan: ["e4"],
      whiteTimeMs: 297000,
      blackTimeMs: 300000,
      status: "finished",
      winnerUid: ALICE_UID,
      resultReason: "Resignation",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Bob can request a rematch on the finished game
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_001").update({
      rematchRequestedBy: BOB_UID,
      rematchRoomId: "room_002",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock still prevents reopening or changing winner
  await assertFails(
    bobDb.collection("rooms").doc("room_001").update({
      status: "active",
      winnerUid: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Private non-spectatable rooms hide active match from third parties", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("rooms").doc("priv_001").set({
      roomCode: "PRIV99",
      hostUid: ALICE_UID,
      hostName: "Alice",
      guestUid: "",
      guestName: "",
      memberUids: [ALICE_UID],
      privateRoom: true,
      allowSpectators: false,
      timeControl: "5+0",
      whiteTimeMs: 300000,
      blackTimeMs: 300000,
      fen: INITIAL_FEN,
      turn: "WHITE",
      lastMoveUci: "",
      movesSan: [],
      status: "waiting",
      winnerUid: "",
      resultReason: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bobDb.collection("rooms").doc("priv_001").update({
      guestUid: BOB_UID,
      guestName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      status: "active",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  await assertFails(charlieDb.collection("rooms").doc("priv_001").get());
});

test("Friends, categorized tournaments/leagues, and player reports", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID).set({
      friendUid: BOB_UID,
      friendName: "Bob",
      friendElo: 1250,
      status: "accepted",
      onlineStatus: "online",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("tournaments").doc("tour_league").set({
      title: "Royal Monthly League",
      timeControl: "5+0",
      creatorUid: ALICE_UID,
      openForJoin: true,
      participantCount: 1,
      prizeCoins: 1000,
      status: "open",
      category: "MONTHLY",
      leagueTier: "Grandmaster Gold",
      seasonName: "Season 1",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("tournaments").where("openForJoin", "==", true).get()
  );

  // Fair-play report creation & strict isolation
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_001").set({
      reporterUid: ALICE_UID,
      reportedUid: CHARLIE_UID,
      roomId: "room_001",
      reason: "stalling",
      details: "Player stalled on mate in 1",
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("reports").doc("rep_001").get());
  await assertFails(bobDb.collection("reports").doc("rep_001").get());
  await assertFails(aliceDb.collection("reports").doc("rep_001").delete());
});
