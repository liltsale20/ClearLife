package com.example.clearlife.data.repository

import android.content.Context
import com.firebase.ui.auth.AuthUI
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    fun isUserLogged(): Boolean {
        return auth.currentUser != null
    }

    fun signInAnonymously(): Task<AuthResult> {
        return auth.signInAnonymously()
    }

    fun signOut(context: Context): Task<Void> {
        return AuthUI.getInstance().signOut(context)
    }

    fun deleteAccount(context: Context): Task<Void> {
        return AuthUI.getInstance().delete(context)
    }

    fun linkWithCredential(credential: AuthCredential): Task<AuthResult>? {
        return auth.currentUser?.linkWithCredential(credential)
    }

    fun reloadUser(): Task<Void>? {
        return auth.currentUser?.reload()
    }
}
