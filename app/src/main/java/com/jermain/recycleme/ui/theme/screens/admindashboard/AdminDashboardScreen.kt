package com.jermain.recycleme.ui.theme.screens.admindashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jermain.recycleme.navigation.ROUTE_LOGIN
import com.jermain.recycleme.ui.theme.DarkBackground
import com.jermain.recycleme.ui.theme.GreenPrimary
import com.jermain.recycleme.ui.theme.RecycleMeTheme
import com.jermain.recycleme.viewmodels.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authViewModel = AuthViewModel(navController, context)
    val requests = AuthViewModel.allRequests

    LaunchedEffect(Unit) {
        authViewModel.fetchAllPickupsForAdmin()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Admin Control Center", fontWeight = FontWeight.ExtraBold) },
                actions = {
                    IconButton(onClick = { navController.navigate(ROUTE_LOGIN) }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Summary Statistics Section
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(label = "Pending", count = "24", icon = Icons.Default.PendingActions, color = Color(0xFFFFA000), modifier = Modifier.weight(1f))
                StatCard(label = "Active Trucks", count = "08", icon = Icons.Default.LocalShipping, color = GreenPrimary, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Waste Analytics Section
            Text(
                text = "Waste Analytics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            WasteAnalyticsCard()

            Spacer(modifier = Modifier.height(16.dp))

            // Pickup Management Section
            Text(
                text = "Recent Request",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            // Dynamic Admin Pickup Cards
            if (requests.isEmpty()) {
                Text("No pending requests", color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp))
            } else {
                requests.forEach { req ->
                    AdminPickupCard(
                        resident = req["residentName"] as? String ?: "Unknown",
                        area = req["address"] as? String ?: "No Address",
                        type = req["wasteType"] as? String ?: "General",
                        time = req["time"] as? String ?: ""
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fleet Management Summary
            Text(
                text = "Fleet Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            FleetItem(truckId = "TRK-001", status = "In Transit", area = "Westlands")
            
            Spacer(modifier = Modifier.weight(1f))

            // Admin Action: Notify Completion
            Button(
                onClick = { 
                    authViewModel.completeAllPickups()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Complete & Notify Users", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun WasteAnalyticsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            AnalyticsBar(label = "General", percentage = 0.65f, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            AnalyticsBar(label = "Recyclable", percentage = 0.45f, color = GreenPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            AnalyticsBar(label = "Organic", percentage = 0.25f, color = Color(0xFFFFA000))
        }
    }
}

@Composable
fun AnalyticsBar(label: String, percentage: Float, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, fontSize = 12.sp, color = Color.LightGray)
            Text(text = "${(percentage * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { percentage },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun StatCard(label: String, count: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = count, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(text = label, fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun AdminPickupCard(resident: String, area: String, type: String, time: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(GreenPrimary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = GreenPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = resident, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = "$area • $time", fontSize = 12.sp, color = Color.Gray)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = type,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = GreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { /* Simulated Dispatch logic */ },
                modifier = Modifier.fillMaxWidth().height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Dispatch Truck", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun FleetItem(truckId: String, status: String, area: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color.Gray)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = truckId, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = area, fontSize = 12.sp, color = Color.Gray)
        }
        Text(
            text = status,
            color = if(status == "In Transit") GreenPrimary else Color.Red.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Preview
@Composable
fun AdminDashboardPreview() {
    RecycleMeTheme {
        AdminDashboardScreen(rememberNavController())
    }
}
