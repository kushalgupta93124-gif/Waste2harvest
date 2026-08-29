package com.waste2harvest.app.ui.screens.farmer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.window.Dialog
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.WasteListing
import com.waste2harvest.app.model.WasteType
import com.waste2harvest.app.ui.components.EmptyStateView
import com.waste2harvest.app.ui.components.SectionHeader
import com.waste2harvest.app.ui.components.StatCard
import com.waste2harvest.app.ui.components.SuccessDialog
import com.waste2harvest.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerWasteScreen(
    onRequestCollectionClick: () -> Unit,
    onViewMyRequestsClick: () -> Unit
) {
    val user by Waste2HarvestRepository.currentUser.collectAsState()
    val wasteListings by Waste2HarvestRepository.wasteListings.collectAsState()
    val wasteRequirements by Waste2HarvestRepository.wasteRequirements.collectAsState()

    var showCreateRequirementDialog by remember { mutableStateOf(false) }
    var selectedWasteType by remember { mutableStateOf(WasteType.ANIMAL_MANURE) }
    var quantityInput by remember { mutableStateOf("300") }
    var farmLocation by remember { mutableStateOf(user.location) }
    var targetDate by remember { mutableStateOf("In 5 Days") }
    var notes by remember { mutableStateOf("") }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMsg by remember { mutableStateOf("") }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Requirement Published! 🌾",
            message = successMsg,
            buttonText = "Done",
            onDismiss = { showSuccessDialog = false }
        )
    }

    if (showCreateRequirementDialog) {
        Dialog(onDismissRequest = { showCreateRequirementDialog = false }) {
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
                        text = "Create Waste Requirement",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Text(
                        text = "Broadcast manure / biomass need to nearby providers",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "Select Needed Waste Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))

                    WasteType.values().take(3).forEach { type ->
                        val isSelected = selectedWasteType == type
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedWasteType = type }
                                .background(if (isSelected) ForestGreen100 else CreamBackground)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { selectedWasteType = type })
                            Text(text = type.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = quantityInput,
                        onValueChange = { quantityInput = it },
                        label = { Text("Required Quantity (KG)") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Farm Notes / Usage Purpose") },
                        placeholder = { Text("e.g. For vermicompost bed or mulch") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val qty = quantityInput.toDoubleOrNull() ?: 200.0
                            val req = Waste2HarvestRepository.createWasteRequirement(
                                wasteType = selectedWasteType,
                                quantityKg = qty,
                                location = farmLocation,
                                targetDate = targetDate,
                                notes = notes
                            )
                            showCreateRequirementDialog = false
                            successMsg = "Posted requirement for ${qty.toInt()} kg of ${selectedWasteType.title} (#${req.id}). Nearby providers notified!"
                            showSuccessDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                    ) {
                        Text("Publish Requirement", fontWeight = FontWeight.Bold)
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
        // Top Banner Card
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
                                    text = "Organic Waste Network 🌾",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                                Text(
                                    text = "Acquire raw compostable waste & request disposal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen300
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showCreateRequirementDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen500)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Post Requirement", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onRequestCollectionClick,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = ForestGreen900)
                            ) {
                                Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp), tint = ForestGreen900)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Request Pickup", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
                    title = "Available Nearby",
                    value = "${wasteListings.sumOf { it.availableQuantityKg }.toInt()} kg",
                    icon = Icons.Default.DeleteSweep,
                    accentColor = ForestGreen600,
                    containerColor = ForestGreen50,
                    modifier = Modifier.weight(1f),
                    subtitle = "4 Active Providers"
                )
                StatCard(
                    title = "My Requirements",
                    value = "${wasteRequirements.size}",
                    icon = Icons.Default.FormatListBulleted,
                    accentColor = WarmEarthBrown,
                    containerColor = SurfaceVariantLight,
                    modifier = Modifier.weight(1f),
                    subtitle = "1 Fulfilled"
                )
            }
        }

        // Section: Available Organic Waste Listings
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(
                title = "Available Organic Waste Listings",
                actionText = "View All Requests",
                onActionClick = onViewMyRequestsClick
            )
        }

        items(wasteListings) { listing ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                WasteListingCard(
                    listing = listing,
                    onRequestClaim = {
                        successMsg = "Claim request sent to ${listing.providerName} for ${listing.availableQuantityKg.toInt()} kg of ${listing.wasteType.title}!"
                        showSuccessDialog = true
                    }
                )
            }
        }

        // Section: Active Farmer Requirements
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(
                title = "My Waste Requirements",
                actionText = "+ Post New",
                onActionClick = { showCreateRequirementDialog = true }
            )
        }

        items(wasteRequirements) { req ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                    modifier = Modifier.fillMaxWidth()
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
                            Text(
                                text = req.wasteType.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen900
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (req.isFulfilled) ForestGreen100 else StatusPending.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = if (req.isFulfilled) "Fulfilled" else "Searching Providers",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (req.isFulfilled) ForestGreen700 else StatusPending,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "${req.requiredQuantityKg.toInt()} KG needed • Target: ${req.targetDate}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )

                        if (req.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "📝 ${req.notes}",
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

@Composable
fun WasteListingCard(
    listing: WasteListing,
    onRequestClaim: () -> Unit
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = ForestGreen100,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Park,
                                contentDescription = null,
                                tint = ForestGreen800,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = listing.wasteType.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen900
                        )
                        Text(
                            text = "Provider: ${listing.providerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ForestGreen50
                ) {
                    Text(
                        text = "${listing.distanceKm} km away",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen700,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚖️ ${listing.availableQuantityKg.toInt()} kg available",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "📅 ${listing.availableDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "📍 ${listing.location}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onRequestClaim,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen800,
                    contentColor = White
                )
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Request Waste Lot for Farm Composting", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
