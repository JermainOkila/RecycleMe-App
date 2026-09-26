package com.jermain.recycleme.models

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val profileImageUrl: String = "",
    val role: String = "RESIDENT", // RESIDENT or ADMIN
    val walletBalance: Double = 0.0
)
