package com.example.clearlife.data.repository

import com.example.clearlife.data.model.AppNotification
import com.example.clearlife.data.model.Friend
import com.example.clearlife.data.model.FriendRequest
import com.example.clearlife.data.model.LeaderboardUser
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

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

        // La richiesta viene salvata all'interno del destinatario per facilitare la lettura
        val requestRef = db.collection("users")
            .document(toUid)
            .collection("friendRequests")
            .document(user.uid)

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
                val fromFoto = senderDoc.getString("fotoProfilo") ?: ""

                val requestData = mapOf(
                    "id" to user.uid, // Usiamo l'ID del mittente come ID documento
                    "fromUid" to user.uid,
                    "fromName" to fromName,
                    "fromEmail" to fromEmail,
                    "fromFotoProfilo" to fromFoto,
                    "toUid" to toUid,
                    "toName" to toName,
                    "toEmail" to toEmail,
                    "status" to "pending",
                    "createdAt" to Timestamp.now()
                )

                val notificationData = mapOf(
                    "id" to notificationRef.id,
                    "type" to "friend_request",
                    "requestId" to user.uid,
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

        db.collection("users")
            .document(user.uid)
            .collection("friendRequests")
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
                        fromFotoProfilo = doc.getString("fromFotoProfilo") ?: "",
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

        val myUserRef = db.collection("users").document(user.uid)
        val otherUserRef = db.collection("users").document(request.fromUid)

        myUserRef.get().addOnSuccessListener { myDoc ->
            otherUserRef.get().addOnSuccessListener { otherDoc ->
                
                val myFriendRef = db.collection("users")
                    .document(user.uid)
                    .collection("friends")
                    .document(request.fromUid)

                val otherFriendRef = db.collection("users")
                    .document(request.fromUid)
                    .collection("friends")
                    .document(user.uid)

                val requestRef = db.collection("users")
                    .document(user.uid)
                    .collection("friendRequests")
                    .document(request.fromUid)

                val batch = db.batch()

                batch.set(
                    myFriendRef,
                    mapOf(
                        "uid" to request.fromUid,
                        "name" to request.fromName,
                        "email" to request.fromEmail,
                        "fotoProfilo" to (otherDoc.getString("fotoProfilo") ?: ""),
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
                        "fotoProfilo" to (myDoc.getString("fotoProfilo") ?: ""),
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
        }
    }

    fun rifiutaRichiestaAmicizia(
        requestId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("friendRequests")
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

    fun segnaNotificheTipoComeLette(tipo: String, onError: (String) -> Unit) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("notifications")
            .whereEqualTo("type", tipo)
            .whereEqualTo("read", false)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) return@addOnSuccessListener

                val batch = db.batch()
                snapshot.documents.forEach { doc ->
                    batch.update(doc.reference, "read", true)
                }
                batch.commit().addOnFailureListener { e ->
                    onError("Errore aggiornamento notifiche $tipo: ${e.message}")
                }
            }
            .addOnFailureListener { e ->
                onError("Errore lettura notifiche $tipo: ${e.message}")
            }
    }

    fun segnaTutteLeNotificheComeLette(onError: (String) -> Unit) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("notifications")
            .whereEqualTo("read", false)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) return@addOnSuccessListener

                val batch = db.batch()
                snapshot.documents.forEach { doc ->
                    batch.update(doc.reference, "read", true)
                }
                batch.commit().addOnFailureListener { e ->
                    onError("Errore aggiornamento notifiche: ${e.message}")
                }
            }
            .addOnFailureListener { e ->
                onError("Errore lettura notifiche: ${e.message}")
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
                        fotoProfilo = doc.getString("fotoProfilo") ?: "",
                        createdAt = doc.getTimestamp("createdAt")
                    )
                } ?: emptyList()

                onData(amici)
            }
    }

    fun rimuoviAmico(
        friendId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        val myFriendRef = db.collection("users")
            .document(user.uid)
            .collection("friends")
            .document(friendId)

        val otherFriendRef = db.collection("users")
            .document(friendId)
            .collection("friends")
            .document(user.uid)

        val myRequestRef = db.collection("users")
            .document(user.uid)
            .collection("friendRequests")
            .document(friendId)

        val otherRequestRef = db.collection("users")
            .document(friendId)
            .collection("friendRequests")
            .document(user.uid)

        val batch = db.batch()

        batch.delete(myFriendRef)
        batch.delete(otherFriendRef)
        batch.delete(myRequestRef)
        batch.delete(otherRequestRef)

        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError("Errore rimozione amico: ${errore.message}")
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
        val user = auth.currentUser ?: return onError("Utente non autenticato")

        db.collection("users")
            .document(user.uid)
            .collection("friends")
            .addSnapshotListener { snapshot, errore ->

                if (errore != null) {
                    onError("Errore lettura amici: ${errore.message}")
                    return@addSnapshotListener
                }

                val friendIds = snapshot?.documents?.map { it.id } ?: emptyList()
                val allUserIds = (friendIds + user.uid).distinct()

                if (allUserIds.isEmpty()) {
                    onData(emptyMap())
                    return@addSnapshotListener
                }

                val classifiche = mutableMapOf<String, MutableList<LeaderboardUser>>()
                val sfideValide = listOf("alcol", "fumo", "social", "azzardo")

                var completati = 0

                fun completa() {
                    completati++

                    if (completati == allUserIds.size) {
                        val ordinate = classifiche.mapValues { entry ->
                            entry.value.sortedByDescending { it.days }
                        }

                        onData(ordinate)
                    }
                }

                allUserIds.forEach { uid ->

                    db.collection("users")
                        .document(uid)
                        .get()
                        .addOnSuccessListener { userDoc ->

                            val nome = userDoc.getString("nomeCompleto") ?: "Utente"
                            val foto = userDoc.getString("fotoProfilo") ?: ""

                            db.collection("users")
                                .document(uid)
                                .collection("challenges")
                                .get()
                                .addOnSuccessListener { challengeSnapshot ->

                                    challengeSnapshot.documents.forEach { doc ->

                                        val tipoSfida = doc.id.lowercase()

                                        if (tipoSfida in sfideValide) {

                                            val dataInizio = doc.getTimestamp("dataInizio")

                                            val giorni = dataInizio?.let {
                                                val diffMillis =
                                                    System.currentTimeMillis() - it.toDate().time

                                                (diffMillis / 86400000).toInt()
                                            } ?: 0

                                            classifiche
                                                .getOrPut(tipoSfida) { mutableListOf() }
                                                .add(
                                                    LeaderboardUser(
                                                        uid = uid,
                                                        name = nome,
                                                        fotoProfilo = foto,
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