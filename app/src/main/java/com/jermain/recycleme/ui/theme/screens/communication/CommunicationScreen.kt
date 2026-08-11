package com.jermain.recycleme.ui.theme.screens.communication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.jermain.recycleme.data.CommunicationViewModel
import com.jermain.recycleme.models.Communication
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunicationScreen(navController: NavHostController) {
    val context = LocalContext.current
    val viewModel = CommunicationViewModel(navController, context)
    val messages = CommunicationViewModel.userMessages
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.fetchUserMessages()
        viewModel.markMessagesAsRead()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications & Chat 💬", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Default.AddComment, contentDescription = null) },
                text = { Text("Send Message") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (messages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No messages yet! 📮", fontSize = 20.sp, color = Color.Gray)
                        Text("Need help? Send us a message!", fontSize = 14.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        UserMessageCard(message)
                    }
                }
            }
        }
    }

    if (showDialog) {
        SendMessageDialog(
            onDismiss = { showDialog = false },
            onSend = { type, msg ->
                viewModel.sendMessage(type, msg)
                showDialog = false
            }
        )
    }
}

@Composable
fun UserMessageCard(message: Communication) {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateString = sdf.format(message.timestamp.toDate())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (message.type) {
                    "Complaint" -> "😡"
                    "Concern" -> "🤔"
                    "Suggestion" -> "💡"
                    else -> "💬"
                }
                Text(text = icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = message.type, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = dateString, fontSize = 12.sp, color = Color.Gray)
                }
                StatusBadge(message.status)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = message.message, fontSize = 15.sp)

            if (message.adminReply.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(text = "Admin Reply 👑", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = message.adminReply, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = if (status == "Resolved") Color(0xFF4CAF50) else Color(0xFFFF9800)
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = CircleShape,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMessageDialog(onDismiss: () -> Unit, onSend: (String, String) -> Unit) {
    var messageText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("General") }
    val types = listOf("General", "Complaint", "Concern", "Suggestion")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send us a message! ✍️") },
        text = {
            Column {
                Text("What's on your mind?", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                
                // Simple type selector using chips
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    types.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    placeholder = { Text("Type your message here...") },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (messageText.isNotBlank()) onSend(selectedType, messageText) },
                enabled = messageText.isNotBlank()
            ) {
                Text("Send 🚀")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
