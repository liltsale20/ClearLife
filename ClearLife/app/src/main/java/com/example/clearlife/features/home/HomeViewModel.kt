package com.example.clearlife.features.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.repository.AuthRepository
import com.example.clearlife.data.repository.UserRepository
import com.example.clearlife.data.repository.ChallengeRepository

class HomeViewModel : ViewModel() {

    private val challengeRepository = ChallengeRepository()

    private val _risparmioTotale = MutableLiveData<Double>()
    val risparmioTotale: LiveData<Double> = _risparmioTotale

    private val _sfideAttive = MutableLiveData<Int>()
    val sfideAttive: LiveData<Int> = _sfideAttive

    private val _statoPrimoAccesso = MutableLiveData<Map<String, Boolean>>()
    val statoPrimoAccesso: LiveData<Map<String, Boolean>> = _statoPrimoAccesso

    private val _notificheNonLette = MutableLiveData<Int>()
    val notificheNonLette: LiveData<Int> = _notificheNonLette

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

    private val _txtEmailUtente = MutableLiveData<String>()
    val txtEmailUtente: LiveData<String> = _txtEmailUtente

    private val _goToMain = MutableLiveData<Boolean>()
    val goToMain: LiveData<Boolean> = _goToMain

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun mostraDatiUtente() {
        val user = authRepository.getCurrentUser()

        if (user == null) {
            _goToMain.value = true
            return
        }

        _txtEmailUtente.value =
            user.displayName
                ?: user.email
                        ?: if (user.isAnonymous) "Utente ospite" else "Utente"

        /*
                Se fai login con Google:

                        user.displayName = "Mario Rossi"
                        user.email = "mario@gmail.com"

                        allora mostra:

                        Mario Rossi

                Se displayName è vuoto ma c’è email:

                        user.displayName = null
                        user.email = "mario@gmail.com"

                        allora mostra:

                        mario@gmail.com

                Se è ospite:

                        user.displayName = null
                        user.email = null
                        user.isAnonymous = true

                        allora mostra:

                        Utente ospite
         */

        /*
        Ricarico l'utente perché dopo Google displayName/email possono arrivare con leggero ritardo.
        */
        user.reload()
            .addOnSuccessListener {
                val userAggiornato = authRepository.getCurrentUser()

                _txtEmailUtente.value =
                    userAggiornato?.displayName
                        ?: userAggiornato?.email
                                ?: if (userAggiornato?.isAnonymous == true) "Utente ospite" else "Utente"
            }
    }

    fun creaProfiloSeNonEsiste() {
        val user = authRepository.getCurrentUser()

        if (user == null) {
            _goToMain.value = true
            return
        }

        userRepository.creaProfiloSeNonEsiste(
            user = user,
            onSuccess = {
                // Non mostro Toast inutili.
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun ascoltaRiepilogoHome() {
        challengeRepository.ascoltaRiepilogoHome(
            onData = { numeroSfide, risparmio, statoAccesso ->
                _sfideAttive.value = numeroSfide
                _risparmioTotale.value = risparmio
                _statoPrimoAccesso.value = statoAccesso
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )

        challengeRepository.ascoltaNotificheNonLette { conteggio ->
            _notificheNonLette.value = conteggio
        }
    }
}
