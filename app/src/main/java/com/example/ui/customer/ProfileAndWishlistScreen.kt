package com.example.ui.customer

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.local.LocalAddressEntity
import com.example.data.remote.AuthManager
import com.example.domain.AppLanguage
import com.example.domain.AppPortal
import com.example.domain.AppStrings
import com.example.domain.CartItem
import com.example.domain.ProductItem
import com.example.domain.StoreConfig
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.GroceryProductCard
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaOrange
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfileAndWishlistScreen(
    lang: AppLanguage,
    currentUser: FirebaseUser?,
    storeConfig: StoreConfig,
    wishlistProducts: List<ProductItem>,
    cartItems: List<CartItem>,
    savedAddresses: List<LocalAddressEntity>,
    onToggleLanguage: () -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onDecrementCart: (ProductItem) -> Unit,
    onSwitchPortal: (AppPortal) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val cartQtyById = remember(cartItems) {
        cartItems.groupBy { it.product.id }.mapValues { e -> e.value.sumOf { it.quantity } }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = if (lang == AppLanguage.HI) "प्रोफ़ाइल और पसंदीदा" else "Profile, Wishlist & Support",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Wishlist Section
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = KiranaOrange)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${AppStrings.get(lang, "wishlist")} (${wishlistProducts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (wishlistProducts.isEmpty()) {
                        Text(
                            text = if (lang == AppLanguage.HI) "कोई पसंदीदा उत्पाद नहीं जुड़ा है।" else "Tap the heart icon on any grocery item to save it here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(wishlistProducts, key = { it.id }) { prod ->
                                GroceryProductCard(
                                    product = prod,
                                    lang = lang,
                                    cartQuantity = cartQtyById[prod.id] ?: 0,
                                    isWishlisted = true,
                                    onCardClick = { onProductClick(prod) },
                                    onToggleWishlist = { onToggleWishlist(prod.id) },
                                    onAddClick = { onAddToCart(prod) },
                                    onDecrementClick = { onDecrementCart(prod) },
                                    modifier = Modifier.width(160.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Language & Customer Support
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.HI) "भाषा और ग्राहक सहायता" else "Language & G MART Support",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(onClick = onToggleLanguage, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == AppLanguage.EN) "Switch Language to हिन्दी (Hindi)" else "Switch Language to English")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${storeConfig.supportPhone}")))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.get(lang, "call_support"), color = Color.White)
                        }
                        Button(
                            onClick = {
                                val waUrl = "https://wa.me/${storeConfig.supportWhatsapp}?text=Hello%20APNA%20KIRANA%20G%20MART"
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = KiranaEmeraldDark),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp", color = Color.White)
                        }
                    }
                }
            }
        }

        // Saved Addresses
        if (savedAddresses.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (lang == AppLanguage.HI) "सहेजे गए पते (${savedAddresses.size})" else "Saved Addresses (${savedAddresses.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        savedAddresses.forEach { addr ->
                            Text(
                                text = "• ${addr.fullName} (${addr.mobileNumber}): ${addr.fullAddress}, ${addr.locality}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // Optional Google Account & Business Portals
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.HI) "खाता और व्यवसाय पोर्टल" else "Account & Store Management Portals",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (currentUser == null) {
                        Text(
                            text = if (lang == AppLanguage.HI) "ग्राहकों के लिए लॉगिन वैकल्पिक है। एडमिन और डिलीवरी के लिए गूगल साइन-इन आवश्यक है।" else "Shopping as Guest (no login needed). Sign in with Google to sync addresses or open Admin/Delivery portals.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GoogleSignInButton(
                            onAuthSuccess = { onShowMessage("Signed in with Google!") },
                            onAuthError = onShowMessage,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = "Signed in as ${currentUser.displayName ?: currentUser.email ?: currentUser.uid}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KiranaEmeraldDark,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedButton(
                            onClick = { AuthManager.signOut(credentialManager, scope) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sign Out")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onSwitchPortal(AppPortal.ADMIN) },
                            modifier = Modifier.weight(1f).testTag("open_admin_portal_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.get(lang, "admin_portal"), style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onSwitchPortal(AppPortal.DELIVERY) },
                            modifier = Modifier.weight(1f).testTag("open_delivery_portal_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.get(lang, "delivery_portal"), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
