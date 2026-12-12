const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";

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

function pastTime(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated user cannot read or write profiles, bookings, referrals, or codes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("referral_codes").doc("DB123456").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookings")
      .doc("b1")
      .set({ userId: ALICE_UID })
  );
});

test("Customer registration profile & unique referral code directory", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastTime();

  // Create Alice referral code directory entry
  await assertSucceeds(
    aliceDb.collection("referral_codes").doc("DBALICE1").set({
      code: "DBALICE1",
      ownerUid: ALICE_UID,
      ownerFirstName: "Alice",
      createdAt: now,
    })
  );

  // Bob cannot list referral_codes (anti-scraping)
  await assertFails(bobDb.collection("referral_codes").get());

  // Bob can look up Alice's specific code by exact ID
  await assertSucceeds(bobDb.collection("referral_codes").doc("DBALICE1").get());

  // Bob cannot overwrite Alice's referral code
  await assertFails(
    bobDb.collection("referral_codes").doc("DBALICE1").set({
      code: "DBALICE1",
      ownerUid: BOB_UID,
      ownerFirstName: "Bob",
      createdAt: now,
    })
  );

  // Alice creates valid profile (no @DocumentId id field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Sundaram",
      mobileNumber: "9876543210",
      email: "alice@example.com",
      city: "Chennai",
      referralCode: "DBALICE1",
      mobileVerified: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Alice can partially update her city/mobile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      city: "Coimbatore",
      updatedAt: pastTime(500),
    })
  );

  // Alice cannot change immutable referralCode
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      referralCode: "DBHACK99",
      updatedAt: pastTime(500),
    })
  );
});

