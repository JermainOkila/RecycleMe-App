package com.jermain.recycleme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jermain.recycleme.navigation.AppNavHost
import com.jermain.recycleme.ui.theme.RecycleMeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecycleMeTheme {
                AppNavHost()
            }
        }
    }
}
