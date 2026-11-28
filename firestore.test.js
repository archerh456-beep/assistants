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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProjectPayload(uid) {
  return {
    userId: uid,
    title: "بوستر إطلاق المنتج",
    category: "POSTER",
    aspectRatio: "PORTRAIT_3_4",
    backgroundColorHex: "#131624",
    accentColorHex: "#22D3EE",
    htmlContent: "",
    slides: [],
    elements: [
      {
        id: "el_1",
        type: "HEADING",
        text: "عرض خاص",
        xFraction: 0.1,
        yFraction: 0.1,
        widthFraction: 0.8,
        heightFraction: 0.15,
        fontSizeSp: 32,
        colorHex: "#FFFFFF",
        bgColorHex: "#00000000",
        cornerRadiusDp: 12,
        bold: true,
        alignment: "CENTER",
        opacity: 1.0,
        rotationDeg: 0.0,
      },
    ],
    createdAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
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

test("Unauthenticated user cannot list or create projects", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/projects`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/projects`).doc("proj_1").set(validProjectPayload(ALICE_UID))
  );
});

test("Owner can create, read, list, update, and delete their own project", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb.collection(`users/${ALICE_UID}/projects`).doc("proj_1");

  await assertSucceeds(docRef.set(validProjectPayload(ALICE_UID)));
  await assertSucceeds(docRef.get());
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/projects`).get());
  await assertSucceeds(
    docRef.update({
      title: "بوستر محدث",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(docRef.delete());
});

test("Cross-user read, create, update, delete are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/projects`).doc("proj_alice").set(validProjectPayload(ALICE_UID))
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/projects`).doc("proj_alice").get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/projects`).get());
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/projects`).doc("proj_bob").set(validProjectPayload(BOB_UID))
  );
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/projects`).doc("proj_alice").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection(`users/${ALICE_UID}/projects`).doc("proj_alice").delete());
});

test("Shadow fields, invalid category, and immutable field mutation are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const badPayload = { ...validProjectPayload(ALICE_UID), ghostField: true };
  await assertFails(aliceDb.collection(`users/${ALICE_UID}/projects`).doc("proj_bad").set(badPayload));

  const invalidCat = { ...validProjectPayload(ALICE_UID), category: "INVALID" };
  await assertFails(aliceDb.collection(`users/${ALICE_UID}/projects`).doc("proj_bad2").set(invalidCat));

  const docRef = aliceDb.collection(`users/${ALICE_UID}/projects`).doc("proj_ok");
  await assertSucceeds(docRef.set(validProjectPayload(ALICE_UID)));
  await assertFails(
    docRef.update({
      category: "HTML_WEB",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
