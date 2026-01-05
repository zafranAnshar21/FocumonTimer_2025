package com.example.focumontimer.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/**
 * Data model untuk Focus Session
 * Disimpan di Firestore: users/{userId}/focusSessions/{sessionId}
 */
data class FocusSession(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val durationSeconds: Int = 0,          // Durasi dalam detik
    val date: String = "",                  // Format: "2024-12-18"
    val dayOfWeek: String = "",             // "Mon", "Tue", dll
    val tag: String = "Work",               // Tag: "Work", "Study", atau custom
    val isCompleted: Boolean = false,
    @ServerTimestamp
    val completedAt: Timestamp? = null
) {
    // Convert ke Map untuk Firestore
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "durationSeconds" to durationSeconds,
            "date" to date,
            "dayOfWeek" to dayOfWeek,
            "tag" to tag,
            "isCompleted" to isCompleted,
            "completedAt" to completedAt
        )
    }

    companion object {
        // Create dari Map (Firestore document)
        fun fromMap(id: String, map: Map<String, Any?>): FocusSession {
            return FocusSession(
                id = id,
                userId = map["userId"] as? String ?: "",
                durationSeconds = (map["durationSeconds"] as? Long)?.toInt() ?: 0,
                date = map["date"] as? String ?: "",
                dayOfWeek = map["dayOfWeek"] as? String ?: "",
                tag = map["tag"] as? String ?: "Work",
                isCompleted = map["isCompleted"] as? Boolean ?: false,
                completedAt = map["completedAt"] as? Timestamp
            )
        }
    }
}

/**
 * Data untuk statistik harian (untuk bar chart)
 */
data class DailyFocusStats(
    val date: String,           // "2024-12-18"
    val dayOfWeek: String,      // "Mon", "Tue", dll
    val totalSeconds: Int,      // Total detik fokus hari itu
    val sessionCount: Int       // Jumlah session hari itu
) {
    val totalHours: Float
        get() = totalSeconds / 3600f
}