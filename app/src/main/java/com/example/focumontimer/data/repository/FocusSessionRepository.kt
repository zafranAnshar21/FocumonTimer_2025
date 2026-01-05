package com.example.focumontimer.data.repository

import android.util.Log
import com.example.focumontimer.data.model.DailyFocusStats
import com.example.focumontimer.data.model.FocusSession
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Repository untuk Focus Session dengan Firebase Firestore
 */
class FocusSessionRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val TAG = "FocusSessionRepo"

    // Reference ke collection focusSessions untuk current user
    private fun getSessionsCollection() = auth.currentUser?.let { user ->
        firestore.collection("users").document(user.uid).collection("focusSessions")
    }

    /**
     * Simpan completed session ke Firestore dengan tag
     * Dipanggil saat timer selesai (bukan cancel)
     */
    suspend fun saveCompletedSession(durationSeconds: Int, tag: String = "Work"): Result<FocusSession> {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            Log.e(TAG, "User not logged in!")
            return Result.failure(Exception("User not logged in"))
        }

        return try {
            val now = Date()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dayFormat = SimpleDateFormat("EEE", Locale.ENGLISH)

            val sessionData = hashMapOf(
                "userId" to userId,
                "durationSeconds" to durationSeconds,
                "date" to dateFormat.format(now),
                "dayOfWeek" to dayFormat.format(now),
                "tag" to tag,
                "isCompleted" to true,
                "completedAt" to Timestamp.now()
            )

            Log.d(TAG, "Saving session: duration=${durationSeconds}s, tag=$tag")

            val docRef = getSessionsCollection()?.add(sessionData)?.await()

            if (docRef != null) {
                Log.d(TAG, "✅ Session saved successfully: ${docRef.id}")
                val session = FocusSession(
                    id = docRef.id,
                    userId = userId,
                    durationSeconds = durationSeconds,
                    date = dateFormat.format(now),
                    dayOfWeek = dayFormat.format(now),
                    tag = tag,
                    isCompleted = true,
                    completedAt = Timestamp.now()
                )
                Result.success(session)
            } else {
                Log.e(TAG, "❌ Failed to save session - docRef is null")
                Result.failure(Exception("Failed to save session"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error saving session", e)
            Result.failure(e)
        }
    }

    /**
     * Get semua sessions untuk current user
     */
    suspend fun getAllSessions(): Result<List<FocusSession>> {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            Log.e(TAG, "User not logged in!")
            return Result.failure(Exception("User not logged in"))
        }

        return try {
            Log.d(TAG, "Fetching all sessions for user: $userId")

            val snapshot = getSessionsCollection()
                ?.whereEqualTo("isCompleted", true)
                ?.get()
                ?.await()

            val sessions = snapshot?.documents?.mapNotNull { doc ->
                try {
                    val data = doc.data
                    if (data != null) {
                        FocusSession(
                            id = doc.id,
                            userId = data["userId"] as? String ?: "",
                            durationSeconds = (data["durationSeconds"] as? Long)?.toInt() ?: 0,
                            date = data["date"] as? String ?: "",
                            dayOfWeek = data["dayOfWeek"] as? String ?: "",
                            tag = data["tag"] as? String ?: "Work",
                            isCompleted = data["isCompleted"] as? Boolean ?: false,
                            completedAt = data["completedAt"] as? Timestamp
                        )
                    } else null
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing document ${doc.id}", e)
                    null
                }
            } ?: emptyList()

            Log.d(TAG, "✅ Fetched ${sessions.size} sessions")

            Result.success(sessions)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error getting sessions", e)
            Result.failure(e)
        }
    }

    /**
     * Get total focus hours (semua waktu)
     */
    suspend fun getTotalFocusHours(): Result<Float> {
        return try {
            val result = getAllSessions()
            result.fold(
                onSuccess = { sessions ->
                    val totalSeconds = sessions.sumOf { it.durationSeconds }
                    val totalHours = totalSeconds / 3600f
                    Log.d(TAG, "Total focus: ${totalSeconds}s = ${totalHours}h")
                    Result.success(totalHours)
                },
                onFailure = {
                    Log.e(TAG, "Failed to get total hours", it)
                    Result.failure(it)
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error in getTotalFocusHours", e)
            Result.failure(e)
        }
    }

    /**
     * Get total sessions count (semua waktu)
     */
    suspend fun getTotalSessionsCount(): Result<Int> {
        return try {
            val result = getAllSessions()
            result.fold(
                onSuccess = { sessions ->
                    Log.d(TAG, "Total sessions count: ${sessions.size}")
                    Result.success(sessions.size)
                },
                onFailure = {
                    Log.e(TAG, "Failed to get sessions count", it)
                    Result.failure(it)
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error in getTotalSessionsCount", e)
            Result.failure(e)
        }
    }

    /**
     * Get focus stats untuk 7 hari terakhir (untuk bar chart)
     */
    suspend fun getWeeklyFocusStats(): Result<List<DailyFocusStats>> {
        return try {
            val calendar = Calendar.getInstance()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dayFormat = SimpleDateFormat("EEE", Locale.ENGLISH)

            // Generate 7 hari terakhir
            val last7Days = mutableListOf<Pair<String, String>>()
            for (i in 6 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = dateFormat.format(calendar.time)
                val day = dayFormat.format(calendar.time)
                last7Days.add(Pair(date, day))
            }

            val sessionsResult = getAllSessions()

            sessionsResult.fold(
                onSuccess = { sessions ->
                    val sessionsByDate = sessions.groupBy { it.date }

                    val weeklyStats = last7Days.map { (date, dayOfWeek) ->
                        val daySessions = sessionsByDate[date] ?: emptyList()
                        val totalSecs = daySessions.sumOf { it.durationSeconds }

                        DailyFocusStats(
                            date = date,
                            dayOfWeek = dayOfWeek,
                            totalSeconds = totalSecs,
                            sessionCount = daySessions.size
                        )
                    }

                    Result.success(weeklyStats)
                },
                onFailure = { Result.failure(it) }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting weekly stats", e)
            Result.failure(e)
        }
    }

    // Legacy methods
    fun createSession(userId: String, focusDuration: Int, restDuration: Int, cycles: Int) {}
    fun startSession() {}
    fun pauseSession() {}
    fun resumeSession() {}
    fun cancelSession() {}
    fun completeSession() {}
}