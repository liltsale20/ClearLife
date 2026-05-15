package com.example.clearlife

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.ChallengeRepository
import com.example.clearlife.data.challengers.AlcolChallenge

class ChallengeViewModel : ViewModel() {

    private val challengeRepository = ChallengeRepository()

    private val _tipoSfida = MutableLiveData<String>()
    val tipoSfida: LiveData<String> = _tipoSfida

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _alcolChallenge = MutableLiveData<AlcolChallenge?>()
    val alcolChallenge: LiveData<AlcolChallenge?> = _alcolChallenge


    fun impostaSfida(tipo: String) {
        _tipoSfida.value = tipo
    }

    fun creaSfida(tipoSfida: String) {
        challengeRepository.creaSfidaSeNonEsiste(
            tipoSfida = tipoSfida,
            onSuccess = {
                // Sfida creata o già esistente
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun aggiornaDatiAlcol(
        spesaGiornaliera: Double,
        litriGiornalieri: Double
    ) {
        challengeRepository.aggiornaDatiAlcol(
            spesaGiornaliera = spesaGiornaliera,
            litriGiornalieri = litriGiornalieri,
            onSuccess = {},
            onError = { errore -> _errorMessage.value = errore }
        )
    }

    fun azzeraGiorniAlcol() {
        challengeRepository.azzeraGiorniAlcol(
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    // ASCOLTASFIDAALCOL

    /*

            quando Firebase manda i dati della sfida alcol
            ↓
            li salvo dentro _alcolChallenge
            ↓
            Compose li osserva
            ↓
            la schermata si aggiorna
     */

    fun ascoltaSfidaAlcol() {
        challengeRepository.ascoltaSfidaAlcol(
            onData = { sfida ->
                _alcolChallenge.value = sfida
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun aggiornaStatisticheCalcolateAlcol(
        giorniSobri: Int,
        soldiRisparmiati: Double,
        bicchieriEvitati: Int
    ) {
        challengeRepository.aggiornaStatisticheCalcolateAlcol(
            giorniSobri = giorniSobri,
            soldiRisparmiati = soldiRisparmiati,
            bicchieriEvitati = bicchieriEvitati,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun registraRicadutaAlcol(
        soldiAttuali: Double,
        bicchieriAttuali: Int
    ) {
        challengeRepository.registraRicadutaAlcol(
            soldiAttuali = soldiAttuali,
            bicchieriAttuali = bicchieriAttuali,
            onSuccess = {},
            onError = { errore -> _errorMessage.value = errore }
        )
    }
}