package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class Friend(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Timestamp? = null
)