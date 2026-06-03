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
import com.google.firebase.firestore.CollectionReference
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await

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
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userRef = db.collection("users").document(uid)

                /*
                 * Firestore NON elimina automaticamente le sottocollezioni.
                 *
                 * Se elimini:
                 * users/{uid}/challenges/alcol
                 *
                 * NON viene eliminato:
                 * users/{uid}/challenges/alcol/dailyStats/...
                 *
                 * Quindi dailyStats va eliminata manualmente prima
                 * di eliminare il documento della challenge.
                 *
                 * Inoltre Firestore ha un limite di 500 operazioni per batch.
                 * Per questo eliminiamo a blocchi da 400.
                 * Così può eliminare anche tantissimi documenti,
                 * senza superare il limite.
                 */

                val usersSnapshot = db.collection("users").get().await()

                for (userDoc in usersSnapshot.documents) {
                    val otherUid = userDoc.id

                    val batch = db.batch()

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

                    batch.commit().await()
                }

                eliminaCollection(userRef.collection("friends"))
                eliminaCollection(userRef.collection("friendRequests"))
                eliminaCollection(userRef.collection("notifications"))

                val challengesSnapshot = userRef.collection("challenges").get().await()

                for (challengeDoc in challengesSnapshot.documents) {
                    eliminaCollection(
                        challengeDoc.reference.collection("dailyStats")
                    )

                    challengeDoc.reference.delete().await()
                }

                userRef.delete().await()

                withContext(Dispatchers.Main) {
                    onSuccess()
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Errore eliminazione dati utente")
                }
            }
        }
    }

    private suspend fun eliminaCollection(
        collectionRef: CollectionReference
    ) {
        while (true) {
            val snapshot = collectionRef.limit(400).get().await()

            if (snapshot.isEmpty) {
                break
            }

            val batch = db.batch()

            for (doc in snapshot.documents) {
                batch.delete(doc.reference)
            }

            batch.commit().await()
        }
    }
}