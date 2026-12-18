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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Aarav Sharma",
    email: "aarav@example.com",
    studentClass: "Class 12",
    board: "CBSE",
    subjects: ["Physics", "Chemistry", "Mathematics"],
    language: "English",
    onboardingDone: true,
    streakDays: 5,
    xp: 450,
    totalStudyMinutes: 180,
    lessonsCompleted: 8,
    dailyGoalMinutes: 120,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("study_tasks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chat_messages").get());
});

test("UserProfile: owner create, partial update, immutable createdAt, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Partial metrics update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 500,
      totalStudyMinutes: 210,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Mutating createdAt rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, new Date(Date.now() + 60000)))
  );
});

test("Chat messages & study tasks: owner CRUD and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 4000);

  // Chat message create + list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_1").set({
      userId: ALICE_UID,
      sessionId: "sess_1",
      role: "user",
      text: "Explain Newton's second law",
      subject: "Physics",
      mode: "tutor",
      language: "English",
      createdAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chat_messages").get());

  // Task create + toggle completion
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Revise Electrostatics",
      subject: "Physics",
      timeSlot: "4:00 PM - 5:00 PM",
      priority: "High",
      focusType: "Revision",
      durationMinutes: 60,
      completed: false,
      dayLabel: "Today",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_1").update({
      completed: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Notes, chapter progress, exam attempts, and study sessions validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  // SavedNote
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Gauss Law Summary",
      subject: "Physics",
      content: "Flux = q_enclosed / epsilon_0",
      source: "Scan & Solve",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set({
      id: "note_2",
      userId: ALICE_UID,
      title: "Invalid",
      subject: "Physics",
      content: "Body",
      source: "Chapter",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // ChapterProgress create + update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapter_progress").doc("phy_ch1").set({
      userId: ALICE_UID,
      subjectId: "physics",
      chapterId: "phy_ch1",
      masteryPercent: 60,
      completed: false,
      timeSpentMinutes: 45,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapter_progress").doc("phy_ch1").update({
      masteryPercent: 90,
      completed: true,
      timeSpentMinutes: 75,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // ExamAttempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts").doc("exam_1").set({
      userId: ALICE_UID,
      subject: "Mathematics",
      title: "Calculus Mock Test",
      totalQuestions: 5,
      correctAnswers: 4,
      scorePercent: 80,
      durationSeconds: 320,
      weakTopics: ["Integration by Parts"],
      createdAt: ts,
    })
  );

  // StudySession
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_sessions").doc("sess_1").set({
      userId: ALICE_UID,
      subject: "Chemistry",
      durationMinutes: 30,
      dayOfWeek: 3,
      sessionType: "Pomodoro",
      createdAt: ts,
    })
  );
});
