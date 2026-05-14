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

        val nuovaSfida: Any = when (tipoSfida) {
            "ALCOL" -> AlcolChallenge(
                id = challengeId,
                userId = user.uid,
                dataInizio = Timestamp.now(),
                ultimoAggiornamento = Timestamp.now()
            )

            "FUMO" -> FumoChallenge(
                id = challengeId,
                userId = user.uid,
                dataInizio = Timestamp.now(),
                ultimoAggiornamento = Timestamp.now()
            )

            "SOCIAL" -> SocialChallenge(
                id = challengeId,
                userId = user.uid,
                dataInizio = Timestamp.now(),
                ultimoAggiornamento = Timestamp.now()
            )

            "AZZARDO" -> AzzardoChallenge(
                id = challengeId,
                userId = user.uid,
                dataInizio = Timestamp.now(),
                ultimoAggiornamento = Timestamp.now()
            )

            else -> {
                onError("Tipo sfida non valido")
                return
            }
        }

        ref.set(nuovaSfida, SetOptions.merge())
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { errore ->
                onError("Errore creazione sfida: ${errore.message}")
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
            .update(
                mapOf(
                    "spesaGiornalieraAlcol" to spesaGiornaliera,
                    "litriGiornalieriAlcol" to litriGiornalieri,
                    "ultimoAggiornamento" to Timestamp.now()
                )
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError("Errore aggiornamento dati alcol: ${it.message}") }
    }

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
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura alcol: ${errore.message}")
                    return@addSnapshotListener
                }

                val sfida = snapshot?.toObject(AlcolChallenge::class.java)
                onData(sfida)
            }
    }
}