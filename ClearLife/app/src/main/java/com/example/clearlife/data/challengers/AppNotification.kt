package com.example.clearlife.data.challengers
import com.google.firebase.Timestamp

data class AppNotification(
    val id: String = "",
    val type: String = "",
    val requestId: String = "",
    val title: String = "",
    val message: String = "",
    val read: Boolean = false,
    val createdAt: Timestamp? = null
)