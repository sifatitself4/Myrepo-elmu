const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "sifat_admin_uid";
const ADMIN_EMAIL = "kaisursifat999@gmail.com";
const NOURIN_UID = "nourin_uid";
const OTHER_UID = "other_visitor_uid";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function verifiedAdminDb() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
}

function spoofedAdminDb() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
}

function nourinDb() {
  return testEnv.authenticatedContext(NOURIN_UID, {
    email: "nourin@example.com",
    email_verified: true,
  }).firestore();
}

function otherDb() {
  return testEnv.authenticatedContext(OTHER_UID, {
    email: "stranger@example.com",
    email_verified: true,
  }).firestore();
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

test("Unauthenticated user: denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("universe_config").doc("main").get());
  await assertFails(unauth.collection("universe_memories").where("published", "==", true).get());
  await assertFails(unauth.collection("universe_surprises").where("published", "==", true).get());
  await assertFails(unauth.collection("universe_voices").where("published", "==", true).get());
  await assertFails(unauth.collection("ai_memories").where("approvedForAi", "==", true).get());
  await assertFails(unauth.collection("users").doc(NOURIN_UID).collection("universe_state").doc("progress").get());
});

test("Email Spoofing Test: unverified admin email cannot write admin content", async () => {
  const spoofDb = spoofedAdminDb();
  const past = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("universe_memories").doc("mem_1").set({
      section: "FAVOURITE_MOMENTS",
      title: "Spoofed Memory",
      caption: "Should fail",
      dateLabel: "",
      personalMessage: "Trying to bypass admin check",
      audioDurationSec: 0,
      published: true,
      ownerId: "spoof_uid",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    spoofDb.collection("universe_config").doc("main").set({
      published: true,
      welcomeSubtitle: "Hijacked",
      anniversaryDateIso: "",
      anniversaryTitle: "Hijacked",
      proposalLetter: "Hijacked",
      finalLetter: "Hijacked",
      musicTrackTitle: "Hijacked",
      aiPersonaNotes: "Hijacked",
      updatedBy: "spoof_uid",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Admin Studio: verified admin creates/updates memory, surprise, voice, ai_memory, and config", async () => {
  const admin = verifiedAdminDb();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    admin.collection("universe_config").doc("main").set({
      published: true,
      welcomeSubtitle: "A universe created just for you.",
      anniversaryDateIso: "2027-02-14",
      anniversaryTitle: "Our Anniversary",
      proposalLetter: "Letter text",
      finalLetter: "Final letter text",
      musicTrackTitle: "Starlight",
      aiPersonaNotes: "Warm and affectionate",
      updatedBy: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admin.collection("universe_memories").doc("mem_1").set({
      section: "PHOTOGRAPHS",
      title: "First Sunset",
      caption: "Golden sky",
      dateLabel: "14 Feb",
      personalMessage: "Unforgettable evening",
      audioDurationSec: 0,
      published: true,
      ownerId: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admin.collection("universe_memories").doc("mem_draft").set({
      section: "PERSONAL_LETTERS",
      title: "Draft Letter",
      caption: "Private draft",
      dateLabel: "",
      personalMessage: "Not published yet",
      audioDurationSec: 0,
      published: false,
      ownerId: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update on memory preserves createdAt and ownerId
  await assertSucceeds(
    admin.collection("universe_memories").doc("mem_1").update({
      title: "First Sunset Together",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow Update Test: ghost field rejected
  await assertFails(
    admin.collection("universe_memories").doc("mem_1").update({
      ghostField: "hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // ID Poisoning Guard: bad doc id rejected
  await assertFails(
    admin.collection("universe_memories").doc("bad id!").set({
      section: "PHOTOGRAPHS",
      title: "Bad ID",
      caption: "",
      dateLabel: "",
      personalMessage: "Msg",
      audioDurationSec: 0,
      published: true,
      ownerId: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Future timestamp rejected
  await assertFails(
    admin.collection("universe_surprises").doc("sup_future").set({
      kind: "COMPLIMENT",
      title: "Future",
      message: "Hello",
      doorNumber: 0,
      published: true,
      ownerId: ADMIN_UID,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admin.collection("universe_surprises").doc("sup_1").set({
      kind: "COMPLIMENT",
      title: "Sweet Note",
      message: "Your smile lights up my whole day.",
      doorNumber: 1,
      published: true,
      ownerId: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admin.collection("universe_voices").doc("voice_1").set({
      category: "GOOD_MORNING",
      title: "Morning Sunshine",
      caption: "Have a lovely morning",
      durationSec: 12,
      sourceKind: "TEXT_NOTE",
      published: true,
      ownerId: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admin.collection("ai_memories").doc("aimem_1").set({
      category: "Favorites",
      title: "Favorite Snack",
      content: "Nourin loves cozy evening tea and rain.",
      approvedForAi: true,
      ownerId: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Visitor query alignment & Admin isolation: visitor reads published only and cannot mutate admin docs", async () => {
  const admin = verifiedAdminDb();
  const visitor = nourinDb();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    admin.collection("universe_memories").doc("mem_pub").set({
      section: "FAVOURITE_MOMENTS",
      title: "Published",
      caption: "",
      dateLabel: "",
      personalMessage: "Visible to Nourin",
      audioDurationSec: 0,
      published: true,
      ownerId: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    admin.collection("universe_memories").doc("mem_priv").set({
      section: "FAVOURITE_MOMENTS",
      title: "Unpublished",
      caption: "",
      dateLabel: "",
      personalMessage: "Draft only",
      audioDurationSec: 0,
      published: false,
      ownerId: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered published query succeeds
  await assertSucceeds(
    visitor.collection("universe_memories").where("published", "==", true).get()
  );

  // Unfiltered query rejected for non-admin visitor
  await assertFails(visitor.collection("universe_memories").get());

  // Direct get of unpublished draft rejected for visitor
  await assertFails(visitor.collection("universe_memories").doc("mem_priv").get());

  // Visitor cannot create, update, or delete admin content
  await assertFails(
    visitor.collection("universe_memories").doc("mem_pub").update({
      title: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(visitor.collection("universe_memories").doc("mem_pub").delete());
});

test("User-scoped privacy: date plans, universe progress, and Sifat AI chats are isolated per user", async () => {
  const nourin = nourinDb();
  const stranger = otherDb();
  const past = new Date(Date.now() - 4000);

  await assertSucceeds(
    nourin.collection("users").doc(NOURIN_UID).collection("universe_state").doc("progress").set({
      userId: NOURIN_UID,
      currentChapter: 2,
      kissesCount: 500,
      dateProposalAccepted: false,
      proposalChoice: "NONE",
      quizBestScore: 80,
      visitCount: 1,
      reducedMotion: false,
      aiMemoryEnabled: true,
      aiVoiceOutputEnabled: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    nourin.collection("users").doc(NOURIN_UID).collection("date_plans").doc("plan_1").set({
      userId: NOURIN_UID,
      dateLabel: "Friday Evening",
      timeLabel: "7:00 PM",
      location: "Lakeside Cafe",
      activity: "Dinner",
      notes: "Window seat",
      confirmed: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    nourin.collection("users").doc(NOURIN_UID).collection("chat_messages").doc("msg_1").set({
      userId: NOURIN_UID,
      role: "user",
      text: "Heyyy Sifat AI!",
      personalityMode: "ROMANTIC",
      clientTimestampMs: 1700000000000,
      createdAt: past,
    })
  );

  // Another signed-in user cannot read or tamper with Nourin's private data
  await assertFails(
    stranger.collection("users").doc(NOURIN_UID).collection("date_plans").get()
  );
  await assertFails(
    stranger.collection("users").doc(NOURIN_UID).collection("chat_messages").get()
  );
  await assertFails(
    stranger.collection("users").doc(NOURIN_UID).collection("universe_state").doc("progress").get()
  );

  // Nourin cannot spoof someone else's userId inside her own subcollection
  await assertFails(
    nourin.collection("users").doc(NOURIN_UID).collection("date_plans").doc("plan_bad").set({
      userId: OTHER_UID,
      dateLabel: "Friday",
      timeLabel: "7:00 PM",
      location: "Cafe",
      activity: "Coffee",
      notes: "",
      confirmed: false,
      createdAt: past,
      updatedAt: past,
    })
  );
});
