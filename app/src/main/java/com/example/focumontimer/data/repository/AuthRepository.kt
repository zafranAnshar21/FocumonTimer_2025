package com.example.focumontimer.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository untuk Firebase Authentication
 * Menangani login, register, logout, dan status user
 */
class AuthRepository {

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    private val TAG = "AuthRepository"

    /**
     * Get current logged in user
     */
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    /**
     * Check if user is logged in
     */
    val isLoggedIn: Boolean
        get() = currentUser != null

    /**
     * Observe auth state changes
     */
    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(authStateListener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(authStateListener)
        }
    }

    /**
     * Register new user with email and password
     * @return Result with FirebaseUser on success, or exception on failure
     */
    suspend fun register(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Registration failed: User is null"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Login with email and password
     * @return Result with FirebaseUser on success, or exception on failure
     */
    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            result.user?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Login failed: User is null"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Logout current user
     */
    fun logout() {
        firebaseAuth.signOut()
    }

    /**
     * Send password reset email
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get user display name
     * Priority:
     * 1. Firebase displayName (jika ada)
     * 2. Bagian sebelum @ dari email (test4@gmail.com -> test4)
     * 3. Fallback ke "User"
     */
    fun getUserDisplayName(): String {
        val user = currentUser

        if (user == null) {
            Log.d(TAG, "getUserDisplayName: No user logged in")
            return "User"
        }

        // 1. Cek displayName dari Firebase
        val displayName = user.displayName
        if (!displayName.isNullOrBlank()) {
            Log.d(TAG, "getUserDisplayName: Using displayName = $displayName")
            return displayName
        }

        // 2. Ambil dari email (sebelum @)
        val email = user.email
        if (!email.isNullOrBlank()) {
            val nameFromEmail = email.substringBefore("@")
            Log.d(TAG, "getUserDisplayName: Using email prefix = $nameFromEmail")
            return nameFromEmail
        }

        // 3. Fallback
        Log.d(TAG, "getUserDisplayName: Fallback to User")
        return "User"
    }
}