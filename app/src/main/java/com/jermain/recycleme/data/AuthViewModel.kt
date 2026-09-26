package com.jermain.recycleme.data

import android.content.Context
import android.net.Uri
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.InputStream

class AuthViewModel(val navController: NavHostController, val context: Context) {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    companion object {
        var isFirstTimeUser by mutableStateOf(true)
        
        // User Profile Info
        var userName by mutableStateOf("")
        var userEmail by mutableStateOf("")
        var userPhone by mutableStateOf("")
        var userAddress by mutableStateOf("")
        var userProfilePic by mutableStateOf("")
        var userWalletBalance by mutableStateOf(0.0)
        
        // Observable storage for the scheduled pickup
        var activePickupId by mutableStateOf<String?>(null)
        var scheduledPickupDate by mutableStateOf<String?>(null)
        var scheduledPickupTime by mutableStateOf<String?>(null)
        var scheduledWasteType by mutableStateOf<String?>(null)
        var pickupStatus by mutableStateOf("") // "pending", "dispatched", "completed", "cancelled"
        var isPickupCompleted by mutableStateOf(false)
        var lastCompletedPickupId by mutableStateOf<String?>(null)
        var dismissedPickupId by mutableStateOf<String?>(null)

        // Admin and History lists
        val allRequests = mutableStateListOf<Map<String, Any>>()
        val cancelledRequests = mutableStateListOf<Map<String, Any>>()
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
                            userPhone = document.getString("phoneNumber") ?: ""
                            userAddress = document.getString("homeAddress") ?: ""
                            userProfilePic = document.getString("profileImageUrl") ?: ""
                            
