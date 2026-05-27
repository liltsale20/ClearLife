package com.example.clearlife.data.repository

import com.example.clearlife.data.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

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

    fun eliminaDatiUtente(
        uid: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("users")
            .document(uid)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { errore ->
                onError(errore.message ?: "Errore eliminazione dati utente")
            }
    }
}