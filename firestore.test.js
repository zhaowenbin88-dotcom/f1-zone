const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_f1_123";
const BOB_UID = "bob_f1_456";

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

test("Unauthenticated user: denied reading or writing messages, reports, and prefs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("chat_messages").where("guidelinesAccepted", "==", true).get());
  await assertFails(
    unauthDb.collection("chat_messages").doc("msg_unauth").set({
      userId: ALICE_UID,
      authorName: "游客",
      content: "未经授权留言",
      topicTag: "赛况讨论",
      guidelinesAccepted: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(unauthDb.collection("chat_reports").where("reporterId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("preferences").doc("chat").get());
});

test("ChatMessage: valid Kotlin create, partial update, filtered query, and author delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Create without @DocumentId `id` field
  await assertSucceeds(
    aliceDb.collection("chat_messages").doc("msg_1").set({
      userId: ALICE_UID,
      authorName: "上赛车迷",
      content: "上海站发车太刺激了！",
      topicTag: "赛况讨论",
      guidelinesAccepted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matches Kotlin repository query
  await assertSucceeds(
    aliceDb.collection("chat_messages").where("guidelinesAccepted", "==", true).get()
  );

  // Unfiltered query rejected
  await assertFails(aliceDb.collection("chat_messages").get());

  // Partial update by owner succeeds
  await assertSucceeds(
    aliceDb.collection("chat_messages").doc("msg_1").update({
      content: "上海站进站策略非常精彩！",
      topicTag: "技术策略",
      updatedAt: updated,
    })
  );

  // Delete by owner succeeds
  await assertSucceeds(aliceDb.collection("chat_messages").doc("msg_1").delete());
});

test("ChatMessage: blocks cross-user edit/delete, ghost fields, future timestamps, unaccepted guidelines, and invalid topics", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("chat_messages").doc("bob_msg").set({
      userId: BOB_UID,
      authorName: "围场老粉",
      content: "期待2027马德里新赛道",
      topicTag: "赛况讨论",
      guidelinesAccepted: true,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Cross-user update & delete denied
  await assertFails(
    aliceDb.collection("chat_messages").doc("bob_msg").update({
      content: "篡改别人发言",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("chat_messages").doc("bob_msg").delete());

  // Ghost @DocumentId `id` field denied
  await assertFails(
    aliceDb.collection("chat_messages").doc("msg_bad_id").set({
      id: "msg_bad_id",
      userId: ALICE_UID,
      authorName: "上赛车迷",
      content: "含多余id字段",
      topicTag: "赛况讨论",
      guidelinesAccepted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp denied
  await assertFails(
    aliceDb.collection("chat_messages").doc("msg_future").set({
      userId: ALICE_UID,
      authorName: "上赛车迷",
      content: "篡改未来时间",
      topicTag: "赛况讨论",
      guidelinesAccepted: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // guidelinesAccepted = false denied
  await assertFails(
    aliceDb.collection("chat_messages").doc("msg_noguide").set({
      userId: ALICE_UID,
      authorName: "上赛车迷",
      content: "未同意公约发言",
      topicTag: "赛况讨论",
      guidelinesAccepted: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid topic enum denied
  await assertFails(
    aliceDb.collection("chat_messages").doc("msg_topic").set({
      userId: ALICE_UID,
      authorName: "上赛车迷",
      content: "非法话题",
      topicTag: "广告",
      guidelinesAccepted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Immutable createdAt mutation denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("chat_messages").doc("bob_msg").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("ChatReport: allows append-only report on existing message, enforces reporter isolation", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("chat_messages").doc("target_msg").set({
      userId: BOB_UID,
      authorName: "围场老粉",
      content: "测试举报目标消息",
      topicTag: "车手车队",
      guidelinesAccepted: true,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid report succeeds
  await assertSucceeds(
    aliceDb.collection("chat_reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      messageId: "target_msg",
      reason: "广告垃圾信息 / 引流诈骗",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Orphaned report against nonexistent message denied
  await assertFails(
    aliceDb.collection("chat_reports").doc("rep_orphan").set({
      reporterId: ALICE_UID,
      messageId: "nonexistent_msg",
      reason: "违法违规内容",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Reporter can list own reports; other user cannot read or list Alice's reports
  await assertSucceeds(
    aliceDb.collection("chat_reports").where("reporterId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("chat_reports").doc("rep_1").get());
  await assertFails(bobDb.collection("chat_reports").where("reporterId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("chat_reports").doc("rep_1").delete());
});

test("UserChatPrefs: strictly isolated to owning userId", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("chat").set({
      userId: ALICE_UID,
      nickname: "红牛粉",
      guidelinesAccepted: true,
      blockedAuthors: [],
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("chat").update({
      blockedAuthors: [BOB_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("chat").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("preferences").doc("chat").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("preferences").doc("chat").set({
      userId: BOB_UID,
      nickname: "入侵者",
      guidelinesAccepted: true,
      blockedAuthors: [],
      updatedAt: ts,
    })
  );
});
