package com.example.clearlife.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class AuthRepositoryTest {

    private lateinit var authRepository: AuthRepository
    private val firebaseAuth = mock(FirebaseAuth::class.java)
    private val firebaseUser = mock(FirebaseUser::class.java)

    @Before
    fun setup() {
        authRepository = AuthRepository(firebaseAuth)
    }
    //getCurrentUser deve restituire l'utente se e loggato
    @Test
    fun getCurrentUser_return_user_logged() {
        // Arrange
        `when`(firebaseAuth.currentUser).thenReturn(firebaseUser)

        // Act
        val user = authRepository.getCurrentUser()

        // Assert
        assertNotNull(user)
        assertEquals(firebaseUser, user)
    }
    //isUserLogged deve restituire true se l'utente non e null
    @Test
    fun isUserLogged() {
        // Arrange
        `when`(firebaseAuth.currentUser).thenReturn(firebaseUser)

        // Act
        val isLogged = authRepository.isUserLogged()

        // Assert
        assertEquals(true, isLogged)
    }
    //signInAnonymously deve chiamare il metodo di firebase
    @Test
    fun signInAnonymously_call_firebase_method() {
        // Arrange
        val mockTask = mock(Task::class.java) as Task<AuthResult>
        `when`(firebaseAuth.signInAnonymously()).thenReturn(mockTask)

        // Act
        val result = authRepository.signInAnonymously()

        // Assert
        assertEquals(mockTask, result)
    }
}