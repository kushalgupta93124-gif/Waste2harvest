package com.waste2harvest.app.ui.screens.main

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.UserRole
import com.waste2harvest.app.ui.components.AppTopBar
import com.waste2harvest.app.ui.components.RoleSwitcherBottomSheet
import com.waste2harvest.app.ui.screens.admin.AdminDashboardScreen
import com.waste2harvest.app.ui.screens.farmer.FarmerHomeScreen
import com.waste2harvest.app.ui.screens.farmer.FarmerProfileScreen
import com.waste2harvest.app.ui.screens.farmer.FarmerRequestsScreen
import com.waste2harvest.app.ui.screens.farmer.MarketplaceScreen
import com.waste2harvest.app.ui.screens.producer.AddFertilizerScreen
import com.waste2harvest.app.ui.screens.producer.ProducerDashboardScreen
import com.waste2harvest.app.ui.theme.*
import kotlinx.coroutines.launch

data class BottomBarItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tagIndex: Int
)

@Composable
fun MainAppContainer(
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToCart: () -> Unit,
    onNavigateToOrderTracking: (String) -> Unit,
    onNavigateToRequestPickup: () -> Unit,
    onNavigateToPickupDetails: (String) -> Unit,
    onNavigateToAddFertilizer: () -> Unit,
    onLogout: () -> Unit
) {
    val currentRole by Waste2HarvestRepository.currentRole.collectAsState()
    val cart by Waste2HarvestRepository.cart.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var selectedTabIndex by remember { mutableStateOf(0) }
    var showRoleSwitcherSheet by remember { mutableStateOf(false) }

    // Reset tab index when role switches
    LaunchedEffect(currentRole) {
        selectedTabIndex = 0
    }

    val bottomNavItems = when (currentRole) {
        UserRole.CUSTOMER -> listOf(
            BottomBarItem("Home", Icons.Filled.Home, Icons.Outlined.Home, 0),
            BottomBarItem("Shop", Icons.Filled.Storefront, Icons.Outlined.Storefront, 1),
            BottomBarItem("Orders", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping, 2),
            BottomBarItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, 3)
        )
        UserRole.STAFF -> listOf(
            BottomBarItem("Plant Ops", Icons.Filled.Factory, Icons.Outlined.Factory, 0),
            BottomBarItem("Add Product", Icons.Filled.AddBox, Icons.Outlined.AddBox, 1),
            BottomBarItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, 2)
        )
        UserRole.ADMIN -> listOf(
            BottomBarItem("Command", Icons.Filled.Analytics, Icons.Outlined.Analytics, 0),
            BottomBarItem("Add Product", Icons.Filled.AddBox, Icons.Outlined.AddBox, 1),
            BottomBarItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, 2)
        )
    }

    if (showRoleSwitcherSheet) {
        RoleSwitcherBottomSheet(
            currentRole = currentRole,
            onRoleSelected = { role ->
                Waste2HarvestRepository.switchRole(role)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Switched to ${role.displayName} mode")
                }
            },
            onDismiss = { showRoleSwitcherSheet = false }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Waste2Harvest",
                currentRole = currentRole,
                onRoleSwitchClick = { showRoleSwitcherSheet = true },
                cartItemCount = cart.sumOf { it.quantityBags },
                onCartClick = onNavigateToCart
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SoftCardBg,
                tonalElevation = 8.dp
            ) {
                bottomNavItems.forEach { item ->
                    val isSelected = selectedTabIndex == item.tagIndex
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTabIndex = item.tagIndex },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = White,
                            selectedTextColor = ForestGreen800,
                            indicatorColor = ForestGreen800,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = CreamBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentRole) {
                UserRole.CUSTOMER -> {
                    when (selectedTabIndex) {
                        0 -> FarmerHomeScreen(
                            onNavigateToWaste = { selectedTabIndex = 1 },
                            onNavigateToMarket = { selectedTabIndex = 1 },
                            onNavigateToRequests = { selectedTabIndex = 2 },
                            onNavigateToProduct = onNavigateToProductDetail,
                            onNavigateToOrderTracking = onNavigateToOrderTracking,
                            onAddToCartSuccess = { prodName ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Added $prodName to cart! 🛒")
                                }
                            }
                        )
                        1 -> MarketplaceScreen(
                            onNavigateToProduct = onNavigateToProductDetail,
                            onAddToCartSuccess = { prodName ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Added $prodName to cart! 🛒")
                                }
                            }
                        )
                        2 -> FarmerRequestsScreen(
                            onNavigateToOrderTracking = onNavigateToOrderTracking,
                            onNavigateToMarket = { selectedTabIndex = 1 }
                        )
                        3 -> FarmerProfileScreen(
                            onRoleSwitchClick = { showRoleSwitcherSheet = true },
                            onLogoutClick = onLogout
                        )
                    }
                }
                UserRole.STAFF -> {
                    when (selectedTabIndex) {
                        0 -> ProducerDashboardScreen(
                            onNavigateToAddFertilizer = { selectedTabIndex = 1 }
                        )
                        1 -> AddFertilizerScreen(
                            onBackClick = { selectedTabIndex = 0 }
                        )
                        2 -> FarmerProfileScreen(
                            onRoleSwitchClick = { showRoleSwitcherSheet = true },
                            onLogoutClick = onLogout
                        )
                    }
                }
                UserRole.ADMIN -> {
                    when (selectedTabIndex) {
                        0 -> AdminDashboardScreen(
                            onRoleSelectClick = { _ -> }
                        )
                        1 -> AddFertilizerScreen(
                            onBackClick = { selectedTabIndex = 0 }
                        )
                        2 -> FarmerProfileScreen(
                            onRoleSwitchClick = { showRoleSwitcherSheet = true },
                            onLogoutClick = onLogout
                        )
                    }
                }
            }
        }
    }
}
