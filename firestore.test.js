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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("forum_posts").where("visibility", "==", "community").get());
  await assertFails(
    unauth.collection("forum_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      title: "HP Mati Total",
      body: "Butuh bantuan analisa jalur VBAT.",
      category: "Diagnosa",
      deviceModel: "Redmi Note 12",
      visibility: "community",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner can create and update, cross-user access denied, ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Teknisi Alice",
      levelTitle: "Pemula",
      xp: 0,
      streakDays: 1,
      studyMinutes: 10,
      completedModuleIds: [],
      completedSimIds: [],
      earnedBadgeIds: [],
      lastStudyDate: "2026-12-05",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 120,
      completedModuleIds: ["mod_multimeter"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      xp: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Quiz attempts subcollection: owner CRUD succeeds, invalid score or cross-user rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("att_1").set({
      moduleId: "mod_multimeter",
      moduleTitle: "Dasar Diagnosa & Multimeter",
      score: 100,
      correctCount: 5,
      totalQuestions: 5,
      durationSeconds: 45,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // List matches repository query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get()
  );

  // Out-of-bounds score fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("att_bad").set({
      moduleId: "mod_multimeter",
      moduleTitle: "Dasar Diagnosa & Multimeter",
      score: 150,
      correctCount: 5,
      totalQuestions: 5,
      durationSeconds: 45,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get()
  );
});

test("Forum posts, replies, and likes: community query parity, author enforcement, and negative bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      title: "Short VBAT setelah kena air",
      body: "Cek kapasitor dekat IC PMIC menunjukkan 0.003 ohm.",
      category: "Diagnosa",
      deviceModel: "Samsung A54",
      visibility: "community",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered community query succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("forum_posts").where("visibility", "==", "community").get()
  );
  await assertFails(bobDb.collection("forum_posts").get());

  // Bob cannot update or delete Alice's post
  await assertFails(
    bobDb.collection("forum_posts").doc("post_1").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("forum_posts").doc("post_1").delete());

  // Bob can reply and like Alice's post
  await assertSucceeds(
    bobDb.collection("forum_posts").doc("post_1").collection("replies").doc("rep_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Bob",
      body: "Coba suntik tegangan 1V 2A pakai MBR untuk lihat komponen panas.",
      visibility: "community",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    bobDb.collection("forum_posts").doc("post_1").collection("replies")
      .where("visibility", "==", "community").get()
  );

  await assertSucceeds(
    bobDb.collection("forum_posts").doc("post_1").collection("likes").doc(BOB_UID).set({
      postId: "post_1",
      userId: BOB_UID,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("post_1").collection("likes")
      .where("postId", "==", "post_1").get()
  );

  // Bob cannot spoof Alice's like
  await assertFails(
    bobDb.collection("forum_posts").doc("post_1").collection("likes").doc(ALICE_UID).set({
      postId: "post_1",
      userId: ALICE_UID,
      createdAt: new Date(Date.now() - 1000),
    })
  );
});
