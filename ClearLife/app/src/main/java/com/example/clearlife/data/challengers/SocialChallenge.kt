package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class SocialChallenge(
    val id: String = "",
    val userId: String = "",
    val tipoSfida: String = "SOCIAL",
    val attiva: Boolean = true,
    val primoAccesso: Boolean = true,

    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,

    val appBloccate: List<String> = emptyList(),
    val bloccoAttivo: Boolean = false,

    val giorniPuliti: Int = 0,
    val tentativiBloccati: Int = 0,
)
