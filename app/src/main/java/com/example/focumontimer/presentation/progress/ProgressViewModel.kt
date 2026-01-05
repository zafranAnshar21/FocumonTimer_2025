package com.example.focumontimer.presentation.progress

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focumontimer.data.repository.AuthRepository
import com.example.focumontimer.data.repository.FocusSessionRepository
import com.example.focumontimer.data.repository.FocumonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProgressViewModel(
    private val focusSessionRepository: FocusSessionRepository = FocusSessionRepository(),
    private val focumonRepository: FocumonRepository = FocumonRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ProgressState())
    val state: StateFlow<ProgressState> = _state.asStateFlow()

    private val TAG = "ProgressViewModel"

    init {
        loadUserData()
        observeFocumon()
        loadProgressData()
    }

    private fun loadUserData() {
        // Ambil display name dari AuthRepository
        val displayName = authRepository.getUserDisplayName()
        _state.update { it.copy(userName = displayName) }
    }

    /**
     * Observe Focumon changes dari Firebase (real-time)
     */
    private fun observeFocumon() {
        viewModelScope.launch {
            focumonRepository.focumon.collect { focumon ->
                val previousLevel = _state.value.focumon.level
                val newLevel = focumon.level

                // Check if level up occurred
                val didLevelUp = newLevel > previousLevel && previousLevel > 0

                _state.update {
                    it.copy(
                        focumon = focumon,
                        showLevelUpAnimation = didLevelUp,
                        previousLevel = previousLevel
                    )
                }

                Log.d(TAG, "Focumon updated: Level ${focumon.level}, Points ${focumon.currentPoints}/${focumon.maxPointsForLevel}")
            }
        }
    }

    /**
     * Load semua progress data dari Firebase
     */
    fun loadProgressData() {
        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                // Load total focus hours
                loadTotalFocusHours()

                // Load total sessions
                loadTotalSessionsCount()

                // Load weekly stats
                loadWeeklyStats()

                _state.update { it.copy(isLoading = false) }

            } catch (e: Exception) {
                Log.e(TAG, "Error loading progress data", e)
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun loadTotalFocusHours() {
        val result = focusSessionRepository.getTotalFocusHours()
        result.fold(
            onSuccess = { hours ->
                _state.update { it.copy(totalFocusHours = hours) }
                Log.d(TAG, "Total focus hours: $hours")
            },
            onFailure = { error ->
                Log.e(TAG, "Failed to load total hours", error)
            }
        )
    }

    private suspend fun loadTotalSessionsCount() {
        val result = focusSessionRepository.getTotalSessionsCount()
        result.fold(
            onSuccess = { count ->
                _state.update { it.copy(totalSessions = count) }
                Log.d(TAG, "Total sessions: $count")
            },
            onFailure = { error ->
                Log.e(TAG, "Failed to load sessions count", error)
            }
        )
    }

    private suspend fun loadWeeklyStats() {
        val result = focusSessionRepository.getWeeklyFocusStats()
        result.fold(
            onSuccess = { stats ->
                _state.update { it.copy(weeklyFocusData = stats) }
                Log.d(TAG, "Weekly stats loaded: ${stats.size} days")
            },
            onFailure = { error ->
                Log.e(TAG, "Failed to load weekly stats", error)
            }
        )
    }

    /**
     * Refresh all data
     */
    fun refresh() {
        loadProgressData()
    }

    /**
     * Reset level up animation flag
     */
    fun resetLevelUpAnimation() {
        _state.update { it.copy(showLevelUpAnimation = false) }
    }
}