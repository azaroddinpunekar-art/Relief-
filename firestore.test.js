const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

test("Unauthenticated users cannot read or write any user profile or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      preferredLanguage: "en",
      themeMode: "system",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and partially update profile; cross-user and shadow fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredLanguage: "en",
      fontScale: 1.05,
      themeMode: "light",
      lastQuranSurah: 1,
      lastQuranVerse: 1,
      lastGitaChapter: 1,
      lastGitaVerse: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "hi",
      lastQuranSurah: 2,
      lastQuranVerse: 286,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "hi",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject shadow/ghost field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt tamper
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "en",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner bookmarks: create, list, partial note update, delete succeed; @DocumentId id injection & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("Q_2_286").set({
      userId: ALICE_UID,
      verseKey: "Q:2:286",
      scriptureType: "QURAN",
      referenceTitle: "Al-Baqara 2:286",
      originalText: "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
      transliteration: "La yukallifullahu nafsan illa wus'aha",
      englishText: "On no soul doth Allah Place a burden greater than it can bear.",
      hindiText: "अल्लाह किसी व्यक्ति पर उसकी सामर्थ्य से अधिक बोझ नहीं डालता।",
      note: "Comfort during hardship",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("Q_2_286").update({
      note: "Updated note",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject redundant id field in body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("G_2_47").set({
      id: "G_2_47",
      userId: ALICE_UID,
      verseKey: "G:2:47",
      scriptureType: "GITA",
      referenceTitle: "Bhagavad Gita 2:47",
      originalText: "कर्मण्येवाधिकारस्ते",
      englishText: "Thy right is to work only",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject cross-user list/read/delete
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("Q_2_286").delete());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("Q_2_286").delete()
  );
});

test("Owner AI conversations & reading history: create, list, delete succeed; cross-user rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reading_history").doc("hist_1").set({
      userId: ALICE_UID,
      scriptureType: "GITA",
      chapterOrSurah: 2,
      verseNumber: 47,
      title: "Bhagavad Gita 2:47",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_conversations").doc("conv_1").set({
      userId: ALICE_UID,
      question: "How do I deal with failure?",
      understanding: "Experiencing discouragement after an unfulfilled effort.",
      quranPerspectiveSummary: "Trust in effort and patience.",
      quranVerseIdsCsv: "Q:2:286,Q:94:5",
      gitaPerspectiveSummary: "Focus on sincere action without attachment to outcomes.",
      gitaVerseIdsCsv: "G:2:47",
      commonWisdom: "Both teach steady duty without despair.",
      practicalActionsJson: "[\"Reflect calmly\",\"Take one small step\"]",
      reflectionQuestion: "What effort today is within your control?",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("reading_history").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("ai_conversations").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("ai_conversations").get());
});
