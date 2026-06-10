package com.example.clearlife.features.social

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.clearlife.data.repository.FriendsRepository
import com.example.clearlife.data.repository.ObiettiviRepository
import com.example.clearlife.data.model.AppNotification
import com.example.clearlife.data.model.Friend
import com.example.clearlife.data.model.FriendRequest
import com.example.clearlife.data.model.LeaderboardUser

class FriendsViewModel( private val friendsRepository : FriendsRepository = FriendsRepository(),

        private val obiettiviRepository: ObiettiviRepository = ObiettiviRepository()) : ViewModel() {



    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _richiesteRicevute = MutableLiveData<List<FriendRequest>>()
    val richiesteRicevute: LiveData<List<FriendRequest>> = _richiesteRicevute

    private val _notifiche = MutableLiveData<List<AppNotification>>()
    val notifiche: LiveData<List<AppNotification>> = _notifiche

    private val _utenteTrovato = MutableLiveData<Triple<String, String, String>?>()
    val utenteTrovato: LiveData<Triple<String, String, String>?> = _utenteTrovato

    //GESTIONE CLASSIFICHE

    private val _classifiche = MutableLiveData<Map<String, List<LeaderboardUser>>>()
    val classifiche: LiveData<Map<String, List<LeaderboardUser>>> = _classifiche

    fun cercaUtentePerEmail(email: String) {
        friendsRepository.cercaUtentePerEmail(
            email = email,
            onSuccess = { uid, nome, userEmail ->
                if (uid == null || nome == null || userEmail == null) {
                    _utenteTrovato.value = null
                    _errorMessage.value = "Nessun utente trovato"
                } else {
                    _utenteTrovato.value = Triple(uid, nome, userEmail)
                }
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun inviaRichiestaAmicizia(
        toUid: String,
        toName: String,
        toEmail: String
    ) {
        friendsRepository.inviaRichiestaAmicizia(
            toUid = toUid,
            toName = toName,
            toEmail = toEmail,
            onSuccess = {
                _errorMessage.value = "Richiesta inviata"
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun ascoltaRichiesteRicevute() {
        friendsRepository.ascoltaRichiesteRicevute(
            onData = { lista ->
                _richiesteRicevute.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun accettaRichiesta(request: FriendRequest) {
        friendsRepository.accettaRichiestaAmicizia(
            request = request,
            onSuccess = {
                _errorMessage.value = "Richiesta accettata"
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun rifiutaRichiesta(requestId: String) {
        friendsRepository.rifiutaRichiestaAmicizia(
            requestId = requestId,
            onSuccess = {
                _errorMessage.value = "Richiesta rifiutata"
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun ascoltaNotifiche() {
        friendsRepository.ascoltaNotifiche(
            onData = { lista ->
                _notifiche.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun segnaNotificheTipoComeLette(tipo: String) {
        friendsRepository.segnaNotificheTipoComeLette(
            tipo = tipo,
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun segnaTutteLeNotificheComeLette() {
        friendsRepository.segnaTutteLeNotificheComeLette(
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    private val _amici = MutableLiveData<List<Friend>>()
    val amici: LiveData<List<Friend>> = _amici

    fun ascoltaAmici() {
        friendsRepository.ascoltaAmici(
            onData = { lista ->
                _amici.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    fun rimuoviAmico(friendId: String) {
        friendsRepository.rimuoviAmico(
            friendId = friendId,
            onSuccess = {
                _errorMessage.value = "Amico rimosso"
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }


    //GESTIONE CLASSIFICHE

    fun ascoltaClassificheAmici() {
        friendsRepository.ascoltaClassificheAmici(
            onData = { lista ->
                _classifiche.value = lista
            },
            onError = { errore ->
                _errorMessage.value = errore
            }
        )
    }

    /*

            Questo significa:

                _classifiche contiene una mappa fatta così:

                "alcol" -> lista utenti ordinati
                "fumo" -> lista utenti ordinati
                "social" -> lista utenti ordinati
                "azzardo" -> lista utenti ordinati

                Esempio:

                mapOf(
                    "alcol" to listOf(
                        LeaderboardUser("tuoUid", "Tu", 95, true),
                        LeaderboardUser("uidAlessio", "Alessio", 80, false)
                    ),
                    "fumo" to listOf(
                        LeaderboardUser("tuoUid", "Tu", 30, true)
                    )
                )
     */

    fun controllaObiettivi() {
        obiettiviRepository.controllaObiettivi(
            onError = { _errorMessage.value = it }
        )
    }


}