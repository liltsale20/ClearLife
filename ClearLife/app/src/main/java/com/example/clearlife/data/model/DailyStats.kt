package com.example.clearlife.data.model

data class AlcolDailyStat(
    val data: String = "",
    val giorniSobri: Int = 0,
    val soldiRisparmiati: Double = 0.0,
    val bicchieriEvitati: Int = 0,
    val ricaduta: Boolean = false,
    val scudoUsato: Boolean = false,
    val soldiSpesiRicaduta: Double = 0.0,
    val litriBevutiRicaduta: Double = 0.0,
    val bicchieriBevutiRicaduta: Int = 0,
    val saldoSoldiNetto: Double = 0.0,
    val saldoBicchieriNetto: Int = 0
)

data class FumoDailyStat(
    val data: String = "",
    val giorniPuliti: Int = 0,
    val soldiRisparmiati: Double = 0.0,
    val sigaretteEvitate: Int = 0,
    val ricaduta: Boolean = false,
    val scudoUsato: Boolean = false,
    val soldiSpesiRicaduta: Double = 0.0,
    val sigaretteFumateRicaduta: Int = 0,
    val saldoSoldiNetto: Double = 0.0,
    val saldoSigaretteNetto: Int = 0
)

data class AzzardoDailyStat(
    val data: String = "",
    val giorniPuliti: Int = 0,
    val soldiRisparmiati: Double = 0.0,
    val ricaduta: Boolean = false,
    val scudoUsato: Boolean = false,
    val soldiSpesiRicaduta: Double = 0.0,
    val saldoSoldiNetto: Double = 0.0
)

data class SocialDailyStat(
    val data: String = "",
    val giorniPuliti: Int = 0,
    val oreRisparmiate: Double = 0.0,
    val ricaduta: Boolean = false,
    val scudoUsato: Boolean = false,
    val oreSpeseRicaduta: Double = 0.0,
    val saldoOreNetto: Double = 0.0
)
