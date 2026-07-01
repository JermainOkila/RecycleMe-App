package com.jermain.recycleme.viewmodels

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import com.jermain.recycleme.navigation.ROUTE_HOME
import com.jermain.recycleme.navigation.ROUTE_LOGIN
import com.jermain.recycleme.navigation.ROUTE_PROFILE

class AuthViewModel(val navController: NavHostController, val context: Context) {
    companion object {
        var isFirstTimeUser by mutableStateOf(true)
        
        // User Profile Info
        var userName by mutableStateOf("")
        var userEmail by mutableStateOf("")
        var userAddress by mutableStateOf("")
        
        // Observable storage for the scheduled pickup
        var scheduledPickupDate by mutableStateOf<String?>(null)
        var scheduledPickupTime by mutableStateOf<String?>(null)
        var scheduledWasteType by mutableStateOf<String?>(null)
        var isPickupCompleted by mutableStateOf(false)
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
        } else if (email == "admin@recycle.me") {
            // Secret admin login
            navController.navigate(com.jermain.recycleme.navigation.ROUTE_ADMIN_DASHBOARD) {
                popUpTo(ROUTE_LOGIN) { inclusive = true }
            }
        } else {
            // Mock login success
            isFirstTimeUser = false // Returning user
            navController.navigate(ROUTE_HOME) {
                popUpTo(ROUTE_LOGIN) { inclusive = true }
            }
        }
    }

    fun signup(name: String, email: String, pass: String, confpass: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank() || confpass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
        } else if (pass != confpass) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
        } else {
            // Mock signup success - now taking them to Profile to complete setup
            isFirstTimeUser = true
            navController.navigate(ROUTE_PROFILE)
        }
    }
}
