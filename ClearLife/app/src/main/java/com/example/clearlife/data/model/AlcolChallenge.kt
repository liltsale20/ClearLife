package com.example.clearlife.data.model

import com.google.firebase.Timestamp

data class AlcolChallenge(
    val id: String = "",
    val userId: String = "",
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,
    val spesaGiornalieraAlcol: Double = 0.0,
    val litriGiornalieriAlcol: Double = 0.0,
    val primoAccesso: Boolean = true,
    val giorniSobri: Int = 0,
    val giorniBuonaCondotta: Int = 0,
    val ricaduteProtette: Int = 0,
    val ultimoGiornoRicaduta: String = "",
    val soldiRisparmiati: Double = 0.0,
    val bicchieriEvitati: Int = 0,
    val soldiRisparmiatiTotali: Double = 0.0,
    val bicchieriEvitatiTotali: Int = 0,
    val ricaduteTotali: Int = 0
)
