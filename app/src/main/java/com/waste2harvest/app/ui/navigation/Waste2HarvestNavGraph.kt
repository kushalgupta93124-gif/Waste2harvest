package com.waste2harvest.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.ui.screens.auth.AuthScreen
import com.waste2harvest.app.ui.screens.collector.PickupDetailsScreen
import com.waste2harvest.app.ui.screens.farmer.CartScreen
import com.waste2harvest.app.ui.screens.farmer.FertilizerDetailScreen
import com.waste2harvest.app.ui.screens.farmer.OrderTrackingScreen
import com.waste2harvest.app.ui.screens.main.MainAppContainer
import com.waste2harvest.app.ui.screens.onboarding.OnboardingScreen
import com.waste2harvest.app.ui.screens.producer.AddFertilizerScreen
import com.waste2harvest.app.ui.screens.provider.RequestPickupScreen
import com.waste2harvest.app.ui.screens.role.RoleSelectionScreen
import com.waste2harvest.app.ui.screens.splash.SplashScreen

@Composable
fun Waste2HarvestNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Onboarding
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Auth
        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthSuccess = { _ ->
                    navController.navigate(Screen.MainContainer.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onNavigateToRoleSelect = {
                    navController.navigate(Screen.RoleSelection.route)
                }
            )
        }

        // Role Selection
        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onRoleConfirmed = { _ ->
                    navController.navigate(Screen.MainContainer.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Main Dashboard Container
        composable(Screen.MainContainer.route) {
            MainAppContainer(
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.FertilizerDetail.createRoute(productId))
                },
                onNavigateToCart = {
                    navController.navigate(Screen.Cart.route)
                },
                onNavigateToOrderTracking = { orderId ->
                    navController.navigate(Screen.OrderTracking.createRoute(orderId))
                },
                onNavigateToRequestPickup = {
                    navController.navigate(Screen.RequestPickup.route)
                },
                onNavigateToPickupDetails = { requestId ->
                    navController.navigate(Screen.PickupDetails.createRoute(requestId))
                },
                onNavigateToAddFertilizer = {
                    navController.navigate(Screen.AddFertilizer.route)
                },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Product Detail
        composable(
            route = Screen.FertilizerDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            FertilizerDetailScreen(
                productId = productId,
                onBackClick = { navController.popBackStack() },
                onNavigateToCart = { navController.navigate(Screen.Cart.route) },
                onAddToCartSuccess = { _ -> /* Managed by cart */ }
            )
        }

        // Cart
        composable(Screen.Cart.route) {
            CartScreen(
                onBackClick = { navController.popBackStack() },
                onNavigateToMarket = { navController.popBackStack() },
                onNavigateToOrderTracking = { orderId ->
                    navController.navigate(Screen.OrderTracking.createRoute(orderId)) {
                        popUpTo(Screen.Cart.route) { inclusive = true }
                    }
                }
            )
        }

        // Order Tracking
        composable(
            route = Screen.OrderTracking.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")
            OrderTrackingScreen(
                initialOrderId = orderId,
                onBackClick = { navController.popBackStack() },
                onNavigateToMarket = { navController.popBackStack() }
            )
        }

        // Request Pickup Sub-screen
        composable(Screen.RequestPickup.route) {
            RequestPickupScreen(
                onBackClick = { navController.popBackStack() },
                onRequestSubmitted = { _ ->
                    navController.popBackStack()
                }
            )
        }

        // Pickup Details Sub-screen
        composable(
            route = Screen.PickupDetails.route,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reqId = backStackEntry.arguments?.getString("requestId") ?: ""
            PickupDetailsScreen(
                requestId = reqId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Add Fertilizer Sub-screen
        composable(Screen.AddFertilizer.route) {
            AddFertilizerScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
