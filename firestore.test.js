const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');
const { test, before, after, beforeEach } = require('node:test');
const fs = require('node:fs');

const PROJECT_ID = process.env.GCP_PROJECT || 'demo-no-project';
const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085'
).split(':');
const emulatorPort = parseInt(emulatorPortStr, 10);
const OWNER_EMAIL = 'ddeditsanime67@gmail.com';

let testEnv;

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

function futureDate() {
  return new Date(Date.now() + 3600_000);
}

async function seedUsersAndEntities() {
  const now = pastDate(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.doc('users/owner1').set({
      userId: 'owner1',
      email: OWNER_EMAIL,
      displayName: 'Dillip Dalai',
      phone: '9800000001',
      role: 'OWNER',
      rank: 'Founder & Owner',
      createdAt: now,
      updatedAt: now,
    });
    await db.doc('users/cust1').set({
      userId: 'cust1',
      email: 'cust1@example.com',
      displayName: 'Aarav Sharma',
      phone: '9876543210',
      role: 'CUSTOMER',
      createdAt: now,
      updatedAt: now,
    });
    await db.doc('users/cust2').set({
      userId: 'cust2',
      email: 'cust2@example.com',
      displayName: 'Priya Nair',
      phone: '9876500000',
      role: 'CUSTOMER',
      createdAt: now,
      updatedAt: now,
    });
    await db.doc('users/kitchen1').set({
      userId: 'kitchen1',
      email: 'kitchen1@example.com',
      displayName: 'Spice Hub Owner',
      phone: '9811122233',
      role: 'KITCHEN',
      rank: 'Head Chef',
      kitchenId: 'k1',
      createdAt: now,
      updatedAt: now,
    });
    await db.doc('users/driver1').set({
      userId: 'driver1',
      email: 'driver1@example.com',
      displayName: 'Rohan Rider',
      phone: '9822233344',
      role: 'DELIVERY',
      rank: 'Senior Rider',
      createdAt: now,
      updatedAt: now,
    });
    await db.doc('kitchens/k1').set({
      ownerUid: 'kitchen1',
      name: 'Progy Indiranagar Kitchen',
      ownerName: 'Chef Meera',
      phone: '9811122233',
      hygieneId: 'FSSAI-123456',
      pickupAddress: '12 100 Feet Road, Indiranagar',
      area: 'Indiranagar',
      pinCode: '560038',
      latitude: 12.9716,
      longitude: 77.6412,
      specialty: 'North Indian Tiffins & Biryani',
      contractSigned: true,
      signature: 'Chef Meera',
      rating: 4.5,
      ratingCount: 10,
      etaMinutes: 25,
      active: true,
      createdAt: now,
      updatedAt: now,
    });
    await db.doc('kitchens/k1/menuItems/m1').set({
      kitchenId: 'k1',
      ownerUid: 'kitchen1',
      name: 'Hyderabadi Veg Dum Biryani',
      description: 'Slow-cooked saffron basmati rice with raita',
      price: 220,
      veg: true,
      category: 'Biryani',
      prepTimeMinutes: 20,
      sourcedFrom: 'Organic Mandya Farms',
      chefName: 'Chef Meera',
      fssaiBatchId: 'BATCH-101',
      available: true,
      dailySpecial: true,
      availableDate: '2026-12-22',
      stockCount: 25,
      createdAt: now,
      updatedAt: now,
    });
  });
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync('./firestore.rules', 'utf8'),
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
    await seedUsersAndEntities();
  }
});

test('denies unauthenticated access across collections', async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.doc('users/cust1').get());
  await assertFails(unauthDb.doc('staff/kitchen1@example.com').get());
  await assertFails(unauthDb.doc('kitchens/k1').get());
  await assertFails(unauthDb.collection('kitchens').get());
  await assertFails(unauthDb.doc('orders/o1').get());
});

