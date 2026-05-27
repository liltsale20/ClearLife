package com.example.clearlife.data.model

data class UserProfile(
    val uid: String = "",
    val nomeCompleto: String = "",
    val email: String = "",
    val fotoProfilo: String = "",
    val guest: Boolean = false
)

