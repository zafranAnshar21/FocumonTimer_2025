package com.example.focumontimer.data.repository



import com.example.focumontimer.data.model.Achievement
import com.example.focumontimer.data.model.Achievements
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class AchievementRepository {

    private val _achievements = MutableStateFlow<List<Achievement>>(Achievements.all)
    val achievements: Flow<List<Achievement>> = _achievements.asStateFlow()

    fun getUnlockedAchievements(): Flow<List<Achievement>> {
        return _achievements.map { list ->
            list.filter { it.isUnlocked }
        }
    }

    fun getLockedAchievements(): Flow<List<Achievement>> {
        return _achievements.map { list ->
            list.filter { !it.isUnlocked }
        }
    }

    fun updateProgress(achievementId: String, progress: Int) {
        _achievements.value = _achievements.value.map { achievement ->
            if (achievement.id == achievementId) {
                val newProgress = progress.coerceAtMost(achievement.requirement)
                val isUnlocked = newProgress >= achievement.requirement
                achievement.copy(
                    currentProgress = newProgress,
                    isUnlocked = isUnlocked,
                    unlockedAt = if (isUnlocked && achievement.unlockedAt == null) {
                        System.currentTimeMillis()
                    } else {
                        achievement.unlockedAt
                    }
                )
            } else {
                achievement
            }
        }
    }

    fun checkAndUpdateAchievements(
        totalSessions: Int,
        totalFocusHours: Float,
        currentStreak: Int,
        focumonLevel: Int
    ) {
        // Update Focus Master
        updateProgress(Achievements.FOCUS_MASTER.id, totalSessions)

        // Update Time Sultan
        updateProgress(Achievements.TIME_SULTAN.id, totalFocusHours.toInt())

        // Update Streak Warrior
        updateProgress(Achievements.STREAK_WARRIOR.id, currentStreak)

        // Update Level Up
        updateProgress(Achievements.LEVEL_UP.id, focumonLevel)
    }

    fun getAchievementProgress(achievementId: String): Float {
        val achievement = _achievements.value.find { it.id == achievementId }
        return achievement?.let {
            it.currentProgress.toFloat() / it.requirement.toFloat()
        } ?: 0f
    }

    fun getAllAchievements(): List<Achievement> = _achievements.value
}