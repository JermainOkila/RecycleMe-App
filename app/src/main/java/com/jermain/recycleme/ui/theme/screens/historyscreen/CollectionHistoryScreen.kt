package com.jermain.recycleme.ui.theme.screens.historyscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jermain.recycleme.ui.theme.DarkBackground
import com.jermain.recycleme.ui.theme.GreenPrimary
import com.jermain.recycleme.ui.theme.RecycleMeTheme
import com.jermain.recycleme.viewmodels.AuthViewModel

data class HistoryItem(val date: String, val type: String, val status: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionHistoryScreen(navController: NavHostController) {
    val userName = AuthViewModel.userName
    val historyList = listOf(
        HistoryItem("10/03/2025", "Recyclable", "Completed"),
        HistoryItem("03/03/2025", "General Waste", "Completed"),
        HistoryItem("24/02/2025", "Organic", "Completed"),
        HistoryItem("17/02/2025", "Recyclable", "Completed")
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Collection History", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (userName.isNotBlank()) {
                Text(
                    text = "$userName's Collections",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            if (historyList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No history found", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(historyList) { item ->
                        HistoryCard(item)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryCard(item: HistoryItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GreenPrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = GreenPrimary)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.type, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                Text(text = item.date, fontSize = 14.sp, color = Color.Gray)
            }
            
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = GreenPrimary.copy(alpha = 0.2f)
            ) {
                Text(
                    text = item.status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = GreenPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview
@Composable
fun CollectionHistoryPreview() {
    RecycleMeTheme {
        CollectionHistoryScreen(rememberNavController())
    }
}
