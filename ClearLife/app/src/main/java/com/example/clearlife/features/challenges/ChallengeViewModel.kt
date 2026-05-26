package com.example.clearlife.features.challenges

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.repository.ChallengeRepository
import com.example.clearlife.data.model.AlcolChallenge
import com.example.clearlife.data.model.AzzardoChallenge
import com.example.clearlife.data.model.FumoChallenge
import com.example.clearlife.data.model.SocialChallenge

class ChallengeViewModel : ViewModel() {

    private val challengeRepository = ChallengeRepository()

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

    //UNA VOLTA CHE SONO STATI CALCOLATI I VALORI IN COMPOSE, IL VIEW MODEL RICEVE I VALORI CORRRISPONDENTINE E
    // COMUNICA QUESTI VALRI AL REPOSITORY CHE LI SALVERA NEL DATABASE PER AVERE UNO STORICO PRECISO DI OGNI SFIDA
    // CON DATA COME ID


    fun generaStoricoAlcolDaDataInizio(
        dataInizioMillis: Long,
        spesaGiornaliera: Double,
        litriGiornalieri: Double
    ) {
        challengeRepository.generaStoricoAlcolDaDataInizio(
            dataInizioMillis = dataInizioMillis,
            spesaGiornaliera = spesaGiornaliera,
            litriGiornalieri = litriGiornalieri,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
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

    fun aggiornaStatisticheCalcolateFumo(
        giorniPuliti: Int,
        soldiRisparmiati: Double,
        sigaretteEvitate: Int
    ) {
        challengeRepository.aggiornaStatisticheCalcolateFumo(
            giorniPuliti = giorniPuliti,
            soldiRisparmiati = soldiRisparmiati,
            sigaretteEvitate = sigaretteEvitate,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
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

    fun generaStoricoFumoDaDataInizio(
        dataInizioMillis: Long,
        spesaGiornaliera: Double,
        sigaretteGiornaliere: Int
    ) {
        challengeRepository.generaStoricoFumoDaDataInizio(
            dataInizioMillis = dataInizioMillis,
            spesaGiornaliera = spesaGiornaliera,
            sigaretteGiornaliere = sigaretteGiornaliere,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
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

    fun aggiornaStatisticheCalcolateAzzardo(
        giorniPuliti: Int,
        soldiRisparmiati: Double
    ) {
        challengeRepository.aggiornaStatisticheCalcolateAzzardo(
            giorniPuliti = giorniPuliti,
            soldiRisparmiati = soldiRisparmiati,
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

    fun generaStoricoAzzardoDaDataInizio(
        dataInizioMillis: Long,
        spesaGiornaliera: Double
    ) {
        challengeRepository.generaStoricoAzzardoDaDataInizio(
            dataInizioMillis = dataInizioMillis,
            spesaGiornaliera = spesaGiornaliera,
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

    fun attivaSfidaSocial(appBloccate: List<String>) {
        challengeRepository.attivaSfidaSocial(
            appBloccate = appBloccate,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun disattivaSfidaSocialConRicaduta(
        appBloccate: List<String>,
        giorniAttuali: Int
    ) {
        challengeRepository.disattivaSfidaSocialConRicaduta(
            appBloccate = appBloccate,
            giorniAttuali = giorniAttuali,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun aggiornaAppBloccateSocial(appBloccate: List<String>) {
        challengeRepository.aggiornaAppBloccateSocial(
            appBloccate = appBloccate,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun aggiornaStatisticheCalcolateSocial(
        giorniPuliti: Int
    ) {
        challengeRepository.aggiornaStatisticheCalcolateSocial(
            giorniPuliti = giorniPuliti,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun generaStoricoSocialDaDataInizio(
        dataInizioMillis: Long
    ) {
        challengeRepository.generaStoricoSocialDaDataInizio(
            dataInizioMillis = dataInizioMillis,
            onSuccess = {},
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

}





