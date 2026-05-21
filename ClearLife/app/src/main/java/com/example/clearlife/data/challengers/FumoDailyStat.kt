package com.example.clearlife.data.challengers

data class FumoDailyStat(
    val data: String = "",
    val giorniPuliti: Int = 0,
    val soldiRisparmiati: Double = 0.0,
    val sigaretteEvitate: Int = 0,
    val ricaduta: Boolean = false,

    val soldiSpesiRicaduta: Double = 0.0,
    val sigaretteFumateRicaduta: Int = 0,

    val saldoSoldiNetto: Double = 0.0,
    val saldoSigaretteNetto: Int = 0
)
