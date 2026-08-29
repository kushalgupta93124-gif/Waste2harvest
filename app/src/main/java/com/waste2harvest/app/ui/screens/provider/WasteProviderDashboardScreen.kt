package com.waste2harvest.app.ui.screens.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.waste2harvest.app.model.PickupStatus
import com.waste2harvest.app.model.WasteRequest
import com.waste2harvest.app.model.WasteType
import com.waste2harvest.app.ui.components.EmptyStateView
import com.waste2harvest.app.ui.components.SectionHeader
import com.waste2harvest.app.ui.components.StatCard
import com.waste2harvest.app.ui.components.StatusBadge
import com.waste2harvest.app.ui.components.SuccessDialog
import com.waste2harvest.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WasteProviderDashboardScreen(
    onNavigateToRequest: () -> Unit,
    onNavigateToTrack: (String) -> Unit
) {
    val user by Waste2HarvestRepository.currentUser.collectAsState()
    val wasteRequests by Waste2HarvestRepository.wasteRequests.collectAsState()
    val wasteListings by Waste2HarvestRepository.wasteListings.collectAsState()
    val transactions by Waste2HarvestRepository.transactions.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: My Waste, 1: Pickup Requests, 2: Collection Status, 3: Earnings
    var showAddWasteDialog by remember { mutableStateOf(false) }

    // Dialog state for adding waste
    var newWasteType by remember { mutableStateOf(WasteType.KITCHEN_ORGANIC) }
    var newQuantity by remember { mutableStateOf("60") }
    var newLocation by remember { mutableStateOf(user.location) }
    var newAvailableDate by remember { mutableStateOf("Tomorrow, 09:00 AM") }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMsg by remember { mutableStateOf("") }

    val activeRequests = wasteRequests.filter {
        it.status == PickupStatus.PENDING || it.status == PickupStatus.ACCEPTED || it.status == PickupStatus.ON_THE_WAY
    }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Action Successful! 🌿",
            message = successMsg,
            buttonText = "Done",
            onDismiss = { showSuccessDialog = false }
        )
    }

    if (showAddWasteDialog) {
        Dialog(onDismissRequest = { showAddWasteDialog = false }) {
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
                        text = "Add Agricultural / Organic Waste",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Text(
                        text = "List biowaste for pickup or nearby farm recycling",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "Waste Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))

                    WasteType.values().take(3).forEach { type ->
                        val isSelected = newWasteType == type
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { newWasteType = type }
                                .background(if (isSelected) ForestGreen100 else CreamBackground)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { newWasteType = type })
                            Text(text = type.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newQuantity,
                        onValueChange = { newQuantity = it },
                        label = { Text("Quantity in Kilograms (KG)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newLocation,
                        onValueChange = { newLocation = it },
                        label = { Text("Location / Pickup Address") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newAvailableDate,
                        onValueChange = { newAvailableDate = it },
                        label = { Text("Available Date & Time Slot") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val qty = newQuantity.toDoubleOrNull() ?: 50.0
                            Waste2HarvestRepository.addWasteListing(
                                wasteType = newWasteType,
                                quantityKg = qty,
                                location = newLocation,
                                availableDate = newAvailableDate
                            )
                            showAddWasteDialog = false
                            successMsg = "Added ${qty.toInt()} kg of ${newWasteType.title} to your waste listings! Collectors and farmers can now view it."
                            showSuccessDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                    ) {
                        Text("Add Waste Lot", fontWeight = FontWeight.Bold)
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
                                    text = "Welcome, ${user.name} 🗑️",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                                Text(
                                    text = "Organic Waste Provider & Eco Contributor",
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
                                        text = "${user.greenCredits} Credits",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen900
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showAddWasteDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen500)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Waste", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onNavigateToRequest,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = ForestGreen900)
                            ) {
                                Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp), tint = ForestGreen900)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Schedule Pickup", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
                    title = "Waste Diverted",
                    value = "${user.totalWasteContributedKg.toInt()} kg",
                    icon = Icons.Default.Recycling,
                    accentColor = ForestGreen600,
                    containerColor = ForestGreen50,
                    modifier = Modifier.weight(1f),
                    subtitle = "100% Recycled"
                )
                StatCard(
                    title = "Total Earnings",
                    value = "₹${(user.greenCredits * 0.5).toInt()}",
                    icon = Icons.Default.AccountBalanceWallet,
                    accentColor = GoldenHarvest,
                    containerColor = SurfaceVariantLight,
                    modifier = Modifier.weight(1f),
                    subtitle = "Redeemable Cash"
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
                    listOf("My Waste", "Pickup Requests", "Status Tracker", "Earnings").forEachIndexed { index, title ->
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
                                style = MaterialTheme.typography.labelSmall,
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
        when (selectedTab) {
            0 -> {
                // My Waste Lots
                item {
                    SectionHeader(
                        title = "My Listed Organic Waste Lots",
                        actionText = "+ Add New",
                        onActionClick = { showAddWasteDialog = true }
                    )
                }

                items(wasteListings) { listing ->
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
                                    Text(text = listing.wasteType.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen900)
                                    Text(text = "⚖️ ${listing.availableQuantityKg.toInt()} kg • 📅 ${listing.availableDate}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(text = "📍 ${listing.location}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ForestGreen50
                                ) {
                                    Text(
                                        text = "+${listing.creditValue} Credits",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen800,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Pickup Requests from Collectors
                item {
                    SectionHeader(title = "Incoming Collector Pickup Requests")
                }

                if (wasteRequests.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.CheckCircleOutline,
                            title = "No Pending Requests",
                            description = "Your scheduled waste collection requests will be matched with electric collectors."
                        )
                    }
                } else {
                    items(wasteRequests) { req ->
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
                                        Text(text = req.wasteType.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen900)
                                        StatusBadge(statusText = req.status.displayName, statusColor = ForestGreen600)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Collector: ${req.collectorName ?: "Assigning..."} • Vehicle: ${req.vehicleNumber ?: "Electric Carrier"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )

                                    Text(
                                        text = "Weight: ${req.estimatedWeightKg.toInt()} kg • Slot: ${req.pickupDate} (${req.timeSlot})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                Waste2HarvestRepository.setProviderAccepted(req.id, false)
                                                successMsg = "Declined pickup request for ${req.id}."
                                                showSuccessDialog = true
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Reject", color = Terracotta, style = MaterialTheme.typography.labelSmall)
                                        }

                                        Button(
                                            onClick = {
                                                Waste2HarvestRepository.setProviderAccepted(req.id, true)
                                                successMsg = "Accepted pickup by ${req.collectorName ?: "Collector"}!"
                                                showSuccessDialog = true
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                                        ) {
                                            Text("Accept", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Collection Status Tracker
                item {
                    SectionHeader(title = "Active Collection Tracking")
                }

                items(wasteRequests) { req ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToTrack(req.id) }
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = req.id, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen900)
                                    StatusBadge(statusText = req.status.displayName, statusColor = ForestGreen700)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "${req.wasteType.title} • ${req.estimatedWeightKg.toInt()} kg", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Text(text = "Slot: ${req.pickupDate} (${req.timeSlot})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(text = "View Live Lifecycle →", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ForestGreen700)
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // Earnings & Rewards
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(text = "Eco Rewards Wallet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen900)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "${user.greenCredits} Green Credits", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = ForestGreen800)
                            Text(text = "Redeemable Cash Value: ₹${(user.greenCredits * 0.5).toInt()}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    successMsg = "Redeemed ${user.greenCredits} points to linked UPI account! ₹${(user.greenCredits * 0.5).toInt()} transferred."
                                    showSuccessDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                            ) {
                                Text("Redeem Earnings to Bank / UPI", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    SectionHeader(title = "Credit Earning History")
                }

                items(transactions.filter { it.isCredit }) { tx ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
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
                                    Text(text = tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen900)
                                    Text(text = "${tx.subtitle} • ${tx.date}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Text(text = tx.amountOrCredits, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen700)
                            }
                        }
                    }
                }
            }
        }
    }
}
