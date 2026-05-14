package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class FumoChallenge(
    val id: String = "",
    val userId: String = "",
    val tipoSfida: String = "FUMO",
    val attiva: Boolean = true,
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,
    val giorniCompletati: Int = 0,
    val sigaretteEvitate: Int = 0,
    val soldiRisparmiati: Double = 0.0,
    val note: String = ""
)
