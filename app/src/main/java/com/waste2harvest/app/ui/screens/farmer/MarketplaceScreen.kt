package com.waste2harvest.app.ui.screens.farmer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.ProductCategory
import com.waste2harvest.app.ui.components.EmptyStateView
import com.waste2harvest.app.ui.components.ProductCard
import com.waste2harvest.app.ui.theme.*

enum class ProductSortOption(val displayName: String) {
    POPULAR("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    RATING("Highest Rated")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    onNavigateToProduct: (String) -> Unit,
    onAddToCartSuccess: (String) -> Unit
) {
    val products by Waste2HarvestRepository.products.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ProductCategory.ALL) }
    var sortOption by remember { mutableStateOf(ProductSortOption.POPULAR) }

    val filteredProducts = remember(products, searchQuery, selectedCategory, sortOption) {
        var list = products.filter { product ->
            (selectedCategory == ProductCategory.ALL || product.category == selectedCategory) &&
                    (product.name.contains(searchQuery, ignoreCase = true) ||
                            product.description.contains(searchQuery, ignoreCase = true) ||
                            product.suitableFor.any { it.contains(searchQuery, ignoreCase = true) })
        }

        when (sortOption) {
            ProductSortOption.POPULAR -> list
            ProductSortOption.PRICE_LOW_HIGH -> list.sortedBy { it.price }
            ProductSortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.price }
            ProductSortOption.RATING -> list.sortedByDescending { it.rating }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Search & Filter Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftCardBg)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search compost, vermicompost, NPK...", color = TextMuted) },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Search, contentDescription = "Search", tint = ForestGreen700)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen600,
                    unfocusedBorderColor = DividerColor,
                    focusedContainerColor = CreamBackground,
                    unfocusedContainerColor = CreamBackground
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Horizontal Chips
            LazyRow(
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
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen800,
                            selectedLabelColor = White,
                            containerColor = CreamBackground,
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

        // Product Count & Sort Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredProducts.size} Fertilizers Available",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ForestGreen900
            )

            // Simple Sort Toggle Chip
            AssistChip(
                onClick = {
                    sortOption = when (sortOption) {
                        ProductSortOption.POPULAR -> ProductSortOption.PRICE_LOW_HIGH
                        ProductSortOption.PRICE_LOW_HIGH -> ProductSortOption.PRICE_HIGH_LOW
                        ProductSortOption.PRICE_HIGH_LOW -> ProductSortOption.RATING
                        ProductSortOption.RATING -> ProductSortOption.POPULAR
                    }
                },
                label = {
                    Text(
                        text = sortOption.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestGreen800
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = "Sort",
                        tint = ForestGreen800,
                        modifier = Modifier.size(16.dp)
                    )
                },
                shape = RoundedCornerShape(8.dp)
            )
        }

        // Product Results List
        if (filteredProducts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.SearchOff,
                title = "No Fertilizers Found",
                description = "Try modifying your search keywords or clear filters to view all products.",
                buttonText = "Reset Filters",
                onButtonClick = {
                    searchQuery = ""
                    selectedCategory = ProductCategory.ALL
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProducts) { product ->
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
}
