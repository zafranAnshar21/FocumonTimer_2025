package com.example.focumontimer.data.model

/**
 * Data model untuk Focumon dengan level system
 * Disimpan di Firestore: users/{userId}/focumon
 */
data class Focumon(
    val name: String = "Focumon",
    val level: Int = 1,
    val currentPoints: Int = 0,
    val totalPoints: Int = 0
) {
    /**
     * Mendapatkan max points berdasarkan level
     * Level 1: 10 points
     * Level 2: 20 points
     * Level 3: 30 points
     */
    val maxPointsForLevel: Int
        get() = level * 10

    /**
     * Progress untuk progress bar (0.0 - 1.0)
     */
    val progress: Float
        get() = (currentPoints.toFloat() / maxPointsForLevel).coerceIn(0f, 1f)

    /**
     * Cek apakah bisa level up
     */
    val canLevelUp: Boolean
        get() = currentPoints >= maxPointsForLevel && level < 3

    /**
     * Cek apakah sudah max level
     */
    val isMaxLevel: Boolean
        get() = level >= 3

    /**
     * Mendapatkan nama drawable berdasarkan level
     */
    val drawableName: String
        get() = when (level) {
            1 -> "focumon_grow1"
            2 -> "focumon_grow2"
            3 -> "focumon_grow3"
            else -> "focumon_grow1"
        }

    companion object {
        /**
         * Hitung points berdasarkan durasi
         * 5 detik (testing) = 10 points
         * 1-5 menit = 1 point
         * 6-10 menit = 2 points
         * 11-15 menit = 3 points
         * dst...
         */
        fun calculatePoints(durationSeconds: Int): Int {
            // Special case: 5 detik testing mode = 10 points
            if (durationSeconds == 5) {
                return 10
            }

            // Convert ke menit
            val minutes = durationSeconds / 60

            // Hitung points: setiap 5 menit = 1 point
            // 1-5 min = 1, 6-10 = 2, 11-15 = 3, dst
            return if (minutes <= 0) {
                0
            } else {
                ((minutes - 1) / 5) + 1
            }
        }

        /**
         * Points penalty saat cancel session
         */
        const val CANCEL_PENALTY = 3
    }
}

/**
 * Data untuk Firestore
 */
fun Focumon.toMap(): Map<String, Any> {
    return mapOf(
        "name" to name,
        "level" to level,
        "currentPoints" to currentPoints,
        "totalPoints" to totalPoints
    )
}

fun Focumon.Companion.fromMap(map: Map<String, Any?>): Focumon {
    return Focumon(
        name = map["name"] as? String ?: "Focumon",
        level = (map["level"] as? Long)?.toInt() ?: 1,
        currentPoints = (map["currentPoints"] as? Long)?.toInt() ?: 0,
        totalPoints = (map["totalPoints"] as? Long)?.toInt() ?: 0
    )
}