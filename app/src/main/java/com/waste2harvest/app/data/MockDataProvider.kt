package com.waste2harvest.app.data

import com.waste2harvest.app.model.*

object MockDataProvider {

    val mockUsers = listOf(
        User(
            id = "USR-ADM-01",
            name = "Vikram Mehta",
            email = "admin@waste2harvest.com",
            phone = "+91 98000 11223",
            role = UserRole.ADMIN,
            location = "Central HQ Operations, Pune",
            greenCredits = 10000,
            avatarInitial = "V"
        ),
        User(
            id = "USR-STF-02",
            name = "Rajesh Sharma",
            email = "staff@waste2harvest.com",
            phone = "+91 97654 32100",
            role = UserRole.STAFF,
            location = "MIDC Bio Conversion Facility, Plant #2",
            greenCredits = 4200,
            avatarInitial = "R"
        ),
        User(
            id = "USR-CUST-03",
            name = "Anita Desai",
            email = "customer@waste2harvest.com",
            phone = "+91 94220 88990",
            role = UserRole.CUSTOMER,
            location = "Green Haven Organic Farm, Wardha",
            greenCredits = 850,
            totalOrdersCount = 6,
            avatarInitial = "A"
        )
    )

    val initialProducts = listOf(
        FertilizerProduct(
            id = "PROD-001",
            name = "Pure Organic Gold Compost",
            category = ProductCategory.COMPOST,
            price = 450.0,
            bagWeightKg = 25.0,
            rating = 4.9,
            reviewCount = 184,
            npkRatio = "N: 2.5% | P: 1.5% | K: 2.0%",
            description = "Richly decomposed, microbially-charged organic compost manufactured from 100% segregated urban kitchen scraps and cattle manure. Restores soil humus, boosts earthworm activity, and releases balanced nutrients steadily for 90+ days.",
            suitableCrops = listOf("Paddy / Rice", "Wheat", "Vegetables (Tomato, Brinjal, Chilli)", "Fruit Orchards", "Cotton"),
            benefits = listOf(
                "Enhances root aeration and water retention by 35%",
                "Releases organic N-P-K nutrients steadily without leaching",
                "Certified 100% weed seed and pathogen free",
                "Restores micro-flora in degraded, chemical-fertilized soils"
            ),
            stockQuantity = 380,
            producerName = "Waste2Harvest Plant #1",
            isPublished = true,
            isCertifiedOrganic = true,
            badge = "Bestseller"
        ),
        FertilizerProduct(
            id = "PROD-002",
            name = "Premium Black Gold Vermicompost",
            category = ProductCategory.VERMICOMPOST,
            price = 580.0,
            bagWeightKg = 25.0,
            rating = 4.95,
            reviewCount = 142,
            npkRatio = "N: 3.0% | P: 2.2% | K: 2.8%",
            description = "High-potency Eisenia Fetida earthworm castings enriched with humic acid, auxins, and natural growth enzymes. Yields lush green foliage, faster flower set, and bumper harvests across all vegetable and cash crops.",
            suitableCrops = listOf("Sugarcane", "Tomato / Capsicum", "Cotton", "Grapes / Citrus", "Pulses & Dal"),
            benefits = listOf(
                "Up to 30% higher crop yield vs conventional farm manure",
                "Rich in active plant hormones (Auxins, Cytokinins & Gibberellins)",
                "Boosts plant immunity against soil-borne fungal pathogens",
                "Completely odourless, uniform and instantly absorbed by soil"
            ),
            stockQuantity = 210,
            producerName = "Waste2Harvest Plant #1",
            isPublished = true,
            isCertifiedOrganic = true,
            badge = "High Potency"
        ),
        FertilizerProduct(
            id = "PROD-003",
            name = "Enriched Cattle Organic Manure",
            category = ProductCategory.ORGANIC_MANURE,
            price = 320.0,
            bagWeightKg = 40.0,
            rating = 4.75,
            reviewCount = 96,
            npkRatio = "N: 1.8% | P: 1.2% | K: 1.6%",
            description = "Sun-cured and aerated cow dung manure fortified with neem cake and mycorrhiza fungi. Excellent bulk organic soil conditioner ideal for land preparation, baseload fertility, and crop transplanting.",
            suitableCrops = listOf("Soybean", "Maize / Corn", "Groundnut", "Pigeon Pea (Tur)", "Wheat"),
            benefits = listOf(
                "Economical bulk organic matter builder for large acreages",
                "Fortified with neem cake to repel subterranean white grubs & nematodes",
                "Prevents soil hard-crusting and excessive water evaporation",
                "Improves cation exchange capacity (CEC) of red and black soils"
            ),
            stockQuantity = 540,
            producerName = "Waste2Harvest Plant #2",
            isPublished = true,
            isCertifiedOrganic = true,
            badge = "Bulk Economy"
        ),
        FertilizerProduct(
            id = "PROD-004",
            name = "Azospirillum & PSB Bio-Fertilizer",
            category = ProductCategory.BIO_FERTILIZER,
            price = 690.0,
            bagWeightKg = 10.0,
            rating = 4.88,
            reviewCount = 78,
            npkRatio = "Live Bio Nitrogen Fixer + Phosphate Solubilizer",
            description = "High-concentration liquid microbial formulation containing Nitrogen-fixing Azotobacter and Phosphate Solubilizing Bacteria (PSB). Unlocks unavailable insoluble phosphates trapped in soil minerals.",
            suitableCrops = listOf("Horticulture & Greenhouses", "Banana", "Pomegranate", "Ginger & Turmeric", "Tea & Coffee"),
            benefits = listOf(
                "Fixes 25-30 kg of atmospheric atmospheric Nitrogen per hectare",
                "Solubilizes locked soil Phosphorus by up to 50%",
                "Secretes natural antibiotic substances that suppress soil pathogens",
                "Low application dosage per acre with fast drip compatibility"
            ),
            stockQuantity = 160,
            producerName = "Waste2Harvest Bio Labs",
            isPublished = true,
            isCertifiedOrganic = true,
            badge = "Microbial Tech"
        )
    )

