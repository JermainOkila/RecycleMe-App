package com.jermain.recycleme.data

import android.util.Base64
import androidx.lifecycle.ViewModel
import com.jermain.recycleme.models.STKPushRequest
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

class MpesaViewModel : ViewModel() {
    // IMPORTANT: Replace these with your actual credentials from the Daraja Portal
    private val consumerKey = "iq6Po2ERQWqvHWaOn37JPO68Dl3zvb5GQGZZ6PCMhQvuWUc4"
    private val consumerSecret = "Ki2XmqwfdhXQzDoULo0WxlY1gqAhxyvxUArokIAftEcN0aGVdA5iUxA8SUn08yOM"
    private val businessShortCode = "174379" // Default Sandbox Shortcode
    private val passkey = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
    private val callbackUrl = "https://mydomain.com/path" // Must be a valid HTTPS URL

    private val api: DarajaApi by lazy {
        val logging = HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl("https://sandbox.safaricom.co.ke/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(DarajaApi::class.java)
    }

    suspend fun initiateSTKPush(phoneNumber: String, amount: String): String? {
        val formattedPhone = formatPhoneNumber(phoneNumber)
        try {
            // 1. Get Access Token
            val authHeader = "Basic " + Base64.encodeToString(
                "$consumerKey:$consumerSecret".toByteArray(),
                Base64.NO_WRAP
            )
            val tokenResponse = api.getAccessToken(authHeader)
            val bearerToken = "Bearer ${tokenResponse.access_token}"

            // 2. Prepare STK Push Body
            val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
            val password = Base64.encodeToString(
                "$businessShortCode$passkey$timestamp".toByteArray(),
                Base64.NO_WRAP
            )
            
            val request = STKPushRequest(
                BusinessShortCode = businessShortCode,
                Password = password,
                Timestamp = timestamp,
                Amount = amount,
                PartyA = formattedPhone, 
                PartyB = businessShortCode,
                PhoneNumber = formattedPhone,
                CallBackURL = callbackUrl,
                AccountReference = "RecycleMe",
                TransactionDesc = "Waste Pickup Payment"
            )

            // 3. Send STK Push
            val response = api.sendSTKPush(bearerToken, request)
            return if (response.ResponseCode == "0") {
                response.CustomerMessage
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun formatPhoneNumber(phone: String): String {
        var clean = phone.replace("+", "").replace(" ", "")
        if (clean.startsWith("0")) {
            clean = "254" + clean.substring(1)
        } else if (clean.startsWith("7") || clean.startsWith("1")) {
            clean = "254$clean"
        }
        return clean
    }
}
