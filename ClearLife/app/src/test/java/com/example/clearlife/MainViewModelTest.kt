package com.example.clearlife

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.clearlife.data.repository.AuthRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@RunWith(JUnit4::class)
class MainViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: MainViewModel
    private val authRepository = mock(AuthRepository::class.java)

    @Before
    fun setup() {
        viewModel = MainViewModel(authRepository)
    }
    //quando l'utente e loggato, goToHome deve diventare true
    @Test
    fun userlogin_goToHome_true() {
        // Arrange
        `when`(authRepository.isUserLogged()).thenReturn(true)

        // Act
        viewModel.controllaUtenteAutenticato()

        // Assert
        assertEquals(true, viewModel.goToHome.value)
    }

    //disabilitaBottoni deve impostare buttonsEnabled a false
    @Test
    fun disabilitaBottoni_buttonsEnabled_false() {
        // Act
        viewModel.disabilitaBottoni()

        // Assert
        assertEquals(false, viewModel.buttonsEnabled.value)
    }
    //abilitaBottoni deve impostare buttonsEnabled a true
    @Test
    fun enable_Bottoni_buttonsEnabled_true() {
        // Act
        viewModel.abilitaBottoni()

        // Assert
        assertEquals(true, viewModel.buttonsEnabled.value)
    }
}