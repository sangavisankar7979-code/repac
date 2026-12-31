package com.example.repackai.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object RoleSelection : Screen("role_selection")

    // Customer Flow
    object CustomerHome : Screen("customer_home")
    object CreateRequest : Screen("create_request")
    object RequestDetails : Screen("request_details/{requestId}") {
        fun createRoute(requestId: String) = "request_details/$requestId"
    }
    object CustomerHistory : Screen("customer_history")

    // Driver Flow
    object StaffDashboard : Screen("staff_dashboard")
    object PickupTask : Screen("pickup_task/{requestId}") {
        fun createRoute(requestId: String) = "pickup_task/$requestId"
    }

    // AI Inspector Flow
    object InspectionQueue : Screen("inspection_queue")
    object AiInspection : Screen("ai_inspection/{packageId}/{serial}/{packageType}") {
        fun createRoute(packageId: String, serial: String, packageType: String) = "ai_inspection/$packageId/$serial/$packageType"
    }
    object InspectionResult : Screen("inspection_result")

    // Manager Flow
    object Inventory : Screen("inventory")
    object ReportsAnalytics : Screen("reports_analytics")

    // Profile & Settings
    object Profile : Screen("profile")

    // Additional Features
    object AddBox : Screen("add_box")
    object Rewards : Screen("rewards")
    object Notifications : Screen("notifications")
    object PickupTracking : Screen("pickup_tracking/{requestId}") {
        fun createRoute(requestId: String) = "pickup_tracking/$requestId"
    }
}

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

