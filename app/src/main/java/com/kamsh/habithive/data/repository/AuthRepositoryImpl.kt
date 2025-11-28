package com.kamsh.habithive.data.repository

import com.kamsh.habithive.data.datasource.FirebaseAuthDataSource
import com.kamsh.habithive.domain.entity.User
import com.kamsh.habithive.domain.repository.AuthRepository
import com.kamsh.habithive.util.Logger

class AuthRepositoryImpl(
    private val firebaseAuthDataSource: FirebaseAuthDataSource
) : AuthRepository {
    
    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            Logger.d("Attempting sign in for email: $email")
            val result = firebaseAuthDataSource.signIn(email, password)
            val firebaseUser = result.user ?: throw Exception("User is null")
            val user = User(
                id = firebaseUser.uid,
                email = firebaseUser.email ?: email,
                displayName = firebaseUser.displayName ?: ""
            )
            Result.success(user)
        } catch (e: Exception) {
            Logger.e("Sign in failed", e)
            Result.failure(e)
        }
    }
    
    override suspend fun signUp(email: String, password: String, displayName: String): Result<User> {
        return try {
            Logger.d("AuthRepository: Starting sign up for email: $email")
            val result = firebaseAuthDataSource.signUp(email, password)
            val firebaseUser = result.user ?: throw Exception("User is null")
            Logger.d("AuthRepository: Firebase user created: ${firebaseUser.uid}")
            
            val user = User(
                id = firebaseUser.uid,
                email = email,
                displayName = displayName
            )
            Logger.d("AuthRepository: Sign up completed successfully")
            Result.success(user)
        } catch (e: Exception) {
            Logger.e("AuthRepository: Sign up failed - ${e.message}", e)
            Result.failure(e)
        }
    }
    
    override suspend fun signOut() {
        val currentUser = firebaseAuthDataSource.getCurrentUser()
        if (currentUser == null) {
            throw IllegalStateException("No authenticated user to sign out")
        }
        firebaseAuthDataSource.signOut()
    }
    
    override suspend fun getCurrentUser(): User? {
        val firebaseUser = firebaseAuthDataSource.getCurrentUser()
        return firebaseUser?.let {
            User(
                id = it.uid,
                email = it.email ?: "",
                displayName = it.displayName ?: ""
            )
        }
    }
}