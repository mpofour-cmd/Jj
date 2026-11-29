package com.example.domain

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage { EN, HI }

enum class AppPortal { CUSTOMER, ADMIN, DELIVERY }

enum class OrderStatus(val code: String, val labelEn: String, val labelHi: String) {
    ORDER_PLACED("ORDER_PLACED", "Order Placed", "ऑर्डर हो गया"),
    PENDING_CONFIRMATION("PENDING_CONFIRMATION", "Pending Confirmation", "पुष्टि बाकी"),
    ACCEPTED("ACCEPTED", "Accepted", "स्वीकृत"),
    PACKED("PACKED", "Packed", "पैक हो गया"),
    OUT_FOR_DELIVERY("OUT_FOR_DELIVERY", "Out for Delivery", "डिलीवरी के लिए निकला"),
    DELIVERED("DELIVERED", "Delivered", "डिलीवर हो गया"),
    CANCELLED("CANCELLED", "Cancelled", "रद्द किया गया");

    companion object {
        fun fromCode(raw: String?): OrderStatus =
            entries.firstOrNull { it.code == raw } ?: ORDER_PLACED
    }
}

enum class ProductSortOption {
    POPULARITY,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW,
    DISCOUNT_HIGH_TO_LOW
}

enum class SectionType(val code: String, val defaultEn: String, val defaultHi: String) {
    PROMO_BANNERS("PROMO_BANNERS", "Promotional Banners", "विशेष ऑफ़र बैनर"),
    FIRST_THREE_FREE("FIRST_THREE_FREE", "First 3 Free Deliveries", "पहले 3 ऑर्डर पर मुफ़्त डिलीवरी"),
    SHOP_BY_CATEGORY("SHOP_BY_CATEGORY", "Shop by Category", "श्रेणी के अनुसार खरीदें"),
    BEST_SELLERS("BEST_SELLERS", "Best Sellers", "सबसे ज़्यादा बिकने वाले"),
    SPECIAL_FIFTY_OFF("SPECIAL_FIFTY_OFF", "Special 50% OFF", "स्पेशल 50% की छूट"),
    TODAYS_DEALS("TODAYS_DEALS", "Today's Deals", "आज की डील्स"),
    NEW_ARRIVALS("NEW_ARRIVALS", "New Arrivals", "नए उत्पाद"),
    FEATURED_PRODUCTS("FEATURED_PRODUCTS", "Featured Products", "चुनिंदा उत्पाद"),
    RECENTLY_ADDED("RECENTLY_ADDED", "Recently Added Products", "हाल ही में जोड़े गए"),
    SEASONAL_OFFERS("SEASONAL_OFFERS", "Seasonal Offers", "सीज़नल ऑफ़र"),
    ALL_PRODUCTS("ALL_PRODUCTS", "All Grocery Products", "सभी किराना उत्पाद"),
    CUSTOM_COLLECTION("CUSTOM_COLLECTION", "Custom Collection", "विशेष संग्रह");

    companion object {
        fun fromCode(raw: String?): SectionType =
            entries.firstOrNull { it.code == raw } ?: CUSTOM_COLLECTION
    }
}

@Keep
@IgnoreExtraProperties
data class StoreConfig(
    @DocumentId val id: String = "main",
    val storeName: String = "APNA KIRANA",
    val poweredBy: String = "G MART",
    val locationName: String = "Udaipura, Raisen, Madhya Pradesh, India – 464770",
    val storeLat: Double = 23.0764,
    val storeLng: Double = 78.5042,
    val serviceRadiusKm: Double = 10.0,
    val freeDeliveryOrderCount: Int = 3,
    val freeDeliveryThreshold: Double = 500.0,
    val standardDeliveryFee: Double = 40.0,
    val allowCancelBeforePacked: Boolean = true,
    val lowStockThreshold: Int = 10,
    val supportPhone: String = "+919876543210",
    val supportWhatsapp: String = "919876543210",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryItem(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val imageKey: String = "",
    val displayOrder: Int = 0,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.HI && nameHi.isNotBlank()) nameHi else nameEn
}

@Keep
@IgnoreExtraProperties
data class ProductVariant(
    val label: String = "1 kg",
    val mrp: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val stock: Int = 0
)

@Keep
@IgnoreExtraProperties
data class ProductItem(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val descriptionEn: String = "",
    val descriptionHi: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val imageKeys: List<String> = emptyList(),
    val mrp: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val allowPriceAboveMrp: Boolean = false,
    val weightLabel: String = "1 kg",
    val stock: Int = 0,
    val salesCount: Int = 0,
    val variants: List<ProductVariant> = emptyList(),
    val featured: Boolean = false,
    val bestSeller: Boolean = false,
    val todayDeal: Boolean = false,
    val newArrival: Boolean = false,
    val specialFiftyOff: Boolean = false,
    val hidden: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.HI && nameHi.isNotBlank()) nameHi else nameEn

    fun localizedDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.HI && descriptionHi.isNotBlank()) descriptionHi else descriptionEn
}

