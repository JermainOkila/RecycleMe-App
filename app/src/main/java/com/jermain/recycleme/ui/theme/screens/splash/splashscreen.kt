package com.jermain.recycleme.ui.theme.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jermain.recycleme.navigation.ROUTE_LOGIN
import com.jermain.recycleme.navigation.ROUTE_REGISTER
import com.jermain.recycleme.navigation.ROUTE_SPLASH
import com.jermain.recycleme.ui.theme.DarkBackground
import com.jermain.recycleme.ui.theme.GreenPrimary
import com.jermain.recycleme.ui.theme.RecycleMeTheme
import com.jermain.recycleme.viewmodels.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController) {
    LaunchedEffect(Unit) {
        delay(3000) 
        
        // Logic for First Time User Flow
        if (AuthViewModel.isFirstTimeUser) {
            navController.navigate(ROUTE_REGISTER) {
                popUpTo(ROUTE_SPLASH) { inclusive = true }
            }
        } else {
            navController.navigate(ROUTE_LOGIN) {
                popUpTo(ROUTE_SPLASH) { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Eco,
            contentDescription = "RecycleMe Logo",
            tint = GreenPrimary,
            modifier = Modifier.size(120.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "RecycleMe",
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GreenPrimary,
            letterSpacing = 2.sp
        )
        
        Text(
            text = "Make waste management simple",
            fontSize = 16.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    RecycleMeTheme {
        SplashScreen(rememberNavController())
    }
}
