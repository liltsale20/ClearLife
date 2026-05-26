package com.example.clearlife.data.model

import com.google.firebase.Timestamp

data class SocialChallenge(
    val id: String = "",
    val userId: String = "",
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,
    val primoAccesso: Boolean = true,
    val giorniPuliti: Int = 0,
    val appBloccate: List<String> = emptyList(),
    val bloccoAttivo: Boolean = false,
    val tentativiBloccati: Int = 0,
    val ricaduteTotali: Int = 0
)
