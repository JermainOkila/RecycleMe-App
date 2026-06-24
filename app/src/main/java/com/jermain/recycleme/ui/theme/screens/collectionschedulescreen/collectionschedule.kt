package com.jermain.recycleme.ui.theme.screens.collectionschedulescreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jermain.recycleme.models.Schedule
import com.jermain.recycleme.navigation.ROUTE_HOME
import com.jermain.recycleme.ui.theme.RecycleMeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScheduleScreen(navController: NavHostController) {
    // Mock data for the schedule
    val schedules = listOf(
        Schedule(id = "1", area = "Westlands", day = "Monday", time = "08:00 AM"),
        Schedule(id = "2", area = "Kilimani", day = "Tuesday", time = "09:30 AM"),
        Schedule(id = "3", area = "Lavington", day = "Wednesday", time = "07:00 AM"),
        Schedule(id = "4", area = "Karen", day = "Thursday", time = "10:00 AM"),
        Schedule(id = "5", area = "Langata", day = "Friday", time = "08:30 AM"),
        Schedule(id = "6", area = "South B", day = "Saturday", time = "07:30 AM")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Collection Schedule", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(ROUTE_HOME) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Text(
                text = "Upcoming Pickups",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(schedules) { schedule ->
                    ScheduleCard(schedule)
                }
            }
        }
    }
}

@Composable
fun ScheduleCard(schedule: Schedule) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                ScheduleRow(
                    icon = Icons.Default.LocationOn,
                    label = "Area:",
                    value = schedule.area
                )
                Spacer(modifier = Modifier.height(8.dp))
                ScheduleRow(
                    icon = Icons.Default.DateRange,
                    label = "Day:",
                    value = schedule.day
                )
                Spacer(modifier = Modifier.height(8.dp))
                ScheduleRow(
                    icon = Icons.Default.Notifications,
                    label = "Time:",
                    value = schedule.time
                )
            }
            
            IconButton(
                onClick = { /* Set Reminder */ },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(Icons.Default.Notifications, contentDescription = "Set Reminder")
            }
        }
    }
}

@Composable
fun ScheduleRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CollectionSchedulePreview() {
    RecycleMeTheme {
        CollectionScheduleScreen(rememberNavController())
    }
}
