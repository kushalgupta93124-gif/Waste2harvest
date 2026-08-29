package com.waste2harvest.app.ui.screens.producer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.*
import com.waste2harvest.app.ui.components.EmptyStateView
import com.waste2harvest.app.ui.components.SectionHeader
import com.waste2harvest.app.ui.components.StatCard
import com.waste2harvest.app.ui.components.StatusBadge
import com.waste2harvest.app.ui.components.SuccessDialog
import com.waste2harvest.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProducerDashboardScreen(
    onNavigateToAddFertilizer: () -> Unit
) {
    val user by Waste2HarvestRepository.currentUser.collectAsState()
    val batches by Waste2HarvestRepository.batches.collectAsState()
    val products by Waste2HarvestRepository.products.collectAsState()
    val orders by Waste2HarvestRepository.orders.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Production Batches, 1: Inventory, 2: Product Management, 3: Orders Fulfillment
    var showCreateBatchDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    // Dialog state
    var selectedWasteType by remember { mutableStateOf(WasteType.KITCHEN_ORGANIC) }
    var targetCategory by remember { mutableStateOf(ProductCategory.COMPOST) }
    var batchInputWeight by remember { mutableStateOf("1500") }
    var batchNotes by remember { mutableStateOf("") }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Staff Action Executed! 🌿",
            message = successMessage,
            buttonText = "Done",
            onDismiss = { showSuccessDialog = false }
        )
    }

    if (showCreateBatchDialog) {
        Dialog(onDismissRequest = { showCreateBatchDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Create Production Batch",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Text(
                        text = "Stage 1: Waste Collection & Inoculation",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "Input Waste Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    WasteType.values().take(3).forEach { type ->
                        val isSelected = selectedWasteType == type
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedWasteType = type }
                                .background(if (isSelected) ForestGreen100 else CreamBackground)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { selectedWasteType = type })
                            Text(text = type.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = batchInputWeight,
                        onValueChange = { batchInputWeight = it },
                        label = { Text("Raw Input Weight (KG)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val weight = batchInputWeight.toDoubleOrNull() ?: 1200.0
                            val newBatch = Waste2HarvestRepository.createBatch(selectedWasteType, targetCategory, weight, batchNotes)
                            showCreateBatchDialog = false
                            successMessage = "Started Batch ${newBatch.batchCode} with ${weight.toInt()} kg! Inoculation & Shredding active."
                            showSuccessDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                    ) {
                        Text("Start Production Batch", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Welcome Header Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(4.dp, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen800)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ForestGreen900, ForestGreen700)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Staff Operations 🏭",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                                Text(
                                    text = "${user.name} • Bio Plant & Processing Ops",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen300
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldenHarvest
                            ) {
                                Text(
                                    text = "Plant Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen900,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showCreateBatchDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen500)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Batch", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onNavigateToAddFertilizer,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = ForestGreen900)
                            ) {
                                Icon(imageVector = Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(16.dp), tint = ForestGreen900)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Product", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Quick Stats Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Active Batches",
                    value = "${batches.count { it.stage != BatchStage.COMPLETED }}",
                    icon = Icons.Default.Science,
                    accentColor = ForestGreen600,
                    containerColor = ForestGreen50,
                    modifier = Modifier.weight(1f),
                    subtitle = "${batches.sumOf { it.inputWeightKg }.toInt()} kg input"
                )
                StatCard(
                    title = "Pending Orders",
                    value = "${orders.count { it.status == OrderStatus.PLACED || it.status == OrderStatus.PROCESSING }}",
                    icon = Icons.Default.LocalShipping,
                    accentColor = WarmEarthBrown,
                    containerColor = SurfaceVariantLight,
                    modifier = Modifier.weight(1f),
                    subtitle = "Packing & Dispatch"
                )
            }
        }

        // Tab Selector Row
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SoftCardBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    indicator = {},
                    divider = {}
                ) {
                    listOf("Batches (${batches.size})", "Inventory", "Products (${products.size})", "Orders (${orders.size})").forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Tab(
                            selected = isSelected,
                            onClick = { selectedTab = index },
                            modifier = Modifier
                                .padding(3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ForestGreen800 else Color.Transparent)
                                .padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) White else TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Tab Contents
        when (selectedTab) {
            0 -> {
                // Active 7-Stage Batches
                items(batches) { batch ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        StaffBatchCard(
                            batch = batch,
                            onAdvance = {
                                Waste2HarvestRepository.advanceBatchStage(batch.id)
                                successMessage = "Batch ${batch.batchCode} advanced to next stage!"
                                showSuccessDialog = true
                            }
                        )
                    }
                }
            }

            1 -> {
                // Inventory Management
                item {
                    SectionHeader(title = "Warehouse Stock Levels")
                }

                items(products) { prod ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = prod.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen900)
                                    Text(text = "${prod.category.displayName} • ${prod.bagWeightKg.toInt()} kg bag", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(text = "NPK: ${prod.npkRatio}", style = MaterialTheme.typography.labelSmall, color = ForestGreen700)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (prod.stockQuantity < 50) Terracotta.copy(alpha = 0.15f) else ForestGreen50
                                    ) {
                                        Text(
                                            text = "${prod.stockQuantity} Bags",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (prod.stockQuantity < 50) Terracotta else ForestGreen800,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        FilledTonalIconButton(
                                            onClick = { Waste2HarvestRepository.updateProductStock(prod.id, -10) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Text("-10", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                        FilledTonalIconButton(
                                            onClick = { Waste2HarvestRepository.updateProductStock(prod.id, 10) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Text("+10", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Products
                item {
                    SectionHeader(
                        title = "Catalog Products",
                        actionText = "+ Add New",
                        onActionClick = onNavigateToAddFertilizer
                    )
                }

                items(products) { product ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen900)
                                    Text(text = "Price: ₹${product.price.toInt()} • Stock: ${product.stockQuantity} Bags", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(text = "NPK: ${product.npkRatio}", style = MaterialTheme.typography.labelSmall, color = ForestGreen700)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (product.isPublished) ForestGreen100 else StatusPending.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = if (product.isPublished) "Published" else "Unpublished",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (product.isPublished) ForestGreen800 else StatusPending,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // Orders Fulfillment
                item {
                    SectionHeader(title = "Customer Order Packing & Dispatch")
                }

                items(orders) { order ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        StaffOrderCard(
                            order = order,
                            onUpdateStatus = { nextStatus ->
                                Waste2HarvestRepository.updateOrderStatus(order.id, nextStatus)
                                successMessage = "Order ${order.orderNumber} updated to ${nextStatus.displayName}!"
                                showSuccessDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StaffBatchCard(
    batch: BatchProcess,
    onAdvance: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = batch.batchCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Text(
                        text = "${batch.wasteType.title} • Input: ${batch.inputWeightKg.toInt()} kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ForestGreen50
                ) {
                    Text(
                        text = "Stage ${batch.stage.stageNumber}/7",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen800,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${batch.stage.title}: ${batch.stage.description}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ForestGreen700
            )

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { batch.stage.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = ForestGreen600,
                trackColor = ForestGreen100
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = CreamBackground) {
                    Text(
                        text = "🌡️ ${batch.temperatureCelsius}°C",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = CreamBackground) {
                    Text(
                        text = "💧 ${batch.moisturePercent}% Moisture",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = CreamBackground) {
                    Text(
                        text = "✨ Quality: ${batch.qualityScore}%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen800,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (batch.stage != BatchStage.COMPLETED) {
                Button(
                    onClick = onAdvance,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                ) {
                    Icon(imageVector = Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Advance to Next Processing Stage", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ForestGreen100,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = ForestGreen700, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Batch Completed • Stock Updated", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ForestGreen800)
                    }
                }
            }
        }
    }
}

@Composable
fun StaffOrderCard(
    order: com.waste2harvest.app.model.Order,
    onUpdateStatus: (OrderStatus) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = order.orderNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen900)
                    Text(text = "Customer: ${order.customerName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                StatusBadge(
                    statusText = order.status.displayName,
                    statusColor = when (order.status) {
                        OrderStatus.DELIVERED -> StatusCompleted
                        OrderStatus.CANCELLED -> StatusCancelled
                        else -> ForestGreen600
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Items: ${order.items.joinToString { "${it.quantityBags}x ${it.product.name}" }}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "📍 Delivery: ${order.deliveryAddress}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            when (order.status) {
                OrderStatus.PLACED -> {
                    Button(
                        onClick = { onUpdateStatus(OrderStatus.PROCESSING) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                    ) {
                        Icon(imageVector = Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Packing at Plant", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                OrderStatus.PROCESSING -> {
                    Button(
                        onClick = { onUpdateStatus(OrderStatus.DISPATCHED) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen600)
                    ) {
                        Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mark Dispatched for Delivery", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                OrderStatus.DISPATCHED -> {
                    Button(
                        onClick = { onUpdateStatus(OrderStatus.DELIVERED) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusCompleted)
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Confirm Farm Handover Delivered", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                OrderStatus.DELIVERED -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ForestGreen50,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = StatusCompleted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delivered Successfully", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ForestGreen800)
                        }
                    }
                }
                else -> {}
            }
        }
    }
}
