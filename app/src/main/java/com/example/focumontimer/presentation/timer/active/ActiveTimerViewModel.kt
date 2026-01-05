package com.example.focumontimer.presentation.timer.active

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focumontimer.data.model.Focumon
import com.example.focumontimer.data.repository.FocusSessionRepository
import com.example.focumontimer.data.repository.FocumonRepository
import com.example.focumontimer.utils.AppBlockerManager
import com.example.focumontimer.utils.PermissionHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ActiveTimerViewModel(
    private val focusSessionRepository: FocusSessionRepository = FocusSessionRepository(),
    private val focumonRepository: FocumonRepository = FocumonRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ActiveTimerState())
    val state: StateFlow<ActiveTimerState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var blockedPackages: List<String> = emptyList()
    private var appContext: Context? = null
    private var sessionTag: String = "Work"

    private val TAG = "ActiveTimerViewModel"

    /**
     * Reset timer dengan durasi baru (dalam detik)
     * PENTING: Reset semua state termasuk isCompleted dan isCancelled
     */
    fun resetTimer(durationSeconds: Int) {
        timerJob?.cancel()
        _state.update {
            ActiveTimerState(
                timeRemaining = durationSeconds,
                initialTime = durationSeconds,
                isRunning = false,
                isCompleted = false,
                isCancelled = false,
                isBlockingActive = false,
                pointsEarned = 0,
                pointsLost = 0,
                didLevelUp = false
            )
        }
        Log.d(TAG, "Timer reset to $durationSeconds seconds")
    }

    /**
     * Set tag untuk session ini
     */
    fun setSessionTag(tag: String) {
        sessionTag = tag
        Log.d(TAG, "Session tag set to: $tag")
    }

    /**
     * Set blocked packages dan context
     */
    fun setBlockingConfig(context: Context, packages: List<String>) {
        appContext = context.applicationContext
        blockedPackages = packages
    }

    fun canStartBlocking(context: Context): Boolean {
        return PermissionHelper.hasAllRequiredPermissions(context)
    }

    /**
     * Start timer - langsung mulai tanpa pause
     */
    fun startTimer() {
        if (_state.value.isRunning) return

        // Pastikan state bersih sebelum start
        if (_state.value.isCompleted || _state.value.isCancelled) {
            Log.d(TAG, "Resetting completed/cancelled state before starting")
            _state.update {
                it.copy(
                    isCompleted = false,
                    isCancelled = false,
                    pointsEarned = 0,
                    pointsLost = 0,
                    didLevelUp = false
                )
            }
        }

        _state.update { it.copy(isRunning = true) }

        startAppBlocking()

        timerJob = viewModelScope.launch {
            while (_state.value.timeRemaining > 0 && _state.value.isRunning) {
                delay(1000L)
                _state.update { it.copy(timeRemaining = it.timeRemaining - 1) }
            }

            if (_state.value.timeRemaining == 0) {
                onTimerComplete()
            }
        }
    }

    /**
     * Cancel session - kurangi points
     */
    fun cancelSession() {
        timerJob?.cancel()

        stopAppBlocking()

        // Kurangi points
        viewModelScope.launch {
            val result = focumonRepository.deductPoints()
            result.fold(
                onSuccess = { pointsLost ->
                    Log.d(TAG, "❌ Session cancelled - Points lost: $pointsLost")
                    _state.update {
                        it.copy(
                            isRunning = false,
                            isCancelled = true,
                            isBlockingActive = false,
                            pointsLost = pointsLost
                        )
                    }
                },
                onFailure = { error ->
                    Log.e(TAG, "Failed to deduct points", error)
                    _state.update {
                        it.copy(
                            isRunning = false,
                            isCancelled = true,
                            isBlockingActive = false,
                            pointsLost = Focumon.CANCEL_PENALTY
                        )
                    }
                }
            )
        }
    }

    /**
     * Timer complete - tambah points dan simpan session
     */
    private fun onTimerComplete() {
        stopAppBlocking()

        val durationSeconds = _state.value.initialTime

        viewModelScope.launch {
            // 1. Simpan session ke Firebase
            val sessionResult = focusSessionRepository.saveCompletedSession(durationSeconds, sessionTag)
            sessionResult.fold(
                onSuccess = { session ->
                    Log.d(TAG, "✅ Session saved to Firebase: ${session.id}")
                },
                onFailure = { error ->
                    Log.e(TAG, "❌ Failed to save session", error)
                }
            )

            // 2. Tambah points ke Focumon
            val pointsResult = focumonRepository.addPoints(durationSeconds)
            pointsResult.fold(
                onSuccess = { (pointsEarned, didLevelUp) ->
                    Log.d(TAG, "✅ Points earned: $pointsEarned, Level up: $didLevelUp")
                    _state.update {
                        it.copy(
                            isRunning = false,
                            isCompleted = true,
                            isBlockingActive = false,
                            pointsEarned = pointsEarned,
                            didLevelUp = didLevelUp
                        )
                    }
                },
                onFailure = { error ->
                    Log.e(TAG, "❌ Failed to add points", error)
                    val fallbackPoints = Focumon.calculatePoints(durationSeconds)
                    _state.update {
                        it.copy(
                            isRunning = false,
                            isCompleted = true,
                            isBlockingActive = false,
                            pointsEarned = fallbackPoints,
                            didLevelUp = false
                        )
                    }
                }
            )
        }
    }

    private fun startAppBlocking() {
        appContext?.let { context ->
            if (blockedPackages.isNotEmpty() && canStartBlocking(context)) {
                AppBlockerManager.startBlocking(context, blockedPackages)
                _state.update { it.copy(isBlockingActive = true) }
            }
        }
    }

    private fun stopAppBlocking() {
        appContext?.let { context ->
            AppBlockerManager.stopBlocking(context)
            _state.update { it.copy(isBlockingActive = false) }
        }
    }

    /**
     * Clear result state - dipanggil setelah navigate dari Success/Failed screen
     */
    fun clearResultState() {
        _state.update {
            it.copy(
                isCompleted = false,
                isCancelled = false,
                pointsEarned = 0,
                pointsLost = 0,
                didLevelUp = false
            )
        }
        Log.d(TAG, "Result state cleared")
    }

    /**
     * Get points earned (untuk pass ke Success screen)
     */
    fun getPointsEarned(): Int = _state.value.pointsEarned

    /**
     * Get points lost (untuk pass ke Failed screen)
     */
    fun getPointsLost(): Int = _state.value.pointsLost

    /**
     * Check if level up occurred
     */
    fun didLevelUp(): Boolean = _state.value.didLevelUp

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        stopAppBlocking()
    }
}