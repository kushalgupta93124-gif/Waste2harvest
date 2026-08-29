package com.waste2harvest.app.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Auth : Screen("auth")
    object RoleSelection : Screen("role_selection")
    object MainContainer : Screen("main_container")
    
    // Sub-screens & Details
    object FertilizerDetail : Screen("fertilizer_detail/{productId}") {
        fun createRoute(productId: String) = "fertilizer_detail/$productId"
    }
    object Cart : Screen("cart")
    object OrderTracking : Screen("order_tracking/{orderId}") {
        fun createRoute(orderId: String) = "order_tracking/$orderId"
    }
    object RequestPickup : Screen("request_pickup")
    object PickupDetails : Screen("pickup_details/{requestId}") {
        fun createRoute(requestId: String) = "pickup_details/$requestId"
    }
    object AddFertilizer : Screen("add_fertilizer")
}

enum class NavigationTab(val label: String) {
    // Farmer Tabs
    FARMER_HOME("Home"),
    FARMER_MARKET("Market"),
    FARMER_ORDERS("Orders"),
    FARMER_PROFILE("Profile"),

    // Provider Tabs
    PROVIDER_HOME("Overview"),
    PROVIDER_REQUEST("Schedule"),
    PROVIDER_HISTORY("Requests"),
    PROVIDER_PROFILE("Profile"),

    // Collector Tabs
    COLLECTOR_HOME("Pickups"),
    COLLECTOR_ACTIVE("Active Route"),
    COLLECTOR_HISTORY("History"),
    COLLECTOR_PROFILE("Profile"),

    // Producer Tabs
    PRODUCER_HOME("Overview"),
    PRODUCER_BATCHES("Batches"),
    PRODUCER_INVENTORY("Inventory"),
    PRODUCER_PROFILE("Profile"),

    // Admin Tabs
    ADMIN_DASHBOARD("Analytics"),
    ADMIN_USERS("Users"),
    ADMIN_WASTE("Waste Flow"),
    ADMIN_ORDERS("Orders")
}