    val initialBatches = listOf(
        BatchProcess(
            id = "BAT-801",
            batchCode = "BAT-COMP-2026-01",
            wasteType = WasteType.KITCHEN_ORGANIC,
            targetProductCategory = ProductCategory.COMPOST,
            inputWeightKg = 2400.0,
            stage = BatchStage.FERMENTATION,
            estimatedYieldKg = 1050.0,
            startDate = "Aug 12, 2026",
            estCompletionDate = "Sep 02, 2026",
            moisturePercent = 54,
            temperatureCelsius = 62,
            qualityScore = 97.2,
            notes = "Thermophilic aerobic phase active. Inoculated with Trichoderma culture."
        ),
        BatchProcess(
            id = "BAT-802",
            batchCode = "BAT-VERMI-2026-04",
            wasteType = WasteType.ANIMAL_MANURE,
            targetProductCategory = ProductCategory.VERMICOMPOST,
            inputWeightKg = 1800.0,
            stage = BatchStage.QUALITY_CHECK,
            estimatedYieldKg = 820.0,
            startDate = "Jul 28, 2026",
            estCompletionDate = "Aug 30, 2026",
            moisturePercent = 38,
            temperatureCelsius = 28,
            qualityScore = 98.6,
            notes = "Lab sample analyzed. NPK ratio verified at 3.1-2.3-2.9%. Ready for final packing."
        ),
        BatchProcess(
            id = "BAT-803",
            batchCode = "BAT-CROP-2026-09",
            wasteType = WasteType.FARM_CROP_RESIDUE,
            targetProductCategory = ProductCategory.ORGANIC_MANURE,
            inputWeightKg = 3200.0,
            stage = BatchStage.SORTING,
            estimatedYieldKg = 1350.0,
            startDate = "Aug 26, 2026",
            estCompletionDate = "Sep 20, 2026",
            moisturePercent = 58,
            temperatureCelsius = 34,
            qualityScore = 95.0,
            notes = "Paddy straw shredded into 2-3 cm fragments. Mixing with neem extracts."
        ),
        BatchProcess(
            id = "BAT-804",
            batchCode = "BAT-FOOD-2026-11",
            wasteType = WasteType.FOOD_PROCESSING,
            targetProductCategory = ProductCategory.BIO_FERTILIZER,
            inputWeightKg = 1500.0,
            stage = BatchStage.PACKAGING,
            estimatedYieldKg = 680.0,
            startDate = "Aug 02, 2026",
            estCompletionDate = "Aug 29, 2026",
            moisturePercent = 14,
            temperatureCelsius = 26,
            qualityScore = 99.1,
            notes = "Sieved and packaged into 25kg tamper-proof eco bags."
        ),
        BatchProcess(
            id = "BAT-805",
            batchCode = "BAT-COMP-2026-00",
            wasteType = WasteType.BIOMASS_LEAVES,
            targetProductCategory = ProductCategory.COMPOST,
            inputWeightKg = 2000.0,
            stage = BatchStage.COMPLETED,
            estimatedYieldKg = 900.0,
            startDate = "Jul 10, 2026",
            estCompletionDate = "Aug 15, 2026",
            moisturePercent = 12,
            temperatureCelsius = 24,
            qualityScore = 98.0,
            notes = "Batch completed and published to warehouse inventory stock."
        )
    )

