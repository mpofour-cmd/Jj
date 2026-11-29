package com.example.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.CategoryItem
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.ProductItem
import com.example.domain.ProductVariant
import com.example.ui.components.ProductPhoto
import com.example.ui.theme.KiranaEmerald
import com.example.ui.theme.KiranaEmeraldLight
import com.example.util.ImageStorageHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductEditorDialog(
    initial: ProductItem?,
    categories: List<CategoryItem>,
    onDismiss: () -> Unit,
    onSave: (product: ProductItem, isNew: Boolean) -> Unit
) {
    val context = LocalContext.current
    val isNew = initial == null
    val defaultCat = categories.firstOrNull() ?: CategoryItem("cat_other", "Other Grocery Items", "अन्य किराना सामान")

    var nameEn by remember { mutableStateOf(initial?.nameEn ?: "") }
    var nameHi by remember { mutableStateOf(initial?.nameHi ?: "") }
    var descEn by remember { mutableStateOf(initial?.descriptionEn ?: "") }
    var descHi by remember { mutableStateOf(initial?.descriptionHi ?: "") }
    var selectedCategory by remember {
        mutableStateOf(categories.firstOrNull { it.id == initial?.categoryId } ?: defaultCat)
    }
    var catExpanded by remember { mutableStateOf(false) }

    var mrpText by remember { mutableStateOf(initial?.mrp?.toInt()?.toString() ?: "100") }
    var priceText by remember { mutableStateOf(initial?.sellingPrice?.toInt()?.toString() ?: "80") }
    var allowAboveMrp by remember { mutableStateOf(initial?.allowPriceAboveMrp ?: false) }
    var weightLabel by remember { mutableStateOf(initial?.weightLabel ?: "1 kg") }
    var stockText by remember { mutableStateOf(initial?.stock?.toString() ?: "25") }
    var imageKeys by remember { mutableStateOf(initial?.imageKeys ?: listOf(defaultCat.imageKey)) }

    var featured by remember { mutableStateOf(initial?.featured ?: false) }
    var bestSeller by remember { mutableStateOf(initial?.bestSeller ?: false) }
    var todayDeal by remember { mutableStateOf(initial?.todayDeal ?: false) }
    var newArrival by remember { mutableStateOf(initial?.newArrival ?: true) }
    var fiftyOff by remember { mutableStateOf(initial?.specialFiftyOff ?: false) }
    var hidden by remember { mutableStateOf(initial?.hidden ?: false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val mrpVal = mrpText.toDoubleOrNull() ?: 0.0
    val sellingVal = priceText.toDoubleOrNull() ?: 0.0
    val calcDiscountAmt = PricingAndDeliveryEngine.calculateDiscountAmount(mrpVal, sellingVal)
    val calcDiscountPct = PricingAndDeliveryEngine.calculateDiscountPercent(mrpVal, sellingVal)

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val savedPaths = uris.mapNotNull { ImageStorageHelper.persistPickedImage(context, it) }
            if (savedPaths.isNotEmpty()) {
                imageKeys = savedPaths.take(5)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add New Grocery Product" else "Edit Product") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Up to 5 photos
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(imageKeys) { img ->
                        ProductPhoto(
                            imageKey = img,
                            contentDescription = nameEn,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pick 1–5 Product Photos (${imageKeys.size}/5)")
                }

                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Product Name (English) *") }, singleLine = true)
                OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text("Product Name (Hindi)") }, singleLine = true)

                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                    OutlinedTextField(
                        value = selectedCategory.nameEn,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.nameEn) },
                                onClick = {
                                    selectedCategory = cat
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mrpText,
                        onValueChange = { mrpText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("MRP (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Selling (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(color = KiranaEmeraldLight, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Auto Discount: ${PricingAndDeliveryEngine.formatRupees(calcDiscountAmt)} ($calcDiscountPct% OFF)",
                        style = MaterialTheme.typography.labelLarge,
                        color = KiranaEmerald,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = allowAboveMrp, onCheckedChange = { allowAboveMrp = it })
                    Text("Allow selling price above MRP", style = MaterialTheme.typography.bodySmall)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weightLabel, onValueChange = { weightLabel = it }, label = { Text("Weight (e.g. 1 kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { c -> c.isDigit() } },
                        label = { Text("Stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text("Description (EN)") }, minLines = 2)
                OutlinedTextField(value = descHi, onValueChange = { descHi = it }, label = { Text("Description (HI)") }, minLines = 2)

                // Flags
                FlagRow("Best Seller", bestSeller) { bestSeller = it }
                FlagRow("Featured Product", featured) { featured = it }
                FlagRow("Special 50% OFF", fiftyOff) { fiftyOff = it }
                FlagRow("Today's Deal", todayDeal) { todayDeal = it }
                FlagRow("New Arrival", newArrival) { newArrival = it }
                FlagRow("Hide Product from Store", hidden) { hidden = it }

                if (validationError != null) {
                    Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameEn.trim().length < 2) {
                        validationError = "Enter a valid product name."
                        return@Button
                    }
                    if (!PricingAndDeliveryEngine.validateProductPrice(mrpVal, sellingVal, allowAboveMrp)) {
                        validationError = "Selling price cannot exceed MRP unless explicitly allowed."
                        return@Button
                    }
                    val stockVal = stockText.toIntOrNull() ?: 0
                    val variants = initial?.variants?.ifEmpty { null } ?: listOf(
                        ProductVariant("500 g", (mrpVal * 0.55).toInt().toDouble(), (sellingVal * 0.55).toInt().toDouble(), stockVal),
                        ProductVariant(weightLabel.ifBlank { "1 kg" }, mrpVal, sellingVal, stockVal),
                        ProductVariant("5 kg", (mrpVal * 4.6).toInt().toDouble(), (sellingVal * 4.6).toInt().toDouble(), stockVal)
                    )
                    onSave(
                        ProductItem(
                            id = initial?.id ?: "",
                            nameEn = nameEn.trim(),
                            nameHi = nameHi.trim().ifBlank { nameEn.trim() },
                            descriptionEn = descEn.trim().ifBlank { "Fresh quality from G MART Udaipura." },
                            descriptionHi = descHi.trim(),
                            categoryId = selectedCategory.id,
                            categoryName = selectedCategory.nameEn,
                            imageKeys = imageKeys,
                            mrp = mrpVal,
                            sellingPrice = sellingVal,
                            allowPriceAboveMrp = allowAboveMrp,
                            weightLabel = weightLabel.ifBlank { "1 kg" },
                            stock = stockVal,
                            salesCount = initial?.salesCount ?: 0,
                            variants = variants,
                            featured = featured,
                            bestSeller = bestSeller,
                            todayDeal = todayDeal,
                            newArrival = newArrival,
                            specialFiftyOff = fiftyOff,
                            hidden = hidden,
                            createdAt = initial?.createdAt
                        ),
                        isNew
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = KiranaEmerald)
            ) {
                Text("Save Product", color = Color.White)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun FlagRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
