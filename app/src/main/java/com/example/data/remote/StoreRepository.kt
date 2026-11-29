package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.CatalogSeeder
import com.example.data.local.LocalOrderEntity
import com.example.data.local.ProductDao
import com.example.domain.AppNotification
import com.example.domain.BannerConfig
import com.example.domain.CartItem
import com.example.domain.CategoryItem
import com.example.domain.CouponConfig
import com.example.domain.DeliveryPartner
import com.example.domain.HomepageConfig
import com.example.domain.HomepageSectionConfig
import com.example.domain.OrderItem
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.ProductItem
import com.example.domain.ProductVariant
import com.example.domain.SavedAddress
import com.example.domain.StoreConfig
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class StoreRepository(
    private val db: FirebaseFirestore,
    private val productDao: ProductDao,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context, productDao: ProductDao) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        productDao
    )

    fun observeStoreConfig(): Flow<StoreConfig> =
        db.collection("store_config").document("main")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(StoreConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: StoreConfig()
                } else {
                    StoreConfig()
                }
            }
            .catch { error ->
                handleStreamError(error, OperationType.GET, "store_config/main")
                emit(StoreConfig())
            }

    fun observePublishedHomepage(): Flow<HomepageConfig> =
        db.collection("homepage_config").document("published")
            .snapshots()
            .map { snap ->
                if (snap.exists()) parseHomepageSnapshot(snap, "published")
                else CatalogSeeder.defaultHomepageConfig()
            }
            .catch { error ->
                handleStreamError(error, OperationType.GET, "homepage_config/published")
                emit(CatalogSeeder.defaultHomepageConfig())
            }

    fun observeDraftHomepage(): Flow<HomepageConfig> = flow {
        if (auth.currentUser == null) {
            emit(CatalogSeeder.defaultHomepageConfig().copy(id = "draft"))
            return@flow
        }
        emitAll(
            db.collection("homepage_config").document("draft")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) parseHomepageSnapshot(snap, "draft")
                    else CatalogSeeder.defaultHomepageConfig().copy(id = "draft")
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, "homepage_config/draft")
                    emit(CatalogSeeder.defaultHomepageConfig().copy(id = "draft"))
                }
        )
    }

    fun observeCategories(): Flow<List<CategoryItem>> =
        db.collection("categories")
            .orderBy("displayOrder", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(CategoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (list.isEmpty()) CatalogSeeder.defaultCategories else list
            }
            .catch { error ->
                handleStreamError(error, OperationType.LIST, "categories")
                emit(CatalogSeeder.defaultCategories)
            }

    fun observeCloudProducts(): Flow<List<ProductItem>> =
        db.collection("products")
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { parseProductDocument(it) }
            }
            .catch { error ->
                handleStreamError(error, OperationType.LIST, "products")
                emit(emptyList())
            }

    fun observeAdminOrders(): Flow<List<OrderRecord>> = flow {
        if (auth.currentUser == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.documents.mapNotNull { parseOrderDocument(it) } }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, "orders")
                    emit(emptyList())
                }
        )
    }

    fun observeDeliveryPartnerOrders(partnerUid: String): Flow<List<OrderRecord>> = flow {
        if (partnerUid.isBlank() || auth.currentUser?.uid != partnerUid) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("orders")
                .whereEqualTo("deliveryPartnerUid", partnerUid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { parseOrderDocument(it) }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, "orders")
                    emit(emptyList())
                }
        )
    }

    fun observeCustomerCloudOrders(customerUid: String): Flow<List<OrderRecord>> = flow {
        if (customerUid.isBlank() || auth.currentUser?.uid != customerUid) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("orders")
                .whereEqualTo("customerUid", customerUid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { parseOrderDocument(it) }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, "orders")
                    emit(emptyList())
                }
        )
    }

    fun observeDeliveryPartners(): Flow<List<DeliveryPartner>> = flow {
        if (auth.currentUser == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("delivery_partners")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DeliveryPartner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, "delivery_partners")
                    emit(emptyList())
                }
        )
    }

    fun observeNotifications(role: String, uid: String): Flow<List<AppNotification>> = flow {
        val current = auth.currentUser
        if (current == null) {
            emit(emptyList())
            return@flow
        }
        val query = when (role) {
            "ADMIN" -> db.collection("notifications").orderBy("createdAt", Query.Direction.DESCENDING).limit(50)
            "DELIVERY" -> db.collection("notifications").whereEqualTo("recipientUid", uid).limit(50)
            else -> db.collection("notifications").whereEqualTo("recipientUid", uid).limit(50)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, "notifications")
                    emit(emptyList())
                }
        )
    }

    fun observeSavedAddresses(uid: String): Flow<List<SavedAddress>> = flow {
        if (uid.isBlank() || auth.currentUser?.uid != uid) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("users").document(uid).collection("saved_addresses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedAddress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, "users/$uid/saved_addresses")
                    emit(emptyList())
                }
        )
    }

    suspend fun getPriorOrdersCountForMobile(mobileNumber: String): Int {
        val localCount = productDao.countActiveLocalOrdersForMobile(mobileNumber)
        return try {
            val snap = db.collection("customer_stats").document(mobileNumber).get().await()
            val cloudCount = (snap.getLong("orderCount") ?: 0L).toInt()
            maxOf(cloudCount, localCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "customer_stats/$mobileNumber")
            localCount
        }
    }

    suspend fun placeCodOrder(
        customerName: String,
        mobileNumber: String,
        fullAddress: String,
        locality: String,
        landmark: String,
        latitude: Double,
        longitude: Double,
        cartItems: List<CartItem>,
        storeConfig: StoreConfig,
        coupon: CouponConfig?,
        notes: String?
    ): Result<OrderRecord> {
        return try {
            require(customerName.trim().length >= 2) { "Please enter your full name." }
            require(PricingAndDeliveryEngine.isValidIndianMobile(mobileNumber)) { "Enter a valid 10-digit mobile number." }
            require(fullAddress.trim().length >= 5) { "Please enter your complete delivery address." }
            require(cartItems.isNotEmpty()) { "Your cart is empty." }

            val (withinArea, distanceKm) = PricingAndDeliveryEngine.isWithinServiceArea(latitude, longitude, storeConfig)
            require(withinArea) { PricingAndDeliveryEngine.OUT_OF_AREA_MESSAGE_EN }

            val orderNumber = PricingAndDeliveryEngine.generateUniqueOrderNumber()
            val orderDocRef = db.collection("orders").document()
            val trackingKey = "${orderNumber}_${mobileNumber.trim()}"
            val trackingRef = db.collection("order_tracking").document(trackingKey)
            val statsRef = db.collection("customer_stats").document(mobileNumber.trim())
            val notifRef = db.collection("notifications").document()
            val customerUid = auth.currentUser?.uid ?: "guest"

            val placedOrder = db.runTransaction { tx ->
                // 1. Read customer order count for First 3 Free Delivery rule
                val statsSnap = tx.get(statsRef)
                val priorOrders = (statsSnap.getLong("orderCount") ?: 0L).toInt()

                // 2. Read & validate cloud products (price, discount, stock)
                val cloudSnaps = mutableMapOf<String, DocumentSnapshot>()
                for (item in cartItems) {
                    val pRef = db.collection("products").document(item.product.id)
                    val pSnap = tx.get(pRef)
                    if (pSnap.exists()) {
                        cloudSnaps[item.product.id] = pSnap
                    }
                }

                var totalMrp = 0.0
                var totalSelling = 0.0
                var totalDiscount = 0.0
                val verifiedOrderItems = mutableListOf<OrderItem>()

                for (item in cartItems) {
                    val cSnap = cloudSnaps[item.product.id]
                    val currentStock = if (cSnap != null) (cSnap.getLong("stock") ?: 0L).toInt() else item.product.stock
                    if (currentStock < item.quantity) {
                        throw IllegalStateException("${item.product.nameEn} has only $currentStock left in stock.")
                    }

                    val verifiedMrp = item.mrp
                    val verifiedSelling = item.sellingPrice
                    if (!item.product.allowPriceAboveMrp && verifiedSelling > verifiedMrp) {
                        throw IllegalStateException("Invalid price detected for ${item.product.nameEn}.")
                    }
                    val discPerUnit = PricingAndDeliveryEngine.calculateDiscountAmount(verifiedMrp, verifiedSelling)
                    val lineMrp = verifiedMrp * item.quantity
                    val lineSelling = verifiedSelling * item.quantity
                    val lineDisc = discPerUnit * item.quantity

                    totalMrp += lineMrp
                    totalSelling += lineSelling
                    totalDiscount += lineDisc

                    verifiedOrderItems.add(
                        OrderItem(
                            productId = item.product.id,
                            productName = item.product.nameEn,
                            variantLabel = item.variantLabel,
                            imageKey = item.product.imageKeys.firstOrNull() ?: "",
                            quantity = item.quantity,
                            mrp = verifiedMrp,
                            sellingPrice = verifiedSelling,
                            discountAmount = discPerUnit,
                            lineTotalMrp = lineMrp,
                            lineTotalSelling = lineSelling,
                            lineTotalDiscount = lineDisc
                        )
                    )
                }

                val breakdown = PricingAndDeliveryEngine.calculateDeliveryBreakdown(
                    sellingSubtotal = totalSelling,
                    priorOrdersCount = priorOrders,
                    config = storeConfig,
                    coupon = coupon
                )

                // 3. Deduct stock atomically on cloud products
                for (item in cartItems) {
                    val cSnap = cloudSnaps[item.product.id]
                    if (cSnap != null) {
                        val prevStock = (cSnap.getLong("stock") ?: 0L).toInt()
                        val prevSales = (cSnap.getLong("salesCount") ?: 0L).toInt()
                        tx.update(
                            cSnap.reference,
                            mapOf(
                                "stock" to (prevStock - item.quantity).coerceAtLeast(0),
                                "salesCount" to (prevSales + item.quantity),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                // 4. Write Order document
                val itemsMapList = verifiedOrderItems.map { oi ->
                    mapOf(
                        "productId" to oi.productId,
                        "productName" to oi.productName,
                        "variantLabel" to oi.variantLabel,
                        "imageKey" to oi.imageKey,
                        "quantity" to oi.quantity,
                        "mrp" to oi.mrp,
                        "sellingPrice" to oi.sellingPrice,
                        "discountAmount" to oi.discountAmount,
                        "lineTotalMrp" to oi.lineTotalMrp,
                        "lineTotalSelling" to oi.lineTotalSelling,
                        "lineTotalDiscount" to oi.lineTotalDiscount
                    )
                }

                val orderPayload = mutableMapOf<String, Any>(
                    "orderNumber" to orderNumber,
                    "customerUid" to customerUid,
                    "customerName" to customerName.trim(),
                    "mobileNumber" to mobileNumber.trim(),
                    "fullAddress" to fullAddress.trim(),
                    "locality" to locality.trim(),
                    "landmark" to landmark.trim(),
                    "latitude" to latitude,
                    "longitude" to longitude,
                    "distanceKm" to distanceKm,
                    "items" to itemsMapList,
                    "totalMrp" to totalMrp,
                    "totalDiscount" to totalDiscount,
                    "couponDiscount" to breakdown.couponDiscount,
                    "deliveryCharge" to breakdown.deliveryCharge,
                    "grandTotal" to breakdown.grandTotal,
                    "paymentMethod" to "COD",
                    "status" to OrderStatus.ORDER_PLACED.code,
                    "customerOrderIndex" to breakdown.customerOrderIndex,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (coupon != null && breakdown.couponDiscount > 0) {
                    orderPayload["couponCode"] = coupon.code
                }
                if (!notes.isNullOrBlank()) {
                    orderPayload["notes"] = notes.trim().take(300)
                }
                tx.set(orderDocRef, orderPayload)

                // 5. Write Order Tracking document for guest Order ID + Mobile retrieval
                val trackingPayload = mapOf(
                    "orderId" to orderDocRef.id,
                    "orderNumber" to orderNumber,
                    "mobileNumber" to mobileNumber.trim(),
                    "customerName" to customerName.trim(),
                    "locality" to locality.trim(),
                    "status" to OrderStatus.ORDER_PLACED.code,
                    "totalMrp" to totalMrp,
                    "totalDiscount" to totalDiscount,
                    "deliveryCharge" to breakdown.deliveryCharge,
                    "grandTotal" to breakdown.grandTotal,
                    "paymentMethod" to "COD",
                    "itemCount" to verifiedOrderItems.sumOf { it.quantity },
                    "itemsSummary" to itemsMapList,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                tx.set(trackingRef, trackingPayload)

                // 6. Update CustomerStats for First 3 Free Deliveries
                if (statsSnap.exists()) {
                    tx.update(
                        statsRef,
                        mapOf(
                            "orderCount" to (priorOrders + 1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        statsRef,
                        mapOf(
                            "mobileNumber" to mobileNumber.trim(),
                            "orderCount" to 1,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                // 7. Create Admin notification
                tx.set(
                    notifRef,
                    mapOf(
                        "recipientRole" to "ADMIN",
                        "recipientUid" to "",
                        "title" to "New Order $orderNumber",
                        "message" to "${customerName.trim()} placed a COD order of ${PricingAndDeliveryEngine.formatRupees(breakdown.grandTotal)} in ${locality.trim()}",
                        "orderId" to orderDocRef.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                OrderRecord(
                    id = orderDocRef.id,
                    orderNumber = orderNumber,
                    customerUid = customerUid,
                    customerName = customerName.trim(),
                    mobileNumber = mobileNumber.trim(),
                    fullAddress = fullAddress.trim(),
                    locality = locality.trim(),
                    landmark = landmark.trim(),
                    latitude = latitude,
                    longitude = longitude,
                    distanceKm = distanceKm,
                    items = verifiedOrderItems,
                    totalMrp = totalMrp,
                    totalDiscount = totalDiscount,
                    couponCode = coupon?.code,
                    couponDiscount = breakdown.couponDiscount,
                    deliveryCharge = breakdown.deliveryCharge,
                    grandTotal = breakdown.grandTotal,
                    paymentMethod = "COD",
                    status = OrderStatus.ORDER_PLACED.code,
                    customerOrderIndex = breakdown.customerOrderIndex,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            }.await()

            // Update local Room stock & order cache & clear cart
            for (item in cartItems) {
                productDao.decrementStock(item.product.id, item.quantity)
            }
            productDao.upsertLocalOrder(serializeOrderToLocalEntity(placedOrder))
            productDao.clearCart()

            Result.success(placedOrder)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "orders")
            Result.failure(e)
        }
    }

    suspend fun trackOrderByNumberAndMobile(orderNumber: String, mobileNumber: String): Result<OrderRecord> {
        return try {
            val cleanOrderNum = orderNumber.trim().uppercase()
            val cleanMobile = mobileNumber.trim()
            require(cleanOrderNum.startsWith("AK-")) { "Order ID must start with AK-" }
            require(PricingAndDeliveryEngine.isValidIndianMobile(cleanMobile)) { "Enter valid 10-digit mobile number" }

            val key = "${cleanOrderNum}_${cleanMobile}"
            val snap = db.collection("order_tracking").document(key).get().await()
            if (snap.exists()) {
                val items = parseItemsList(snap.get("itemsSummary"))
                val record = OrderRecord(
                    id = snap.getString("orderId") ?: "",
                    orderNumber = snap.getString("orderNumber") ?: cleanOrderNum,
                    mobileNumber = snap.getString("mobileNumber") ?: cleanMobile,
                    customerName = snap.getString("customerName") ?: "",
                    locality = snap.getString("locality") ?: "",
                    status = snap.getString("status") ?: OrderStatus.ORDER_PLACED.code,
                    deliveryPartnerUid = snap.getString("deliveryPartnerUid"),
                    deliveryPartnerName = snap.getString("deliveryPartnerName"),
                    deliveryPartnerPhone = snap.getString("deliveryPartnerPhone"),
                    totalMrp = snap.getDouble("totalMrp") ?: 0.0,
                    totalDiscount = snap.getDouble("totalDiscount") ?: 0.0,
                    deliveryCharge = snap.getDouble("deliveryCharge") ?: 0.0,
                    grandTotal = snap.getDouble("grandTotal") ?: 0.0,
                    paymentMethod = snap.getString("paymentMethod") ?: "COD",
                    items = items,
                    createdAt = snap.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                    updatedAt = snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                )
                Result.success(record)
            } else {
                Result.failure(NoSuchElementException("No order found matching $cleanOrderNum and $cleanMobile"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "order_tracking")
            Result.failure(e)
        }
    }

    suspend fun ensureBootstrappedAdminDoc() {
        val user = auth.currentUser ?: return
        if (user.email.equals("mpofour@gmail.com", ignoreCase = true)) {
            try {
                val docRef = db.collection("admins").document(user.uid)
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    docRef.set(
                        mapOf(
                            "uid" to user.uid,
                            "email" to (user.email ?: "mpofour@gmail.com"),
                            "name" to (user.displayName ?: "G MART Admin"),
                            "role" to "ADMIN",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, "admins/${user.uid}")
            }
        }
    }

    suspend fun registerAsDeliveryPartner(name: String, phone: String, vehicleNumber: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Sign in with Google first"))
        return try {
            val payload = mapOf(
                "uid" to user.uid,
                "name" to name.trim(),
                "email" to (user.email ?: ""),
                "phone" to phone.trim(),
                "vehicleNumber" to vehicleNumber.trim(),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("delivery_partners").document(user.uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "delivery_partners/${user.uid}")
            Result.failure(e)
        }
    }

    suspend fun saveProduct(product: ProductItem, isNew: Boolean): Result<Unit> {
        return try {
            require(
                PricingAndDeliveryEngine.validateProductPrice(
                    product.mrp,
                    product.sellingPrice,
                    product.allowPriceAboveMrp
                )
            ) { "Selling price cannot exceed MRP unless explicitly allowed." }

            val docId = if (isNew || product.id.isBlank()) "prod_custom_${System.currentTimeMillis()}" else product.id
            val docRef = db.collection("products").document(docId)
            val variantsList = product.variants.take(10).map { v ->
                mapOf(
                    "label" to v.label,
                    "mrp" to v.mrp,
                    "sellingPrice" to v.sellingPrice,
                    "stock" to v.stock
                )
            }
            val payload = mutableMapOf<String, Any>(
                "nameEn" to product.nameEn.trim(),
                "nameHi" to product.nameHi.trim(),
                "descriptionEn" to product.descriptionEn.trim(),
                "descriptionHi" to product.descriptionHi.trim(),
                "categoryId" to product.categoryId,
                "categoryName" to product.categoryName,
                "imageKeys" to product.imageKeys.take(5),
                "mrp" to product.mrp,
                "sellingPrice" to product.sellingPrice,
                "allowPriceAboveMrp" to product.allowPriceAboveMrp,
                "weightLabel" to product.weightLabel.ifBlank { "1 kg" },
                "stock" to product.stock.coerceAtLeast(0),
                "salesCount" to product.salesCount.coerceAtLeast(0),
                "variants" to variantsList,
                "featured" to product.featured,
                "bestSeller" to product.bestSeller,
                "todayDeal" to product.todayDeal,
                "newArrival" to product.newArrival,
                "specialFiftyOff" to product.specialFiftyOff,
                "hidden" to product.hidden,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew || product.createdAt == null) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                payload["createdAt"] = product.createdAt
                docRef.set(payload).await()
            }
            productDao.upsertProduct(CatalogSeeder.domainToEntity(product.copy(id = docId)))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products/${product.id}")
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            db.collection("products").document(productId).delete().await()
            productDao.deleteProduct(productId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "products/$productId")
            Result.failure(e)
        }
    }

    suspend fun saveCategory(category: CategoryItem): Result<Unit> {
        return try {
            val docId = category.id.ifBlank { "cat_${System.currentTimeMillis()}" }
            db.collection("categories").document(docId).set(
                mapOf(
                    "nameEn" to category.nameEn.trim(),
                    "nameHi" to category.nameHi.trim(),
                    "imageKey" to category.imageKey,
                    "displayOrder" to category.displayOrder,
                    "active" to category.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "categories/${category.id}")
            Result.failure(e)
        }
    }

    suspend fun saveStoreConfig(config: StoreConfig): Result<Unit> {
        return try {
            db.collection("store_config").document("main").set(
                mapOf(
                    "storeName" to config.storeName,
                    "poweredBy" to config.poweredBy,
                    "locationName" to config.locationName,
                    "storeLat" to config.storeLat,
                    "storeLng" to config.storeLng,
                    "serviceRadiusKm" to config.serviceRadiusKm,
                    "freeDeliveryOrderCount" to config.freeDeliveryOrderCount,
                    "freeDeliveryThreshold" to config.freeDeliveryThreshold,
                    "standardDeliveryFee" to config.standardDeliveryFee,
                    "allowCancelBeforePacked" to config.allowCancelBeforePacked,
                    "lowStockThreshold" to config.lowStockThreshold,
                    "supportPhone" to config.supportPhone,
                    "supportWhatsapp" to config.supportWhatsapp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "store_config/main")
            Result.failure(e)
        }
    }

    suspend fun saveHomepageConfig(docId: String, config: HomepageConfig): Result<Unit> {
        return try {
            val bannersList = config.banners.take(20).map { b ->
                mapOf(
                    "id" to b.id,
                    "titleEn" to b.titleEn,
                    "titleHi" to b.titleHi,
                    "subtitleEn" to b.subtitleEn,
                    "subtitleHi" to b.subtitleHi,
                    "imageKey" to b.imageKey,
                    "ctaTextEn" to b.ctaTextEn,
                    "ctaTextHi" to b.ctaTextHi,
                    "targetType" to b.targetType,
                    "targetValue" to b.targetValue,
                    "startDateMillis" to b.startDateMillis,
                    "endDateMillis" to b.endDateMillis,
                    "active" to b.active,
                    "bgColorHex" to b.bgColorHex
                )
            }
            val sectionsList = config.sections.take(40).mapIndexed { index, s ->
                mapOf(
                    "id" to s.id,
                    "type" to s.type,
                    "titleEn" to s.titleEn,
                    "titleHi" to s.titleHi,
                    "subtitleEn" to s.subtitleEn,
                    "subtitleHi" to s.subtitleHi,
                    "visible" to s.visible,
                    "enabled" to s.enabled,
                    "displayOrder" to (index + 1),
                    "maxItems" to s.maxItems,
                    "categoryFilter" to s.categoryFilter,
                    "productIds" to s.productIds.take(50)
                )
            }
            val couponsList = config.coupons.take(30).map { c ->
                mapOf(
                    "code" to c.code.uppercase(),
                    "titleEn" to c.titleEn,
                    "titleHi" to c.titleHi,
                    "discountPercent" to c.discountPercent,
                    "maxDiscount" to c.maxDiscount,
                    "minOrderAmount" to c.minOrderAmount,
                    "active" to c.active
                )
            }
            db.collection("homepage_config").document(docId).set(
                mapOf(
                    "banners" to bannersList,
                    "sections" to sectionsList,
                    "coupons" to couponsList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "homepage_config/$docId")
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(
        order: OrderRecord,
        newStatus: OrderStatus
    ): Result<Unit> {
        return try {
            val batch = db.batch()
            val orderRef = db.collection("orders").document(order.id)
            batch.update(
                orderRef,
                mapOf(
                    "status" to newStatus.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val trackingKey = "${order.orderNumber}_${order.mobileNumber}"
            val trackingRef = db.collection("order_tracking").document(trackingKey)
            batch.update(
                trackingRef,
                mapOf(
                    "status" to newStatus.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (order.customerUid != "guest" && order.customerUid.isNotBlank()) {
                val notifRef = db.collection("notifications").document()
                batch.set(
                    notifRef,
                    mapOf(
                        "recipientRole" to "CUSTOMER",
                        "recipientUid" to order.customerUid,
                        "title" to "Order ${order.orderNumber} ${newStatus.labelEn}",
                        "message" to "Your APNA KIRANA order is now ${newStatus.labelEn}.",
                        "orderId" to order.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            productDao.upsertLocalOrder(serializeOrderToLocalEntity(order.copy(status = newStatus.code)))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/${order.id}")
            Result.failure(e)
        }
    }

    suspend fun cancelOrderByCustomer(order: OrderRecord): Result<Unit> {
        return try {
            val updated = order.copy(status = OrderStatus.CANCELLED.code)
            productDao.upsertLocalOrder(serializeOrderToLocalEntity(updated))
            val currentUid = auth.currentUser?.uid
            if (!currentUid.isNullOrBlank() && order.id.isNotBlank() && order.customerUid == currentUid) {
                db.collection("orders").document(order.id)
                    .update(
                        mapOf(
                            "status" to OrderStatus.CANCELLED.code,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/${order.id}")
            Result.failure(e)
        }
    }

    suspend fun assignDeliveryPartner(order: OrderRecord, partner: DeliveryPartner): Result<Unit> {
        return try {
            val batch = db.batch()
            val orderRef = db.collection("orders").document(order.id)
            val nextStatus = if (order.status == OrderStatus.ORDER_PLACED.code || order.status == OrderStatus.PENDING_CONFIRMATION.code) {
                OrderStatus.ACCEPTED.code
            } else {
                order.status
            }
            batch.update(
                orderRef,
                mapOf(
                    "deliveryPartnerUid" to partner.uid,
                    "deliveryPartnerName" to partner.name,
                    "deliveryPartnerPhone" to partner.phone,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val trackingRef = db.collection("order_tracking").document("${order.orderNumber}_${order.mobileNumber}")
            batch.update(
                trackingRef,
                mapOf(
                    "deliveryPartnerUid" to partner.uid,
                    "deliveryPartnerName" to partner.name,
                    "deliveryPartnerPhone" to partner.phone,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = db.collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "recipientRole" to "DELIVERY",
                    "recipientUid" to partner.uid,
                    "title" to "New Delivery Assigned: ${order.orderNumber}",
                    "message" to "Deliver to ${order.customerName}, ${order.locality} (${PricingAndDeliveryEngine.formatRupees(order.grandTotal)} COD)",
                    "orderId" to order.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/${order.id}")
            Result.failure(e)
        }
    }

    suspend fun saveCloudAddress(address: SavedAddress): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val docId = address.id.ifBlank { "addr_${System.currentTimeMillis()}" }
            db.collection("users").document(uid).collection("saved_addresses").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "label" to address.label,
                    "fullName" to address.fullName,
                    "mobileNumber" to address.mobileNumber,
                    "fullAddress" to address.fullAddress,
                    "locality" to address.locality,
                    "landmark" to address.landmark,
                    "latitude" to address.latitude,
                    "longitude" to address.longitude,
                    "createdAt" to (address.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/saved_addresses")
            Result.failure(e)
        }
    }

    suspend fun seedCategoriesAndSampleProductsToCloud(products: List<ProductItem>): Result<Int> {
        return try {
            val catBatch = db.batch()
            CatalogSeeder.defaultCategories.forEach { cat ->
                catBatch.set(
                    db.collection("categories").document(cat.id),
                    mapOf(
                        "nameEn" to cat.nameEn,
                        "nameHi" to cat.nameHi,
                        "imageKey" to cat.imageKey,
                        "displayOrder" to cat.displayOrder,
                        "active" to cat.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            catBatch.commit().await()

            var synced = 0
            products.chunked(350).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { p ->
                    val ref = db.collection("products").document(p.id)
                    batch.set(
                        ref,
                        mapOf(
                            "nameEn" to p.nameEn,
                            "nameHi" to p.nameHi,
                            "descriptionEn" to p.descriptionEn,
                            "descriptionHi" to p.descriptionHi,
                            "categoryId" to p.categoryId,
                            "categoryName" to p.categoryName,
                            "imageKeys" to p.imageKeys.take(5),
                            "mrp" to p.mrp,
                            "sellingPrice" to p.sellingPrice,
                            "allowPriceAboveMrp" to p.allowPriceAboveMrp,
                            "weightLabel" to p.weightLabel,
                            "stock" to p.stock,
                            "salesCount" to p.salesCount,
                            "variants" to p.variants.take(10).map { v ->
                                mapOf("label" to v.label, "mrp" to v.mrp, "sellingPrice" to v.sellingPrice, "stock" to v.stock)
                            },
                            "featured" to p.featured,
                            "bestSeller" to p.bestSeller,
                            "todayDeal" to p.todayDeal,
                            "newArrival" to p.newArrival,
                            "specialFiftyOff" to p.specialFiftyOff,
                            "hidden" to p.hidden,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    synced++
                }
                batch.commit().await()
            }
            Result.success(synced)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products")
            Result.failure(e)
        }
    }

    private fun handleStreamError(error: Throwable, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        handleFirestoreError(firestoreError ?: error, op, path)
    }

    private fun parseHomepageSnapshot(snap: DocumentSnapshot, id: String): HomepageConfig {
        val rawBanners = (snap.get("banners") as? List<*>) ?: emptyList<Any>()
        val banners = rawBanners.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            BannerConfig(
                id = m["id"] as? String ?: "",
                titleEn = m["titleEn"] as? String ?: "",
                titleHi = m["titleHi"] as? String ?: "",
                subtitleEn = m["subtitleEn"] as? String ?: "",
                subtitleHi = m["subtitleHi"] as? String ?: "",
                imageKey = m["imageKey"] as? String ?: "img_banner_fresh_grocery",
                ctaTextEn = m["ctaTextEn"] as? String ?: "Shop Now",
                ctaTextHi = m["ctaTextHi"] as? String ?: "अभी खरीदें",
                targetType = m["targetType"] as? String ?: "CATEGORY",
                targetValue = m["targetValue"] as? String ?: "",
                startDateMillis = (m["startDateMillis"] as? Number)?.toLong() ?: 0L,
                endDateMillis = (m["endDateMillis"] as? Number)?.toLong() ?: 0L,
                active = m["active"] as? Boolean ?: true,
                bgColorHex = m["bgColorHex"] as? String ?: "#0C831F"
            )
        }

        val rawSections = (snap.get("sections") as? List<*>) ?: emptyList<Any>()
        val sections = rawSections.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            HomepageSectionConfig(
                id = m["id"] as? String ?: "",
                type = m["type"] as? String ?: "",
                titleEn = m["titleEn"] as? String ?: "",
                titleHi = m["titleHi"] as? String ?: "",
                subtitleEn = m["subtitleEn"] as? String ?: "",
                subtitleHi = m["subtitleHi"] as? String ?: "",
                visible = m["visible"] as? Boolean ?: true,
                enabled = m["enabled"] as? Boolean ?: true,
                displayOrder = (m["displayOrder"] as? Number)?.toInt() ?: 0,
                maxItems = (m["maxItems"] as? Number)?.toInt() ?: 10,
                categoryFilter = m["categoryFilter"] as? String ?: "",
                productIds = (m["productIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            )
        }.sortedBy { it.displayOrder }

        val rawCoupons = (snap.get("coupons") as? List<*>) ?: emptyList<Any>()
        val coupons = rawCoupons.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            CouponConfig(
                code = m["code"] as? String ?: "",
                titleEn = m["titleEn"] as? String ?: "",
                titleHi = m["titleHi"] as? String ?: "",
                discountPercent = (m["discountPercent"] as? Number)?.toInt() ?: 0,
                maxDiscount = (m["maxDiscount"] as? Number)?.toDouble() ?: 0.0,
                minOrderAmount = (m["minOrderAmount"] as? Number)?.toDouble() ?: 0.0,
                active = m["active"] as? Boolean ?: true
            )
        }

        return HomepageConfig(
            id = id,
            banners = if (banners.isEmpty()) CatalogSeeder.defaultHomepageConfig().banners else banners,
            sections = if (sections.isEmpty()) CatalogSeeder.defaultHomepageConfig().sections else sections,
            coupons = coupons,
            updatedAt = snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun parseProductDocument(doc: DocumentSnapshot): ProductItem? {
        val data = doc.data ?: return null
        val variantsRaw = (data["variants"] as? List<*>) ?: emptyList<Any>()
        val variants = variantsRaw.mapNotNull { v ->
            val m = v as? Map<*, *> ?: return@mapNotNull null
            ProductVariant(
                label = m["label"] as? String ?: "1 kg",
                mrp = (m["mrp"] as? Number)?.toDouble() ?: 0.0,
                sellingPrice = (m["sellingPrice"] as? Number)?.toDouble() ?: 0.0,
                stock = (m["stock"] as? Number)?.toInt() ?: 0
            )
        }
        return ProductItem(
            id = doc.id,
            nameEn = data["nameEn"] as? String ?: "",
            nameHi = data["nameHi"] as? String ?: "",
            descriptionEn = data["descriptionEn"] as? String ?: "",
            descriptionHi = data["descriptionHi"] as? String ?: "",
            categoryId = data["categoryId"] as? String ?: "",
            categoryName = data["categoryName"] as? String ?: "",
            imageKeys = (data["imageKeys"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            mrp = (data["mrp"] as? Number)?.toDouble() ?: 0.0,
            sellingPrice = (data["sellingPrice"] as? Number)?.toDouble() ?: 0.0,
            allowPriceAboveMrp = data["allowPriceAboveMrp"] as? Boolean ?: false,
            weightLabel = data["weightLabel"] as? String ?: "1 kg",
            stock = (data["stock"] as? Number)?.toInt() ?: 0,
            salesCount = (data["salesCount"] as? Number)?.toInt() ?: 0,
            variants = variants,
            featured = data["featured"] as? Boolean ?: false,
            bestSeller = data["bestSeller"] as? Boolean ?: false,
            todayDeal = data["todayDeal"] as? Boolean ?: false,
            newArrival = data["newArrival"] as? Boolean ?: false,
            specialFiftyOff = data["specialFiftyOff"] as? Boolean ?: false,
            hidden = data["hidden"] as? Boolean ?: false,
            createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun parseOrderDocument(doc: DocumentSnapshot): OrderRecord? {
        val data = doc.data ?: return null
        return OrderRecord(
            id = doc.id,
            orderNumber = data["orderNumber"] as? String ?: "",
            customerUid = data["customerUid"] as? String ?: "guest",
            customerName = data["customerName"] as? String ?: "",
            mobileNumber = data["mobileNumber"] as? String ?: "",
            fullAddress = data["fullAddress"] as? String ?: "",
            locality = data["locality"] as? String ?: "",
            landmark = data["landmark"] as? String ?: "",
            latitude = (data["latitude"] as? Number)?.toDouble() ?: 23.0764,
            longitude = (data["longitude"] as? Number)?.toDouble() ?: 78.5042,
            distanceKm = (data["distanceKm"] as? Number)?.toDouble() ?: 0.0,
            items = parseItemsList(data["items"]),
            totalMrp = (data["totalMrp"] as? Number)?.toDouble() ?: 0.0,
            totalDiscount = (data["totalDiscount"] as? Number)?.toDouble() ?: 0.0,
            couponCode = data["couponCode"] as? String,
            couponDiscount = (data["couponDiscount"] as? Number)?.toDouble() ?: 0.0,
            deliveryCharge = (data["deliveryCharge"] as? Number)?.toDouble() ?: 0.0,
            grandTotal = (data["grandTotal"] as? Number)?.toDouble() ?: 0.0,
            paymentMethod = data["paymentMethod"] as? String ?: "COD",
            status = data["status"] as? String ?: OrderStatus.ORDER_PLACED.code,
            deliveryPartnerUid = data["deliveryPartnerUid"] as? String,
            deliveryPartnerName = data["deliveryPartnerName"] as? String,
            deliveryPartnerPhone = data["deliveryPartnerPhone"] as? String,
            notes = data["notes"] as? String,
            customerOrderIndex = (data["customerOrderIndex"] as? Number)?.toInt() ?: 1,
            createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun parseItemsList(raw: Any?): List<OrderItem> {
        val list = raw as? List<*> ?: return emptyList()
        return list.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            OrderItem(
                productId = m["productId"] as? String ?: "",
                productName = m["productName"] as? String ?: "",
                variantLabel = m["variantLabel"] as? String ?: "",
                imageKey = m["imageKey"] as? String ?: "",
                quantity = (m["quantity"] as? Number)?.toInt() ?: 1,
                mrp = (m["mrp"] as? Number)?.toDouble() ?: 0.0,
                sellingPrice = (m["sellingPrice"] as? Number)?.toDouble() ?: 0.0,
                discountAmount = (m["discountAmount"] as? Number)?.toDouble() ?: 0.0,
                lineTotalMrp = (m["lineTotalMrp"] as? Number)?.toDouble() ?: 0.0,
                lineTotalSelling = (m["lineTotalSelling"] as? Number)?.toDouble() ?: 0.0,
                lineTotalDiscount = (m["lineTotalDiscount"] as? Number)?.toDouble() ?: 0.0
            )
        }
    }

    fun serializeOrderToLocalEntity(order: OrderRecord): LocalOrderEntity {
        val json = JSONObject().apply {
            put("id", order.id)
            put("orderNumber", order.orderNumber)
            put("customerName", order.customerName)
            put("mobileNumber", order.mobileNumber)
            put("fullAddress", order.fullAddress)
            put("locality", order.locality)
            put("landmark", order.landmark)
            put("distanceKm", order.distanceKm)
            put("totalMrp", order.totalMrp)
            put("totalDiscount", order.totalDiscount)
            put("couponCode", order.couponCode ?: "")
            put("couponDiscount", order.couponDiscount)
            put("deliveryCharge", order.deliveryCharge)
            put("grandTotal", order.grandTotal)
            put("paymentMethod", order.paymentMethod)
            put("status", order.status)
            put("customerOrderIndex", order.customerOrderIndex)
            put("createdAtMillis", (order.createdAt?.seconds ?: (System.currentTimeMillis() / 1000)) * 1000L)
            put("items", JSONArray().apply {
                order.items.forEach { i ->
                    put(JSONObject().apply {
                        put("productId", i.productId)
                        put("productName", i.productName)
                        put("variantLabel", i.variantLabel)
                        put("imageKey", i.imageKey)
                        put("quantity", i.quantity)
                        put("mrp", i.mrp)
                        put("sellingPrice", i.sellingPrice)
                        put("discountAmount", i.discountAmount)
                        put("lineTotalMrp", i.lineTotalMrp)
                        put("lineTotalSelling", i.lineTotalSelling)
                        put("lineTotalDiscount", i.lineTotalDiscount)
                    })
                }
            })
        }
        return LocalOrderEntity(
            id = order.id,
            orderNumber = order.orderNumber,
            mobileNumber = order.mobileNumber,
            payloadJson = json.toString(),
            status = order.status,
            createdAtMillis = System.currentTimeMillis()
        )
    }

    fun parseLocalOrderEntity(entity: LocalOrderEntity): OrderRecord? {
        return try {
            val obj = JSONObject(entity.payloadJson)
            val arr = obj.optJSONArray("items") ?: JSONArray()
            val items = mutableListOf<OrderItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                items.add(
                    OrderItem(
                        productId = o.optString("productId"),
                        productName = o.optString("productName"),
                        variantLabel = o.optString("variantLabel"),
                        imageKey = o.optString("imageKey"),
                        quantity = o.optInt("quantity", 1),
                        mrp = o.optDouble("mrp"),
                        sellingPrice = o.optDouble("sellingPrice"),
                        discountAmount = o.optDouble("discountAmount"),
                        lineTotalMrp = o.optDouble("lineTotalMrp"),
                        lineTotalSelling = o.optDouble("lineTotalSelling"),
                        lineTotalDiscount = o.optDouble("lineTotalDiscount")
                    )
                )
            }
            val tsSec = obj.optLong("createdAtMillis", entity.createdAtMillis) / 1000L
            OrderRecord(
                id = obj.optString("id", entity.id),
                orderNumber = obj.optString("orderNumber", entity.orderNumber),
                customerName = obj.optString("customerName"),
                mobileNumber = obj.optString("mobileNumber", entity.mobileNumber),
                fullAddress = obj.optString("fullAddress"),
                locality = obj.optString("locality"),
                landmark = obj.optString("landmark"),
                distanceKm = obj.optDouble("distanceKm"),
                items = items,
                totalMrp = obj.optDouble("totalMrp"),
                totalDiscount = obj.optDouble("totalDiscount"),
                couponCode = obj.optString("couponCode").takeIf { it.isNotBlank() },
                couponDiscount = obj.optDouble("couponDiscount"),
                deliveryCharge = obj.optDouble("deliveryCharge"),
                grandTotal = obj.optDouble("grandTotal"),
                paymentMethod = obj.optString("paymentMethod", "COD"),
                status = obj.optString("status", entity.status),
                customerOrderIndex = obj.optInt("customerOrderIndex", 1),
                createdAt = Timestamp(tsSec, 0)
            )
        } catch (_: Exception) {
            null
        }
    }
}
