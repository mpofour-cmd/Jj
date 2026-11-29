package com.example.data.local

import com.example.domain.BannerConfig
import com.example.domain.CategoryItem
import com.example.domain.CouponConfig
import com.example.domain.HomepageConfig
import com.example.domain.HomepageSectionConfig
import com.example.domain.ProductItem
import com.example.domain.ProductVariant
import com.example.domain.SectionType
import org.json.JSONArray
import org.json.JSONObject

object CatalogSeeder {

    val defaultCategories: List<CategoryItem> = listOf(
        CategoryItem("cat_fruits_veg", "Fruits & Vegetables", "फल और सब्ज़ियां", "img_banner_fresh_grocery", 1, true),
        CategoryItem("cat_atta_rice", "Atta, Rice & Flour", "आटा, चावल और मैदा", "img_banner_kirana_staples", 2, true),
        CategoryItem("cat_dal_pulses", "Dal & Pulses", "दाल और दलहन", "img_banner_kirana_staples", 3, true),
        CategoryItem("cat_dairy", "Dairy Products", "डेयरी उत्पाद", "img_cat_dairy_beverages", 4, true),
        CategoryItem("cat_oil_ghee", "Oil & Ghee", "तेल और घी", "img_banner_kirana_staples", 5, true),
        CategoryItem("cat_snacks", "Snacks & Biscuits", "स्नैक्स और बिस्कुट", "img_cat_dairy_beverages", 6, true),
        CategoryItem("cat_cold_drinks", "Cold Drinks", "कोल्ड ड्रिंक्स और जूस", "img_cat_dairy_beverages", 7, true),
        CategoryItem("cat_personal_care", "Personal Care", "पर्सनल केयर", "img_cat_spices_household", 8, true),
        CategoryItem("cat_household", "Household Cleaning", "घरेलू सफाई", "img_cat_spices_household", 9, true),
        CategoryItem("cat_spices", "Spices & Masala", "मसाले", "img_cat_spices_household", 10, true),
        CategoryItem("cat_baby_care", "Baby Care", "बेबी केयर", "img_cat_spices_household", 11, true),
        CategoryItem("cat_other", "Other Grocery Items", "अन्य किराना सामान", "img_banner_kirana_staples", 12, true)
    )

    fun defaultHomepageConfig(): HomepageConfig {
        val now = System.currentTimeMillis()
        val yearLater = now + 365L * 24 * 60 * 60 * 1000
        return HomepageConfig(
            id = "published",
            banners = listOf(
                BannerConfig(
                    id = "banner_fresh_produce",
                    titleEn = "Fresh Farm Vegetables & Fruits",
                    titleHi = "ताज़े खेत के फल और सब्ज़ियां",
                    subtitleEn = "Same-day Udaipura delivery • Up to 40% OFF",
                    subtitleHi = "उदयपुरा में उसी दिन डिलीवरी • 40% तक की छूट",
                    imageKey = "img_banner_fresh_grocery",
                    ctaTextEn = "Shop Fresh",
                    ctaTextHi = "अभी खरीदें",
                    targetType = "CATEGORY",
                    targetValue = "cat_fruits_veg",
                    startDateMillis = now - 86400000L,
                    endDateMillis = yearLater,
                    active = true,
                    bgColorHex = "#0C831F"
                ),
                BannerConfig(
                    id = "banner_staples_fest",
                    titleEn = "G MART Monthly Kirana Bachat",
                    titleHi = "जी मार्ट मासिक किराना बचत",
                    subtitleEn = "Atta, Rice, Dal, Oil & Masale at wholesale rates",
                    subtitleHi = "आटा, चावल, दाल, तेल और मसाले थोक रेट पर",
                    imageKey = "img_banner_kirana_staples",
                    ctaTextEn = "Explore Deals",
                    ctaTextHi = "डील्स देखें",
                    targetType = "SECTION",
                    targetValue = SectionType.SPECIAL_FIFTY_OFF.code,
                    startDateMillis = now - 86400000L,
                    endDateMillis = yearLater,
                    active = true,
                    bgColorHex = "#075E15"
                )
            ),
            sections = listOf(
                HomepageSectionConfig("sec_banners", SectionType.PROMO_BANNERS.code, "Featured Offers", "विशेष ऑफ़र", "", "", true, true, 1, 5, "", emptyList()),
                HomepageSectionConfig("sec_free3", SectionType.FIRST_THREE_FREE.code, "First 3 Free Deliveries", "पहले 3 ऑर्डर मुफ़्त डिलीवरी", "", "", true, true, 2, 1, "", emptyList()),
                HomepageSectionConfig("sec_cats", SectionType.SHOP_BY_CATEGORY.code, "Shop by Category", "श्रेणी के अनुसार खरीदें", "12 daily essential categories", "12 दैनिक आवश्यक श्रेणियां", true, true, 3, 12, "", emptyList()),
                HomepageSectionConfig("sec_best", SectionType.BEST_SELLERS.code, "Best Sellers", "सबसे ज़्यादा बिकने वाले", "Udaipura's top picks", "उदयपुरा की पहली पसंद", true, true, 4, 10, "", emptyList()),
                HomepageSectionConfig("sec_50off", SectionType.SPECIAL_FIFTY_OFF.code, "Special 50% OFF", "स्पेशल 50% की छूट", "Half-price super savers", "आधी कीमत में महा-बचत", true, true, 5, 10, "", emptyList()),
                HomepageSectionConfig("sec_deals", SectionType.TODAYS_DEALS.code, "Today's Deals", "आज की डील्स", "Limited time kirana deals", "सीमित समय की खास डील्स", true, true, 6, 10, "", emptyList()),
                HomepageSectionConfig("sec_new", SectionType.NEW_ARRIVALS.code, "New Arrivals", "नए उत्पाद", "Fresh stock added today", "आज जुड़ा ताज़ा स्टॉक", true, true, 7, 10, "", emptyList()),
                HomepageSectionConfig("sec_featured", SectionType.FEATURED_PRODUCTS.code, "Featured Products", "चुनिंदा उत्पाद", "Curated by G MART", "जी मार्ट द्वारा चुने गए", true, true, 8, 10, "", emptyList()),
                HomepageSectionConfig("sec_recent", SectionType.RECENTLY_ADDED.code, "Recently Added Products", "हाल ही में जोड़े गए", "Latest additions to catalog", "कैटलॉग में नए उत्पाद", true, true, 9, 10, "", emptyList()),
                HomepageSectionConfig("sec_all", SectionType.ALL_PRODUCTS.code, "All Grocery Products", "सभी किराना उत्पाद", "Browse 2,160+ grocery items", "2,160+ किराना सामान देखें", true, true, 10, 40, "", emptyList())
            ),
            coupons = listOf(
                CouponConfig("GMART10", "Extra 10% OFF on ₹600+", "₹600+ पर अतिरिक्त 10% छूट", 10, 75.0, 600.0, true),
                CouponConfig("UDAIPURA5", "5% OFF Local Saver", "उदयपुरा लोकल बचत 5%", 5, 40.0, 250.0, true)
            )
        )
    }

