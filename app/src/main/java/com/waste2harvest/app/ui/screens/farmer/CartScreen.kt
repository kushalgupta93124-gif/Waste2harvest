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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.OrderItem
import com.waste2harvest.app.ui.components.EmptyStateView
import com.waste2harvest.app.ui.components.SuccessDialog
import com.waste2harvest.app.ui.theme.*

@Composable
fun CartScreen(
    onBackClick: () -> Unit,
    onNavigateToMarket: () -> Unit,
    onNavigateToOrderTracking: (String) -> Unit
) {
    val cart by Waste2HarvestRepository.cart.collectAsState()
    val user by Waste2HarvestRepository.currentUser.collectAsState()

    var address by remember { mutableStateOf(user.location.ifBlank { "Plot 24, Green Valley Acres, Wardha Road, Wardha" }) }
    var promoCode by remember { mutableStateOf("GREENBIO100") }
    var discountApplied by remember { mutableStateOf(100.0) }
    var selectedPayment by remember { mutableStateOf("UPI (GPay / PhonePe)") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var createdOrderId by remember { mutableStateOf("") }

    val subtotal = cart.sumOf { it.totalItemPrice }
    val deliveryFee = 0.0 // Free Eco Delivery
    val finalTotal = (subtotal - discountApplied + deliveryFee).coerceAtLeast(0.0)

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Order Placed Successfully! 🎉",
            message = "Your bio-fertilizer order has been sent to the production plant for immediate packing and eco-transport.",
            buttonText = "Track Order Live 🚚",
            onDismiss = {
                showSuccessDialog = false
                onNavigateToOrderTracking(createdOrderId)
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                        text = "Fertilizer Cart",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen900
                    )
                    Text(
                        text = "${cart.sumOf { it.quantityBags }} Bags in Order",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            if (cart.isNotEmpty()) {
                TextButton(onClick = { Waste2HarvestRepository.clearCart() }) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelMedium,
                        color = Terracotta,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (cart.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.ShoppingBag,
                title = "Your Cart is Empty",
                description = "Browse our high-quality bio-fertilizers and add bags to order doorstep delivery.",
                buttonText = "Explore Marketplace",
                onButtonClick = onNavigateToMarket,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
            ) {
                // Cart Items
                items(cart) { item ->
                    CartItemRow(item = item)
                }

                // Delivery Address Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                        modifier = Modifier.fillMaxWidth()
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
                                        imageVector = Icons.Outlined.LocalShipping,
                                        contentDescription = null,
                                        tint = ForestGreen600,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Farm Delivery Address",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen900
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ForestGreen50
                                ) {
                                    Text(
                                        text = "FREE Delivery",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen700,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = CreamBackground,
                                    unfocusedContainerColor = CreamBackground
                                ),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Promo Code Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ConfirmationNumber,
                                contentDescription = null,
                                tint = GoldenHarvest,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "GREENBIO100 Applied",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen900
                                )
                                Text(
                                    text = "Eco Bio-Subsidy Discount of ₹100 applied",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen600
                                )
                            }
                            Text(
                                text = "-₹100",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen700
                            )
                        }
                    }
                }

                // Payment Options
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Payment Method",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen900
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val paymentMethods = listOf(
                                "UPI (GPay / PhonePe / Paytm)",
                                "Cash on Delivery (Farm Handover)",
                                "Redeem Green Credits (${user.greenCredits} pts)"
                            )

                            paymentMethods.forEach { method ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedPayment = method }
                                        .background(if (selectedPayment == method) ForestGreen50 else Color.Transparent)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedPayment == method,
                                        onClick = { selectedPayment = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = ForestGreen700)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = method,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Price Breakdown Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Bill Summary",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen900
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            SummaryRow("Bags Subtotal", "₹${subtotal.toInt()}")
                            SummaryRow("Eco-Subsidy Discount", "-₹${discountApplied.toInt()}", color = ForestGreen600)
                            SummaryRow("Delivery Fee", "FREE (Eco Van)", color = ForestGreen600)

                            Divider(modifier = Modifier.padding(vertical = 8.dp), color = DividerColor)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Total Amount",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen900
                                )
                                Text(
                                    text = "₹${finalTotal.toInt()}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen800
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Sticky Checkout Bar
            Surface(
                color = SoftCardBg,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "To Pay",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "₹${finalTotal.toInt()}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen800
                        )
                    }

                    Button(
                        onClick = {
                            val newOrder = Waste2HarvestRepository.placeOrder(
                                deliveryAddress = address,
                                paymentMethod = selectedPayment,
                                discountApplied = discountApplied
                            )
                            createdOrderId = newOrder.id
                            showSuccessDialog = true
                        },
                        modifier = Modifier
                            .height(50.dp)
                            .padding(start = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen800,
                            contentColor = White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Place Order",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(item: OrderItem) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon thumbnail
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ForestGreen50,
                modifier = Modifier.size(54.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        tint = ForestGreen700,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = "${item.product.bagWeightKg.toInt()} kg bag • ₹${item.product.price.toInt()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Total: ₹${item.totalItemPrice.toInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen800
                )
            }

            // Stepper
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CreamBackground)
            ) {
                IconButton(
                    onClick = { Waste2HarvestRepository.updateCartQuantity(item.product.id, -1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (item.quantityBags == 1) Icons.Outlined.Delete else Icons.Default.Remove,
                        contentDescription = "Minus",
                        tint = if (item.quantityBags == 1) Terracotta else ForestGreen800,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "${item.quantityBags}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                IconButton(
                    onClick = { Waste2HarvestRepository.updateCartQuantity(item.product.id, 1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Plus",
                        tint = ForestGreen800,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryRow(title: String, amount: String, color: Color = TextPrimary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}
