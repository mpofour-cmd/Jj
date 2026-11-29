package com.example.ui.customer

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.StoreConfig
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaEmeraldLight
import com.example.ui.theme.KiranaOrange
import com.example.util.PdfReceiptGenerator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersAndTrackingScreen(
    lang: AppLanguage,
    orders: List<OrderRecord>,
    trackedOrder: OrderRecord?,
    storeConfig: StoreConfig,
    isBusy: Boolean,
    onTrackLookup: (orderNumber: String, mobile: String) -> Unit,
    onReorder: (OrderRecord) -> Unit,
    onCancelOrder: (OrderRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var lookupOrderId by remember { mutableStateOf(trackedOrder?.orderNumber ?: "") }
    var lookupMobile by remember { mutableStateOf(trackedOrder?.mobileNumber ?: "") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (lang == AppLanguage.HI) "मेरे ऑर्डर और ट्रैकिंग" else "Orders & Live Tracking",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Secure Order ID + Mobile Number Lookup
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.HI) "ऑर्डर आईडी और मोबाइल नंबर से ट्रैक करें" else "Retrieve & Track Order Securely",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = lookupOrderId,
                        onValueChange = { lookupOrderId = it.uppercase() },
                        label = { Text("Order ID (e.g. AK-261128-1234)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("track_order_id_input")
                    )
                    OutlinedTextField(
                        value = lookupMobile,
                        onValueChange = { lookupMobile = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text(if (lang == AppLanguage.HI) "मोबाइल नंबर (10 अंक)" else "Registered Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("track_mobile_input")
                    )
                    Button(
                        onClick = { onTrackLookup(lookupOrderId, lookupMobile) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("track_lookup_button")
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.get(lang, "track_order"), color = Color.White)
                    }
                }
            }
        }

        if (trackedOrder != null) {
            item {
                OrderDetailCard(
                    order = trackedOrder,
                    lang = lang,
                    allowCancel = storeConfig.allowCancelBeforePacked,
                    onReorder = { onReorder(trackedOrder) },
                    onCancel = { onCancelOrder(trackedOrder) },
                    onDownloadPdf = { PdfReceiptGenerator.shareReceiptPdf(context, trackedOrder) },
                    onCallSupport = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${storeConfig.supportPhone}")))
                    },
                    isHighlighted = true
                )
            }
        }

        item {
            Text(
                text = if (lang == AppLanguage.HI) "पिछले ऑर्डर (${orders.size})" else "Your Order History (${orders.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (orders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = KiranaEmerald)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = if (lang == AppLanguage.HI) "अभी तक कोई ऑर्डर नहीं। ऊपर ऑर्डर आईडी से भी खोज सकते हैं।" else "No orders placed on this device yet. Use Order ID & mobile above to retrieve any order.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(orders, key = { it.orderNumber }) { order ->
                OrderDetailCard(
                    order = order,
                    lang = lang,
                    allowCancel = storeConfig.allowCancelBeforePacked,
                    onReorder = { onReorder(order) },
                    onCancel = { onCancelOrder(order) },
                    onDownloadPdf = { PdfReceiptGenerator.shareReceiptPdf(context, order) },
                    onCallSupport = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${storeConfig.supportPhone}")))
                    },
                    isHighlighted = false
                )
            }
        }
    }
}

@Composable
private fun OrderDetailCard(
    order: OrderRecord,
    lang: AppLanguage,
    allowCancel: Boolean,
    onReorder: () -> Unit,
    onCancel: () -> Unit,
    onDownloadPdf: () -> Unit,
    onCallSupport: () -> Unit,
    isHighlighted: Boolean
) {
    val status = OrderStatus.fromCode(order.status)
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(
        Date((order.createdAt?.seconds ?: (System.currentTimeMillis() / 1000)) * 1000L)
    )
    val canCancel = allowCancel && status in listOf(
        OrderStatus.ORDER_PLACED,
        OrderStatus.PENDING_CONFIRMATION,
        OrderStatus.ACCEPTED
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isHighlighted) 2.dp else 1.dp, if (isHighlighted) KiranaEmerald else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(
                    color = if (status == OrderStatus.CANCELLED) MaterialTheme.colorScheme.errorContainer else KiranaEmeraldLight,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.HI) status.labelHi else status.labelEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (status == OrderStatus.CANCELLED) MaterialTheme.colorScheme.error else KiranaEmeraldDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // 7-stage status timeline
            OrderTimeline(currentStatus = status, lang = lang)

            Text(
                text = "${order.items.sumOf { it.quantity }} items • ${PricingAndDeliveryEngine.formatRupees(order.grandTotal)} (COD) • ${order.locality}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            if (!order.deliveryPartnerName.isNullOrBlank()) {
                Text(
                    text = "Delivery Partner: ${order.deliveryPartnerName} (${order.deliveryPartnerPhone ?: ""})",
                    style = MaterialTheme.typography.bodySmall,
                    color = KiranaEmeraldDark
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onReorder, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(AppStrings.get(lang, "reorder"), style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(onClick = onDownloadPdf, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF", style = MaterialTheme.typography.labelMedium)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onCallSupport) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(AppStrings.get(lang, "call_support"))
                }
                if (canCancel) {
                    TextButton(onClick = onCancel) {
                        Text(AppStrings.get(lang, "cancel_order"), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTimeline(currentStatus: OrderStatus, lang: AppLanguage) {
    if (currentStatus == OrderStatus.CANCELLED) {
        Text(
            text = if (lang == AppLanguage.HI) "यह ऑर्डर रद्द कर दिया गया है।" else "This order was cancelled.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
        return
    }
    val stages = listOf(
        OrderStatus.ORDER_PLACED,
        OrderStatus.PENDING_CONFIRMATION,
        OrderStatus.ACCEPTED,
        OrderStatus.PACKED,
        OrderStatus.OUT_FOR_DELIVERY,
        OrderStatus.DELIVERED
    )
    val currentIdx = stages.indexOf(currentStatus).coerceAtLeast(0)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        stages.forEachIndexed { idx, st ->
            val reached = idx <= currentIdx
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = if (reached) KiranaEmerald else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(14.dp)
                ) {
                    if (reached) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLanguage.HI) st.labelHi else st.labelEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (reached) KiranaEmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (idx == currentIdx) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
