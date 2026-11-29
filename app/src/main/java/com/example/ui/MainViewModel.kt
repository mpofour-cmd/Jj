package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CartEntity
import com.example.data.local.CatalogDatabase
import com.example.data.local.CatalogSeeder
import com.example.data.local.LocalAddressEntity
import com.example.data.local.ProductDao
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.WishlistEntity
import com.example.data.remote.AuthManager
import com.example.data.remote.StoreRepository
import com.example.domain.AppLanguage
import com.example.domain.AppNotification
import com.example.domain.AppPortal
import com.example.domain.BannerConfig
import com.example.domain.CartItem
import com.example.domain.CategoryItem
import com.example.domain.CouponConfig
import com.example.domain.DeliveryChargeBreakdown
import com.example.domain.DeliveryPartner
import com.example.domain.HomepageConfig
import com.example.domain.HomepageSectionConfig
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.ProductItem
import com.example.domain.ProductSortOption
import com.example.domain.SalesAnalyticsSummary
import com.example.domain.SavedAddress
import com.example.domain.StoreConfig
import com.example.util.NotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val appContext: Context,
    private val db: FirebaseFirestore,
    private val catalogDb: CatalogDatabase,
    private val prefs: UserPreferencesDataStore
) : ViewModel() {

    private val productDao: ProductDao = catalogDb.productDao()
    private val repository = StoreRepository(db, productDao)

    private val _portal = MutableStateFlow(AppPortal.CUSTOMER)
    val portal: StateFlow<AppPortal> = _portal.asStateFlow()

    val currentUser: StateFlow<FirebaseUser?> = AuthManager.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), Firebase.auth.currentUser)

    val language: StateFlow<AppLanguage> = prefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.EN)

    val guestMobile: StateFlow<String> = prefs.guestMobileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    val guestName: StateFlow<String> = prefs.guestNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    val selectedLocality: StateFlow<String> = prefs.selectedLocalityFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "Udaipura Main Market (464770)")

    val storeConfig: StateFlow<StoreConfig> = repository.observeStoreConfig()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StoreConfig())

    val publishedHomepage: StateFlow<HomepageConfig> = repository.observePublishedHomepage()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CatalogSeeder.defaultHomepageConfig())

    private val _draftHomepage = MutableStateFlow(CatalogSeeder.defaultHomepageConfig().copy(id = "draft"))
    val draftHomepage: StateFlow<HomepageConfig> = _draftHomepage.asStateFlow()

    val categories: StateFlow<List<CategoryItem>> = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CatalogSeeder.defaultCategories)

    private val localProducts: StateFlow<List<ProductItem>> = productDao.observeAllProducts()
        .map { list -> list.map { CatalogSeeder.entityToDomain(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val cloudProducts: StateFlow<List<ProductItem>> = repository.observeCloudProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allProducts: StateFlow<List<ProductItem>> = combine(localProducts, cloudProducts) { local, cloud ->
        if (cloud.isEmpty()) {
            local
        } else {
            val cloudMap = cloud.associateBy { it.id }
            val merged = local.map { cloudMap[it.id] ?: it }.toMutableList()
            val localIds = local.mapTo(HashSet()) { it.id }
            cloud.filter { it.id !in localIds }.forEach { merged.add(0, it) }
            merged
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val visibleProducts: StateFlow<List<ProductItem>> = allProducts
        .map { list -> list.filter { !it.hidden } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val wishlistIds: StateFlow<Set<String>> = productDao.observeWishlist()
        .map { list -> list.mapTo(HashSet()) { it.productId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    private val cartEntities: StateFlow<List<CartEntity>> = productDao.observeCart()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cartItems: StateFlow<List<CartItem>> = combine(cartEntities, allProducts) { entities, products ->
        val prodMap = products.associateBy { it.id }
        entities.mapNotNull { entity ->
            val p = prodMap[entity.productId] ?: return@mapNotNull null
            CartItem(
                product = p,
                variantLabel = entity.variantLabel,
                mrp = entity.mrp,
                sellingPrice = entity.sellingPrice,
                quantity = entity.quantity
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val localAddresses: StateFlow<List<LocalAddressEntity>> = productDao.observeAddresses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cloudAddresses: StateFlow<List<SavedAddress>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeSavedAddresses(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val localOrders: StateFlow<List<OrderRecord>> = productDao.observeLocalOrders()
        .map { list -> list.mapNotNull { repository.parseLocalOrderEntity(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customerOrders: StateFlow<List<OrderRecord>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeCustomerCloudOrders(user.uid)
        }
        .combine(localOrders) { cloud, local ->
            val map = LinkedHashMap<String, OrderRecord>()
            cloud.forEach { map[it.orderNumber] = it }
            local.forEach { if (!map.containsKey(it.orderNumber)) map[it.orderNumber] = it }
            map.values.sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminOrders: StateFlow<List<OrderRecord>> = combine(portal, currentUser) { p, u -> p to u }
        .flatMapLatest { (p, u) ->
            if (p == AppPortal.ADMIN && isAuthorizedAdminUser(u)) repository.observeAdminOrders() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val deliveryPartnerOrders: StateFlow<List<OrderRecord>> = combine(portal, currentUser) { p, u -> p to u }
        .flatMapLatest { (p, u) ->
            if (p == AppPortal.DELIVERY && u != null) repository.observeDeliveryPartnerOrders(u.uid) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val deliveryPartners: StateFlow<List<DeliveryPartner>> = combine(portal, currentUser) { p, u -> p to u }
        .flatMapLatest { (p, u) ->
            if (p == AppPortal.ADMIN && isAuthorizedAdminUser(u)) repository.observeDeliveryPartners() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cloudNotifications: StateFlow<List<AppNotification>> = combine(portal, currentUser) { p, u -> p to u }
        .flatMapLatest { (p, u) ->
            when {
                u == null -> flowOf(emptyList())
                p == AppPortal.ADMIN && !isAuthorizedAdminUser(u) -> flowOf(emptyList())
                else -> repository.observeNotifications(p.name, u.uid)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Search & filter state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(ProductSortOption.POPULARITY)
    val sortOption: StateFlow<ProductSortOption> = _sortOption.asStateFlow()

    val filteredCatalogProducts: StateFlow<List<ProductItem>> = combine(
        visibleProducts,
        searchQuery,
        selectedCategoryFilter,
        sortOption
    ) { products, query, catId, sort ->
        val q = query.trim().lowercase()
        val filtered = products.filter { p ->
            val catMatch = catId.isNullOrBlank() || p.categoryId == catId
            val qMatch = q.isBlank() ||
                p.nameEn.lowercase().contains(q) ||
                p.nameHi.lowercase().contains(q) ||
                p.categoryName.lowercase().contains(q)
            catMatch && qMatch
        }
        when (sort) {
            ProductSortOption.POPULARITY -> filtered.sortedByDescending { it.salesCount }
            ProductSortOption.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.sellingPrice }
            ProductSortOption.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending { it.sellingPrice }
            ProductSortOption.DISCOUNT_HIGH_TO_LOW -> filtered.sortedByDescending {
                PricingAndDeliveryEngine.calculateDiscountPercent(it.mrp, it.sellingPrice)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Prior orders count for live delivery fee calculation
    private val _priorOrdersCount = MutableStateFlow(0)
    val priorOrdersCount: StateFlow<Int> = _priorOrdersCount.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<CouponConfig?>(null)
    val appliedCoupon: StateFlow<CouponConfig?> = _appliedCoupon.asStateFlow()

    val cartBreakdown: StateFlow<DeliveryChargeBreakdown> = combine(
        cartItems,
        priorOrdersCount,
        storeConfig,
        appliedCoupon
    ) { items, prior, config, coupon ->
        val sellingSum = items.sumOf { it.lineTotalSelling }
        PricingAndDeliveryEngine.calculateDeliveryBreakdown(sellingSum, prior, config, coupon)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        PricingAndDeliveryEngine.calculateDeliveryBreakdown(0.0, 0, StoreConfig())
    )

    // Admin analytics computed from live adminOrders
    val salesAnalytics: StateFlow<SalesAnalyticsSummary> = adminOrders.map { orders ->
        val nowSec = System.currentTimeMillis() / 1000L
        val dayAgo = nowSec - 86_400L
        val weekAgo = nowSec - 7 * 86_400L
        val monthAgo = nowSec - 30 * 86_400L

        val nonCancelled = orders.filter { it.status != OrderStatus.CANCELLED.code }
        val totalSales = nonCancelled.sumOf { it.grandTotal }
        val dailySales = nonCancelled.filter { (it.createdAt?.seconds ?: nowSec) >= dayAgo }.sumOf { it.grandTotal }
        val weeklySales = nonCancelled.filter { (it.createdAt?.seconds ?: nowSec) >= weekAgo }.sumOf { it.grandTotal }
        val monthlySales = nonCancelled.filter { (it.createdAt?.seconds ?: nowSec) >= monthAgo }.sumOf { it.grandTotal }

        val productSalesMap = mutableMapOf<String, Double>()
        nonCancelled.forEach { order ->
            order.items.forEach { item ->
                productSalesMap[item.productName] = (productSalesMap[item.productName] ?: 0.0) + item.lineTotalSelling
            }
        }
        val topProducts = productSalesMap.entries.sortedByDescending { it.value }.take(6).map { it.key to it.value }

        SalesAnalyticsSummary(
            totalSales = totalSales,
            dailySales = dailySales,
            weeklySales = weeklySales,
            monthlySales = monthlySales,
            totalOrders = orders.size,
            pendingOrders = orders.count {
                it.status in listOf(
                    OrderStatus.ORDER_PLACED.code,
                    OrderStatus.PENDING_CONFIRMATION.code,
                    OrderStatus.ACCEPTED.code,
                    OrderStatus.PACKED.code,
                    OrderStatus.OUT_FOR_DELIVERY.code
                )
            },
            deliveredOrders = orders.count { it.status == OrderStatus.DELIVERED.code },
            cancelledOrders = orders.count { it.status == OrderStatus.CANCELLED.code },
            totalDiscounts = nonCancelled.sumOf { it.totalDiscount + it.couponDiscount },
            deliveryChargesCollected = nonCancelled.sumOf { it.deliveryCharge },
            topProducts = topProducts
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SalesAnalyticsSummary())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _trackedOrder = MutableStateFlow<OrderRecord?>(null)
    val trackedOrder: StateFlow<OrderRecord?> = _trackedOrder.asStateFlow()

    init {
        seedLocalCatalogIfNeeded()
        viewModelScope.launch {
            guestMobile.collect { m ->
                if (PricingAndDeliveryEngine.isValidIndianMobile(m)) {
                    _priorOrdersCount.value = repository.getPriorOrdersCountForMobile(m)
                }
            }
        }
        viewModelScope.launch {
            combine(portal, currentUser) { p, u -> p to u }
                .flatMapLatest { (p, u) ->
                    if (p == AppPortal.ADMIN && isAuthorizedAdminUser(u)) {
                        repository.observeDraftHomepage()
                    } else {
                        flowOf(publishedHomepage.value.copy(id = "draft"))
                    }
                }
                .collect { draft ->
                    _draftHomepage.value = draft
                }
        }
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) {
                    repository.ensureBootstrappedAdminDoc()
                }
            }
        }
    }

    private fun isAuthorizedAdminUser(user: FirebaseUser?): Boolean {
        val email = user?.email ?: return false
        return email.equals("mpofour@gmail.com", ignoreCase = true)
    }

    private fun seedLocalCatalogIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            if (productDao.getProductCount() == 0) {
                val items = CatalogSeeder.generate2160Products()
                productDao.insertAll(items)
            }
        }
    }

    fun switchPortal(newPortal: AppPortal) {
        _portal.value = newPortal
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
            prefs.setLanguage(next)
        }
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setCategoryFilter(categoryId: String?) {
        _selectedCategoryFilter.value = categoryId
    }

    fun setSortOption(option: ProductSortOption) {
        _sortOption.value = option
    }

    fun setSelectedLocality(locality: String) {
        viewModelScope.launch { prefs.setSelectedLocality(locality) }
    }

    fun refreshMobileOrderCount(mobile: String) {
        if (!PricingAndDeliveryEngine.isValidIndianMobile(mobile)) return
        viewModelScope.launch {
            _priorOrdersCount.value = repository.getPriorOrdersCountForMobile(mobile)
        }
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    // --- Cart & Wishlist ---
    fun addToCart(product: ProductItem, variantLabel: String, mrp: Double, sellingPrice: Double, maxStock: Int) {
        if (maxStock <= 0) {
            _statusMessage.value = "${product.nameEn} is currently out of stock."
            return
        }
        viewModelScope.launch {
            val existing = cartEntities.value.firstOrNull { it.productId == product.id && it.variantLabel == variantLabel }
            val nextQty = (existing?.quantity ?: 0) + 1
            if (nextQty > maxStock) {
                _statusMessage.value = "Only $maxStock units available in stock."
                return@launch
            }
            productDao.upsertCartItem(
                CartEntity(
                    productId = product.id,
                    variantLabel = variantLabel,
                    mrp = mrp,
                    sellingPrice = sellingPrice,
                    quantity = nextQty
                )
            )
        }
    }

    fun decrementCartItem(productId: String, variantLabel: String) {
        viewModelScope.launch {
            val existing = cartEntities.value.firstOrNull { it.productId == productId && it.variantLabel == variantLabel } ?: return@launch
            if (existing.quantity <= 1) {
                productDao.removeCartItem(productId, variantLabel)
            } else {
                productDao.upsertCartItem(existing.copy(quantity = existing.quantity - 1))
            }
        }
    }

    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            if (wishlistIds.value.contains(productId)) {
                productDao.removeFromWishlist(productId)
            } else {
                productDao.addToWishlist(WishlistEntity(productId, System.currentTimeMillis()))
            }
        }
    }

    fun applyCoupon(code: String) {
        val clean = code.trim().uppercase()
        if (clean.isBlank()) {
            _appliedCoupon.value = null
            return
        }
        val found = publishedHomepage.value.coupons.firstOrNull { it.active && it.code.equals(clean, ignoreCase = true) }
        if (found == null) {
            _statusMessage.value = "Invalid or inactive coupon code."
        } else {
            val subtotal = cartItems.value.sumOf { it.lineTotalSelling }
            if (subtotal < found.minOrderAmount) {
                _statusMessage.value = "Minimum order ${PricingAndDeliveryEngine.formatRupees(found.minOrderAmount)} required for ${found.code}."
            } else {
                _appliedCoupon.value = found
                _statusMessage.value = "Coupon ${found.code} applied!"
            }
        }
    }

    fun reorder(order: OrderRecord) {
        viewModelScope.launch {
            val prodMap = allProducts.value.associateBy { it.id }
            var added = 0
            order.items.forEach { item ->
                val prod = prodMap[item.productId]
                if (prod != null && prod.stock > 0 && !prod.hidden) {
                    val qty = item.quantity.coerceAtMost(prod.stock)
                    productDao.upsertCartItem(
                        CartEntity(
                            productId = prod.id,
                            variantLabel = item.variantLabel.ifBlank { prod.weightLabel },
                            mrp = prod.mrp,
                            sellingPrice = prod.sellingPrice,
                            quantity = qty
                        )
                    )
                    added++
                }
            }
            _statusMessage.value = if (added > 0) "$added items added to your cart!" else "Items are currently unavailable."
        }
    }

    // --- Checkout & Order Tracking ---
    fun placeCodOrder(
        fullName: String,
        mobile: String,
        fullAddress: String,
        locality: String,
        landmark: String,
        latitude: Double,
        longitude: Double,
        saveAddress: Boolean,
        notes: String?,
        onOrderConfirmed: (OrderRecord) -> Unit
    ) {
        val items = cartItems.value
        if (items.isEmpty()) {
            _statusMessage.value = "Your cart is empty."
            return
        }
        val (withinArea, _) = PricingAndDeliveryEngine.isWithinServiceArea(latitude, longitude, storeConfig.value)
        if (!withinArea) {
            _statusMessage.value = if (language.value == AppLanguage.HI) {
                PricingAndDeliveryEngine.OUT_OF_AREA_MESSAGE_HI
            } else {
                PricingAndDeliveryEngine.OUT_OF_AREA_MESSAGE_EN
            }
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            prefs.saveGuestContact(fullName.trim(), mobile.trim())
            if (saveAddress) {
                val addrId = "addr_${System.currentTimeMillis()}"
                productDao.upsertAddress(
                    LocalAddressEntity(
                        id = addrId,
                        label = "Saved",
                        fullName = fullName.trim(),
                        mobileNumber = mobile.trim(),
                        fullAddress = fullAddress.trim(),
                        locality = locality.trim(),
                        landmark = landmark.trim(),
                        latitude = latitude,
                        longitude = longitude
                    )
                )
                if (currentUser.value != null) {
                    repository.saveCloudAddress(
                        SavedAddress(
                            id = addrId,
                            userId = currentUser.value?.uid ?: "",
                            label = "Saved",
                            fullName = fullName.trim(),
                            mobileNumber = mobile.trim(),
                            fullAddress = fullAddress.trim(),
                            locality = locality.trim(),
                            landmark = landmark.trim(),
                            latitude = latitude,
                            longitude = longitude
                        )
                    )
                }
            }

            val result = repository.placeCodOrder(
                customerName = fullName,
                mobileNumber = mobile,
                fullAddress = fullAddress,
                locality = locality,
                landmark = landmark,
                latitude = latitude,
                longitude = longitude,
                cartItems = items,
                storeConfig = storeConfig.value,
                coupon = _appliedCoupon.value,
                notes = notes
            )
            _isBusy.value = false
            result.onSuccess { order ->
                _appliedCoupon.value = null
                _priorOrdersCount.value = order.customerOrderIndex
                NotificationHelper.sendLocalNotification(
                    appContext,
                    "CUSTOMER",
                    "Order Placed: ${order.orderNumber}",
                    "Thank you ${order.customerName}! Same-day COD delivery (${PricingAndDeliveryEngine.formatRupees(order.grandTotal)}) confirmed."
                )
                onOrderConfirmed(order)
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Failed to place order."
            }
        }
    }

    fun trackOrder(orderNumber: String, mobileNumber: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.trackOrderByNumberAndMobile(orderNumber, mobileNumber)
            _isBusy.value = false
            res.onSuccess { order ->
                _trackedOrder.value = order
            }.onFailure { err ->
                // Check local guest order cache as fallback
                val localMatch = localOrders.value.firstOrNull {
                    it.orderNumber.equals(orderNumber.trim(), ignoreCase = true) &&
                        it.mobileNumber == mobileNumber.trim()
                }
                if (localMatch != null) {
                    _trackedOrder.value = localMatch
                } else {
                    _statusMessage.value = err.message ?: "Order not found."
                }
            }
        }
    }

    // --- Admin Actions ---
    fun isBootstrappedOrRegisteredAdmin(): Boolean {
        val email = currentUser.value?.email ?: return false
        return email.equals("mpofour@gmail.com", ignoreCase = true)
    }

    fun saveProduct(product: ProductItem, isNew: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveProduct(product, isNew)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Product saved to G MART database."
                if (product.stock <= storeConfig.value.lowStockThreshold) {
                    NotificationHelper.sendLocalNotification(
                        appContext,
                        "ADMIN",
                        "Low Stock Alert: ${product.nameEn}",
                        "Only ${product.stock} units remaining."
                    )
                }
            }.onFailure { _statusMessage.value = it.message ?: "Failed to save product." }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteProduct(productId)
            _isBusy.value = false
            res.onSuccess { _statusMessage.value = "Product deleted." }
                .onFailure { _statusMessage.value = it.message ?: "Delete failed." }
        }
    }

    fun cancelOrderByCustomer(order: OrderRecord) {
        val status = OrderStatus.fromCode(order.status)
        if (!storeConfig.value.allowCancelBeforePacked) {
            _statusMessage.value = "Order cancellation is currently disabled by store."
            return
        }
        if (status !in listOf(OrderStatus.ORDER_PLACED, OrderStatus.PENDING_CONFIRMATION, OrderStatus.ACCEPTED)) {
            _statusMessage.value = "Orders can only be cancelled before packing."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.cancelOrderByCustomer(order)
            _isBusy.value = false
            res.onSuccess {
                if (_trackedOrder.value?.orderNumber == order.orderNumber) {
                    _trackedOrder.value = order.copy(status = OrderStatus.CANCELLED.code)
                }
                _statusMessage.value = "Order ${order.orderNumber} cancelled."
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not cancel order."
            }
        }
    }

    fun saveCategory(category: CategoryItem) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveCategory(category)
            _isBusy.value = false
            res.onSuccess { _statusMessage.value = "Category saved." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to save category." }
        }
    }

    fun updateOrderStatus(order: OrderRecord, newStatus: OrderStatus) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateOrderStatus(order, newStatus)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Order ${order.orderNumber} updated to ${newStatus.labelEn}."
                NotificationHelper.sendLocalNotification(
                    appContext,
                    "CUSTOMER",
                    "Order ${order.orderNumber}: ${newStatus.labelEn}",
                    "Your APNA KIRANA order status is now ${newStatus.labelEn}."
                )
            }.onFailure { _statusMessage.value = it.message ?: "Status update failed." }
        }
    }

    fun assignDeliveryPartner(order: OrderRecord, partner: DeliveryPartner) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.assignDeliveryPartner(order, partner)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Assigned to ${partner.name}"
                NotificationHelper.sendLocalNotification(
                    appContext,
                    "DELIVERY",
                    "Order Assigned: ${order.orderNumber}",
                    "Deliver to ${order.customerName}, ${order.locality}"
                )
            }.onFailure { _statusMessage.value = it.message ?: "Assignment failed." }
        }
    }

    fun saveStoreConfig(config: StoreConfig) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveStoreConfig(config)
            _isBusy.value = false
            res.onSuccess { _statusMessage.value = "Delivery policy & store settings updated." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to update settings." }
        }
    }

    fun updateDraftHomepage(updated: HomepageConfig) {
        _draftHomepage.value = updated
    }

    fun saveHomepageDraft() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveHomepageConfig("draft", _draftHomepage.value)
            _isBusy.value = false
            res.onSuccess { _statusMessage.value = "Homepage draft saved!" }
                .onFailure { _statusMessage.value = it.message ?: "Failed to save draft." }
        }
    }

    fun publishHomepage() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveHomepageConfig("draft", _draftHomepage.value)
            val res = repository.saveHomepageConfig("published", _draftHomepage.value)
            _isBusy.value = false
            res.onSuccess { _statusMessage.value = "Homepage published live to customer app!" }
                .onFailure { _statusMessage.value = it.message ?: "Publish failed." }
        }
    }

    fun moveHomepageSection(index: Int, direction: Int) {
        val list = _draftHomepage.value.sections.toMutableList()
        val target = index + direction
        if (index !in list.indices || target !in list.indices) return
        val item = list.removeAt(index)
        list.add(target, item)
        val reindexed = list.mapIndexed { idx, s -> s.copy(displayOrder = idx + 1) }
        _draftHomepage.value = _draftHomepage.value.copy(sections = reindexed)
    }

    fun syncCatalogToCloud() {
        viewModelScope.launch {
            _isBusy.value = true
            val sampleToSync = withContext(Dispatchers.Default) {
                allProducts.value.take(120)
            }
            val res = repository.seedCategoriesAndSampleProductsToCloud(sampleToSync)
            _isBusy.value = false
            res.onSuccess { count ->
                _statusMessage.value = "Synced 12 categories and $count flagship products to Cloud Firestore!"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Sync failed."
            }
        }
    }

    // --- Delivery Partner Actions ---
    fun registerAsDeliveryPartner(name: String, phone: String, vehicleNumber: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.registerAsDeliveryPartner(name, phone, vehicleNumber)
            _isBusy.value = false
            res.onSuccess { _statusMessage.value = "Delivery partner profile active!" }
                .onFailure { _statusMessage.value = it.message ?: "Registration failed." }
        }
    }
}
