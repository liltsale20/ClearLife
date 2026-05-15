package com.example.clearlife.data

import com.example.clearlife.data.challengers.AlcolChallenge
import com.example.clearlife.data.challengers.AzzardoChallenge
import com.example.clearlife.data.challengers.FumoChallenge
import com.example.clearlife.data.challengers.SocialChallenge
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ChallengeRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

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
                    return@addOnSuccessListener serve per indicare che se
                    è entrati nel blocco allora salta tutta la parte in mezzo
                    e va direttaemente in addOnSuccessListener in fondo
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
                        "attiva" to true,
                        "primoAccesso" to true,
                        "ultimoAggiornamento" to Timestamp.now()
                    )

                    "FUMO" -> mapOf(
                        "id" to challengeId,
                        "userId" to user.uid,
                        "tipoSfida" to "FUMO",
                        "attiva" to true,
                        "ultimoAggiornamento" to Timestamp.now()
                    )

                    "SOCIAL" -> mapOf(
                        "id" to challengeId,
                        "userId" to user.uid,
                        "tipoSfida" to "SOCIAL",
                        "attiva" to true,
                        "ultimoAggiornamento" to Timestamp.now()
                    )

                    "AZZARDO" -> mapOf(
                        "id" to challengeId,
                        "userId" to user.uid,
                        "tipoSfida" to "AZZARDO",
                        "attiva" to true,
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

    fun azzeraGiorniAlcol(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")
            .update(
                mapOf(
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()
                )
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore reset giorni alcol: ${errore.message}")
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
            .update(
                mapOf(
                    "giorniSobri" to giorniSobri,
                    "soldiRisparmiati" to soldiRisparmiati,
                    "bicchieriEvitati" to bicchieriEvitati,
                    "ultimoAggiornamento" to Timestamp.now()
                )
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore aggiornamento statistiche alcol: ${errore.message}")
            }
    }

    fun registraRicadutaAlcol(
        soldiAttuali: Double,
        bicchieriAttuali: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val ref = db.collection("users")
            .document(user.uid)
            .collection("challenges")
            .document("alcol")

        db.runTransaction { transaction ->
            val snapshot = transaction.get(ref)

            val soldiTotali = snapshot.getDouble("soldiRisparmiatiTotali") ?: 0.0
            val bicchieriTotali = snapshot.getLong("bicchieriEvitatiTotali") ?: 0L
            val ricaduteTotali = snapshot.getLong("ricaduteTotali") ?: 0L

            transaction.update(
                ref,
                mapOf(
                    "soldiRisparmiatiTotali" to soldiTotali + soldiAttuali,
                    "bicchieriEvitatiTotali" to bicchieriTotali + bicchieriAttuali,
                    "ricaduteTotali" to ricaduteTotali + 1,
                    "dataInizio" to Timestamp.now(),
                    "ultimoAggiornamento" to Timestamp.now()
                )
            )
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { errore ->
            onError("Errore registrazione ricaduta: ${errore.message}")
        }
    }
}