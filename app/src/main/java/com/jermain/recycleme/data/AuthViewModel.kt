package com.jermain.recycleme.data

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.jermain.recycleme.models.Pickup
import com.jermain.recycleme.navigation.ROUTE_ADMIN_DASHBOARD
import com.jermain.recycleme.navigation.ROUTE_HOME
import com.jermain.recycleme.navigation.ROUTE_LOGIN
import com.jermain.recycleme.navigation.ROUTE_PROFILE

class AuthViewModel(val navController: NavHostController, val context: Context) {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    companion object {
        var isFirstTimeUser by mutableStateOf(true)
        
        // User Profile Info
        var userName by mutableStateOf("")
        var userEmail by mutableStateOf("")
        var userAddress by mutableStateOf("")
        
        // Observable storage for the scheduled pickup
        var scheduledPickupDate by mutableStateOf<String?>(null)
        var scheduledPickupTime by mutableStateOf<String?>(null)
        var scheduledWasteType by mutableStateOf<String?>(null)
        var isPickupCompleted by mutableStateOf(false)

        // Admin and History lists
        val allRequests = mutableStateListOf<Map<String, Any>>()
        val userHistory = mutableStateListOf<Pickup>()
    }
    
    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    db.collection("users").document(userId).get().addOnSuccessListener { document ->
                        if (document.exists()) {
                            val role = document.getString("role") ?: "RESIDENT"
                            userName = document.getString("fullName") ?: ""
                            userEmail = document.getString("email") ?: ""
                            userAddress = document.getString("homeAddress") ?: ""
                            
                            if (role == "ADMIN") {
                                navController.navigate(ROUTE_ADMIN_DASHBOARD) {
                                    popUpTo(ROUTE_LOGIN) { inclusive = true }
                                }
                            } else {
                                isFirstTimeUser = userAddress.isBlank()
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(ROUTE_LOGIN) { inclusive = true }
                                }
                            }
                        }
                    }
                }
            } else {
                Toast.makeText(context, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun signup(name: String, email: String, pass: String, confpass: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank() || confpass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }
        if (pass != confpass) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    val userMap = hashMapOf(
                        "uid" to userId,
                        "fullName" to name,
                        "email" to email,
                        "role" to "RESIDENT",
                        "homeAddress" to ""
                    )
                    db.collection("users").document(userId).set(userMap).addOnSuccessListener {
                        userName = name
                        userEmail = email
                        isFirstTimeUser = true
                        navController.navigate(ROUTE_PROFILE)
                    }
                }
            } else {
                Toast.makeText(context, "Signup failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun saveProfile(name: String, email: String, address: String) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            val updateMap = hashMapOf(
                "fullName" to name,
                "email" to email,
                "homeAddress" to address
            )
            db.collection("users").document(userId).update(updateMap as Map<String, Any>).addOnSuccessListener {
                userName = name
                userEmail = email
                userAddress = address
                isFirstTimeUser = false
                navController.navigate(ROUTE_HOME)
            }.addOnFailureListener {
                Toast.makeText(context, "Failed to save profile", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun savePickup(date: String, time: String, type: String) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            val pickupMap = hashMapOf(
                "residentId" to userId,
                "residentName" to userName,
                "address" to userAddress,
                "date" to date,
                "time" to time,
                "wasteType" to type,
                "status" to "pending",
                "timestamp" to com.google.firebase.Timestamp.now()
            )
            db.collection("pickups").add(pickupMap).addOnSuccessListener {
                scheduledPickupDate = date
                scheduledPickupTime = time
                scheduledWasteType = type
                isPickupCompleted = false
                navController.navigate(com.jermain.recycleme.navigation.ROUTE_SUCCESS)
            }.addOnFailureListener {
                Toast.makeText(context, "Failed to book pickup", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun fetchUserPickup() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("pickups")
                .whereEqualTo("residentId", userId)
                .whereEqualTo("status", "pending")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val doc = snapshot.documents[0]
                        scheduledPickupDate = doc.getString("date")
                        scheduledPickupTime = doc.getString("time")
                        scheduledWasteType = doc.getString("wasteType")
                        isPickupCompleted = false
                    } else {
                        db.collection("pickups")
                            .whereEqualTo("residentId", userId)
                            .whereEqualTo("status", "completed")
                            .orderBy("timestamp", Query.Direction.DESCENDING)
                            .limit(1)
                            .get()
                            .addOnSuccessListener { completedSnapshot ->
                                if (!completedSnapshot.isEmpty) {
                                    isPickupCompleted = true
                                } else {
                                    scheduledPickupDate = null
                                    isPickupCompleted = false
                                }
                            }
                    }
                }
        }
    }

    fun fetchAllPickupsForAdmin() {
        db.collection("pickups")
            .whereEqualTo("status", "pending")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    allRequests.clear()
                    snapshot.documents.forEach { doc ->
                        val map = doc.data?.toMutableMap() ?: mutableMapOf()
                        map["id"] = doc.id
                        allRequests.add(map)
                    }
                }
            }
    }

    fun completeAllPickups() {
        db.collection("pickups")
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.documents.forEach { doc ->
                    db.collection("pickups").document(doc.id).update("status", "completed")
                }
            }
    }

    fun fetchHistory() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("pickups")
                .whereEqualTo("residentId", userId)
                .whereEqualTo("status", "completed")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        userHistory.clear()
                        snapshot.documents.forEach { doc ->
                            val pickup = doc.toObject(Pickup::class.java)
                            if (pickup != null) userHistory.add(pickup)
                        }
                    }
                }
        }
    }
}
