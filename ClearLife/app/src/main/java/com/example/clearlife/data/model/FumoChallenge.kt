package com.example.clearlife.data.model

import com.google.firebase.Timestamp

data class FumoChallenge(
    val id: String = "",
    val userId: String = "",
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,
    val spesaGiornalieraFumo: Double = 0.0,
    val sigaretteGiornaliereFumo: Int = 0,
    val primoAccesso: Boolean = true,
    val giorniPuliti: Int = 0,
    val giorniBuonaCondotta: Int = 0,
    val ricaduteProtette: Int = 0,
    val ultimoGiornoRicaduta: String = "",
    val soldiRisparmiati: Double = 0.0,
    val sigaretteEvitate: Int = 0,
    val soldiRisparmiatiTotali: Double = 0.0,
    val sigaretteEvitateTotali: Int = 0,
    val ricaduteTotali: Int = 0
)
