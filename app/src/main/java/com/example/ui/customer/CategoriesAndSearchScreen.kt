package com.example.ui.customer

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.CartItem
import com.example.domain.CategoryItem
import com.example.domain.ProductItem
import com.example.domain.ProductSortOption
import com.example.ui.components.GroceryProductCard
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldLight

@Composable
fun CategoriesAndSearchScreen(
    lang: AppLanguage,
    searchQuery: String,
    selectedCategoryId: String?,
    sortOption: ProductSortOption,
    categories: List<CategoryItem>,
    filteredProducts: List<ProductItem>,
    cartItems: List<CartItem>,
    wishlistIds: Set<String>,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSortOptionSelected: (ProductSortOption) -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onDecrementCart: (ProductItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val cartQtyByProductId = remember(cartItems) {
        cartItems.groupBy { it.product.id }.mapValues { entry -> entry.value.sumOf { it.quantity } }
    }
    var visibleCount by remember(searchQuery, selectedCategoryId, sortOption) { mutableIntStateOf(30) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = if (lang == AppLanguage.HI) "श्रेणियां और खोज" else "Categories & Search",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(AppStrings.get(lang, "search_hint")) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = KiranaEmerald)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input")
                )

                Spacer(Modifier.height(10.dp))
                // Category filter chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { onCategorySelected(null) },
                            label = { Text(if (lang == AppLanguage.HI) "सभी" else "All (${filteredProducts.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KiranaEmerald,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(categories.filter { it.active }, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { onCategorySelected(cat.id) },
                            label = { Text(cat.localizedName(lang)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KiranaEmerald,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                // Sort options
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sortChoices = listOf(
                        ProductSortOption.POPULARITY to (if (lang == AppLanguage.HI) "लोकप्रिय" else "Popular"),
                        ProductSortOption.PRICE_LOW_TO_HIGH to (if (lang == AppLanguage.HI) "कीमत: कम से ज़्यादा" else "Price: Low-High"),
                        ProductSortOption.PRICE_HIGH_TO_LOW to (if (lang == AppLanguage.HI) "कीमत: ज़्यादा से कम" else "Price: High-Low"),
                        ProductSortOption.DISCOUNT_HIGH_TO_LOW to (if (lang == AppLanguage.HI) "अधिकतम छूट" else "Top Discount")
                    )
                    items(sortChoices) { (opt, label) ->
                        FilterChip(
                            selected = sortOption == opt,
                            onClick = { onSortOptionSelected(opt) },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KiranaEmeraldLight,
                                selectedLabelColor = KiranaEmerald
                            )
                        )
                    }
                }
            }
        }

        val itemsToDisplay = filteredProducts.take(visibleCount)
        val rows = itemsToDisplay.chunked(2)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "${filteredProducts.size} ${if (lang == AppLanguage.HI) "किराना उत्पाद मिले" else "products found"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(rows) { pair ->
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
            if (visibleCount < filteredProducts.size) {
                item {
                    androidx.compose.material3.OutlinedButton(
                        onClick = { visibleCount += 30 },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (lang == AppLanguage.HI) "और दिखाएं (${filteredProducts.size - visibleCount} शेष)"
                            else "Show More (${filteredProducts.size - visibleCount} remaining)"
                        )
                    }
                }
            }
        }
    }
}
