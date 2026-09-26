package com.jermain.recycleme.models

data class Pickup(
    val id: String = "",
    val residentId: String = "",
    val residentName: String = "",
    val address: String = "",
    val date: String = "",
    val time: String = "",
    val wasteType: String = "",
    val status: String = "pending",
    val profileImageUrl: String = "",
    val cancellationReason: String = "",
    val refundStatus: String = "none",
    val amountPaid: Double = 150.0
)
