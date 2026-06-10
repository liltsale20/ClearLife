package com.example.clearlife.features.challenges

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.clearlife.data.model.AlcolChallenge
import com.example.clearlife.data.repository.ChallengeRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

@RunWith(JUnit4::class)
class ChallengeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: ChallengeViewModel
    private val challengeRepository = mock(ChallengeRepository::class.java)

    @Before
    fun setup() {
        viewModel = ChallengeViewModel(challengeRepository)
    }
//quando ascoltaSfidaAlcol riceve dati, aggiorna il LiveData

    // 1. Aggiungi questa piccolissima funzione helper (anche in fondo al file, fuori dalla classe)
    private fun <T> capture(argumentCaptor: ArgumentCaptor<T>): T = argumentCaptor.capture()
    private fun <T> any(): T = org.mockito.Mockito.any()
    @Test // Ricordati l'annotazione se non l'avevi messa sopra!
    fun ascoltaSfidaAlcol_get_dati_update_LiveData() {
        // Arrange
        val fakeChallenge = AlcolChallenge(
            id = "alcol",
            giorniSobri = 5,
            soldiRisparmiati = 50.0
        )

        // Act
        viewModel.ascoltaSfidaAlcol()

        // Capture the callback usando l'helper 'capture(...)' invece di 'captor.capture()'
        val captor = ArgumentCaptor.forClass(Function1::class.java) as ArgumentCaptor<(AlcolChallenge?) -> Unit>

        // MODIFICATO QUI: Usiamo la funzione helper esterna
        verify(challengeRepository).ascoltaSfidaAlcol(capture(captor), any())
        // Simulate repository response
        captor.value.invoke(fakeChallenge)

        // Assert
        assertEquals(fakeChallenge, viewModel.alcolChallenge.value)
        assertEquals(5, viewModel.alcolChallenge.value?.giorniSobri)
    }
    //impostaSfida deve aggiornare il tipo di sfida corrente`
    @Test
    fun impostaSfida_update_sfida_corrente() {
        // Act
        viewModel.impostaSfida("FUMO")

        // Assert
        assertEquals("FUMO", viewModel.tipoSfida.value)
    }
}