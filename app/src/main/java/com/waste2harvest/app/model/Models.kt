package com.waste2harvest.app.model

enum class UserRole(val displayName: String, val subtitle: String) {
    ADMIN("Admin", "Full platform analytics, batches, inventory, users & system control"),
    STAFF("Staff", "Manage production batches, processing stages, stock & products"),
    CUSTOMER("Customer", "Browse organic fertilizers, manage cart, place & track orders");

    // Aliases for compatibility
    companion object {
        val FARMER = CUSTOMER
        val WASTE_PROVIDER = CUSTOMER
        val COLLECTOR = STAFF
        val FERTILIZER_PRODUCER = STAFF
    }
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val location: String,
    val greenCredits: Int = 350,
    val totalOrdersCount: Int = 4,
    val rating: Double = 4.9,
    val avatarInitial: String = "U"
)

enum class ProductCategory(val displayName: String) {
    ALL("All Products"),
    COMPOST("Organic Compost"),
    VERMICOMPOST("Vermicompost"),
    ORGANIC_MANURE("Organic Manure"),
    BIO_FERTILIZER("Bio-Fertilizer")
}

data class FertilizerProduct(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val price: Double,
    val bagWeightKg: Double,
    val rating: Double = 4.9,
    val reviewCount: Int = 120,
    val npkRatio: String,
    val description: String,
    val suitableCrops: List<String>,
    val benefits: List<String>,
    val stockQuantity: Int,
    val producerName: String = "Waste2Harvest Bio Plant",
    val isPublished: Boolean = true,
    val isCertifiedOrganic: Boolean = true,
    val badge: String = "100% Organic",
    val imageUrl: String = ""
) {
    // Compatibility helpers
    val stockBags: Int get() = stockQuantity
    val isApproved: Boolean get() = isPublished
    val suitableFor: List<String> get() = suitableCrops
}

enum class WasteType(val title: String, val creditRatePerKg: Double, val description: String) {
    KITCHEN_ORGANIC("Kitchen & Food Scraps", 2.0, "Vegetable peels, leftover food, fruit rinds"),
    FARM_CROP_RESIDUE("Farm Crop Residue", 1.5, "Paddy straw, husk, stalks, harvest biowaste"),
    ANIMAL_MANURE("Cattle & Livestock Manure", 2.5, "Cow dung, goat manure, poultry litter"),
    FOOD_PROCESSING("Food Processing Waste", 3.0, "Juice pulp, sugarcane bagasse, brewery waste"),
    BIOMASS_LEAVES("Biomass & Dry Foliage", 1.2, "Dry leaves, pruned twigs, garden green waste")
}

// 7 Suggested Batch Stages
enum class BatchStage(
    val stageNumber: Int,
    val title: String,
    val description: String,
    val progress: Float
) {
    WASTE_COLLECTION(1, "Waste Collection", "Collecting segregated organic residues & biowaste", 0.14f),
    SORTING(2, "Sorting", "Screening, sorting contaminants & shredding raw biomass", 0.28f),
    PROCESSING(3, "Processing", "Inoculation with microbial bio-culture & mineral blending", 0.43f),
    FERMENTATION(4, "Fermentation", "Aerobic high-temp decomposition at 55-65°C to eliminate pathogens", 0.58f),
    QUALITY_CHECK(5, "Quality Check", "NPK lab analysis, moisture testing & maturity verification", 0.72f),
    PACKAGING(6, "Ready for Packaging", "Granulation, cooling, sieving & packing into bags", 0.86f),
    COMPLETED(7, "Completed", "Batch certified, inventory updated & available for orders", 1.0f);

    fun nextStage(): BatchStage? {
        val stages = values()
        val nextIdx = ordinal + 1
        return if (nextIdx < stages.size) stages[nextIdx] else null
    }
}

// Compatibility alias for previous BatchPhase
typealias BatchPhase = BatchStage

data class BatchProcess(
    val id: String,
    val batchCode: String,
    val wasteType: WasteType,
    val targetProductCategory: ProductCategory,
    val inputWeightKg: Double,
    val stage: BatchStage,
    val estimatedYieldKg: Double,
    val startDate: String,
    val estCompletionDate: String,
    val moisturePercent: Int = 52,
    val temperatureCelsius: Int = 58,
    val qualityScore: Double = 96.5,
    val notes: String = ""
) {
    val phase: BatchStage get() = stage
}

enum class OrderStatus(val displayName: String) {
    PLACED("Order Placed"),
    PROCESSING("Packing at Plant"),
    DISPATCHED("Dispatched for Delivery"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered Successfully"),
    CANCELLED("Cancelled")
}

data class OrderItem(
    val product: FertilizerProduct,
    val quantityBags: Int
) {
    val totalItemPrice: Double get() = product.price * quantityBags
}

data class TrackingStep(
    val title: String,
    val subtitle: String,
    val timestamp: String,
    val isCompleted: Boolean,
    val isCurrent: Boolean
)

data class Order(
    val id: String,
    val orderNumber: String,
    val customerId: String,
    val customerName: String,
    val customerPhone: String = "+91 98765 43210",
    val items: List<OrderItem>,
    val subtotal: Double,
    val discount: Double,
    val deliveryFee: Double,
    val totalAmount: Double,
    val deliveryAddress: String,
    val paymentMethod: String,
    val status: OrderStatus,
    val orderDate: String,
    val estimatedDelivery: String,
    val trackingSteps: List<TrackingStep>
) {
    // Compatibility alias
    val farmerId: String get() = customerId
    val farmerName: String get() = customerName
}

data class InventoryItem(
    val id: String,
    val productId: String,
    val productName: String,
    val category: ProductCategory,
    val stockQuantity: Int,
    val reorderThreshold: Int = 50,
    val warehouseSection: String = "Section A-4",
    val lastUpdated: String = "Today, 10:00 AM"
) {
    val stockBags: Int get() = stockQuantity
    val isLowStock: Boolean get() = stockQuantity <= reorderThreshold
}

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val type: String,
    val isRead: Boolean = false
)

data class TransactionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountOrCredits: String,
    val isCredit: Boolean,
    val date: String
)

data class PlatformStats(
    val totalUsers: Int,
    val totalAdmins: Int,
    val totalStaff: Int,
    val totalCustomers: Int,
    val totalProducts: Int,
    val publishedProductsCount: Int,
    val activeBatches: Int,
    val completedBatches: Int,
    val totalOrders: Int,
    val pendingOrders: Int,
    val totalInventoryBags: Int,
    val lowStockAlertsCount: Int,
    val totalWasteProcessedKg: Double,
    val totalFertilizerProducedKg: Double,
    val grossRevenue: Double
)
