package com.waste2harvest.app.ui.screens.collector

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Navigation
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
import com.waste2harvest.app.model.PickupStatus
import com.waste2harvest.app.model.WasteRequest
import com.waste2harvest.app.ui.components.EmptyStateView
import com.waste2harvest.app.ui.components.StatCard
import com.waste2harvest.app.ui.components.StatusBadge
import com.waste2harvest.app.ui.theme.*

@Composable
fun CollectorDashboardScreen(
    onNavigateToDetails: (String) -> Unit
) {
    val user by Waste2HarvestRepository.currentUser.collectAsState()
    val wasteRequests by Waste2HarvestRepository.wasteRequests.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Pending, 1: Assigned/Active, 2: Completed

    val pendingRequests = wasteRequests.filter { it.status == PickupStatus.PENDING }
    val assignedRequests = wasteRequests.filter { it.status == PickupStatus.ASSIGNED || it.status == PickupStatus.ON_THE_WAY }
    val completedRequests = wasteRequests.filter { it.status == PickupStatus.COLLECTED || it.status == PickupStatus.DELIVERED_TO_PLANT }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Welcome Header Card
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
                                    text = "Hello, ${user.name} 🚚",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                                Text(
                                    text = "Electric Vehicle: MH-31-EV-4210",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen300
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ForestGreen500
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.BatteryChargingFull,
                                        contentDescription = null,
                                        tint = White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "88% EV",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Route Progress Banner
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = White.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Today's Collection Target",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestGreen300
                                    )
                                    Text(
                                        text = "${completedRequests.size}/${wasteRequests.size} Pickups Done",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = White
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = GoldenHarvest
                                ) {
                                    Text(
                                        text = "Route Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen900,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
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
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Pending Pickups",
                    value = "${pendingRequests.size}",
                    icon = Icons.Default.HourglassEmpty,
                    accentColor = StatusPending,
                    containerColor = ForestGreen50,
                    modifier = Modifier.weight(1f),
                    subtitle = "Available nearby"
                )
                StatCard(
                    title = "Collected Today",
                    value = "${completedRequests.sumOf { it.estimatedWeightKg }.toInt()} kg",
                    icon = Icons.Default.Scale,
                    accentColor = ForestGreen600,
                    containerColor = SurfaceVariantLight,
                    modifier = Modifier.weight(1f),
                    subtitle = "Ready for Plant"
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
                    listOf("Pending (${pendingRequests.size})", "Assigned (${assignedRequests.size})", "History (${completedRequests.size})").forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Tab(
                            selected = isSelected,
                            onClick = { selectedTab = index },
                            modifier = Modifier
                                .padding(4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ForestGreen800 else Color.Transparent)
                                .padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) White else TextPrimary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Tab Content
        val currentList = when (selectedTab) {
            0 -> pendingRequests
            1 -> assignedRequests
            else -> completedRequests
        }

        if (currentList.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.CheckCircleOutline,
                    title = when (selectedTab) {
                        0 -> "No Pending Requests"
                        1 -> "No Active Assignments"
                        else -> "No Completed Pickups Yet"
                    },
                    description = when (selectedTab) {
                        0 -> "All biowaste pickup requests in your sector have been assigned."
                        1 -> "Select a pending request and tap 'Accept Pickup' to start your route."
                        else -> "Complete active pickups to see your daily collection history."
                    }
                )
            }
        } else {
            items(currentList) { req ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    CollectorRequestCard(
                        request = req,
                        onViewDetails = { onNavigateToDetails(req.id) },
                        onAccept = {
                            Waste2HarvestRepository.updateRequestStatus(req.id, PickupStatus.ASSIGNED)
                        },
                        onStartRoute = {
                            Waste2HarvestRepository.updateRequestStatus(req.id, PickupStatus.ON_THE_WAY)
                        },
                        onMarkCollected = {
                            Waste2HarvestRepository.updateRequestStatus(req.id, PickupStatus.COLLECTED)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CollectorRequestCard(
    request: WasteRequest,
    onViewDetails: () -> Unit,
    onAccept: () -> Unit,
    onStartRoute: () -> Unit,
    onMarkCollected: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onViewDetails() }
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = ForestGreen700,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = request.wasteType.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                }

                StatusBadge(
                    statusText = request.status.displayName,
                    statusColor = when (request.status) {
                        PickupStatus.COLLECTED, PickupStatus.DELIVERED_TO_PLANT -> StatusCompleted
                        PickupStatus.ON_THE_WAY -> ForestGreen600
                        PickupStatus.ASSIGNED -> StatusProgress
                        else -> StatusPending
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Provider: ${request.providerName}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "⚖️ ${request.estimatedWeightKg.toInt()} kg",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen800
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "📍 ${request.pickupAddress}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "🕒 Slot: ${request.pickupDate} (${request.timeSlot})",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Contextual Action Buttons
            when (request.status) {
                PickupStatus.PENDING -> {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen800,
                            contentColor = White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Accept Pickup Assignment", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
                PickupStatus.ASSIGNED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onViewDetails,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("View Route", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = onStartRoute,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen600)
                        ) {
                            Icon(imageVector = Icons.Outlined.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Start Route", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                PickupStatus.ON_THE_WAY -> {
                    Button(
                        onClick = onMarkCollected,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusActive,
                            contentColor = White
                        )
                    ) {
                        Icon(imageVector = Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Weigh & Confirm Collected", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
                PickupStatus.COLLECTED -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ForestGreen50,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = StatusCompleted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Collected • Transporting to Bio Plant", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ForestGreen800)
                        }
                    }
                }
                else -> {}
            }
        }
    }
}
