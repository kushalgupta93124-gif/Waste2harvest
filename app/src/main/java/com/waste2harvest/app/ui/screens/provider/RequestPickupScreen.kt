package com.waste2harvest.app.ui.screens.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.WasteType
import com.waste2harvest.app.ui.components.SuccessDialog
import com.waste2harvest.app.ui.theme.*

@Composable
fun RequestPickupScreen(
    onBackClick: () -> Unit,
    onRequestSubmitted: (String) -> Unit
) {
    val user by Waste2HarvestRepository.currentUser.collectAsState()

    var selectedWasteType by remember { mutableStateOf(WasteType.KITCHEN_ORGANIC) }
    var weightInput by remember { mutableStateOf("50") }
    var address by remember { mutableStateOf(user.location.ifBlank { "Flat 402, Green Meadows, Civil Lines, Nagpur" }) }
    var selectedDate by remember { mutableStateOf("Today, Aug 22") }
    var selectedTimeSlot by remember { mutableStateOf("10:00 AM - 01:00 PM") }
    var notes by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var createdRequestId by remember { mutableStateOf("") }

    val weightKg = weightInput.toDoubleOrNull() ?: 50.0
    val estimatedCredits = (weightKg * selectedWasteType.creditRatePerKg).toInt()

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Pickup Scheduled! 🚛",
            message = "Your request for ${weightKg.toInt()} kg of ${selectedWasteType.title} has been logged. An electric collector is being assigned.",
            buttonText = "Track Live Request",
            onDismiss = {
                showSuccessDialog = false
                onRequestSubmitted(createdRequestId)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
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
                    text = "Request Waste Pickup",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen900
                )
                Text(
                    text = "Turn segregated biowaste into green credits",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Step 1: Select Waste Type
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
                        text = "1. Select Organic Waste Type",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    WasteType.values().forEach { type ->
                        val isSelected = type == selectedWasteType
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedWasteType = type }
                                .background(if (isSelected) ForestGreen100 else CreamBackground)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedWasteType = type },
                                colors = RadioButtonDefaults.colors(selectedColor = ForestGreen700)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = type.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) ForestGreen900 else TextPrimary
                                )
                                Text(
                                    text = type.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSelected) ForestGreen600 else DividerColor
                            ) {
                                Text(
                                    text = "+${type.creditRatePerKg} pts/kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) White else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Step 2: Estimated Weight & Live Reward Calculator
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
                        text = "2. Estimated Weight (KG)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("20", "50", "100", "250", "500").forEach { preset ->
                            val isSelected = weightInput == preset
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) ForestGreen800 else ForestGreen50,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { weightInput = preset }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "$preset kg",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) White else ForestGreen800
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it.filter { char -> char.isDigit() || char == '.' } },
                        label = { Text("Or Enter Custom Weight in Kilograms") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Scale, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Earn Calculator Card
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldenHarvest.copy(alpha = 0.2f),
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
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Estimated Green Reward:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmEarthBrown
                                )
                                Text(
                                    text = "+$estimatedCredits Green Credits (Worth ₹${(estimatedCredits * 0.5).toInt()})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen900
                                )
                            }
                        }
                    }
                }
            }

            // Step 3: Pickup Address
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
                        text = "3. Pickup Address & Location",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Address / GPS Location") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.LocationOn, contentDescription = null)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                }
            }

            // Step 4: Date & Preferred Time Slot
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
                        text = "4. Preferred Date & Time Slot",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Date selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Today, Aug 22", "Tomorrow, Aug 23").forEach { date ->
                            val isSelected = selectedDate == date
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) ForestGreen800 else ForestGreen50,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedDate = date }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = date,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) White else ForestGreen800
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Time slots
                    listOf("08:00 AM - 11:00 AM", "11:00 AM - 02:00 PM", "02:00 PM - 05:00 PM").forEach { slot ->
                        val isSelected = selectedTimeSlot == slot
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTimeSlot = slot }
                                .background(if (isSelected) ForestGreen50 else Color.Transparent)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedTimeSlot = slot },
                                colors = RadioButtonDefaults.colors(selectedColor = ForestGreen700)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = slot,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Step 5: Notes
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
                        text = "5. Additional Notes for Collector (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = { Text("e.g. Segregated in blue bin near gate...") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Bottom Submit Button
        Surface(
            color = SoftCardBg,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        val req = Waste2HarvestRepository.submitWasteRequest(
                            wasteType = selectedWasteType,
                            weightKg = weightKg,
                            address = address,
                            pickupDate = selectedDate,
                            timeSlot = selectedTimeSlot,
                            notes = notes
                        )
                        createdRequestId = req.id
                        showSuccessDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen800,
                        contentColor = White
                    )
                ) {
                    Text(
                        text = "Confirm & Request Pickup (Earn +$estimatedCredits pts)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
