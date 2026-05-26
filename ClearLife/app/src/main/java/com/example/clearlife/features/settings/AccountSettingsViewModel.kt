package com.example.clearlife.features.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.repository.AuthRepository
import com.example.clearlife.data.repository.UserRepository
import com.example.clearlife.data.model.UserProfile

class AccountSettingsViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

    private val _profile = MutableLiveData<UserProfile?>()
    val profile: LiveData<UserProfile?> = _profile

    private val _goBack = MutableLiveData<Boolean>()
    val goBack: LiveData<Boolean> = _goBack

    private val _toastMessage = MutableLiveData<String>()
    val toastMessage: LiveData<String> = _toastMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun caricaDatiEsistenti() {
        val user = authRepository.getCurrentUser()

        if (user == null) {
            _goBack.value = true
            return
        }

        userRepository.caricaDatiEsistenti(
            uid = user.uid,
            onSuccess = { profilo ->
                _profile.value = profilo
            },
            onError = { errore ->
                _toastMessage.value = errore
            }
        )
    }

    fun salvaDati(
        citta: String,
        dataNascita: String,
        genere: String,
        obiettivo: String,
        sfidaPrincipale: String,
        telefono: String,
        bio: String
    ) {
        val user = authRepository.getCurrentUser()

        if (user == null) {
            _goBack.value = true
            return
        }

        _isLoading.value = true

        /*
        SALVO SOLO I CAMPI MODIFICABILI IN QUESTA SCHERMATA.
        NON TOCCO nomeCompleto, email e fotoProfilo.
        */
        val datiAggiornati = hashMapOf(
            "citta" to citta.trim(),
            "dataNascita" to dataNascita.trim(),
            "genere" to genere.trim(),
            "obiettivo" to obiettivo.trim(),
            "sfidaPrincipale" to sfidaPrincipale.trim(),
            "telefono" to telefono.trim(),
            "bio" to bio.trim(),
            "profiloCompleto" to true
        )

        userRepository.salvaDati(
            uid = user.uid,
            dati = datiAggiornati,
            onSuccess = {
                _isLoading.value = false
                _toastMessage.value = "Dati salvati correttamente"
                _goBack.value = true
            },
            onError = { errore ->
                _isLoading.value = false
                _toastMessage.value = errore
            }
        )
    }
}
