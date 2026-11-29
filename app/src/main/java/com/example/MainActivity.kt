package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.CatalogDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.remote.AuthManager
import com.example.domain.AppLanguage
import com.example.domain.AppPortal
import com.example.domain.AppStrings
import com.example.domain.OrderRecord
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.ProductItem
import com.example.ui.MainViewModel
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.components.GroceryProductCard
import com.example.ui.customer.CartAndCheckoutScreen
import com.example.ui.customer.CategoriesAndSearchScreen
import com.example.ui.customer.CustomerHomeScreen
import com.example.ui.customer.OrdersAndTrackingScreen
import com.example.ui.customer.ProductDetailSheet
import com.example.ui.customer.ProfileAndWishlistScreen
import com.example.ui.delivery.DeliveryPartnerDashboardScreen
import com.example.ui.theme.ApnaKiranaTheme
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaEmeraldLight
import com.example.ui.theme.KiranaOrange
import com.example.util.NotificationHelper
import com.example.util.PdfReceiptGenerator
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                MainViewModel(
                    appContext = app,
                    db = db,
                    catalogDb = CatalogDatabase.getInstance(app),
                    prefs = UserPreferencesDataStore(app)
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannels(this)
        setContent {
            ApnaKiranaTheme {
                ApnaKiranaRootApp(viewModel = viewModel)
            }
        }
    }
}

