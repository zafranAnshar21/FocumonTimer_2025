package com.example.focumontimer.presentation.timer.active

data class ActiveTimerState(
    val timeRemaining: Int = 25 * 60,
    val initialTime: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false,
    val isCancelled: Boolean = false,
    val isBlockingActive: Boolean = false,

    // Points earned/lost untuk pass ke Success/Failed screen
    val pointsEarned: Int = 0,
    val pointsLost: Int = 0,
    val didLevelUp: Boolean = false
) {
    val progress: Float
        get() = if (initialTime > 0) {
            (initialTime - timeRemaining).toFloat() / initialTime
        } else 0f

    val timeDisplay: String
        get() {
            val minutes = timeRemaining / 60
            val seconds = timeRemaining % 60
            return "%02d:%02d".format(minutes, seconds)
        }
}