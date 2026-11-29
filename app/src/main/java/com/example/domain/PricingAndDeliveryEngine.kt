package com.example.domain

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class DeliveryChargeBreakdown(
    val subtotalAfterItemDiscounts: Double,
    val couponDiscount: Double,
    val deliveryCharge: Double,
    val grandTotal: Double,
    val isFreeDelivery: Boolean,
    val isFirstThreeOrdersBenefit: Boolean,
    val remainingForFreeDelivery: Double,
    val customerOrderIndex: Int
)

object PricingAndDeliveryEngine {

    const val UDAIPURA_LAT = 23.0764
    const val UDAIPURA_LNG = 78.5042
    const val DEFAULT_SERVICE_RADIUS_KM = 10.0
    const val OUT_OF_AREA_MESSAGE_EN = "Sorry! We currently deliver only within 10 km of Udaipura."
    const val OUT_OF_AREA_MESSAGE_HI = "क्षमा करें! हम वर्तमान में केवल उदयपुरा के 10 किमी के दायरे में ही डिलीवरी करते हैं।"

    val udaipuraLocalities = listOf(
        UdaipuraLocality("Udaipura Main Market (464770)", "उदयपुरा मेन मार्केट (464770)", 23.0764, 78.5042, true),
        UdaipuraLocality("Station Road, Udaipura", "स्टेशन रोड, उदयपुरा", 23.0790, 78.5075, true),
        UdaipuraLocality("Bus Stand Colony, Udaipura", "बस स्टैंड कॉलोनी, उदयपुरा", 23.0748, 78.5020, true),
        UdaipuraLocality("Gayatri Nagar, Udaipura", "गायत्री नगर, उदयपुरा", 23.0815, 78.4995, true),
        UdaipuraLocality("Khamariya Village (4 km)", "खमरिया ग्राम (4 किमी)", 23.0980, 78.5250, true),
        UdaipuraLocality("Chhater Road (6.5 km)", "छतेर रोड (6.5 किमी)", 23.1180, 78.5380, true),
        UdaipuraLocality("Deori Kala (8.2 km)", "देवरी कला (8.2 किमी)", 23.0250, 78.5520, true),
        UdaipuraLocality("Patan Bujurg (9.1 km)", "पाटन बुजुर्ग (9.1 किमी)", 23.1420, 78.4580, true),
        UdaipuraLocality("Bareli Town (Outside 10 km)", "बरेली शहर (10 किमी से बाहर)", 23.0050, 78.2340, false),
        UdaipuraLocality("Raisen / Bhopal (Outside 10 km)", "रायसेन / भोपाल (10 किमी से बाहर)", 23.3315, 77.7897, false)
    )

    fun calculateDiscountAmount(mrp: Double, sellingPrice: Double): Double {
        if (mrp <= 0.0 || sellingPrice >= mrp) return 0.0
        return ((mrp - sellingPrice) * 100.0).roundToInt() / 100.0
    }

    fun calculateDiscountPercent(mrp: Double, sellingPrice: Double): Int {
        if (mrp <= 0.0 || sellingPrice >= mrp) return 0
        return (((mrp - sellingPrice) / mrp) * 100.0).roundToInt().coerceIn(0, 99)
    }

    fun validateProductPrice(mrp: Double, sellingPrice: Double, allowPriceAboveMrp: Boolean): Boolean {
        if (mrp <= 0.0 || sellingPrice <= 0.0) return false
        return allowPriceAboveMrp || sellingPrice <= mrp
    }

    fun calculateDeliveryBreakdown(
        sellingSubtotal: Double,
        priorOrdersCount: Int,
        config: StoreConfig,
        coupon: CouponConfig? = null
    ): DeliveryChargeBreakdown {
        val safeSubtotal = max(0.0, sellingSubtotal)
        val couponDiscount = if (coupon != null && coupon.active && safeSubtotal >= coupon.minOrderAmount) {
            val raw = (safeSubtotal * coupon.discountPercent) / 100.0
            if (coupon.maxDiscount > 0.0) minOf(raw, coupon.maxDiscount) else raw
        } else {
            0.0
        }
        val netSubtotal = max(0.0, safeSubtotal - couponDiscount)
        val orderIndex = priorOrdersCount + 1
        val isFirstThree = priorOrdersCount < config.freeDeliveryOrderCount

        val deliveryCharge = when {
            safeSubtotal <= 0.0 -> 0.0
            isFirstThree -> 0.0
            netSubtotal >= config.freeDeliveryThreshold -> 0.0
            else -> config.standardDeliveryFee
        }

        val remainingForFree = if (isFirstThree || netSubtotal >= config.freeDeliveryThreshold) {
            0.0
        } else {
            max(0.0, config.freeDeliveryThreshold - netSubtotal)
        }

        return DeliveryChargeBreakdown(
            subtotalAfterItemDiscounts = safeSubtotal,
            couponDiscount = couponDiscount,
            deliveryCharge = deliveryCharge,
            grandTotal = netSubtotal + deliveryCharge,
            isFreeDelivery = deliveryCharge == 0.0 && safeSubtotal > 0.0,
            isFirstThreeOrdersBenefit = isFirstThree,
            remainingForFreeDelivery = remainingForFree,
            customerOrderIndex = orderIndex
        )
    }

    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return ((earthRadiusKm * c) * 100.0).roundToInt() / 100.0
    }

    fun isWithinServiceArea(
        lat: Double,
        lng: Double,
        config: StoreConfig = StoreConfig()
    ): Pair<Boolean, Double> {
        val distance = calculateDistanceKm(config.storeLat, config.storeLng, lat, lng)
        return (distance <= config.serviceRadiusKm) to distance
    }

    fun isValidIndianMobile(mobile: String): Boolean {
        return mobile.trim().matches(Regex("^[6-9][0-9]{9}$"))
    }

    fun generateUniqueOrderNumber(nowMillis: Long = System.currentTimeMillis()): String {
        val datePart = SimpleDateFormat("yyMMdd", Locale.US).format(Date(nowMillis))
        val suffix = Random.nextInt(1000, 9999)
        return "AK-$datePart-$suffix"
    }

    fun formatRupees(amount: Double): String {
        val rounded = amount.roundToInt()
        return if (kotlin.math.abs(amount - rounded) < 0.01) {
            "₹$rounded"
        } else {
            "₹${String.format(Locale.US, "%.2f", amount)}"
        }
    }
}
