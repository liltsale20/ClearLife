package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class AzzardoChallenge(
    val id: String = "",
    val userId: String = "",
    val tipoSfida: String = "AZZARDO",
    val attiva: Boolean = true,
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,
    val giorniCompletati: Int = 0,
    val soldiNonGiocati: Double = 0.0,
    val impulsiSuperati: Int = 0,
    val note: String = ""
)
