package com.example.clearlife.data.challengers
data class AlcolDailyStat(
    val data: String = "",
    val giorniSobri: Int = 0,
    val soldiRisparmiati: Double = 0.0,
    val bicchieriEvitati: Int = 0,
    val ricaduta: Boolean = false,

    val soldiSpesiRicaduta: Double = 0.0,
    val litriBevutiRicaduta: Double = 0.0,
    val bicchieriBevutiRicaduta: Int = 0,

    val saldoSoldiNetto: Double = 0.0,
    val saldoBicchieriNetto: Int = 0
)
