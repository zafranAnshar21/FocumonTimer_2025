package com.example.focumontimer.utils



import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.focumontimer.service.AppBlockerService

/**
 * Manager untuk mengontrol App Blocker Service
 * Digunakan untuk start/stop blocking dari ViewModel
 */
object AppBlockerManager {

    private var blockedPackages: List<String> = emptyList()
    private var isBlocking: Boolean = false

    /**
     * Start blocking apps
     * @param context Application context
     * @param packages List of package names to block
     */
    fun startBlocking(context: Context, packages: List<String>) {
        if (packages.isEmpty()) return

        blockedPackages = packages
        isBlocking = true

        val intent = Intent(context, AppBlockerService::class.java).apply {
            action = AppBlockerService.ACTION_START_BLOCKING
            putStringArrayListExtra(AppBlockerService.EXTRA_BLOCKED_PACKAGES, ArrayList(packages))
        }

        // Start foreground service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    /**
     * Stop blocking apps
     * @param context Application context
     */
    fun stopBlocking(context: Context) {
        isBlocking = false
        blockedPackages = emptyList()

        val intent = Intent(context, AppBlockerService::class.java).apply {
            action = AppBlockerService.ACTION_STOP_BLOCKING
        }
        context.startService(intent)
    }

    /**
     * Pause blocking (saat timer di-pause)
     * Note: Berdasarkan requirement, blocking TETAP aktif saat pause
     * Fungsi ini disediakan untuk future use jika requirement berubah
     */
    fun pauseBlocking(context: Context) {
        // Berdasarkan requirement: "sekalipun timer nya di pause juga tidak bisa"
        // Jadi pause tidak menghentikan blocking
        // Fungsi ini tidak melakukan apa-apa
    }

    /**
     * Resume blocking (saat timer di-resume)
     */
    fun resumeBlocking(context: Context) {
        // Blocking tetap aktif, tidak perlu action
    }

    /**
     * Check if blocking is currently active
     */
    fun isBlockingActive(): Boolean = isBlocking

    /**
     * Get current blocked packages
     */
    fun getBlockedPackages(): List<String> = blockedPackages

    /**
     * Update blocked packages while service is running
     */
    fun updateBlockedPackages(context: Context, packages: List<String>) {
        if (!isBlocking) return

        blockedPackages = packages

        val intent = Intent(context, AppBlockerService::class.java).apply {
            action = AppBlockerService.ACTION_UPDATE_PACKAGES
            putStringArrayListExtra(AppBlockerService.EXTRA_BLOCKED_PACKAGES, ArrayList(packages))
        }
        context.startService(intent)
    }
}