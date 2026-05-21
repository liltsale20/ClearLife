package com.example.clearlife.data.challengers

//è una semplice classe di appoggio da utilizzre nelle statistiche per non andare
// a richiamre continuamente le singole data class per le singole sfide

//Non crea collezioni nuove.
//
//Non crea documenti nuovi.
//
//Serve solo per evitare di gestire 4 data class diverse nella schermata statistiche.

//è una data class locale che vive solo nell'app e serve solo come appoggio per le statistiche

data class ChallengeStats(
    val id: String = "",
    val tipoSfida: String = "",
    val giorni: Int = 0,

    val soldiRisparmiati: Double = 0.0,
    val soldiRisparmiatiTotali: Double = 0.0,
    val ricaduteTotali: Int = 0,

    // SOLO ALCOL
    val bicchieriEvitati: Int = 0,
    val bicchieriEvitatiTotali: Int = 0,

    // SOLO FUMO
    val sigaretteEvitate: Int = 0,
    val sigaretteEvitateTotali: Int = 0,

    //SOLO SOCIAL -  AZZARDO
    val appBloccate: List<String> = emptyList(),
    val bloccoAttivo: Boolean = false,
    val tentativiBloccati: Int = 0,

    //SOLO AZZARDO
    val soldiPersiRicaduteTotali: Double = 0.0
)
