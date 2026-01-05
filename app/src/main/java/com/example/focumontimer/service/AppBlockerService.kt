package com.example.focumontimer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.focumontimer.MainActivity
import com.example.focumontimer.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Foreground Service untuk monitoring aplikasi yang aktif
 * dan menampilkan overlay blocker jika user membuka app yang diblokir
 */
class AppBlockerService : Service() {

    companion object {
        const val ACTION_START_BLOCKING = "com.example.focumontimer.START_BLOCKING"
        const val ACTION_STOP_BLOCKING = "com.example.focumontimer.STOP_BLOCKING"
        const val ACTION_UPDATE_PACKAGES = "com.example.focumontimer.UPDATE_PACKAGES"
        const val EXTRA_BLOCKED_PACKAGES = "blocked_packages"

        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "focumon_blocker_channel"
        private const val CHECK_INTERVAL = 1000L // Check setiap 1 detik (lebih stabil)

        private const val TAG = "AppBlockerService"

        // Flag untuk track status service
        @Volatile
        var isServiceRunning = false
            private set
    }

    private var blockedPackages: MutableSet<String> = mutableSetOf()
    private var monitoringJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private var usageStatsManager: UsageStatsManager? = null
    private var lastDetectedApp: String? = null

    override fun onCreate() {
        super.onCreate()
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
        createNotificationChannel()
        Log.d(TAG, "AppBlockerService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand: action = ${intent?.action}")

        when (intent?.action) {
            ACTION_START_BLOCKING -> {
                val packages = intent.getStringArrayListExtra(EXTRA_BLOCKED_PACKAGES) ?: emptyList()
                blockedPackages.clear()
                blockedPackages.addAll(packages)
                startBlocking()
            }
            ACTION_STOP_BLOCKING -> {
                stopBlocking()
                return START_NOT_STICKY
            }
            ACTION_UPDATE_PACKAGES -> {
                val packages = intent.getStringArrayListExtra(EXTRA_BLOCKED_PACKAGES) ?: emptyList()
                blockedPackages.clear()
                blockedPackages.addAll(packages)
                Log.d(TAG, "Updated blocked packages: $blockedPackages")
            }
            else -> {
                // No action specified, stop service
                Log.d(TAG, "No action specified, stopping service")
                stopBlocking()
                return START_NOT_STICKY
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startBlocking() {
        if (isServiceRunning) {
            Log.d(TAG, "Service already running, just updating")
            return
        }

        // Start as foreground service
        try {
            startForeground(NOTIFICATION_ID, createNotification())
            isServiceRunning = true
        } catch (e: Exception) {
            Log.e(TAG, "Error starting foreground service", e)
            stopSelf()
            return
        }

        // Start monitoring
        startMonitoring()

        Log.d(TAG, "App blocking started. Blocked packages: $blockedPackages")
    }

    private fun stopBlocking() {
        Log.d(TAG, "Stopping app blocking...")

        isServiceRunning = false

        // Stop monitoring
        monitoringJob?.cancel()
        monitoringJob = null

        // Hide overlay
        hideBlockingOverlay()

        // Stop foreground service
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping foreground", e)
        }

        stopSelf()

        Log.d(TAG, "App blocking stopped")
    }

    private fun startMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = serviceScope.launch {
            while (isActive && isServiceRunning) {
                try {
                    val currentApp = getCurrentForegroundApp()

                    // Skip jika app yang sama dengan sebelumnya (optimization)
                    if (currentApp != lastDetectedApp) {
                        lastDetectedApp = currentApp
                        Log.d(TAG, "Current foreground app: $currentApp")
                    }

                    if (currentApp != null &&
                        blockedPackages.contains(currentApp) &&
                        currentApp != packageName) {  // Jangan block diri sendiri

                        // App yang diblokir sedang aktif, tampilkan overlay
                        Log.d(TAG, "Blocked app detected: $currentApp")
                        showBlockingOverlay(currentApp)
                    } else {
                        // App yang aktif tidak diblokir, sembunyikan overlay
                        hideBlockingOverlay()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error monitoring apps", e)
                }

                delay(CHECK_INTERVAL)
            }
        }
    }

    /**
     * Get package name of currently foreground app
     */
    private fun getCurrentForegroundApp(): String? {
        if (usageStatsManager == null) {
            Log.e(TAG, "UsageStatsManager is null")
            return null
        }

        val endTime = System.currentTimeMillis()
        val startTime = endTime - 1000 * 10 // Last 10 seconds

        try {
            val usageEvents = usageStatsManager?.queryEvents(startTime, endTime)
            val event = UsageEvents.Event()
            var lastForegroundApp: String? = null
            var lastEventTime = 0L

            while (usageEvents?.hasNextEvent() == true) {
                usageEvents.getNextEvent(event)

                if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                    event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    if (event.timeStamp > lastEventTime) {
                        lastEventTime = event.timeStamp
                        lastForegroundApp = event.packageName
                    }
                }
            }

            return lastForegroundApp
        } catch (e: Exception) {
            Log.e(TAG, "Error getting foreground app", e)
            return null
        }
    }

    /**
     * Show blocking overlay
     */
    private fun showBlockingOverlay(blockedAppPackage: String) {
        try {
            val intent = Intent(this, BlockingOverlayService::class.java).apply {
                action = BlockingOverlayService.ACTION_SHOW
                putExtra(BlockingOverlayService.EXTRA_BLOCKED_PACKAGE, blockedAppPackage)
            }
            startService(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error showing overlay", e)
        }
    }

    /**
     * Hide blocking overlay
     */
    private fun hideBlockingOverlay() {
        try {
            val intent = Intent(this, BlockingOverlayService::class.java).apply {
                action = BlockingOverlayService.ACTION_HIDE
            }
            startService(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error hiding overlay", e)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Focumon Blocker",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notification for app blocking service"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Focus Mode Active")
            .setContentText("Blocking ${blockedPackages.size} apps")
            .setSmallIcon(android.R.drawable.ic_lock_lock) // Gunakan icon system dulu
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        Log.d(TAG, "AppBlockerService destroyed")
        isServiceRunning = false
        monitoringJob?.cancel()
        serviceScope.cancel()
        hideBlockingOverlay()
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        Log.d(TAG, "Task removed, stopping blocking")
        super.onTaskRemoved(rootIntent)
        // App di-swipe dari recent apps = stop blocking
        stopBlocking()
    }
}