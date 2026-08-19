package com.jermain.recycleme.data

import com.jermain.recycleme.models.AccessTokenResponse
import com.jermain.recycleme.models.STKPushRequest
import com.jermain.recycleme.models.STKPushResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface DarajaApi {
    @GET("oauth/v1/generate?grant_type=client_credentials")
    suspend fun getAccessToken(
        @Header("Authorization") authHeader: String
    ): AccessTokenResponse

    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun sendSTKPush(
        @Header("Authorization") authHeader: String,
        @Body request: STKPushRequest
    ): STKPushResponse
}