                            if (role == "ADMIN") {
                                navController.navigate(ROUTE_ADMIN_DASHBOARD) {
                                    // Pop up to login but keep it in the stack so back takes us there
                                    popUpTo(ROUTE_LOGIN) { inclusive = false }
                                }
                            } else {
                                isFirstTimeUser = userAddress.isBlank()
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(ROUTE_LOGIN) { inclusive = false }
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
                        "phoneNumber" to "",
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

    fun saveProfile(name: String, email: String, phone: String, address: String, imageUri: Uri? = null) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    var uploadedImageUrl = userProfilePic
                    if (imageUri != null) {
                        uploadedImageUrl = uploadToCloudinary(context, imageUri)
                    }

                    val updateMap = hashMapOf(
                        "fullName" to name,
                        "email" to email,
                        "phoneNumber" to phone,
                        "homeAddress" to address,
                        "profileImageUrl" to uploadedImageUrl
                    )
                    
                    db.collection("users").document(userId).update(updateMap as Map<String, Any>).await()
                    
                    withContext(Dispatchers.Main) {
                        userName = name
                        userEmail = email
                        userPhone = phone
                        userAddress = address
                        userProfilePic = uploadedImageUrl
                        isFirstTimeUser = false
                        Toast.makeText(context, "Profile saved", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUTE_HOME)
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private suspend fun uploadToCloudinary(context: Context, uri: Uri): String {
        return withContext(Dispatchers.IO) {
            val contentResolver = context.contentResolver
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val fileByte = inputStream?.readBytes() ?: throw Exception("Image failed to read")
            
            val uploadPreset = "app_image"
            val cloudinaryUrl = "https://api.cloudinary.com/v1_1/dncydbxdd/image/upload"

            val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("file", "image.jpg",
                    fileByte.toRequestBody("image/*".toMediaTypeOrNull()))
                .addFormDataPart("upload_preset", uploadPreset).build()
            
            val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()
            val response = OkHttpClient().newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (!response.isSuccessful) {
                val errorMessage = Regex("\"message\":\"(.*?)\"").find(responseBody ?: "")?.groupValues?.get(1)
                    ?: "Upload failed with code ${response.code}"
                throw Exception(errorMessage)
            }
            
            val secureUrl = Regex("\"secure_url\":\"(.*?)\"")
                .find(responseBody ?: "")?.groupValues?.get(1)
            secureUrl ?: throw Exception("failed to get image url")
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
                "profileImageUrl" to userProfilePic,
                "cancellationReason" to "",
                "refundStatus" to "none",
                "amountPaid" to 150.0,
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

    fun savePickupWithWallet(date: String, time: String, type: String, amount: Double = 150.0) {
        val userId = auth.currentUser?.uid
        if (userId == null) return
        if (userWalletBalance < amount) {
            Toast.makeText(context, "Insufficient wallet balance", Toast.LENGTH_SHORT).show()
            return
        }

        val newBalance = userWalletBalance - amount
        val userRef = db.collection("users").document(userId)
        
        userRef.update("walletBalance", newBalance).addOnSuccessListener {
            userWalletBalance = newBalance
            val pickupMap = hashMapOf(
                "residentId" to userId,
                "residentName" to userName,
                "address" to userAddress,
                "date" to date,
                "time" to time,
                "wasteType" to type,
                "status" to "pending",
                "profileImageUrl" to userProfilePic,
                "cancellationReason" to "",
                "refundStatus" to "none",
                "amountPaid" to amount,
                "timestamp" to com.google.firebase.Timestamp.now()
            )
            db.collection("pickups").add(pickupMap).addOnSuccessListener {
                scheduledPickupDate = date
                scheduledPickupTime = time
                scheduledWasteType = type
                isPickupCompleted = false
                Toast.makeText(context, "Paid KES ${amount.toInt()} using Wallet Credit!", Toast.LENGTH_SHORT).show()
                navController.navigate(com.jermain.recycleme.navigation.ROUTE_SUCCESS)
            }.addOnFailureListener {
                Toast.makeText(context, "Failed to book pickup", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(context, "Wallet payment failed", Toast.LENGTH_SHORT).show()
        }
    }

    fun cancelPickup(pickupId: String? = null, currentStatus: String = "", reason: String) {
        val idToCancel = pickupId ?: activePickupId
        if (idToCancel.isNullOrBlank()) {
            Toast.makeText(context, "No active pickup found to cancel", Toast.LENGTH_SHORT).show()
            return
        }

        val statusToEvaluate = if (currentStatus.isNotBlank()) currentStatus else pickupStatus
        if (statusToEvaluate.lowercase() == "completed") {
            Toast.makeText(context, "Completed pickups cannot be cancelled", Toast.LENGTH_LONG).show()
            return
        }

        val isPending = statusToEvaluate.lowercase() == "pending" || statusToEvaluate.isBlank()
        val refundStat = if (isPending) "eligible_for_credit" else "non_refundable"

        val updateMap = hashMapOf<String, Any>(
            "status" to "cancelled",
            "cancellationReason" to reason,
            "refundStatus" to refundStat
        )

        db.collection("pickups").document(idToCancel).update(updateMap).addOnSuccessListener {
            if (idToCancel == activePickupId) {
                activePickupId = null
                scheduledPickupDate = null
                scheduledPickupTime = null
                scheduledWasteType = null
                pickupStatus = ""
            }

            if (isPending) {
                Toast.makeText(
                    context,
                    "Request Cancelled. You are eligible for an in-app wallet credit. Admin will process your credit.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    context,
                    "Request Cancelled. Since the driver was already dispatched/en route, this request is non-refundable.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to cancel request", Toast.LENGTH_SHORT).show()
        }
    }

    fun fetchUserPickup() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("pickups")
                .whereEqualTo("residentId", userId)
                .whereIn("status", listOf("pending", "dispatched"))
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("FirestoreError", "Fetch pending failed: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot != null && !snapshot.isEmpty) {
                        val doc = snapshot.documents[0]
                        activePickupId = doc.id
                        scheduledPickupDate = doc.getString("date")
                        scheduledPickupTime = doc.getString("time")
                        scheduledWasteType = doc.getString("wasteType")
                        pickupStatus = doc.getString("status") ?: "pending"
                        isPickupCompleted = false
                    } else {
                        // No active pickups, clear the scheduled data
                        activePickupId = null
                        scheduledPickupDate = null
                        scheduledPickupTime = null
                        scheduledWasteType = null
                        pickupStatus = ""
                        
                        // Check for the most recent completed pickup to show success message
                        db.collection("pickups")
                            .whereEqualTo("residentId", userId)
                            .whereEqualTo("status", "completed")
                            .get()
                            .addOnSuccessListener { completedSnapshot ->
                                if (!completedSnapshot.isEmpty) {
                                    val doc = completedSnapshot.documents
                                        .sortedByDescending { it.getTimestamp("timestamp") }
                                        .firstOrNull()
                                    
                                    val pickupId = doc?.id
                                    lastCompletedPickupId = pickupId
                                    
                                    if (pickupId != null && pickupId != dismissedPickupId) {
                                        isPickupCompleted = true
                                        pickupStatus = "completed"
                                    } else {
                                        isPickupCompleted = false
                                    }
                                } else {
                                    isPickupCompleted = false
                                }
                            }
                    }
                }
        }
    }

    fun dispatchPickup(pickupId: String) {
        db.collection("pickups").document(pickupId)
            .update("status", "dispatched")
            .addOnSuccessListener {
                Toast.makeText(context, "Pickup Dispatched!", Toast.LENGTH_SHORT).show()
            }
    }

    fun fetchAllPickupsForAdmin() {
        db.collection("pickups")
            .whereIn("status", listOf("pending", "dispatched"))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(context, "Admin error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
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
            .whereIn("status", listOf("pending", "dispatched"))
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
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("FirestoreError", "History failed: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        userHistory.clear()
                        // Sort in memory to avoid the index error
                        val pickups = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(Pickup::class.java)?.copy(id = doc.id)
                        }.sortedByDescending { it.date } // Temporary sort by date string
                        
                        userHistory.addAll(pickups)
                    }
                }
        }
    }

    fun fetchUserProfile() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("users").document(userId).get().addOnSuccessListener { document ->
                if (document.exists()) {
                    userName = document.getString("fullName") ?: ""
                    userEmail = document.getString("email") ?: ""
                    userPhone = document.getString("phoneNumber") ?: ""
                    userAddress = document.getString("homeAddress") ?: ""
                    userProfilePic = document.getString("profileImageUrl") ?: ""
                    userWalletBalance = document.getDouble("walletBalance") ?: 0.0
                }
            }
        }
    }

