package com.example.focumontimer.presentation.timer.focus

import androidx.lifecycle.ViewModel
import com.example.focumontimer.data.repository.FocusSessionRepository
import com.example.focumontimer.presentation.home.FocusMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FocusTimerViewModel(
    private val focusSessionRepository: FocusSessionRepository = FocusSessionRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(FocusTimerState())
    val state: StateFlow<FocusTimerState> = _state.asStateFlow()

    /**
     * Set focus mode dan update distraction apps sesuai mode
     */
    fun setFocusMode(mode: FocusMode) {
        _state.update { state ->
            state.copy(
                focusMode = mode,
                distractionApps = getDefaultDistractionApps(mode).map { app ->
                    when (mode) {
                        FocusMode.STRICT -> app.copy(
                            isBlocked = true,
                            isToggleEnabled = false
                        )
                        FocusMode.BLACKLIST -> app.copy(
                            isToggleEnabled = true
                        )
                    }
                }
            )
        }
    }

    /**
     * Set focus duration dari Customize Timer (dalam detik)
     */
    fun setFocusDurationSeconds(seconds: Int) {
        _state.update {
            it.copy(
                focusDurationSeconds = seconds,
                focusDuration = if (seconds < 60) 1 else seconds / 60
            )
        }
    }

    /**
     * Set selected tag dari Customize Timer
     */
    fun setSelectedTag(tag: String) {
        _state.update { it.copy(selectedTag = tag) }
    }

    fun setFocusDuration(minutes: Int) {
        _state.update {
            it.copy(
                focusDuration = minutes,
                focusDurationSeconds = minutes * 60
            )
        }
    }

    fun setRestDuration(minutes: Int) {
        _state.update { it.copy(restDuration = minutes) }
    }

    fun setCycles(cycles: Int) {
        _state.update { it.copy(cycles = cycles) }
    }

    fun toggleCustomize(enabled: Boolean) {
        _state.update { it.copy(isCustomizeEnabled = enabled) }
    }

    /**
     * Toggle block status untuk app tertentu (hanya BLACKLIST mode)
     */
    fun toggleAppBlock(appName: String) {
        if (_state.value.focusMode != FocusMode.BLACKLIST) {
            return
        }

        _state.update { state ->
            state.copy(
                distractionApps = state.distractionApps.map { app ->
                    if (app.name == appName && app.isToggleEnabled) {
                        app.copy(isBlocked = !app.isBlocked)
                    } else {
                        app
                    }
                }
            )
        }
    }

    fun getBlockedApps(): List<DistractionApp> {
        return _state.value.distractionApps.filter { it.isBlocked }
    }

    fun getBlockedPackages(): List<String> {
        return getBlockedApps().map { it.packageName }
    }

    /**
     * Get focus duration in seconds
     */
    fun getFocusDurationSeconds(): Int {
        return _state.value.focusDurationSeconds
    }

    /**
     * Get selected tag
     */
    fun getSelectedTag(): String {
        return _state.value.selectedTag
    }

    fun prepareSession(): Int {
        return _state.value.focusDurationSeconds
    }

    fun applyPreset(focusDuration: Int, restDuration: Int, cycles: Int) {
        _state.update {
            it.copy(
                focusDuration = focusDuration,
                focusDurationSeconds = focusDuration * 60,
                restDuration = restDuration,
                cycles = cycles
            )
        }
    }
}