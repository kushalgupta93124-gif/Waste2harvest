package com.waste2harvest.app.ui.screens.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.PickupStatus
import com.waste2harvest.app.model.WasteRequest
import com.waste2harvest.app.ui.components.EmptyStateView
import com.waste2harvest.app.ui.components.StatusBadge
import com.waste2harvest.app.ui.theme.*

@Composable
fun ProviderTrackScreen(
    requestId: String,
    onBackClick: () -> Unit
) {
    val wasteRequests by Waste2HarvestRepository.wasteRequests.collectAsState()
    val request = wasteRequests.find { it.id == requestId } ?: wasteRequests.firstOrNull()

    if (request == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground)
        ) {
            EmptyStateView(
                icon = Icons.Default.Warning,
                title = "Request Not Found",
                description = "Could not locate this pickup request.",
                buttonText = "Back to Overview",
                onButtonClick = onBackClick
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ForestGreen50)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ForestGreen800
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Track Waste Pickup",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen900
                )
                Text(
                    text = "Request ID: ${request.id}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp)
        ) {
            // Status Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = request.wasteType.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen900
                                )
                                Text(
                                    text = "Estimated Weight: ${request.estimatedWeightKg.toInt()} kg",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(
                                statusText = request.status.displayName,
                                statusColor = when (request.status) {
                                    PickupStatus.COLLECTED, PickupStatus.DELIVERED_TO_PLANT -> StatusCompleted
                                    PickupStatus.CANCELLED -> StatusCancelled
                                    else -> ForestGreen600
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GoldenHarvest.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = null,
                                    tint = WarmEarthBrown,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Reward Earned on Completion",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmEarthBrown
                                    )
                                    Text(
                                        text = "+${request.estimatedCredits} Green Credits",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen900
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Assigned Collector Card (if assigned)
            if (request.collectorName != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = ForestGreen600,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = request.collectorName ?: "Assigned Collector",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Vehicle: ${request.vehicleNumber ?: "Electric Carrier"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            FilledTonalIconButton(
                                onClick = { /* Mock call */ },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = ForestGreen50
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Call,
                                    contentDescription = "Call Collector",
                                    tint = ForestGreen800
                                )
                            }
                        }
                    }
                }
            }

            // Live Pickup Progress Stepper
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Pickup Lifecycle",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen900
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        val steps = listOf(
                            Triple("Request Logged", "Biowaste pickup requested for ${request.pickupDate}", true),
                            Triple("Collector Assigned", request.collectorName?.let { "Assigned to $it" } ?: "Finding nearest electric collector", request.status != PickupStatus.PENDING),
                            Triple("On the Way to Location", "Carrier navigating to ${request.pickupAddress.take(24)}...", request.status == PickupStatus.ON_THE_WAY || request.status == PickupStatus.COLLECTED || request.status == PickupStatus.DELIVERED_TO_PLANT),
                            Triple("Waste Weighed & Collected", "Digital weight verified & green credits credited", request.status == PickupStatus.COLLECTED || request.status == PickupStatus.DELIVERED_TO_PLANT),
                            Triple("Delivered to Fertilizer Plant", "Batch unloaded for microbial composting", request.status == PickupStatus.DELIVERED_TO_PLANT)
                        )

                        steps.forEachIndexed { index, (title, desc, isDone) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(28.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (isDone) ForestGreen700 else DividerColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isDone) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }

                                    if (index < steps.size - 1) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(36.dp)
                                                .background(if (isDone) ForestGreen700 else DividerColor)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.padding(bottom = if (index == steps.size - 1) 0.dp else 12.dp)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isDone) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isDone) ForestGreen900 else TextSecondary
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pickup Details
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Pickup Location & Notes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen900
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "📍 ${request.pickupAddress}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        if (request.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "📝 Note: ${request.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