test('owner email can hire staff, assign ranks, list users, and promote roles', async () => {
  const ownerDb = testEnv.authenticatedContext('owner1', {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const custDb = testEnv.authenticatedContext('cust1', {
    email: 'cust1@example.com',
    email_verified: true,
  }).firestore();
  const hiredDb = testEnv.authenticatedContext('newchef', {
    email: 'newchef@example.com',
    email_verified: true,
  }).firestore();
  const now = pastDate();

  // Owner hires a new chef
  await assertSucceeds(
    ownerDb.doc('staff/newchef@example.com').set({
      email: 'newchef@example.com',
      fullName: 'Vikram Singh',
      phone: '9911223344',
      role: 'KITCHEN',
      rank: 'Sous Chef',
      kitchenId: 'k1',
      notes: 'Morning tiffin shift',
      active: true,
      hiredBy: OWNER_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner lists staff and all users
  await assertSucceeds(ownerDb.collection('staff').get());
  await assertSucceeds(ownerDb.collection('users').get());

  // Hired employee can read ONLY their own staff record
  await assertSucceeds(hiredDb.doc('staff/newchef@example.com').get());
  await assertFails(hiredDb.collection('staff').get());
  await assertFails(custDb.doc('staff/newchef@example.com').get());

  // Customer cannot hire or self-escalate to OWNER or KITCHEN
  await assertFails(
    custDb.doc('staff/hacker@example.com').set({
      email: 'hacker@example.com',
      fullName: 'Hacker',
      phone: '9999999999',
      role: 'KITCHEN',
      rank: 'Boss',
      active: true,
      hiredBy: 'cust1@example.com',
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    custDb.doc('users/cust1').update({ role: 'OWNER', updatedAt: pastDate() })
  );
  await assertFails(
    custDb.doc('users/cust1').update({ role: 'KITCHEN', updatedAt: pastDate() })
  );
  await assertFails(
    custDb.doc('users/cust1').update({ rank: 'Fake Boss', updatedAt: pastDate() })
  );

  // Non-owner cannot register directly as OWNER
  const impostor = testEnv.authenticatedContext('imp1', {
    email: 'notowner@example.com',
    email_verified: true,
  }).firestore();
  await assertFails(
    impostor.doc('users/imp1').set({
      userId: 'imp1',
      email: 'notowner@example.com',
      displayName: 'Impostor',
      phone: '9999999999',
      role: 'OWNER',
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner promotes cust1 to DELIVERY with rank Senior Rider
  await assertSucceeds(
    ownerDb.doc('users/cust1').update({
      role: 'DELIVERY',
      rank: 'Senior Rider',
      updatedAt: pastDate(),
    })
  );

  // Rejects future timestamp
  await assertFails(
    ownerDb.doc('staff/future@example.com').set({
      email: 'future@example.com',
      fullName: 'Future Person',
      phone: '9911223344',
      role: 'DELIVERY',
      rank: 'Trainee',
      active: true,
      hiredBy: OWNER_EMAIL,
      createdAt: futureDate(),
      updatedAt: futureDate(),
    })
  );
});

test('kitchen daily food add, menu update, stock count, and customer read', async () => {
  const kitchen1 = testEnv.authenticatedContext('kitchen1', {
    email: 'kitchen1@example.com',
    email_verified: true,
  }).firestore();
  const cust1 = testEnv.authenticatedContext('cust1', {
    email: 'cust1@example.com',
    email_verified: true,
  }).firestore();
  const ownerDb = testEnv.authenticatedContext('owner1', {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const now = pastDate();

  // Kitchen adds a daily special with stock count
  await assertSucceeds(
    kitchen1.doc('kitchens/k1/menuItems/m2').set({
      kitchenId: 'k1',
      ownerUid: 'kitchen1',
      name: 'Tuesday Rajma Chawal Bowl',
      description: 'Fresh Punjabi rajma with steamed basmati rice',
      price: 179,
      veg: true,
      category: 'Daily Special',
      prepTimeMinutes: 15,
      sourcedFrom: 'Organic Punjab Farm Co-op',
      chefName: 'Chef Meera',
      fssaiBatchId: 'BATCH-DEC22',
      available: true,
      dailySpecial: true,
      availableDate: '2026-12-22',
      stockCount: 40,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Kitchen updates menu item price & stock
  await assertSucceeds(
    kitchen1.doc('kitchens/k1/menuItems/m2').update({
      price: 189,
      stockCount: 30,
      dailySpecial: true,
      updatedAt: pastDate(),
    })
  );

  // Owner can also update any kitchen's menu item
  await assertSucceeds(
    ownerDb.doc('kitchens/k1/menuItems/m2').update({
      available: false,
      updatedAt: pastDate(),
    })
  );

  // Customer can read menu, cannot edit menu
  await assertSucceeds(cust1.collection('kitchens/k1/menuItems').get());
  await assertFails(
    cust1.doc('kitchens/k1/menuItems/m2').update({ price: 1, updatedAt: pastDate() })
  );
});

test('full order lifecycle: place -> kitchen seal -> delivery pickup/deliver -> rate -> dispute', async () => {
  const cust1 = testEnv.authenticatedContext('cust1', { email: 'cust1@example.com', email_verified: true }).firestore();
  const cust2 = testEnv.authenticatedContext('cust2', { email: 'cust2@example.com', email_verified: true }).firestore();
  const kitchen1 = testEnv.authenticatedContext('kitchen1', { email: 'kitchen1@example.com', email_verified: true }).firestore();
  const driver1 = testEnv.authenticatedContext('driver1', { email: 'driver1@example.com', email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext('owner1', { email: OWNER_EMAIL, email_verified: true }).firestore();
  const now = pastDate();

  const orderPayload = {
    customerUid: 'cust1',
    customerName: 'Aarav Sharma',
    customerPhone: '9876543210',
    kitchenId: 'k1',
    kitchenName: 'Progy Indiranagar Kitchen',
    kitchenOwnerUid: 'kitchen1',
    itemNames: ['Hyderabadi Veg Dum Biryani x1'],
    itemsCount: 1,
    subtotal: 220,
    deliveryFee: 29,
    gst: 11,
    total: 260,
    paymentMethod: 'UPI',
    pickupAddress: '12 100 Feet Road, Indiranagar',
    dropOffAddress: '42 12th Main, Indiranagar',
    dropOffPinCode: '560038',
    dropOffLat: 12.972,
    dropOffLng: 77.64,
    distanceKm: 0.4,
    status: 'PLACED',
    tamperSealCode: 'SEAL-0000',
    sealVerified: false,
    batchId: 'BATCH-101',
    tempCheck: 'Pending check',
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(cust1.doc('orders/o1').set(orderPayload));
  await assertFails(cust2.doc('orders/o1').get());
  await assertSucceeds(ownerDb.collection('orders').get());
  await assertFails(cust1.doc('orders/o1').update({ status: 'READY_FOR_PICKUP', updatedAt: pastDate() }));

  await assertSucceeds(
    kitchen1.doc('orders/o1').update({
      status: 'READY_FOR_PICKUP',
      tempCheck: '68°C Hot Sealed',
      tamperSealCode: 'PRG-7821',
      batchId: 'BATCH-101-A',
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(driver1.collection('orders').where('status', '==', 'READY_FOR_PICKUP').get());
  await assertSucceeds(
    driver1.doc('orders/o1').update({
      deliveryPartnerUid: 'driver1',
      deliveryPartnerName: 'Rohan Rider',
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    driver1.doc('orders/o1').update({
      status: 'PICKED_UP',
      sealVerified: true,
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    kitchen1.doc('orders/o1').update({ status: 'PREPARING', updatedAt: pastDate() })
  );
  await assertSucceeds(
    driver1.doc('orders/o1').update({ status: 'DELIVERED', updatedAt: pastDate() })
  );
  await assertSucceeds(
    cust1.doc('orders/o1').update({
      foodRating: 5,
      sealRating: 5,
      speedRating: 4,
      ratingComment: 'Fresh and hot with intact seal',
      updatedAt: pastDate(),
    })
  );
  // Customer saves remembered budget & dietary preference for Gemini AI
  await assertSucceeds(
    cust1.doc('users/cust1').update({
      preferredBudget: 250,
      dietaryPref: 'Veg',
      updatedAt: pastDate(),
    })
  );

  // Reject taste complaint (policy disabled!)
  await assertFails(
    cust1.doc('disputes/d_taste').set({
      orderId: 'o1',
      customerUid: 'cust1',
      kitchenId: 'k1',
      kitchenOwnerUid: 'kitchen1',
      reason: 'Did not like taste',
      proofImageBase64: 'AAAABBBBCCCCDDDDEEEEFFFFGGGG',
      unconsumedConfirmed: true,
      status: 'PENDING',
      penaltyAmount: 130,
      resolutionNote: 'Awaiting review',
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Reject claim missing mandatory photo proof
  await assertFails(
    cust1.doc('disputes/d_nophoto').set({
      orderId: 'o1',
      customerUid: 'cust1',
      kitchenId: 'k1',
      kitchenOwnerUid: 'kitchen1',
      reason: 'Spilled Food',
      unconsumedConfirmed: true,
      status: 'PENDING',
      penaltyAmount: 130,
      resolutionNote: 'Awaiting review',
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Accept valid photo-proof verifiable error
  await assertSucceeds(
    cust1.doc('disputes/d1').set({
      orderId: 'o1',
      customerUid: 'cust1',
      kitchenId: 'k1',
      kitchenOwnerUid: 'kitchen1',
      deliveryPartnerUid: 'driver1',
      reason: 'Spilled Food',
      details: 'Curry container leaked inside sealed bag',
      proofImageBase64: 'AAAABBBBCCCCDDDDEEEEFFFFGGGGHHHH',
      unconsumedConfirmed: true,
      status: 'PENDING',
      penaltyAmount: 130,
      resolutionNote: 'Awaiting manual admin photo review',
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Delivery partner cannot manually approve refunds (Owner/Admin ONLY)
  await assertFails(
    driver1.doc('disputes/d1').update({
      status: 'VERIFIED_BREACH',
      deliveryPartnerUid: 'driver1',
      penaltyAmount: 100,
      resolutionNote: 'Unauthorized approval',
      updatedAt: pastDate(),
    })
  );

  // Owner manually inspects photo and approves partial refund
  await assertSucceeds(
    ownerDb.doc('disputes/d1').update({
      status: 'VERIFIED_BREACH',
      penaltyAmount: 100,
      resolutionNote: 'Admin verified spilled curry photo — ₹100 partial refund',
      updatedAt: pastDate(),
    })
  );
});

test('branches and appConfig/global are owner-managed and readable by signed-in users', async () => {
  const ownerDb = testEnv.authenticatedContext('owner1', { email: OWNER_EMAIL, email_verified: true }).firestore();
  const custDb = testEnv.authenticatedContext('cust1', { email: 'cust1@example.com', email_verified: true }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = pastDate();

  const branchPayload = {
    name: 'Patia Tech Hub',
    code: 'BBSR-PAT',
    area: 'Patia',
    city: 'Bhubaneswar',
    pinCode: '751024',
    address: 'KIIT Road, Patia',
    phone: '9800000010',
    managerName: 'Dillip Dalai',
    managerEmail: OWNER_EMAIL,
    openHours: '7:00 AM - 10:30 PM',
    latitude: 20.3533,
    longitude: 85.8266,
    active: true,
    createdAt: now,
    updatedAt: now,
  };

  // Owner creates/updates branch; signed-in customer can read; non-owner & unauth cannot write
  await assertSucceeds(ownerDb.doc('branches/br_patia').set(branchPayload));
  await assertSucceeds(custDb.doc('branches/br_patia').get());
  await assertFails(unauthDb.doc('branches/br_patia').get());
  await assertFails(custDb.doc('branches/br_patia').update({ active: false, updatedAt: pastDate() }));
  await assertFails(custDb.doc('branches/br_hack').set(branchPayload));
  await assertSucceeds(ownerDb.doc('branches/br_patia').update({ name: 'Patia Flagship', updatedAt: pastDate() }));

  const configPayload = {
    appBrandName: 'Progy',
    announcementBanner: 'Free delivery above ₹499 today!',
    multiBranchEnabled: true,
    defaultDeliveryFee: 29,
    freeDeliveryThreshold: 499,
    gstPercent: 5,
    onDemandMaxKm: 3.5,
    supportEmail: OWNER_EMAIL,
    supportPhone: '9800000001',
    refundPolicyText: 'Strict photo-proof refunds only.',
    updatedAt: now,
  };

  // Owner manages appConfig/global; signed-in customer can read; non-owner cannot write
  await assertSucceeds(ownerDb.doc('appConfig/global').set(configPayload));
  await assertSucceeds(custDb.doc('appConfig/global').get());
  await assertFails(unauthDb.doc('appConfig/global').get());
  await assertFails(custDb.doc('appConfig/global').update({ defaultDeliveryFee: 0, updatedAt: pastDate() }));

  // Owner can override order status directly
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc('orders/o_override').set({
      customerUid: 'cust1',
      customerName: 'Aarav Sharma',
      customerPhone: '9876543210',
      kitchenId: 'k1',
      kitchenName: 'Progy Indiranagar Kitchen',
      kitchenOwnerUid: 'kitchen1',
      itemNames: ['Hyderabadi Veg Dum Biryani x1'],
      itemsCount: 1,
      subtotal: 220,
      deliveryFee: 29,
      gst: 11,
      total: 260,
      paymentMethod: 'UPI',
      pickupAddress: '12 100 Feet Road, Indiranagar',
      dropOffAddress: '42 12th Main, Indiranagar',
      dropOffPinCode: '560038',
      dropOffLat: 12.972,
      dropOffLng: 77.64,
      distanceKm: 0.4,
      status: 'PLACED',
      tamperSealCode: 'SEAL-0001',
      sealVerified: false,
      batchId: 'BATCH-101',
      tempCheck: 'Pending check',
      createdAt: now,
      updatedAt: now,
    });
  });
  await assertFails(custDb.doc('orders/o_override').update({ status: 'DELIVERED', updatedAt: pastDate() }));
  await assertSucceeds(ownerDb.doc('orders/o_override').update({ status: 'DELIVERED', updatedAt: pastDate() }));
  await assertFails(custDb.doc('orders/o_override').update({ status: 'PLACED', updatedAt: pastDate() }));

  // Owner can delete branch
  await assertSucceeds(ownerDb.doc('branches/br_patia').delete());
});

test('security hardening blocks email spoofing, self-approved FSSAI, fake earnings, total tampering, bulk rating overwrite, and inflated penalties', async () => {
  const now = pastDate();
  const spoofDb = testEnv.authenticatedContext('spoof1', {
    email: 'real@example.com',
    email_verified: true,
  }).firestore();
  await assertFails(
    spoofDb.doc('users/spoof1').set({
      userId: 'spoof1',
      email: 'someoneelse@example.com',
      displayName: 'Spoofer',
      phone: '9876543210',
      role: 'CUSTOMER',
      createdAt: now,
      updatedAt: now,
    })
  );

  // Kitchen cannot self-approve FSSAI or seed fake ratingCount
  const kitDb = testEnv.authenticatedContext('kitchen1', {
    email: 'kitchen1@example.com',
    email_verified: true,
  }).firestore();
  await assertFails(
    kitDb.doc('kitchens/k_cheat').set({
      ownerUid: 'kitchen1',
      name: 'Cheat Kitchen',
      ownerName: 'Chef Cheat',
      phone: '9811122233',
      hygieneId: 'FSSAI-999999',
      pickupAddress: '10 Main Road',
      area: 'Patia',
      pinCode: '751024',
      latitude: 20.35,
      longitude: 85.82,
      specialty: 'Meals',
      contractSigned: true,
      signature: 'Chef Cheat',
      rating: 5.0,
      ratingCount: 500,
      etaMinutes: 20,
      active: true,
      fssaiVerifiedStatus: 'VERIFIED',
      createdAt: now,
      updatedAt: now,
    })
  );

  // Delivery partner cannot create with pre-loaded earnings or inflate earnings arbitrarily
  const driverDb = testEnv.authenticatedContext('driver1', {
    email: 'driver1@example.com',
    email_verified: true,
  }).firestore();
  await assertFails(
    driverDb.doc('deliveryPartners/driver1').set({
      userId: 'driver1',
      fullName: 'Rohan Rider',
      phone: '9822233344',
      vehicleType: 'Bike',
      licenseId: 'DL-001',
      serviceArea: 'Patia',
      pinCode: '751024',
      contractSigned: true,
      signature: 'Rohan Rider',
      completedDeliveries: 0,
      earnings: 9999,
      onTimeStreak: 0,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    driverDb.doc('deliveryPartners/driver1').set({
      userId: 'driver1',
      fullName: 'Rohan Rider',
      phone: '9822233344',
      vehicleType: 'Bike',
      licenseId: 'DL-001',
      serviceArea: 'Patia',
      pinCode: '751024',
      contractSigned: true,
      signature: 'Rohan Rider',
      completedDeliveries: 0,
      earnings: 0,
      onTimeStreak: 0,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    driverDb.doc('deliveryPartners/driver1').update({
      completedDeliveries: 100,
      earnings: 500000,
      onTimeStreak: 100,
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    driverDb.doc('deliveryPartners/driver1').update({
      completedDeliveries: 1,
      earnings: 45,
      onTimeStreak: 1,
      updatedAt: pastDate(),
    })
  );

  // Customer cannot tamper order total or overwrite kitchen ratingCount in bulk
  const custDb = testEnv.authenticatedContext('cust1', {
    email: 'cust1@example.com',
    email_verified: true,
  }).firestore();
  await assertFails(
    custDb.doc('orders/o_tamper').set({
      customerUid: 'cust1',
      customerName: 'Aarav Sharma',
      customerPhone: '9876543210',
      kitchenId: 'k1',
      kitchenName: 'Progy Indiranagar Kitchen',
      kitchenOwnerUid: 'kitchen1',
      itemNames: ['Veg Biryani x1'],
      itemsCount: 1,
      subtotal: 220,
      deliveryFee: 29,
      gst: 11,
      total: 1,
      paymentMethod: 'UPI',
      pickupAddress: '12 100 Feet Road, Indiranagar',
      dropOffAddress: '42 12th Main, Indiranagar',
      dropOffPinCode: '560038',
      dropOffLat: 12.972,
      dropOffLng: 77.64,
      distanceKm: 0.4,
      status: 'PLACED',
      tamperSealCode: 'PENDING',
      sealVerified: false,
      batchId: 'BATCH-101',
      tempCheck: 'Pending check',
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    custDb.doc('kitchens/k1').update({
      rating: 1.0,
      ratingCount: 9999,
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    custDb.doc('kitchens/k1').update({
      rating: 4.5,
      ratingCount: 11,
      updatedAt: pastDate(),
    })
  );

  // Dispute penalty cannot exceed 50% of order total
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc('orders/o_deliv_sec').set({
      customerUid: 'cust1',
      customerName: 'Aarav Sharma',
      customerPhone: '9876543210',
      kitchenId: 'k1',
      kitchenName: 'Progy Indiranagar Kitchen',
      kitchenOwnerUid: 'kitchen1',
      itemNames: ['Veg Biryani x1'],
      itemsCount: 1,
      subtotal: 200,
      deliveryFee: 0,
      gst: 10,
      total: 210,
      paymentMethod: 'UPI',
      pickupAddress: '12 100 Feet Road, Indiranagar',
      dropOffAddress: '42 12th Main, Indiranagar',
      dropOffPinCode: '560038',
      dropOffLat: 12.972,
      dropOffLng: 77.64,
      distanceKm: 0.4,
      status: 'DELIVERED',
      tamperSealCode: 'SEAL-7777',
      sealVerified: true,
      batchId: 'BATCH-101',
      tempCheck: '74C',
      createdAt: now,
      updatedAt: now,
    });
  });
  await assertFails(
    custDb.doc('disputes/d_cheat').set({
      orderId: 'o_deliv_sec',
      customerUid: 'cust1',
      kitchenId: 'k1',
      kitchenOwnerUid: 'kitchen1',
      reason: 'Spilled Food',
      proofImageBase64: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA',
      unconsumedConfirmed: true,
      status: 'PENDING',
      penaltyAmount: 2000,
      resolutionNote: 'Pending',
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    custDb.doc('disputes/d_valid').set({
      orderId: 'o_deliv_sec',
      customerUid: 'cust1',
      kitchenId: 'k1',
      kitchenOwnerUid: 'kitchen1',
      reason: 'Spilled Food',
      proofImageBase64: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA',
      unconsumedConfirmed: true,
      status: 'PENDING',
      penaltyAmount: 105,
      resolutionNote: 'Pending',
      createdAt: now,
      updatedAt: now,
    })
  );
});

test('permanent owner, admin promotion, worker ranking/kicking, and kitchen-only festive posts', async () => {
  const now = pastDate(2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.doc('users/kitchen2').set({
      userId: 'kitchen2',
      email: 'worker2@example.com',
      displayName: 'Chef Worker Two',
      phone: '9811199988',
      role: 'KITCHEN',
      rank: 'Kitchen Worker',
      adminLevel: 'WORKER',
      rankScore: 3,
      kicked: false,
      kitchenId: 'k1',
      createdAt: now,
      updatedAt: now,
    });
  });

  const ownerDb = testEnv.authenticatedContext('owner1', {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const kitchenAdminDb = testEnv.authenticatedContext('kitchen1', {
    email: 'kitchen1@example.com',
    email_verified: true,
  }).firestore();
  const workerDb = testEnv.authenticatedContext('kitchen2', {
    email: 'worker2@example.com',
    email_verified: true,
  }).firestore();
  const custDb = testEnv.authenticatedContext('cust1', {
    email: 'cust1@example.com',
    email_verified: true,
  }).firestore();
  const driverDb = testEnv.authenticatedContext('driver1', {
    email: 'driver1@example.com',
    email_verified: true,
  }).firestore();

  // Regular kitchen user cannot self-promote to ADMIN
  await assertFails(
    kitchenAdminDb.doc('users/kitchen1').update({ adminLevel: 'ADMIN', updatedAt: pastDate(500) })
  );

  // Permanent Owner promotes kitchen1 to ADMIN with rank 5
  await assertSucceeds(
    ownerDb.doc('users/kitchen1').update({
      adminLevel: 'ADMIN',
      rank: 'Branch Admin',
      rankScore: 5,
      updatedAt: pastDate(400),
    })
  );

  // Promoted ADMIN cannot demote or kick Permanent Owner
  await assertFails(
    kitchenAdminDb.doc('users/owner1').update({
      adminLevel: 'WORKER',
      kicked: true,
      updatedAt: pastDate(300),
    })
  );

  // Promoted ADMIN cannot promote a worker to ADMIN (only Permanent Owner can)
  await assertFails(
    kitchenAdminDb.doc('users/kitchen2').update({
      adminLevel: 'ADMIN',
      updatedAt: pastDate(300),
    })
  );

  // Promoted ADMIN CAN rank a worker as MANAGER (score 4)
  await assertSucceeds(
    kitchenAdminDb.doc('users/kitchen2').update({
      adminLevel: 'MANAGER',
      rank: 'Shift Manager',
      rankScore: 4,
      updatedAt: pastDate(300),
    })
  );

  // Active kitchen worker can post a festive scheme idea (no FEATURED status allowed)
  await assertFails(
    workerDb.doc('kitchenPosts/p_cheat').set({
      authorUid: 'kitchen2',
      authorName: 'Chef Worker Two',
      authorRank: 'Shift Manager',
      title: 'Raja Special Thali',
      body: 'Festive banana leaf thali promo for Odisha kitchens.',
      category: 'FESTIVE_SCHEME',
      status: 'FEATURED',
      likesCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    workerDb.doc('kitchenPosts/p_raja').set({
      authorUid: 'kitchen2',
      authorName: 'Chef Worker Two',
      authorRank: 'Shift Manager',
      kitchenId: 'k1',
      kitchenName: 'Progy Indiranagar Kitchen',
      title: 'Raja Special Thali Banner',
      body: 'Add Pitha + Kanika festive combo for Raja festival week.',
      category: 'FESTIVE_SCHEME',
      status: 'PUBLISHED',
      likesCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customer & Delivery CANNOT read/list/create kitchenPosts
  await assertFails(custDb.doc('kitchenPosts/p_raja').get());
  await assertFails(driverDb.doc('kitchenPosts/p_raja').get());
  await assertFails(custDb.collection('kitchenPosts').get());

  // Promoted ADMIN can feature the post & like it (+1)
  await assertSucceeds(
    kitchenAdminDb.doc('kitchenPosts/p_raja').update({
      status: 'FEATURED',
      likesCount: 1,
      updatedAt: pastDate(200),
    })
  );

  // Promoted ADMIN kicks worker2 out -> immediately blocked from reading/posting in kitchenPosts!
  await assertSucceeds(
    kitchenAdminDb.doc('users/kitchen2').update({
      kicked: true,
      updatedAt: pastDate(150),
    })
  );
  await assertFails(workerDb.doc('kitchenPosts/p_raja').get());
  await assertFails(
    workerDb.doc('kitchenPosts/p_blocked').set({
      authorUid: 'kitchen2',
      authorName: 'Chef Worker Two',
      authorRank: 'Shift Manager',
      title: 'Blocked Post',
      body: 'Should be rejected after kick.',
      category: 'IDEA',
      status: 'PUBLISHED',
      likesCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Permanent Owner can delete the post & restore worker2
  await assertSucceeds(ownerDb.doc('kitchenPosts/p_raja').delete());
  await assertSucceeds(ownerDb.doc('users/kitchen2').update({ kicked: false, updatedAt: pastDate(100) }));
});

test('jobApplications require FSSAI photo, contract photo, 50% cashback consent, and admin-only review', async () => {
  const ownerDb = testEnv.authenticatedContext('owner1', { email: OWNER_EMAIL, email_verified: true }).firestore();
  const kitchenAdminDb = testEnv.authenticatedContext('kadmin1', { email: 'kadmin@example.com', email_verified: true }).firestore();
  const applicantDb = testEnv.authenticatedContext('app1', { email: 'applicant@example.com', email_verified: true }).firestore();
  const workerDb = testEnv.authenticatedContext('worker1', { email: 'worker@example.com', email_verified: true }).firestore();
  const now = pastDate();

  await assertSucceeds(
    kitchenAdminDb.doc('users/kadmin1').set({
      userId: 'kadmin1',
      email: 'kadmin@example.com',
      displayName: 'Promoted Branch Admin',
      phone: '9800000021',
      role: 'KITCHEN',
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    ownerDb.doc('users/kadmin1').update({
      adminLevel: 'ADMIN',
      rankScore: 5,
      kicked: false,
      updatedAt: pastDate(200),
    })
  );
  await assertSucceeds(
    workerDb.doc('users/worker1').set({
      userId: 'worker1',
      email: 'worker@example.com',
      displayName: 'Regular Worker',
      phone: '9800000022',
      role: 'KITCHEN',
      createdAt: now,
      updatedAt: now,
    })
  );

  const validApp = {
    applicantUid: 'app1',
    applicantEmail: 'applicant@example.com',
    applicantName: 'Ramesh Kitchens',
    phone: '+91 98765 43210',
    applyingRole: 'KITCHEN',
    fssaiCode: '12026001001234',
    fssaiPhotoBase64: 'AAAABBBBCCCCDDDDEEEEFFFF1111',
    contractPhotoBase64: 'AAAABBBBCCCCDDDDEEEEFFFF2222',
    agreed50PercentCashback: true,
    notes: 'Ready for BBSR Patia zone',
    status: 'PENDING',
    createdAt: now,
    updatedAt: now,
  };

  // Reject missing 50% cashback consent
  await assertFails(applicantDb.doc('jobApplications/ja_noconsent').set({ ...validApp, agreed50PercentCashback: false }));
  // Reject missing contract photo
  await assertFails(applicantDb.doc('jobApplications/ja_nocontract').set({ ...validApp, contractPhotoBase64: '' }));
  // Reject pre-approved status spoofing
  await assertFails(applicantDb.doc('jobApplications/ja_spoof').set({ ...validApp, status: 'APPROVED' }));
  // Valid submit succeeds
  await assertSucceeds(applicantDb.doc('jobApplications/ja_valid').set(validApp));

  // Applicant can read their own application, but CANNOT list all or approve it
  await assertSucceeds(applicantDb.doc('jobApplications/ja_valid').get());
  await assertFails(applicantDb.collection('jobApplications').get());
  await assertFails(applicantDb.doc('jobApplications/ja_valid').update({ status: 'APPROVED', updatedAt: pastDate(100) }));

  // Regular non-admin worker CANNOT read/list/approve
  await assertFails(workerDb.doc('jobApplications/ja_valid').get());
  await assertFails(workerDb.collection('jobApplications').get());
  await assertFails(workerDb.doc('jobApplications/ja_valid').update({ status: 'APPROVED', updatedAt: pastDate(100) }));

  // Promoted Admin CAN list and approve
  await assertSucceeds(kitchenAdminDb.collection('jobApplications').get());
  await assertSucceeds(
    kitchenAdminDb.doc('jobApplications/ja_valid').update({
      status: 'APPROVED',
      reviewNote: 'Verified FSSAI & contract — calling applicant now',
      reviewedByName: 'Promoted Branch Admin',
      updatedAt: pastDate(100),
    })
  );

  // Permanent Owner can delete
  await assertSucceeds(ownerDb.doc('jobApplications/ja_valid').delete());
});

test('appConfig APK update notice requires owner and strict HTTPS URL', async () => {
  const ownerDb = testEnv.authenticatedContext('owner1', { email: OWNER_EMAIL, email_verified: true }).firestore();
  const custDb = testEnv.authenticatedContext('cust1', { email: 'cust1@example.com', email_verified: true }).firestore();
  const now = pastDate();

  const baseConfig = {
    appBrandName: 'Progy',
    announcementBanner: 'New update live!',
    multiBranchEnabled: true,
    defaultDeliveryFee: 29,
    freeDeliveryThreshold: 499,
    gstPercent: 5,
    onDemandMaxKm: 3.5,
    supportEmail: 'support@progy.in',
    supportPhone: '+91 98000 00001',
    refundPolicyText: 'Strict proof-based refunds only.',
    latestApkVersionCode: 2,
    latestApkVersionName: '1.1',
    apkDownloadUrl: 'https://progy-pwa-web-pwa.vercel.app/progy-android.apk',
    updateNotes: 'Bug fixes and auto-update alerts.',
    forceUpdate: false,
    updatedAt: now,
  };

  // Non-owner cannot publish an update notice
  await assertFails(custDb.doc('appConfig/global').set(baseConfig));

  // Reject non-HTTPS APK URL even from Owner
  await assertFails(
    ownerDb.doc('appConfig/global').set({
      ...baseConfig,
      apkDownloadUrl: 'http://evil.example.com/fake.apk',
    })
  );

  // Reject invalid version code (< 1)
  await assertFails(
    ownerDb.doc('appConfig/global').set({
      ...baseConfig,
      latestApkVersionCode: 0,
    })
  );

  // Valid HTTPS update notice succeeds for Owner and is readable by signed-in customer
  await assertSucceeds(ownerDb.doc('appConfig/global').set(baseConfig));
  await assertSucceeds(custDb.doc('appConfig/global').get());
});

test('appConfig editable brand logo and safe payment config reject unsafe URLs, bad UPI, and secret keys', async () => {
  const ownerDb = testEnv.authenticatedContext('owner1', { email: OWNER_EMAIL, email_verified: true }).firestore();
  const custDb = testEnv.authenticatedContext('cust1', { email: 'cust1@example.com', email_verified: true }).firestore();
  const now = pastDate();

  const brandAndPay = {
    appBrandName: 'EmeraldEats',
    announcementBanner: 'New green & black look!',
    multiBranchEnabled: true,
    defaultDeliveryFee: 29,
    freeDeliveryThreshold: 499,
    gstPercent: 5,
    onDemandMaxKm: 3.5,
    supportEmail: 'support@progy.in',
    supportPhone: '+91 98000 00001',
    refundPolicyText: 'Strict proof-based refunds only.',
    appLogoUrl: 'https://progy-pwa-web-pwa.vercel.app/assets/logo.jpg',
    appLogoBase64: '',
    merchantUpiId: 'emeraldeats@okaxis',
    merchantPayeeName: 'EmeraldEats HQ',
    upiEnabled: true,
    cardEnabled: true,
    codEnabled: true,
    paymentGatewayNote: 'Direct UPI or Cash on Delivery',
    updatedAt: now,
  };

  // Reject non-HTTPS logo URL
  await assertFails(ownerDb.doc('appConfig/global').set({ ...brandAndPay, appLogoUrl: 'javascript:alert(1)' }));
  // Reject malformed UPI ID
  await assertFails(ownerDb.doc('appConfig/global').set({ ...brandAndPay, merchantUpiId: 'not-a-upi-id' }));
  // Reject unknown secret fields (e.g. razorpaySecret)
  await assertFails(ownerDb.doc('appConfig/global').set({ ...brandAndPay, razorpaySecret: 'sk_live_forbidden' }));
  // Non-owner cannot change brand or UPI
  await assertFails(custDb.doc('appConfig/global').set(brandAndPay));
  // Valid Owner write succeeds and customer can read
  await assertSucceeds(ownerDb.doc('appConfig/global').set(brandAndPay));
  await assertSucceeds(custDb.doc('appConfig/global').get());
});






