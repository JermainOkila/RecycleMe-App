package com.jermain.recycleme.models

import com.google.firebase.Timestamp

data class Communication(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val type: String = "General", // Complaint, Concern, Suggestion
    val message: String = "",
    val status: String = "Pending", // Pending, Resolved
    val timestamp: Timestamp = Timestamp.now(),
    val adminReply: String = "",
    val hasUnreadReply: Boolean = false
)
