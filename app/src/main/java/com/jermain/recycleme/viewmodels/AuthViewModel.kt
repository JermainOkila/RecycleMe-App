package com.jermain.recycleme.viewmodels

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavHostController
import com.jermain.recycleme.navigation.ROUTE_HOME
import com.jermain.recycleme.navigation.ROUTE_LOGIN
import com.jermain.recycleme.navigation.ROUTE_PROFILE

class AuthViewModel(val navController: NavHostController, val context: Context) {
    companion object {
        var isFirstTimeUser: Boolean = false
        
        // Mock storage for the scheduled pickup
        var scheduledPickupDate: String? = null
        var scheduledPickupTime: String? = null
        var scheduledWasteType: String? = null
    }
    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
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
