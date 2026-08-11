package com.jermain.recycleme.ui.theme.screens.admindashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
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
import com.jermain.recycleme.ui.theme.DarkBackground
import com.jermain.recycleme.ui.theme.GreenPrimary
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCommunicationsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val viewModel = CommunicationViewModel(navController, context)
    val messages = CommunicationViewModel.allMessagesForAdmin
    var selectedMessage by remember { mutableStateOf<Communication?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchAllMessagesForAdmin()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User Feedback & Issues 📬", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
        ) {
            if (messages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No user messages yet.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        AdminMessageCard(
                            message = message,
                            onReply = { selectedMessage = message }
                        )
                    }
                }
            }
        }
    }

    if (selectedMessage != null) {
        ReplyDialog(
            message = selectedMessage!!,
            onDismiss = { selectedMessage = null },
            onSendReply = { reply ->
                viewModel.replyToMessage(selectedMessage!!.id, reply)
                selectedMessage = null
            }
        )
    }
}

@Composable
fun AdminMessageCard(message: Communication, onReply: () -> Unit) {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateString = sdf.format(message.timestamp.toDate())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(GreenPrimary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = GreenPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = message.senderName, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = "$dateString • ${message.type}", fontSize = 12.sp, color = Color.Gray)
                }
                Surface(
                    color = if (message.status == "Resolved") Color(0xFF4CAF50).copy(alpha = 0.1f) else Color(0xFFFF9800).copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Text(
                        text = message.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = if (message.status == "Resolved") Color(0xFF4CAF50) else Color(0xFFFF9800),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = message.message, color = Color.White.copy(alpha = 0.9f))

            if (message.adminReply.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Your Reply:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GreenPrimary)
                Text(text = message.adminReply, fontSize = 13.sp, color = Color.Gray)
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onReply,
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reply to Resident", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ReplyDialog(message: Communication, onDismiss: () -> Unit, onSendReply: (String) -> Unit) {
    var replyText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reply to ${message.senderName}") },
        text = {
            Column {
                Text(text = "Resident's Message:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(text = message.message, fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    placeholder = { Text("Type your response...") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSendReply(replyText) }, enabled = replyText.isNotBlank()) {
                Text("Send Reply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