    private data class BaseSeed(
        val nameEn: String,
        val nameHi: String,
        val baseMrp: Double,
        val defaultWeight: String,
        val isLiquid: Boolean = false
    )

    private val categorySeeds: Map<String, List<BaseSeed>> = mapOf(
        "cat_fruits_veg" to listOf(
            BaseSeed("Fresh Farm Tomato", "ताज़ा देसी टमाटर", 45.0, "1 kg"),
            BaseSeed("Red Onion (Pyaaz)", "लाल प्याज़", 40.0, "1 kg"),
            BaseSeed("Agra Potato (Aloo)", "ताज़ा आलू", 35.0, "1 kg"),
            BaseSeed("Green Coriander & Spinach", "हरा धनिया और पालक", 30.0, "500 g"),
            BaseSeed("Tender Bhindi (Okra)", "हरी भिंडी", 60.0, "500 g"),
            BaseSeed("Fresh Cauliflower (Gobhi)", "फूलगोभी", 50.0, "1 pc"),
            BaseSeed("Green Peas (Matar)", "हरा मटर", 80.0, "500 g"),
            BaseSeed("Dasheri Mango", "दशहरी आम", 120.0, "1 kg"),
            BaseSeed("Robusta Banana", "केला", 60.0, "1 dozen"),
            BaseSeed("Shimla Red Apple", "शिमला सेब", 180.0, "1 kg"),
            BaseSeed("Fresh Ginger (Adrak)", "अदरक", 70.0, "250 g"),
            BaseSeed("Garlic (Lehsun)", "लहसुन", 90.0, "250 g"),
            BaseSeed("Green Chilli (Hari Mirch)", "हरी मिर्च", 40.0, "250 g"),
            BaseSeed("Lemon (Nimbu)", "ताज़ा नींबू", 50.0, "250 g"),
            BaseSeed("Pomegranate (Anar)", "ताज़ा अनार", 190.0, "1 kg")
        ),
        "cat_atta_rice" to listOf(
            BaseSeed("Aashirvaad Shudh Chakki Atta", "आशीर्वाद शुद्ध चक्की आटा", 330.0, "5 kg"),
            BaseSeed("Fortune Chakki Fresh Atta", "फॉर्च्यून चक्की फ्रेश आटा", 310.0, "5 kg"),
            BaseSeed("MP Sharbati Wheat Atta", "एमपी शरबती गेहूं आटा", 290.0, "5 kg"),
            BaseSeed("India Gate Basmati Rice", "इंडिया गेट बासमती चावल", 140.0, "1 kg"),
            BaseSeed("Daawat Rozana Gold Rice", "दावत रोज़ाना गोल्ड चावल", 115.0, "1 kg"),
            BaseSeed("MP Kolam Rice", "एमपी कोलम चावल", 85.0, "1 kg"),
            BaseSeed("Rajdhani Besan", "राजधानी बेसन", 110.0, "1 kg"),
            BaseSeed("Suji / Rava Fine", "बारीक सूजी / रवा", 55.0, "500 g"),
            BaseSeed("Maida Refined Flour", "मैदा", 50.0, "500 g"),
            BaseSeed("Indori Thick Poha", "इंदौरी पोहा", 65.0, "1 kg"),
            BaseSeed("Daliya Broken Wheat", "गेहूं का दलिया", 60.0, "500 g"),
            BaseSeed("Patanjali Multigrain Atta", "पतंजलि मल्टीग्रेन आटा", 340.0, "5 kg"),
            BaseSeed("Sabudana Pearls", "साबूदाना", 95.0, "500 g"),
            BaseSeed("Makai Corn Flour", "मक्का का आटा", 55.0, "500 g"),
            BaseSeed("Jowar Millet Flour", "ज्वार का आटा", 75.0, "1 kg")
        ),
        "cat_dal_pulses" to listOf(
            BaseSeed("Unpolished Toor / Arhar Dal", "अरहर (तुअर) दाल", 175.0, "1 kg"),
            BaseSeed("Tata Sampann Moong Dal", "टाटा संपन्न मूंग दाल", 155.0, "1 kg"),
            BaseSeed("Chana Dal Premium", "चना दाल प्रीमियम", 110.0, "1 kg"),
            BaseSeed("Masoor Lal Dal", "लाल मसूर दाल", 125.0, "1 kg"),
            BaseSeed("Urad Chilka Dal", "उड़द छिलका दाल", 160.0, "1 kg"),
            BaseSeed("Kabuli Chana Bold", "काबुली चना", 165.0, "1 kg"),
            BaseSeed("Kala Chana Desi", "देसी काला चना", 105.0, "1 kg"),
            BaseSeed("Kashmiri Red Rajma", "कश्मीरी राजमा", 170.0, "1 kg"),
            BaseSeed("Green Moong Sabut", "साबुत हरा मूंग", 145.0, "1 kg"),
            BaseSeed("Urad Gotte White", "उड़द गोटा सफेद", 170.0, "1 kg"),
            BaseSeed("Soyabean Chunks (Badi)", "सोयाबीन बड़ी", 75.0, "500 g"),
            BaseSeed("Lobia / Chawli Beans", "लोबिया", 130.0, "500 g"),
            BaseSeed("Desi Matar White", "सफेद मटर", 115.0, "1 kg"),
            BaseSeed("Mix Panchratna Dal", "पंचरत्न मिक्स दाल", 165.0, "1 kg"),
            BaseSeed("Groundnut Mungfali Dana", "मूंगफली दाना", 150.0, "500 g")
        ),
        "cat_dairy" to listOf(
            BaseSeed("Sanchi Gold Full Cream Milk", "सांची गोल्ड फुल क्रीम दूध", 34.0, "500 ml", true),
            BaseSeed("Amul Taaza Toned Milk", "अमूल ताज़ा टोन्ड दूध", 28.0, "500 ml", true),
            BaseSeed("Amul Fresh Malai Paneer", "अमूल फ्रेश पनीर", 95.0, "200 g"),
            BaseSeed("Amul Pasteurised Butter", "अमूल बटर", 285.0, "500 g"),
            BaseSeed("Sanchi Fresh Dahi (Curd)", "सांची ताज़ा दही", 45.0, "400 g"),
            BaseSeed("Amul Mithai Mate Condensed Milk", "अमूल मिठाई मेट", 140.0, "400 g"),
            BaseSeed("Amul Processed Cheese Slices", "अमूल चीज़ स्लाइस", 145.0, "200 g"),
            BaseSeed("Amul Masti Buttermilk (Chaach)", "अमूल मस्ती छाछ", 20.0, "200 ml", true),
            BaseSeed("Mother Dairy Lassi Sweet", "मदर डेयरी लस्सी", 25.0, "200 ml", true),
            BaseSeed("Amul Fresh Cream", "अमूल फ्रेश क्रीम", 70.0, "250 ml", true),
            BaseSeed("Sanchi Flavoured Kesar Milk", "सांची केसर दूध", 30.0, "200 ml", true),
            BaseSeed("Britannia Cheese Block", "ब्रिटानिया चीज़ ब्लॉक", 135.0, "200 g"),
            BaseSeed("Amul Kool Rose Milk", "अमूल कूल रोज़ मिल्क", 25.0, "180 ml", true),
            BaseSeed("Gowardhan Paneer Block", "गोवर्धन पनीर", 92.0, "200 g"),
            BaseSeed("Nestle a+ Nourish Dahi", "नेस्ले दही", 55.0, "400 g")
        ),
        "cat_oil_ghee" to listOf(
            BaseSeed("Fortune Sunlite Refined Sunflower Oil", "फॉर्च्यून सूरजमुखी तेल", 165.0, "1 litre", true),
            BaseSeed("Fortune Kachi Ghani Mustard Oil", "फॉर्च्यून कच्ची घानी सरसों तेल", 180.0, "1 litre", true),
            BaseSeed("Saffola Gold Blended Oil", "सफोला गोल्ड तेल", 215.0, "1 litre", true),
            BaseSeed("Dhara Filtered Groundnut Oil", "धारा मूंगफली तेल", 210.0, "1 litre", true),
            BaseSeed("Amul Pure Cow Ghee", "अमूल शुद्ध गाय घी", 650.0, "1 litre", true),
            BaseSeed("Patanjali Cow Desi Ghee", "पतंजलि गाय देसी घी", 640.0, "1 litre", true),
            BaseSeed("Sanchi Pure Desi Ghee", "सांची शुद्ध देसी घी", 620.0, "1 litre", true),
            BaseSeed("Gemini Refined Soyabean Oil", "जेमिनी सोयाबीन तेल", 150.0, "1 litre", true),
            BaseSeed("Dalda Vanaspati Ghee", "डालडा वनस्पति घी", 145.0, "1 litre", true),
            BaseSeed("Figaro Olive Oil", "फिगारो ऑलिव ऑयल", 590.0, "500 ml", true),
            BaseSeed("Fortune Soyabean Oil Pouch", "फॉर्च्यून सोयाबीन तेल", 155.0, "1 litre", true),
            BaseSeed("Emami Healthy & Tasty Oil", "इमामी कुकिंग ऑयल", 158.0, "1 litre", true),
            BaseSeed("Til Sesame Puja & Cooking Oil", "तिल का तेल", 260.0, "500 ml", true),
            BaseSeed("Parachute Edible Coconut Oil", "पैराशूट खाने का नारियल तेल", 220.0, "500 ml", true),
            BaseSeed("Gowardhan Pure Ghee Jar", "गोवर्धन शुद्ध घी", 660.0, "1 litre", true)
        ),
        "cat_snacks" to listOf(
            BaseSeed("Parle-G Original Gluco Biscuits", "पारले-जी बिस्कुट फैमिली पैक", 90.0, "800 g"),
            BaseSeed("Britannia Good Day Cashew", "ब्रिटानिया गुड डे काजू", 120.0, "600 g"),
            BaseSeed("Haldiram Aloo Bhujia", "हल्दीराम आलू भुजिया", 110.0, "400 g"),
            BaseSeed("Haldiram Khatta Meetha Mix", "हल्दीराम खट्टा मीठा", 105.0, "400 g"),
            BaseSeed("Lay's Classic Salted Chips", "लेज़ क्लासिक चिप्स", 50.0, "90 g"),
            BaseSeed("Kurkure Masala Munch", "कुरकुरे मसाला मंच", 40.0, "130 g"),
            BaseSeed("Sunfeast Dark Fantasy Choco", "डार्क फैंटेसी चोको फिल्स", 150.0, "300 g"),
            BaseSeed("Britannia Marie Gold", "ब्रिटानिया मारी गोल्ड", 130.0, "950 g"),
            BaseSeed("Oreo Vanilla Creme Biscuits", "ओरियो वनीला बिस्कुट", 90.0, "300 g"),
            BaseSeed("Maggi 2-Minute Masala Noodles", "मैगी मसाला नूडल्स पैक", 168.0, "840 g"),
            BaseSeed("Bikaji Bikaneri Bhujia", "बीकाजी बीकानेरी भुजिया", 135.0, "400 g"),
            BaseSeed("Balaji Ratlami Sev", "बालाजी रतलामी सेव", 95.0, "400 g"),
            BaseSeed("Britannia Treat Jim Jam", "ब्रिटानिया जिम जैम", 75.0, "300 g"),
            BaseSeed("Act II Golden Sizzle Popcorn", "एक्ट II पॉपकॉर्न", 45.0, "150 g"),
            BaseSeed("Cadbury Dairy Milk Silk", "कैडबरी डेयरी मिल्क सिल्क", 190.0, "150 g")
        ),
        "cat_cold_drinks" to listOf(
            BaseSeed("Coca-Cola Soft Drink", "कोका-कोला", 95.0, "2 litre", true),
            BaseSeed("Sprite Lime Flavour", "स्प्राइट", 95.0, "2 litre", true),
            BaseSeed("Thums Up Strong Cola", "थम्स अप", 98.0, "2 litre", true),
            BaseSeed("Maaza Mango Drink", "माज़ा मैंगो ड्रिंक", 90.0, "1.2 litre", true),
            BaseSeed("Frooti Mango Juice", "फ्रूटी मैंगो जूस", 85.0, "1.2 litre", true),
            BaseSeed("Real Mixed Fruit Juice", "रियल मिक्स्ड फ्रूट जूस", 130.0, "1 litre", true),
            BaseSeed("Tropicana Guava Nectar", "ट्रॉपिकाना अमरूद जूस", 125.0, "1 litre", true),
            BaseSeed("Paper Boat Aamras", "पेपर बोट आमरस", 110.0, "1 litre", true),
            BaseSeed("Limca Lemon Zest", "लिम्का", 75.0, "1.25 litre", true),
            BaseSeed("Kinley Club Soda", "किनले क्लब सोडा", 25.0, "750 ml", true),
            BaseSeed("Bisleri Mineral Water", "बिसलेरी मिनरल वॉटर", 20.0, "1 litre", true),
            BaseSeed("Rooh Afza Sharbat", "रूह अफ़ज़ा शरबत", 175.0, "750 ml", true),
            BaseSeed("Glucon-D Tangy Orange", "ग्लूकॉन-डी ऑरेंज", 160.0, "500 g"),
            BaseSeed("Rasna Fruit Plus Mix", "रसना फ्रूट मिक्स", 95.0, "500 g"),
            BaseSeed("Red Bull Energy Drink", "रेड बुल एनर्जी ड्रिंक", 125.0, "250 ml", true)
        ),
        "cat_personal_care" to listOf(
            BaseSeed("Dettol Original Bath Soap", "डेटॉल साबुन पैक", 180.0, "500 g"),
            BaseSeed("Dove Cream Beauty Bar", "डव ब्यूटी बार", 210.0, "400 g"),
            BaseSeed("Lifebuoy Total 10 Soap", "लाइफबॉय साबुन पैक", 140.0, "500 g"),
            BaseSeed("Colgate Strong Teeth Paste", "कोलगेट स्ट्रॉन्ग टीथ", 145.0, "300 g"),
            BaseSeed("Dabur Red Ayurvedic Paste", "डाबर रेड टूथपेस्ट", 135.0, "300 g"),
            BaseSeed("Clinic Plus Strong Shampoo", "क्लिनिक प्लस शैम्पू", 240.0, "650 ml", true),
            BaseSeed("Head & Shoulders Cool Menthol", "हेड एंड शोल्डर्स शैम्पू", 380.0, "650 ml", true),
            BaseSeed("Parachute Advansed Hair Oil", "पैराशूट हेयर ऑयल", 195.0, "500 ml", true),
            BaseSeed("Dabur Amla Hair Oil", "डाबर आंवला हेयर ऑयल", 215.0, "450 ml", true),
            BaseSeed("Nivea Soft Light Moisturiser", "निविआ सॉफ्ट क्रीम", 299.0, "200 ml", true),
            BaseSeed("Vaseline Intensive Care Lotion", "वैसलीन बॉडी लोशन", 325.0, "400 ml", true),
            BaseSeed("Gillette Guard Razor & Blades", "जिलेट गार्ड रेज़र", 110.0, "1 pack"),
            BaseSeed("Ponds Dreamflower Talc", "पॉन्ड्स टैल्कम पाउडर", 190.0, "400 g"),
            BaseSeed("Whisper Ultra Clean Pads", "व्हिस्पर अल्ट्रा पैड्स", 245.0, "30 pcs"),
            BaseSeed("Himalaya Neem Face Wash", "हिमालया नीम फेस वॉश", 195.0, "150 ml", true)
        ),
        "cat_household" to listOf(
            BaseSeed("Surf Excel Quick Wash Detergent", "सर्फ एक्सेल क्विक वॉश", 290.0, "2 kg"),
            BaseSeed("Ariel Matic Front Load Powder", "एरियल मैटिक डिटर्जेंट", 495.0, "2 kg"),
            BaseSeed("Tide Plus Jasmine & Rose", "ताइड प्लस डिटर्जेंट", 245.0, "2 kg"),
            BaseSeed("Rin Detergent Bar Pack", "रिन डिटर्जेंट बार पैक", 95.0, "1 kg"),
            BaseSeed("Vim Dishwash Lemon Gel", "विम डिशवॉश जेल", 199.0, "750 ml", true),
            BaseSeed("Harpic Power Plus Toilet Cleaner", "हार्पिक टॉयलेट क्लीनर", 210.0, "1 litre", true),
            BaseSeed("Lizol Citrus Disinfectant Floor", "लाइज़ोल फ्लोर क्लीनर", 225.0, "1 litre", true),
            BaseSeed("Colin Glass & Surface Spray", "कॉलिन ग्लास क्लीनर", 115.0, "500 ml", true),
            BaseSeed("Dettol Antiseptic Liquid", "डेटॉल एंटीसेप्टिक लिक्विड", 235.0, "550 ml", true),
            BaseSeed("Good Knight Gold Flash Refill", "गुड नाइट रिफिल पैक", 165.0, "2 pcs"),
            BaseSeed("Hit Cockroach Killer Spray", "हिट स्प्रे", 215.0, "400 ml", true),
            BaseSeed("Odonil Room Freshener Blocks", "ओडोनिल फ्रेशनर पैक", 145.0, "4 pcs"),
            BaseSeed("Scotch-Brite Scrub Pad Pack", "स्कॉच-ब्राइट स्क्रब पैड", 80.0, "4 pcs"),
            BaseSeed("Comfort After Wash Fabric Softener", "कम्फर्ट फैब्रिक कंडीशनर", 240.0, "860 ml", true),
            BaseSeed("Gala Dustbin & Broom Set", "गाला झाड़ू सेट", 195.0, "1 pc")
        ),
        "cat_spices" to listOf(
            BaseSeed("Everest Kashmiri Lal Mirch", "एवरेस्ट कश्मीरी लाल मिर्च", 140.0, "200 g"),
            BaseSeed("MDH Deggi Mirch Powder", "एमडीएच देगी मिर्च", 135.0, "200 g"),
            BaseSeed("Tata Sampann Haldi (Turmeric)", "टाटा संपन्न हल्दी पाउडर", 95.0, "200 g"),
            BaseSeed("Catch Dhaniya (Coriander) Powder", "कैच धनिया पाउडर", 85.0, "200 g"),
            BaseSeed("Everest Garam Masala", "एवरेस्ट गरम मसाला", 115.0, "100 g"),
            BaseSeed("MDH Kitchen King Masala", "एमडीएच किचन किंग मसाला", 98.0, "100 g"),
            BaseSeed("MDH Chana Masala", "एमडीएच चना मसाला", 92.0, "100 g"),
            BaseSeed("Catch Jeera (Cumin) Whole", "साबुत जीरा", 165.0, "200 g"),
            BaseSeed("Rai / Mustard Seeds Black", "काली राई", 65.0, "200 g"),
            BaseSeed("Green Cardamom (Elaichi)", "हरी इलायची", 290.0, "50 g"),
            BaseSeed("Black Pepper (Kali Mirch) Whole", "काली मिर्च साबुत", 145.0, "100 g"),
            BaseSeed("Cloves (Laung) & Cinnamon", "लौंग और दालचीनी", 135.0, "100 g"),
            BaseSeed("Tata Salt Iodised", "टाटा नमक", 28.0, "1 kg"),
            BaseSeed("Sendha Namak Rock Salt", "सेंधा नमक", 55.0, "1 kg"),
            BaseSeed("Everest Hing (Asafoetida)", "एवरेस्ट हींग", 130.0, "50 g")
        ),
        "cat_baby_care" to listOf(
            BaseSeed("Pampers Active Baby Pants (M)", "पैम्पर्स बेबी पैंट्स (M)", 599.0, "34 pcs"),
            BaseSeed("Huggies Wonder Pants (L)", "हगीज़ वंडर पैंट्स (L)", 549.0, "30 pcs"),
            BaseSeed("MamyPoko Pants Extra Absorb", "मैमीपोको पैंट्स", 499.0, "32 pcs"),
            BaseSeed("Johnson's Baby Soap Gentle", "जॉन्सन बेबी साबुन", 165.0, "300 g"),
            BaseSeed("Johnson's Baby Massage Oil", "जॉन्सन बेबी ऑयल", 285.0, "300 ml", true),
            BaseSeed("Johnson's Baby Powder", "जॉन्सन बेबी पाउडर", 225.0, "400 g"),
            BaseSeed("Himalaya Gentle Baby Wipes", "हिमालया बेबी वाइप्स", 195.0, "72 pcs"),
            BaseSeed("Nestle Cerelac Wheat Apple", "नेस्ले सेरेलैक गेहूं सेब", 285.0, "300 g"),
            BaseSeed("Nestle Lactogen Stage 1", "नेस्ले लैक्टोजेन 1", 435.0, "400 g"),
            BaseSeed("Himalaya Baby Lotion", "हिमालया बेबी लोशन", 240.0, "400 ml", true),
            BaseSeed("Sebamed Baby Cleansing Bar", "सेबामेड बेबी बार", 310.0, "100 g"),
            BaseSeed("Dabur Lal Tail Baby Massage", "डाबर लाल तेल", 245.0, "200 ml", true),
            BaseSeed("Mee Mee Feeding Bottle BPA Free", "मी मी फीडिंग बोतल", 199.0, "250 ml", true),
            BaseSeed("Cetaphil Baby Daily Lotion", "सेटाफिल बेबी लोशन", 520.0, "400 ml", true),
            BaseSeed("Johnson's No More Tears Shampoo", "जॉन्सन बेबी शैम्पू", 240.0, "200 ml", true)
        ),
        "cat_other" to listOf(
            BaseSeed("Tata Tea Gold", "टाटा टी गोल्ड चायपत्ती", 310.0, "500 g"),
            BaseSeed("Red Label Natural Care Tea", "रेड लेबल नेचुरल केयर चाय", 295.0, "500 g"),
            BaseSeed("Nescafe Classic Instant Coffee", "नेस्कैफे क्लासिक कॉफी", 340.0, "100 g"),
            BaseSeed("Uttam Sugar Sulphurless", "उत्तम चीनी (शक्कर)", 54.0, "1 kg"),
            BaseSeed("Organic Desi Gud (Jaggery)", "देसी गुड़", 75.0, "1 kg"),
            BaseSeed("Dabur Pure Honey", "डाबर शुद्ध शहद", 245.0, "500 g"),
            BaseSeed("Kissan Mixed Fruit Jam", "किसान मिक्स्ड फ्रूट जैम", 175.0, "500 g"),
            BaseSeed("Kissan Fresh Tomato Ketchup", "किसान टोमेटो केचप", 140.0, "950 g"),
            BaseSeed("Mangaldeep Puja Agarbatti", "मंगलदीप पूजा अगरबत्ती", 65.0, "100 sticks"),
            BaseSeed("Desi Kapur (Camphor) & Cotton Wicks", "पूजा कपूर और बाती", 55.0, "100 g"),
            BaseSeed("Amul Almonds Roasted Pack", "अमूल बादाम पैक", 290.0, "250 g"),
            BaseSeed("Kaju Cashews Whole W320", "साबुत काजू", 320.0, "250 g"),
            BaseSeed("Kishmish Golden Raisins", "सुनहरी किशमिश", 145.0, "250 g"),
            BaseSeed("Bournvita Health Drink Jar", "बोर्नविटा जार", 315.0, "750 g"),
            BaseSeed("Horlicks Classic Malt", "हॉर्लिक्स क्लासिक", 295.0, "500 g")
        )
    )

