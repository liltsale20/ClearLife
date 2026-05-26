package com.example.clearlife.data.model

data class UserProfile(
    val uid: String = "",
    val nomeCompleto: String = "",
    val email: String = "",
    val fotoProfilo: String = "",
    val citta: String = "",
    val dataNascita: String = "",
    val genere: String = "",
    val obiettivo: String = "",
    val sfidaPrincipale: String = "",
    val telefono: String = "",
    val bio: String = "",
    val profiloCompleto: Boolean = false,
    val isGuest: Boolean = false
)

