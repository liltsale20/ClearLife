package com.example.clearlife.data.repository

import com.example.clearlife.data.model.UserProfile

import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

class UserRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    fun creaProfiloSeNonEsiste(
        user: FirebaseUser,

        //Questo è l’utente Firebase attualmente loggato.
        //
        //Serve perché per creare il documento Firestore devi sapere:
        //
        //user.uid
        //user.displayName
        //user.email
        //user.photoUrl
        //user.isAnonymous

        onSuccess: () -> Unit,

        //Questa è una funzione che viene eseguita se tutto va bene.
        //
        //() significa che non riceve parametri.
        //Unit significa che non restituisce niente.
        //
        //Quindi:
        //
        //onSuccess()
        //
        //vuol dire:
        //
        //Ok, operazione riuscita. Avvisa chi ha chiamato questa funzione.

        onError: (String) -> Unit

        //Questa è una funzione che viene eseguita se qualcosa va male.
        //
        //(String) significa che riceve una stringa, cioè il messaggio di errore.
        //Unit significa che non restituisce niente.
        //
        //Esempio:
        //
        //onError("Errore creazione profilo")
        //
        //Nel ViewModel viene ricevuto così:
        //
        //onError = { errore ->
        //    _errorMessage.value = errore
        //}
        //
        //Poi la Activity osserva _errorMessage e mostra un Toast.

        //Perché servono onSuccess e onError?
        //
        //Perché Firebase lavora in modo asincrono.
        //
        //Quando fai:
        //
        //userRef.get()
        //
        //il risultato non arriva subito. Firebase deve andare online, leggere il documento e poi rispondere.
        //
        //Quindi non puoi fare semplicemente:
        //
        //val risultato = userRef.get()
        //
        //Devi dire:
        //
        //quando finisce bene → fai onSuccess
        //quando fallisce → fai onError

        //In parole semplici
        //user: FirebaseUser
        //
        //è l’utente per cui creare il profilo.
        //
        //onSuccess: () -> Unit
        //
        //è cosa fare se va tutto bene.
        //
        //onError: (String) -> Unit
        //
        //è cosa fare se c’è un errore.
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
                        citta = "",
                        dataNascita = "",
                        genere = "",
                        obiettivo = "",
                        sfidaPrincipale = "",
                        telefono = "",
                        bio = "",
                        profiloCompleto = false,
                        isGuest = user.isAnonymous
                    )

                    userRef.set(profiloUtente)
                        .addOnSuccessListener {
                            onSuccess()
                        }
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
                        citta = document.getString("citta") ?: "",
                        dataNascita = document.getString("dataNascita") ?: "",
                        genere = document.getString("genere") ?: "",
                        obiettivo = document.getString("obiettivo") ?: "",
                        sfidaPrincipale = document.getString("sfidaPrincipale") ?: "",
                        telefono = document.getString("telefono") ?: "",
                        bio = document.getString("bio") ?: "",
                        profiloCompleto = document.getBoolean("profiloCompleto") ?: false,
                        isGuest = document.getBoolean("isGuest") ?: false
                    )

                    onProfileChanged(profile)
                } else {
                    onProfileChanged(null)
                }
            }
    }

    fun caricaDatiEsistenti(
        uid: String,
        onSuccess: (UserProfile?) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val profile = UserProfile(
                        uid = uid,
                        nomeCompleto = document.getString("nomeCompleto") ?: "",
                        email = document.getString("email") ?: "",
                        fotoProfilo = document.getString("fotoProfilo") ?: "",
                        citta = document.getString("citta") ?: "",
                        dataNascita = document.getString("dataNascita") ?: "",
                        genere = document.getString("genere") ?: "",
                        obiettivo = document.getString("obiettivo") ?: "",
                        sfidaPrincipale = document.getString("sfidaPrincipale") ?: "",
                        telefono = document.getString("telefono") ?: "",
                        bio = document.getString("bio") ?: "",
                        profiloCompleto = document.getBoolean("profiloCompleto") ?: false,
                        isGuest = document.getBoolean("isGuest") ?: false
                    )

                    onSuccess(profile)
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { errore ->
                onError(errore.message ?: "Errore caricamento dati")
            }
    }

    fun salvaDati(
        uid: String,
        dati: Map<String, Any>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("users")
            .document(uid)
            .set(dati, SetOptions.merge())
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { errore ->
                onError(errore.message ?: "Errore salvataggio dati")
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
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { errore ->
                onError(errore.message ?: "Errore eliminazione dati utente")
            }
    }
}
