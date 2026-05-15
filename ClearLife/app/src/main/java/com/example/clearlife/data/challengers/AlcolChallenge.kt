package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class AlcolChallenge(
    val id: String = "",
    val userId: String = "",
    val tipoSfida: String = "ALCOL",
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,

    val giorniSobri: Int = 0,

    val spesaGiornalieraAlcol: Double = 0.0,
    val litriGiornalieriAlcol: Double = 0.0,

    val soldiRisparmiati: Double = 0.0,
    val bicchieriEvitati: Int = 0,

    val primoAccesso: Boolean = true,

    val soldiRisparmiatiTotali: Double = 0.0,

    val bicchieriEvitatiTotali: Int = 0,

    val ricaduteTotali: Int = 0
)
