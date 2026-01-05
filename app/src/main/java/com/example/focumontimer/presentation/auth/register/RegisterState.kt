package com.example.focumontimer.presentation.auth.register

/**
 * State untuk Register Screen
 */
data class RegisterState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false
) {
    // Validasi email format
    val isEmailValid: Boolean
        get() = email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

    // Validasi password minimal 6 karakter
    val isPasswordValid: Boolean
        get() = password.length >= 6

    // Validasi confirm password sama dengan password
    val isConfirmPasswordValid: Boolean
        get() = confirmPassword == password && confirmPassword.isNotBlank()

    // Password match check
    val doPasswordsMatch: Boolean
        get() = password == confirmPassword

    // Form valid jika semua field valid
    val isFormValid: Boolean
        get() = isEmailValid && isPasswordValid && isConfirmPasswordValid
}