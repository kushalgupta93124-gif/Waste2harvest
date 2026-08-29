package com.waste2harvest.app.ui.screens.collector

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.waste2harvest.app.ui.components.EmptyStateView
import com.waste2harvest.app.ui.components.StatusBadge
import com.waste2harvest.app.ui.components.SuccessDialog
import com.waste2harvest.app.ui.theme.*

@Composable
fun PickupDetailsScreen(
    requestId: String,
    onBackClick: () -> Unit
) {
    val wasteRequests by Waste2HarvestRepository.wasteRequests.collectAsState()
    val request = wasteRequests.find { it.id == requestId } ?: wasteRequests.firstOrNull()

    var showWeighDialog by remember { mutableStateOf(false) }
    var measuredWeight by remember { mutableStateOf(request?.estimatedWeightKg?.toString() ?: "50") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMsg by remember { mutableStateOf("") }

    if (request == null) {
        Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
            EmptyStateView(
                icon = Icons.Default.Warning,
                title = "Job Not Found",
                description = "This pickup job could not be retrieved.",
                buttonText = "Back to Pickups",
                onButtonClick = onBackClick
            )
        }
        return
    }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Status Updated! ✨",
            message = successMsg,
            buttonText = "Done",
            onDismiss = { showSuccessDialog = false }
        )
    }

    if (showWeighDialog) {
        Dialog(onDismissRequest = { showWeighDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(ForestGreen100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Scale,
                            contentDescription = null,
                            tint = ForestGreen700,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Weigh & Confirm Waste",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Record actual scale weight for ${request.wasteType.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = measuredWeight,
                        onValueChange = { measuredWeight = it },
                        label = { Text("Verified Weight (KG)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            Waste2HarvestRepository.updateRequestStatus(request.id, PickupStatus.COLLECTED)
                            showWeighDialog = false
                            successMsg = "Successfully collected ${measuredWeight} kg of biowaste! Digital receipt sent to ${request.providerName}."
                            showSuccessDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                    ) {
                        Text("Confirm Pickup & Issue Credits", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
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
                    text = "Pickup Task: ${request.id}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen900
                )
                Text(
                    text = "Waste Collection & Logistics Route",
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
            // Simulated Route Navigation Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ForestGreen800),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .shadow(3.dp, RoundedCornerShape(20.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(ForestGreen800, ForestGreen900)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ForestGreen500
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Navigation,
                                            contentDescription = null,
                                            tint = White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "1.8 km • 6 min away",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = White
                                        )
                                    }
                                }

                                StatusBadge(
                                    statusText = request.status.displayName,
                                    statusColor = ForestGreen300
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = GoldenHarvest,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Destination:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestGreen300
                                    )
                                    Text(
                                        text = request.pickupAddress,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Waste Material Information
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
                            text = "Waste Load Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen900
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Material Type", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(text = request.wasteType.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "Estimated Weight", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(text = "${request.estimatedWeightKg.toInt()} KG", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ForestGreen800)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Scheduled Time", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(text = "${request.pickupDate} (${request.timeSlot})", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "Green Credits", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(text = "+${request.estimatedCredits} pts", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ForestGreen700)
                            }
                        }
                    }
                }
            }

            // Provider Contact Card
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
                                color = ForestGreen100,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = ForestGreen800,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = request.providerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = request.providerPhone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        FilledTonalIconButton(
                            onClick = { /* Call provider */ },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = ForestGreen50
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Call,
                                contentDescription = "Call Provider",
                                tint = ForestGreen800
                            )
                        }
                    }
                }
            }

            // Action Execution Buttons
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (request.status == PickupStatus.PENDING) {
                        Button(
                            onClick = {
                                Waste2HarvestRepository.updateRequestStatus(request.id, PickupStatus.ASSIGNED)
                                successMsg = "Pickup job accepted! Added to your active route."
                                showSuccessDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Accept This Pickup Job", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (request.status == PickupStatus.ASSIGNED) {
                        Button(
                            onClick = {
                                Waste2HarvestRepository.updateRequestStatus(request.id, PickupStatus.ON_THE_WAY)
                                successMsg = "Route started! GPS navigation broadcast to waste provider."
                                showSuccessDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen600)
                        ) {
                            Icon(imageVector = Icons.Outlined.Navigation, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Route / On the Way", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (request.status == PickupStatus.ON_THE_WAY) {
                        Button(
                            onClick = { showWeighDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusActive)
                        ) {
                            Icon(imageVector = Icons.Default.Scale, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Weigh & Confirm Collected", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (request.status == PickupStatus.COLLECTED) {
                        Button(
                            onClick = {
                                Waste2HarvestRepository.updateRequestStatus(request.id, PickupStatus.DELIVERED_TO_PLANT)
                                successMsg = "Delivered to Bio-Composting Plant! Processing plant will now shred and ferment this batch."
                                showSuccessDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                        ) {
                            Icon(imageVector = Icons.Default.Factory, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Deliver to Bio Fertilizer Plant", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
