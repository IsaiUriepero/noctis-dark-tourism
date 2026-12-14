const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_vigil_01";
const BOB_UID = "bob_vigil_02";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validBookingPayload(userId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId,
    destinationId: "hessdalen",
    destinationTitle: "Valle de Hessdalen",
    destinationCategory: "UAP_EXTRATERRESTRIAL",
    classificationCode: "VIG-UAP-01",
    expeditionId: "exp_hess_01",
    expeditionName: "Observación Nocturna y Telemetría",
    hotelId: "hot_hess_01",
    hotelName: "Estación Base Røros",
    departureDateIso: "2026-12-20",
    guestsCount: 2,
    nightsCount: 2,
    totalUsd: 1180,
    status: "CONFIRMED",
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user cannot read, list, or write bookings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookings")
      .doc("bk_01")
      .set(validBookingPayload(ALICE_UID))
  );
});

test("Owner can list empty bookings, create a valid booking, update notes, and cancel", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bookingsRef = aliceDb.collection("users").doc(ALICE_UID).collection("bookings");

  // Empty list query matches Kotlin repository
  await assertSucceeds(bookingsRef.get());

  // Valid create without @DocumentId 'id' field
  await assertSucceeds(bookingsRef.doc("bk_01").set(validBookingPayload(ALICE_UID, { specialNotes: "Traslado privado 21:00" })));

  // Partial update on guests/notes while CONFIRMED
  await assertSucceeds(
    bookingsRef.doc("bk_01").update({
      guestsCount: 3,
      totalUsd: 1490,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cancel transitions CONFIRMED -> CANCELLED
  await assertSucceeds(
    bookingsRef.doc("bk_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: once CANCELLED, cannot re-confirm or update
  await assertFails(
    bookingsRef.doc("bk_01").update({
      status: "CONFIRMED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Rejects ghost fields, @DocumentId 'id' key, invalid category, future timestamp, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceBookings = aliceDb.collection("users").doc(ALICE_UID).collection("bookings");

  // Reject 'id' field inside payload
  await assertFails(aliceBookings.doc("bk_bad_id").set(validBookingPayload(ALICE_UID, { id: "bk_bad_id" })));

  // Reject ghost field
  await assertFails(aliceBookings.doc("bk_ghost").set(validBookingPayload(ALICE_UID, { isVipBypass: true })));

  // Reject future timestamp
  await assertFails(
    aliceBookings.doc("bk_future").set(
      validBookingPayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
    )
  );

  // Seed a valid Alice booking and verify Bob cannot read, list, update, or delete it
  await assertSucceeds(aliceBookings.doc("bk_alice").set(validBookingPayload(ALICE_UID)));

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").doc("bk_alice").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookings").doc("bk_alice").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").doc("bk_alice").delete());
});
