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
const ALICE_EMAIL = "alice@example.com";
const BOB_UID = "bob_uid_456";
const BOB_EMAIL = "bob@example.com";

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

function sampleFilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Project_Report.pdf",
    entryKind: "FILE",
    category: "PDF",
    mimeType: "application/pdf",
    sizeBytes: 2457600,
    parentFolderId: "",
    starred: false,
    trashed: false,
    shared: false,
    sharedWithEmails: [],
    shareAccess: "PRIVATE",
    itemCount: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("files").get());
  await assertFails(unauthDb.collection("shared_files").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("files").doc("f1").set(sampleFilePayload(ALICE_UID))
  );
});

test("User profile enforces owner isolation and prevents privilege escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: ALICE_EMAIL,
      storageQuotaBytes: 10737418240,
      planName: "Free",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot read another user's profile (PII protection)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Cannot self-upgrade plan or quota
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planName: "Pro",
      storageQuotaBytes: 107374182400,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid profile update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Kumar",
      bio: "Cloud workspace owner",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cloud files enforce owner isolation, schema bounds, and immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("files").doc("file_1").set(sampleFilePayload(ALICE_UID))
  );

  // Rejects @DocumentId 'id' written in body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("files").doc("file_bad_id").set(
      sampleFilePayload(ALICE_UID, { id: "file_bad_id" })
    )
  );

  // Rejects future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("files").doc("file_future").set(
      sampleFilePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Valid partial update (star & rename)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("files").doc("file_1").update({
      starred: true,
      name: "Q4_Report.pdf",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Rejects immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("files").doc("file_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("files").doc("file_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("files").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("files").doc("file_1").delete());
});

test("Activities are append-only and owner-isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activities").doc("act_1").set({
      userId: ALICE_UID,
      fileId: "file_1",
      fileName: "Project_Report.pdf",
      category: "PDF",
      action: "UPLOADED",
      detail: "Uploaded 2.3 MB PDF",
      createdAt: now,
    })
  );

  // Update is forbidden on immutable logs
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("activities").doc("act_1").update({
      action: "VIEWED",
    })
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("activities").get());
});

test("Shared files allow verified recipient read and deny unverified spoofed emails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true }).firestore();
  const bobVerifiedDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true }).firestore();
  const bobUnverifiedDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: false }).firestore();
  const eveDb = testEnv.authenticatedContext("eve_789", { email: "eve@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("shared_files").doc("share_1").set({
      ownerId: ALICE_UID,
      ownerName: "Alice",
      fileId: "file_1",
      fileName: "Project_Report.pdf",
      category: "PDF",
      sizeBytes: 2457600,
      permission: "VIEW",
      shareLinkToken: "fc_tok_12345",
      sharedWithEmails: [BOB_EMAIL],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner query succeeds
  await assertSucceeds(aliceDb.collection("shared_files").where("ownerId", "==", ALICE_UID).get());

  // Verified recipient query succeeds
  await assertSucceeds(
    bobVerifiedDb.collection("shared_files").where("sharedWithEmails", "array-contains", BOB_EMAIL).get()
  );
  await assertSucceeds(bobVerifiedDb.collection("shared_files").doc("share_1").get());

  // Unverified spoofed email denied
  await assertFails(bobUnverifiedDb.collection("shared_files").doc("share_1").get());
  await assertFails(
    bobUnverifiedDb.collection("shared_files").where("sharedWithEmails", "array-contains", BOB_EMAIL).get()
  );

  // Uninvited user and unfiltered query denied
  await assertFails(eveDb.collection("shared_files").doc("share_1").get());
  await assertFails(aliceDb.collection("shared_files").get());

  // Collaborator cannot delete or mutate owner's share record
  await assertFails(bobVerifiedDb.collection("shared_files").doc("share_1").delete());
});
