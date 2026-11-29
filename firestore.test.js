const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_1";
const ADMIN_EMAIL = "mpofour@gmail.com";
const CUSTOMER_UID = "cust_uid_1";
const OTHER_UID = "other_uid_2";
const PARTNER_UID = "partner_uid_1";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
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

function sampleProductPayload(overrides = {}) {
  const now = pastDate(5000);
  return {
    nameEn: "Aashirvaad Shudh Chakki Atta",
    nameHi: "आशीर्वाद शुद्ध चक्की आटा",
    descriptionEn: "100% whole wheat chakki atta",
    descriptionHi: "100% शुद्ध गेहूं का आटा",
    categoryId: "cat_atta_rice",
    categoryName: "Atta, Rice & Flour",
    imageKeys: ["img_banner_kirana_staples"],
    mrp: 320,
    sellingPrice: 275,
    allowPriceAboveMrp: false,
    weightLabel: "5 kg",
    stock: 40,
    salesCount: 12,
    variants: [
      { label: "1 kg", mrp: 70, sellingPrice: 62, stock: 50 },
      { label: "5 kg", mrp: 320, sellingPrice: 275, stock: 40 },
    ],
    featured: true,
    bestSeller: true,
    todayDeal: false,
    newArrival: false,
    specialFiftyOff: false,
    hidden: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function sampleOrderPayload(overrides = {}) {
  const now = pastDate(3000);
  return {
    orderNumber: "AK-261128-1001",
    customerUid: "guest",
    customerName: "Ramesh Verma",
    mobileNumber: "9876543210",
    fullAddress: "Ward 4, Near Gayatri Mandir, Udaipura",
    locality: "Udaipura Main Market",
    landmark: "Near Bus Stand",
    latitude: 23.0764,
    longitude: 78.5042,
    distanceKm: 1.8,
    items: [
      {
        productId: "prod_atta_5kg",
        productName: "Aashirvaad Shudh Chakki Atta",
        variantLabel: "5 kg",
        imageKey: "img_banner_kirana_staples",
        quantity: 1,
        mrp: 320,
        sellingPrice: 275,
        discountAmount: 45,
        lineTotalMrp: 320,
        lineTotalSelling: 275,
        lineTotalDiscount: 45,
      },
    ],
    totalMrp: 320,
    totalDiscount: 45,
    couponDiscount: 0,
    deliveryCharge: 0,
    grandTotal: 275,
    paymentMethod: "COD",
    status: "ORDER_PLACED",
    customerOrderIndex: 1,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Public storefront catalog is readable without login; private collections are locked", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("products").doc("prod_1").set(sampleProductPayload());
    await db.collection("orders").doc("ord_1").set(sampleOrderPayload());
  });

  const guestDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(guestDb.collection("products").get());
  await assertSucceeds(guestDb.collection("categories").get());
  await assertFails(guestDb.collection("orders").get());
  await assertFails(guestDb.collection("orders").doc("ord_1").get());
  await assertFails(guestDb.collection("order_tracking").get());
  await assertFails(guestDb.collection("customer_stats").get());
  await assertFails(guestDb.collection("homepage_config").doc("draft").get());
});

test("Bootstrapped Admin can manage products, store_config, and homepage_config; spoofed unverified email fails", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();

  await assertSucceeds(adminDb.collection("products").doc("prod_1").set(sampleProductPayload()));
  await assertFails(spoofedAdminDb.collection("products").doc("prod_2").set(sampleProductPayload()));

  const now = pastDate(2000);
  await assertSucceeds(
    adminDb.collection("store_config").doc("main").set({
      storeName: "APNA KIRANA",
      poweredBy: "G MART",
      locationName: "Udaipura, Raisen, MP - 464770",
      storeLat: 23.0764,
      storeLng: 78.5042,
      serviceRadiusKm: 10.0,
      freeDeliveryOrderCount: 3,
      freeDeliveryThreshold: 500,
      standardDeliveryFee: 40,
      allowCancelBeforePacked: true,
      lowStockThreshold: 10,
      supportPhone: "+919876543210",
      supportWhatsapp: "919876543210",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("homepage_config").doc("published").set({
      banners: [{ id: "b1", titleEn: "Free Delivery", active: true }],
      sections: [{ id: "s1", type: "BEST_SELLERS", visible: true, enabled: true }],
      coupons: [],
      updatedAt: now,
    })
  );
  await assertSucceeds(testEnv.unauthenticatedContext().firestore().collection("homepage_config").doc("published").get());
});

test("Product sellingPrice > MRP is rejected unless allowPriceAboveMrp is true", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertFails(
    adminDb.collection("products").doc("prod_bad").set(
      sampleProductPayload({ mrp: 100, sellingPrice: 120, allowPriceAboveMrp: false })
    )
  );
  await assertSucceeds(
    adminDb.collection("products").doc("prod_ok").set(
      sampleProductPayload({ mrp: 100, sellingPrice: 120, allowPriceAboveMrp: true })
    )
  );
});

