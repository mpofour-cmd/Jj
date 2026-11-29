package com.example.ui.delivery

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.remote.AuthManager
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PricingAndDeliveryEngine
import com.example.ui.components.GoogleSignInButton
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaEmeraldLight
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryPartnerDashboardScreen(
    currentUser: FirebaseUser?,
    assignedOrders: List<OrderRecord>,
    isBusy: Boolean,
    onExitDelivery: () -> Unit,
    onShowMessage: (String) -> Unit,
    onRegisterPartner: (name: String, phone: String, vehicleNumber: String) -> Unit,
    onUpdateDeliveryStatus: (OrderRecord, OrderStatus) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    if (currentUser == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Delivery Partner Login") },
                    navigationIcon = {
                        IconButton(onClick = onExitDelivery) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { inner ->
            Box(
                modifier = Modifier.fillMaxSize().padding(inner).padding(24.dp),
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
                        Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = KiranaEmerald, modifier = Modifier.size(48.dp))
                        Text("APNA KIRANA Delivery Partner", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Sign in with Google to view your assigned Udaipura deliveries, navigate with Google Maps, and update delivery status.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GoogleSignInButton(
                            label = "Sign in as Delivery Partner",
                            onAuthSuccess = { onShowMessage("Signed in as Delivery Partner!") },
                            onAuthError = onShowMessage,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var partnerName by remember { mutableStateOf(currentUser.displayName ?: "") }
    var partnerPhone by remember { mutableStateOf("") }
    var vehicleNumber by remember { mutableStateOf("MP38-") }
    var showProfileForm by remember { mutableStateOf(false) }

    val activeOrders = assignedOrders.filter {
        it.status != OrderStatus.DELIVERED.code && it.status != OrderStatus.CANCELLED.code
    }
    val historyOrders = assignedOrders.filter {
        it.status == OrderStatus.DELIVERED.code || it.status == OrderStatus.CANCELLED.code
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Delivery Partner Portal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(currentUser.displayName ?: currentUser.email ?: "", style = MaterialTheme.typography.bodySmall)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onExitDelivery) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { AuthManager.signOut(credentialManager, scope) }) {
                        Icon(Icons.Filled.Logout, contentDescription = "Sign Out")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).background(MaterialTheme.colorScheme.background)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Assigned (${activeOrders.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("History (${historyOrders.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Partner Profile") })
            }

            if (selectedTab == 2 || showProfileForm) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Activate / Update Delivery Partner Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = partnerName, onValueChange = { partnerName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = partnerPhone,
                        onValueChange = { partnerPhone = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = vehicleNumber, onValueChange = { vehicleNumber = it.uppercase() }, label = { Text("Vehicle Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onRegisterPartner(partnerName, partnerPhone, vehicleNumber)
                            showProfileForm = false
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Partner Profile", color = Color.White)
                    }
                }
            } else {
                val list = if (selectedTab == 0) activeOrders else historyOrders
                if (list.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (selectedTab == 0) "No active deliveries assigned yet. Make sure your Partner Profile tab is saved so Admin can assign orders to you."
                            else "No completed deliveries yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(list, key = { it.id }) { order ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Surface(color = KiranaEmeraldLight, shape = RoundedCornerShape(8.dp)) {
                                            Text(order.status, style = MaterialTheme.typography.labelSmall, color = KiranaEmeraldDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                        }
                                    }
                                    Text("${order.customerName} • ${order.mobileNumber}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${order.fullAddress}, ${order.locality}", style = MaterialTheme.typography.bodySmall)
                                    if (order.landmark.isNotBlank()) {
                                        Text("Landmark: ${order.landmark}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        "Collect Cash (COD): ${PricingAndDeliveryEngine.formatRupees(order.grandTotal)} • ${order.items.sumOf { it.quantity }} items",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = KiranaEmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.mobileNumber}")))
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Call")
                                        }
                                        Button(
                                            onClick = {
                                                val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${order.latitude},${order.longitude}")
                                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = KiranaEmeraldDark),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Directions, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Google Maps", color = Color.White)
                                        }
                                    }

                                    if (selectedTab == 0) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (order.status != OrderStatus.OUT_FOR_DELIVERY.code) {
                                                OutlinedButton(
                                                    onClick = { onUpdateDeliveryStatus(order, OrderStatus.OUT_FOR_DELIVERY) },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Out for Delivery")
                                                }
                                            }
                                            Button(
                                                onClick = { onUpdateDeliveryStatus(order, OrderStatus.DELIVERED) },
                                                colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Mark Delivered", color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
