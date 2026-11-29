package com.example.domain

object AppStrings {
    fun get(lang: AppLanguage, key: String): String {
        val hi = lang == AppLanguage.HI
        return when (key) {
            "powered_by" -> if (hi) "जी मार्ट द्वारा संचालित" else "Powered by G MART"
            "delivery_location" -> if (hi) "डिलीवरी: उदयपुरा, रायसेन (464770)" else "Delivery: Udaipura, Raisen (464770)"
            "same_day" -> if (hi) "उसी दिन डिलीवरी • 10 किमी क्षेत्र" else "Same-Day Delivery • 10 km radius"
            "search_hint" -> if (hi) "2,000+ किराना उत्पाद खोजें..." else "Search 2,000+ grocery items..."
            "free_3_banner" -> if (hi) "अपने पहले 3 ऑर्डर पर मुफ़्त डिलीवरी का आनंद लें!" else "Enjoy FREE DELIVERY on your First 3 Orders!"
            "wishlist" -> if (hi) "पसंदीदा" else "Wishlist"
            "nav_home" -> if (hi) "होम" else "Home"
            "nav_categories" -> if (hi) "श्रेणियां" else "Categories"
            "nav_orders" -> if (hi) "ऑर्डर" else "Orders"
            "nav_cart" -> if (hi) "कार्ट" else "Cart"
            "nav_profile" -> if (hi) "प्रोफ़ाइल" else "Profile"
            "add" -> if (hi) "जोड़ें" else "ADD"
            "out_of_stock" -> if (hi) "स्टॉक ख़त्म" else "Out of Stock"
            "off" -> if (hi) "छूट" else "OFF"
            "save" -> if (hi) "बचाएं" else "Save"
            "mrp" -> if (hi) "एमआरपी" else "MRP"
            "total_mrp" -> if (hi) "कुल एमआरपी" else "Total MRP"
            "product_discount" -> if (hi) "उत्पाद छूट" else "Product Discount"
            "delivery_charge" -> if (hi) "डिलीवरी शुल्क" else "Delivery Charge"
            "free" -> if (hi) "मुफ़्त" else "FREE"
            "grand_total" -> if (hi) "कुल देय राशि" else "Grand Total"
            "cod_only" -> if (hi) "केवल कैश ऑन डिलीवरी (COD)" else "Cash on Delivery Only (COD)"
            "place_order" -> if (hi) "COD ऑर्डर कन्फर्म करें" else "Place COD Order"
            "track_order" -> if (hi) "ऑर्डर ट्रैक करें" else "Track Order"
            "reorder" -> if (hi) "फिर से ऑर्डर करें" else "Reorder"
            "cancel_order" -> if (hi) "ऑर्डर रद्द करें" else "Cancel Order"
            "download_receipt" -> if (hi) "PDF रसीद डाउनलोड करें" else "Download PDF Receipt"
            "admin_portal" -> if (hi) "एडमिन डैशबोर्ड" else "Admin Dashboard"
            "delivery_portal" -> if (hi) "डिलीवरी पार्टनर" else "Delivery Partner"
            "customer_portal" -> if (hi) "ग्राहक ऐप" else "Customer App"
            "call_support" -> if (hi) "कॉल सहायता" else "Call Support"
            "whatsapp_support" -> if (hi) "व्हाट्सएप सहायता" else "WhatsApp Support"
            "out_of_area" -> if (hi) PricingAndDeliveryEngine.OUT_OF_AREA_MESSAGE_HI else PricingAndDeliveryEngine.OUT_OF_AREA_MESSAGE_EN
            else -> key
        }
    }
}
