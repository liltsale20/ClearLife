package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class FumoChallenge(
    val id: String = "",
    val userId: String = "",
    val tipoSfida: String = "FUMO",

    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,

    val primoAccesso: Boolean = true,

    val giorniPuliti: Int = 0,

    val spesaGiornalieraFumo: Double = 0.0,
    val sigaretteGiornaliereFumo: Int = 0,

    val soldiRisparmiati: Double = 0.0,
    val sigaretteEvitate: Int = 0,

    val soldiRisparmiatiTotali: Double = 0.0,
    val sigaretteEvitateTotali: Int = 0,

    val ricaduteTotali: Int = 0
)
