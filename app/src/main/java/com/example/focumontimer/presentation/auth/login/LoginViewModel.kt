package com.example.focumontimer.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focumontimer.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Login Screen dengan Firebase Authentication
 */
class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    /**
     * Check if user is already logged in
     */
    init {
        if (authRepository.isLoggedIn) {
            _state.update { it.copy(isSuccess = true) }
        }
    }

    /**
     * Update email field
     */
    fun onEmailChange(email: String) {
        _state.update {
            it.copy(
                email = email,
                errorMessage = null  // Clear error saat user mengetik
            )
        }
    }

    /**
     * Update password field
     */
    fun onPasswordChange(password: String) {
        _state.update {
            it.copy(
                password = password,
                errorMessage = null  // Clear error saat user mengetik
            )
        }
    }

    /**
     * Toggle password visibility
     */
    fun togglePasswordVisibility() {
        _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    /**
     * Perform login with Firebase
     */
    fun onLoginClick() {
        val currentState = _state.value

        // Validasi input
        if (currentState.email.isBlank()) {
            _state.update { it.copy(errorMessage = "Email cannot be empty") }
            return
        }

        if (!currentState.isEmailValid) {
            _state.update { it.copy(errorMessage = "Please enter a valid email") }
            return
        }

        if (currentState.password.isBlank()) {
            _state.update { it.copy(errorMessage = "Password cannot be empty") }
            return
        }

        if (!currentState.isPasswordValid) {
            _state.update { it.copy(errorMessage = "Password must be at least 6 characters") }
            return
        }

        // Mulai login
        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = authRepository.login(
                email = currentState.email.trim(),
                password = currentState.password
            )

            result.fold(
                onSuccess = { user ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { exception ->
                    val errorMessage = when (exception) {
                        is FirebaseAuthInvalidUserException -> "No account found with this email"
                        is FirebaseAuthInvalidCredentialsException -> "Invalid email or password"
                        else -> exception.message ?: "Login failed. Please try again."
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = errorMessage
                        )
                    }
                }
            )
        }
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    /**
     * Reset state (untuk navigasi kembali)
     */
    fun resetState() {
        _state.value = LoginState()
    }
}