package com.example.focumontimer.presentation.settings

data class SettingsState(
    val userName: String = "",
    val userEmail: String = "",
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val defaultFocusDuration: Int = 25,
    val defaultRestDuration: Int = 5,
    val autoStartNextSession: Boolean = false,
    val isLoggedOut: Boolean = false
)