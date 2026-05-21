package com.example.clearlife.data

import com.example.clearlife.data.challengers.AlcolDailyStat
import com.example.clearlife.data.challengers.AlcolChallenge
import com.example.clearlife.data.challengers.AzzardoChallenge
import com.example.clearlife.data.challengers.AzzardoDailyStat
import com.example.clearlife.data.challengers.ChallengeStats
import com.example.clearlife.data.challengers.FumoChallenge
import com.example.clearlife.data.challengers.FumoDailyStat
import com.example.clearlife.data.challengers.SocialChallenge
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ChallengeRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun oggiId(): String {
        val formato = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.getDefault()
        )
        return formato.format(java.util.Date())
    }


    fun creaSfidaSeNonEsiste(
        tipoSfida: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser

        if (user == null) {
            onError("Utente non autenticato")
            return
        }

        val challengeId = tipoSfida.lowercase()

        val ref = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document(challengeId)

        ref.get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    onSuccess()
                    return@addOnSuccessListener
                }

                /*
                    return@addOnSuccessListener serve per uscire SOLO da questo blocco
                    addOnSuccessListener.

                    In questo caso significa:

                    se il documento esiste già:
                        - chiamo onSuccess()
                        - mi fermo qui
                        - NON eseguo il codice sotto
                        - NON ricreo la sfida
                 */

                /*
                        val nuovaSfida: Any = when (tipoSfida)
                        {
                                "ALCOL" -> AlcolChallenge(
                                id = challengeId,
                                userId = user.uid,
                                dataInizio = Timestamp.now(),
                                ultimoAggiornamento = Timestamp.now() )

                                "FUMO" -> FumoChallenge(
                                id = challengeId,
                                userId = user.uid,
                                dataInizio = Timestamp.now(),
                                ultimoAggiornamento = Timestamp.now() )

                                "SOCIAL" -> SocialChallenge(
                                id = challengeId,
                                userId = user.uid,
                                dataInizio = Timestamp.now(),
                                ultimoAggiornamento = Timestamp.now() )

                                "AZZARDO" -> AzzardoChallenge(
                                id = challengeId,
                                userId = user.uid,
                                dataInizio = Timestamp.now(),
                                ultimoAggiornamento = Timestamp.now() )
                         }

                        USARE LE DATA CLASS COME AzzardoChallenge oppure AlcolChallenge
                        è ESTREMAMENTE SBAGLIATO

                        Qui uso mapOf() invece delle data class perché devo aggiornare solo i campi base della sfida.

                        Le data class hanno valori di default, per esempio 0, 0.0 o stringhe vuote.
                        Con SetOptions.merge(), Firestore non cancella i campi mancanti, ma aggiorna
                        tutti i campi presenti nell’oggetto passato.

                        Quindi, se usassi una data class, rischierei di sovrascrivere dati già salvati
                        come spesaGiornalieraAlcol, litriGiornalieriAlcol o dataInizio.

                        Con mapOf() decido esattamente quali campi aggiornare e lascio invariati
                        tutti gli altri dati della sfida.
                 */

                val datiSfida = when (tipoSfida) {
                    "ALCOL" -> mapOf(
                        "id" to challengeId,
                        "userId" to user.uid,
                        "tipoSfida" to "ALCOL",
                        "primoAccesso" to true,
                        "ultimoAggiornamento" to Timestamp.now()
                    )

                    "FUMO" -> mapOf(
                        "id" to challengeId,
                        "userId" to user.uid,
                        "tipoSfida" to "FUMO",
                        "primoAccesso" to true,
                        "ultimoAggiornamento" to Timestamp.now()
                    )

                    "SOCIAL" -> mapOf(
                        "id" to challengeId,
                        "userId" to user.uid,
                        "tipoSfida" to "SOCIAL",
                        "primoAccesso" to true,
                        "dataInizio" to Timestamp.now(),
                        "appBloccate" to emptyList<String>(),
                        "bloccoAttivo" to false,
                        "giorniPuliti" to 0,
                        "tentativiBloccati" to 0,
                        "ultimoAggiornamento" to Timestamp.now()
                    )

                    "AZZARDO" -> mapOf(
                        "id" to challengeId,
                        "userId" to user.uid,
                        "tipoSfida" to "AZZARDO",
                        "primoAccesso" to true,
                        "dataInizio" to Timestamp.now(),
                        "appBloccate" to emptyList<String>(),
                        "bloccoAttivo" to false,
                        "giorniPuliti" to 0,
                        "tentativiBloccati" to 0,
                        "ultimoAggiornamento" to Timestamp.now()
                    )

                    else -> {
                        onError("Tipo sfida non valido")
                        return@addOnSuccessListener
                    }
                }

                ref.set(datiSfida)
                    .addOnSuccessListener {
                        onSuccess()
                    }
                    .addOnFailureListener { errore ->
                        onError("Errore creazione sfida: ${errore.message}")
                    }
            }
            .addOnFailureListener { errore ->
                onError("Errore controllo sfida: ${errore.message}")
            }
    }



    //QUESTA FUNZIONE SERVE PER ANDARE A MEMORIZZARE SUL DATABASE I DATI INSERITI DALL'UTENTE RIGUARDO
    //          1) SPESA GIORNALIERA CHE AVEVA PER ABITUDINE SPENDERE PER BERE
    //          2) LITRI IN GENERALE CHE BEVEVA GIORNALMENTE
    //          3) DATA ULTIMA MODIFICA PER TENERE TRACCIA DELLE MODIFICHE EFFETTUATE DALL'UTENTE STESSO




    // SEZIONE ALCOL -----------------------------------------------------------------------------------------------


    fun aggiornaDatiAlcol(
        spesaGiornaliera: Double,
        litriGiornalieri: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")
            .set(
                mapOf(
                    "spesaGiornalieraAlcol" to spesaGiornaliera,
                    "litriGiornalieriAlcol" to litriGiornalieri,
                    "primoAccesso" to false,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()

                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento dati alcol: ${errore.message}")
            }
    }

    //SOSTANZIALMENTE QUANDO IO ACCEDO LA PRIMA VOLTA ALLA SFIDA, UTILIZZO LA FUNZIONE CREASFIDASENONESISTE E UTILIZZANDO
    //MAP OF VADO A INSERIRE SOLO I DATI CHE IO INDICO
    //POI QUANDO VADO A METTERE I DATI EFFETTIVAMENTE UTILIZZANDO SEMPRE MAPOF VADO AD AGGIUNGERE I DATI CHE INDICO,
    //SE SONO NUOVI LI AGGIUNGE, SE NON SONO NUOVI LI SOVRASCRIVE

    /*

        mapOf = mando solo i campi che scelgo io
        SetOptions.merge() = non cancello gli altri campi già presenti
        SE AL POSTO DI mapOf UTILIZZASSI LA data class RISCHIEREI di mandare anche campi con valori di default
     */

    /*
            QUESTO SARA LEGATO A UN BUTTON CHE L'UTENTE CLICCHERA NEL MOMENTO IN CUI SARA CADUTOIN TENTAZIONE
            E QUINDI CAUSERA

                    1) L'AZZERAMWNTO DEI GIORNI IMPOSTATNDO COME DAAINIZIO ORA
                    2) DATA ULTIMO AGGIORNAMENTO PER TENERE TRACCIA
     */

    fun ascoltaSfidaAlcol(
        onData: (AlcolChallenge?) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")
            .addSnapshotListener { snapshot, errore ->      //QUESTO addSnapShotLostener SUGNIFICA Firebase,
                                                            // avvisami ogni volta che questo documento cambia
                if (errore != null) {
                    onError("Errore lettura alcol: ${errore.message}")
                    return@addSnapshotListener
                }

                val sfida = snapshot?.toObject(AlcolChallenge::class.java)
                onData(sfida)
            }
    }

    fun aggiornaStatisticheCalcolateAlcol(
        giorniSobri: Int,
        soldiRisparmiati: Double,
        bicchieriEvitati: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")
            .set(
                mapOf(
                    "giorniSobri" to giorniSobri,
                    "soldiRisparmiati" to soldiRisparmiati,
                    "bicchieriEvitati" to bicchieriEvitati,
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento statistiche alcol: ${errore.message}")
            }
    }

    fun registraRicadutaAlcol(
        giorniAttuali: Int,
        soldiAttuali: Double,
        bicchieriAttuali: Int,
        soldiSpesiRicaduta: Double,
        litriBevutiRicaduta: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val oggi = oggiId()

        val bicchieriBevutiRicaduta =
            (litriBevutiRicaduta / 0.125).toInt()

        val refAlcol = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")

        val refStoricoOggi = refAlcol
            .collection("dailyStats")
            .document(oggi)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(refAlcol)

            val soldiTotali = snapshot.getDouble("soldiRisparmiatiTotali") ?: 0.0
            val bicchieriTotali = snapshot.getLong("bicchieriEvitatiTotali") ?: 0L
            val ricaduteTotali = snapshot.getLong("ricaduteTotali") ?: 0L

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniSobri" to giorniAttuali,
                    "soldiRisparmiati" to soldiAttuali,
                    "bicchieriEvitati" to bicchieriAttuali,
                    "ricaduta" to true,
                    "soldiSpesiRicaduta" to soldiSpesiRicaduta,
                    "litriBevutiRicaduta" to litriBevutiRicaduta,
                    "bicchieriBevutiRicaduta" to bicchieriBevutiRicaduta
                ),
                SetOptions.merge()
            )

            transaction.set(
                refAlcol,
                mapOf(
                    "soldiRisparmiatiTotali" to soldiTotali + soldiAttuali,
                    "bicchieriEvitatiTotali" to bicchieriTotali + bicchieriAttuali,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { errore ->
            onError("Errore registrazione ricaduta: ${errore.message}")
        }
    }

    fun generaStoricoAlcolDaDataInizio(
        dataInizioMillis: Long,
        spesaGiornaliera: Double,
        litriGiornalieri: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val calendarioInizio = java.util.Calendar.getInstance()
        calendarioInizio.timeInMillis = dataInizioMillis

        val calendarioOggi = java.util.Calendar.getInstance()

        val formato = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.getDefault()
        )

        val batch = db.batch()

        var giorni = 0

        while (!calendarioInizio.after(calendarioOggi)) {

            val dataId = formato.format(calendarioInizio.time)

            val soldi = giorni * spesaGiornaliera
            val bicchieri = (giorni * (litriGiornalieri / 0.125)).toInt()

            val storico = AlcolDailyStat(
                data = dataId,
                giorniSobri = giorni,
                soldiRisparmiati = soldi,
                bicchieriEvitati = bicchieri,
                ricaduta = false
            )

            val ref = db.collection("users")
                .document(user.uid)
                .collection("challenges")
                .document("alcol")
                .collection("dailyStats")
                .document(dataId)

            batch.set(
                ref,
                mapOf(
                    "data" to dataId,
                    "giorniSobri" to giorni,
                    "soldiRisparmiati" to soldi,
                    "bicchieriEvitati" to bicchieri
                ),
                SetOptions.merge()
            )

            calendarioInizio.add(java.util.Calendar.DAY_OF_MONTH, 1)
            giorni++
        }

        batch.commit()
            .addOnSuccessListener {
                ricalcolaSaldoNettoAlcol(
                    spesaGiornaliera = spesaGiornaliera,
                    litriGiornalieri = litriGiornalieri,
                    onSuccess = onSuccess,
                    onError = onError
                )
            }
            .addOnFailureListener { errore ->
                onError("Errore generazione storico alcol: ${errore.message}")
            }
    }

    fun ricalcolaSaldoNettoAlcol(
        spesaGiornaliera: Double,
        litriGiornalieri: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val refDaily = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")
            .collection("dailyStats")

        refDaily.orderBy("data")
            .get()
            .addOnSuccessListener { snapshot ->

                val batch = db.batch()

                var saldoSoldi = 0.0
                var saldoBicchieri = 0

                snapshot.documents.forEach { document ->

                    val ricaduta = document.getBoolean("ricaduta") ?: false
                    val soldiSpesiRicaduta = document.getDouble("soldiSpesiRicaduta") ?: 0.0
                    val bicchieriBevutiRicaduta =
                        document.getLong("bicchieriBevutiRicaduta")?.toInt() ?: 0

                    saldoSoldi += spesaGiornaliera
                    saldoBicchieri += (litriGiornalieri / 0.125).toInt()

                    if (ricaduta) {
                        saldoSoldi -= soldiSpesiRicaduta
                        saldoBicchieri -= bicchieriBevutiRicaduta
                    }

                    batch.set(
                        document.reference,
                        mapOf(
                            "saldoSoldiNetto" to saldoSoldi,
                            "saldoBicchieriNetto" to saldoBicchieri
                        ),
                        SetOptions.merge()
                    )
                }

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { errore ->
                        onError("Errore ricalcolo saldo netto: ${errore.message}")
                    }
            }
            .addOnFailureListener { errore ->
                onError("Errore lettura storico netto: ${errore.message}")
            }
    }



    // SEZIONE FUMO -------------------------------------------------------------------------------------------------

    fun aggiornaDatiFumo(
        spesaGiornaliera: Double,
        sigaretteGiornaliere: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("fumo")
            .set(
                mapOf(
                    "spesaGiornalieraFumo" to spesaGiornaliera,
                    "sigaretteGiornaliereFumo" to sigaretteGiornaliere,
                    "primoAccesso" to false,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento dati fumo: ${errore.message}")
            }
    }

    fun ascoltaSfidaFumo(
        onData: (FumoChallenge?) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("fumo")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura fumo: ${errore.message}")
                    return@addSnapshotListener
                }

                val sfida = snapshot?.toObject(FumoChallenge::class.java)
                onData(sfida)
            }
    }

    fun aggiornaStatisticheCalcolateFumo(
        giorniPuliti: Int,
        soldiRisparmiati: Double,
        sigaretteEvitate: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("fumo")
            .set(
                mapOf(
                    "giorniPuliti" to giorniPuliti,
                    "soldiRisparmiati" to soldiRisparmiati,
                    "sigaretteEvitate" to sigaretteEvitate,
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento statistiche fumo: ${errore.message}")
            }
    }

    fun registraRicadutaFumo(
        giorniAttuali: Int,
        soldiAttuali: Double,
        sigaretteAttuali: Int,
        soldiSpesiRicaduta: Double,
        sigaretteFumateRicaduta: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val oggi = oggiId()

        val refFumo = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("fumo")

        val refStoricoOggi = refFumo
            .collection("dailyStats")
            .document(oggi)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(refFumo)

            val soldiTotali = snapshot.getDouble("soldiRisparmiatiTotali") ?: 0.0
            val sigaretteTotali = snapshot.getLong("sigaretteEvitateTotali") ?: 0L
            val ricaduteTotali = snapshot.getLong("ricaduteTotali") ?: 0L

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniPuliti" to giorniAttuali,
                    "soldiRisparmiati" to soldiAttuali,
                    "sigaretteEvitate" to sigaretteAttuali,
                    "ricaduta" to true,
                    "soldiSpesiRicaduta" to soldiSpesiRicaduta,
                    "sigaretteFumateRicaduta" to sigaretteFumateRicaduta
                ),
                SetOptions.merge()
            )

            transaction.set(
                refFumo,
                mapOf(
                    "soldiRisparmiatiTotali" to soldiTotali + soldiAttuali,
                    "sigaretteEvitateTotali" to sigaretteTotali + sigaretteAttuali,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { errore ->
            onError("Errore registrazione ricaduta fumo: ${errore.message}")
        }
    }

    fun generaStoricoFumoDaDataInizio(
        dataInizioMillis: Long,
        spesaGiornaliera: Double,
        sigaretteGiornaliere: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val calendarioInizio = java.util.Calendar.getInstance()
        calendarioInizio.timeInMillis = dataInizioMillis

        val calendarioOggi = java.util.Calendar.getInstance()

        val formato = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.getDefault()
        )

        val batch = db.batch()

        var giorni = 0

        while (!calendarioInizio.after(calendarioOggi)) {
            val dataId = formato.format(calendarioInizio.time)

            val soldi = giorni * spesaGiornaliera
            val sigarette = giorni * sigaretteGiornaliere

            val ref = db.collection("users")
                .document(user.uid)
                .collection("challenges")
                .document("fumo")
                .collection("dailyStats")
                .document(dataId)

            batch.set(
                ref,
                mapOf(
                    "data" to dataId,
                    "giorniPuliti" to giorni,
                    "soldiRisparmiati" to soldi,
                    "sigaretteEvitate" to sigarette,
                ),
                SetOptions.merge()
            )

            calendarioInizio.add(java.util.Calendar.DAY_OF_MONTH, 1)
            giorni++
        }

        batch.commit()
            .addOnSuccessListener {
                ricalcolaSaldoNettoFumo(
                    spesaGiornaliera = spesaGiornaliera,
                    sigaretteGiornaliere = sigaretteGiornaliere,
                    onSuccess = onSuccess,
                    onError = onError
                )
            }
            .addOnFailureListener { errore ->
                onError("Errore generazione storico fumo: ${errore.message}")
            }
    }

    fun ricalcolaSaldoNettoFumo(
        spesaGiornaliera: Double,
        sigaretteGiornaliere: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val refDaily = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("fumo")
            .collection("dailyStats")

        refDaily.orderBy("data")
            .get()
            .addOnSuccessListener { snapshot ->

                val batch = db.batch()

                var saldoSoldi = 0.0
                var saldoSigarette = 0

                snapshot.documents.forEach { document ->
                    val ricaduta = document.getBoolean("ricaduta") ?: false
                    val soldiSpesiRicaduta = document.getDouble("soldiSpesiRicaduta") ?: 0.0
                    val sigaretteFumateRicaduta =
                        document.getLong("sigaretteFumateRicaduta")?.toInt() ?: 0

                    saldoSoldi += spesaGiornaliera
                    saldoSigarette += sigaretteGiornaliere

                    if (ricaduta) {
                        saldoSoldi -= soldiSpesiRicaduta
                        saldoSigarette -= sigaretteFumateRicaduta
                    }

                    batch.set(
                        document.reference,
                        mapOf(
                            "saldoSoldiNetto" to saldoSoldi,
                            "saldoSigaretteNetto" to saldoSigarette
                        ),
                        SetOptions.merge()
                    )
                }

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { errore ->
                        onError("Errore ricalcolo saldo netto fumo: ${errore.message}")
                    }
            }
            .addOnFailureListener { errore ->
                onError("Errore lettura storico netto fumo: ${errore.message}")
            }
    }


    // SEZIONE GIOCO D'AZZARDO --------------------------------------------------------------------------------------

    fun ascoltaSfidaAzzardo(
        onData: (AzzardoChallenge?) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("azzardo")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura social: ${errore.message}")
                    return@addSnapshotListener
                }

                val sfida = snapshot?.toObject(AzzardoChallenge::class.java)
                onData(sfida)
            }
    }

    fun aggiornaDatiAzzardo(
        spesaGiornaliera: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("azzardo")
            .set(
                mapOf(
                    "spesaGiornalieraAzzardo" to spesaGiornaliera,
                    "primoAccesso" to false,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento dati azzardo: ${errore.message}")
            }
    }

    fun aggiornaStatisticheCalcolateAzzardo(
        giorniPuliti: Int,
        soldiRisparmiati: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("azzardo")
            .set(
                mapOf(
                    "giorniPuliti" to giorniPuliti,
                    "soldiRisparmiati" to soldiRisparmiati,
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento statistiche azzardo: ${errore.message}")
            }
    }

    fun registraRicadutaAzzardo(
        giorniAttuali: Int,
        soldiAttuali: Double,
        soldiSpesiRicaduta: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val oggi = oggiId()

        val refAzzardo = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("azzardo")

        val refStoricoOggi = refAzzardo
            .collection("dailyStats")
            .document(oggi)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(refAzzardo)

            val soldiTotali = snapshot.getDouble("soldiRisparmiatiTotali") ?: 0.0
            val ricaduteTotali = snapshot.getLong("ricaduteTotali") ?: 0L
            val soldiPersiTotali = snapshot.getDouble("soldiPersiRicaduteTotali") ?: 0.0

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniPuliti" to giorniAttuali,
                    "soldiRisparmiati" to soldiAttuali,
                    "ricaduta" to true,
                    "soldiSpesiRicaduta" to soldiSpesiRicaduta
                ),
                SetOptions.merge()
            )

            transaction.set(
                refAzzardo,
                mapOf(
                    "soldiRisparmiatiTotali" to soldiTotali + soldiAttuali,
                    "soldiPersiRicaduteTotali" to soldiPersiTotali + soldiSpesiRicaduta,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { errore ->
            onError("Errore registrazione ricaduta azzardo: ${errore.message}")
        }
    }

    fun generaStoricoAzzardoDaDataInizio(
        dataInizioMillis: Long,
        spesaGiornaliera: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val calendarioInizio = java.util.Calendar.getInstance()
        calendarioInizio.timeInMillis = dataInizioMillis

        val calendarioOggi = java.util.Calendar.getInstance()

        val formato = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.getDefault()
        )

        val batch = db.batch()
        var giorni = 0

        while (!calendarioInizio.after(calendarioOggi)) {
            val dataId = formato.format(calendarioInizio.time)

            val soldi = giorni * spesaGiornaliera

            val ref = db.collection("users")
                .document(user.uid)
                .collection("challenges")
                .document("azzardo")
                .collection("dailyStats")
                .document(dataId)

            batch.set(
                ref,
                mapOf(
                    "data" to dataId,
                    "giorniPuliti" to giorni,
                    "soldiRisparmiati" to soldi
                ),
                SetOptions.merge()
            )

            calendarioInizio.add(java.util.Calendar.DAY_OF_MONTH, 1)
            giorni++
        }

        batch.commit()
            .addOnSuccessListener {
                ricalcolaSaldoNettoAzzardo(
                    spesaGiornaliera = spesaGiornaliera,
                    onSuccess = onSuccess,
                    onError = onError
                )
            }
            .addOnFailureListener { errore ->
                onError("Errore generazione storico azzardo: ${errore.message}")
            }
    }

    fun ricalcolaSaldoNettoAzzardo(
        spesaGiornaliera: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val refDaily = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("azzardo")
            .collection("dailyStats")

        refDaily.orderBy("data")
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = db.batch()
                var saldoSoldi = 0.0

                snapshot.documents.forEach { document ->
                    val ricaduta = document.getBoolean("ricaduta") ?: false
                    val soldiSpesiRicaduta = document.getDouble("soldiSpesiRicaduta") ?: 0.0

                    saldoSoldi += spesaGiornaliera

                    if (ricaduta) {
                        saldoSoldi -= soldiSpesiRicaduta
                    }

                    batch.set(
                        document.reference,
                        mapOf(
                            "saldoSoldiNetto" to saldoSoldi
                        ),
                        SetOptions.merge()
                    )
                }

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { errore ->
                        onError("Errore ricalcolo saldo netto azzardo: ${errore.message}")
                    }
            }
            .addOnFailureListener { errore ->
                onError("Errore lettura storico netto azzardo: ${errore.message}")
            }
    }

    fun aggiornaAppBloccateAzzardo(
        appBloccate: List<String>,
        bloccoAttivo: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("azzardo")
            .set(
                mapOf(
                    "appBloccate" to appBloccate,
                    "bloccoAttivo" to bloccoAttivo,
                    "primoAccesso" to false,
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore salvataggio app social: ${errore.message}")
            }
    }

    fun registraTentativoBloccatoAzzardo(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("azzardo")
            .update(
                mapOf(
                    "tentativiBloccati" to com.google.firebase.firestore.FieldValue.increment(1),
                    "ultimoAggiornamento" to Timestamp.now()
                )
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore registrazione tentativo social: ${errore.message}")
            }
    }

    // SEZIONE SOCIAL MEDIA -----------------------------------------------------------------------------------------

    fun ascoltaSfidaSocial(
        onData: (SocialChallenge?) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("social")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura social: ${errore.message}")
                    return@addSnapshotListener
                }

                val sfida = snapshot?.toObject(SocialChallenge::class.java)
                onData(sfida)
            }
    }

    fun generaStoricoSocialDaDataInizio(
        dataInizioMillis: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val calendarioInizio = java.util.Calendar.getInstance()
        calendarioInizio.timeInMillis = dataInizioMillis

        val calendarioOggi = java.util.Calendar.getInstance()

        val formato = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.getDefault()
        )

        val batch = db.batch()
        var giorni = 0

        while (!calendarioInizio.after(calendarioOggi)) {
            val dataId = formato.format(calendarioInizio.time)

            val ref = db.collection("users")
                .document(user.uid)
                .collection("challenges")
                .document("social")
                .collection("dailyStats")
                .document(dataId)

            batch.set(
                ref,
                mapOf(
                    "data" to dataId,
                    "giorniPuliti" to giorni,
                    "ricaduta" to false
                ),
                SetOptions.merge()
            )

            calendarioInizio.add(java.util.Calendar.DAY_OF_MONTH, 1)
            giorni++
        }

        batch.commit()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { errore ->
                onError("Errore generazione storico social: ${errore.message}")
            }
    }

    fun attivaSfidaSocial(
        appBloccate: List<String>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val ref = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("social")

        ref.get()
            .addOnSuccessListener { document ->

                val dataInizioEsiste = document.getTimestamp("dataInizio") != null

                val dati = mutableMapOf<String, Any>(
                    "appBloccate" to appBloccate,
                    "bloccoAttivo" to true,
                    "primoAccesso" to false,
                    "ultimoAggiornamento" to Timestamp.now()
                )

                if (!dataInizioEsiste) {
                    dati["dataInizio"] = Timestamp.now()
                    dati["giorniPuliti"] = 0
                }

                ref.set(dati, SetOptions.merge())
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { errore ->
                        onError("Errore attivazione social: ${errore.message}")
                    }
            }
            .addOnFailureListener { errore ->
                onError("Errore lettura social: ${errore.message}")
            }
    }

    fun aggiornaAppBloccateSocial(
        appBloccate: List<String>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("social")
            .set(
                mapOf(
                    "appBloccate" to appBloccate,
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore salvataggio app social: ${errore.message}")
            }
    }

    fun aggiornaStatisticheCalcolateSocial(
        giorniPuliti: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("social")
            .set(
                mapOf(
                    "giorniPuliti" to giorniPuliti,
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento statistiche social: ${errore.message}")
            }
    }

    fun registraTentativoBloccatoSocial(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("social")
            .update(
                mapOf(
                    "tentativiBloccati" to com.google.firebase.firestore.FieldValue.increment(1),
                    "ultimoAggiornamento" to Timestamp.now()
                )
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore registrazione tentativo social: ${errore.message}")
            }
    }

    fun disattivaSfidaSocialConRicaduta(
        appBloccate: List<String>,
        giorniAttuali: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val oggi = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.getDefault()
        ).format(java.util.Date())

        val refSocial = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("social")

        val refStoricoOggi = refSocial
            .collection("dailyStats")
            .document(oggi)

        db.runTransaction { transaction ->

            val snapshot = transaction.get(refSocial)
            val ricaduteTotali = snapshot.getLong("ricaduteTotali") ?: 0L

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniPuliti" to giorniAttuali,
                    "ricaduta" to true,
                    "createdAt" to Timestamp.now()
                ),
                SetOptions.merge()
            )

            transaction.set(
                refSocial,
                mapOf(
                    "bloccoAttivo" to false,
                    "appBloccate" to appBloccate,
                    "giorniPuliti" to 0,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
        }
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore disattivazione social: ${errore.message}")
            }
    }


