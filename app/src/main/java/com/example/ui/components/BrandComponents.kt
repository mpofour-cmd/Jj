package com.example.ui.components

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.AuthManager
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.ProductItem
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaEmeraldLight
import com.example.ui.theme.KiranaOrange
import java.io.File

fun resolveDrawableRes(imageKey: String?): Int {
    return when (imageKey) {
        "img_banner_fresh_grocery" -> R.drawable.img_banner_fresh_grocery
        "img_banner_kirana_staples" -> R.drawable.img_banner_kirana_staples
        "img_cat_dairy_beverages" -> R.drawable.img_cat_dairy_beverages
        "img_cat_spices_household" -> R.drawable.img_cat_spices_household
        "img_apna_kirana_logo" -> R.drawable.img_apna_kirana_logo
        else -> R.drawable.img_banner_kirana_staples
    }
}

@Composable
fun ProductPhoto(
    imageKey: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val key = imageKey.orEmpty()
    if (key.startsWith("http") || key.startsWith("content://") || key.startsWith("/")) {
        val model: Any = if (key.startsWith("/")) File(key) else key
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            error = painterResource(id = R.drawable.img_banner_kirana_staples),
            placeholder = painterResource(id = R.drawable.img_banner_kirana_staples)
        )
    } else {
        Image(
            painter = painterResource(id = resolveDrawableRes(key)),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun ApnaKiranaBrandHeader(
    lang: AppLanguage,
    wishlistCount: Int,
    onWishlistClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Image(
                painter = painterResource(id = R.drawable.img_apna_kirana_logo),
                contentDescription = "APNA KIRANA Logo",
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "APNA KIRANA",
                    style = MaterialTheme.typography.titleLarge,
                    color = KiranaEmeraldDark,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = AppStrings.get(lang, "powered_by"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // Language switcher EN / HI
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = KiranaEmeraldLight,
                border = BorderStroke(1.dp, KiranaEmerald.copy(alpha = 0.25f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onToggleLanguage)
                    .testTag("language_toggle_button")
            ) {
                Text(
                    text = if (lang == AppLanguage.EN) "EN / हिं" else "हिं / EN",
                    style = MaterialTheme.typography.labelLarge,
                    color = KiranaEmeraldDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            // Wishlist shortcut strictly in upper header section
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onWishlistClick)
                    .testTag("header_wishlist_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (wishlistCount > 0) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = AppStrings.get(lang, "wishlist"),
                        tint = if (wishlistCount > 0) KiranaOrange else KiranaEmeraldDark,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FirstThreeFreeDeliveryBanner(lang: AppLanguage, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(KiranaEmerald, KiranaEmeraldDark)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.LocalShipping,
                            contentDescription = "Free Delivery",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.get(lang, "free_3_banner"),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.HI) {
                            "उसके बाद ₹500+ के ऑर्डर पर मुफ़्त डिलीवरी"
                        } else {
                            "Thereafter FREE on ₹500+ • ₹40 below ₹500"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
fun GroceryProductCard(
    product: ProductItem,
    lang: AppLanguage,
    cartQuantity: Int,
    isWishlisted: Boolean,
    onCardClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddClick: () -> Unit,
    onDecrementClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val discountAmount = PricingAndDeliveryEngine.calculateDiscountAmount(product.mrp, product.sellingPrice)
    val discountPercent = PricingAndDeliveryEngine.calculateDiscountPercent(product.mrp, product.sellingPrice)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCardClick)
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(KiranaEmeraldLight.copy(alpha = 0.45f))
            ) {
                ProductPhoto(
                    imageKey = product.imageKeys.firstOrNull(),
                    contentDescription = product.localizedName(lang),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Small orange discount banner in upper-left corner
                if (discountPercent > 0) {
                    Surface(
                        color = KiranaOrange,
                        shape = RoundedCornerShape(bottomEnd = 10.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)) {
                            Text(
                                text = "$discountPercent% ${AppStrings.get(lang, "off")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${AppStrings.get(lang, "save")} ${PricingAndDeliveryEngine.formatRupees(discountAmount)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color.White
                            )
                        }
                    }
                }

                // Wishlist heart button top-right
                IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(36.dp)
                        .padding(4.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = AppStrings.get(lang, "wishlist"),
                                tint = if (isWishlisted) KiranaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Surface(
                    color = KiranaEmeraldLight,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = product.weightLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = KiranaEmeraldDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = product.localizedName(lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = PricingAndDeliveryEngine.formatRupees(product.sellingPrice),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        if (product.mrp > product.sellingPrice) {
                            Text(
                                text = PricingAndDeliveryEngine.formatRupees(product.mrp),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (product.stock <= 0) {
                        Text(
                            text = AppStrings.get(lang, "out_of_stock"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (cartQuantity == 0) {
                        OutlinedButton(
                            onClick = onAddClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, KiranaEmerald),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("add_to_cart_${product.id}")
                        ) {
                            Text(
                                text = AppStrings.get(lang, "add"),
                                style = MaterialTheme.typography.labelMedium,
                                color = KiranaEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Surface(
                            color = KiranaEmerald,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable(onClick = onDecrementClick)
                                        .padding(2.dp)
                                )
                                Text(
                                    text = "$cartQuantity",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Increase quantity",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable(onClick = onAddClick)
                                        .padding(2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    label: String = "Sign in with Google",
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            if (context !is Activity) {
                onAuthError("Activity context required for Google Sign-In")
                return@Button
            }
            isLoading = true
            AuthManager.onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        },
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(50.dp)
            .testTag("google_sign_in_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(label, style = MaterialTheme.typography.titleSmall, color = Color.White)
        }
    }
}