test("Editable Tariff Config creation and update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastTime();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tariff_configs")
      .doc("SEDAN")
      .set({
        userId: ALICE_UID,
        vehicleCategory: "SEDAN",
        localRatePerKm: 18,
        localMinFare: 250,
        localBaseKm: 4,
        outstationRatePerKm: 14,
        outstationMinFare: 2000,
        outstationDriverBatta: 400,
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tariff_configs")
      .doc("SEDAN")
      .update({
        localRatePerKm: 20,
        localMinFare: 300,
        updatedAt: pastTime(500),
      })
  );

  // Reject invalid vehicle category
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tariff_configs")
      .doc("HELICOPTER")
      .set({
        userId: ALICE_UID,
        vehicleCategory: "HELICOPTER",
        localRatePerKm: 100,
        localMinFare: 1000,
        localBaseKm: 5,
        outstationRatePerKm: 100,
        outstationMinFare: 1000,
        outstationDriverBatta: 500,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Booking creation, atomic pending referral creation, and verified completion flow", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastTime();

  const bookingRefDoc = bobDb
    .collection("users")
    .doc(BOB_UID)
    .collection("bookings")
    .doc("booking_001");
  const referralRefDoc = bobDb
    .collection("users")
    .doc(BOB_UID)
    .collection("referrals")
    .doc("booking_001");

  // Batch create booking + pending ₹10 customer-to-customer referral reward
  const batch = bobDb.batch();
  batch.set(bookingRefDoc, {
    userId: BOB_UID,
    bookingRef: "DBC-261205-1001",
    customerName: "Bob Natarajan",
    customerMobile: "9123456789",
    tripType: "OUTSTATION",
    vehicleCategory: "SUV",
    pickupAddress: "Chennai Airport, Meenambakkam",
    pickupLat: 12.9941,
    pickupLng: 80.1709,
    dropAddress: "Madurai Meenakshi Temple",
    dropLat: 9.9195,
    dropLng: 78.1193,
    distanceKm: 462.5,
    ratePerKm: 18,
    minimumFareApplied: 2500,
    driverAllowance: 500,
    estimatedFare: 8825,
    pickupDateMillis: Date.now() + 86400000,
    pickupDateLabel: "06 Dec 2026, 09:00 AM",
    referralCodeUsed: "DBALICE1",
    referrerUid: ALICE_UID,
    referralRewardType: "CUSTOMER_TO_CUSTOMER",
    referralRewardAmount: 10,
    status: "PENDING_CONFIRMATION",
    confirmationChannel: "NONE",
    createdAt: now,
    updatedAt: now,
  });
  batch.set(referralRefDoc, {
    userId: BOB_UID,
    bookingId: "booking_001",
    bookingRef: "DBC-261205-1001",
    rewardType: "CUSTOMER_TO_CUSTOMER",
    rewardAmount: 10,
    referralCodeUsed: "DBALICE1",
    referrerUid: ALICE_UID,
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Cross-user isolation: Alice cannot read Bob's booking or referral
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("bookings")
      .doc("booking_001")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("referrals")
      .get()
  );

  // Cannot credit referral BEFORE booking is COMPLETED
  await assertFails(
    referralRefDoc.update({
      status: "CREDITED",
      updatedAt: pastTime(500),
    })
  );

  // Confirm via WhatsApp
  await assertSucceeds(
    bookingRefDoc.update({
      status: "CONFIRMED",
      confirmationChannel: "WHATSAPP",
      updatedAt: pastTime(400),
    })
  );

  // Atomically mark booking COMPLETED and credit the pending referral reward
  const verifyBatch = bobDb.batch();
  verifyBatch.update(bookingRefDoc, {
    status: "COMPLETED",
    updatedAt: pastTime(200),
  });
  verifyBatch.update(referralRefDoc, {
    status: "CREDITED",
    updatedAt: pastTime(200),
  });
  await assertSucceeds(verifyBatch.commit());

  // Terminal state lock: cannot re-modify COMPLETED booking or CREDITED referral
  await assertFails(
    bookingRefDoc.update({
      status: "CANCELLED",
      updatedAt: pastTime(100),
    })
  );
  await assertFails(
    referralRefDoc.update({
      status: "PENDING",
      updatedAt: pastTime(100),
    })
  );
});

test("Fraud prevention: blocks self-referral, inflated reward amount, and future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastTime();

  // Create booking first
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookings")
      .doc("booking_fraud_1")
      .set({
        userId: ALICE_UID,
        bookingRef: "DBC-261205-2002",
        customerName: "Alice Sundaram",
        customerMobile: "9876543210",
        tripType: "LOCAL",
        vehicleCategory: "SEDAN",
        pickupAddress: "T Nagar, Chennai",
        pickupLat: 13.0418,
        pickupLng: 80.2341,
        dropAddress: "Velachery, Chennai",
        dropLat: 12.9759,
        dropLng: 80.2212,
        distanceKm: 11.2,
        ratePerKm: 0,
        minimumFareApplied: 0,
        driverAllowance: 0,
        estimatedFare: 0,
        pickupDateMillis: Date.now() + 3600000,
        pickupDateLabel: "05 Dec 2026, 10:00 AM",
        referralRewardAmount: 0,
        status: "PENDING_CONFIRMATION",
        confirmationChannel: "NONE",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject self-referral
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("referrals")
      .doc("booking_fraud_1")
      .set({
        userId: ALICE_UID,
        bookingId: "booking_fraud_1",
        bookingRef: "DBC-261205-2002",
        rewardType: "CUSTOMER_TO_CUSTOMER",
        rewardAmount: 10,
        referralCodeUsed: "DBALICE1",
        referrerUid: ALICE_UID,
        status: "PENDING",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject inflated ₹500 reward amount
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("referrals")
      .doc("booking_fraud_1")
      .set({
        userId: ALICE_UID,
        bookingId: "booking_fraud_1",
        bookingRef: "DBC-261205-2002",
        rewardType: "CUSTOMER_TO_CUSTOMER",
        rewardAmount: 500,
        referralCodeUsed: "DBBOB123",
        referrerUid: BOB_UID,
        status: "PENDING",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("referrals")
      .doc("booking_fraud_1")
      .set({
        userId: ALICE_UID,
        bookingId: "booking_fraud_1",
        bookingRef: "DBC-261205-2002",
        rewardType: "APP_VERIFIED",
        rewardAmount: 5,
        referralCodeUsed: "DRIVEBEE",
        referrerUid: "DRIVEBEE_APP",
        status: "PENDING",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );
});