@Keep
@IgnoreExtraProperties
data class BannerConfig(
    val id: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val subtitleEn: String = "",
    val subtitleHi: String = "",
    val imageKey: String = "img_banner_fresh_grocery",
    val ctaTextEn: String = "Shop Now",
    val ctaTextHi: String = "अभी खरीदें",
    val targetType: String = "CATEGORY", // CATEGORY, SECTION, SEARCH
    val targetValue: String = "",
    val startDateMillis: Long = 0L,
    val endDateMillis: Long = 0L,
    val active: Boolean = true,
    val bgColorHex: String = "#0C831F"
)

@Keep
@IgnoreExtraProperties
data class HomepageSectionConfig(
    val id: String = "",
    val type: String = SectionType.BEST_SELLERS.code,
    val titleEn: String = "",
    val titleHi: String = "",
    val subtitleEn: String = "",
    val subtitleHi: String = "",
    val visible: Boolean = true,
    val enabled: Boolean = true,
    val displayOrder: Int = 0,
    val maxItems: Int = 10,
    val categoryFilter: String = "",
    val productIds: List<String> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class CouponConfig(
    val code: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val discountPercent: Int = 0,
    val maxDiscount: Double = 0.0,
    val minOrderAmount: Double = 0.0,
    val active: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class HomepageConfig(
    @DocumentId val id: String = "published",
    val banners: List<BannerConfig> = emptyList(),
    val sections: List<HomepageSectionConfig> = emptyList(),
    val coupons: List<CouponConfig> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CartItem(
    val product: ProductItem,
    val variantLabel: String,
    val mrp: Double,
    val sellingPrice: Double,
    val quantity: Int
) {
    val discountPerUnit: Double get() = PricingAndDeliveryEngine.calculateDiscountAmount(mrp, sellingPrice)
    val lineTotalMrp: Double get() = mrp * quantity
    val lineTotalSelling: Double get() = sellingPrice * quantity
    val lineTotalDiscount: Double get() = discountPerUnit * quantity
}

@Keep
@IgnoreExtraProperties
data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val variantLabel: String = "",
    val imageKey: String = "",
    val quantity: Int = 1,
    val mrp: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val discountAmount: Double = 0.0,
    val lineTotalMrp: Double = 0.0,
    val lineTotalSelling: Double = 0.0,
    val lineTotalDiscount: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val customerUid: String = "guest",
    val customerName: String = "",
    val mobileNumber: String = "",
    val fullAddress: String = "",
    val locality: String = "",
    val landmark: String = "",
    val latitude: Double = 23.0764,
    val longitude: Double = 78.5042,
    val distanceKm: Double = 0.0,
    val items: List<OrderItem> = emptyList(),
    val totalMrp: Double = 0.0,
    val totalDiscount: Double = 0.0,
    val couponCode: String? = null,
    val couponDiscount: Double = 0.0,
    val deliveryCharge: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paymentMethod: String = "COD",
    val status: String = OrderStatus.ORDER_PLACED.code,
    val deliveryPartnerUid: String? = null,
    val deliveryPartnerName: String? = null,
    val deliveryPartnerPhone: String? = null,
    val notes: String? = null,
    val customerOrderIndex: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeliveryPartner(
    @DocumentId val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val vehicleNumber: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedAddress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Home",
    val fullName: String = "",
    val mobileNumber: String = "",
    val fullAddress: String = "",
    val locality: String = "",
    val landmark: String = "",
    val latitude: Double = 23.0764,
    val longitude: Double = 78.5042,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val recipientRole: String = "CUSTOMER",
    val recipientUid: String = "",
    val title: String = "",
    val message: String = "",
    val orderId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class UdaipuraLocality(
    val nameEn: String,
    val nameHi: String,
    val lat: Double,
    val lng: Double,
    val isWithinServiceArea: Boolean = true
)

data class SalesAnalyticsSummary(
    val totalSales: Double = 0.0,
    val dailySales: Double = 0.0,
    val weeklySales: Double = 0.0,
    val monthlySales: Double = 0.0,
    val totalOrders: Int = 0,
    val pendingOrders: Int = 0,
    val deliveredOrders: Int = 0,
    val cancelledOrders: Int = 0,
    val totalDiscounts: Double = 0.0,
    val deliveryChargesCollected: Double = 0.0,
    val topProducts: List<Pair<String, Double>> = emptyList()
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
