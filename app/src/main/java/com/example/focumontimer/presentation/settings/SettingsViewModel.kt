package com.example.focumontimer.presentation.settings

import androidx.lifecycle.ViewModel
import com.example.focumontimer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        // Ambil user email dan display name dari AuthRepository
        val userEmail = authRepository.currentUser?.email ?: ""
        val displayName = authRepository.getUserDisplayName()

        _state.update { state ->
            state.copy(
                userEmail = userEmail,
                userName = displayName
            )
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        _state.update { it.copy(notificationsEnabled = enabled) }
    }

    fun toggleSound(enabled: Boolean) {
        _state.update { it.copy(soundEnabled = enabled) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _state.update { it.copy(darkModeEnabled = enabled) }
    }

    fun setDefaultFocusDuration(minutes: Int) {
        _state.update { it.copy(defaultFocusDuration = minutes) }
    }

    fun setDefaultRestDuration(minutes: Int) {
        _state.update { it.copy(defaultRestDuration = minutes) }
    }

    fun toggleAutoStartNextSession(enabled: Boolean) {
        _state.update { it.copy(autoStartNextSession = enabled) }
    }

    fun logout() {
        authRepository.logout()
        _state.update { it.copy(isLoggedOut = true) }
    }

    fun resetLogoutState() {
        _state.update { it.copy(isLoggedOut = false) }
    }
}