    fun fetchCancelledPickupsForAdmin() {
        db.collection("pickups")
            .whereEqualTo("status", "cancelled")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    cancelledRequests.clear()
                    snapshot.documents.forEach { doc ->
                        val map = doc.data?.toMutableMap() ?: mutableMapOf()
                        map["id"] = doc.id
                        cancelledRequests.add(map)
                    }
                }
            }
    }

    fun grantWalletCredit(pickupId: String, residentId: String, amount: Double = 150.0) {
        if (residentId.isBlank()) {
            Toast.makeText(context, "Resident ID not found", Toast.LENGTH_SHORT).show()
            return
        }

        val userRef = db.collection("users").document(residentId)
        userRef.get().addOnSuccessListener { doc ->
            val currentBal = doc.getDouble("walletBalance") ?: 0.0
            val newBal = currentBal + amount

            val batch = db.batch()
            batch.update(userRef, "walletBalance", newBal)
            batch.update(db.collection("pickups").document(pickupId), "refundStatus", "credited")

            batch.commit().addOnSuccessListener {
                Toast.makeText(context, "Granted KES ${amount.toInt()} wallet credit!", Toast.LENGTH_SHORT).show()
            }.addOnFailureListener {
                Toast.makeText(context, "Failed to grant credit", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to fetch resident profile", Toast.LENGTH_SHORT).show()
        }
    }

    fun deletePickups(ids: List<String>) {
        val batch = db.batch()
        ids.forEach { id ->
            val ref = db.collection("pickups").document(id)
            batch.delete(ref)
        }
        batch.commit().addOnSuccessListener {
            Toast.makeText(context, "Deleted ${ids.size} items", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to delete items", Toast.LENGTH_SHORT).show()
        }
    }
}
