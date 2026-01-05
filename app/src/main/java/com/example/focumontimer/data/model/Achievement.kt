package com.example.focumontimer.data.model



data class Achievement(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val iconType: AchievementIcon = AchievementIcon.BADGE,
    val requirement: Int = 0, // jumlah yang dibutuhkan
    val currentProgress: Int = 0,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null
)

enum class AchievementIcon {
    BADGE,
    TROPHY,
    STAR,
    CROWN,
    FIRE
}

// Predefined achievements
object Achievements {
    val FOCUS_MASTER = Achievement(
        id = "focus_master",
        title = "Focus Master",
        description = "Completed 20 Focus Sessions",
        iconType = AchievementIcon.BADGE,
        requirement = 20
    )

    val TIME_SULTAN = Achievement(
        id = "time_sultan",
        title = "Time Sultan",
        description = "Reached 10 hours of focus time",
        iconType = AchievementIcon.CROWN,
        requirement = 10
    )

    val STREAK_WARRIOR = Achievement(
        id = "streak_warrior",
        title = "Streak Warrior",
        description = "7 days focus streak",
        iconType = AchievementIcon.FIRE,
        requirement = 7
    )

    val LEVEL_UP = Achievement(
        id = "level_up",
        title = "Level Up!",
        description = "Reach Focumon Level 5",
        iconType = AchievementIcon.STAR,
        requirement = 5
    )

    val all = listOf(FOCUS_MASTER, TIME_SULTAN, STREAK_WARRIOR, LEVEL_UP)
}