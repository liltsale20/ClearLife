package com.example.clearlife.data.model

import com.google.firebase.Timestamp

data class FriendRequest(
    val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val fromEmail: String = "",
    val fromFotoProfilo: String = "",
    val toUid: String = "",
    val toName: String = "",
    val toEmail: String = "",
    val status: String = "pending",
    val createdAt: Timestamp? = null
)

data class Friend(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val fotoProfilo: String = "",
    val createdAt: Timestamp? = null
)

data class AppNotification(
    val id: String = "",
    val type: String = "", // "friend_request", "goal"
    val requestId: String = "",
    val title: String = "",
    val message: String = "",
    val read: Boolean = false,
    val createdAt: Timestamp? = null
)

data class LeaderboardUser(
    val uid: String = "",
    val name: String = "",
    val fotoProfilo: String = "",
    val days: Int = 0,
    val isMe: Boolean = false
)