test("Guest checkout works within 10km COD and creates order_tracking & customer_stats; rejects >10km or online payment", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const now = pastDate(2000);

  await assertSucceeds(guestDb.collection("orders").doc("ord_g1").set(sampleOrderPayload()));
  await assertSucceeds(
    guestDb.collection("order_tracking").doc("AK-261128-1001_9876543210").set({
      orderId: "ord_g1",
      orderNumber: "AK-261128-1001",
      mobileNumber: "9876543210",
      customerName: "Ramesh Verma",
      locality: "Udaipura Main Market",
      status: "ORDER_PLACED",
      totalMrp: 320,
      totalDiscount: 45,
      deliveryCharge: 0,
      grandTotal: 275,
      paymentMethod: "COD",
      itemCount: 1,
      itemsSummary: [{ name: "Aashirvaad Shudh Chakki Atta", qty: 1, sellingPrice: 275 }],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    guestDb.collection("order_tracking").doc("AK-261128-1001_9876543210").get()
  );
  await assertSucceeds(
    guestDb.collection("customer_stats").doc("9876543210").set({
      mobileNumber: "9876543210",
      orderCount: 1,
      updatedAt: now,
    })
  );

  // Reject >10km
  await assertFails(
    guestDb.collection("orders").doc("ord_far").set(sampleOrderPayload({ distanceKm: 12.5 }))
  );
  // Reject non-COD
  await assertFails(
    guestDb.collection("orders").doc("ord_upi").set(sampleOrderPayload({ paymentMethod: "UPI" }))
  );
  // Reject spoofing another user UID while unauthenticated
  await assertFails(
    guestDb.collection("orders").doc("ord_spoof").set(sampleOrderPayload({ customerUid: CUSTOMER_UID }))
  );
});

test("Delivery partner can read assigned order and mark OUT_FOR_DELIVERY / DELIVERED, cannot hijack unassigned order", async () => {
  const now = pastDate(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("delivery_partners").doc(PARTNER_UID).set({
      uid: PARTNER_UID,
      name: "Suresh Rider",
      email: "suresh@gmart.in",
      phone: "9826011223",
      vehicleNumber: "MP38AB1234",
      active: true,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("orders").doc("ord_assigned").set(
      sampleOrderPayload({
        status: "PACKED",
        deliveryPartnerUid: PARTNER_UID,
        deliveryPartnerName: "Suresh Rider",
        deliveryPartnerPhone: "9826011223",
      })
    );
    await db.collection("orders").doc("ord_other").set(
      sampleOrderPayload({
        orderNumber: "AK-261128-1002",
        status: "PACKED",
        deliveryPartnerUid: "another_partner",
      })
    );
  });

  const partnerDb = testEnv.authenticatedContext(PARTNER_UID).firestore();
  await assertSucceeds(
    partnerDb.collection("orders").where("deliveryPartnerUid", "==", PARTNER_UID).get()
  );
  await assertFails(partnerDb.collection("orders").doc("ord_other").get());

  await assertSucceeds(
    partnerDb.collection("orders").doc("ord_assigned").update({
      status: "OUT_FOR_DELIVERY",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    partnerDb.collection("orders").doc("ord_assigned").update({
      status: "DELIVERED",
      updatedAt: pastDate(500),
    })
  );
  // Terminal state lock: cannot reopen DELIVERED order
  await assertFails(
    partnerDb.collection("orders").doc("ord_assigned").update({
      status: "OUT_FOR_DELIVERY",
      updatedAt: pastDate(100),
    })
  );
});

test("Signed-in customer saved addresses are isolated per user", async () => {
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = pastDate(2000);

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).collection("saved_addresses").doc("addr_1").set({
      userId: CUSTOMER_UID,
      label: "Home",
      fullName: "Priya Sharma",
      mobileNumber: "9876543210",
      fullAddress: "Station Road, Udaipura",
      locality: "Station Road",
      landmark: "Near SBI Bank",
      latitude: 23.078,
      longitude: 78.506,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).collection("saved_addresses").get()
  );
  await assertFails(
    otherDb.collection("users").doc(CUSTOMER_UID).collection("saved_addresses").get()
  );
});