private data class CustomerNavTab(
    val index: Int,
    val labelKey: String,
    val icon: ImageVector,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApnaKiranaRootApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val portal by viewModel.portal.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val selectedLocality by viewModel.selectedLocality.collectAsStateWithLifecycle()
    val guestName by viewModel.guestName.collectAsStateWithLifecycle()
    val guestMobile by viewModel.guestMobile.collectAsStateWithLifecycle()
    val storeConfig by viewModel.storeConfig.collectAsStateWithLifecycle()
    val publishedHomepage by viewModel.publishedHomepage.collectAsStateWithLifecycle()
    val draftHomepage by viewModel.draftHomepage.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val visibleProducts by viewModel.visibleProducts.collectAsStateWithLifecycle()
    val filteredCatalogProducts by viewModel.filteredCatalogProducts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartBreakdown by viewModel.cartBreakdown.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val savedAddresses by viewModel.localAddresses.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val trackedOrder by viewModel.trackedOrder.collectAsStateWithLifecycle()
    val adminOrders by viewModel.adminOrders.collectAsStateWithLifecycle()
    val deliveryPartnerOrders by viewModel.deliveryPartnerOrders.collectAsStateWithLifecycle()
    val deliveryPartners by viewModel.deliveryPartners.collectAsStateWithLifecycle()
    val salesAnalytics by viewModel.salesAnalytics.collectAsStateWithLifecycle()
    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var selectedCustomerTab by remember { mutableIntStateOf(0) }
    var detailProduct by remember { mutableStateOf<ProductItem?>(null) }
    var showLocalityPicker by remember { mutableStateOf(false) }
    var showWishlistSheet by remember { mutableStateOf(false) }
    var confirmedOrderReceipt by remember { mutableStateOf<OrderRecord?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Graceful no-op if denied */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        AuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val wishlistProducts = remember(visibleProducts, wishlistIds) {
        visibleProducts.filter { wishlistIds.contains(it.id) }
    }
    val cartCount = remember(cartItems) { cartItems.sumOf { it.quantity } }

    val tabs = remember {
        listOf(
            CustomerNavTab(0, "nav_home", Icons.Filled.Home, "nav_home"),
            CustomerNavTab(1, "nav_categories", Icons.Filled.GridView, "nav_categories"),
            CustomerNavTab(2, "nav_orders", Icons.Filled.ReceiptLong, "nav_orders"),
            CustomerNavTab(3, "nav_cart", Icons.Filled.ShoppingCart, "nav_cart"),
            CustomerNavTab(4, "nav_profile", Icons.Filled.Person, "nav_profile")
        )
    }

    // System back button handling for secondary portals & tabs
    BackHandler(enabled = portal != AppPortal.CUSTOMER || selectedCustomerTab != 0) {
        if (portal != AppPortal.CUSTOMER) {
            viewModel.switchPortal(AppPortal.CUSTOMER)
        } else {
            selectedCustomerTab = 0
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (portal) {
            AppPortal.ADMIN -> {
                key(currentUser?.uid ?: "guest") {
                    AdminDashboardScreen(
                        currentUser = currentUser,
                        isAdminAuthorized = viewModel.isBootstrappedOrRegisteredAdmin(),
                        storeConfig = storeConfig,
                        analytics = salesAnalytics,
                        orders = adminOrders,
                        products = allProducts,
                        categories = categories,
                        deliveryPartners = deliveryPartners,
                        draftHomepage = draftHomepage,
                        isBusy = isBusy,
                        onExitAdmin = { viewModel.switchPortal(AppPortal.CUSTOMER) },
                        onShowMessage = viewModel::showMessage,
                        onSaveStoreConfig = viewModel::saveStoreConfig,
                        onUpdateOrderStatus = viewModel::updateOrderStatus,
                        onAssignDeliveryPartner = viewModel::assignDeliveryPartner,
                        onSaveProduct = viewModel::saveProduct,
                        onDeleteProduct = viewModel::deleteProduct,
                        onSaveCategory = viewModel::saveCategory,
                        onUpdateDraftHomepage = viewModel::updateDraftHomepage,
                        onMoveHomepageSection = viewModel::moveHomepageSection,
                        onSaveDraftHomepage = viewModel::saveHomepageDraft,
                        onPublishHomepage = viewModel::publishHomepage,
                        onSyncCatalogToCloud = viewModel::syncCatalogToCloud
                    )
                }
            }

            AppPortal.DELIVERY -> {
                key(currentUser?.uid ?: "guest") {
                    DeliveryPartnerDashboardScreen(
                        currentUser = currentUser,
                        assignedOrders = deliveryPartnerOrders,
                        isBusy = isBusy,
                        onExitDelivery = { viewModel.switchPortal(AppPortal.CUSTOMER) },
                        onShowMessage = viewModel::showMessage,
                        onRegisterPartner = viewModel::registerAsDeliveryPartner,
                        onUpdateDeliveryStatus = viewModel::updateOrderStatus
                    )
                }
            }

            AppPortal.CUSTOMER -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(Modifier.height(12.dp))
                                tabs.forEach { tab ->
                                    NavigationRailItem(
                                        selected = selectedCustomerTab == tab.index,
                                        onClick = { selectedCustomerTab = tab.index },
                                        icon = {
                                            if (tab.index == 3 && cartCount > 0) {
                                                BadgedBox(badge = { Badge { Text("$cartCount") } }) {
                                                    Icon(tab.icon, contentDescription = AppStrings.get(lang, tab.labelKey))
                                                }
                                            } else {
                                                Icon(tab.icon, contentDescription = AppStrings.get(lang, tab.labelKey))
                                            }
                                        },
                                        label = { Text(AppStrings.get(lang, tab.labelKey)) },
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }

                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        tonalElevation = 4.dp
                                    ) {
                                        tabs.forEach { tab ->
                                            NavigationBarItem(
                                                selected = selectedCustomerTab == tab.index,
                                                onClick = { selectedCustomerTab = tab.index },
                                                icon = {
                                                    if (tab.index == 3 && cartCount > 0) {
                                                        BadgedBox(
                                                            badge = {
                                                                Badge(containerColor = KiranaOrange) {
                                                                    Text("$cartCount", color = Color.White)
                                                                }
                                                            }
                                                        ) {
                                                            Icon(tab.icon, contentDescription = AppStrings.get(lang, tab.labelKey))
                                                        }
                                                    } else {
                                                        Icon(tab.icon, contentDescription = AppStrings.get(lang, tab.labelKey))
                                                    }
                                                },
                                                label = {
                                                    Text(
                                                        text = AppStrings.get(lang, tab.labelKey),
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = KiranaEmeraldDark,
                                                    selectedTextColor = KiranaEmeraldDark,
                                                    indicatorColor = KiranaEmeraldLight
                                                ),
                                                modifier = Modifier.testTag(tab.tag)
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            when (selectedCustomerTab) {
                                0 -> CustomerHomeScreen(
                                    lang = lang,
                                    selectedLocality = selectedLocality,
                                    homepageConfig = publishedHomepage,
                                    categories = categories,
                                    products = visibleProducts,
                                    cartItems = cartItems,
                                    wishlistIds = wishlistIds,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onOpenWishlist = { showWishlistSheet = true },
                                    onOpenSearch = { selectedCustomerTab = 1 },
                                    onOpenLocalityPicker = { showLocalityPicker = true },
                                    onCategoryClick = { catId ->
                                        viewModel.setCategoryFilter(catId)
                                        selectedCustomerTab = 1
                                    },
                                    onBannerAction = { banner ->
                                        when (banner.targetType.uppercase()) {
                                            "CATEGORY" -> {
                                                viewModel.setCategoryFilter(banner.targetValue.takeIf { it.isNotBlank() })
                                                selectedCustomerTab = 1
                                            }
                                            "SEARCH" -> {
                                                viewModel.setSearchQuery(banner.targetValue)
                                                selectedCustomerTab = 1
                                            }
                                            else -> {
                                                viewModel.setCategoryFilter(null)
                                                selectedCustomerTab = 1
                                            }
                                        }
                                    },
                                    onProductClick = { detailProduct = it },
                                    onToggleWishlist = viewModel::toggleWishlist,
                                    onAddToCart = { p ->
                                        viewModel.addToCart(p, p.weightLabel, p.mrp, p.sellingPrice, p.stock)
                                    },
                                    onDecrementCart = { p ->
                                        viewModel.decrementCartItem(p.id, p.weightLabel)
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )

                                1 -> CategoriesAndSearchScreen(
                                    lang = lang,
                                    searchQuery = searchQuery,
                                    selectedCategoryId = selectedCategoryFilter,
                                    sortOption = sortOption,
                                    categories = categories,
                                    filteredProducts = filteredCatalogProducts,
                                    cartItems = cartItems,
                                    wishlistIds = wishlistIds,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onCategorySelected = viewModel::setCategoryFilter,
                                    onSortOptionSelected = viewModel::setSortOption,
                                    onProductClick = { detailProduct = it },
                                    onToggleWishlist = viewModel::toggleWishlist,
                                    onAddToCart = { p ->
                                        viewModel.addToCart(p, p.weightLabel, p.mrp, p.sellingPrice, p.stock)
                                    },
                                    onDecrementCart = { p ->
                                        viewModel.decrementCartItem(p.id, p.weightLabel)
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )

                                2 -> OrdersAndTrackingScreen(
                                    lang = lang,
                                    orders = customerOrders,
                                    trackedOrder = trackedOrder,
                                    storeConfig = storeConfig,
                                    isBusy = isBusy,
                                    onTrackLookup = viewModel::trackOrder,
                                    onReorder = { order ->
                                        viewModel.reorder(order)
                                        selectedCustomerTab = 3
                                    },
                                    onCancelOrder = viewModel::cancelOrderByCustomer,
                                    modifier = Modifier.padding(innerPadding)
                                )

                                3 -> CartAndCheckoutScreen(
                                    lang = lang,
                                    cartItems = cartItems,
                                    breakdown = cartBreakdown,
                                    storeConfig = storeConfig,
                                    savedAddresses = savedAddresses,
                                    initialName = guestName,
                                    initialMobile = guestMobile,
                                    initialLocality = selectedLocality,
                                    availableCoupons = publishedHomepage.coupons,
                                    appliedCoupon = appliedCoupon,
                                    isBusy = isBusy,
                                    onAddQty = { ci ->
                                        viewModel.addToCart(ci.product, ci.variantLabel, ci.mrp, ci.sellingPrice, ci.product.stock)
                                    },
                                    onDecrementQty = { ci ->
                                        viewModel.decrementCartItem(ci.product.id, ci.variantLabel)
                                    },
                                    onApplyCoupon = viewModel::applyCoupon,
                                    onMobileChanged = viewModel::refreshMobileOrderCount,
                                    onPlaceOrder = { name, mobile, address, locality, landmark, lat, lng, saveAddr, notes, onConfirmed ->
                                        viewModel.placeCodOrder(
                                            fullName = name,
                                            mobile = mobile,
                                            fullAddress = address,
                                            locality = locality,
                                            landmark = landmark,
                                            latitude = lat,
                                            longitude = lng,
                                            saveAddress = saveAddr,
                                            notes = notes,
                                            onOrderConfirmed = { confirmed ->
                                                onConfirmed(confirmed)
                                                confirmedOrderReceipt = confirmed
                                            }
                                        )
                                    },
                                    onBrowseGroceries = { selectedCustomerTab = 0 },
                                    onTrackConfirmedOrder = {
                                        confirmedOrderReceipt = null
                                        selectedCustomerTab = 2
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )

                                4 -> ProfileAndWishlistScreen(
                                    lang = lang,
                                    currentUser = currentUser,
                                    storeConfig = storeConfig,
                                    wishlistProducts = wishlistProducts,
                                    cartItems = cartItems,
                                    savedAddresses = savedAddresses,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onProductClick = { detailProduct = it },
                                    onToggleWishlist = viewModel::toggleWishlist,
                                    onAddToCart = { p ->
                                        viewModel.addToCart(p, p.weightLabel, p.mrp, p.sellingPrice, p.stock)
                                    },
                                    onDecrementCart = { p ->
                                        viewModel.decrementCartItem(p.id, p.weightLabel)
                                    },
                                    onSwitchPortal = viewModel::switchPortal,
                                    onShowMessage = viewModel::showMessage,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Snackbar host visible in Admin & Delivery portals as well
        if (portal != AppPortal.CUSTOMER) {
            Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 84.dp)) {
                SnackbarHost(snackbarHostState)
            }
        }
    }

    // Product Detail & Variants Bottom Sheet
    val activeDetail = detailProduct
    if (activeDetail != null) {
        ProductDetailSheet(
            product = activeDetail,
            lang = lang,
            cartItems = cartItems,
            isWishlisted = wishlistIds.contains(activeDetail.id),
            onDismiss = { detailProduct = null },
            onToggleWishlist = { viewModel.toggleWishlist(activeDetail.id) },
            onAddVariantToCart = { variant ->
                viewModel.addToCart(activeDetail, variant.label, variant.mrp, variant.sellingPrice, variant.stock)
            },
            onDecrementVariant = { variant ->
                viewModel.decrementCartItem(activeDetail.id, variant.label)
            }
        )
    }

    // Header Wishlist Bottom Sheet (accessible from upper homepage section)
    if (showWishlistSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWishlistSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = KiranaOrange)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${AppStrings.get(lang, "wishlist")} (${wishlistProducts.size})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { showWishlistSheet = false }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (wishlistProducts.isEmpty()) {
                    Text(
                        text = if (lang == AppLanguage.HI) "आपकी विशलिस्ट खाली है।" else "Your wishlist is empty. Tap the heart on any item to save it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    val cartQtyById = cartItems.groupBy { it.product.id }.mapValues { e -> e.value.sumOf { it.quantity } }
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(380.dp)
                    ) {
                        items(wishlistProducts.chunked(2)) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { prod ->
                                    GroceryProductCard(
                                        product = prod,
                                        lang = lang,
                                        cartQuantity = cartQtyById[prod.id] ?: 0,
                                        isWishlisted = true,
                                        onCardClick = {
                                            showWishlistSheet = false
                                            detailProduct = prod
                                        },
                                        onToggleWishlist = { viewModel.toggleWishlist(prod.id) },
                                        onAddClick = { viewModel.addToCart(prod, prod.weightLabel, prod.mrp, prod.sellingPrice, prod.stock) },
                                        onDecrementClick = { viewModel.decrementCartItem(prod.id, prod.weightLabel) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // Udaipura Locality Picker Dialog
    if (showLocalityPicker) {
        AlertDialog(
            onDismissRequest = { showLocalityPicker = false },
            title = {
                Text(
                    text = if (lang == AppLanguage.HI) "डिलीवरी क्षेत्र चुनें (उदयपुरा)" else "Select Delivery Area (Udaipura)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PricingAndDeliveryEngine.udaipuraLocalities) { loc ->
                        val (inArea, dist) = PricingAndDeliveryEngine.isWithinServiceArea(loc.lat, loc.lng, storeConfig)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (inArea) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selectedLocality == loc.nameEn) KiranaEmerald else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (inArea) {
                                        viewModel.setSelectedLocality(loc.nameEn)
                                        showLocalityPicker = false
                                    } else {
                                        viewModel.showMessage(AppStrings.get(lang, "out_of_area"))
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = if (inArea) KiranaEmerald else MaterialTheme.colorScheme.error
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == AppLanguage.HI) loc.nameHi else loc.nameEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (inArea) "${dist} km • Same-Day Delivery" else "Outside ${storeConfig.serviceRadiusKm.toInt()} km limit",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (inArea) KiranaEmeraldDark else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLocalityPicker = false }) { Text("Close") }
            }
        )
    }

    // Order Confirmed Dialog with Order ID + Download / Print PDF Receipt
    val confirmed = confirmedOrderReceipt
    if (confirmed != null) {
        AlertDialog(
            onDismissRequest = { confirmedOrderReceipt = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = KiranaEmerald, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (lang == AppLanguage.HI) "ऑर्डर कन्फर्म हो गया!" else "Order Confirmed!",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = KiranaEmeraldLight,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Order ID", style = MaterialTheme.typography.labelSmall, color = KiranaEmeraldDark)
                            Text(
                                text = confirmed.orderNumber,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = KiranaEmeraldDark,
                                modifier = Modifier.testTag("confirmed_order_number")
                            )
                        }
                    }
                    Text(
                        text = "Pay ${PricingAndDeliveryEngine.formatRupees(confirmed.grandTotal)} via Cash on Delivery (COD).",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Total MRP: ${PricingAndDeliveryEngine.formatRupees(confirmed.totalMrp)} | Savings: -${PricingAndDeliveryEngine.formatRupees(confirmed.totalDiscount + confirmed.couponDiscount)} | Delivery: ${if (confirmed.deliveryCharge == 0.0) "FREE" else PricingAndDeliveryEngine.formatRupees(confirmed.deliveryCharge)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { PdfReceiptGenerator.shareReceiptPdf(context, confirmed) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { PdfReceiptGenerator.printReceiptPdf(context, confirmed) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Print", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmedOrderReceipt = null
                        selectedCustomerTab = 2
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
                ) {
                    Text(AppStrings.get(lang, "track_order"), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmedOrderReceipt = null }) {
                    Text("Done")
                }
            }
        )
    }
}
