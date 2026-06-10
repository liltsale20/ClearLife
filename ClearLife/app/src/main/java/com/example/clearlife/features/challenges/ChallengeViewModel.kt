package com.example.clearlife.features.challenges

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.repository.ChallengeRepository
import com.example.clearlife.data.model.AlcolChallenge
import com.example.clearlife.data.model.AzzardoChallenge
import com.example.clearlife.data.model.FumoChallenge
import com.example.clearlife.data.model.SocialChallenge

class ChallengeViewModel(private val challengeRepository: ChallengeRepository = ChallengeRepository()) : ViewModel() {

    private val _tipoSfida = MutableLiveData<String>()
    val tipoSfida: LiveData<String> = _tipoSfida

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _alcolChallenge = MutableLiveData<AlcolChallenge?>()
    val alcolChallenge: LiveData<AlcolChallenge?> = _alcolChallenge

    private val _fumoChallenge = MutableLiveData<FumoChallenge?>()
    val fumoChallenge: LiveData<FumoChallenge?> = _fumoChallenge

    private val _socialChallenge = MutableLiveData<SocialChallenge?>()
    val socialChallenge: LiveData<SocialChallenge?> = _socialChallenge

    private val _azzardoChallenge = MutableLiveData<AzzardoChallenge?>()
    val azzardoChallenge: LiveData<AzzardoChallenge?> = _azzardoChallenge


    fun impostaSfida(tipo: String) {
        _tipoSfida.value = tipo
    }

    //NON PIU UTILIZZATA
    /*
    fun creaSfida(tipoSfida: String) {
        _errorMessage.value = "Sto provando a creare/controllare: $tipoSfida"

        challengeRepository.creaSfidaSeNonEsiste(
            tipoSfida = tipoSfida,
            onSuccess = {
                _errorMessage.value = "Sfida $tipoSfida creata o già esistente"
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }
    */


    //SEZIONE ALCOL-----------------------------------------------------------------------------------------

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

    fun registraRicadutaAlcol(
        giorniAttuali: Int,
        soldiAttuali: Double,
        bicchieriAttuali: Int,
        soldiSpesiRicaduta: Double,
        litriBevutiRicaduta: Double
    ) {
        challengeRepository.registraRicadutaAlcol(
            giorniAttuali = giorniAttuali,
            soldiAttuali = soldiAttuali,
            bicchieriAttuali = bicchieriAttuali,
            soldiSpesiRicaduta = soldiSpesiRicaduta,
            litriBevutiRicaduta = litriBevutiRicaduta,
            onSuccess = {},
            onError = { errore -> _errorMessage.value = errore }
        )
    }

    //SEZIONE FUMO -------------------------------------------------------------------------------------------------

    fun ascoltaSfidaFumo() {
        challengeRepository.ascoltaSfidaFumo(
            onData = { sfida ->
                _fumoChallenge.value = sfida
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun aggiornaDatiFumo(
        spesaGiornaliera: Double,
        sigaretteGiornaliere: Int
    ) {
        challengeRepository.aggiornaDatiFumo(
            spesaGiornaliera = spesaGiornaliera,
            sigaretteGiornaliere = sigaretteGiornaliere,
            onSuccess = {},
            onError = { errore -> _errorMessage.value = errore }
        )
    }

    fun registraRicadutaFumo(
        giorniAttuali: Int,
        soldiAttuali: Double,
        sigaretteAttuali: Int,
        soldiSpesiRicaduta: Double,
        sigaretteFumateRicaduta: Int
    ) {
        challengeRepository.registraRicadutaFumo(
            giorniAttuali = giorniAttuali,
            soldiAttuali = soldiAttuali,
            sigaretteAttuali = sigaretteAttuali,
            soldiSpesiRicaduta = soldiSpesiRicaduta,
            sigaretteFumateRicaduta = sigaretteFumateRicaduta,
            onSuccess = {},
            onError = { errore -> _errorMessage.value = errore }
        )
    }

    //SEZIONE GIOCO D'AZZARDO --------------------------------------------------------------------------------------

    fun ascoltaSfidaAzzardo() {
        challengeRepository.ascoltaSfidaAzzardo(
            onData = { sfida ->
                _azzardoChallenge.value = sfida
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun aggiornaDatiAzzardo(
        spesaGiornaliera: Double
    ) {
        challengeRepository.aggiornaDatiAzzardo(
            spesaGiornaliera = spesaGiornaliera,
            onSuccess = {},
            onError = { errore -> _errorMessage.value = errore }
        )
    }

    fun registraRicadutaAzzardo(
        giorniAttuali: Int,
        soldiAttuali: Double,
        soldiSpesiRicaduta: Double
    ) {
        challengeRepository.registraRicadutaAzzardo(
            giorniAttuali = giorniAttuali,
            soldiAttuali = soldiAttuali,
            soldiSpesiRicaduta = soldiSpesiRicaduta,
            onSuccess = {},
            onError = { errore -> _errorMessage.value = errore }
        )
    }

    fun aggiornaAppBloccateAzzardo(
        appBloccate: List<String>,
        bloccoAttivo: Boolean
    ) {
        challengeRepository.aggiornaAppBloccateAzzardo(
            appBloccate = appBloccate,
            bloccoAttivo = bloccoAttivo,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun attivaSfidaAzzardo(appBloccate: List<String>) {
        challengeRepository.attivaSfidaAzzardo(
            appBloccate = appBloccate,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun disattivaSfidaAzzardoConRicaduta(
        appBloccate: List<String>,
        giorniAttuali: Int,
        soldiAttuali: Double,
        soldiSpesiRicaduta: Double
    ) {
        challengeRepository.disattivaSfidaAzzardoConRicaduta(
            appBloccate = appBloccate,
            giorniAttuali = giorniAttuali,
            soldiAttuali = soldiAttuali,
            soldiSpesiRicaduta = soldiSpesiRicaduta,
            onSuccess = {
                ascoltaSfidaAzzardo()
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }


    //SEZIONE SOCIAL MEDIA ------------------------------------------------------------------------------------------

    fun ascoltaSfidaSocial() {
        challengeRepository.ascoltaSfidaSocial(
            onData = { sfida ->
                _socialChallenge.value = sfida
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun attivaSfidaSocial(appBloccate: List<String>, oreGiornaliere: Double) {
        challengeRepository.attivaSfidaSocial(
            appBloccate = appBloccate,
            oreGiornaliere = oreGiornaliere,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun disattivaSfidaSocialConRicaduta(
        appBloccate: List<String>,
        giorniAttuali: Int,
        oreAttuali: Double,
        oreSpeseRicaduta: Double
    ) {
        challengeRepository.disattivaSfidaSocialConRicaduta(
            appBloccate = appBloccate,
            giorniAttuali = giorniAttuali,
            oreAttuali = oreAttuali,
            oreSpeseRicaduta = oreSpeseRicaduta,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun aggiornaAppBloccateSocial(appBloccate: List<String>, bloccoAttivo: Boolean) {
        challengeRepository.aggiornaAppBloccateSocial(
            appBloccate = appBloccate,
            bloccoAttivo = bloccoAttivo,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }
}





