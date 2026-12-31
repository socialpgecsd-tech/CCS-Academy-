const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "social.pge.csd@gmail.com";
const ADMIN_UID = "admin_uid_001";
const NON_ADMIN_UID = "random_user_1";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function unverifiedAdminSpoofContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Public students can read public settings and published suggestions without logging in", async () => {
  const past = new Date(Date.now() - 5000);
  const adminDb = adminContext().firestore();
  const publicDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(
    adminDb.collection("app_settings").doc("public").set({
      bkashNumber: "01700000000",
      logoZoom: 100,
      logoFit: "cover",
      updatedAt: past,
    })
  );
  await assertSucceeds(
    adminDb.collection("suggestions").doc("sug-pub").set({
      title: "এসএসসি গণিত সাজেশন",
      className: "এসএসসি",
      type: "PDF",
      price: 50,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    adminDb.collection("suggestions").doc("sug-draft").set({
      title: "গোপন ড্রাফট",
      className: "এসএসসি",
      type: "PDF",
      price: 50,
      published: false,
      createdBy: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Public reads work cleanly
  await assertSucceeds(publicDb.collection("app_settings").doc("public").get());
  await assertSucceeds(publicDb.collection("suggestions").where("published", "==", true).get());
  await assertSucceeds(publicDb.collection("suggestions").doc("sug-pub").get());

  // Unfiltered suggestions & unpublished drafts are blocked
  await assertFails(publicDb.collection("suggestions").get());
  await assertFails(publicDb.collection("suggestions").doc("sug-draft").get());
  await assertFails(publicDb.collection("suggestions").doc("sug-pub").delete());
  await assertFails(publicDb.collection("app_settings").doc("public").update({ bkashNumber: "01999999999", updatedAt: past }));
});

test("Admin secrets (customizable PIN hash) are strictly blocked from public and non-admin users", async () => {
  const past = new Date(Date.now() - 2000);
  const adminDb = adminContext().firestore();
  const publicDb = testEnv.unauthenticatedContext().firestore();
  const nonAdminDb = testEnv.authenticatedContext(NON_ADMIN_UID, { email: "other@example.com", email_verified: true }).firestore();
  const spoofDb = unverifiedAdminSpoofContext().firestore();

  await assertSucceeds(
    adminDb.collection("admin_secrets").doc("pin_config").set({
      pinHash: "a".repeat(64),
      pinSalt: "0123456789abcdef0123456789abcdef",
      updatedBy: ADMIN_UID,
      updatedAt: past,
    })
  );

  await assertFails(publicDb.collection("admin_secrets").doc("pin_config").get());
  await assertFails(nonAdminDb.collection("admin_secrets").doc("pin_config").get());
  await assertFails(spoofDb.collection("admin_secrets").doc("pin_config").get());
});

test("Accountless payment receipts: valid auto_approved submission succeeds, reading/scraping PII is blocked, admin audits", async () => {
  const past = new Date(Date.now() - 5000);
  const adminDb = adminContext().firestore();
  const publicDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(
    adminDb.collection("suggestions").doc("sug-paid").set({
      title: "এসএসসি গণিত সাজেশন",
      className: "এসএসসি",
      type: "PDF",
      price: 50,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  const validReceipt = {
    suggestionId: "sug-paid",
    itemTitle: "এসএসসি গণিত সাজেশন",
    itemClassName: "এসএসসি",
    itemType: "PDF",
    amount: 50,
    studentName: "রাকিব হাসান",
    senderPhone: "01711223344",
    trxId: "BK9X4L2M1P",
    status: "auto_approved",
    createdAt: past,
    updatedAt: past,
  };

  // Student submits without needing an account
  await assertSucceeds(publicDb.collection("payments").doc("pay-1").set(validReceipt));

  // Tampered price fails
  await assertFails(publicDb.collection("payments").doc("pay-tamper").set({ ...validReceipt, amount: 1 }));

  // Public cannot read or list payments (PII strictly isolated)
  await assertFails(publicDb.collection("payments").doc("pay-1").get());
  await assertFails(publicDb.collection("payments").get());

  // Admin can list and mark verified or rejected
  await assertSucceeds(adminDb.collection("payments").get());
  await assertSucceeds(
    adminDb.collection("payments").doc("pay-1").update({
      status: "verified",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    publicDb.collection("payments").doc("pay-1").update({
      status: "verified",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
