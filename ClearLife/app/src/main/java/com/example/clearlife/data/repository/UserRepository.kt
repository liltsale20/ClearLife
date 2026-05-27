package com.example.clearlife.data.repository

import com.example.clearlife.data.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import android.net.Uri
import com.example.clearlife.data.supabase.SupabaseClientProvider
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.content.Context
import android.os.Handler
import android.os.Looper
import kotlin.collections.mapOf
import io.github.jan.supabase.storage.storage
import android.util.Log

class UserRepository {

    private val db = FirebaseFirestore.getInstance()

    fun creaProfiloSeNonEsiste(
        user: FirebaseUser,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val userRef = db.collection("users").document(user.uid)

        userRef.get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    val profiloUtente = UserProfile(
                        uid = user.uid,
                        nomeCompleto = if (user.isAnonymous) "Utente ospite" else (user.displayName ?: ""),
                        email = if (user.isAnonymous) "" else (user.email ?: ""),
                        fotoProfilo = user.photoUrl?.toString() ?: "",
                        guest = user.isAnonymous
                    )

                    userRef.set(profiloUtente)
                        .addOnSuccessListener { onSuccess() }
                        .addOnFailureListener { errore ->
                            onError(errore.message ?: "Errore creazione profilo")
                        }
                } else {
                    onSuccess()
                }
            }
            .addOnFailureListener { errore ->
                onError(errore.message ?: "Errore controllo profilo")
            }
    }

    fun ascoltaDatiProfiloRealtime(
        uid: String,
        onProfileChanged: (UserProfile?) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {
        return db.collection("users")
            .document(uid)
            .addSnapshotListener { document, errore ->
                if (errore != null) {
                    onError(errore.message ?: "Errore caricamento profilo")
                    return@addSnapshotListener
                }

                if (document != null && document.exists()) {
                    val profile = UserProfile(
                        uid = uid,
                        nomeCompleto = document.getString("nomeCompleto") ?: "",
                        email = document.getString("email") ?: "",
                        fotoProfilo = document.getString("fotoProfilo") ?: "",
                        guest = document.getBoolean("guest") ?: false
                    )

                    onProfileChanged(profile)
                } else {
                    onProfileChanged(null)
                }
            }
    }

    fun aggiornaProfilo(
        uid: String,
        dati: Map<String, Any>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("users")
            .document(uid)
            .update(dati)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError(errore.message ?: "Errore aggiornamento profilo")
            }
    }

    fun caricaFotoProfilo(
        context: Context,
        uid: String,
        imageUri: Uri,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                    ?: throw Exception("Impossibile leggere immagine")
                val bytes = inputStream.readBytes()
                inputStream.close()

                val fileName = "$uid-${System.currentTimeMillis()}.jpg"

                val bucket = SupabaseClientProvider.client.storage.from("profile-images")

                bucket.upload(fileName, bytes) {
                    upsert = true
                }

                val publicUrl = bucket.publicUrl(fileName)

                Handler(Looper.getMainLooper()).post {
                    db.collection("users")
                        .document(uid)
                        .set(
                            mapOf(
                                "fotoProfilo" to publicUrl
                            ),
                            SetOptions.merge()
                        )
                        .addOnSuccessListener {
                            onSuccess()
                        }
                        .addOnFailureListener { errore ->
                            onError("Errore salvataggio URL foto: ${errore.message}")
                        }
                }

            } catch (e: Exception) {

                Handler(Looper.getMainLooper()).post {
                    onError("Errore caricamento Supabase: ${e.message}")
                }
            }
        }
    }

    fun eliminaDatiUtente(
        uid: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val userRef = db.collection("users").document(uid)

        db.collection("users")
            .get()
            .addOnSuccessListener { usersSnapshot ->

                val batch = db.batch()

                usersSnapshot.documents.forEach { userDoc ->
                    val otherUid = userDoc.id

                    batch.delete(
                        db.collection("users")
                            .document(otherUid)
                            .collection("friends")
                            .document(uid)
                    )

                    batch.delete(
                        db.collection("users")
                            .document(otherUid)
                            .collection("friendRequests")
                            .document(uid)
                    )
                }

                userRef.collection("friends").get()
                    .addOnSuccessListener { friendsSnapshot ->

                        userRef.collection("friendRequests").get()
                            .addOnSuccessListener { requestsSnapshot ->

                                userRef.collection("notifications").get()
                                    .addOnSuccessListener { notificationsSnapshot ->

                                        userRef.collection("challenges").get()
                                            .addOnSuccessListener { challengesSnapshot ->

                                                friendsSnapshot.documents.forEach {
                                                    batch.delete(it.reference)
                                                }

                                                requestsSnapshot.documents.forEach {
                                                    batch.delete(it.reference)
                                                }

                                                notificationsSnapshot.documents.forEach {
                                                    batch.delete(it.reference)
                                                }

                                                challengesSnapshot.documents.forEach {
                                                    batch.delete(it.reference)
                                                }

                                                batch.delete(userRef)

                                                batch.commit()
                                                    .addOnSuccessListener {
                                                        onSuccess()
                                                    }
                                                    .addOnFailureListener { errore ->
                                                        onError(
                                                            errore.message
                                                                ?: "Errore eliminazione dati utente"
                                                        )
                                                    }
                                            }
                                            .addOnFailureListener { errore ->
                                                onError(errore.message ?: "Errore lettura challenges")
                                            }
                                    }
                                    .addOnFailureListener { errore ->
                                        onError(errore.message ?: "Errore lettura notifiche")
                                    }
                            }
                            .addOnFailureListener { errore ->
                                onError(errore.message ?: "Errore lettura richieste")
                            }
                    }
                    .addOnFailureListener { errore ->
                        onError(errore.message ?: "Errore lettura amici")
                    }
            }
            .addOnFailureListener { errore ->
                onError(errore.message ?: "Errore lettura utenti")
            }
    }
}