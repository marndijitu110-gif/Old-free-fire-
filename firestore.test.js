const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_2018";
const BOB_UID = "bob_2020";
const ADMIN_UID = "admin_og";
const ADMIN_EMAIL = "marndijitu110@gmail.com";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

const past = () => new Date(Date.now() - 2000);
const future = () => new Date(Date.now() + 60000);

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("players").get());
  await assertFails(unauth.collection("posts").get());
  await assertFails(unauth.collection("vault_items").get());
  await assertFails(unauth.collection("chat_messages").get());
  await assertFails(unauth.collection("broadcasts").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
});

test("Private /users PII isolation and anti-escalation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@test.com", email_verified: true }).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  const ts = past();
  // Owner creates private account as player
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@test.com",
      role: "player",
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cannot self-assign admin role
  await assertFails(
    bob.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@test.com",
      role: "admin",
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read Alice's private email doc
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());

  // Alice cannot self-promote role on update
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: past(),
    })
  );

  // Admin CAN read and ban/promote
  await assertSucceeds(admin.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(admin.collection("users").get());
  await assertSucceeds(
    admin.collection("users").doc(ALICE_UID).update({
      banned: true,
      updatedAt: past(),
    })
  );
});

test("Spoofed unverified admin email is rejected", async () => {
  const spoof = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoof.collection("broadcasts").doc("b1").set({
      title: "Fake Alert",
      body: "Spoofed admin attempt",
      type: "admin",
      createdBy: "spoof_uid",
      createdAt: past(),
    })
  );
});

test("Public /players profile creation, update, and admin verification", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  const ts = past();
  await assertSucceeds(
    alice.collection("players").doc(ALICE_UID).set({
      userId: ALICE_UID,
      callsign: "CrimsonOG",
      callsignLower: "crimsonog",
      gameUid: "184920384",
      eraYear: "2018",
      bio: "Clock Tower camper since Season 1",
      favMap: "Bermuda",
      favWeapon: "MP40",
      favBundle: "Sakura Bundle",
      avatarKey: "bundle_sakura",
      headshotRate: 52,
      matchesPlayed: 1420,
      booyahCount: 380,
      verified: false,
      featured: false,
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    bob.collection("players").doc(BOB_UID).set({
      userId: BOB_UID,
      callsign: "FutureBob",
      callsignLower: "futurebob",
      eraYear: "2020",
      verified: false,
      featured: false,
      banned: false,
      createdAt: future(),
      updatedAt: future(),
    })
  );

  // Bob can read Alice's public card, cannot edit it
  await assertSucceeds(bob.collection("players").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("players").doc(ALICE_UID).update({
      bio: "Hacked",
      updatedAt: past(),
    })
  );

  // Alice cannot self-verify
  await assertFails(
    alice.collection("players").doc(ALICE_UID).update({
      verified: true,
      updatedAt: past(),
    })
  );

  // Alice updates own bio
  await assertSucceeds(
    alice.collection("players").doc(ALICE_UID).update({
      bio: "Still dropping Clock Tower!",
      updatedAt: past(),
    })
  );

  // Admin can verify and feature Alice
  await assertSucceeds(
    admin.collection("players").doc(ALICE_UID).update({
      verified: true,
      featured: true,
      updatedAt: past(),
    })
  );
});

test("Community posts, likes, comments, and chat flows", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const ts = past();

  // Seed Alice's unverified player doc for get() in rules
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("players").doc(ALICE_UID).set({
      userId: ALICE_UID,
      callsign: "CrimsonOG",
      callsignLower: "crimsonog",
      eraYear: "2018",
      verified: false,
      featured: false,
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Create valid post (no @DocumentId `id` field)
  await assertSucceeds(
    alice.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorCallsign: "CrimsonOG",
      authorEra: "2018",
      authorVerified: false,
      caption: "Remember when MP40 + Gloo Wall ruled Clock Tower?",
      mediaType: "photo",
      mediaKey: "hero_old_era",
      eraTag: "2018",
      mapTag: "Bermuda",
      likesCount: 0,
      commentsCount: 0,
      pinned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject ghost field / id field
  await assertFails(
    alice.collection("posts").doc("post_ghost").set({
      id: "post_ghost",
      authorId: ALICE_UID,
      authorCallsign: "CrimsonOG",
      authorEra: "2018",
      authorVerified: false,
      caption: "Extra id field",
      mediaType: "text",
      likesCount: 0,
      commentsCount: 0,
      pinned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob likes post_1 and increments likesCount by +1
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("likes").doc(BOB_UID).set({
      userId: BOB_UID,
      createdAt: past(),
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: past(),
    })
  );

  // Bob cannot jump likesCount by +99
  await assertFails(
    bob.collection("posts").doc("post_1").update({
      likesCount: 100,
      updatedAt: past(),
    })
  );

  // Bob comments on post_1
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("comments").doc("c1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorCallsign: "BobSniper",
      text: "Golden era forever!",
      createdAt: past(),
    })
  );

  // Bob sends notification to Alice for like
  await assertSucceeds(
    bob.collection("users").doc(ALICE_UID).collection("notifications").doc("n1").set({
      userId: ALICE_UID,
      title: "New Like",
      body: "BobSniper liked your memory",
      type: "like",
      relatedPostId: "post_1",
      read: false,
      createdAt: past(),
    })
  );

  // Bob cannot read Alice's notifications
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("notifications").get()
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("notifications").get()
  );

  // Chat message & admin moderation
  await assertSucceeds(
    alice.collection("chat_messages").doc("m1").set({
      senderId: ALICE_UID,
      senderCallsign: "CrimsonOG",
      senderEra: "2018",
      senderVerified: false,
      channel: "global",
      text: "Who remembers old Training Ground?",
      createdAt: past(),
    })
  );
  await assertFails(bob.collection("chat_messages").doc("m1").delete());
  await assertSucceeds(admin.collection("chat_messages").doc("m1").delete());
});

test("Vault items and broadcasts restricted to admins for writes", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const ts = past();

  await assertFails(
    alice.collection("vault_items").doc("v1").set({
      category: "bundle",
      title: "Sakura Bundle",
      eraYear: "2018",
      description: "First Elite Pass Season 1",
      likesCount: 0,
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    admin.collection("vault_items").doc("v1").set({
      category: "bundle",
      title: "Sakura Bundle",
      subtitle: "Elite Pass Season 1",
      eraYear: "2018",
      rarity: "MYTHIC",
      description: "First Elite Pass Season 1 legend",
      highlights: ["Season 1", "Pink Katana Vibe"],
      statsLabel: "RARITY",
      statsValue: "0.2%",
      imageKey: "bundle_sakura",
      likesCount: 0,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(alice.collection("vault_items").get());

  await assertSucceeds(
    admin.collection("broadcasts").doc("b1").set({
      title: "Throwback Night",
      body: "Bermuda Classic lobby stories live now!",
      type: "event",
      eraTag: "2018",
      createdBy: ADMIN_UID,
      createdAt: ts,
    })
  );
  await assertSucceeds(alice.collection("broadcasts").get());
});
