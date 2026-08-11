package com.jermain.recycleme.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jermain.recycleme.ui.theme.screens.admindashboard.AdminDashboardScreen
import com.jermain.recycleme.ui.theme.screens.admindashboard.AdminCommunicationsScreen
import com.jermain.recycleme.ui.theme.screens.communication.CommunicationScreen
import com.jermain.recycleme.ui.theme.screens.historyscreen.CollectionHistoryScreen
import com.jermain.recycleme.ui.theme.screens.homescreen.HomeScreen
import com.jermain.recycleme.ui.theme.screens.loginscreen.LoginScreen
import com.jermain.recycleme.ui.theme.screens.pickupscreen.SchedulePickupScreen
import com.jermain.recycleme.ui.theme.screens.pickupscreen.SuccessScreen
import com.jermain.recycleme.ui.theme.screens.profilescreen.ProfileScreen
import com.jermain.recycleme.ui.theme.screens.registrationscreen.RegisterScreen
import com.jermain.recycleme.ui.theme.screens.splash.SplashScreen

sealed class BottomBarItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomBarItem(ROUTE_HOME, "Home", Icons.Default.Home)
    object History : BottomBarItem(ROUTE_COLLECTION_HISTORY, "History", Icons.Default.History)
    object Profile : BottomBarItem(ROUTE_PROFILE, "Profile", Icons.Default.Person)
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASH
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Define which screens should show the bottom bar
    val showBottomBar = currentDestination?.route in listOf(
        ROUTE_HOME,
        ROUTE_COLLECTION_HISTORY,
        ROUTE_PROFILE
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val items = listOf(
                        BottomBarItem.Home,
                        BottomBarItem.History,
                        BottomBarItem.Profile
                    )
                    items.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    // Pop up to the very first screen after login (Home) and clear everything else
                                    popUpTo(ROUTE_HOME) {
                                        saveState = false
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                    restoreState = false
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier.padding(innerPadding)
        ) {
            composable(ROUTE_SPLASH) {
                SplashScreen(navController)
            }
            composable(ROUTE_LOGIN) {
                LoginScreen(navController)
            }
            composable(ROUTE_REGISTER) {
                RegisterScreen(navController)
            }
            composable(ROUTE_HOME) {
                HomeScreen(navController)
            }
            composable(ROUTE_SCHEDULE_PICKUP) {
                SchedulePickupScreen(navController)
            }
            composable(ROUTE_SUCCESS) {
                SuccessScreen(navController)
            }
            composable(ROUTE_RECYCLE_GUIDE) {
                HomeScreen(navController) 
            }
            composable(ROUTE_PROFILE) {
                ProfileScreen(navController)
            }
            composable(ROUTE_COLLECTION_HISTORY) {
                CollectionHistoryScreen(navController)
            }
            composable(ROUTE_ADMIN_DASHBOARD) {
                AdminDashboardScreen(navController)
            }
            composable(ROUTE_COMMUNICATION) {
                CommunicationScreen(navController)
            }
            composable(ROUTE_ADMIN_COMMUNICATIONS) {
                AdminCommunicationsScreen(navController)
            }
        }
    }
}
