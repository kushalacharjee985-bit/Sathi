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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("generations").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("savedReplies").get());
  await assertFails(unauthDb.collection("businessProfiles").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      uiLanguage: "bn",
      themeMode: "system",
      styleTwinEnabled: false,
      styleSampleMessages: [],
      totalRepliesGenerated: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("UserProfile: owner create, partial update, cross-user denial, and shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ayesha Rahman",
      email: "ayesha@example.com",
      uiLanguage: "bn",
      themeMode: "light",
      styleTwinEnabled: false,
      styleSampleMessages: ["Kemon acho bro?"],
      totalRepliesGenerated: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      uiLanguage: "en",
      styleTwinEnabled: true,
      totalRepliesGenerated: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Reject createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      uiLanguage: "en",
      themeMode: "dark",
      styleTwinEnabled: false,
      styleSampleMessages: [],
      totalRepliesGenerated: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: new Date(Date.now() - 200) }));
});

test("Generations & SavedReplies subcollections: owner CRUD & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 2000);

  // List on empty subcollection must succeed
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("generations").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("savedReplies").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("generations").doc("gen_1").set({
      userId: ALICE_UID,
      inputType: "text",
      toolUsed: "smart_reply",
      relationship: "partner",
      outputLanguage: "banglish",
      inputPreview: "Kemon acho?",
      emotion: "Warm",
      subtext: "Checking in gently",
      strategyTip: "Reply warmly",
      nextStepPrediction: "They will ask about your day",
      replies: [{ category: "polite", label: "ভদ্র ও নিরাপদ", text: "Bhalo achi, tumi kemon?" }],
      createdAt: created,
    })
  );

  // Reject unexpected @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedReplies").doc("rep_bad").set({
      id: "rep_bad",
      userId: ALICE_UID,
      category: "Polite",
      tag: "Love",
      text: "Bhalo achi",
      usageCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedReplies").doc("rep_1").set({
      userId: ALICE_UID,
      category: "Polite",
      tag: "Love",
      text: "Bhalo achi, tumi kemon?",
      usageCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedReplies").doc("rep_1").update({
      usageCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("generations").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("savedReplies").doc("rep_1").delete());
});

test("BusinessProfile: owner create/update/query & cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("businessProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      shopName: "Dhaka Craft Studio",
      deliveryInsideDhaka: 70,
      deliveryOutsideDhaka: 130,
      paymentMethods: ["bKash", "Nagad", "COD"],
      returnPolicy: "Check before rider leaves",
      autoReplyGreeting: "Assalamu Alaikum! Amader page e shagotom.",
      products: [{ name: "Cotton Panjabi", price: 1450, stockStatus: "in_stock", details: "M, L, XL" }],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("businessProfiles").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered list on top-level collection must fail
  await assertFails(aliceDb.collection("businessProfiles").get());
  await assertFails(bobDb.collection("businessProfiles").doc(ALICE_UID).get());
});
