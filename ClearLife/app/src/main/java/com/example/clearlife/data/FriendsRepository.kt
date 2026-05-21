package com.example.clearlife.data

import com.example.clearlife.data.challengers.AppNotification
import com.example.clearlife.data.challengers.Friend
import com.example.clearlife.data.challengers.FriendRequest
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.example.clearlife.data.challengers.LeaderboardUser

class FriendsRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun cercaUtentePerEmail(
        email: String,
        onSuccess: (String?, String?, String?) -> Unit,
        onError: (String) -> Unit
    ) {
        val currentUser = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .whereEqualTo("email", email)
            .get()
            .addOnSuccessListener { snapshot ->
                val document = snapshot.documents.firstOrNull()

                if (document == null) {
                    onSuccess(null, null, null)
                    return@addOnSuccessListener
                }

                if (document.id == currentUser.uid) {
                    onError("Non puoi aggiungere te stesso")
                    return@addOnSuccessListener
                }

                val uid = document.id
                val nome = document.getString("nomeCompleto") ?: "Utente"
                val userEmail = document.getString("email") ?: ""

                onSuccess(uid, nome, userEmail)
            }
            .addOnFailureListener { errore ->
                onError("Errore ricerca utente: ${errore.message}")
            }
    }

    fun inviaRichiestaAmicizia(
        toUid: String,
        toName: String,
        toEmail: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val requestId = "${user.uid}_$toUid"

        val requestRef = db.collection("friendRequests")
            .document(requestId)

        val notificationRef = db.collection("users")
            .document(toUid)
            .collection("notifications")
            .document()

        db.collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { senderDoc ->

                val fromName = senderDoc.getString("nomeCompleto") ?: "Utente"
                val fromEmail = senderDoc.getString("email") ?: user.email.orEmpty()

                val requestData = mapOf(
                    "id" to requestId,
                    "fromUid" to user.uid,
                    "fromName" to fromName,
                    "fromEmail" to fromEmail,
                    "toUid" to toUid,
                    "toName" to toName,
                    "toEmail" to toEmail,
                    "status" to "pending",
                    "createdAt" to Timestamp.now()
                )

                val notificationData = mapOf(
                    "id" to notificationRef.id,
                    "type" to "friend_request",
                    "requestId" to requestId,
                    "title" to "Richiesta di amicizia",
                    "message" to "$fromName vuole aggiungerti agli amici",
                    "read" to false,
                    "createdAt" to Timestamp.now()
                )

                val batch = db.batch()
                batch.set(requestRef, requestData, SetOptions.merge())
                batch.set(notificationRef, notificationData, SetOptions.merge())

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { errore ->
                        onError("Errore invio richiesta: ${errore.message}")
                    }
            }
            .addOnFailureListener { errore ->
                onError("Errore lettura profilo: ${errore.message}")
            }
    }

    fun ascoltaRichiesteRicevute(
        onData: (List<FriendRequest>) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("friendRequests")
            .whereEqualTo("toUid", user.uid)
            .whereEqualTo("status", "pending")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore richieste amicizia: ${errore.message}")
                    return@addSnapshotListener
                }

                val richieste = snapshot?.documents?.map { doc ->
                    FriendRequest(
                        id = doc.id,
                        fromUid = doc.getString("fromUid") ?: "",
                        fromName = doc.getString("fromName") ?: "",
                        fromEmail = doc.getString("fromEmail") ?: "",
                        toUid = doc.getString("toUid") ?: "",
                        toName = doc.getString("toName") ?: "",
                        toEmail = doc.getString("toEmail") ?: "",
                        status = doc.getString("status") ?: "pending",
                        createdAt = doc.getTimestamp("createdAt")
                    )
                } ?: emptyList()

                onData(richieste)
            }
    }

    fun accettaRichiestaAmicizia(
        request: FriendRequest,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val myFriendRef = db.collection("users")
            .document(user.uid)
            .collection("friends")
            .document(request.fromUid)

        val otherFriendRef = db.collection("users")
            .document(request.fromUid)
            .collection("friends")
            .document(user.uid)

        val requestRef = db.collection("friendRequests")
            .document(request.id)

        val batch = db.batch()

        batch.set(
            myFriendRef,
            mapOf(
                "uid" to request.fromUid,
                "name" to request.fromName,
                "email" to request.fromEmail,
                "createdAt" to Timestamp.now()
            ),
            SetOptions.merge()
        )

        batch.set(
            otherFriendRef,
            mapOf(
                "uid" to user.uid,
                "name" to request.toName,
                "email" to request.toEmail,
                "createdAt" to Timestamp.now()
            ),
            SetOptions.merge()
        )

        batch.set(
            requestRef,
            mapOf("status" to "accepted"),
            SetOptions.merge()
        )

        batch.commit()
            .addOnSuccessListener {
                eliminaNotificaRichiesta(
                    userId = user.uid,
                    requestId = request.id
                )

                onSuccess()
            }
            .addOnFailureListener { errore ->
                onError("Errore accettazione richiesta: ${errore.message}")
            }
    }

    fun rifiutaRichiestaAmicizia(
        requestId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("friendRequests")
            .document(requestId)
            .set(
                mapOf("status" to "rejected"),
                SetOptions.merge()
            )
            .addOnSuccessListener {
                eliminaNotificaRichiesta(
                    userId = user.uid,
                    requestId = requestId
                )

                onSuccess()
            }
            .addOnFailureListener { errore ->
                onError("Errore rifiuto richiesta: ${errore.message}")
            }
    }

    fun ascoltaNotifiche(
        onData: (List<AppNotification>) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("notifications")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore notifiche: ${errore.message}")
                    return@addSnapshotListener
                }

                val notifiche = snapshot?.documents?.map { doc ->
                    AppNotification(
                        id = doc.id,
                        type = doc.getString("type") ?: "",
                        requestId = doc.getString("requestId") ?: "",
                        title = doc.getString("title") ?: "",
                        message = doc.getString("message") ?: "",
                        read = doc.getBoolean("read") ?: false,
                        createdAt = doc.getTimestamp("createdAt")
                    )
                } ?: emptyList()

                onData(notifiche)
            }
    }

    fun ascoltaAmici(
        onData: (List<Friend>) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("friends")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura amici: ${errore.message}")
                    return@addSnapshotListener
                }

                val amici = snapshot?.documents?.map { doc ->
                    Friend(
                        uid = doc.getString("uid") ?: doc.id,
                        name = doc.getString("name") ?: "Utente",
                        email = doc.getString("email") ?: "",
                        createdAt = doc.getTimestamp("createdAt")
                    )
                } ?: emptyList()

                onData(amici)
            }
    }

    private fun eliminaNotificaRichiesta(
        userId: String,
        requestId: String
    ) {
        db.collection("users")
            .document(userId)
            .collection("notifications")
            .whereEqualTo("requestId", requestId)
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.documents.forEach { document ->
                    document.reference.delete()
                }
            }
    }


    // GESTIONE DELLE CLASSIFICHE
    fun ascoltaClassificheAmici(
        onData: (Map<String, List<LeaderboardUser>>) -> Unit,
        onError: (String) -> Unit
    ) {

        //CONTROLLO L'UTENTE LOGGATO
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        //Quindi prende tutti i tuoi amici.
        //
        //@addSnapshotListener significa che rimane in ascolto:
        // se aggiungi o togli amici, la classifica si aggiorna automaticamente.
        db.collection("users")
            .document(user.uid)
            .collection("friends")
            .addSnapshotListener { snapshot, errore ->
                if (errore != null) {
                    onError("Errore lettura amici: ${errore.message}")
                    return@addSnapshotListener
                }

                //prende gli ID degli amici
                val friendIds = snapshot?.documents?.map { it.id } ?: emptyList()
                //poi aggiunge anche me alla lista
                val allUserIds = (friendIds + user.uid).distinct()

                //PREPARA LE CLASSIFICHE VUOTE
                val classifiche = mutableMapOf<String, MutableList<LeaderboardUser>>()
                //Qui prepara una mappa vuota dove inserirà gli utenti.
                val sfideValide = listOf("alcol", "fumo", "social", "azzardo")

                /*
                Firebase legge i dati in modo asincrono.
                    Questo significa che non legge tutto in ordine come un normale ciclo.

                    Quindi completati serve per sapere quanti utenti sono stati letti.
                 */
                var completati = 0

                //QUANDO COMPLETATI è UGUALE A TUTTI GLI AMICI DELL'AMICO SALVATI PRIMA NELLA LISTA PRECEDENTE
                fun completa() {
                    completati++

                    //QUANDO QUESTA UGUALIANZA è VERA HA TERMINATO
                    if (completati == allUserIds.size) {
                        val ordinate = classifiche.mapValues { entry ->
                            entry.value.sortedByDescending { it.days }
                        }

                        //A quel punto ordina ogni classifica:
                        //
                        //sortedByDescending { it.days }

                        // cioè dal numero di giorni più alto al più basso.
                        //
                        //Poi manda i dati al ViewModel: CON onData

                        onData(ordinate)
                    }
                }

                //per ogni utente legge il profilo
                if (allUserIds.isEmpty()) {
                    onData(emptyMap())
                    return@addSnapshotListener
                }

                allUserIds.forEach { uid ->
                    db.collection("users")
                        .document(uid)
                        .get()
                        .addOnSuccessListener { userDoc ->

                            //e salva il nome che trova
                            //Così nella classifica vedi “Luca”, “Alessio”, ecc.
                            val nome = userDoc.getString("nomeCompleto") ?: "Utente"

                            //inoltre per ogni utente legge le challenge associate
                            //Quindi per ogni utente guarda quali sfide ha.
                            db.collection("users")
                                .document(uid)
                                .collection("challenges")
                                .get()
                                .addOnSuccessListener { challengeSnapshot ->

                                    challengeSnapshot.documents.forEach { doc ->
                                        val tipoSfida = doc.id.lowercase()

                                        if (tipoSfida in sfideValide) {
                                            val giorni = when (tipoSfida) {
                                                "alcol" -> doc.getLong("giorniSobri")?.toInt() ?: 0
                                                "fumo" -> doc.getLong("giorniPuliti")?.toInt() ?: 0
                                                "social" -> doc.getLong("giorniPuliti")?.toInt() ?: 0
                                                "azzardo" -> doc.getLong("giorniPuliti")?.toInt() ?: 0
                                                else -> 0
                                            }

                                            //INFINE INSERISCE L'UTENTE NELLA CLASSIFICA GIUSTA
                                            classifiche
                                                .getOrPut(tipoSfida) { mutableListOf() }
                                                .add(
                                                    LeaderboardUser(
                                                        uid = uid,
                                                        name = nome,
                                                        days = giorni,
                                                        isMe = uid == user.uid
                                                    )
                                                )
                                        }
                                    }

                                    completa()
                                }
                                .addOnFailureListener { e ->
                                    onError("Errore lettura sfide: ${e.message}")
                                    completa()
                                }
                        }
                        .addOnFailureListener { e ->
                            onError("Errore lettura utente: ${e.message}")
                            completa()
                        }
                }
            }
    }
}