package com.example.focumontimer.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focumontimer.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Register Screen dengan Firebase Authentication
 */
class RegisterViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    /**
     * Update email field
     */
    fun onEmailChange(email: String) {
        _state.update {
            it.copy(
                email = email,
                errorMessage = null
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
                errorMessage = null
            )
        }
    }

    /**
     * Update confirm password field
     */
    fun onConfirmPasswordChange(confirmPassword: String) {
        _state.update {
            it.copy(
                confirmPassword = confirmPassword,
                errorMessage = null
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
     * Toggle confirm password visibility
     */
    fun toggleConfirmPasswordVisibility() {
        _state.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    /**
     * Perform registration with Firebase
     */
    fun onRegisterClick() {
        val currentState = _state.value

        // Validasi email
        if (currentState.email.isBlank()) {
            _state.update { it.copy(errorMessage = "Email cannot be empty") }
            return
        }

        if (!currentState.isEmailValid) {
            _state.update { it.copy(errorMessage = "Please enter a valid email") }
            return
        }

        // Validasi password
        if (currentState.password.isBlank()) {
            _state.update { it.copy(errorMessage = "Password cannot be empty") }
            return
        }

        if (!currentState.isPasswordValid) {
            _state.update { it.copy(errorMessage = "Password must be at least 6 characters") }
            return
        }

        // Validasi confirm password
        if (currentState.confirmPassword.isBlank()) {
            _state.update { it.copy(errorMessage = "Please confirm your password") }
            return
        }

        if (!currentState.doPasswordsMatch) {
            _state.update { it.copy(errorMessage = "Passwords do not match") }
            return
        }

        // Mulai registrasi
        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = authRepository.register(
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
                        is FirebaseAuthUserCollisionException -> "Email is already registered"
                        is FirebaseAuthWeakPasswordException -> "Password is too weak. Use at least 6 characters."
                        else -> exception.message ?: "Registration failed. Please try again."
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
     * Reset state
     */
    fun resetState() {
        _state.value = RegisterState()
    }
}