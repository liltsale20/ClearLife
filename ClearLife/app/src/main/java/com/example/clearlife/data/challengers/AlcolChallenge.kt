package com.example.clearlife.data.challengers

import com.google.firebase.Timestamp

data class AlcolChallenge(
    val id: String = "",
    val userId: String = "",
    val tipoSfida: String = "ALCOL",
    val attiva: Boolean = true,
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,

    val giorniSobri: Int = 0,

    val spesaGiornalieraAlcol: Double = 0.0,
    val litriGiornalieriAlcol: Double = 0.0,

    val soldiRisparmiati: Double = 0.0,
    val bicchieriEvitati: Int = 0,

    val note: String = ""
)
