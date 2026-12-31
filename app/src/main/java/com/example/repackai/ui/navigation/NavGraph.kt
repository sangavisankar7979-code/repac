package com.example.repackai.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.repackai.domain.model.PackageType
import com.example.repackai.domain.model.UserRole
import com.example.repackai.ui.components.RoleSelectorHeader
import com.example.repackai.ui.screens.auth.LoginScreen
import com.example.repackai.ui.screens.auth.RoleSelectionScreen
import com.example.repackai.ui.screens.customer.*
import com.example.repackai.ui.screens.inspector.*
import com.example.repackai.ui.screens.manager.*
import com.example.repackai.ui.screens.notifications.NotificationsScreen
import com.example.repackai.ui.screens.profile.ProfileScreen

import com.example.repackai.ui.screens.splash.SplashScreen
import com.example.repackai.ui.screens.staff.*
import com.example.repackai.ui.viewmodel.MainViewModel



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavGraph(
    viewModel: MainViewModel,
    navController: NavHostController = rememberNavController()
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val allRequests by viewModel.allPickupRequests.collectAsState()
    val allPackages by viewModel.allPackages.collectAsState()
    val inventorySummary by viewModel.inventorySummary.collectAsState()
    val analyticsReport by viewModel.analyticsReport.collectAsState()
    val currentInspectionResult by viewModel.currentInspectionResult.collectAsState()
    val isAnalyzingImage by viewModel.isAnalyzingImage.collectAsState()

    val currentRole = userProfile?.currentRole ?: UserRole.CUSTOMER
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = when (currentRole) {
        UserRole.CUSTOMER -> listOf(
            BottomNavItem("Home", Screen.CustomerHome.route, Icons.Default.Home),
            BottomNavItem("Schedule", Screen.CreateRequest.route, Icons.Default.AddCircle),
            BottomNavItem("History", Screen.CustomerHistory.route, Icons.Default.History),
            BottomNavItem("Profile", Screen.Profile.route, Icons.Default.Person)
        )
        UserRole.COLLECTION_STAFF -> listOf(
            BottomNavItem("Routes", Screen.StaffDashboard.route, Icons.Default.LocalShipping),
            BottomNavItem("Profile", Screen.Profile.route, Icons.Default.Person)
        )
        UserRole.AI_INSPECTOR -> listOf(
            BottomNavItem("Queue", Screen.InspectionQueue.route, Icons.Default.AutoAwesome),
            BottomNavItem("Profile", Screen.Profile.route, Icons.Default.Person)
        )
        UserRole.WAREHOUSE_MANAGER -> listOf(
            BottomNavItem("Stock", Screen.Inventory.route, Icons.Default.Inventory),
            BottomNavItem("Reports", Screen.ReportsAnalytics.route, Icons.Default.Analytics),
            BottomNavItem("Profile", Screen.Profile.route, Icons.Default.Person)
        )
    }

    val showBottomBar = currentRoute in listOf(
        Screen.CustomerHome.route,
        Screen.CreateRequest.route,
        Screen.CustomerHistory.route,
        Screen.StaffDashboard.route,
        Screen.InspectionQueue.route,
        Screen.Inventory.route,
        Screen.ReportsAnalytics.route,
        Screen.Profile.route
    )

    Scaffold(
        topBar = {},
        bottomBar = {
            if (showBottomBar) {
                com.example.repackai.ui.components.GlassBottomBar(
                    items = bottomNavItems,
                    currentRoute = currentRoute,
                    onItemSelected = { item ->
                        if (currentRoute != item.route) {
                            navController.navigate(item.route) {
                                popUpTo(Screen.CustomerHome.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Splash & Auth
            composable(Screen.Splash.route) {
                SplashScreen(
                    onNavigateNext = {
                        navController.navigate(Screen.CustomerHome.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { role ->
                        viewModel.switchRole(role)
                        val targetRoute = when (role) {
                            UserRole.CUSTOMER -> Screen.CustomerHome.route
                            UserRole.COLLECTION_STAFF -> Screen.StaffDashboard.route
                            UserRole.AI_INSPECTOR -> Screen.InspectionQueue.route
                            UserRole.WAREHOUSE_MANAGER -> Screen.Inventory.route
                        }
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRoleSelection = {
                        navController.navigate(Screen.RoleSelection.route)
                    }
                )
            }

            composable(Screen.RoleSelection.route) {
                RoleSelectionScreen(
                    onSelectRole = { role ->
                        viewModel.switchRole(role)
                        val targetRoute = when (role) {
                            UserRole.CUSTOMER -> Screen.CustomerHome.route
                            UserRole.COLLECTION_STAFF -> Screen.StaffDashboard.route
                            UserRole.AI_INSPECTOR -> Screen.InspectionQueue.route
                            UserRole.WAREHOUSE_MANAGER -> Screen.Inventory.route
                        }
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.RoleSelection.route) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // Customer Screens
            composable(Screen.CustomerHome.route) {
                CustomerHomeScreen(
                    userProfile = userProfile,
                    requests = allRequests,
                    onSchedulePickupClick = { navController.navigate(Screen.CreateRequest.route) },
                    onAddBoxClick = { navController.navigate(Screen.AddBox.route) },
                    onRewardsClick = { navController.navigate(Screen.Rewards.route) },
                    onRequestClick = { id -> navController.navigate(Screen.PickupTracking.createRoute(id)) },
                    onNotificationsClick = { navController.navigate(Screen.Notifications.route) }
                )
            }

            composable(Screen.AddBox.route) {
                AddBoxScreen(
                    onBoxAdded = { boxId ->
                        navController.popBackStack()
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.CreateRequest.route) {
                CreateRequestScreen(
                    onSubmitRequest = { address, phone, date, timeSlot, type, quantity, notes ->
                        viewModel.createPickupRequest(address, phone, date, timeSlot, type, quantity, notes) { created ->
                            navController.navigate(Screen.PickupTracking.createRoute(created.id)) {
                                popUpTo(Screen.CreateRequest.route) { inclusive = true }
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.PickupTracking.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                val request = allRequests.find { it.id == requestId }
                PickupTrackingScreen(
                    request = request,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Rewards.route) {
                RewardsScreen(
                    ecoPoints = userProfile?.ecoPoints ?: 450,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Notifications.route) {
                NotificationsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.RequestDetails.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                val request = allRequests.find { it.id == requestId }
                RequestDetailsScreen(
                    request = request,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.CustomerHistory.route) {
                CustomerHistoryScreen(
                    requests = allRequests,
                    ecoPoints = userProfile?.ecoPoints ?: 580,
                    onBack = { navController.popBackStack() }
                )
            }

            // Collection Staff / Driver Screens
            composable(Screen.StaffDashboard.route) {
                StaffDashboardScreen(
                    requests = allRequests,
                    onSelectTask = { id -> navController.navigate(Screen.PickupTask.createRoute(id)) }
                )
            }

            composable(
                route = Screen.PickupTask.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                val request = allRequests.find { it.id == requestId }
                PickupTaskScreen(
                    request = request,
                    onMarkCollected = { id, driverNotes ->
                        viewModel.updatePickupStatus(id, com.example.repackai.domain.model.PackageStatus.IN_TRANSIT, driverNotes)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // AI Inspector Screens
            composable(Screen.InspectionQueue.route) {
                InspectionQueueScreen(
                    pendingRequests = allRequests,
                    packages = allPackages,
                    onStartAiInspection = { id, serial, type ->
                        navController.navigate(Screen.AiInspection.createRoute(id, serial, type.name))
                    }
                )
            }

            composable(
                route = Screen.AiInspection.route,
                arguments = listOf(
                    navArgument("packageId") { type = NavType.StringType },
                    navArgument("serial") { type = NavType.StringType },
                    navArgument("packageType") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("packageId") ?: ""
                val serial = backStackEntry.arguments?.getString("serial") ?: ""
                val typeStr = backStackEntry.arguments?.getString("packageType") ?: PackageType.REUSABLE_BOX.name
                val packageType = try { PackageType.valueOf(typeStr) } catch (e: Exception) { PackageType.REUSABLE_BOX }

                AiInspectionScreen(
                    packageId = id,
                    packageSerial = serial,
                    packageType = packageType,
                    isAnalyzing = isAnalyzingImage,
                    inspectionResult = currentInspectionResult,
                    onRunScan = {
                        viewModel.runAiInspection(id, serial, packageType, null) {}
                    },
                    onViewFullResult = {
                        navController.navigate(Screen.InspectionResult.route)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.InspectionResult.route) {
                InspectionResultScreen(
                    inspectionResult = currentInspectionResult,
                    onSubmitDecision = { grade, isOverridden, notes ->
                        currentInspectionResult?.let { record ->
                            viewModel.submitInspectionDecision(record.inspectionId, grade, isOverridden, notes) {
                                navController.navigate(Screen.InspectionQueue.route) {
                                    popUpTo(Screen.InspectionQueue.route) { inclusive = true }
                                }
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // Warehouse Manager Screens
            composable(Screen.Inventory.route) {
                InventoryScreen(summary = inventorySummary)
            }

            composable(Screen.ReportsAnalytics.route) {
                ReportsAnalyticsScreen(report = analyticsReport)
            }

            // Profile & Settings Screen
            composable(Screen.Profile.route) {
                ProfileScreen(
                    userProfile = userProfile,
                    onSwitchRole = { role ->
                        viewModel.switchRole(role)
                    },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
        }
    }
}
