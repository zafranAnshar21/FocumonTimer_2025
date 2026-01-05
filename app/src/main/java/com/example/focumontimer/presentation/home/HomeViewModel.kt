package com.example.focumontimer.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focumontimer.data.repository.AuthRepository
import com.example.focumontimer.data.repository.FocumonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val focumonRepository: FocumonRepository = FocumonRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        observeAuthState()
        observeFocumon()
    }

    /**
     * Observe auth state changes - reload data saat user berubah
     */
    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.authStateFlow.collect { user ->
                // Reload user data setiap kali auth state berubah
                loadUserData()
            }
        }
    }

    private fun loadUserData() {
        // Ambil display name dari AuthRepository
        val displayName = authRepository.getUserDisplayName()
        _state.update { it.copy(username = displayName) }
    }

    private fun observeFocumon() {
        viewModelScope.launch {
            focumonRepository.focumon.collect { focumon ->
                _state.update { it.copy(focumon = focumon) }
            }
        }
    }

    fun selectMode(mode: FocusMode) {
        _state.update { it.copy(selectedMode = mode) }
    }

    fun getGreeting(): String {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    /**
     * Manual refresh - dipanggil saat screen muncul
     */
    fun refresh() {
        loadUserData()
    }
}