    val initialOrders = listOf(
        Order(
            id = "ORD-901",
            orderNumber = "W2H-ORD-8821",
            customerId = "USR-CUST-03",
            customerName = "Anita Desai",
            customerPhone = "+91 94220 88990",
            items = listOf(
                OrderItem(product = initialProducts[0], quantityBags = 4),
                OrderItem(product = initialProducts[1], quantityBags = 2)
            ),
            subtotal = 2960.0,
            discount = 160.0,
            deliveryFee = 0.0,
            totalAmount = 2800.0,
            deliveryAddress = "Plot 24, Green Haven Organic Farm, Wardha Road - 442001",
            paymentMethod = "UPI (Google Pay)",
            status = OrderStatus.OUT_FOR_DELIVERY,
            orderDate = "Aug 28, 2026",
            estimatedDelivery = "Today by 04:30 PM",
            trackingSteps = listOf(
                TrackingStep("Order Confirmed", "Your fertilizer order has been verified", "Aug 28, 09:30 AM", true, false),
                TrackingStep("Packed at Production Plant", "Bagged and quality tested at Plant #1", "Aug 28, 02:00 PM", true, false),
                TrackingStep("Dispatched via Eco-Transport", "Loaded onto Electric Carrier MH-31-EV-4210", "Aug 29, 08:30 AM", true, false),
                TrackingStep("Out for Delivery", "Driver is heading to your farm location", "Aug 29, 01:15 PM", true, true),
                TrackingStep("Delivered to Farm", "Safe farm gate handover & digital invoice", "Expected 04:30 PM", false, false)
            )
        ),
        Order(
            id = "ORD-902",
            orderNumber = "W2H-ORD-8650",
            customerId = "USR-CUST-03",
            customerName = "Anita Desai",
            customerPhone = "+91 94220 88990",
            items = listOf(
                OrderItem(product = initialProducts[2], quantityBags = 10)
            ),
            subtotal = 3200.0,
            discount = 300.0,
            deliveryFee = 0.0,
            totalAmount = 2900.0,
            deliveryAddress = "Plot 24, Green Haven Organic Farm, Wardha Road - 442001",
            paymentMethod = "Cash on Delivery",
            status = OrderStatus.DELIVERED,
            orderDate = "Aug 15, 2026",
            estimatedDelivery = "Aug 18, 2026",
            trackingSteps = listOf(
                TrackingStep("Order Confirmed", "Verified by platform", "Aug 15", true, false),
                TrackingStep("Packed at Plant", "10 Bags loaded", "Aug 16", true, false),
                TrackingStep("Delivered to Farm", "Delivered successfully", "Aug 18", true, false)
            )
        )
    )

    val initialInventory = listOf(
        InventoryItem("INV-01", "PROD-001", "Pure Organic Gold Compost", ProductCategory.COMPOST, 380, 50, "Bay A-1"),
        InventoryItem("INV-02", "PROD-002", "Premium Black Gold Vermicompost", ProductCategory.VERMICOMPOST, 210, 40, "Bay A-3"),
        InventoryItem("INV-03", "PROD-003", "Enriched Cattle Organic Manure", ProductCategory.ORGANIC_MANURE, 540, 100, "Bay B-2"),
        InventoryItem("INV-04", "PROD-004", "Azospirillum & PSB Bio-Fertilizer", ProductCategory.BIO_FERTILIZER, 160, 30, "Bay C-1")
    )

    val platformStats = PlatformStats(
        totalUsers = 1280,
        totalAdmins = 4,
        totalStaff = 36,
        totalCustomers = 1240,
        totalProducts = 4,
        publishedProductsCount = 4,
        activeBatches = 4,
        completedBatches = 28,
        totalOrders = 460,
        pendingOrders = 12,
        totalInventoryBags = 1290,
        lowStockAlertsCount = 0,
        totalWasteProcessedKg = 52400.0,
        totalFertilizerProducedKg = 21800.0,
        grossRevenue = 642800.0
    )
}
