package com.example.ui.customer

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalAddressEntity
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.CartItem
import com.example.domain.CouponConfig
import com.example.domain.DeliveryChargeBreakdown
import com.example.domain.OrderRecord
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.StoreConfig
import com.example.ui.components.ProductPhoto
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaEmeraldLight
import com.example.ui.theme.KiranaOrange
import com.example.ui.theme.KiranaOrangeLight
import com.example.util.LocationHelper
import com.example.util.PdfReceiptGenerator
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartAndCheckoutScreen(
    lang: AppLanguage,
    cartItems: List<CartItem>,
    breakdown: DeliveryChargeBreakdown,
    storeConfig: StoreConfig,
    savedAddresses: List<LocalAddressEntity>,
    initialName: String,
    initialMobile: String,
    initialLocality: String,
    availableCoupons: List<CouponConfig>,
    appliedCoupon: CouponConfig?,
    isBusy: Boolean,
    onAddQty: (CartItem) -> Unit,
    onDecrementQty: (CartItem) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onMobileChanged: (String) -> Unit,
    onPlaceOrder: (
        fullName: String,
        mobile: String,
        fullAddress: String,
        locality: String,
        landmark: String,
        lat: Double,
        lng: Double,
        saveAddress: Boolean,
        notes: String?,
        onConfirmed: (OrderRecord) -> Unit
    ) -> Unit,
    onBrowseGroceries: () -> Unit,
    onTrackConfirmedOrder: (OrderRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var confirmedOrder by remember { mutableStateOf<OrderRecord?>(null) }

    if (confirmedOrder != null) {
        OrderConfirmedView(
            order = confirmedOrder!!,
            lang = lang,
            onTrackOrder = { onTrackConfirmedOrder(confirmedOrder!!) },
            onDownloadReceipt = { PdfReceiptGenerator.shareReceiptPdf(context, confirmedOrder!!) },
            onContinueShopping = {
                confirmedOrder = null
                onBrowseGroceries()
            }
        )
        return
    }

    if (cartItems.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = KiranaEmeraldLight,
                    modifier = Modifier.size(84.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = "Empty Cart",
                            tint = KiranaEmerald,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (lang == AppLanguage.HI) "आपका कार्ट खाली है" else "Your Cart is Empty",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (lang == AppLanguage.HI) "ताज़ी सब्ज़ियां, आटा, दाल और किराना जोड़ें" else "Add fresh groceries from APNA KIRANA for same-day Udaipura delivery.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onBrowseGroceries,
                    colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (lang == AppLanguage.HI) "खरीदारी शुरू करें" else "Browse Groceries", color = Color.White)
                }
            }
        }
        return
    }

    var fullName by remember(initialName) { mutableStateOf(initialName) }
    var mobile by remember(initialMobile) { mutableStateOf(initialMobile) }
    var fullAddress by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var saveAddress by remember { mutableStateOf(true) }
    var couponCodeInput by remember { mutableStateOf(appliedCoupon?.code ?: "") }

    val defaultLoc = remember(initialLocality) {
        PricingAndDeliveryEngine.udaipuraLocalities.firstOrNull { it.nameEn == initialLocality }
            ?: PricingAndDeliveryEngine.udaipuraLocalities.first()
    }
    var selectedLocality by remember(defaultLoc) { mutableStateOf(defaultLoc.nameEn) }
    var deliveryLat by remember(defaultLoc) { mutableDoubleStateOf(defaultLoc.lat) }
    var deliveryLng by remember(defaultLoc) { mutableDoubleStateOf(defaultLoc.lng) }
    var localityDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(mobile) {
        if (PricingAndDeliveryEngine.isValidIndianMobile(mobile)) {
            onMobileChanged(mobile)
        }
    }

    val (withinServiceArea, distanceKm) = remember(deliveryLat, deliveryLng, storeConfig) {
        PricingAndDeliveryEngine.isWithinServiceArea(deliveryLat, deliveryLng, storeConfig)
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                val coords = LocationHelper.fetchCurrentCoordinates(context)
                if (coords != null) {
                    deliveryLat = coords.first
                    deliveryLng = coords.second
                    selectedLocality = "GPS Location (${String.format("%.4f", coords.first)}, ${String.format("%.4f", coords.second)})"
                }
            }
        }
    }

    val totalMrp = cartItems.sumOf { it.lineTotalMrp }
    val totalProductDiscount = cartItems.sumOf { it.lineTotalDiscount }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (lang == AppLanguage.HI) "आपका कार्ट और चेकआउट" else "Cart & Guest Checkout",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Free Delivery Status Banner
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (breakdown.isFreeDelivery) KiranaEmeraldLight else KiranaOrangeLight,
                border = BorderStroke(
                    1.dp,
                    if (breakdown.isFreeDelivery) KiranaEmerald.copy(alpha = 0.35f) else KiranaOrange.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (breakdown.isFreeDelivery) KiranaEmerald else KiranaOrange
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        if (breakdown.isFirstThreeOrdersBenefit) {
                            Text(
                                text = if (lang == AppLanguage.HI) {
                                    "मुफ़्त डिलीवरी लागू! (आपके पहले 3 ऑर्डर का ऑफ़र • ऑर्डर #${breakdown.customerOrderIndex})"
                                } else {
                                    "FREE Delivery Unlocked! (First 3 Orders Offer • Order #${breakdown.customerOrderIndex})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = KiranaEmeraldDark
                            )
                        } else if (breakdown.isFreeDelivery) {
                            Text(
                                text = if (lang == AppLanguage.HI) {
                                    "₹${storeConfig.freeDeliveryThreshold.toInt()}+ ऑर्डर पर मुफ़्त डिलीवरी लागू!"
                                } else {
                                    "FREE Delivery Unlocked on ₹${storeConfig.freeDeliveryThreshold.toInt()}+ order!"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = KiranaEmeraldDark
                            )
                        } else {
                            Text(
                                text = if (lang == AppLanguage.HI) {
                                    "मुफ़्त डिलीवरी पाने के लिए ${PricingAndDeliveryEngine.formatRupees(breakdown.remainingForFreeDelivery)} और जोड़ें (वरना ₹${storeConfig.standardDeliveryFee.toInt()} शुल्क)"
                                } else {
                                    "Add ${PricingAndDeliveryEngine.formatRupees(breakdown.remainingForFreeDelivery)} more to unlock FREE delivery (else ₹${storeConfig.standardDeliveryFee.toInt()} fee)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = KiranaOrange
                            )
                        }
                    }
                }
            }
        }

        // Cart Items
        items(cartItems, key = { "${it.product.id}_${it.variantLabel}" }) { item ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductPhoto(
                        imageKey = item.product.imageKeys.firstOrNull(),
                        contentDescription = item.product.localizedName(lang),
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.product.localizedName(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2
                        )
                        Text(
                            text = item.variantLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = PricingAndDeliveryEngine.formatRupees(item.lineTotalSelling),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = KiranaEmeraldDark
                            )
                            Spacer(Modifier.width(6.dp))
                            if (item.mrp > item.sellingPrice) {
                                Text(
                                    text = PricingAndDeliveryEngine.formatRupees(item.lineTotalMrp),
                                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "-${PricingAndDeliveryEngine.formatRupees(item.lineTotalDiscount)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KiranaOrange
                                )
                            }
                        }
                    }
                    Surface(color = KiranaEmerald, shape = RoundedCornerShape(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onDecrementQty(item) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "${item.quantity}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(onClick = { onAddQty(item) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Coupons
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = KiranaOrange, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.HI) "कूपन कोड लागू करें" else "Apply Offer Coupon",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = couponCodeInput,
                            onValueChange = { couponCodeInput = it.uppercase() },
                            placeholder = { Text("GMART10") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onApplyCoupon(couponCodeInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
                        ) {
                            Text(if (lang == AppLanguage.HI) "लागू करें" else "Apply", color = Color.White)
                        }
                    }
                    if (availableCoupons.any { it.active }) {
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(availableCoupons.filter { it.active }) { c ->
                                FilterChip(
                                    selected = appliedCoupon?.code == c.code,
                                    onClick = {
                                        couponCodeInput = c.code
                                        onApplyCoupon(c.code)
                                    },
                                    label = { Text("${c.code} (${c.discountPercent}% OFF)") }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bill Breakdown
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (lang == AppLanguage.HI) "बिल विवरण" else "Bill Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    BillRow(AppStrings.get(lang, "total_mrp"), PricingAndDeliveryEngine.formatRupees(totalMrp))
                    BillRow(
                        AppStrings.get(lang, "product_discount"),
                        "-${PricingAndDeliveryEngine.formatRupees(totalProductDiscount)}",
                        valueColor = KiranaEmerald
                    )
                    if (breakdown.couponDiscount > 0) {
                        BillRow(
                            "Coupon (${appliedCoupon?.code ?: ""})",
                            "-${PricingAndDeliveryEngine.formatRupees(breakdown.couponDiscount)}",
                            valueColor = KiranaEmerald
                        )
                    }
                    BillRow(
                        AppStrings.get(lang, "delivery_charge"),
                        if (breakdown.deliveryCharge == 0.0) AppStrings.get(lang, "free")
                        else PricingAndDeliveryEngine.formatRupees(breakdown.deliveryCharge),
                        valueColor = if (breakdown.deliveryCharge == 0.0) KiranaEmerald else MaterialTheme.colorScheme.onSurface
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    BillRow(
                        AppStrings.get(lang, "grand_total"),
                        PricingAndDeliveryEngine.formatRupees(breakdown.grandTotal),
                        isBold = true
                    )
                }
            }
        }

        // Guest Checkout Delivery Form
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.HI) "डिलीवरी विवरण (बिना लॉगिन चेकआउट)" else "Guest Delivery Details (No Login Required)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (savedAddresses.isNotEmpty()) {
                        Text(
                            text = if (lang == AppLanguage.HI) "सहेजे गए पते:" else "Quick Fill Saved Address:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(savedAddresses, key = { it.id }) { addr ->
                                FilterChip(
                                    selected = fullAddress == addr.fullAddress,
                                    onClick = {
                                        fullName = addr.fullName
                                        mobile = addr.mobileNumber
                                        fullAddress = addr.fullAddress
                                        selectedLocality = addr.locality
                                        landmark = addr.landmark
                                        deliveryLat = addr.latitude
                                        deliveryLng = addr.longitude
                                    },
                                    label = { Text("${addr.fullName} • ${addr.locality.take(16)}") }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(if (lang == AppLanguage.HI) "पूरा नाम *" else "Full Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                    )

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { input -> mobile = input.filter { it.isDigit() }.take(10) },
                        label = { Text(if (lang == AppLanguage.HI) "10 अंकों का मोबाइल नंबर *" else "10-digit Mobile Number *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_mobile_input")
                    )

                    // Locality selector + GPS check
                    ExposedDropdownMenuBox(
                        expanded = localityDropdownExpanded,
                        onExpandedChange = { localityDropdownExpanded = !localityDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedLocality,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if (lang == AppLanguage.HI) "इलाका / क्षेत्र (उदयपुरा 10 किमी) *" else "Locality (Udaipura 10 km radius) *") },
                            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null, tint = KiranaEmerald) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = localityDropdownExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = localityDropdownExpanded,
                            onDismissRequest = { localityDropdownExpanded = false }
                        ) {
                            PricingAndDeliveryEngine.udaipuraLocalities.forEach { loc ->
                                DropdownMenuItem(
                                    text = { Text(if (lang == AppLanguage.HI) loc.nameHi else loc.nameEn) },
                                    onClick = {
                                        selectedLocality = loc.nameEn
                                        deliveryLat = loc.lat
                                        deliveryLng = loc.lng
                                        localityDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (LocationHelper.hasLocationPermission(context)) {
                                scope.launch {
                                    val coords = LocationHelper.fetchCurrentCoordinates(context)
                                    if (coords != null) {
                                        deliveryLat = coords.first
                                        deliveryLng = coords.second
                                        selectedLocality = "GPS Location (${String.format("%.4f", coords.first)}, ${String.format("%.4f", coords.second)})"
                                    }
                                }
                            } else {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == AppLanguage.HI) "वर्तमान GPS लोकेशन से जांचें" else "Verify Current GPS Location")
                    }

                    // 10km Area Eligibility Alert
                    if (!withinServiceArea) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${AppStrings.get(lang, "out_of_area")} (${String.format("%.1f", distanceKm)} km away)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Within Udaipura delivery zone (${String.format("%.1f", distanceKm)} km from G MART)",
                            style = MaterialTheme.typography.labelMedium,
                            color = KiranaEmerald
                        )
                    }

                    OutlinedTextField(
                        value = fullAddress,
                        onValueChange = { fullAddress = it },
                        label = { Text(if (lang == AppLanguage.HI) "पूरा पता (मकान नं., गली, मोहल्ला) *" else "Complete Delivery Address *") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                    )

                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { landmark = it },
                        label = { Text(if (lang == AppLanguage.HI) "लैंडमार्क (पहचान चिह्न)" else "Landmark") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_landmark_input")
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(if (lang == AppLanguage.HI) "डिलीवरी निर्देश (वैकल्पिक)" else "Delivery Instructions (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { saveAddress = !saveAddress }
                    ) {
                        Checkbox(checked = saveAddress, onCheckedChange = { saveAddress = it })
                        Text(
                            text = if (lang == AppLanguage.HI) "भविष्य के ऑर्डर के लिए पता सहेजें" else "Save this address for future orders",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Cash on Delivery ONLY Notice
                    Surface(
                        color = KiranaEmeraldLight,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Payments, contentDescription = null, tint = KiranaEmeraldDark)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = AppStrings.get(lang, "cod_only"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = KiranaEmeraldDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (lang == AppLanguage.HI) "सामान मिलने पर नकद भुगतान करें" else "Pay cash when your groceries arrive today",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onPlaceOrder(
                                fullName,
                                mobile,
                                fullAddress,
                                selectedLocality,
                                landmark,
                                deliveryLat,
                                deliveryLng,
                                saveAddress,
                                notes.takeIf { it.isNotBlank() }
                            ) { order ->
                                confirmedOrder = order
                            }
                        },
                        enabled = !isBusy && withinServiceArea,
                        colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("place_cod_order_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = "${AppStrings.get(lang, "place_order")} • ${PricingAndDeliveryEngine.formatRupees(breakdown.grandTotal)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface, isBold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun OrderConfirmedView(
    order: OrderRecord,
    lang: AppLanguage,
    onTrackOrder: () -> Unit,
    onDownloadReceipt: () -> Unit,
    onContinueShopping: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(shape = CircleShape, color = KiranaEmeraldLight, modifier = Modifier.size(88.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Confirmed", tint = KiranaEmerald, modifier = Modifier.size(54.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (lang == AppLanguage.HI) "ऑर्डर सफलतापूर्वक हो गया!" else "Order Confirmed!",
            style = MaterialTheme.typography.headlineMedium,
            color = KiranaEmeraldDark,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Order ID: ${order.orderNumber}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Cash on Delivery: ${PricingAndDeliveryEngine.formatRupees(order.grandTotal)} • ${order.locality}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onTrackOrder,
            colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(AppStrings.get(lang, "track_order"), color = Color.White)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onDownloadReceipt,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(AppStrings.get(lang, "download_receipt"))
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onContinueShopping,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (lang == AppLanguage.HI) "खरीदारी जारी रखें" else "Continue Shopping")
        }
    }
}
