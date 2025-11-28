package com.kamsh.habithive.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kamsh.habithive.domain.usecase.SignInUseCase
import com.kamsh.habithive.domain.entity.User
import com.kamsh.habithive.domain.repository.AuthRepository
import com.kamsh.habithive.data.datasource.FirebaseAuthDataSource
import com.kamsh.habithive.data.repository.AuthRepositoryImpl
import com.kamsh.habithive.util.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val context: android.content.Context) : ViewModel() {
    private val authDataSource = FirebaseAuthDataSource(com.google.firebase.auth.FirebaseAuth.getInstance())
    private val authRepository = AuthRepositoryImpl(authDataSource)
    private val signInUseCase = SignInUseCase(authRepository)
    private val prefs = try {
        androidx.security.crypto.EncryptedSharedPreferences.create(
            "user_profile",
            androidx.security.crypto.MasterKeys.getOrCreate(androidx.security.crypto.MasterKeys.AES256_GCM_SPEC),
            context,
            androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        Logger.e("Failed to create encrypted preferences, falling back to regular", e)
        context.getSharedPreferences("user_profile", android.content.Context.MODE_PRIVATE)
    }
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState
    
    init {
        checkAuthState()
    }
    
    private fun checkAuthState() {
        viewModelScope.launch {
            try {
                Logger.d("Checking auth state")
                val currentUser = authRepository.getCurrentUser()
                _authState.value = if (currentUser != null) {
                    // Load saved profile data
                    val savedDisplayName = prefs.getString("${currentUser.id}_displayName", currentUser.displayName) ?: currentUser.displayName
                    val savedPhotoUrl = prefs.getString("${currentUser.id}_photoUrl", currentUser.photoUrl) ?: currentUser.photoUrl
                    
                    val userWithSavedData = currentUser.copy(
                        displayName = savedDisplayName,
                        photoUrl = savedPhotoUrl
                    )
                    AuthState.Authenticated(userWithSavedData)
                } else {
                    AuthState.Unauthenticated
                }
            } catch (e: Exception) {
                Logger.e("Failed to check auth state", e)
                _authState.value = AuthState.Error("Auth check failed: ${e.message}")
            }
        }
    }
    
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            signInUseCase(email, password)
                .onSuccess { user ->
                    Logger.d("Sign in successful for user: ${user.id}")
                    _authState.value = AuthState.Authenticated(user)
                }
                .onFailure { error ->
                    Logger.e("Sign in failed", error)
                    _authState.value = AuthState.Error(error.message ?: "Sign in failed")
                }
        }
    }
    
    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            try {
                Logger.d("AuthViewModel: Starting sign up process")
                _authState.value = AuthState.Loading
                
                val result = authRepository.signUp(email, password, displayName)
                result.onSuccess { user ->
                    Logger.d("AuthViewModel: Sign up successful for user: ${user.id}")
                    _authState.value = AuthState.Authenticated(user)
                }.onFailure { error ->
                    Logger.e("AuthViewModel: Sign up failed - ${error.message}", error)
                    _authState.value = AuthState.Error(error.message ?: "Sign up failed")
                }
            } catch (e: Exception) {
                Logger.e("AuthViewModel: Unexpected error during sign up", e)
                _authState.value = AuthState.Error("Unexpected error: ${e.message}")
            }
        }
    }
    
    fun signOut() {
        viewModelScope.launch {
            try {
                authRepository.signOut()
                _authState.value = AuthState.Unauthenticated
            } catch (e: Exception) {
                Logger.e("Sign out failed", e)
                _authState.value = AuthState.Error("Sign out failed: ${e.message}")
            }
        }
    }
    
    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            val currentState = _authState.value
            if (currentState is AuthState.Authenticated) {
                val updatedUser = currentState.user.copy(displayName = newName)
                _authState.value = AuthState.Authenticated(updatedUser)
                
                // Save to SharedPreferences
                prefs.edit()
                    .putString("${updatedUser.id}_displayName", newName)
                    .apply()
            }
        }
    }
    
    fun updateProfilePhoto(photoUrl: String) {
        viewModelScope.launch {
            val currentState = _authState.value
            if (currentState is AuthState.Authenticated) {
                val updatedUser = currentState.user.copy(photoUrl = photoUrl)
                _authState.value = AuthState.Authenticated(updatedUser)
                
                // Save to SharedPreferences
                prefs.edit()
                    .putString("${updatedUser.id}_photoUrl", photoUrl)
                    .apply()
            }
        }
    }
}

sealed class AuthState {
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}