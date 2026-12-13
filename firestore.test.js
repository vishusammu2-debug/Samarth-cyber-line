const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_123";
const BOB_UID = "bob_student_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, nowDate) {
  return {
    userId: uid,
    displayName: "Priya",
    email: "priya@example.com",
    phone: "+91 98765 43210",
    avatarId: "cyber_shield",
    language: "English",
    offlineModeEnabled: true,
    xpPoints: 250,
    learningLevel: "Beginner",
    completedLessonIds: ["lesson_phishing"],
    watchedVideoIds: ["video_phishing"],
    completedLabIds: ["lab_phishing"],
    completedChallengeIds: [],
    totalQuizzesTaken: 1,
    averageQuizScore: 80,
    createdAt: nowDate,
    updatedAt: nowDate,
  };
}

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

test("Unauthenticated users cannot read or write student profiles or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, past)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("certificates").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chatMessages").get());
});

test("Student can create, read, and partially update their own profile while immutable fields are locked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Edit profile identity & settings
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Rahul",
      phone: "+91 99999 11111",
      language: "Hinglish",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Update learning progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xpPoints: 500,
      learningLevel: "Defender",
      completedLessonIds: ["lesson_phishing", "lesson_passwords"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacker",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or modify Alice's profile or subcollections", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_basics").set({
      userId: ALICE_UID,
      trackId: "track_basics",
      trackTitle: "Cyber Defense Foundations",
      recipientName: "Priya",
      scorePercent: 90,
      credentialCode: "SAM-ALICE-01",
      issuedAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Bob" }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("certificates").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_basics").get());
});

test("Quiz attempts, certificates, and chat messages subcollections enforce schema & ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // QuizAttempt create + list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("attempt_1").set({
      userId: ALICE_UID,
      topicId: "phishing",
      topicTitle: "Phishing & UPI Scam Defense",
      scorePercent: 85,
      correctCount: 5,
      totalQuestions: 6,
      aiGenerated: false,
      createdAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  // Immutable quiz attempt update rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("attempt_1").update({ scorePercent: 100 })
  );

  // Certificate create + recipientName sync update + list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_1").set({
      userId: ALICE_UID,
      trackId: "track_1",
      trackTitle: "SAMARTH Cyber Defender",
      recipientName: "Priya",
      scorePercent: 88,
      credentialCode: "SAM-ALICE-101",
      issuedAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_1").update({
      recipientName: "Priya Sharma",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("certificates").get());

  // Chat messages create + list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_1").set({
      userId: ALICE_UID,
      role: "user",
      tutorId: "samarth_ai",
      content: "How do I spot a fake UPI payment link?",
      createdAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").get());
});
