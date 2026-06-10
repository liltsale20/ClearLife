package com.example.clearlife.features.profile

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.clearlife.data.model.UserProfile
import com.example.clearlife.data.repository.AuthRepository
import com.example.clearlife.data.repository.UserRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.ListenerRegistration
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.Mockito

@RunWith(JUnit4::class)
class ProfileViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: ProfileViewModel
    private val authRepository = mock(AuthRepository::class.java)
    private val userRepository = mock(UserRepository::class.java)

    // Creiamo degli osservatori finti per i LiveData
    private val profileObserver = mock(Observer::class.java) as Observer<UserProfile?>
    private val goToMainObserver = mock(Observer::class.java) as Observer<Boolean>

    @Before
    fun setup() {
        viewModel = ProfileViewModel(authRepository, userRepository)

        // Attacchiamo gli osservatori prima di ogni test.
        // Questo costringe il LiveData a svegliarsi e a non restituire "null" per errore.
        viewModel.profile.observeForever(profileObserver)
        viewModel.goToMain.observeForever(goToMainObserver)
    }
    //quando ascoltaDatiProfiloRealtime riceve dati, aggiorna il LiveData profile
    @Test
    fun  ascoltaDatiProfilo_get_dati_update_profile() {
        // Arrange
        val fakeFirebaseUser = mock(FirebaseUser::class.java)
        `when`(fakeFirebaseUser.uid).thenReturn("test_uid")
        `when`(authRepository.getCurrentUser()).thenReturn(fakeFirebaseUser)

        val fakeProfile = UserProfile(
            uid = "test_uid",
            nomeCompleto = "Mario Rossi",
            email = "mario@test.com",
            guest = false
        )

        // 1. Sostituisci il vecchio blocco '`when`(userRepository.ascoltaDatiProfiloRealtime(...))' con questo:
        `when`(userRepository.ascoltaDatiProfiloRealtime(anyString(), anyKotlin(), anyKotlin())).thenAnswer {
            val callback = it.arguments[1] as (UserProfile?) -> Unit
            callback(fakeProfile)
            mock(ListenerRegistration::class.java)
        }
        // Act
        viewModel.ascoltaDatiProfiloRealtime()

        // Assert
        assertEquals(fakeProfile, viewModel.profile.value)
        assertEquals("Mario Rossi", viewModel.profile.value?.nomeCompleto)

        // Verifica aggiuntiva per sicurezza: l'osservatore ha ricevuto il profilo?
        verify(profileObserver).onChanged(fakeProfile)
    }
    //quando l'utente non e loggato, ascoltaDatiProfiloRealtime deve impostare goToMain a true`
    @Test
    fun  not_loggato_ascoltaDatiProfiloRealtime_goToMain_true() {
        // Arrange
        `when`(authRepository.getCurrentUser()).thenReturn(null)

        // Act
        viewModel.ascoltaDatiProfiloRealtime()

        // Assert
        assertEquals(true, viewModel.goToMain.value)

        // Verifica aggiuntiva per sicurezza
        verify(goToMainObserver).onChanged(true)
    }

    // Questa funzione serve a ingannare il controllo sui null di Kotlin durante i mock
    private fun <T> anyKotlin(): T {
        Mockito.any<T>()
        return uninitialized()
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> uninitialized(): T = null as T

}