//--------------------------------------------------------------------------------------------------------------------------

    //QUESTA PARTE COMUNIVA CON STATISTICSVIEWMODEL

    //per le statistiche vado a raccogliere tutte le statistche di tutte le sfide


    fun ascoltaStatisticheSfide(
        onData: (List<ChallengeStats>) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura statistiche: ${errore.message}")
                    return@addSnapshotListener
                }

                val lista = snapshot?.documents?.map { document ->
                    ChallengeStats(
                        id = document.id,
                        tipoSfida = document.getString("tipoSfida") ?: "",

                        giorni = document.getLong("giorniSobri")?.toInt()
                            ?: document.getLong("giorniPuliti")?.toInt()
                            ?: 0,

                        soldiRisparmiati =
                            document.getDouble("soldiRisparmiati") ?: 0.0,

                        soldiRisparmiatiTotali =
                            document.getDouble("soldiRisparmiatiTotali") ?: 0.0,

                        ricaduteTotali =
                            document.getLong("ricaduteTotali")?.toInt() ?: 0,

                        bicchieriEvitati =
                            document.getLong("bicchieriEvitati")?.toInt() ?: 0,

                        bicchieriEvitatiTotali =
                            document.getLong("bicchieriEvitatiTotali")?.toInt() ?: 0,

                        sigaretteEvitate =
                            document.getLong("sigaretteEvitate")?.toInt() ?: 0,

                        sigaretteEvitateTotali =
                            document.getLong("sigaretteEvitateTotali")?.toInt() ?: 0,

                        appBloccate = document.get("appBloccate") as? List<String> ?: emptyList(),

                        bloccoAttivo = document.getBoolean("bloccoAttivo") ?: false,

                        tentativiBloccati = document.getLong("tentativiBloccati")?.toInt() ?: 0,

                        soldiPersiRicaduteTotali =
                            document.getDouble("soldiPersiRicaduteTotali") ?: 0.0,


                    )
                } ?: emptyList()

                onData(lista)
            }
    }

    fun ascoltaStoricoAlcol(
        onData: (List<AlcolDailyStat>) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")
            .collection("dailyStats")
            .orderBy("data")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura storico alcol: ${errore.message}")
                    return@addSnapshotListener
                }

                val lista = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(AlcolDailyStat::class.java)
                } ?: emptyList()

                onData(lista)
            }
    }

    fun ascoltaStoricoFumo(
        onData: (List<FumoDailyStat>) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("fumo")
            .collection("dailyStats")
            .orderBy("data")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura storico fumo: ${errore.message}")
                    return@addSnapshotListener
                }

                val lista = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(FumoDailyStat::class.java)
                } ?: emptyList()

                onData(lista)
            }
    }

    fun ascoltaStoricoAzzardo(
        onData: (List<AzzardoDailyStat>) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("azzardo")
            .collection("dailyStats")
            .orderBy("data")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura storico azzardo: ${errore.message}")
                    return@addSnapshotListener
                }

                val lista = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(AzzardoDailyStat::class.java)
                } ?: emptyList()

                onData(lista)
            }
    }




    //PARTE PER VISUALIZZARE INFORMAZIONI DALLA HOME

    //OVVERO PER VISUALIZZARE SOLDI TOTALI SPESI CON LE SFIDE E NUMERO DI SFIDE ATTIVE



    fun ascoltaRiepilogoHome(
        onData: (Int, Double) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura riepilogo home: ${errore.message}")
                    return@addSnapshotListener
                }

                val documenti = snapshot?.documents ?: emptyList()

                val numeroSfideAttive = documenti.size

                val risparmioTotale = documenti.sumOf { document ->
                    when (document.id) {
                        "alcol", "fumo" , "azzardo"->
                            document.getDouble("soldiRisparmiatiTotali")
                                ?: document.getDouble("soldiRisparmiati")
                                ?: 0.0

                        else -> 0.0
                    }
                }

                onData(numeroSfideAttive, risparmioTotale)
            }
    }


}