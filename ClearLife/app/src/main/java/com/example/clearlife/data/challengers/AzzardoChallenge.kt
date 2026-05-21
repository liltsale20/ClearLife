package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class AzzardoChallenge(
    val id: String = "",
    val userId: String = "",
    val tipoSfida: String = "AZZARDO",
    val attiva: Boolean = true,
    val primoAccesso: Boolean = true,

    val spesaGiornalieraAzzardo: Double = 0.0,
    val soldiRisparmiati: Double = 0.0,
    val soldiRisparmiatiTotali: Double = 0.0,

    val ricaduteTotali: Int = 0,
    val soldiSpesiRicaduta: Double = 0.0,
    val soldiPersiRicaduteTotali: Double = 0.0,


    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,

    val appBloccate: List<String> = emptyList(),
    val bloccoAttivo: Boolean = false,

    val giorniPuliti: Int = 0,
    val tentativiBloccati: Int = 0,
)
