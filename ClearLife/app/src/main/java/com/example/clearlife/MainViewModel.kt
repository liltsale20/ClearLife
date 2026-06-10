package com.example.clearlife

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.repository.AuthRepository

class MainViewModel(private val authRepository: AuthRepository = AuthRepository()) : ViewModel() {

     //SERVE PER ISTANZIARE LA CLASSE AuthRepository

    //UTILIZZO Live Data

    //LiveData serve per far comunicare ViewModel → Activity senza che il ViewModel tocchi direttamente la grafica.
    //
    //La regola è questa:
    //
    //ViewModel cambia un valore
    //↓
    //LiveData avvisa automaticamente l’Activity
    //↓
    //Activity aggiorna la UI

    private val _goToHome = MutableLiveData<Boolean>() //è modificabile solo dentro il ViewModel.
    val goToHome: LiveData<Boolean> = _goToHome     //è leggibile/osservabile dalla Activity, ma la Activity non può modificarla.
    // Quindi è una protezione.

    //Quando scrivi:
    //
    //          private val _goToHome = MutableLiveData<Boolean>()
    //          val goToHome: LiveData<Boolean> = _goToHome
    //
    //il valore iniziale è:
    //null
    //Quindi all’inizio:
    //
    //      _goToHome.value vale null

    private val _buttonsEnabled = MutableLiveData<Boolean>()
    val buttonsEnabled: LiveData<Boolean> = _buttonsEnabled

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun controllaUtenteAutenticato() {
        if (authRepository.isUserLogged()) {
            _goToHome.value = true
        }
    }

    fun loginComeOspite() {
        _buttonsEnabled.value = false

        authRepository.signInAnonymously()
            .addOnSuccessListener {
                _goToHome.value = true
            }

            //ESEMPIO------> QUANDO IL LOGIN COME OSPITE AVVIENE CON SUCCESSO, IL VIEWMODEL CAMBIA IL VALORE DEL MutableLiveData
            //                 a TRUE, A QUESTO PUNTO Tutti quelli che stanno osservando goToHome devono essere avvisati.
            //                  Nella MainActivity hai:
            //
            //                              viewModel.goToHome.observe(this) { shouldGo ->
            //                                  if (shouldGo) {
            //                                      goToHomeActivity()
            //                                   }
            //                              }
            //
            //                  Questa parte significa:
            //
            //                  MainActivity osserva goToHome.
            //                  Quando goToHome cambia valore, esegui questo blocco.
            //
            //                  Quindi appena il ViewModel fa:
            //
            //                          _goToHome.value = true
            //
            //                  automaticamente parte:
            //
            //                          goToHomeActivity()
            //
            //
            //                  Perché non fa tutto il ViewModel QUESTA GESTIONE DELLE VARIE CARATTERISTICHE?
            //
            //                  Perché il ViewModel non dovrebbe conoscere bottoni, TextView, Toast o Activity.
            //                  Quindi per comunicare utilizza i LiveData
            .addOnFailureListener { errore ->
                _buttonsEnabled.value = true
                _errorMessage.value = "Errore accesso ospite: ${errore.message}"
            }
    }

    fun disabilitaBottoni() {
        _buttonsEnabled.value = false
    }

    fun abilitaBottoni() {
        _buttonsEnabled.value = true
    }
}