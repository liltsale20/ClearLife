package com.example.clearlife.data.challengers
import com.google.firebase.Timestamp

data class FriendRequest(
    val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val fromEmail: String = "",
    val toUid: String = "",
    val toName: String = "",
    val toEmail: String = "",
    val status: String = "pending",
    val createdAt: Timestamp? = null
)