    private val brandModifiers = listOf(
        "Classic", "Premium", "Gold", "Super Saver", "Family Pack", "Value Pack",
        "Desi", "Organic", "Fresh", "Shudh", "Special", "Economy"
    )

    private val brandModifiersHi = listOf(
        "क्लासिक", "प्रीमियम", "गोल्ड", "सुपर सेवर", "फैमिली पैक", "वैल्यू पैक",
        "देसी", "ऑर्गेनिक", "ताज़ा", "शुद्ध", "स्पेशल", "किफायती"
    )

    /**
     * Generates 2,160 realistic grocery products (180 per category x 12 categories)
     * so APNA KIRANA immediately supports 2,000+ searchable multi-variant grocery items.
     */
    fun generate2160Products(): List<ProductEntity> {
        val result = ArrayList<ProductEntity>(2160)
        val baseTime = System.currentTimeMillis() - 86_400_000L * 30
        var counter = 0

        for (category in defaultCategories) {
            val seeds = categorySeeds[category.id].orEmpty()
            // 15 base seeds x 12 variants/tiers = 180 products per category => 2,160 total!
            for (tier in 0 until 12) {
                for (seedIdx in seeds.indices) {
                    val seed = seeds[seedIdx]
                    counter++
                    val id = "prod_${category.id}_${counter}"
                    val modifierEn = if (tier == 0) "" else " ${brandModifiers[tier]}"
                    val modifierHi = if (tier == 0) "" else " ${brandModifiersHi[tier]}"
                    val nameEn = "${seed.nameEn}$modifierEn"
                    val nameHi = "${seed.nameHi}$modifierHi"

                    val multiplier = when (tier % 4) {
                        0 -> 1.0
                        1 -> 1.15
                        2 -> 0.85
                        else -> 1.4
                    }
                    val mrp = ((seed.baseMrp * multiplier).coerceAtLeast(15.0)).toInt().toDouble()

                    // Deterministic discount tiers including Special 50% OFF items!
                    val isFiftyOff = (counter % 19 == 0)
                    val discountPct = when {
                        isFiftyOff -> 50
                        counter % 7 == 0 -> 30
                        counter % 5 == 0 -> 25
                        counter % 3 == 0 -> 20
                        counter % 2 == 0 -> 15
                        else -> 10
                    }
                    val sellingPrice = ((mrp * (100 - discountPct) / 100.0).coerceAtLeast(10.0)).toInt().toDouble()

                    val variants = buildVariants(seed.isLiquid, mrp, sellingPrice, seed.defaultWeight)
                    val stock = when {
                        counter % 97 == 0 -> 0 // realistic out-of-stock item
                        counter % 31 == 0 -> 5 // low stock alert item
                        else -> 25 + (counter % 80)
                    }
                    val salesCount = if (tier == 0) 150 + (15 - seedIdx) * 12 else (counter * 7) % 140

                    val imgJson = JSONArray().apply { put(category.imageKey) }.toString()
                    val variantsJson = JSONArray().apply {
                        variants.forEach { v ->
                            put(JSONObject().apply {
                                put("label", v.label)
                                put("mrp", v.mrp)
                                put("sellingPrice", v.sellingPrice)
                                put("stock", v.stock)
                            })
                        }
                    }.toString()

                    result.add(
                        ProductEntity(
                            id = id,
                            nameEn = nameEn,
                            nameHi = nameHi,
                            descriptionEn = "Authentic $nameEn packed fresh by G MART for Udaipura households. Same-day hygienic delivery guaranteed.",
                            descriptionHi = "उदयपुरा के घरों के लिए जी मार्ट द्वारा ताज़ा पैक $nameHi। उसी दिन सुरक्षित डिलीवरी।",
                            categoryId = category.id,
                            categoryName = category.nameEn,
                            imageKeysJson = imgJson,
                            mrp = mrp,
                            sellingPrice = sellingPrice,
                            allowPriceAboveMrp = false,
                            weightLabel = seed.defaultWeight,
                            stock = stock,
                            salesCount = salesCount,
                            variantsJson = variantsJson,
                            featured = (tier == 0 && seedIdx < 4),
                            bestSeller = (tier == 0 && seedIdx < 6),
                            todayDeal = (counter % 11 == 0),
                            newArrival = (tier >= 10 && seedIdx < 3),
                            specialFiftyOff = isFiftyOff,
                            hidden = false,
                            createdAtMillis = baseTime + counter * 1000L
                        )
                    )
                }
            }
        }
        return result
    }

