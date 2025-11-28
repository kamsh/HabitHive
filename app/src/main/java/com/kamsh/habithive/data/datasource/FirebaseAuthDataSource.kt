package com.kamsh.habithive.data.datasource

import com.kamsh.habithive.util.Logger
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthDataSource(
    private val auth: FirebaseAuth
) {
    suspend fun signIn(email: String, password: String) = 
        auth.signInWithEmailAndPassword(email, password).await()
    
    suspend fun signUp(email: String, password: String): com.google.firebase.auth.AuthResult {
        Logger.d("FirebaseAuthDataSource: Creating user account") 
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        Logger.d("FirebaseAuthDataSource: User created successfully: ${result.user?.uid}")
        return result
    }
    
    fun getCurrentUser() = auth.currentUser
    
    fun signOut() {
        Logger.d("User signing out")
        auth.signOut()
    }
}