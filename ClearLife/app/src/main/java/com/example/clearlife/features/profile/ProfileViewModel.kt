package com.example.clearlife.features.profile

import android.content.Context
import android.net.Uri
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

class ProfileViewModel (private val authRepository: AuthRepository = AuthRepository(),
        private val userRepository: UserRepository = UserRepository()): ViewModel() {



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

    fun caricaFotoProfilo(context: Context, uri: Uri) {
        val user = authRepository.getCurrentUser() ?: return
    
        _isLoading.value = true
    
        userRepository.caricaFotoProfilo(
            context = context,
            uid = user.uid,
            imageUri = uri,
            onSuccess = {
                _isLoading.value = false
                _toastMessage.value = "Foto aggiornata"
            },
            onError = { errore ->
                _isLoading.value = false
                _toastMessage.value = errore
            }
        )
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
                    "guest" to false
                )

                userRepository.aggiornaProfilo(
                    uid = utenteAggiornato.uid,
                    dati = datiAggiornati,
                    onSuccess = {
                        _isLoading.value = false
                        _toastMessage.value = "Account trasformato correttamente"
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
        val user = authRepository.getCurrentUser() ?: return

        if (!user.isAnonymous) {
            _toastMessage.value = "Questo account non è più ospite"
            return
        }

        _isLoading.value = true
        fermaListenerProfilo()

        user.linkWithCredential(credential)
            .addOnSuccessListener { result ->
                val utenteAggiornato =
                    result.user ?: authRepository.getCurrentUser() ?: return@addOnSuccessListener

                utenteAggiornato.reload()
                    .addOnSuccessListener {
                        val userRicaricato =
                            authRepository.getCurrentUser() ?: utenteAggiornato

                        val datiAggiornati = hashMapOf<String, Any>(
                            "nomeCompleto" to (userRicaricato.displayName ?: "Utente"),
                            "email" to (userRicaricato.email ?: ""),
                            "fotoProfilo" to (userRicaricato.photoUrl?.toString() ?: ""),
                            "guest" to false
                        )

                        userRepository.aggiornaProfilo(
                            uid = userRicaricato.uid,
                            dati = datiAggiornati,
                            onSuccess = {
                                _isLoading.value = false
                                _toastMessage.value = "Account trasformato correttamente"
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

    fun logout(context: Context) {
        val user = authRepository.getCurrentUser() ?: return

        if (user.isAnonymous) {
            _toastMessage.value = "LOGOUT_OSPITE"
        } else {
            eseguiLogout(context)
        }
    }

    fun eseguiLogout(context: Context) {
        _isLoading.value = true
        fermaListenerProfilo()

        authRepository.signOut(context)
            .addOnCompleteListener {
                _isLoading.value = false
                _toastMessage.value = "Logout effettuato"
                _goToMain.value = true
            }
    }

    fun eliminaAccount(context: Context) {
        val user = authRepository.getCurrentUser() ?: return
        val uid = user.uid

        _isLoading.value = true
        fermaListenerProfilo()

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
