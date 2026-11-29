package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.remote.AuthManager
import com.example.domain.CategoryItem
import com.example.domain.DeliveryPartner
import com.example.domain.HomepageConfig
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.ProductItem
import com.example.domain.SalesAnalyticsSummary
import com.example.domain.StoreConfig
import com.example.ui.components.GoogleSignInButton
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaEmeraldLight
import com.example.ui.theme.KiranaOrange
import com.example.util.PdfReceiptGenerator
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    currentUser: FirebaseUser?,
    isAdminAuthorized: Boolean,
    storeConfig: StoreConfig,
    analytics: SalesAnalyticsSummary,
    orders: List<OrderRecord>,
    products: List<ProductItem>,
    categories: List<CategoryItem>,
    deliveryPartners: List<DeliveryPartner>,
    draftHomepage: HomepageConfig,
    isBusy: Boolean,
    onExitAdmin: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSaveStoreConfig: (StoreConfig) -> Unit,
    onUpdateOrderStatus: (OrderRecord, OrderStatus) -> Unit,
    onAssignDeliveryPartner: (OrderRecord, DeliveryPartner) -> Unit,
    onSaveProduct: (ProductItem, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveCategory: (CategoryItem) -> Unit,
    onUpdateDraftHomepage: (HomepageConfig) -> Unit,
    onMoveHomepageSection: (Int, Int) -> Unit,
    onSaveDraftHomepage: () -> Unit,
    onPublishHomepage: () -> Unit,
    onSyncCatalogToCloud: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    if (currentUser == null || !isAdminAuthorized) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("G MART Admin Login") },
                    navigationIcon = {
                        IconButton(onClick = onExitAdmin) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("APNA KIRANA Admin Dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            if (currentUser == null) {
                                "Sign in with your authorized G MART admin Google account (mpofour@gmail.com) to manage products, orders, receipts, and homepage layout."
                            } else {
                                "Signed in as ${currentUser.email}. Admin access requires the authorized store owner Google account (mpofour@gmail.com)."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GoogleSignInButton(
                            label = "Sign in as Admin with Google",
                            onAuthSuccess = { onShowMessage("Admin signed in!") },
                            onAuthError = onShowMessage,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (currentUser != null) {
                            OutlinedButton(onClick = { AuthManager.signOut(credentialManager, scope) }) {
                                Text("Switch Google Account")
                            }
                        }
                    }
                }
            }
        }
        return
    }

    var adminTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("G MART Admin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(currentUser.email ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onExitAdmin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to Customer App")
                    }
                },
                actions = {
                    IconButton(onClick = { AuthManager.signOut(credentialManager, scope) }) {
                        Icon(Icons.Filled.Logout, contentDescription = "Sign Out")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = adminTab == 0,
                    onClick = { adminTab = 0 },
                    icon = { Icon(Icons.Filled.Analytics, contentDescription = "Overview") },
                    label = { Text("Analytics") }
                )
                NavigationBarItem(
                    selected = adminTab == 1,
                    onClick = { adminTab = 1 },
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = "Orders") },
                    label = { Text("Orders (${orders.size})") }
                )
                NavigationBarItem(
                    selected = adminTab == 2,
                    onClick = { adminTab = 2 },
                    icon = { Icon(Icons.Filled.Inventory, contentDescription = "Products") },
                    label = { Text("Products") }
                )
                NavigationBarItem(
                    selected = adminTab == 3,
                    onClick = { adminTab = 3 },
                    icon = { Icon(Icons.Filled.ViewCarousel, contentDescription = "Homepage") },
                    label = { Text("Homepage") }
                )
            }
        }
    ) { innerPadding ->
        when (adminTab) {
            0 -> AdminAnalyticsAndPolicyTab(
                analytics = analytics,
                products = products,
                storeConfig = storeConfig,
                isBusy = isBusy,
                onSaveStoreConfig = onSaveStoreConfig,
                onSyncCatalogToCloud = onSyncCatalogToCloud,
                modifier = Modifier.padding(innerPadding)
            )
            1 -> AdminOrdersTab(
                orders = orders,
                deliveryPartners = deliveryPartners,
                onUpdateOrderStatus = onUpdateOrderStatus,
                onAssignPartner = onAssignDeliveryPartner,
                onDownloadPdf = { PdfReceiptGenerator.shareReceiptPdf(context, it) },
                onPrintPdf = { PdfReceiptGenerator.printReceiptPdf(context, it) },
                modifier = Modifier.padding(innerPadding)
            )
            2 -> AdminProductsAndStockTab(
                products = products,
                categories = categories,
                lowStockThreshold = storeConfig.lowStockThreshold,
                onSaveProduct = onSaveProduct,
                onDeleteProduct = onDeleteProduct,
                onSaveCategory = onSaveCategory,
                modifier = Modifier.padding(innerPadding)
            )
            3 -> AdminHomepageCmsScreen(
                draftHomepage = draftHomepage,
                categories = categories,
                allProducts = products,
                onUpdateDraft = onUpdateDraftHomepage,
                onMoveSection = onMoveHomepageSection,
                onSaveDraft = onSaveDraftHomepage,
                onPublish = onPublishHomepage,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun AdminAnalyticsAndPolicyTab(
    analytics: SalesAnalyticsSummary,
    products: List<ProductItem>,
    storeConfig: StoreConfig,
    isBusy: Boolean,
    onSaveStoreConfig: (StoreConfig) -> Unit,
    onSyncCatalogToCloud: () -> Unit,
    modifier: Modifier = Modifier
) {
    var freeOrderCountText by remember(storeConfig) { mutableStateOf(storeConfig.freeDeliveryOrderCount.toString()) }
    var freeThresholdText by remember(storeConfig) { mutableStateOf(storeConfig.freeDeliveryThreshold.toInt().toString()) }
    var standardFeeText by remember(storeConfig) { mutableStateOf(storeConfig.standardDeliveryFee.toInt().toString()) }
    var radiusText by remember(storeConfig) { mutableStateOf(storeConfig.serviceRadiusKm.toString()) }
    var allowCancel by remember(storeConfig) { mutableStateOf(storeConfig.allowCancelBeforePacked) }

    val lowStockItems = remember(products, storeConfig.lowStockThreshold) {
        products.filter { it.stock <= storeConfig.lowStockThreshold }.take(15)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Sales & Store Analytics", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Total Sales", PricingAndDeliveryEngine.formatRupees(analytics.totalSales), Modifier.weight(1f))
                MetricCard("Today Sales", PricingAndDeliveryEngine.formatRupees(analytics.dailySales), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Weekly Sales", PricingAndDeliveryEngine.formatRupees(analytics.weeklySales), Modifier.weight(1f))
                MetricCard("Monthly Sales", PricingAndDeliveryEngine.formatRupees(analytics.monthlySales), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Orders", "${analytics.totalOrders} (Pend: ${analytics.pendingOrders})", Modifier.weight(1f))
                MetricCard("Deliv / Canc", "${analytics.deliveredOrders} / ${analytics.cancelledOrders}", Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Discounts Given", PricingAndDeliveryEngine.formatRupees(analytics.totalDiscounts), Modifier.weight(1f))
                MetricCard("Delivery Collected", PricingAndDeliveryEngine.formatRupees(analytics.deliveryChargesCollected), Modifier.weight(1f))
            }
        }

        if (analytics.topProducts.isNotEmpty()) {
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Best-Selling Products", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val maxSale = analytics.topProducts.maxOf { it.second }.coerceAtLeast(1.0)
                        analytics.topProducts.forEach { (name, revenue) ->
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    Text(PricingAndDeliveryEngine.formatRupees(revenue), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(
                                    progress = { (revenue / maxSale).toFloat().coerceIn(0.05f, 1f) },
                                    color = KiranaEmerald,
                                    modifier = Modifier.fillMaxWidth().height(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Low Stock Alerts
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, KiranaOrange.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = KiranaOrange)
                        Spacer(Modifier.width(8.dp))
                        Text("Low Stock Alerts (${lowStockItems.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    lowStockItems.take(6).forEach { p ->
                        Text("• ${p.nameEn}: ${p.stock} left", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Delivery Policy & Cloud Catalog Sync
        item {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Delivery Policy & Service Area Config", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = freeOrderCountText, onValueChange = { freeOrderCountText = it.filter { c -> c.isDigit() } }, label = { Text("First N Free Delivery Orders") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = freeThresholdText, onValueChange = { freeThresholdText = it.filter { c -> c.isDigit() } }, label = { Text("Free Delivery Threshold (₹)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = standardFeeText, onValueChange = { standardFeeText = it.filter { c -> c.isDigit() } }, label = { Text("Standard Delivery Charge (₹)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = radiusText, onValueChange = { radiusText = it }, label = { Text("Udaipura Service Radius (km)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Allow customer cancel before Packed", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = allowCancel, onCheckedChange = { allowCancel = it })
                    }
                    Button(
                        onClick = {
                            onSaveStoreConfig(
                                storeConfig.copy(
                                    freeDeliveryOrderCount = freeOrderCountText.toIntOrNull() ?: 3,
                                    freeDeliveryThreshold = freeThresholdText.toDoubleOrNull() ?: 500.0,
                                    standardDeliveryFee = standardFeeText.toDoubleOrNull() ?: 40.0,
                                    serviceRadiusKm = radiusText.toDoubleOrNull() ?: 10.0,
                                    allowCancelBeforePacked = allowCancel
                                )
                            )
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Delivery Policy", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = onSyncCatalogToCloud,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sync Categories & Flagship Products to Cloud")
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = KiranaEmeraldDark)
        }
    }
}

@Composable
private fun AdminOrdersTab(
    orders: List<OrderRecord>,
    deliveryPartners: List<DeliveryPartner>,
    onUpdateOrderStatus: (OrderRecord, OrderStatus) -> Unit,
    onAssignPartner: (OrderRecord, DeliveryPartner) -> Unit,
    onDownloadPdf: (OrderRecord) -> Unit,
    onPrintPdf: (OrderRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var assignDialogOrder by remember { mutableStateOf<OrderRecord?>(null) }

    val filtered = remember(orders, statusFilter) {
        if (statusFilter == null) orders else orders.filter { it.status == statusFilter }
    }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All (${orders.size})") })
            }
            items(OrderStatus.entries) { st ->
                FilterChip(selected = statusFilter == st.code, onClick = { statusFilter = st.code }, label = { Text(st.labelEn) })
            }
        }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filtered, key = { it.id }) { order ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(color = KiranaEmeraldLight, shape = RoundedCornerShape(8.dp)) {
                                Text(order.status, style = MaterialTheme.typography.labelSmall, color = KiranaEmeraldDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        Text("${order.customerName} • ${order.mobileNumber}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("${order.fullAddress}, ${order.locality} (${order.landmark})", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "MRP: ${PricingAndDeliveryEngine.formatRupees(order.totalMrp)} | Disc: -${PricingAndDeliveryEngine.formatRupees(order.totalDiscount)} | Deliv: ${PricingAndDeliveryEngine.formatRupees(order.deliveryCharge)} | Grand Total: ${PricingAndDeliveryEngine.formatRupees(order.grandTotal)} (COD)",
                            style = MaterialTheme.typography.labelMedium,
                            color = KiranaEmeraldDark
                        )
                        order.items.forEach { item ->
                            Text("  • ${item.quantity}x ${item.productName} (${item.variantLabel}) — ${PricingAndDeliveryEngine.formatRupees(item.lineTotalSelling)}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (!order.deliveryPartnerName.isNullOrBlank()) {
                            Text("Assigned Partner: ${order.deliveryPartnerName} (${order.deliveryPartnerPhone ?: ""})", style = MaterialTheme.typography.labelMedium, color = KiranaEmerald)
                        }

                        // Status Actions
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val nextActions = listOf(
                                OrderStatus.ACCEPTED to "Accept",
                                OrderStatus.PACKED to "Pack",
                                OrderStatus.OUT_FOR_DELIVERY to "Out for Delivery",
                                OrderStatus.DELIVERED to "Deliver",
                                OrderStatus.CANCELLED to "Reject/Cancel"
                            )
                            items(nextActions) { (st, lbl) ->
                                OutlinedButton(onClick = { onUpdateOrderStatus(order, st) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                    Text(lbl, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { assignDialogOrder = order },
                                colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Assign Rider", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(onClick = { onDownloadPdf(order) }) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = "PDF Receipt", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("PDF")
                            }
                            OutlinedButton(onClick = { onPrintPdf(order) }) {
                                Icon(Icons.Filled.Print, contentDescription = "Print Receipt", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (assignDialogOrder != null) {
        AlertDialog(
            onDismissRequest = { assignDialogOrder = null },
            title = { Text("Assign Delivery Partner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (deliveryPartners.isEmpty()) {
                        Text("No delivery partners registered yet. Ask a delivery partner to sign in via the Delivery Partner portal.")
                    } else {
                        deliveryPartners.forEach { partner ->
                            OutlinedButton(
                                onClick = {
                                    onAssignPartner(assignDialogOrder!!, partner)
                                    assignDialogOrder = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${partner.name} (${partner.phone}) • ${partner.vehicleNumber}")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { assignDialogOrder = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AdminProductsAndStockTab(
    products: List<ProductItem>,
    categories: List<CategoryItem>,
    lowStockThreshold: Int,
    onSaveProduct: (ProductItem, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveCategory: (CategoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    var editingProduct by remember { mutableStateOf<ProductItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }

    val filtered = remember(products, search) {
        val q = search.trim().lowercase()
        products.filter { q.isBlank() || it.nameEn.lowercase().contains(q) || it.categoryName.lowercase().contains(q) }
            .take(50)
    }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search ${products.size} products...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(onClick = { showAddCategoryDialog = true }) {
                Text("+ Cat")
            }
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(4.dp))
                Text("Add", color = Color.White)
            }
        }

        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { prod ->
                val discPct = PricingAndDeliveryEngine.calculateDiscountPercent(prod.mrp, prod.sellingPrice)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "MRP: ${PricingAndDeliveryEngine.formatRupees(prod.mrp)} • Sell: ${PricingAndDeliveryEngine.formatRupees(prod.sellingPrice)} ($discPct% OFF)",
                                style = MaterialTheme.typography.bodySmall,
                                color = KiranaEmeraldDark
                            )
                            Text(
                                "Stock: ${prod.stock} ${if (prod.stock <= lowStockThreshold) "(LOW!)" else ""} ${if (prod.hidden) "• HIDDEN" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (prod.stock <= lowStockThreshold) KiranaOrange else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { editingProduct = prod }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Product")
                        }
                        IconButton(onClick = { onDeleteProduct(prod.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Product", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || editingProduct != null) {
        AdminProductEditorDialog(
            initial = editingProduct,
            categories = categories,
            onDismiss = {
                showAddDialog = false
                editingProduct = null
            },
            onSave = { prod, isNew ->
                onSaveProduct(prod, isNew)
                showAddDialog = false
                editingProduct = null
            }
        )
    }

    if (showAddCategoryDialog) {
        var catEn by remember { mutableStateOf("") }
        var catHi by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Add Grocery Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = catEn, onValueChange = { catEn = it }, label = { Text("Category Name (English)") }, singleLine = true)
                    OutlinedTextField(value = catHi, onValueChange = { catHi = it }, label = { Text("Category Name (Hindi)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (catEn.trim().length >= 2) {
                            onSaveCategory(
                                CategoryItem(
                                    id = "cat_${System.currentTimeMillis()}",
                                    nameEn = catEn.trim(),
                                    nameHi = catHi.trim().ifBlank { catEn.trim() },
                                    imageKey = "img_banner_kirana_staples",
                                    displayOrder = categories.size + 1,
                                    active = true
                                )
                            )
                            showAddCategoryDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
                ) { Text("Save Category", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showAddCategoryDialog = false }) { Text("Cancel") } }
        )
    }
}
