package com.waste2harvest.app.ui.screens.admin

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
import com.waste2harvest.app.data.MockDataProvider
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.*
import com.waste2harvest.app.ui.components.SectionHeader
import com.waste2harvest.app.ui.components.StatCard
import com.waste2harvest.app.ui.components.StatusBadge
import com.waste2harvest.app.ui.components.SuccessDialog
import com.waste2harvest.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onRoleSelectClick: (UserRole) -> Unit
) {
    val stats by Waste2HarvestRepository.stats.collectAsState()
    val products by Waste2HarvestRepository.products.collectAsState()
    val batches by Waste2HarvestRepository.batches.collectAsState()
    val orders by Waste2HarvestRepository.orders.collectAsState()
    val inventory by Waste2HarvestRepository.inventory.collectAsState()

    var selectedAdminTab by remember { mutableStateOf(0) } // 0: Overview, 1: Products, 2: Batches, 3: Inventory, 4: Users

    // Dialog States
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showEditProductDialog by remember { mutableStateOf<FertilizerProduct?>(null) }
    var showCreateBatchDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMsg by remember { mutableStateOf("") }

    // Add/Edit Product Form state
    var formName by remember { mutableStateOf("") }
    var formCategory by remember { mutableStateOf(ProductCategory.COMPOST) }
    var formPrice by remember { mutableStateOf("450") }
    var formWeight by remember { mutableStateOf("25") }
    var formNpk by remember { mutableStateOf("N: 2.5% | P: 1.5% | K: 2.0%") }
    var formStock by remember { mutableStateOf("100") }
    var formDescription by remember { mutableStateOf("") }
    var formSuitableCrops by remember { mutableStateOf("Paddy, Wheat, Vegetables") }

    // Batch Form state
    var batchWasteType by remember { mutableStateOf(WasteType.KITCHEN_ORGANIC) }
    var batchTargetCategory by remember { mutableStateOf(ProductCategory.COMPOST) }
    var batchInputWeight by remember { mutableStateOf("1500") }
    var batchNotes by remember { mutableStateOf("") }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Admin Action Completed! 🛡️",
            message = successMsg,
            buttonText = "Done",
            onDismiss = { showSuccessDialog = false }
        )
    }

    // Add / Edit Product Dialog
    if (showAddProductDialog || showEditProductDialog != null) {
        val isEditing = showEditProductDialog != null
        val editingProduct = showEditProductDialog

        LaunchedEffect(editingProduct) {
            if (editingProduct != null) {
                formName = editingProduct.name
                formCategory = editingProduct.category
                formPrice = editingProduct.price.toInt().toString()
                formWeight = editingProduct.bagWeightKg.toInt().toString()
                formNpk = editingProduct.npkRatio
                formStock = editingProduct.stockQuantity.toString()
                formDescription = editingProduct.description
                formSuitableCrops = editingProduct.suitableCrops.joinToString(", ")
            } else {
                formName = ""
                formCategory = ProductCategory.COMPOST
                formPrice = "450"
                formWeight = "25"
                formNpk = "N: 2.5% | P: 1.5% | K: 2.0%"
                formStock = "100"
                formDescription = ""
                formSuitableCrops = "Paddy, Wheat, Vegetables"
            }
        }

        Dialog(onDismissRequest = {
            showAddProductDialog = false
            showEditProductDialog = null
        }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = if (isEditing) "Edit Fertilizer Product" else "Add New Fertilizer Product",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen900
                        )
                        Text(
                            text = "Set marketplace pricing, inventory & NPK formulation",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = formName,
                            onValueChange = { formName = it },
                            label = { Text("Product Name") },
                            placeholder = { Text("e.g. Bio-Gold Enriched Compost") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Text(text = "Category", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ProductCategory.values().filter { it != ProductCategory.ALL }) { cat ->
                                FilterChip(
                                    selected = formCategory == cat,
                                    onClick = { formCategory = cat },
                                    label = { Text(cat.displayName, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = formPrice,
                                onValueChange = { formPrice = it },
                                label = { Text("Price (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = formWeight,
                                onValueChange = { formWeight = it },
                                label = { Text("Weight (KG)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = formStock,
                                onValueChange = { formStock = it },
                                label = { Text("Stock Quantity (Bags)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = formNpk,
                                onValueChange = { formNpk = it },
                                label = { Text("NPK Ratio") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = formSuitableCrops,
                            onValueChange = { formSuitableCrops = it },
                            label = { Text("Suitable Crops (comma separated)") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = formDescription,
                            onValueChange = { formDescription = it },
                            label = { Text("Description & Usage") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                val price = formPrice.toDoubleOrNull() ?: 450.0
                                val weight = formWeight.toDoubleOrNull() ?: 25.0
                                val stock = formStock.toIntOrNull() ?: 100
                                val crops = formSuitableCrops.split(",").map { it.trim() }.filter { it.isNotBlank() }

                                if (isEditing && editingProduct != null) {
                                    Waste2HarvestRepository.editProduct(
                                        productId = editingProduct.id,
                                        name = formName.ifBlank { editingProduct.name },
                                        category = formCategory,
                                        price = price,
                                        bagWeightKg = weight,
                                        npkRatio = formNpk,
                                        description = formDescription.ifBlank { editingProduct.description },
                                        suitableCrops = crops.ifEmpty { editingProduct.suitableCrops },
                                        stockQuantity = stock
                                    )
                                    successMsg = "Product '${formName.ifBlank { editingProduct.name }}' updated successfully!"
                                } else {
                                    val newP = Waste2HarvestRepository.addProduct(
                                        name = formName.ifBlank { "Organic Micro Bio-Fertilizer" },
                                        category = formCategory,
                                        price = price,
                                        bagWeightKg = weight,
                                        npkRatio = formNpk,
                                        description = formDescription.ifBlank { "High-grade organic fertilizer formulated from recycled agro-waste." },
                                        suitableCrops = crops,
                                        benefits = listOf("100% Organic", "Enriches soil microbiology"),
                                        stockQuantity = stock
                                    )
                                    successMsg = "Created product '${newP.name}' (#${newP.id}) and published to marketplace!"
                                }

                                showAddProductDialog = false
                                showEditProductDialog = null
                                showSuccessDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                        ) {
                            Text(if (isEditing) "Save Changes" else "Publish to Marketplace", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Create Batch Dialog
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
                        text = "Initialize organic waste decomposition pipeline",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "Select Input Waste Stream", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))

                    WasteType.values().take(3).forEach { type ->
                        val isSelected = batchWasteType == type
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { batchWasteType = type }
                                .background(if (isSelected) ForestGreen100 else CreamBackground)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { batchWasteType = type })
                            Text(text = type.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = batchInputWeight,
                        onValueChange = { batchInputWeight = it },
                        label = { Text("Input Waste Weight (KG)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val weight = batchInputWeight.toDoubleOrNull() ?: 1500.0
                            val batch = Waste2HarvestRepository.createBatch(batchWasteType, batchTargetCategory, weight, batchNotes)
                            showCreateBatchDialog = false
                            successMsg = "Created Batch ${batch.batchCode} in Stage 1: Waste Collection!"
                            showSuccessDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                    ) {
                        Text("Start Batch Processing", fontWeight = FontWeight.Bold)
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
        // Platform Command Center Banner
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
                                    text = "Platform Command Center 🛡️",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                                Text(
                                    text = "Waste2Harvest System Operations & Oversight",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen300
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldenHarvest
                            ) {
                                Text(
                                    text = "Live Enterprise Mode",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen900,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showAddProductDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen500)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Product", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showCreateBatchDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = ForestGreen900)
                            ) {
                                Icon(imageVector = Icons.Default.Science, contentDescription = null, modifier = Modifier.size(16.dp), tint = ForestGreen900)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Batch", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Overview Metrics: Total Users, Total Products, Active Batches, Total Orders
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Total Users",
                    value = "${stats.totalUsers}",
                    icon = Icons.Default.People,
                    accentColor = ForestGreen600,
                    containerColor = ForestGreen50,
                    modifier = Modifier.weight(1f),
                    subtitle = "${stats.totalCustomers} Customers • ${stats.totalStaff} Staff"
                )
                StatCard(
                    title = "Total Products",
                    value = "${products.size}",
                    icon = Icons.Default.Inventory2,
                    accentColor = WarmEarthBrown,
                    containerColor = SurfaceVariantLight,
                    modifier = Modifier.weight(1f),
                    subtitle = "${products.count { it.isPublished }} Published"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Active Batches",
                    value = "${batches.count { it.stage != BatchStage.COMPLETED }}",
                    icon = Icons.Default.Science,
                    accentColor = StatusProgress,
                    containerColor = SurfaceVariantLight,
                    modifier = Modifier.weight(1f),
                    subtitle = "${batches.sumOf { it.inputWeightKg }.toInt()} kg in Pipeline"
                )
                StatCard(
                    title = "Total Orders",
                    value = "${orders.size}",
                    icon = Icons.Default.LocalShipping,
                    accentColor = GoldenHarvest,
                    containerColor = ForestGreen50,
                    modifier = Modifier.weight(1f),
                    subtitle = "₹${stats.grossRevenue.toInt()} Turnover"
                )
            }
        }

        // Tab Navigation
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SoftCardBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                TabRow(
                    selectedTabIndex = selectedAdminTab,
                    containerColor = Color.Transparent,
                    indicator = {},
                    divider = {}
                ) {
                    listOf("Products (${products.size})", "Batches (${batches.size})", "Inventory", "Users (${stats.totalUsers})", "Orders (${orders.size})").forEachIndexed { index, title ->
                        val isSelected = selectedAdminTab == index
                        Tab(
                            selected = isSelected,
                            onClick = { selectedAdminTab = index },
                            modifier = Modifier
                                .padding(2.dp)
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
        when (selectedAdminTab) {
            0 -> {
                // Product Management Quick View
                item {
                    SectionHeader(
                        title = "Manage Fertilizer Products",
                        actionText = "+ Add New",
                        onActionClick = { showAddProductDialog = true }
                    )
                }

                items(products) { product ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        AdminProductCard(
                            product = product,
                            onEdit = { showEditProductDialog = product },
                            onTogglePublish = {
                                Waste2HarvestRepository.togglePublishProduct(product.id)
                                successMsg = "Product '${product.name}' is now ${if (!product.isPublished) "Published" else "Unpublished"}!"
                                showSuccessDialog = true
                            },
                            onStockAdjust = { delta ->
                                Waste2HarvestRepository.updateProductStock(product.id, delta)
                            }
                        )
                    }
                }
            }

            1 -> {
                // Batches (7 Stages)
                item {
                    SectionHeader(
                        title = "7-Stage Batch Pipelines",
                        actionText = "+ New Batch",
                        onActionClick = { showCreateBatchDialog = true }
                    )
                }

                items(batches) { batch ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        AdminBatchCard(
                            batch = batch,
                            onAdvance = {
                                Waste2HarvestRepository.advanceBatchStage(batch.id)
                                successMsg = "Batch ${batch.batchCode} advanced to next stage!"
                                showSuccessDialog = true
                            }
                        )
                    }
                }
            }

            2 -> {
                // Inventory Overview
                item {
                    SectionHeader(title = "Warehouse Stock & Inventory Overview")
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
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = prod.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen900)
                                    Text(text = "Category: ${prod.category.displayName} • ₹${prod.price.toInt()} per bag", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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

            3 -> {
                // User Directory
                item {
                    SectionHeader(title = "Platform User Stakeholders")
                }

                items(MockDataProvider.mockUsers) { user ->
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
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = ForestGreen100,
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                            Text(
                                                text = when (user.role) {
                                                    UserRole.ADMIN -> "🛡️"
                                                    UserRole.STAFF -> "🏭"
                                                    UserRole.CUSTOMER -> "🌾"
                                                },
                                                fontSize = 18.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = user.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(text = "${user.role.displayName} • ${user.email}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }

                                Button(
                                    onClick = {
                                        Waste2HarvestRepository.switchRole(user.role)
                                        onRoleSelectClick(user.role)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen600),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Switch To", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                // Orders
                item {
                    SectionHeader(title = "Customer Fertilizer Orders")
                }

                items(orders) { order ->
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = order.orderNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen900)
                                    Text(text = "Customer: ${order.customerName} • Total: ₹${order.totalAmount.toInt()}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(text = "📍 ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                                StatusBadge(statusText = order.status.displayName, statusColor = ForestGreen600)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminProductCard(
    product: FertilizerProduct,
    onEdit: () -> Unit,
    onTogglePublish: () -> Unit,
    onStockAdjust: (Int) -> Unit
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Text(
                        text = "${product.category.displayName} • ${product.bagWeightKg.toInt()} kg bag",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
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

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Price: ₹${product.price.toInt()}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen800
                )
                Text(
                    text = "Stock: ${product.stockQuantity} Bags",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "NPK: ${product.npkRatio}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit Details", style = MaterialTheme.typography.labelSmall)
                }

                Button(
                    onClick = onTogglePublish,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (product.isPublished) ForestGreen800 else ForestGreen600
                    )
                ) {
                    Text(
                        text = if (product.isPublished) "Unpublish" else "Publish",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AdminBatchCard(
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
                        text = "Input: ${batch.inputWeightKg.toInt()} kg ${batch.wasteType.title}",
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
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CreamBackground,
                    modifier = Modifier.padding(2.dp)
                ) {
                    Text(
                        text = "🌡️ ${batch.temperatureCelsius}°C",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CreamBackground,
                    modifier = Modifier.padding(2.dp)
                ) {
                    Text(
                        text = "💧 ${batch.moisturePercent}% Moisture",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CreamBackground,
                    modifier = Modifier.padding(2.dp)
                ) {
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
                        Text("Batch Completed • Added to Inventory", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ForestGreen800)
                    }
                }
            }
        }
    }
}
