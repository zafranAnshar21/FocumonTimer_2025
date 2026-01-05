package com.example.focumontimer.presentation.auth.login

/**
 * State untuk Login Screen
 */
data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val isPasswordVisible: Boolean = false
) {
    // Validasi email format sederhana
    val isEmailValid: Boolean
        get() = email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

    // Validasi password minimal 6 karakter
    val isPasswordValid: Boolean
        get() = password.length >= 6

    // Form valid jika email dan password valid
    val isFormValid: Boolean
        get() = isEmailValid && isPasswordValid
}