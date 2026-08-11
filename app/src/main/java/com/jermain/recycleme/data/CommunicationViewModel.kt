package com.jermain.recycleme.data

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jermain.recycleme.models.Communication

class CommunicationViewModel(val navController: NavHostController, val context: Context) {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    companion object {
        val userMessages = mutableStateListOf<Communication>()
        val allMessagesForAdmin = mutableStateListOf<Communication>()
        var unreadCount by mutableIntStateOf(0)
    }

    fun sendMessage(type: String, message: String) {
        val userId = auth.currentUser?.uid
        val userName = AuthViewModel.userName

        if (userId != null && message.isNotBlank()) {
            val comm = Communication(
                senderId = userId,
                senderName = userName,
                type = type,
                message = message,
                status = "Pending"
            )

            db.collection("communications").add(comm).addOnSuccessListener {
                Toast.makeText(context, "Message sent successfully! 🚀", Toast.LENGTH_SHORT).show()
            }.addOnFailureListener {
                Toast.makeText(context, "Failed to send message. 😟", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun fetchUserMessages() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("communications")
                .whereEqualTo("senderId", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    if (snapshot != null) {
                        userMessages.clear()
                        var count = 0
                        val list = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(Communication::class.java)?.copy(id = doc.id)
                        }.sortedByDescending { it.timestamp }
                        
                        list.forEach { comm ->
                            userMessages.add(comm)
                            if (comm.hasUnreadReply) count++
                        }
                        unreadCount = count
                    }
                }
        }
    }

    fun markMessagesAsRead() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("communications")
                .whereEqualTo("senderId", userId)
                .whereEqualTo("hasUnreadReply", true)
                .get()
                .addOnSuccessListener { snapshot ->
                    snapshot.documents.forEach { doc ->
                        db.collection("communications").document(doc.id)
                            .update("hasUnreadReply", false)
                    }
                    unreadCount = 0
                }
        }
    }

    fun fetchAllMessagesForAdmin() {
        db.collection("communications")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    allMessagesForAdmin.clear()
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Communication::class.java)?.copy(id = doc.id)
                    }.sortedByDescending { it.timestamp }
                    allMessagesForAdmin.addAll(list)
                }
            }
    }

    fun replyToMessage(messageId: String, reply: String) {
        db.collection("communications").document(messageId)
            .update(
                "adminReply", reply,
                "status", "Resolved",
                "hasUnreadReply", true
            ).addOnSuccessListener {
                Toast.makeText(context, "Reply sent! ✅", Toast.LENGTH_SHORT).show()
            }
    }
}
