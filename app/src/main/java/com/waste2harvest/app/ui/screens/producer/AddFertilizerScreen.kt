package com.waste2harvest.app.ui.screens.producer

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.ProductCategory
import com.waste2harvest.app.ui.components.SuccessDialog
import com.waste2harvest.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFertilizerScreen(
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ProductCategory.COMPOST) }
    var priceInput by remember { mutableStateOf("480") }
    var weightInput by remember { mutableStateOf("25") }
    var npkInput by remember { mutableStateOf("N: 2.8% | P: 1.8% | K: 2.2%") }
    var description by remember { mutableStateOf("Enriched compost produced with thermophilic digestion and microbial culture.") }
    var stockInput by remember { mutableStateOf("150") }
    var cropsInput by remember { mutableStateOf("Vegetables, Paddy, Fruits, Wheat") }

    var showSuccessDialog by remember { mutableStateOf(false) }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Product Published! 🌾",
            message = "Your bio-fertilizer '$name' is now live on the farmer marketplace catalog.",
            buttonText = "Back to Inventory",
            onDismiss = {
                showSuccessDialog = false
                onBackClick()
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
                    text = "Add Fertilizer to Market",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen900
                )
                Text(
                    text = "Publish processed organic fertilizer",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name") },
                        placeholder = { Text("e.g. Bio-Kisan Premium Vermicompost") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(text = "Category", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    ProductCategory.values().filter { it != ProductCategory.ALL }.forEach { cat ->
                        val isSelected = cat == selectedCategory
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedCategory = cat }
                                .background(if (isSelected) ForestGreen100 else CreamBackground)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { selectedCategory = cat })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = cat.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = priceInput,
                            onValueChange = { priceInput = it },
                            label = { Text("Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it },
                            label = { Text("Bag Weight (KG)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = npkInput,
                        onValueChange = { npkInput = it },
                        label = { Text("Nutrient Breakdown (N-P-K)") },
                        placeholder = { Text("e.g. N: 2.5% | P: 1.5% | K: 2.0%") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = stockInput,
                        onValueChange = { stockInput = it },
                        label = { Text("Initial Stock (Bags)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = cropsInput,
                        onValueChange = { cropsInput = it },
                        label = { Text("Recommended Crops (Comma separated)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Product Description & Benefits") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            }

            Button(
                onClick = {
                    if (name.isBlank()) name = "BioGold Special Compost"
                    val price = priceInput.toDoubleOrNull() ?: 450.0
                    val weight = weightInput.toDoubleOrNull() ?: 25.0
                    val stock = stockInput.toIntOrNull() ?: 100
                    val crops = cropsInput.split(",").map { it.trim() }.filter { it.isNotBlank() }

                    Waste2HarvestRepository.addFertilizerProduct(
                        name = name,
                        category = selectedCategory,
                        price = price,
                        weightKg = weight,
                        npk = npkInput,
                        description = description,
                        stockBags = stock,
                        suitableFor = crops
                    )
                    showSuccessDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
            ) {
                Icon(imageVector = Icons.Default.Publish, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publish to Farmer Marketplace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
