package com.example.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.CartItem
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.ProductItem
import com.example.domain.ProductVariant
import com.example.ui.components.ProductPhoto
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaEmeraldLight
import com.example.ui.theme.KiranaOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailSheet(
    product: ProductItem,
    lang: AppLanguage,
    cartItems: List<CartItem>,
    isWishlisted: Boolean,
    onDismiss: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddVariantToCart: (ProductVariant) -> Unit,
    onDecrementVariant: (ProductVariant) -> Unit
) {
    val availableVariants = remember(product) {
        product.variants.ifEmpty {
            listOf(ProductVariant(product.weightLabel, product.mrp, product.sellingPrice, product.stock))
        }
    }
    var selectedVariant by remember(product.id) { mutableStateOf(availableVariants.first()) }
    val cartQty = cartItems.firstOrNull {
        it.product.id == product.id && it.variantLabel == selectedVariant.label
    }?.quantity ?: 0

    val discountAmt = PricingAndDeliveryEngine.calculateDiscountAmount(selectedVariant.mrp, selectedVariant.sellingPrice)
    val discountPct = PricingAndDeliveryEngine.calculateDiscountPercent(selectedVariant.mrp, selectedVariant.sellingPrice)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = KiranaEmeraldLight, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = product.categoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = KiranaEmeraldDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onToggleWishlist) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = AppStrings.get(lang, "wishlist"),
                            tint = if (isWishlisted) KiranaOrange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Multi-image gallery (up to 5 photos)
            val imgs = product.imageKeys.ifEmpty { listOf("img_banner_kirana_staples") }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(imgs) { imgKey ->
                    Box(
                        modifier = Modifier
                            .width(260.dp)
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(KiranaEmeraldLight.copy(alpha = 0.4f))
                    ) {
                        ProductPhoto(
                            imageKey = imgKey,
                            contentDescription = product.localizedName(lang),
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop
                        )
                        if (discountPct > 0) {
                            Surface(
                                color = KiranaOrange,
                                shape = RoundedCornerShape(bottomEnd = 12.dp),
                                modifier = Modifier.align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = "$discountPct% OFF • Save ${PricingAndDeliveryEngine.formatRupees(discountAmt)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = product.localizedName(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = product.localizedDescription(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))
            Text(
                text = if (lang == AppLanguage.HI) "पैक का आकार चुनें" else "Select Pack Size / Variant",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableVariants) { v ->
                    FilterChip(
                        selected = selectedVariant.label == v.label,
                        onClick = { selectedVariant = v },
                        label = {
                            Text("${v.label} • ${PricingAndDeliveryEngine.formatRupees(v.sellingPrice)}")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KiranaEmerald,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = PricingAndDeliveryEngine.formatRupees(selectedVariant.sellingPrice),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = KiranaEmeraldDark
                        )
                        Spacer(Modifier.width(8.dp))
                        if (selectedVariant.mrp > selectedVariant.sellingPrice) {
                            Text(
                                text = PricingAndDeliveryEngine.formatRupees(selectedVariant.mrp),
                                style = MaterialTheme.typography.bodyLarge.copy(textDecoration = TextDecoration.LineThrough),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (selectedVariant.stock > 0) {
                            if (lang == AppLanguage.HI) "स्टॉक में उपलब्ध: ${selectedVariant.stock}" else "In stock: ${selectedVariant.stock} units"
                        } else {
                            AppStrings.get(lang, "out_of_stock")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedVariant.stock > 0) KiranaEmerald else MaterialTheme.colorScheme.error
                    )
                }

                if (selectedVariant.stock <= 0) {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(AppStrings.get(lang, "out_of_stock"))
                    }
                } else if (cartQty == 0) {
                    Button(
                        onClick = { onAddVariantToCart(selectedVariant) },
                        colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(AppStrings.get(lang, "add"), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Surface(
                        color = KiranaEmerald,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            IconButton(onClick = { onDecrementVariant(selectedVariant) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = Color.White)
                            }
                            Text(
                                text = "$cartQty",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(onClick = { onAddVariantToCart(selectedVariant) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
