package com.kamsh.habithive.domain.usecase

import com.kamsh.habithive.domain.entity.User
import com.kamsh.habithive.domain.repository.AuthRepository

class SignInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        if (email.isBlank()) {
            return Result.failure(IllegalArgumentException("Email cannot be blank"))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password cannot be blank"))
        }
        return authRepository.signIn(email, password)
    }
}