package com.example.clearlife.data.model

data class ChallengeStats(
    val id: String = "",
    val tipoSfida: String = "",
    val giorni: Int = 0,
    val soldiRisparmiati: Double = 0.0,
    val soldiRisparmiatiTotali: Double = 0.0,
    val oreRisparmiate: Double = 0.0,
    val oreRisparmiateTotali: Double = 0.0,
    val ricaduteTotali: Int = 0,
    val bicchieriEvitati: Int = 0,
    val bicchieriEvitatiTotali: Int = 0,
    val sigaretteEvitate: Int = 0,
    val sigaretteEvitateTotali: Int = 0,
    val appBloccate: List<String> = emptyList(),
    val bloccoAttivo: Boolean = false,
    val tentativiBloccati: Int = 0,
    val soldiPersiRicaduteTotali: Double = 0.0,
    val bicchieriPersiRicaduteTotali: Int = 0,
    val sigarettePerseRicaduteTotali: Int = 0,
    val orePerseRicaduteTotali: Double = 0.0,
    val ricaduteProtette: Int = 0
)
