package com.waste2harvest.app.ui.screens.farmer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.OrderStatus
import com.waste2harvest.app.model.ProductCategory
import com.waste2harvest.app.ui.components.ProductCard
import com.waste2harvest.app.ui.components.SectionHeader
import com.waste2harvest.app.ui.components.StatCard
import com.waste2harvest.app.ui.components.StatusBadge
import com.waste2harvest.app.ui.theme.*

@Composable
fun FarmerHomeScreen(
    onNavigateToWaste: () -> Unit,
    onNavigateToMarket: () -> Unit,
    onNavigateToRequests: () -> Unit,
    onNavigateToProduct: (String) -> Unit,
    onNavigateToOrderTracking: (String) -> Unit,
    onAddToCartSuccess: (String) -> Unit
) {
    val user by Waste2HarvestRepository.currentUser.collectAsState()
    val products by Waste2HarvestRepository.products.collectAsState()
    val orders by Waste2HarvestRepository.orders.collectAsState()
    val wasteListings by Waste2HarvestRepository.wasteListings.collectAsState()
    val wasteRequests by Waste2HarvestRepository.wasteRequests.collectAsState()
    val notifications by Waste2HarvestRepository.notifications.collectAsState()

    var selectedCategory by remember { mutableStateOf(ProductCategory.ALL) }

    val activeOrder = orders.firstOrNull { it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED }
    val activeWastePickup = wasteRequests.firstOrNull { it.status != com.waste2harvest.app.model.PickupStatus.DELIVERED_TO_PLANT && it.status != com.waste2harvest.app.model.PickupStatus.CANCELLED }

    val filteredProducts = if (selectedCategory == ProductCategory.ALL) {
        products
    } else {
        products.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Welcome Banner Card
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
                                listOf(ForestGreen900, ForestGreen800, ForestGreen700)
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
                                    text = "Welcome, ${user.name.split(" ").firstOrNull() ?: "Rajesh"}! 🌾",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                                Text(
                                    text = "Eco-Farming & Recycling Network",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen300
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldenHarvest
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Stars,
                                        contentDescription = null,
                                        tint = ForestGreen900,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${user.greenCredits} Eco Points",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen900
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Farming Tip / Advisory Box
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = White.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WbSunny,
                                    contentDescription = null,
                                    tint = GoldenHarvest,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Today's Soil Health Advisory",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = White
                                    )
                                    Text(
                                        text = "Applying Vermicompost now increases moisture retention by 35% during vegetative phase.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForestGreen100
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Notifications Preview Bar
        if (notifications.isNotEmpty()) {
            item {
                val latestNotif = notifications.first()
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ForestGreen100,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(imageVector = Icons.Outlined.Notifications, contentDescription = null, tint = ForestGreen800, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = latestNotif.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ForestGreen900)
                            Text(text = latestNotif.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                        }
                        Text(text = latestNotif.timeAgo, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
        }

        // Active Order / Waste Pickup Card (if present)
        if (activeOrder != null) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onNavigateToOrderTracking(activeOrder.id) }
                        .shadow(3.dp, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = ForestGreen600,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = activeOrder.orderNumber,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen900
                                )
                            }
                            StatusBadge(
                                statusText = activeOrder.status.displayName,
                                statusColor = ForestGreen600
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${activeOrder.items.sumOf { it.quantityBags }} Bags Organic Fertilizer • Expected ${activeOrder.estimatedDelivery}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total: ₹${activeOrder.totalAmount.toInt()}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen800
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ForestGreen50)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Track Live",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen700
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = ForestGreen700,
                                    modifier = Modifier.size(16.dp)
                                )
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
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Soil Health",
                    value = "94%",
                    icon = Icons.Default.Grass,
                    accentColor = ForestGreen600,
                    containerColor = ForestGreen50,
                    modifier = Modifier.weight(1f),
                    subtitle = "High Organic C"
                )
                StatCard(
                    title = "Bio Inputs",
                    value = "${user.totalFertilizerPurchasedKg.toInt()} kg",
                    icon = Icons.Default.Inventory2,
                    accentColor = WarmEarthBrown,
                    containerColor = SurfaceVariantLight,
                    modifier = Modifier.weight(1f),
                    subtitle = "100% Recycled"
                )
            }
        }

        // Section: Nearby Waste & Recycling Opportunities
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeader(
                title = "Nearby Organic Waste",
                actionText = "Explore Waste Hub →",
                onActionClick = onNavigateToWaste
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(wasteListings.take(3)) { listing ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                        modifier = Modifier
                            .width(240.dp)
                            .clickable { onNavigateToWaste() }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = listing.wasteType.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen900,
                                    maxLines = 1
                                )
                                Surface(shape = RoundedCornerShape(6.dp), color = ForestGreen50) {
                                    Text(
                                        text = "${listing.distanceKm} km",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen700,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "⚖️ ${listing.availableQuantityKg.toInt()} kg from ${listing.providerName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Request Lot →",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen700
                            )
                        }
                    }
                }
            }
        }

        // Categories Row
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(
                title = "Fertilizer Marketplace",
                actionText = "Full Catalog →",
                onActionClick = onNavigateToMarket
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ProductCategory.values()) { category ->
                    val isSelected = category == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen800,
                            selectedLabelColor = White,
                            containerColor = SoftCardBg,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) ForestGreen800 else DividerColor
                        )
                    )
                }
            }
        }

        // Products List
        items(filteredProducts) { product ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                ProductCard(
                    product = product,
                    onProductClick = { onNavigateToProduct(product.id) },
                    onAddToCart = {
                        Waste2HarvestRepository.addToCart(product, 1)
                        onAddToCartSuccess(product.name)
                    }
                )
            }
        }
    }
}
