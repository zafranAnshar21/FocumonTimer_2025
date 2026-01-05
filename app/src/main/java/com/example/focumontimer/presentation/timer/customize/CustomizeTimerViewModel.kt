package com.example.focumontimer.presentation.timer.customize

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel untuk Customize Timer Screen
 */
class CustomizeTimerViewModel : ViewModel() {

    private val _state = MutableStateFlow(CustomizeTimerState())
    val state: StateFlow<CustomizeTimerState> = _state.asStateFlow()

    // ==================== DURATION ====================

    /**
     * Pilih durasi dari preset
     */
    fun selectDuration(duration: TimerDuration) {
        _state.update {
            it.copy(
                selectedDuration = duration,
                isCustomDuration = false,
                customDurationMinutes = null
            )
        }
    }

    /**
     * Set custom duration dari time picker (dalam menit)
     */
    fun setCustomDuration(minutes: Int) {
        _state.update {
            it.copy(
                customDurationMinutes = minutes,
                isCustomDuration = true,
                selectedDuration = null
            )
        }
    }

    /**
     * Clear custom duration dan kembali ke preset
     */
    fun clearCustomDuration() {
        _state.update {
            it.copy(
                customDurationMinutes = null,
                isCustomDuration = false,
                selectedDuration = TimerDuration.TWENTY_FIVE_MIN
            )
        }
    }

    // ==================== TAGS ====================

    /**
     * Pilih tag (Work, Study, atau Custom)
     */
    fun selectTag(tag: FocusTag) {
        _state.update { it.copy(selectedTag = tag) }
    }

    /**
     * Show dialog untuk add custom tag
     */
    fun showAddTagDialog() {
        _state.update { it.copy(showAddTagDialog = true) }
    }

    /**
     * Hide add tag dialog
     */
    fun hideAddTagDialog() {
        _state.update { it.copy(showAddTagDialog = false) }
    }

    /**
     * Add custom tag (hanya 1 yang diperbolehkan)
     */
    fun addCustomTag(tagName: String) {
        if (tagName.isNotBlank()) {
            val customTag = FocusTag.Custom(tagName.trim())
            _state.update {
                it.copy(
                    customTagName = tagName.trim(),
                    selectedTag = customTag,
                    showAddTagDialog = false
                )
            }
        }
    }

    /**
     * Delete custom tag
     */
    fun deleteCustomTag() {
        _state.update {
            it.copy(
                customTagName = null,
                // Jika custom tag sedang dipilih, switch ke Work
                selectedTag = if (it.selectedTag is FocusTag.Custom) FocusTag.WORK else it.selectedTag
            )
        }
    }

    // ==================== SAVE ====================

    /**
     * Save preset dan return durasi yang dipilih (dalam detik)
     */
    fun savePreset(): Pair<Int, String> {
        _state.update { it.copy(isSaved = true) }
        val durationSeconds = _state.value.actualDurationSeconds
        val tagName = _state.value.selectedTag.displayName
        return Pair(durationSeconds, tagName)
    }

    /**
     * Get selected duration in seconds
     */
    fun getSelectedDurationSeconds(): Int {
        return _state.value.actualDurationSeconds
    }

    /**
     * Get selected tag name
     */
    fun getSelectedTagName(): String {
        return _state.value.selectedTag.displayName
    }

    /**
     * Reset saved state
     */
    fun resetSavedState() {
        _state.update { it.copy(isSaved = false) }
    }
}