package com.jermain.recycleme.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jermain.recycleme.ui.theme.screens.historyscreen.CollectionHistoryScreen
import com.jermain.recycleme.ui.theme.screens.homescreen.HomeScreen
import com.jermain.recycleme.ui.theme.screens.loginscreen.LoginScreen
import com.jermain.recycleme.ui.theme.screens.pickupscreen.SchedulePickupScreen
import com.jermain.recycleme.ui.theme.screens.pickupscreen.SuccessScreen
import com.jermain.recycleme.ui.theme.screens.profilescreen.ProfileScreen
import com.jermain.recycleme.ui.theme.screens.registrationscreen.RegisterScreen
import com.jermain.recycleme.ui.theme.screens.splash.SplashScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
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
            // Reusing HomeScreen as placeholder for Guide
            HomeScreen(navController) 
        }
        composable(ROUTE_PROFILE) {
            ProfileScreen(navController)
        }
        composable(ROUTE_COLLECTION_HISTORY) {
            CollectionHistoryScreen(navController)
        }
    }
}
