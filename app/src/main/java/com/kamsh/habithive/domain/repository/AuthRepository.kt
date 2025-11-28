package com.kamsh.habithive.domain.repository

import com.kamsh.habithive.domain.entity.User

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signUp(email: String, password: String, displayName: String): Result<User>
    suspend fun signOut()
    suspend fun getCurrentUser(): User?
}