package com.example.clearlife.data.model

import com.google.firebase.Timestamp

data class SocialChallenge(
    val id: String = "",
    val userId: String = "",
    val dataInizio: Timestamp? = null,
    val ultimoAggiornamento: Timestamp? = null,
    val primoAccesso: Boolean = true,
    val oreGiornaliereSocial: Double = 0.0,
    val giorniPuliti: Int = 0,
    val giorniBuonaCondotta: Int = 0,
    val ricaduteProtette: Int = 0,
    val ultimoGiornoRicaduta: String = "",
    val appBloccate: List<String> = emptyList(),
    val bloccoAttivo: Boolean = false,
    val tentativiBloccati: Int = 0,
    val ricaduteTotali: Int = 0,
    val oreRisparmiate: Double = 0.0,
    val oreRisparmiateTotali: Double = 0.0,
    val orePerseRicaduteTotali: Double = 0.0
)