    private fun buildVariants(
        isLiquid: Boolean,
        mrp: Double,
        sellingPrice: Double,
        defaultWeight: String
    ): List<ProductVariant> {
        val ratio = sellingPrice / mrp.coerceAtLeast(1.0)
        return if (isLiquid) {
            val m500 = (mrp * 0.55).toInt().coerceAtLeast(12).toDouble()
            val m1000 = mrp
            val m2000 = (mrp * 1.9).toInt().toDouble()
            listOf(
                ProductVariant("500 ml", m500, (m500 * ratio).toInt().coerceAtLeast(10).toDouble(), 35),
                ProductVariant("1 litre", m1000, sellingPrice, 45),
                ProductVariant("2 litre", m2000, (m2000 * ratio).toInt().toDouble(), 20)
            )
        } else {
            val m500 = (mrp * 0.55).toInt().coerceAtLeast(10).toDouble()
            val m1000 = mrp
            val m5000 = (mrp * 4.6).toInt().toDouble()
            listOf(
                ProductVariant("500 g", m500, (m500 * ratio).toInt().coerceAtLeast(8).toDouble(), 40),
                ProductVariant(if (defaultWeight.contains("kg") || defaultWeight.contains("g")) defaultWeight else "1 kg", m1000, sellingPrice, 50),
                ProductVariant("5 kg", m5000, (m5000 * ratio).toInt().toDouble(), 18)
            )
        }
    }

