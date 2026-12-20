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
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "bogdanbog2021@gmail.com";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("favorites").doc("spis_castle").set({
      placeId: "spis_castle",
      category: "CASTLES",
      createdAt: past,
    })
  );
  await assertFails(unauthDb.collection("curatedPlaces").where("published", "==", true).get());
});

test("Favorites: owner can create, list, delete; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("spis_castle").set({
      placeId: "spis_castle",
      category: "CASTLES",
      createdAt: past,
    })
  );

  // List own favorites
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get());

  // Cross-user read & write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").doc("spis_castle").delete());

  // Shadow/ghost field blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("bojnice_castle").set({
      id: "bojnice_castle",
      placeId: "bojnice_castle",
      category: "CASTLES",
      createdAt: past,
    })
  );

  // Future timestamp blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("orava_castle").set({
      placeId: "orava_castle",
      category: "CASTLES",
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Delete own favorite succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("spis_castle").delete());
});

test("TripStops: owner create, partial update preserving createdAt, and immutable guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const stopRef = aliceDb.collection("users").doc(ALICE_UID).collection("tripStops").doc("stop_1");
  await assertSucceeds(
    stopRef.set({
      placeId: "spis_castle",
      dayIndex: 1,
      orderIndex: 0,
      estimatedCostEur: 8.0,
      note: "Morning arrival",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    stopRef.update({
      dayIndex: 2,
      orderIndex: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation blocked
  await assertFails(
    stopRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Value poisoning (invalid dayIndex > 30) blocked
  await assertFails(
    stopRef.update({
      dayIndex: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user access blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tripStops").doc("stop_1").get());
});

test("CustomPlaces & Analytics: owner CRUD succeeds, invalid coordinates rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customPlaces").doc("my_pin_1").set({
      nameRu: "Секретная смотровая",
      nameEn: "Secret Viewpoint",
      nameSk: "Tajna vyhliadka",
      category: "VIEWPOINTS",
      lat: 49.12,
      lng: 20.06,
      region: "High Tatras",
      freeEntry: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Out-of-Slovakia coordinate rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("customPlaces").doc("bad_pin").set({
      nameRu: "Bad",
      nameEn: "Bad",
      nameSk: "Bad",
      category: "VIEWPOINTS",
      lat: 10.0,
      lng: 10.0,
      freeEntry: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Analytics upsert & update
  const analyticsRef = aliceDb.collection("users").doc(ALICE_UID).collection("placeAnalytics").doc("spis_castle");
  await assertSucceeds(
    analyticsRef.set({
      placeId: "spis_castle",
      category: "CASTLES",
      openCount: 1,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    analyticsRef.update({
      openCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("CuratedPlaces: verified admin can publish, spoofed email fails, filtered query succeeds", async () => {
  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const payload = {
    nameRu: "Замок Спиш (Обновлено)",
    nameEn: "Spis Castle Updated",
    nameSk: "Spissky hrad",
    category: "CASTLES",
    lat: 48.9995,
    lng: 20.7681,
    region: "Spis",
    adultPriceEur: 8.0,
    freeEntry: false,
    priceUpdatedDate: "2026-12-01",
    published: true,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Spoofed unverified email cannot create
  await assertFails(
    spoofedAdminDb.collection("curatedPlaces").doc("spis_curated").set({
      ...payload,
      createdBy: "spoof_uid",
    })
  );

  // Regular user cannot create curated place
  await assertFails(
    aliceDb.collection("curatedPlaces").doc("spis_curated").set({
      ...payload,
      createdBy: ALICE_UID,
    })
  );

  // Verified admin creates curated place
  await assertSucceeds(
    verifiedAdminDb.collection("curatedPlaces").doc("spis_curated").set(payload)
  );

  // Regular signed-in user can list published curatedPlaces with matching filter
  await assertSucceeds(
    aliceDb.collection("curatedPlaces").where("published", "==", true).get()
  );

  // Unfiltered list by regular user is rejected
  await assertFails(aliceDb.collection("curatedPlaces").get());
});
