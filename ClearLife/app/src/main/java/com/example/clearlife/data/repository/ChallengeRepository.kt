package com.example.clearlife.data.repository

import com.example.clearlife.data.model.AlcolDailyStat
import com.example.clearlife.data.model.AlcolChallenge
import com.example.clearlife.data.model.AzzardoChallenge
import com.example.clearlife.data.model.AzzardoDailyStat
import com.example.clearlife.data.model.ChallengeStats
import com.example.clearlife.data.model.FumoChallenge
import com.example.clearlife.data.model.FumoDailyStat
import com.example.clearlife.data.model.SocialChallenge
import com.example.clearlife.data.model.SocialDailyStat
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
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

    private fun getDataPerGiorno(dataInizio: Long, giorni: Int): String {
        val date = java.util.Date(dataInizio + giorni * 24 * 60 * 60 * 1000L)
        val formato = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return formato.format(date)
    }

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
                    "id" to "alcol",
                    "userId" to user.uid,
                    "tipoSfida" to "ALCOL",
                    "spesaGiornalieraAlcol" to spesaGiornaliera,
                    "litriGiornalieriAlcol" to litriGiornalieri,
                    "primoAccesso" to false,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now(),
                    "giorniSobri" to 0,
                    "giorniBuonaCondotta" to 0,
                    "soldiRisparmiati" to 0.0,
                    "bicchieriEvitati" to 0
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento dati alcol: ${errore.message}")
            }
    }

    fun ascoltaSfidaAlcol(
        onData: (AlcolChallenge?) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura alcol: ${errore.message}")
                    return@addSnapshotListener
                }

                val sfida = snapshot?.toObject(AlcolChallenge::class.java)
                checkAndSync("alcol", snapshot)
                onData(sfida)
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

        val bicchieriBevutiRicaduta = (litriBevutiRicaduta / 0.125).toInt()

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
            val soldiPersiTotali = snapshot.getDouble("soldiPersiRicaduteTotali") ?: 0.0
            val bicchieriPersiTotali = snapshot.getLong("bicchieriPersiRicaduteTotali") ?: 0L

            val buonaCondotta = snapshot.getLong("giorniBuonaCondotta")?.toInt() ?: 0

            val nuovoSaldoSoldi = (soldiTotali + soldiAttuali) - (soldiPersiTotali + soldiSpesiRicaduta)
            val nuovoSaldoBicchieri = (bicchieriTotali + bicchieriAttuali) - (bicchieriPersiTotali + bicchieriBevutiRicaduta)

            val ricaduteProtette = snapshot.getLong("ricaduteProtette")?.toInt() ?: 0

            var soldiDaStoricizzare = soldiAttuali
            var bicchieriDaStoricizzare = bicchieriAttuali

            // SCENARIO A: Logica Scudo
            val (nuovaDataInizio, nuoveRicaduteProtette, nuoviGiorniSobri) = if (buonaCondotta >= 3) {
                // SALVATAGGIO (Scudo attivo)
                val dataInizioVecchia = snapshot.getTimestamp("dataInizio") ?: Timestamp.now()
                val nuovaData = Timestamp(dataInizioVecchia.seconds + 24 * 60 * 60, dataInizioVecchia.nanoseconds)
                soldiDaStoricizzare = 0.0
                bicchieriDaStoricizzare = 0
                Triple(nuovaData, ricaduteProtette + 1, giorniAttuali)
            } else {
                // RESET TOTALE
                Triple(Timestamp.now(), ricaduteProtette, 0)
            }

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniSobri" to giorniAttuali,
                    "soldiRisparmiati" to soldiAttuali,
                    "bicchieriEvitati" to bicchieriAttuali,
                    "ricaduta" to true,
                    "scudoUsato" to (buonaCondotta >= 3),
                    "soldiSpesiRicaduta" to soldiSpesiRicaduta,
                    "litriBevutiRicaduta" to litriBevutiRicaduta,
                    "bicchieriBevutiRicaduta" to bicchieriBevutiRicaduta,
                    "saldoSoldiNetto" to nuovoSaldoSoldi,
                    "saldoBicchieriNetto" to nuovoSaldoBicchieri
                ),
                SetOptions.merge()
            )

            transaction.set(
                refAlcol,
                mapOf(
                    "soldiRisparmiatiTotali" to soldiTotali + soldiDaStoricizzare,
                    "bicchieriEvitatiTotali" to bicchieriTotali + bicchieriDaStoricizzare,
                    "soldiPersiRicaduteTotali" to soldiPersiTotali + soldiSpesiRicaduta,
                    "bicchieriPersiRicaduteTotali" to bicchieriPersiTotali + bicchieriBevutiRicaduta,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "ricaduteProtette" to nuoveRicaduteProtette,
                    "ultimoGiornoRicaduta" to oggi,
                    "dataInizio" to nuovaDataInizio,
                    "ultimoAggiornamento" to Timestamp.now(),
                    "giorniSobri" to nuoviGiorniSobri,
                    "giorniBuonaCondotta" to 0,
                    "soldiRisparmiati" to if (buonaCondotta >= 3) (nuoviGiorniSobri * (snapshot.getDouble("spesaGiornalieraAlcol") ?: 0.0)) else 0.0
                ),
                SetOptions.merge()
            )
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { errore ->
            onError("Errore registrazione ricaduta: ${errore.message}")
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
                    "id" to "fumo",
                    "userId" to user.uid,
                    "tipoSfida" to "FUMO",
                    "spesaGiornalieraFumo" to spesaGiornaliera,
                    "sigaretteGiornaliereFumo" to sigaretteGiornaliere,
                    "primoAccesso" to false,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now(),
                    "giorniPuliti" to 0,
                    "giorniBuonaCondotta" to 0,
                    "soldiRisparmiati" to 0.0,
                    "sigaretteEvitate" to 0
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
                checkAndSync("fumo", snapshot)
                onData(sfida)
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
            val soldiPersiTotali = snapshot.getDouble("soldiPersiRicaduteTotali") ?: 0.0
            val sigarettePerseTotali = snapshot.getLong("sigarettePerseRicaduteTotali") ?: 0L

            val buonaCondotta = snapshot.getLong("giorniBuonaCondotta")?.toInt() ?: 0

            val nuovoSaldoSoldi = (soldiTotali + soldiAttuali) - (soldiPersiTotali + soldiSpesiRicaduta)
            val nuovoSaldoSigarette = (sigaretteTotali + sigaretteAttuali) - (sigarettePerseTotali + sigaretteFumateRicaduta)

            val ricaduteProtette = snapshot.getLong("ricaduteProtette")?.toInt() ?: 0

            var soldiDaStoricizzare = soldiAttuali
            var sigaretteDaStoricizzare = sigaretteAttuali

            // SCENARIO A: Logica Scudo
            val (nuovaDataInizio, nuoveRicaduteProtette, nuoviGiorniPuliti) = if (buonaCondotta >= 3) {
                // SALVATAGGIO (Scudo attivo)
                val dataInizioVecchia = snapshot.getTimestamp("dataInizio") ?: Timestamp.now()
                val nuovaData = Timestamp(dataInizioVecchia.seconds + 24 * 60 * 60, dataInizioVecchia.nanoseconds)
                soldiDaStoricizzare = 0.0
                sigaretteDaStoricizzare = 0
                Triple(nuovaData, ricaduteProtette + 1, giorniAttuali)
            } else {
                // RESET TOTALE
                Triple(Timestamp.now(), ricaduteProtette, 0)
            }

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniPuliti" to giorniAttuali,
                    "soldiRisparmiati" to soldiAttuali,
                    "sigaretteEvitate" to sigaretteAttuali,
                    "ricaduta" to true,
                    "scudoUsato" to (buonaCondotta >= 3),
                    "soldiSpesiRicaduta" to soldiSpesiRicaduta,
                    "sigaretteFumateRicaduta" to sigaretteFumateRicaduta,
                    "saldoSoldiNetto" to nuovoSaldoSoldi,
                    "saldoSigaretteNetto" to nuovoSaldoSigarette
                ),
                SetOptions.merge()
            )

            transaction.set(
                refFumo,
                mapOf(
                    "soldiRisparmiatiTotali" to soldiTotali + soldiDaStoricizzare,
                    "sigaretteEvitateTotali" to sigaretteTotali + sigaretteDaStoricizzare,
                    "soldiPersiRicaduteTotali" to soldiPersiTotali + soldiSpesiRicaduta,
                    "sigarettePerseRicaduteTotali" to sigarettePerseTotali + sigaretteFumateRicaduta,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "ricaduteProtette" to nuoveRicaduteProtette,
                    "ultimoGiornoRicaduta" to oggi,
                    "dataInizio" to nuovaDataInizio,
                    "ultimoAggiornamento" to Timestamp.now(),
                    "giorniPuliti" to nuoviGiorniPuliti,
                    "giorniBuonaCondotta" to 0,
                    "soldiRisparmiati" to if (buonaCondotta >= 3) (nuoviGiorniPuliti * (snapshot.getDouble("spesaGiornalieraFumo") ?: 0.0)) else 0.0,
                    "sigaretteEvitate" to if (buonaCondotta >= 3) (nuoviGiorniPuliti * (snapshot.getLong("sigaretteGiornaliereFumo")?.toInt() ?: 0)) else 0
                ),
                SetOptions.merge()
            )
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { errore ->
            onError("Errore registrazione ricaduta fumo: ${errore.message}")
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
                checkAndSync("azzardo", snapshot)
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
                    "id" to "azzardo",
                    "userId" to user.uid,
                    "tipoSfida" to "AZZARDO",
                    "spesaGiornalieraAzzardo" to spesaGiornaliera,
                    "primoAccesso" to false,
                    "ultimoAggiornamento" to Timestamp.now(),
                    "giorniPuliti" to 0,
                    "giorniBuonaCondotta" to 0,
                    "soldiRisparmiati" to 0.0,
                    "appBloccate" to emptyList<String>(),
                    "bloccoAttivo" to false,
                    "tentativiBloccati" to 0
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento dati azzardo: ${errore.message}")
            }
    }

    fun attivaSfidaAzzardo(
        appBloccate: List<String>,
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
                    "dataInizio" to Timestamp.now(),
                    "bloccoAttivo" to true,
                    "appBloccate" to appBloccate,
                    "ultimoAggiornamento" to Timestamp.now(),
                    "giorniPuliti" to 0,
                    "giorniBuonaCondotta" to 0
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore attivazione sfida azzardo: ${errore.message}")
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

            val buonaCondotta = snapshot.getLong("giorniBuonaCondotta")?.toInt() ?: 0

            val nuovoSaldoSoldi = (soldiTotali + soldiAttuali) - (soldiPersiTotali + soldiSpesiRicaduta)

            val ricaduteProtette = snapshot.getLong("ricaduteProtette")?.toInt() ?: 0

            var soldiDaStoricizzare = soldiAttuali

            // SCENARIO A: Logica Scudo
            val (nuovaDataInizio, nuoveRicaduteProtette, nuoviGiorniPuliti) = if (buonaCondotta >= 3) {
                // SALVATAGGIO (Scudo attivo)
                val dataInizioVecchia = snapshot.getTimestamp("dataInizio") ?: Timestamp.now()
                val nuovaData = Timestamp(dataInizioVecchia.seconds + 24 * 60 * 60, dataInizioVecchia.nanoseconds)
                soldiDaStoricizzare = 0.0
                Triple(nuovaData, ricaduteProtette + 1, giorniAttuali)
            } else {
                // RESET TOTALE
                Triple(Timestamp.now(), ricaduteProtette, 0)
            }

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniPuliti" to giorniAttuali,
                    "soldiRisparmiati" to soldiAttuali,
                    "ricaduta" to true,
                    "scudoUsato" to (buonaCondotta >= 3),
                    "soldiSpesiRicaduta" to soldiSpesiRicaduta,
                    "saldoSoldiNetto" to nuovoSaldoSoldi
                ),
                SetOptions.merge()
            )

            transaction.set(
                refAzzardo,
                mapOf(
                    "soldiRisparmiatiTotali" to soldiTotali + soldiDaStoricizzare,
                    "soldiPersiRicaduteTotali" to soldiPersiTotali + soldiSpesiRicaduta,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "ricaduteProtette" to nuoveRicaduteProtette,
                    "ultimoGiornoRicaduta" to oggi,
                    "dataInizio" to nuovaDataInizio,
                    "ultimoAggiornamento" to Timestamp.now(),
                    "giorniPuliti" to nuoviGiorniPuliti,
                    "giorniBuonaCondotta" to 0,
                    "soldiRisparmiati" to if (buonaCondotta >= 3) (nuoviGiorniPuliti * (snapshot.getDouble("spesaGiornalieraAzzardo") ?: 0.0)) else 0.0
                ),
                SetOptions.merge()
            )
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { errore ->
            onError("Errore registrazione ricaduta azzardo: ${errore.message}")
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

    fun disattivaSfidaAzzardoConRicaduta(
        appBloccate: List<String>,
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
            val soldiPersiTotali = snapshot.getDouble("soldiPersiRicaduteTotali") ?: 0.0
            val ricaduteTotali = snapshot.getLong("ricaduteTotali") ?: 0L
            val buonaCondotta = snapshot.getLong("giorniBuonaCondotta")?.toInt() ?: 0
            val ricaduteProtette = snapshot.getLong("ricaduteProtette")?.toInt() ?: 0

            val nuovoSaldoSoldi = (soldiTotali + soldiAttuali) - (soldiPersiTotali + soldiSpesiRicaduta)

            val scudoAttivo = buonaCondotta >= 3
            var soldiDaStoricizzare = soldiAttuali

            val (nuovaDataInizio, nuoveRicaduteProtette, nuoviGiorniPuliti) = if (scudoAttivo) {
                val dataInizioVecchia = snapshot.getTimestamp("dataInizio") ?: Timestamp.now()
                val nuovaData = Timestamp(dataInizioVecchia.seconds + 24 * 60 * 60, dataInizioVecchia.nanoseconds)
                soldiDaStoricizzare = 0.0
                Triple(nuovaData, ricaduteProtette + 1, giorniAttuali)
            } else {
                Triple(Timestamp.now(), ricaduteProtette, 0)
            }

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniPuliti" to giorniAttuali,
                    "soldiRisparmiati" to soldiAttuali,
                    "ricaduta" to true,
                    "scudoUsato" to scudoAttivo,
                    "soldiSpesiRicaduta" to soldiSpesiRicaduta,
                    "saldoSoldiNetto" to nuovoSaldoSoldi
                ),
                SetOptions.merge()
            )

            transaction.set(
                refAzzardo,
                mapOf(
                    "bloccoAttivo" to scudoAttivo,
                    "appBloccate" to appBloccate,
                    "soldiRisparmiatiTotali" to soldiTotali + soldiDaStoricizzare,
                    "soldiPersiRicaduteTotali" to soldiPersiTotali + soldiSpesiRicaduta,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "ricaduteProtette" to nuoveRicaduteProtette,
                    "ultimoGiornoRicaduta" to oggi,
                    "dataInizio" to nuovaDataInizio,
                    "ultimoAggiornamento" to Timestamp.now(),
                    "giorniPuliti" to nuoviGiorniPuliti,
                    "giorniBuonaCondotta" to 0,
                    "soldiRisparmiati" to if (scudoAttivo) {
                        nuoviGiorniPuliti * (snapshot.getDouble("spesaGiornalieraAzzardo") ?: 0.0)
                    } else {
                        0.0
                    }
                ),
                SetOptions.merge()
            )
        }
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore disattivazione azzardo: ${errore.message}")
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
                checkAndSync("social", snapshot)
                onData(sfida)
            }
    }

    fun attivaSfidaSocial(
        appBloccate: List<String>,
        oreGiornaliere: Double,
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
                    "id" to "social",
                    "userId" to user.uid,
                    "tipoSfida" to "SOCIAL",
                    "primoAccesso" to false,
                    "dataInizio" to Timestamp.now(),
                    "appBloccate" to appBloccate,
                    "bloccoAttivo" to true,
                    "giorniPuliti" to 0,
                    "giorniBuonaCondotta" to 0,
                    "tentativiBloccati" to 0,
                    "oreGiornaliereSocial" to oreGiornaliere,
                    "oreRisparmiate" to 0.0,
                    "oreRisparmiateTotali" to 0.0,
                    "orePerseRicaduteTotali" to 0.0,
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore attivazione sfida social: ${errore.message}")
            }
    }

    fun aggiornaAppBloccateSocial(
        appBloccate: List<String>,
        bloccoAttivo: Boolean,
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
                    "bloccoAttivo" to bloccoAttivo,
                    "ultimoAggiornamento" to Timestamp.now()
                ),
                SetOptions.merge()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore salvataggio app social: ${errore.message}")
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
        oreAttuali: Double,
        oreSpeseRicaduta: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val oggi = oggiId()

        val refSocial = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("social")

        val refStoricoOggi = refSocial
            .collection("dailyStats")
            .document(oggi)

        db.runTransaction { transaction ->

            val snapshot = transaction.get(refSocial)
            val oreTotali = snapshot.getDouble("oreRisparmiateTotali") ?: 0.0
            val orePerseTotali = snapshot.getDouble("orePerseRicaduteTotali") ?: 0.0
            val ricaduteTotali = snapshot.getLong("ricaduteTotali") ?: 0L
            val buonaCondotta = snapshot.getLong("giorniBuonaCondotta")?.toInt() ?: 0
            val ricaduteProtette = snapshot.getLong("ricaduteProtette")?.toInt() ?: 0

            val nuovoSaldoOre = (oreTotali + oreAttuali) - (orePerseTotali + oreSpeseRicaduta)

            val scudoAttivo = buonaCondotta >= 3
            var oreDaStoricizzare = oreAttuali

            val (nuovaDataInizio, nuoveRicaduteProtette, nuoviGiorniPuliti) = if (scudoAttivo) {
                val dataInizioVecchia = snapshot.getTimestamp("dataInizio") ?: Timestamp.now()
                val nuovaData = Timestamp(dataInizioVecchia.seconds + 24 * 60 * 60, dataInizioVecchia.nanoseconds)
                oreDaStoricizzare = 0.0
                Triple(nuovaData, ricaduteProtette + 1, giorniAttuali)
            } else {
                Triple(Timestamp.now(), ricaduteProtette, 0)
            }

            transaction.set(
                refStoricoOggi,
                mapOf(
                    "data" to oggi,
                    "giorniPuliti" to giorniAttuali,
                    "oreRisparmiate" to oreAttuali,
                    "ricaduta" to true,
                    "scudoUsato" to scudoAttivo,
                    "oreSpeseRicaduta" to oreSpeseRicaduta,
                    "saldoOreNetto" to nuovoSaldoOre
                ),
                SetOptions.merge()
            )

            transaction.set(
                refSocial,
                mapOf(
                    "bloccoAttivo" to scudoAttivo,
                    "appBloccate" to appBloccate,
                    "giorniPuliti" to nuoviGiorniPuliti,
                    "giorniBuonaCondotta" to 0,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "ricaduteProtette" to nuoveRicaduteProtette,
                    "ultimoGiornoRicaduta" to oggi,
                    "dataInizio" to nuovaDataInizio,
                    "ultimoAggiornamento" to Timestamp.now(),
                    "oreRisparmiateTotali" to oreTotali + oreDaStoricizzare,
                    "orePerseRicaduteTotali" to orePerseTotali + oreSpeseRicaduta,
                    "oreRisparmiate" to if (scudoAttivo) {
                        nuoviGiorniPuliti * (snapshot.getDouble("oreGiornaliereSocial") ?: 0.0)
                    } else {
                        0.0
                    }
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

                val oraAttuale = System.currentTimeMillis()

                val lista = snapshot?.documents?.map { document ->
                    checkAndSync(document.id, document)
                    val dataInizio = document.getTimestamp("dataInizio")?.toDate()?.time
                    val spesaGiornaliera = when (document.id) {
                        "alcol" -> document.getDouble("spesaGiornalieraAlcol") ?: 0.0
                        "fumo" -> document.getDouble("spesaGiornalieraFumo") ?: 0.0
                        "azzardo" -> document.getDouble("spesaGiornalieraAzzardo") ?: 0.0
                        "social" -> document.getDouble("oreGiornaliereSocial") ?: 0.0
                        else -> 0.0
                    }

                    var giorniCalcolati = 0
                    var risparmioCorrente = 0.0
                    var oreRisparmiateCorrenti = 0.0

                    if (dataInizio != null) {
                        val diffMillis = oraAttuale - dataInizio
                        if (diffMillis > 0) {
                            giorniCalcolati = (diffMillis / (24 * 60 * 60 * 1000L)).toInt()
                            if (document.id == "social") {
                                oreRisparmiateCorrenti = giorniCalcolati * spesaGiornaliera
                            } else {
                                risparmioCorrente = giorniCalcolati * spesaGiornaliera
                            }
                        }
                    }

                    val risparmioStorico = document.getDouble("soldiRisparmiatiTotali") ?: 0.0
                    val oreRisparmiateStoriche = document.getDouble("oreRisparmiateTotali") ?: 0.0

                    val bicchieriEvitatiCalc = (giorniCalcolati * ((document.getDouble("litriGiornalieriAlcol") ?: 0.0) / 0.125)).toInt()
                    val sigaretteEvitateCalc = (giorniCalcolati * (document.getLong("sigaretteGiornaliereFumo")?.toInt() ?: 0))

                    ChallengeStats(
                        id = document.id,
                        tipoSfida = document.getString("tipoSfida") ?: "",
                        giorni = giorniCalcolati,
                        soldiRisparmiati = risparmioCorrente,
                        soldiRisparmiatiTotali = risparmioStorico + risparmioCorrente,
                        oreRisparmiate = oreRisparmiateCorrenti,
                        oreRisparmiateTotali = oreRisparmiateStoriche + oreRisparmiateCorrenti,
                        ricaduteTotali = document.getLong("ricaduteTotali")?.toInt() ?: 0,
                        ricaduteProtette = document.getLong("ricaduteProtette")?.toInt() ?: 0,
                        bicchieriEvitati = bicchieriEvitatiCalc,
                        bicchieriEvitatiTotali = (document.getLong("bicchieriEvitatiTotali")?.toInt() ?: 0) +
                                (if(document.id == "alcol") bicchieriEvitatiCalc else 0),
                        sigaretteEvitate = sigaretteEvitateCalc,
                        sigaretteEvitateTotali = (document.getLong("sigaretteEvitateTotali")?.toInt() ?: 0) +
                                (if(document.id == "fumo") sigaretteEvitateCalc else 0),
                        appBloccate = (document.get("appBloccate") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                        bloccoAttivo = document.getBoolean("bloccoAttivo") ?: false,
                        tentativiBloccati = document.getLong("tentativiBloccati")?.toInt() ?: 0,
                        soldiPersiRicaduteTotali = document.getDouble("soldiPersiRicaduteTotali") ?: 0.0,
                        bicchieriPersiRicaduteTotali = document.getLong("bicchieriPersiRicaduteTotali")?.toInt() ?: 0,
                        sigarettePerseRicaduteTotali = document.getLong("sigarettePerseRicaduteTotali")?.toInt() ?: 0,
                        orePerseRicaduteTotali = document.getDouble("orePerseRicaduteTotali") ?: 0.0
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

    fun ascoltaStoricoSocial(
        onData: (List<SocialDailyStat>) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("social")
            .collection("dailyStats")
            .orderBy("data")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura storico social: ${errore.message}")
                    return@addSnapshotListener
                }

                val lista = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(SocialDailyStat::class.java)
                } ?: emptyList()

                onData(lista)
            }
    }

    fun ascoltaRiepilogoHome(
        onData: (Int, Double, Map<String, Boolean>) -> Unit,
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
                var risparmioTotaleComplessivo = 0.0
                val oraAttuale = System.currentTimeMillis()

                val statoAccesso = mutableMapOf<String, Boolean>()

                documenti.forEach { document ->
                    checkAndSync(document.id, document)

                    statoAccesso[document.id] = document.getBoolean("primoAccesso") ?: true

                    val risparmioStorico = document.getDouble("soldiRisparmiatiTotali") ?: 0.0
                    val dataInizio = document.getTimestamp("dataInizio")?.toDate()?.time
                    val spesaGiornaliera = when (document.id) {
                        "alcol" -> document.getDouble("spesaGiornalieraAlcol") ?: 0.0
                        "fumo" -> document.getDouble("spesaGiornalieraFumo") ?: 0.0
                        "azzardo" -> document.getDouble("spesaGiornalieraAzzardo") ?: 0.0
                        "social" -> document.getDouble("oreGiornaliereSocial") ?: 0.0
                        else -> 0.0
                    }

                    if (dataInizio != null && spesaGiornaliera > 0) {
                        val diffMillis = oraAttuale - dataInizio
                        if (diffMillis > 0) {
                            val giorniTrascorsi = diffMillis / (24 * 60 * 60 * 1000.0)
                            val risparmioCorrente = giorniTrascorsi * spesaGiornaliera
                            if (document.id == "social") {
                                // Non aggiungiamo le ore al risparmio monetario complessivo
                            } else {
                                risparmioTotaleComplessivo += (risparmioStorico + risparmioCorrente)
                            }
                        } else {
                            if (document.id != "social") {
                                risparmioTotaleComplessivo += risparmioStorico
                            }
                        }
                    } else {
                        if (document.id != "social") {
                            risparmioTotaleComplessivo += risparmioStorico + (document.getDouble("soldiRisparmiati") ?: 0.0)
                        }
                    }
                }

                onData(numeroSfideAttive, risparmioTotaleComplessivo, statoAccesso)
            }
    }

    private fun checkAndSync(sfidaId: String, snapshot: DocumentSnapshot?) {
        if (snapshot == null || !snapshot.exists()) return

        val dataInizio = snapshot.getTimestamp("dataInizio")?.toDate()?.time ?: return
        val oraAttuale = System.currentTimeMillis()
        val diffMillis = oraAttuale - dataInizio

        val giorniCalcolati = if (diffMillis < 0) 0 else (diffMillis / (24 * 60 * 60 * 1000L)).toInt()

        val giorniSalvati = when (sfidaId) {
            "alcol" -> snapshot.getLong("giorniSobri")?.toInt() ?: 0
            else -> snapshot.getLong("giorniPuliti")?.toInt() ?: 0
        }

        val buonaCondottaSalvata = snapshot.getLong("giorniBuonaCondotta")?.toInt() ?: 0

        if (giorniCalcolati != giorniSalvati) {
            val spesaGiornaliera = when (sfidaId) {
                "alcol" -> snapshot.getDouble("spesaGiornalieraAlcol") ?: 0.0
                "fumo" -> snapshot.getDouble("spesaGiornalieraFumo") ?: 0.0
                "azzardo" -> snapshot.getDouble("spesaGiornalieraAzzardo") ?: 0.0
                "social" -> snapshot.getDouble("oreGiornaliereSocial") ?: 0.0
                else -> 0.0
            }

            val litri = snapshot.getDouble("litriGiornalieriAlcol") ?: 0.0
            val sigarettePerGiorno = snapshot.getLong("sigaretteGiornaliereFumo")?.toInt() ?: 0

            val perditaStoriche = if (sfidaId == "social") {
                snapshot.getDouble("orePerseRicaduteTotali") ?: 0.0
            } else {
                snapshot.getDouble("soldiPersiRicaduteTotali") ?: 0.0
            }

            val risparmioAttualeStorico = if (sfidaId == "social") {
                snapshot.getDouble("oreRisparmiateTotali") ?: 0.0
            } else {
                snapshot.getDouble("soldiRisparmiatiTotali") ?: 0.0
            }

            val quantitaStorica = when(sfidaId) {
                "alcol" -> snapshot.getLong("bicchieriEvitatiTotali")?.toInt() ?: 0
                "fumo" -> snapshot.getLong("sigaretteEvitateTotali")?.toInt() ?: 0
                else -> 0
            }

            val quantitaPersaStorica = when(sfidaId) {
                "alcol" -> snapshot.getLong("bicchieriPersiRicaduteTotali")?.toInt() ?: 0
                "fumo" -> snapshot.getLong("sigarettePerseRicaduteTotali")?.toInt() ?: 0
                else -> 0
            }

            sincronizzaProgressiSulDB(
                sfidaId = sfidaId,
                giorniSalvati = giorniSalvati,
                giorniCalcolati = giorniCalcolati,
                giorniBuonaCondottaSalvati = buonaCondottaSalvata,
                dataInizio = dataInizio,
                spesa = spesaGiornaliera,
                litri = litri,
                sigarettePerGiorno = sigarettePerGiorno,
                risparmioStorico = risparmioAttualeStorico,
                perditeStoriche = perditaStoriche,
                quantitaStorica = quantitaStorica,
                quantitaPersaStorica = quantitaPersaStorica
            )
            if (giorniCalcolati > 0) {
                verificaEAssegnaMedaglie(sfidaId, giorniCalcolati)
            }
        }
    }

    private fun sincronizzaProgressiSulDB(
        sfidaId: String,
        giorniSalvati: Int,
        giorniCalcolati: Int,
        giorniBuonaCondottaSalvati: Int,
        dataInizio: Long,
        spesa: Double,
        litri: Double,
        sigarettePerGiorno: Int,
        risparmioStorico: Double,
        perditeStoriche: Double,
        quantitaStorica: Int,
        quantitaPersaStorica: Int
    ) {
        val user = auth.currentUser ?: return
        val batch = db.batch()
        val campoGiorni = if (sfidaId == "alcol") "giorniSobri" else "giorniPuliti"
        val refSfida = db.collection("users").document(user.uid).collection("challenges").document(sfidaId)

        val startRange = giorniSalvati + 1

        for (i in startRange..giorniCalcolati) {
            val dataStr = getDataPerGiorno(dataInizio, i)
            val risparmioAttuale = i * spesa
            val saldoNetto = risparmioStorico + risparmioAttuale - perditeStoriche

            val dailyMap = mutableMapOf<String, Any>(
                "data" to dataStr,
                campoGiorni to i
            )

            if (sfidaId == "social") {
                dailyMap["oreRisparmiate"] = risparmioAttuale
                dailyMap["saldoOreNetto"] = saldoNetto
            } else {
                dailyMap["soldiRisparmiati"] = risparmioAttuale
                dailyMap["saldoSoldiNetto"] = saldoNetto
            }

            if (sfidaId == "alcol") {
                val bicchieriAttuali = (i * (litri / 0.125)).toInt()
                dailyMap["bicchieriEvitati"] = bicchieriAttuali
                dailyMap["saldoBicchieriNetto"] = quantitaStorica + bicchieriAttuali - quantitaPersaStorica
            } else if (sfidaId == "fumo") {
                val sigaretteAttuali = i * sigarettePerGiorno
                dailyMap["sigaretteEvitate"] = sigaretteAttuali
                dailyMap["saldoSigaretteNetto"] = quantitaStorica + sigaretteAttuali - quantitaPersaStorica
            }

            val refDaily = refSfida.collection("dailyStats").document(dataStr)
            batch.set(refDaily, dailyMap, SetOptions.merge())
        }

        val risparmioFinale = giorniCalcolati * spesa
        val diff = (giorniCalcolati - giorniSalvati).coerceAtLeast(0)
        val nuoviGiorniBuonaCondotta = giorniBuonaCondottaSalvati + diff

        val updateMap = mutableMapOf<String, Any>(
            campoGiorni to giorniCalcolati,
            "giorniBuonaCondotta" to nuoviGiorniBuonaCondotta,
            "ultimoAggiornamento" to Timestamp.now()
        )

        if (sfidaId == "social") {
            updateMap["oreRisparmiate"] = risparmioFinale
        } else {
            updateMap["soldiRisparmiati"] = risparmioFinale
        }

        if (sfidaId == "alcol") {
            updateMap["bicchieriEvitati"] = (giorniCalcolati * (litri / 0.125)).toInt()
        } else if (sfidaId == "fumo") {
            updateMap["sigaretteEvitate"] = (giorniCalcolati * sigarettePerGiorno)
        }

        batch.update(refSfida, updateMap)
        batch.commit()
    }

    private fun verificaEAssegnaMedaglie(sfidaId: String, giorni: Int) {
        val user = auth.currentUser ?: return
        val soglie = listOf(1, 3, 7, 14, 30, 60, 90, 180, 365)

        soglie.forEach { soglia ->
            if (giorni >= soglia) {
                val medalId = "goal_${sfidaId}_$soglia"
                val refMedaglia = db.collection("users")
                    .document(user.uid)
                    .collection("notifications")
                    .document(medalId)

                refMedaglia.get().addOnSuccessListener { doc ->
                    if (!doc.exists()) {
                        refMedaglia.set(
                            mapOf(
                                "id" to medalId,
                                "type" to "goal",
                                "title" to "Traguardo raggiunto!",
                                "message" to "Complimenti! Hai superato $soglia giorni nella sfida $sfidaId!",
                                "timestamp" to Timestamp.now(),
                                "read" to false
                            )
                        )
                    }
                }
            }
        }
    }

    fun ascoltaNotificheNonLette(onCount: (Int) -> Unit) {
        val user = auth.currentUser ?: return
        db.collection("users")
            .document(user.uid)
            .collection("notifications")
            .whereEqualTo("read", false)
            .addSnapshotListener { snapshot, _ ->
                onCount(snapshot?.size() ?: 0)
            }
    }
}