    fun entityToDomain(e: ProductEntity): ProductItem {
        val images = mutableListOf<String>()
        try {
            val arr = JSONArray(e.imageKeysJson)
            for (i in 0 until arr.length()) images.add(arr.getString(i))
        } catch (_: Exception) {}

        val variants = mutableListOf<ProductVariant>()
        try {
            val arr = JSONArray(e.variantsJson)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                variants.add(
                    ProductVariant(
                        label = obj.optString("label", e.weightLabel),
                        mrp = obj.optDouble("mrp", e.mrp),
                        sellingPrice = obj.optDouble("sellingPrice", e.sellingPrice),
                        stock = obj.optInt("stock", e.stock)
                    )
                )
            }
        } catch (_: Exception) {}

        return ProductItem(
            id = e.id,
            nameEn = e.nameEn,
            nameHi = e.nameHi,
            descriptionEn = e.descriptionEn,
            descriptionHi = e.descriptionHi,
            categoryId = e.categoryId,
            categoryName = e.categoryName,
            imageKeys = images,
            mrp = e.mrp,
            sellingPrice = e.sellingPrice,
            allowPriceAboveMrp = e.allowPriceAboveMrp,
            weightLabel = e.weightLabel,
            stock = e.stock,
            salesCount = e.salesCount,
            variants = variants,
            featured = e.featured,
            bestSeller = e.bestSeller,
            todayDeal = e.todayDeal,
            newArrival = e.newArrival,
            specialFiftyOff = e.specialFiftyOff,
                            hidden = e.hidden
        )
    }

    fun domainToEntity(p: ProductItem, createdAtMillis: Long = System.currentTimeMillis()): ProductEntity {
        val imagesJson = JSONArray().apply { p.imageKeys.forEach { put(it) } }.toString()
        val variantsJson = JSONArray().apply {
            p.variants.forEach { v ->
                put(JSONObject().apply {
                    put("label", v.label)
                    put("mrp", v.mrp)
                    put("sellingPrice", v.sellingPrice)
                    put("stock", v.stock)
                })
            }
        }.toString()
        return ProductEntity(
            id = p.id,
            nameEn = p.nameEn,
            nameHi = p.nameHi,
            descriptionEn = p.descriptionEn,
            descriptionHi = p.descriptionHi,
            categoryId = p.categoryId,
            categoryName = p.categoryName,
            imageKeysJson = imagesJson,
            mrp = p.mrp,
            sellingPrice = p.sellingPrice,
            allowPriceAboveMrp = p.allowPriceAboveMrp,
            weightLabel = p.weightLabel,
            stock = p.stock,
            salesCount = p.salesCount,
            variantsJson = variantsJson,
            featured = p.featured,
            bestSeller = p.bestSeller,
            todayDeal = p.todayDeal,
            newArrival = p.newArrival,
            specialFiftyOff = p.specialFiftyOff,
            hidden = p.hidden,
            createdAtMillis = createdAtMillis
        )
    }
}
