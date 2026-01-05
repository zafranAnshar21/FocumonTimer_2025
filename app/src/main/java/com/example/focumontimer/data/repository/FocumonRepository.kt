package com.example.focumontimer.data.repository

import android.util.Log
import com.example.focumontimer.data.model.Focumon
import com.example.focumontimer.data.model.fromMap
import com.example.focumontimer.data.model.toMap
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository untuk Focumon dengan Firebase Firestore
 */
class FocumonRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val TAG = "FocumonRepository"

    private val _focumon = MutableStateFlow(Focumon())
    val focumon: StateFlow<Focumon> = _focumon.asStateFlow()

    // Cache untuk level up detection
    private var previousLevel = 1

    init {
        // Load focumon data saat init
        loadFocumonData()
    }

    /**
     * Get Firestore document reference untuk focumon
     */
    private fun getFocumonDocument() = auth.currentUser?.let { user ->
        firestore.collection("users").document(user.uid)
    }

    /**
     * Load focumon data dari Firestore
     */
    private fun loadFocumonData() {
        auth.currentUser?.let { user ->
            getFocumonDocument()?.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening to focumon data", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val focumonData = snapshot.data?.get("focumon") as? Map<String, Any?>
                    if (focumonData != null) {
                        val focumon = Focumon.fromMap(focumonData)
                        previousLevel = _focumon.value.level
                        _focumon.value = focumon
                        Log.d(TAG, "✅ Focumon loaded: Level ${focumon.level}, Points ${focumon.currentPoints}/${focumon.maxPointsForLevel}")
                    }
                } else {
                    // Create default focumon if not exists
                    initializeFocumon()
                }
            }
        }
    }

    /**
     * Initialize focumon untuk user baru
     */
    private fun initializeFocumon() {
        val defaultFocumon = Focumon()
        getFocumonDocument()?.set(
            mapOf("focumon" to defaultFocumon.toMap()),
            SetOptions.merge()
        )?.addOnSuccessListener {
            Log.d(TAG, "✅ Default focumon created")
            _focumon.value = defaultFocumon
        }?.addOnFailureListener { e ->
            Log.e(TAG, "❌ Failed to create default focumon", e)
        }
    }

    /**
     * Tambah points setelah menyelesaikan session
     * @return Pair<pointsEarned, didLevelUp>
     */
    suspend fun addPoints(durationSeconds: Int): Result<Pair<Int, Boolean>> {
        val pointsEarned = Focumon.calculatePoints(durationSeconds)

        return try {
            val currentFocumon = _focumon.value
            var newPoints = currentFocumon.currentPoints + pointsEarned
            var newLevel = currentFocumon.level
            var newTotalPoints = currentFocumon.totalPoints + pointsEarned
            var didLevelUp = false

            // Check level up
            val maxPoints = newLevel * 10
            if (newPoints >= maxPoints && newLevel < 3) {
                newPoints -= maxPoints
                newLevel++
                didLevelUp = true
                Log.d(TAG, "🎉 LEVEL UP! Now level $newLevel")
            }

            // Cap points at max for level 3
            if (newLevel >= 3 && newPoints > 30) {
                newPoints = 30
            }

            val updatedFocumon = currentFocumon.copy(
                level = newLevel,
                currentPoints = newPoints,
                totalPoints = newTotalPoints
            )

            // Save to Firestore
            getFocumonDocument()?.set(
                mapOf("focumon" to updatedFocumon.toMap()),
                SetOptions.merge()
            )?.await()

            _focumon.value = updatedFocumon

            Log.d(TAG, "✅ Points added: +$pointsEarned, Total: $newPoints/${newLevel * 10}, Level: $newLevel")

            Result.success(Pair(pointsEarned, didLevelUp))
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to add points", e)
            Result.failure(e)
        }
    }

    /**
     * Kurangi points saat cancel session
     * @return pointsLost (always 3)
     */
    suspend fun deductPoints(): Result<Int> {
        val pointsLost = Focumon.CANCEL_PENALTY

        return try {
            val currentFocumon = _focumon.value
            var newPoints = (currentFocumon.currentPoints - pointsLost).coerceAtLeast(0)
            var newLevel = currentFocumon.level

            // Check level down (jika points jadi negatif di level > 1)
            // Untuk simplicity, kita tidak level down, hanya cap di 0

            val updatedFocumon = currentFocumon.copy(
                currentPoints = newPoints
            )

            // Save to Firestore
            getFocumonDocument()?.set(
                mapOf("focumon" to updatedFocumon.toMap()),
                SetOptions.merge()
            )?.await()

            _focumon.value = updatedFocumon

            Log.d(TAG, "✅ Points deducted: -$pointsLost, Remaining: $newPoints")

            Result.success(pointsLost)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to deduct points", e)
            Result.failure(e)
        }
    }

    /**
     * Get current focumon
     */
    fun getCurrentFocumon(): Focumon = _focumon.value

    /**
     * Observe focumon changes as Flow
     */
    fun observeFocumon(): Flow<Focumon> = callbackFlow {
        val listener = getFocumonDocument()?.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Error observing focumon", error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val focumonData = snapshot.data?.get("focumon") as? Map<String, Any?>
                if (focumonData != null) {
                    val focumon = Focumon.fromMap(focumonData)
                    trySend(focumon)
                }
            }
        }

        awaitClose { listener?.remove() }
    }

    // Legacy methods for compatibility
    fun addExperience(exp: Int) {
        // Deprecated - use addPoints instead
    }
}