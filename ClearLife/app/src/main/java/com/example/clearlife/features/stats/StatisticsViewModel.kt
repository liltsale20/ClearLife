package com.example.clearlife.features.stats

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.repository.ChallengeRepository
import com.example.clearlife.data.model.ChallengeStats
import com.example.clearlife.data.model.AlcolDailyStat
import com.example.clearlife.data.model.AzzardoDailyStat
import com.example.clearlife.data.model.FumoDailyStat
import com.example.clearlife.data.model.SocialDailyStat

class StatisticsViewModel : ViewModel() {

    private val challengeRepository = ChallengeRepository()

    private val _statisticheSfide = MutableLiveData<List<ChallengeStats>>()
    val statisticheSfide: LiveData<List<ChallengeStats>> = _statisticheSfide

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _storicoAlcol = MutableLiveData<List<AlcolDailyStat>>()
    val storicoAlcol: LiveData<List<AlcolDailyStat>> = _storicoAlcol

    private val _storicoFumo = MutableLiveData<List<FumoDailyStat>>()
    val storicoFumo: LiveData<List<FumoDailyStat>> = _storicoFumo

    private val _storicoAzzardo = MutableLiveData<List<AzzardoDailyStat>>()
    val storicoAzzardo: LiveData<List<AzzardoDailyStat>> = _storicoAzzardo

    private val _storicoSocial = MutableLiveData<List<SocialDailyStat>>()
    val storicoSocial: LiveData<List<SocialDailyStat>> = _storicoSocial

    //Cosa fa: prende la lista dal Repository e la rende osservabile da Compose.

    fun ascoltaStatisticheSfide() {
        challengeRepository.ascoltaStatisticheSfide(
            onData = { lista ->
                _statisticheSfide.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun ascoltaStoricoAlcol() {
        challengeRepository.ascoltaStoricoAlcol(
            onData = { lista ->
                _storicoAlcol.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun ascoltaStoricoFumo() {
        challengeRepository.ascoltaStoricoFumo(
            onData = { lista ->
                _storicoFumo.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun ascoltaStoricoAzzardo() {
        challengeRepository.ascoltaStoricoAzzardo(
            onData = { lista ->
                _storicoAzzardo.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun ascoltaStoricoSocial() {
        challengeRepository.ascoltaStoricoSocial(
            onData = { lista ->
                _storicoSocial.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }
}