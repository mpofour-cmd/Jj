package com.example.ui.customer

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.BannerConfig
import com.example.domain.CartItem
import com.example.domain.CategoryItem
import com.example.domain.HomepageConfig
import com.example.domain.HomepageSectionConfig
import com.example.domain.ProductItem
import com.example.domain.SectionType
import com.example.ui.components.ApnaKiranaBrandHeader
import com.example.ui.components.FirstThreeFreeDeliveryBanner
import com.example.ui.components.GroceryProductCard
import com.example.ui.components.ProductPhoto
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaEmeraldLight
import com.example.ui.theme.KiranaOrange

@Composable
fun CustomerHomeScreen(
    lang: AppLanguage,
    selectedLocality: String,
    homepageConfig: HomepageConfig,
    categories: List<CategoryItem>,
    products: List<ProductItem>,
    cartItems: List<CartItem>,
    wishlistIds: Set<String>,
    onToggleLanguage: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenLocalityPicker: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onBannerAction: (BannerConfig) -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onDecrementCart: (ProductItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val cartQtyByProductId = remember(cartItems) {
        cartItems.groupBy { it.product.id }.mapValues { entry -> entry.value.sumOf { it.quantity } }
    }
    var visibleAllCount by remember { mutableIntStateOf(16) }

    val now = System.currentTimeMillis()
    val activeBanners = remember(homepageConfig.banners, now) {
        homepageConfig.banners.filter { b ->
            b.active &&
                (b.startDateMillis == 0L || now >= b.startDateMillis) &&
                (b.endDateMillis == 0L || now <= b.endDateMillis)
        }
    }

    val activeSections = remember(homepageConfig.sections) {
        homepageConfig.sections
            .filter { it.visible && it.enabled }
            .sortedBy { it.displayOrder }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Logo Header + Wishlist shortcut in upper section
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    ApnaKiranaBrandHeader(
                        lang = lang,
                        wishlistCount = wishlistIds.size,
                        onWishlistClick = onOpenWishlist,
                        onToggleLanguage = onToggleLanguage
                    )

                    // 2. Delivery location bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(KiranaEmeraldLight)
                            .clickable(onClick = onOpenLocalityPicker)
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("delivery_location_bar"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Delivery Location",
                            tint = KiranaEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedLocality,
                                style = MaterialTheme.typography.titleSmall,
                                color = KiranaEmeraldDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = AppStrings.get(lang, "same_day"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Change Location",
                            tint = KiranaEmeraldDark
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // 3. Search Bar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenSearch)
                            .testTag("home_search_bar"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = KiranaEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = AppStrings.get(lang, "search_hint"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Dynamic Sections driven strictly from Database HomepageConfig!
        items(activeSections, key = { it.id }) { section ->
            val sectionType = SectionType.fromCode(section.type)
            val sectionTitle = if (lang == AppLanguage.HI && section.titleHi.isNotBlank()) {
                section.titleHi
            } else {
                section.titleEn.ifBlank { sectionType.defaultEn }
            }
            val sectionSubtitle = if (lang == AppLanguage.HI && section.subtitleHi.isNotBlank()) {
                section.subtitleHi
            } else {
                section.subtitleEn
            }

            when (sectionType) {
                SectionType.PROMO_BANNERS -> {
                    if (activeBanners.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(activeBanners, key = { it.id }) { banner ->
                                PromoBannerCard(
                                    banner = banner,
                                    lang = lang,
                                    onClick = { onBannerAction(banner) }
                                )
                            }
                        }
                    }
                }

                SectionType.FIRST_THREE_FREE -> {
                    FirstThreeFreeDeliveryBanner(
                        lang = lang,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                SectionType.SHOP_BY_CATEGORY -> {
                    val activeCats = categories.filter { it.active }.take(section.maxItems.coerceAtLeast(4))
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SectionHeading(title = sectionTitle, subtitle = sectionSubtitle)
                        Spacer(Modifier.height(10.dp))
                        val rows = activeCats.chunked(3)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { rowCats ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowCats.forEach { cat ->
                                        CategoryTile(
                                            category = cat,
                                            lang = lang,
                                            onClick = { onCategoryClick(cat.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowCats.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                SectionType.ALL_PRODUCTS -> {
                    val itemsToShow = products.take(visibleAllCount)
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SectionHeading(
                            title = sectionTitle,
                            subtitle = "${products.size} ${if (lang == AppLanguage.HI) "उत्पाद उपलब्ध" else "items available"}"
                        )
                        Spacer(Modifier.height(10.dp))
                        val rows = itemsToShow.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { prod ->
                                        GroceryProductCard(
                                            product = prod,
                                            lang = lang,
                                            cartQuantity = cartQtyByProductId[prod.id] ?: 0,
                                            isWishlisted = wishlistIds.contains(prod.id),
                                            onCardClick = { onProductClick(prod) },
                                            onToggleWishlist = { onToggleWishlist(prod.id) },
                                            onAddClick = { onAddToCart(prod) },
                                            onDecrementClick = { onDecrementCart(prod) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        if (visibleAllCount < products.size) {
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { visibleAllCount += 24 },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    if (lang == AppLanguage.HI) "और उत्पाद देखें (${products.size - visibleAllCount} शेष)"
                                    else "Load More Groceries (${products.size - visibleAllCount} more)"
                                )
                            }
                        }
                    }
                }

                else -> {
                    val sectionProducts = resolveSectionProducts(section, sectionType, products)
                    if (sectionProducts.isNotEmpty()) {
                        Column {
                            SectionHeading(
                                title = sectionTitle,
                                subtitle = sectionSubtitle,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(sectionProducts, key = { "${section.id}_${it.id}" }) { prod ->
                                    GroceryProductCard(
                                        product = prod,
                                        lang = lang,
                                        cartQuantity = cartQtyByProductId[prod.id] ?: 0,
                                        isWishlisted = wishlistIds.contains(prod.id),
                                        onCardClick = { onProductClick(prod) },
                                        onToggleWishlist = { onToggleWishlist(prod.id) },
                                        onAddClick = { onAddToCart(prod) },
                                        onDecrementClick = { onDecrementCart(prod) },
                                        modifier = Modifier.width(164.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveSectionProducts(
    section: HomepageSectionConfig,
    type: SectionType,
    allProducts: List<ProductItem>
): List<ProductItem> {
    val limit = section.maxItems.coerceIn(1, 50)
    if (section.productIds.isNotEmpty()) {
        val byId = allProducts.associateBy { it.id }
        val explicit = section.productIds.mapNotNull { byId[it] }
        if (explicit.isNotEmpty()) return explicit.take(limit)
    }
    if (section.categoryFilter.isNotBlank()) {
        return allProducts.filter { it.categoryId == section.categoryFilter }.take(limit)
    }
    return when (type) {
        SectionType.BEST_SELLERS -> allProducts.filter { it.bestSeller }.ifEmpty { allProducts.sortedByDescending { it.salesCount } }
        SectionType.SPECIAL_FIFTY_OFF -> allProducts.filter { it.specialFiftyOff }
        SectionType.TODAYS_DEALS -> allProducts.filter { it.todayDeal }
        SectionType.NEW_ARRIVALS -> allProducts.filter { it.newArrival }
        SectionType.FEATURED_PRODUCTS -> allProducts.filter { it.featured }
        SectionType.RECENTLY_ADDED -> allProducts.reversed()
        SectionType.SEASONAL_OFFERS -> allProducts.filter { it.categoryId == "cat_fruits_veg" || it.todayDeal }
        else -> allProducts
    }.take(limit)
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PromoBannerCard(
    banner: BannerConfig,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val title = if (lang == AppLanguage.HI && banner.titleHi.isNotBlank()) banner.titleHi else banner.titleEn
    val subtitle = if (lang == AppLanguage.HI && banner.subtitleHi.isNotBlank()) banner.subtitleHi else banner.subtitleEn
    val cta = if (lang == AppLanguage.HI && banner.ctaTextHi.isNotBlank()) banner.ctaTextHi else banner.ctaTextEn

    Card(
        modifier = Modifier
            .width(308.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ProductPhoto(
                imageKey = banner.imageKey,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                KiranaEmeraldDark.copy(alpha = 0.92f),
                                KiranaEmerald.copy(alpha = 0.68f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth(0.68f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 2
                    )
                }
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = KiranaOrange),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(cta, style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: CategoryItem,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("category_tile_${category.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(6.dp)
        ) {
            ProductPhoto(
                imageKey = category.imageKey,
                contentDescription = category.localizedName(lang),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = category.localizedName(lang),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
        }
    }
}
