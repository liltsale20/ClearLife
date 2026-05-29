package com.example.clearlife.data.model

import com.google.firebase.Timestamp

data class AzzardoChallenge(
    val id: String = "",
    val userId: String = "",
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,
    val spesaGiornalieraAzzardo: Double = 0.0,
    val primoAccesso: Boolean = true,
    val giorniPuliti: Int = 0,
    val giorniBuonaCondotta: Int = 0,
    val ricaduteProtette: Int = 0,
    val ultimoGiornoRicaduta: String = "",
    val soldiRisparmiati: Double = 0.0,
    val soldiRisparmiatiTotali: Double = 0.0,
    val soldiPersiRicaduteTotali: Double = 0.0,
    val ricaduteTotali: Int = 0,
    val appBloccate: List<String> = emptyList(),
    val bloccoAttivo: Boolean = false,
    val tentativiBloccati: Int = 0
)
