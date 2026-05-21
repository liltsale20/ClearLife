package com.example.clearlife.data.challengers

data class AzzardoDailyStat(
    val data: String = "",
    val giorniPuliti: Int = 0,
    val soldiRisparmiati: Double = 0.0,
    val ricaduta: Boolean = false,
    val soldiSpesiRicaduta: Double = 0.0,
    val saldoSoldiNetto: Double = 0.0
)
