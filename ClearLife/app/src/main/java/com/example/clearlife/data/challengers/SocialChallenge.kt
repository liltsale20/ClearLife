package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class SocialChallenge(
    val id: String = "",
    val userId: String = "",
    val tipoSfida: String = "SOCIAL",
    val attiva: Boolean = true,
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,
    val giorniCompletati: Int = 0,
    val oreRecuperate: Int = 0,
    val tempoLimiteGiornaliero: Int = 60,
    val note: String = ""
)
