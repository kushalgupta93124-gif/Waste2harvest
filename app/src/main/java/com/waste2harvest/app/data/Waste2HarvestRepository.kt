package com.waste2harvest.app.data

import com.waste2harvest.app.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object Waste2HarvestRepository {

    private val _currentUser = MutableStateFlow(MockDataProvider.mockUsers[2]) // Default: Customer
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    private val _currentRole = MutableStateFlow(UserRole.CUSTOMER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _products = MutableStateFlow(MockDataProvider.initialProducts)
    val products: StateFlow<List<FertilizerProduct>> = _products.asStateFlow()

    private val _cart = MutableStateFlow<List<OrderItem>>(
        listOf(
            OrderItem(product = MockDataProvider.initialProducts[0], quantityBags = 2),
            OrderItem(product = MockDataProvider.initialProducts[1], quantityBags = 1)
        )
    )
    val cart: StateFlow<List<OrderItem>> = _cart.asStateFlow()

    private val _batches = MutableStateFlow(MockDataProvider.initialBatches)
    val batches: StateFlow<List<BatchProcess>> = _batches.asStateFlow()

    private val _orders = MutableStateFlow(MockDataProvider.initialOrders)
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _inventory = MutableStateFlow(MockDataProvider.initialInventory)
    val inventory: StateFlow<List<InventoryItem>> = _inventory.asStateFlow()

    private val _stats = MutableStateFlow(MockDataProvider.platformStats)
    val stats: StateFlow<PlatformStats> = _stats.asStateFlow()

    // Switch Role
    fun switchRole(role: UserRole) {
        _currentRole.value = role
        val matchedUser = MockDataProvider.mockUsers.find { it.role == role }
            ?: MockDataProvider.mockUsers[0].copy(role = role)
        _currentUser.value = matchedUser
    }

    // Role-based Login
    fun loginAs(name: String, email: String, role: UserRole) {
        val matchedUser = MockDataProvider.mockUsers.find { it.role == role }
        val user = matchedUser?.copy(
            name = name.ifBlank { matchedUser.name },
            email = email.ifBlank { matchedUser.email }
        ) ?: User(
            id = "USR-${System.currentTimeMillis() % 10000}",
            name = name.ifBlank { role.displayName },
            email = email.ifBlank { "${role.name.lowercase()}@waste2harvest.com" },
            phone = "+91 98000 00000",
            role = role,
            location = "Regional Agritech Centre",
            avatarInitial = if (name.isNotBlank()) name.first().uppercase() else role.displayName.first().uppercase()
        )
        _currentUser.value = user
        _currentRole.value = role
    }

    // ==========================================
    // Product Management (Admin & Staff)
    // ==========================================
    fun addProduct(
        name: String,
        category: ProductCategory,
        price: Double,
        bagWeightKg: Double,
        npkRatio: String,
        description: String,
        suitableCrops: List<String>,
        benefits: List<String>,
        stockQuantity: Int
    ): FertilizerProduct {
        val newProduct = FertilizerProduct(
            id = "PROD-${(100..999).random()}",
            name = name,
            category = category,
            price = price,
            bagWeightKg = bagWeightKg,
            rating = 5.0,
            reviewCount = 1,
            npkRatio = npkRatio.ifBlank { "N: 2.0% | P: 1.5% | K: 2.0%" },
            description = description,
            suitableCrops = suitableCrops.ifEmpty { listOf("All Field Crops", "Vegetables", "Horticulture") },
            benefits = benefits.ifEmpty { listOf("100% Certified Organic", "Improves long-term soil structure") },
            stockQuantity = stockQuantity,
            producerName = "Waste2Harvest Plant Operations",
            isPublished = true,
            isCertifiedOrganic = true,
            badge = "New Launch"
        )
        _products.value = listOf(newProduct) + _products.value

        // Update stats
        _stats.value = _stats.value.copy(
            totalProducts = _products.value.size,
            publishedProductsCount = _products.value.count { it.isPublished },
            totalInventoryBags = _products.value.sumOf { it.stockQuantity }
        )

        return newProduct
    }

    fun editProduct(
        productId: String,
        name: String,
        category: ProductCategory,
        price: Double,
        bagWeightKg: Double,
        npkRatio: String,
        description: String,
        suitableCrops: List<String>,
        stockQuantity: Int
    ) {
        _products.value = _products.value.map { prod ->
            if (prod.id == productId) {
                prod.copy(
                    name = name,
                    category = category,
                    price = price,
                    bagWeightKg = bagWeightKg,
                    npkRatio = npkRatio,
                    description = description,
                    suitableCrops = suitableCrops,
                    stockQuantity = stockQuantity
                )
            } else prod
        }

        _stats.value = _stats.value.copy(
            totalInventoryBags = _products.value.sumOf { it.stockQuantity }
        )
    }

    fun togglePublishProduct(productId: String) {
        _products.value = _products.value.map { prod ->
            if (prod.id == productId) {
                prod.copy(isPublished = !prod.isPublished)
            } else prod
        }
        _stats.value = _stats.value.copy(
            publishedProductsCount = _products.value.count { it.isPublished }
        )
    }

    fun updateProductPrice(productId: String, newPrice: Double) {
        _products.value = _products.value.map { prod ->
            if (prod.id == productId) prod.copy(price = newPrice) else prod
        }
    }

    fun updateProductStock(productId: String, deltaStock: Int) {
        _products.value = _products.value.map { prod ->
            if (prod.id == productId) {
                val newStock = (prod.stockQuantity + deltaStock).coerceAtLeast(0)
                prod.copy(stockQuantity = newStock)
            } else prod
        }
        _stats.value = _stats.value.copy(
            totalInventoryBags = _products.value.sumOf { it.stockQuantity }
        )
    }

    // ==========================================
    // Batch Management (Staff & Admin)
    // ==========================================
    fun createBatch(
        wasteType: WasteType,
        targetCategory: ProductCategory,
        inputWeightKg: Double,
        notes: String
    ): BatchProcess {
        val newBatch = BatchProcess(
            id = "BAT-${(100..999).random()}",
            batchCode = "BAT-${targetCategory.name.take(4)}-${(1000..9999).random()}",
            wasteType = wasteType,
            targetProductCategory = targetCategory,
            inputWeightKg = inputWeightKg,
            stage = BatchStage.WASTE_COLLECTION,
            estimatedYieldKg = inputWeightKg * 0.42,
            startDate = "Today",
            estCompletionDate = "In 21 Days",
            moisturePercent = 55,
            temperatureCelsius = 36,
            qualityScore = 95.0,
            notes = notes
        )
        _batches.value = listOf(newBatch) + _batches.value
        _stats.value = _stats.value.copy(
            activeBatches = _batches.value.count { it.stage != BatchStage.COMPLETED },
            totalWasteProcessedKg = _stats.value.totalWasteProcessedKg + inputWeightKg
        )
        return newBatch
    }

    fun advanceBatchStage(batchId: String) {
        _batches.value = _batches.value.map { batch ->
            if (batch.id == batchId) {
                val next = batch.stage.nextStage() ?: BatchStage.COMPLETED
                val nextTemp = when (next) {
                    BatchStage.FERMENTATION -> 64
                    BatchStage.QUALITY_CHECK -> 30
                    BatchStage.PACKAGING -> 26
                    BatchStage.COMPLETED -> 24
                    else -> 38
                }
                val nextMoisture = when (next) {
                    BatchStage.QUALITY_CHECK -> 35
                    BatchStage.PACKAGING -> 14
                    BatchStage.COMPLETED -> 12
                    else -> 56
                }
                batch.copy(
                    stage = next,
                    temperatureCelsius = nextTemp,
                    moisturePercent = nextMoisture
                )
            } else batch
        }

        val completedCount = _batches.value.count { it.stage == BatchStage.COMPLETED }
        val activeCount = _batches.value.size - completedCount
        _stats.value = _stats.value.copy(
            activeBatches = activeCount,
            completedBatches = completedCount
        )
    }

    // ==========================================
    // Cart Management (Customer)
    // ==========================================
    fun addToCart(product: FertilizerProduct, quantity: Int = 1) {
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            val existing = current[index]
            current[index] = existing.copy(quantityBags = existing.quantityBags + quantity)
        } else {
            current.add(OrderItem(product, quantity))
        }
        _cart.value = current
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            val existing = current[index]
            val newQty = existing.quantityBags + delta
            if (newQty <= 0) {
                current.removeAt(index)
            } else {
                current[index] = existing.copy(quantityBags = newQty)
            }
            _cart.value = current
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    // ==========================================
    // Orders & Checkout (Customer, Staff, Admin)
    // ==========================================
    fun placeOrder(
        deliveryAddress: String,
        paymentMethod: String,
        discountApplied: Double = 100.0
    ): Order {
        val currentCart = _cart.value
        val subtotal = currentCart.sumOf { it.totalItemPrice }
        val finalAmount = (subtotal - discountApplied).coerceAtLeast(0.0)

        val newOrder = Order(
            id = "ORD-${UUID.randomUUID().toString().take(6).uppercase()}",
            orderNumber = "W2H-ORD-${(1000..9999).random()}",
            customerId = _currentUser.value.id,
            customerName = _currentUser.value.name,
            customerPhone = _currentUser.value.phone,
            items = currentCart.toList(),
            subtotal = subtotal,
            discount = discountApplied,
            deliveryFee = 0.0,
            totalAmount = finalAmount,
            deliveryAddress = deliveryAddress.ifBlank { "Green Haven Farm Estate" },
            paymentMethod = paymentMethod,
            status = OrderStatus.PLACED,
            orderDate = "Today, Just now",
            estimatedDelivery = "In 2-3 Days",
            trackingSteps = listOf(
                TrackingStep("Order Confirmed", "Your fertilizer order has been placed", "Just now", true, true),
                TrackingStep("Packing at Production Plant", "Preparing certified organic bags", "Pending", false, false),
                TrackingStep("Dispatched via Eco-Transport", "Will be assigned to nearest electric carrier", "Pending", false, false),
                TrackingStep("Out for Delivery", "Delivering directly to farm location", "Pending", false, false),
                TrackingStep("Delivered to Farm", "Safe handover & digital invoice", "Pending", false, false)
            )
        )

        _orders.value = listOf(newOrder) + _orders.value
        _cart.value = emptyList()

        // Update product stock counts
        newOrder.items.forEach { item ->
            updateProductStock(item.product.id, -item.quantityBags)
        }

        // Update platform stats
        _stats.value = _stats.value.copy(
            totalOrders = _orders.value.size,
            grossRevenue = _stats.value.grossRevenue + finalAmount
        )

        return newOrder
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        _orders.value = _orders.value.map { order ->
            if (order.id == orderId) {
                val updatedSteps = order.trackingSteps.map { step ->
                    when (newStatus) {
                        OrderStatus.PLACED -> step.copy(isCompleted = step.title.contains("Confirmed"), isCurrent = step.title.contains("Confirmed"))
                        OrderStatus.PROCESSING -> step.copy(isCompleted = step.title.contains("Confirmed") || step.title.contains("Pack"), isCurrent = step.title.contains("Pack"))
                        OrderStatus.DISPATCHED -> step.copy(isCompleted = !step.title.contains("Out") && !step.title.contains("Delivered"), isCurrent = step.title.contains("Dispatched"))
                        OrderStatus.OUT_FOR_DELIVERY -> step.copy(isCompleted = !step.title.contains("Delivered"), isCurrent = step.title.contains("Out"))
                        OrderStatus.DELIVERED -> step.copy(isCompleted = true, isCurrent = false)
                        OrderStatus.CANCELLED -> step
                    }
                }
                order.copy(status = newStatus, trackingSteps = updatedSteps)
            } else order
        }
    }
}
