package com.example.clearlife.features.social

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.clearlife.data.model.FriendRequest
import com.example.clearlife.data.repository.FriendsRepository
import com.example.clearlife.data.repository.ObiettiviRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.mockito.Mockito
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@RunWith(JUnit4::class)
class FriendsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: FriendsViewModel
    private val friendsRepository = mock(FriendsRepository::class.java)
    private val obiettiviRepository = mock(ObiettiviRepository::class.java)

    @Before
    fun setup() {
        viewModel = FriendsViewModel(friendsRepository, obiettiviRepository)
    }

    @Test
    fun `quando cercaUtentePerEmail trova un utente, aggiorna utenteTrovato`() {
        // Arrange
        val email = "test@example.com"
        val uid = "user123"
        val nome = "Mario"

        // Usiamo anyKotlin() per la stringa e per le funzioni di callback (onSuccess, onFailure)
        `when`(friendsRepository.cercaUtentePerEmail(anyKotlin(), anyKotlin(), anyKotlin())).thenAnswer {
            val onSuccess = it.arguments[1] as (String?, String?, String?) -> Unit
            onSuccess(uid, nome, email)
        }

        // Act
        viewModel.cercaUtentePerEmail(email)

        // Assert
        assertEquals(uid, viewModel.utenteTrovato.value?.first)
        assertEquals(nome, viewModel.utenteTrovato.value?.second)
        assertEquals(email, viewModel.utenteTrovato.value?.third)
    }

    @Test
    fun `quando ascoltaRichiesteRicevute riceve dati, aggiorna il LiveData richiesteRicevute`() {
        // Arrange
        val fakeRequests = listOf(
            FriendRequest(id = "1", fromName = "Luca", status = "pending"),
            FriendRequest(id = "2", fromName = "Anna", status = "pending")
        )

        // Usiamo anyKotlin() sia per la callback che per l'eventuale errore listener
        `when`(friendsRepository.ascoltaRichiesteRicevute(anyKotlin(), anyKotlin())).thenAnswer {
            val callback = it.arguments[0] as (List<FriendRequest>) -> Unit
            callback(fakeRequests)
        }

        // Act
        viewModel.ascoltaRichiesteRicevute()

        // Assert
        assertEquals(2, viewModel.richiesteRicevute.value?.size)
        assertEquals("Luca", viewModel.richiesteRicevute.value?.first()?.fromName)
    }

    // --- FUNZIONI DI SUPPORTO PER KOTLIN MOCKITO ---
    // Incollate qui in fondo, risolveranno tutti i problemi di "any() must not be null"
    private fun <T> anyKotlin(): T {
        Mockito.any<T>()
        return uninitialized()
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> uninitialized(): T = null as T
}