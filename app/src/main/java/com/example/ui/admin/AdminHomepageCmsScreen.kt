package com.example.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.AppLanguage
import com.example.domain.BannerConfig
import com.example.domain.CategoryItem
import com.example.domain.CouponConfig
import com.example.domain.HomepageConfig
import com.example.domain.HomepageSectionConfig
import com.example.domain.ProductItem
import com.example.domain.SectionType
import com.example.ui.components.ProductPhoto
import com.example.ui.customer.CustomerHomeScreen
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldDark
import com.example.ui.theme.KiranaOrange
import com.example.util.ImageStorageHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomepageCmsScreen(
    draftHomepage: HomepageConfig,
    categories: List<CategoryItem>,
    allProducts: List<ProductItem>,
    onUpdateDraft: (HomepageConfig) -> Unit,
    onMoveSection: (index: Int, direction: Int) -> Unit,
    onSaveDraft: () -> Unit,
    onPublish: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingSection by remember { mutableStateOf<HomepageSectionConfig?>(null) }
    var addingNewSection by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<BannerConfig?>(null) }
    var addingNewBanner by remember { mutableStateOf(false) }
    var addingNewCoupon by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }
    var previewLang by remember { mutableStateOf(AppLanguage.EN) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Action Bar: Draft, Preview, Publish
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Homepage CMS Control", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Customize sections, order (drag or arrows), bilingual titles, products, and scheduled banners without code.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onSaveDraft, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save Draft", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(onClick = { showPreview = true }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Preview", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = onPublish,
                            colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Publish, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Publish", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Banners Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Promotional Banners (${draftHomepage.banners.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { addingNewBanner = true }) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Banner")
                }
            }
        }

        itemsIndexed(draftHomepage.banners, key = { _, b -> b.id }) { idx, banner ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductPhoto(
                        imageKey = banner.imageKey,
                        contentDescription = banner.titleEn,
                        modifier = Modifier.size(68.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(banner.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(banner.subtitleEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        Text("Link: ${banner.targetType} -> ${banner.targetValue}", style = MaterialTheme.typography.labelSmall, color = KiranaEmeraldDark)
                    }
                    Switch(
                        checked = banner.active,
                        onCheckedChange = { checked ->
                            val updated = draftHomepage.banners.toMutableList()
                            updated[idx] = banner.copy(active = checked)
                            onUpdateDraft(draftHomepage.copy(banners = updated))
                        }
                    )
                    IconButton(onClick = { editingBanner = banner }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Banner")
                    }
                    IconButton(onClick = {
                        val updated = draftHomepage.banners.filterNot { it.id == banner.id }
                        onUpdateDraft(draftHomepage.copy(banners = updated))
                    }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Banner", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Sections Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Homepage Sections (${draftHomepage.sections.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(
                    onClick = { addingNewSection = true },
                    colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Section", color = Color.White)
                }
            }
        }

        itemsIndexed(draftHomepage.sections, key = { _, s -> s.id }) { index, section ->
            var dragOffsetY by remember { mutableFloatStateOf(0f) }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (section.visible && section.enabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .graphicsLayer { translationY = dragOffsetY }
                    .pointerInput(section.id, draftHomepage.sections.size) {
                        detectDragGesturesAfterLongPress(
                            onDragEnd = {
                                if (dragOffsetY > 60f) onMoveSection(index, 1)
                                else if (dragOffsetY < -60f) onMoveSection(index, -1)
                                dragOffsetY = 0f
                            },
                            onDragCancel = { dragOffsetY = 0f },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragOffsetY += dragAmount.y
                            }
                        )
                    }
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DragHandle, contentDescription = "Drag to reorder", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${index + 1}. ${section.titleEn}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${section.titleHi} • Type: ${section.type} • Max: ${section.maxItems}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onMoveSection(index, -1) }, enabled = index > 0) {
                            Icon(Icons.Filled.ArrowUpward, contentDescription = "Move Up")
                        }
                        IconButton(onClick = { onMoveSection(index, 1) }, enabled = index < draftHomepage.sections.lastIndex) {
                            Icon(Icons.Filled.ArrowDownward, contentDescription = "Move Down")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Visible", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(4.dp))
                            Switch(
                                checked = section.visible,
                                onCheckedChange = { vis ->
                                    val list = draftHomepage.sections.toMutableList()
                                    list[index] = section.copy(visible = vis)
                                    onUpdateDraft(draftHomepage.copy(sections = list))
                                }
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Enabled", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(4.dp))
                            Switch(
                                checked = section.enabled,
                                onCheckedChange = { en ->
                                    val list = draftHomepage.sections.toMutableList()
                                    list[index] = section.copy(enabled = en)
                                    onUpdateDraft(draftHomepage.copy(sections = list))
                                }
                            )
                        }
                        Row {
                            IconButton(onClick = { editingSection = section }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Section")
                            }
                            IconButton(onClick = {
                                val list = draftHomepage.sections.filterNot { it.id == section.id }
                                    .mapIndexed { idx, s -> s.copy(displayOrder = idx + 1) }
                                onUpdateDraft(draftHomepage.copy(sections = list))
                            }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete Section", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Promo Coupons Header & List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Promo Coupons (${draftHomepage.coupons.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { addingNewCoupon = true }) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Coupon")
                }
            }
        }

        itemsIndexed(draftHomepage.coupons, key = { idx, c -> "${c.code}_$idx" }) { idx, coupon ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(coupon.code, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = KiranaEmeraldDark)
                        Text(
                            "${coupon.discountPercent}% OFF (Max ₹${coupon.maxDiscount.toInt()}) • Min ₹${coupon.minOrderAmount.toInt()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = coupon.active,
                        onCheckedChange = { active ->
                            val list = draftHomepage.coupons.toMutableList()
                            list[idx] = coupon.copy(active = active)
                            onUpdateDraft(draftHomepage.copy(coupons = list))
                        }
                    )
                    IconButton(onClick = {
                        val list = draftHomepage.coupons.filterIndexed { i, _ -> i != idx }
                        onUpdateDraft(draftHomepage.copy(coupons = list))
                    }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Coupon", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (addingNewSection || editingSection != null) {
        SectionEditorDialog(
            initial = editingSection ?: HomepageSectionConfig(
                id = "sec_custom_${System.currentTimeMillis()}",
                type = SectionType.CUSTOM_COLLECTION.code,
                titleEn = "New Kirana Collection",
                titleHi = "नया किराना संग्रह",
                displayOrder = draftHomepage.sections.size + 1,
                maxItems = 10
            ),
            categories = categories,
            allProducts = allProducts,
            onDismiss = {
                addingNewSection = false
                editingSection = null
            },
            onSave = { saved ->
                val list = draftHomepage.sections.toMutableList()
                val idx = list.indexOfFirst { it.id == saved.id }
                if (idx >= 0) list[idx] = saved else list.add(saved)
                onUpdateDraft(draftHomepage.copy(sections = list.mapIndexed { i, s -> s.copy(displayOrder = i + 1) }))
                addingNewSection = false
                editingSection = null
            }
        )
    }

    if (addingNewBanner || editingBanner != null) {
        val now = System.currentTimeMillis()
        BannerEditorDialog(
            initial = editingBanner ?: BannerConfig(
                id = "banner_${now}",
                titleEn = "Festive Saver Offer",
                titleHi = "त्योहारी बचत ऑफ़र",
                subtitleEn = "Up to 40% OFF on daily essentials",
                subtitleHi = "दैनिक ज़रूरतों पर 40% तक की छूट",
                startDateMillis = now,
                endDateMillis = now + 30L * 86_400_000L
            ),
            categories = categories,
            onDismiss = {
                addingNewBanner = false
                editingBanner = null
            },
            onSave = { saved ->
                val list = draftHomepage.banners.toMutableList()
                val idx = list.indexOfFirst { it.id == saved.id }
                if (idx >= 0) list[idx] = saved else list.add(saved)
                onUpdateDraft(draftHomepage.copy(banners = list))
                addingNewBanner = false
                editingBanner = null
            }
        )
    }

    if (addingNewCoupon) {
        CouponEditorDialog(
            onDismiss = { addingNewCoupon = false },
            onSave = { coupon ->
                val list = draftHomepage.coupons.filterNot { it.code.equals(coupon.code, ignoreCase = true) } + coupon
                onUpdateDraft(draftHomepage.copy(coupons = list))
                addingNewCoupon = false
            }
        )
    }

    if (showPreview) {
        Dialog(
            onDismissRequest = { showPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Live Homepage Preview") },
                        navigationIcon = {
                            IconButton(onClick = { showPreview = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close Preview")
                            }
                        },
                        actions = {
                            TextButton(onClick = {
                                previewLang = if (previewLang == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
                            }) {
                                Text(if (previewLang == AppLanguage.EN) "हिन्दी" else "EN")
                            }
                            Button(
                                onClick = {
                                    onPublish()
                                    showPreview = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
                            ) {
                                Text("Publish", color = Color.White)
                            }
                        }
                    )
                }
            ) { inner ->
                CustomerHomeScreen(
                    lang = previewLang,
                    selectedLocality = "Udaipura Main Market (464770)",
                    homepageConfig = draftHomepage,
                    categories = categories,
                    products = allProducts.filter { !it.hidden },
                    cartItems = emptyList(),
                    wishlistIds = emptySet(),
                    onToggleLanguage = {
                        previewLang = if (previewLang == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
                    },
                    onOpenWishlist = {},
                    onOpenSearch = {},
                    onOpenLocalityPicker = {},
                    onCategoryClick = {},
                    onBannerAction = {},
                    onProductClick = {},
                    onToggleWishlist = {},
                    onAddToCart = {},
                    onDecrementCart = {},
                    modifier = Modifier.padding(inner)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SectionEditorDialog(
    initial: HomepageSectionConfig,
    categories: List<CategoryItem>,
    allProducts: List<ProductItem>,
    onDismiss: () -> Unit,
    onSave: (HomepageSectionConfig) -> Unit
) {
    var titleEn by remember { mutableStateOf(initial.titleEn) }
    var titleHi by remember { mutableStateOf(initial.titleHi) }
    var subtitleEn by remember { mutableStateOf(initial.subtitleEn) }
    var subtitleHi by remember { mutableStateOf(initial.subtitleHi) }
    var selectedType by remember { mutableStateOf(initial.type) }
    var maxItems by remember { mutableStateOf(initial.maxItems.toString()) }
    var categoryFilter by remember { mutableStateOf(initial.categoryFilter) }
    var selectedProductIds by remember { mutableStateOf(initial.productIds.toSet()) }
    var productSearch by remember { mutableStateOf("") }
    var typeExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure Homepage Section") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) {
                    OutlinedTextField(
                        value = selectedType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Section Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        SectionType.entries.forEach { t ->
                            DropdownMenuItem(
                                text = { Text("${t.defaultEn} (${t.code})") },
                                onClick = {
                                    selectedType = t.code
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Title (Hindi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitleEn, onValueChange = { subtitleEn = it }, label = { Text("Subtitle (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitleHi, onValueChange = { subtitleHi = it }, label = { Text("Subtitle (Hindi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = maxItems, onValueChange = { maxItems = it.filter { c -> c.isDigit() } }, label = { Text("Max Products Displayed") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Filter by Category (optional):", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { categoryFilter = "" }) { Text(if (categoryFilter.isBlank()) "[All]" else "All") }
                    categories.take(3).forEach { cat ->
                        TextButton(onClick = { categoryFilter = cat.id }) {
                            Text(if (categoryFilter == cat.id) "[${cat.nameEn.take(10)}]" else cat.nameEn.take(10))
                        }
                    }
                }

                Text("Pick Specific Products (${selectedProductIds.size} selected):", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(
                    value = productSearch,
                    onValueChange = { productSearch = it },
                    placeholder = { Text("Search products to pin...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val candidates = remember(productSearch, allProducts) {
                    val q = productSearch.trim().lowercase()
                    allProducts.filter { q.isBlank() || it.nameEn.lowercase().contains(q) }.take(12)
                }
                candidates.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = selectedProductIds.contains(p.id),
                            onCheckedChange = { chk ->
                                selectedProductIds = if (chk) selectedProductIds + p.id else selectedProductIds - p.id
                            }
                        )
                        Text(p.nameEn, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            type = selectedType,
                            titleEn = titleEn.trim().ifBlank { "Custom Collection" },
                            titleHi = titleHi.trim().ifBlank { titleEn },
                            subtitleEn = subtitleEn.trim(),
                            subtitleHi = subtitleHi.trim(),
                            maxItems = maxItems.toIntOrNull()?.coerceIn(1, 50) ?: 10,
                            categoryFilter = categoryFilter,
                            productIds = selectedProductIds.toList()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
            ) {
                Text("Save Section", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun BannerEditorDialog(
    initial: BannerConfig,
    categories: List<CategoryItem>,
    onDismiss: () -> Unit,
    onSave: (BannerConfig) -> Unit
) {
    val context = LocalContext.current
    var titleEn by remember { mutableStateOf(initial.titleEn) }
    var titleHi by remember { mutableStateOf(initial.titleHi) }
    var subtitleEn by remember { mutableStateOf(initial.subtitleEn) }
    var subtitleHi by remember { mutableStateOf(initial.subtitleHi) }
    var ctaTextEn by remember { mutableStateOf(initial.ctaTextEn) }
    var ctaTextHi by remember { mutableStateOf(initial.ctaTextHi) }
    var imageKey by remember { mutableStateOf(initial.imageKey) }
    var targetType by remember { mutableStateOf(initial.targetType) }
    var targetValue by remember { mutableStateOf(initial.targetValue) }
    var durationDays by remember { mutableStateOf("30") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = ImageStorageHelper.persistPickedImage(context, uri)
            if (savedPath != null) imageKey = savedPath
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure Promotional Banner") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProductPhoto(
                    imageKey = imageKey,
                    contentDescription = titleEn,
                    modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload Mobile Banner Image")
                }
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (EN)") }, singleLine = true)
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Title (HI)") }, singleLine = true)
                OutlinedTextField(value = subtitleEn, onValueChange = { subtitleEn = it }, label = { Text("Subtitle (EN)") }, singleLine = true)
                OutlinedTextField(value = subtitleHi, onValueChange = { subtitleHi = it }, label = { Text("Subtitle (HI)") }, singleLine = true)
                OutlinedTextField(value = ctaTextEn, onValueChange = { ctaTextEn = it }, label = { Text("Button Text (EN)") }, singleLine = true)
                OutlinedTextField(value = ctaTextHi, onValueChange = { ctaTextHi = it }, label = { Text("Button Text (HI)") }, singleLine = true)
                OutlinedTextField(value = targetType, onValueChange = { targetType = it.uppercase() }, label = { Text("Target Type (CATEGORY / SECTION / SEARCH)") }, singleLine = true)
                OutlinedTextField(value = targetValue, onValueChange = { targetValue = it }, label = { Text("Destination Link / Category ID") }, singleLine = true)
                OutlinedTextField(value = durationDays, onValueChange = { durationDays = it.filter { c -> c.isDigit() } }, label = { Text("Schedule Active Days") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val now = System.currentTimeMillis()
                    val days = durationDays.toLongOrNull()?.coerceAtLeast(1L) ?: 30L
                    onSave(
                        initial.copy(
                            titleEn = titleEn.trim(),
                            titleHi = titleHi.trim(),
                            subtitleEn = subtitleEn.trim(),
                            subtitleHi = subtitleHi.trim(),
                            ctaTextEn = ctaTextEn.trim().ifBlank { "Shop Now" },
                            ctaTextHi = ctaTextHi.trim().ifBlank { "अभी खरीदें" },
                            imageKey = imageKey,
                            targetType = targetType,
                            targetValue = targetValue.ifBlank { categories.firstOrNull()?.id ?: "" },
                            startDateMillis = now - 3600_000L,
                            endDateMillis = now + days * 86_400_000L,
                            active = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
            ) {
                Text("Save Banner", color = Color.White)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CouponEditorDialog(
    onDismiss: () -> Unit,
    onSave: (CouponConfig) -> Unit
) {
    var code by remember { mutableStateOf("GMART10") }
    var titleEn by remember { mutableStateOf("10% OFF on Groceries") }
    var titleHi by remember { mutableStateOf("किराने पर 10% की छूट") }
    var percent by remember { mutableStateOf("10") }
    var maxDiscount by remember { mutableStateOf("100") }
    var minOrder by remember { mutableStateOf("299") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Promo Coupon") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(20) }, label = { Text("Coupon Code") }, singleLine = true)
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (EN)") }, singleLine = true)
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Title (HI)") }, singleLine = true)
                OutlinedTextField(value = percent, onValueChange = { percent = it.filter { c -> c.isDigit() } }, label = { Text("Discount %") }, singleLine = true)
                OutlinedTextField(value = maxDiscount, onValueChange = { maxDiscount = it.filter { c -> c.isDigit() } }, label = { Text("Max Discount (₹)") }, singleLine = true)
                OutlinedTextField(value = minOrder, onValueChange = { minOrder = it.filter { c -> c.isDigit() } }, label = { Text("Minimum Order (₹)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = code.trim().uppercase()
                    if (clean.isNotBlank()) {
                        onSave(
                            CouponConfig(
                                code = clean,
                                titleEn = titleEn.trim(),
                                titleHi = titleHi.trim(),
                                discountPercent = (percent.toIntOrNull() ?: 10).coerceIn(1, 80),
                                maxDiscount = maxDiscount.toDoubleOrNull() ?: 100.0,
                                minOrderAmount = minOrder.toDoubleOrNull() ?: 0.0,
                                active = true
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
            ) { Text("Save Coupon", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
