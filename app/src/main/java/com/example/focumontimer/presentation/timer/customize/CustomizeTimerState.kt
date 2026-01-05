package com.example.focumontimer.presentation.timer.customize

/**
 * State untuk Customize Timer Screen
 */
data class CustomizeTimerState(
    // Duration
    val selectedDuration: TimerDuration? = TimerDuration.TWENTY_FIVE_MIN,
    val customDurationMinutes: Int? = null,  // Untuk custom time picker
    val isCustomDuration: Boolean = false,   // True jika pakai custom duration

    // Tags
    val selectedTag: FocusTag = FocusTag.WORK,
    val customTagName: String? = null,       // Tag buatan user (max 1)
    val showAddTagDialog: Boolean = false,

    val isSaved: Boolean = false
) {
    // Get actual duration in seconds
    val actualDurationSeconds: Int
        get() = if (isCustomDuration && customDurationMinutes != null) {
            customDurationMinutes * 60
        } else {
            selectedDuration?.seconds ?: (25 * 60)
        }

    // Get duration display string
    val durationDisplay: String
        get() = if (isCustomDuration && customDurationMinutes != null) {
            "$customDurationMinutes mins"
        } else {
            selectedDuration?.displayName ?: "25 mins"
        }

    // Get tag display string
    val tagDisplay: String
        get() = selectedTag.displayName

    // Check if custom tag exists
    val hasCustomTag: Boolean
        get() = customTagName != null
}

/**
 * Pilihan durasi timer preset
 */
enum class TimerDuration(
    val displayName: String,
    val seconds: Int
) {
    FIVE_SECONDS("5 seconds", 5),           // Untuk testing
    FIFTEEN_MIN("15 mins", 15 * 60),
    TWENTY_FIVE_MIN("25 mins", 25 * 60),
    THIRTY_MIN("30 mins", 30 * 60),
    FORTY_FIVE_MIN("45 mins", 45 * 60),
    SIXTY_MIN("60 mins", 60 * 60);

    val minutes: Int get() = seconds / 60
}

/**
 * Focus Tag untuk kategorisasi session
 */
sealed class FocusTag(
    val id: String,
    val displayName: String,
    val isDefault: Boolean
) {
    object WORK : FocusTag("work", "Work", true)
    object STUDY : FocusTag("study", "Study", true)
    data class Custom(val name: String) : FocusTag("custom", name, false)

    companion object {
        fun fromId(id: String, customName: String? = null): FocusTag {
            return when (id) {
                "work" -> WORK
                "study" -> STUDY
                "custom" -> Custom(customName ?: "Custom")
                else -> WORK
            }
        }
    }
}