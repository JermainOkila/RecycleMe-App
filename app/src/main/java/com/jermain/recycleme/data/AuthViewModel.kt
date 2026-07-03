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
        var userAddress by mutableStateOf("")
        var userProfilePic by mutableStateOf("")
        
        // Observable storage for the scheduled pickup
        var scheduledPickupDate by mutableStateOf<String?>(null)
        var scheduledPickupTime by mutableStateOf<String?>(null)
        var scheduledWasteType by mutableStateOf<String?>(null)
        var isPickupCompleted by mutableStateOf(false)
        var lastCompletedPickupId by mutableStateOf<String?>(null)
        var dismissedPickupId by mutableStateOf<String?>(null)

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
                            userProfilePic = document.getString("profileImageUrl") ?: ""
                            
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

    fun saveProfile(name: String, email: String, address: String, imageUri: Uri? = null) {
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
                        "homeAddress" to address,
                        "profileImageUrl" to uploadedImageUrl
                    )
                    
                    db.collection("users").document(userId).update(updateMap as Map<String, Any>).await()
                    
                    withContext(Dispatchers.Main) {
                        userName = name
                        userEmail = email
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
                        // No pending pickups, clear the scheduled data
                        scheduledPickupDate = null
                        scheduledPickupTime = null
                        scheduledWasteType = null
                        
                        // Check for the most recent completed pickup to show success message
                        db.collection("pickups")
                            .whereEqualTo("residentId", userId)
                            .whereEqualTo("status", "completed")
                            .orderBy("timestamp", Query.Direction.DESCENDING)
                            .limit(1)
                            .get()
                            .addOnSuccessListener { completedSnapshot ->
                                if (!completedSnapshot.isEmpty) {
                                    val doc = completedSnapshot.documents[0]
                                    val pickupId = doc.id
                                    lastCompletedPickupId = pickupId
                                    
                                    // Only show completion UI if the user hasn't dismissed this specific pickup
                                    if (pickupId != dismissedPickupId) {
                                        isPickupCompleted = true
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
