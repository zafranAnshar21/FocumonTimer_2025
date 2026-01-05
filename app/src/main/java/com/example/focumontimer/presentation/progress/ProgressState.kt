package com.example.focumontimer.presentation.progress

import com.example.focumontimer.data.model.DailyFocusStats
import com.example.focumontimer.data.model.Focumon

data class ProgressState(
    val userName: String = "User",
    val motivationalMessage: String = "Keep up the great work!",

    // Focus metrics dari Firebase
    val totalFocusHours: Float = 0f,
    val totalSessions: Int = 0,
    val weeklyFocusData: List<DailyFocusStats> = emptyList(),

    // Focumon data dari Firebase
    val focumon: Focumon = Focumon(),

    // Loading state
    val isLoading: Boolean = true,

    // Level up animation trigger
    val showLevelUpAnimation: Boolean = false,
    val previousLevel: Int = 1
) {
    // Display formatters
    val totalFocusHoursDisplay: String
        get() = if (totalFocusHours < 1) {
            "${(totalFocusHours * 60).toInt()} mins"
        } else {
            "%.1f hours".format(totalFocusHours)
        }

    val totalSessionsDisplay: String
        get() = "$totalSessions sessions"

    // Focumon display properties
    val focumonLevel: Int
        get() = focumon.level

    val currentLikability: Int
        get() = focumon.currentPoints

    val maxLikability: Int
        get() = focumon.maxPointsForLevel

    val likabilityProgress: Float
        get() = focumon.progress
}

// Legacy data class for compatibility
data class DailyFocusData(
    val day: String,
    val hours: Float
)