package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CartEntity
import com.example.data.local.CatalogDatabase
import com.example.data.local.CatalogSeeder
import com.example.data.local.WishlistEntity
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.BannerConfig
import com.example.domain.CouponConfig
import com.example.domain.OrderItem
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PricingAndDeliveryEngine
import com.example.domain.StoreConfig
import com.example.util.PdfReceiptGenerator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ApnaKiranaBusinessRulesTest {

    @Test
    fun `catalog seeds over 2000 grocery products across 12 categories with variants`() {
        val categories = CatalogSeeder.defaultCategories
        assertEquals(12, categories.size)

        val products = CatalogSeeder.generate2160Products()
        assertTrue("Expected at least 2000 products, got ${products.size}", products.size >= 2000)
        assertEquals(2160, products.size)

        val byCategory = products.groupBy { it.categoryId }
        assertEquals(12, byCategory.size)
        categories.forEach { cat ->
            val count = byCategory[cat.id]?.size ?: 0
            assertTrue("Category ${cat.nameEn} has $count items", count == 180)
        }

        // Verify valid discounts and variants on sample items
        val sample = CatalogSeeder.entityToDomain(products.first())
        assertTrue(sample.variants.isNotEmpty())
        assertTrue(sample.sellingPrice <= sample.mrp)
    }

    @Test
    fun `discount calculation and invalid price validation work accurately`() {
        // MRP 100, Selling 80 -> Discount 20, Percentage 20%
        assertEquals(20.0, PricingAndDeliveryEngine.calculateDiscountAmount(100.0, 80.0), 0.01)
        assertEquals(20, PricingAndDeliveryEngine.calculateDiscountPercent(100.0, 80.0))

        // Selling price higher than MRP blocked unless admin override allowed
        assertFalse(PricingAndDeliveryEngine.validateProductPrice(mrp = 100.0, sellingPrice = 120.0, allowPriceAboveMrp = false))
        assertTrue(PricingAndDeliveryEngine.validateProductPrice(mrp = 100.0, sellingPrice = 120.0, allowPriceAboveMrp = true))
        assertTrue(PricingAndDeliveryEngine.validateProductPrice(mrp = 100.0, sellingPrice = 80.0, allowPriceAboveMrp = false))
    }

    @Test
    fun `exact delivery policy applies first 3 free then 500 threshold`() {
        val config = StoreConfig()

        // Orders 1, 2, 3: ₹300 cart -> FREE delivery
        for (prior in 0..2) {
            val b = PricingAndDeliveryEngine.calculateDeliveryBreakdown(
                sellingSubtotal = 300.0,
                priorOrdersCount = prior,
                config = config
            )
            assertEquals(0.0, b.deliveryCharge, 0.01)
            assertEquals(300.0, b.grandTotal, 0.01)
            assertTrue(b.isFirstThreeOrdersBenefit)
            assertTrue(b.isFreeDelivery)
        }

        // Order 4 (prior == 3): ₹400 cart -> ₹40 delivery, ₹100 remaining for free delivery
        val fourthBelow500 = PricingAndDeliveryEngine.calculateDeliveryBreakdown(
            sellingSubtotal = 400.0,
            priorOrdersCount = 3,
            config = config
        )
        assertEquals(40.0, fourthBelow500.deliveryCharge, 0.01)
        assertEquals(440.0, fourthBelow500.grandTotal, 0.01)
        assertEquals(100.0, fourthBelow500.remainingForFreeDelivery, 0.01)
        assertFalse(fourthBelow500.isFreeDelivery)

        // Order 4 (prior == 3): ₹500 cart -> FREE delivery
        val fourthAt500 = PricingAndDeliveryEngine.calculateDeliveryBreakdown(
            sellingSubtotal = 500.0,
            priorOrdersCount = 3,
            config = config
        )
        assertEquals(0.0, fourthAt500.deliveryCharge, 0.01)
        assertEquals(500.0, fourthAt500.grandTotal, 0.01)
        assertTrue(fourthAt500.isFreeDelivery)

        // Admin changes policy -> ₹600 threshold, ₹50 fee
        val customConfig = config.copy(freeDeliveryThreshold = 600.0, standardDeliveryFee = 50.0)
        val customBreakdown = PricingAndDeliveryEngine.calculateDeliveryBreakdown(
            sellingSubtotal = 550.0,
            priorOrdersCount = 3,
            config = customConfig
        )
        assertEquals(50.0, customBreakdown.deliveryCharge, 0.01)
        assertEquals(600.0, customBreakdown.grandTotal, 0.01)
    }

    @Test
    fun `udaipura 10km radius validation accepts local and rejects out of area`() {
        val config = StoreConfig()

        val (insideUdaipura, distInside) = PricingAndDeliveryEngine.isWithinServiceArea(23.0764, 78.5042, config)
        assertTrue(insideUdaipura)
        assertTrue(distInside <= 10.0)

        val (insideKhamariya, distKhamariya) = PricingAndDeliveryEngine.isWithinServiceArea(23.0980, 78.5250, config)
        assertTrue(insideKhamariya)
        assertTrue(distKhamariya <= 10.0)

        val (outsideBareli, distBareli) = PricingAndDeliveryEngine.isWithinServiceArea(23.0050, 78.2340, config)
        assertFalse(outsideBareli)
        assertTrue(distBareli > 10.0)
    }

    @Test
    fun `unique order number format and indian mobile validation`() {
        val o1 = PricingAndDeliveryEngine.generateUniqueOrderNumber()
        assertTrue(o1.startsWith("AK-"))
        assertTrue(PricingAndDeliveryEngine.isValidIndianMobile("9876543210"))
        assertFalse(PricingAndDeliveryEngine.isValidIndianMobile("1234567890"))
        assertFalse(PricingAndDeliveryEngine.isValidIndianMobile("98765"))
    }

    @Test
    fun `pdf receipt generator creates non-empty valid pdf matching totals`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val order = OrderRecord(
            id = "ord_test_1",
            orderNumber = "AK-261129-4821",
            customerName = "Ramesh Patel",
            mobileNumber = "9876543210",
            fullAddress = "Ward 4, Near Bus Stand",
            locality = "Udaipura Main Market (464770)",
            landmark = "Bus Stand",
            items = listOf(
                OrderItem(
                    productId = "p1",
                    productName = "Ashirvaad Whole Wheat Atta",
                    variantLabel = "5 kg",
                    quantity = 1,
                    mrp = 280.0,
                    sellingPrice = 240.0,
                    discountAmount = 40.0,
                    lineTotalMrp = 280.0,
                    lineTotalSelling = 240.0,
                    lineTotalDiscount = 40.0
                )
            ),
            totalMrp = 280.0,
            totalDiscount = 40.0,
            deliveryCharge = 0.0,
            grandTotal = 240.0,
            paymentMethod = "COD",
            status = OrderStatus.ORDER_PLACED.code
        )
        val summary = PdfReceiptGenerator.buildReceiptSummaryLines(order).joinToString("\n")
        assertTrue(summary.contains("AK-261129-4821"))
        assertTrue(summary.contains("Total MRP: ₹280"))
        assertTrue(summary.contains("Total Product Discount: -₹40"))
        assertTrue(summary.contains("Delivery Charge: FREE"))
        assertTrue(summary.contains("Grand Total Payable (COD): ₹240"))

        val pdfFile = PdfReceiptGenerator.generateReceiptPdf(context, order)
        assertTrue(pdfFile.exists())
        assertTrue(pdfFile.length() > 300L)
        val header = pdfFile.readBytes().take(4).toByteArray().decodeToString()
        assertEquals("%PDF", header)
    }

    @Test
    fun `room guest cart wishlist and bilingual strings work offline without login`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CatalogDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.productDao()
            val sampleEntities = CatalogSeeder.generate2160Products().take(10)
            dao.insertAll(sampleEntities)
            assertEquals(10, dao.getProductCount())

            val p = sampleEntities.first()
            dao.addToWishlist(WishlistEntity(p.id, 1000L))
            assertEquals(1, dao.observeWishlist().first().size)

            dao.upsertCartItem(CartEntity(p.id, p.weightLabel, p.mrp, p.sellingPrice, 2))
            val cart = dao.observeCart().first()
            assertEquals(1, cart.size)
            assertEquals(2, cart.first().quantity)

            assertEquals("Enjoy FREE DELIVERY on your First 3 Orders!", AppStrings.get(AppLanguage.EN, "free_3_banner"))
            assertTrue(AppStrings.get(AppLanguage.HI, "free_3_banner").contains("मुफ़्त डिलीवरी"))
        } finally {
            db.close()
        }
    }

    @Test
    fun `homepage cms config supports reordering hiding and coupon application`() {
        val defaultHome = CatalogSeeder.defaultHomepageConfig()
        assertTrue(defaultHome.sections.size >= 10)

        // Hide section and reorder
        val modified = defaultHome.sections.mapIndexed { index, s ->
            if (index == 0) s.copy(visible = false, displayOrder = 2)
            else if (index == 1) s.copy(displayOrder = 1)
            else s
        }.filter { it.visible && it.enabled }.sortedBy { it.displayOrder }

        assertFalse(modified.any { it.id == defaultHome.sections.first().id })
        assertEquals(defaultHome.sections[1].id, modified.first().id)

        // Coupon discount with delivery check
        val coupon = CouponConfig(code = "KIRANA10", discountPercent = 10, maxDiscount = 100.0, minOrderAmount = 200.0, active = true)
        val withCoupon = PricingAndDeliveryEngine.calculateDeliveryBreakdown(
            sellingSubtotal = 520.0,
            priorOrdersCount = 3,
            config = StoreConfig(),
            coupon = coupon
        )
        assertEquals(52.0, withCoupon.couponDiscount, 0.01)
        // Net subtotal = 520 - 52 = 468 (< 500) so ₹40 delivery applies on 4th order
        assertEquals(40.0, withCoupon.deliveryCharge, 0.01)
        assertEquals(508.0, withCoupon.grandTotal, 0.01)

        // Banner active schedule window
        val now = System.currentTimeMillis()
        val activeBanner = BannerConfig(id = "b1", titleEn = "Live", startDateMillis = now - 1000, endDateMillis = now + 10000, active = true)
        assertTrue(activeBanner.active && now in activeBanner.startDateMillis..activeBanner.endDateMillis)
    }
}
