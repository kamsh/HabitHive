package com.kamsh.habithive.presentation.viewmodel



object ViewModelFactory {
    fun createAuthViewModel(context: android.content.Context): AuthViewModel {
        return AuthViewModel(context)
    }
}