package com.jermain.recycleme.data

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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

/**
 * ProfilePicViewModel handles the logic for uploading profile pictures
 * to Cloudinary and updating the user's profile in Firestore.
 */
class ProfilePicViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    
    private val cloudinaryUrl = "https://api.cloudinary.com/v1_1/dncydbxdd/image/upload"
    private val uploadPreset = "app_image"

    fun updateProfileImage(context: Context, imageUri: Uri, onSuccess: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1. Upload to Cloudinary
                val uploadedUrl = uploadToCloudinary(context, imageUri)
                
                // 2. Update Firestore
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    db.collection("users").document(userId)
                        .update("profileImageUrl", uploadedUrl)
                        .await()
                    
                    withContext(Dispatchers.Main) {
                        AuthViewModel.userProfilePic = uploadedUrl
                        onSuccess(uploadedUrl)
                        Toast.makeText(context, "Profile picture updated", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private suspend fun uploadToCloudinary(context: Context, uri: Uri): String {
        return withContext(Dispatchers.IO) {
            val contentResolver = context.contentResolver
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val fileByte = inputStream?.readBytes() ?: throw Exception("Failed to read image")

            val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("file", "profile.jpg",
                    fileByte.toRequestBody("image/*".toMediaTypeOrNull()))
                .addFormDataPart("upload_preset", uploadPreset).build()

            val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()
            val response = OkHttpClient().newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful) {
                val errorMessage = Regex("\"message\":\"(.*?)\"").find(responseBody ?: "")?.groupValues?.get(1)
                    ?: "Upload failed: ${response.code}"
                throw Exception(errorMessage)
            }

            val secureUrl = Regex("\"secure_url\":\"(.*?)\"").find(responseBody ?: "")?.groupValues?.get(1)
            secureUrl ?: throw Exception("Failed to retrieve image URL")
        }
    }
}
