package com.jermain.recycleme.ui.theme.screens.historyscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.jermain.recycleme.navigation.ROUTE_HOME
import com.jermain.recycleme.models.Pickup
import com.jermain.recycleme.ui.theme.DarkBackground
import com.jermain.recycleme.ui.theme.GreenPrimary
import com.jermain.recycleme.ui.theme.RecycleMeTheme
import com.jermain.recycleme.data.AuthViewModel
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.ExperimentalFoundationApi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CollectionHistoryScreen(navController: NavHostController) {
    val isPreview = LocalInspectionMode.current
    val authViewModel = AuthViewModel(navController, LocalContext.current)
    val userName = AuthViewModel.userName
    val historyList = AuthViewModel.userHistory
    
    // Selection state
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            authViewModel.fetchUserProfile()
            authViewModel.fetchHistory()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        if (selectedIds.isEmpty()) "Collection History" else "${selectedIds.size} Selected", 
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    if (selectedIds.isEmpty()) {
                        IconButton(onClick = { 
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(ROUTE_HOME) { inclusive = true }
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    } else {
                        IconButton(onClick = { selectedIds = emptySet() }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear selection")
                        }
                    }
                },
                actions = {
                    if (selectedIds.isNotEmpty()) {
                        IconButton(onClick = {
                            authViewModel.deletePickups(selectedIds.toList())
                            selectedIds = emptySet()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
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
                .padding(16.dp)
        ) {
            if (userName.isNotBlank() && selectedIds.isEmpty()) {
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
                        HistoryCard(
                            item = item,
                            isSelected = selectedIds.contains(item.id),
                            isInSelectionMode = selectedIds.isNotEmpty(),
                            onToggleSelection = {
                                selectedIds = if (selectedIds.contains(item.id)) {
                                    selectedIds - item.id
                                } else {
                                    selectedIds + item.id
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryCard(
    item: Pickup, 
    isSelected: Boolean, 
    isInSelectionMode: Boolean, 
    onToggleSelection: () -> Unit
) {
    val statusColor = when (item.status.lowercase()) {
        "pending" -> Color(0xFFFFA000) // Orange
        "dispatched" -> Color(0xFF2196F3) // Blue
        "completed" -> GreenPrimary
        "cancelled" -> Color(0xFFFF5252) // Red
        else -> Color.Gray
    }

    val badgeText = when (item.status.lowercase()) {
        "cancelled" -> when (item.refundStatus.lowercase()) {
            "eligible_for_credit" -> "Cancelled (Credit Pending)"
            "credited" -> "Cancelled (Credited)"
            "non_refundable" -> "Cancelled (Non-Refundable)"
            else -> "Cancelled"
        }
        else -> item.status.replaceFirstChar { it.uppercase() }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { if (isInSelectionMode) onToggleSelection() },
                onLongClick = { onToggleSelection() }
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                GreenPrimary.copy(alpha = 0.2f) 
            else 
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, GreenPrimary) else null
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isInSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelection() },
                    colors = CheckboxDefaults.colors(checkedColor = GreenPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                if (item.status == "completed" && item.profileImageUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.profileImageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        when (item.status.lowercase()) {
                            "completed" -> Icons.Default.Check
                            "cancelled" -> Icons.Default.Cancel
                            "dispatched" -> Icons.Default.LocalShipping
                            else -> Icons.Default.PendingActions
                        }, 
                        contentDescription = null, 
                        tint = statusColor
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.wasteType, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                Text(text = "${item.date} • ${item.time}", fontSize = 13.sp, color = Color.Gray)
                if (item.cancellationReason.isNotBlank()) {
                    Text(text = "Reason: ${item.cancellationReason}", fontSize = 11.sp, color = Color(0xFFFF8A80), maxLines = 1)
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = badgeText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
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
