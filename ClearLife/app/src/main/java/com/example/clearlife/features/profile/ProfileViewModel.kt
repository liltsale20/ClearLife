package com.example.clearlife.features.profile

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.model.UserProfile
import com.example.clearlife.data.repository.AuthRepository
import com.example.clearlife.data.repository.UserRepository
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.ListenerRegistration

class ProfileViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

    private var listenerProfilo: ListenerRegistration? = null

    private val _profile = MutableLiveData<UserProfile?>()
    val profile: LiveData<UserProfile?> = _profile

    private val _goToMain = MutableLiveData<Boolean>()
    val goToMain: LiveData<Boolean> = _goToMain

    private val _toastMessage = MutableLiveData<String>()
    val toastMessage: LiveData<String> = _toastMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun ascoltaDatiProfiloRealtime() {
        val user = authRepository.getCurrentUser()

        if (user == null) {
            _goToMain.value = true
            return
        }

        fermaListenerProfilo()

        listenerProfilo = userRepository.ascoltaDatiProfiloRealtime(
            uid = user.uid,
            onProfileChanged = { profilo ->
                _profile.value = profilo
            },
            onError = { errore ->
                _toastMessage.value = errore
            }
        )
    }

    fun fermaListenerProfilo() {
        listenerProfilo?.remove()
        listenerProfilo = null
    }

    fun collegaEmailAllOspite(email: String, password: String) {
        val user = authRepository.getCurrentUser() ?: return

        if (!user.isAnonymous) {
            _toastMessage.value = "Questo account non è più ospite"
            return
        }

        val credential = EmailAuthProvider.getCredential(email, password)

        _isLoading.value = true
        fermaListenerProfilo()

        user.linkWithCredential(credential)
            .addOnSuccessListener { result ->
                val utenteAggiornato =
                    result.user ?: authRepository.getCurrentUser() ?: return@addOnSuccessListener

                val datiAggiornati = hashMapOf<String, Any>(
                    "nomeCompleto" to (utenteAggiornato.displayName ?: "Utente"),
                    "email" to (utenteAggiornato.email ?: email),
                    "fotoProfilo" to (utenteAggiornato.photoUrl?.toString() ?: ""),
                    "isGuest" to false
                )

                userRepository.salvaDati(
                    uid = utenteAggiornato.uid,
                    dati = datiAggiornati,
                    onSuccess = {
                        _isLoading.value = false
                        _toastMessage.value = "Account Email creato correttamente"
                        ascoltaDatiProfiloRealtime()
                    },
                    onError = { errore ->
                        _isLoading.value = false
                        _toastMessage.value = errore
                        ascoltaDatiProfiloRealtime()
                    }
                )
            }
            .addOnFailureListener { errore ->
                _isLoading.value = false

                if (errore is FirebaseAuthUserCollisionException) {
                    _toastMessage.value = "Questa email è già collegata a un altro account"
                } else {
                    _toastMessage.value = "Errore collegamento Email: ${errore.message}"
                }

                ascoltaDatiProfiloRealtime()
            }
    }

    fun collegaGoogleAllOspite(credential: AuthCredential) {
        val user = authRepository.getCurrentUser() ?: return //PRENDE L'UTENTE ATTUALE CHE PERO IN QUESTO MOMENTO è ANCORA OSPITE


        /*

                2. Controlla che sia davvero ospite

                Questo serve perché questa funzione deve funzionare solo per utenti ospiti.

                Se l’utente è già Google/Email, non ha senso trasformarlo.
         */
        if (!user.isAnonymous) {
            _toastMessage.value = "Questo account non è più ospite"
            return
        }

        /*

                Questa parte non crea niente su Firestore.

                    Serve solo a:

                    bloccare i bottoni
                    fermare temporaneamente l’ascolto realtime del profilo

                    Così eviti problemi mentre stai cambiando account da ospite a Google.
         */

        _isLoading.value = true
        fermaListenerProfilo()


        /*

                user.linkWithCredential(credential)

                Questa è la riga più importante lato Authentication.

                Significa:

                    Prendi l’utente attuale, che è ospite,
                    e collegagli la credenziale Google.

                Quindi Firebase Authentication fa:

                Prima:
                        utente anonimo UID_ABC

                Dopo:
                        utente Google UID_ABC

                Quindi lo UID rimane lo stesso.

                Questa riga crea/modifica l’account in Firebase Authentication, non in Firestore.

                Firestore ancora non viene toccato qui.
         */
        user.linkWithCredential(credential)

            /*

                    Dopo linkWithCredential, Firebase ti restituisce l’utente aggiornato.

                        Ora questo utente non è più ospite.

                        Esempio:

                        utenteAggiornato.uid = UID_OSPITE
                        utenteAggiornato.email = email Google
                        utenteAggiornato.displayName = nome Google
                        utenteAggiornato.photoUrl = foto Google
                        utenteAggiornato.isAnonymous = false
             */
            .addOnSuccessListener { result ->
                val utenteAggiornato =
                    result.user ?: authRepository.getCurrentUser() ?: return@addOnSuccessListener

                /*
                Ricarico l'utente dopo Google per avere displayName/email/photoUrl aggiornati.
                */
                utenteAggiornato.reload()

                    /*

                        IL RELOAD

                        Questo serve perché a volte dopo Google i dati non sono subito aggiornati.

                        Con reload() dici a Firebase:

                        ricarica displayName, email e photoUrl dell’utente
                     */
                    .addOnSuccessListener {
                        val userRicaricato =
                            authRepository.getCurrentUser() ?: utenteAggiornato

                        val datiAggiornati = hashMapOf<String, Any>(
                            "nomeCompleto" to (userRicaricato.displayName ?: ""),
                            "email" to (userRicaricato.email ?: ""),
                            "fotoProfilo" to (userRicaricato.photoUrl?.toString() ?: ""),
                            "isGuest" to false
                        )

                        /*
                            Qui viene toccato Firestore

                                Questa è la parte che salva su Firestore:

                            E RICHIAMA LA FUNZIONE SU USER REPOSITORY SALVA DATI
                         */

                        userRepository.salvaDati(
                            uid = userRicaricato.uid,
                            dati = datiAggiornati,
                            onSuccess = {
                                _isLoading.value = false
                                _toastMessage.value = "Account Google collegato correttamente"
                                ascoltaDatiProfiloRealtime()
                            },
                            onError = { errore ->
                                _isLoading.value = false
                                _toastMessage.value = errore
                                ascoltaDatiProfiloRealtime()
                            }
                        )
                    }
                    .addOnFailureListener { errore ->
                        _isLoading.value = false
                        _toastMessage.value = "Errore aggiornamento utente: ${errore.message}"
                        ascoltaDatiProfiloRealtime()
                    }
            }
            .addOnFailureListener { errore ->
                _isLoading.value = false

                if (errore is FirebaseAuthUserCollisionException) {
                    _toastMessage.value = "Questo account Google è già collegato a un altro utente"
                } else {
                    _toastMessage.value = "Errore collegamento Google: ${errore.message}"
                }

                ascoltaDatiProfiloRealtime()
            }
    }

    //DOPO CHE L'UTENTE HA PREMUTO LOGOUT, RICHIAMA IL VIEWMODEL PER LA GESTIONE DEL LOGOUT STESSO
    fun logout(context: Context) {

        /*

                Qui succede questo:

                    1. Recupera l’utente attuale
                    2. Controlla se è ospite
                    3. Se è ospite → non fa subito logout
                    4. Se è account vero → fa logout diretto
         */
        val user = authRepository.getCurrentUser() ?: return

        if (user.isAnonymous) {
            _toastMessage.value = "LOGOUT_OSPITE"

            /*

                    Il ViewModel non apre direttamente un AlertDialog, perché il dialog è UI e deve stare nella Activity.

                            Quindi manda un segnale speciale:

                            LOGOUT_OSPITE

                            La ProfileActivity lo riceve qui:

                                    viewModel.toastMessage.observe(this) { message ->
                                        if (message == "LOGOUT_OSPITE") {
                                            confermaLogoutOspite()
                                        } else {
                                            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                                        }
                                    }

                            CHE SI TROVA DENTRO ONCREATE

                            Se il messaggio è "LOGOUT_OSPITE", invece di mostrare un Toast, apre il dialog:

                            confermaLogoutOspite()
             */
        } else {
            eseguiLogout(context)
        }
    }

    fun eseguiLogout(context: Context) {
        _isLoading.value = true

        /*


                _isLoading.value = true

                Serve per dire alla ProfileActivity:

                Sto facendo logout, blocca i bottoni.

                Infatti nella ProfileActivity hai:

                viewModel.isLoading.observe(this) { loading ->
                    btnLogout.isEnabled = !loading
                    btnEliminaAccount.isEnabled = !loading
                    btnTrasformaAccount.isEnabled = !loading
                    btnImpostazioniAccount.isEnabled = !loading
                }

                Quindi se loading = true:

                btnLogout disabilitato
                btnEliminaAccount disabilitato
                btnTrasformaAccount disabilitato
                btnImpostazioniAccount disabilitato

                Questo evita doppi click mentre Firebase sta facendo logout.
         */

        fermaListenerProfilo()

        /*

            Questa è importantissima.

            Prima del logout viene fermato il listener realtime di Firestore.

            Perché?

            Perché il listener stava ascoltando:

            users/{uid}

            Ma dopo il logout, l’utente non è più autenticato.

            Se il listener resta attivo dopo il logout, Firestore può dire:

            permission denied

            Quindi fai bene a fermarlo prima.
         */


        /*

            Qui il ViewModel non chiama direttamente FirebaseUI.

            Chiama il repository.

            Dentro AuthRepository hai:

                    fun signOut(context: Context): Task<Void> {
                        return AuthUI.getInstance().signOut(context)
                    }

            Questa è la riga che esegue davvero il logout da Firebase/FirebaseUI.
         */

        authRepository.signOut(context)
            .addOnCompleteListener {
                _isLoading.value = false
                _toastMessage.value = "Logout effettuato"
                _goToMain.value = true
            }

        /*

            .addOnCompleteListener {
                _isLoading.value = false
                _toastMessage.value = "Logout effettuato"
                _goToMain.value = true
            }

            Quando Firebase ha finito il logout:

            1. loading torna false
            2. viene mandato il messaggio “Logout effettuato”
            3. viene mandato il segnale per tornare alla MainActivity
         */
    }

    fun eliminaAccount(context: Context) {
        val user = authRepository.getCurrentUser() ?: return
        val uid = user.uid

        _isLoading.value = true
        fermaListenerProfilo()

        /*
        FIRESTORE NON ELIMINA AUTOMATICAMENTE IL DOCUMENTO UTENTE.
        QUINDI PRIMA ELIMINO users/{uid}, POI ELIMINO L'ACCOUNT AUTH.
        */
        userRepository.eliminaDatiUtente(
            uid = uid,
            onSuccess = {
                authRepository.deleteAccount(context)
                    .addOnCompleteListener { task ->
                        _isLoading.value = false

                        if (task.isSuccessful) {
                            _toastMessage.value = "Account eliminato correttamente"
                            _goToMain.value = true
                        } else {
                            _toastMessage.value =
                                "Per eliminare l'account devi effettuare di nuovo l'accesso"

                            authRepository.signOut(context)
                                .addOnCompleteListener {
                                    _goToMain.value = true
                                }
                        }
                    }
            },
            onError = { errore ->
                _isLoading.value = false
                _toastMessage.value = errore
            }
        )
    }

    override fun onCleared() {
        super.onCleared()
        fermaListenerProfilo()
    }
}
