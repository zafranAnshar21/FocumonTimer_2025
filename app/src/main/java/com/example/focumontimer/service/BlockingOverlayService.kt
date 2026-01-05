package com.example.focumontimer.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.example.focumontimer.R
import com.example.focumontimer.utils.InstalledAppsHelper

/**
 * Service untuk menampilkan overlay blocker
 * Overlay ini akan menutupi layar saat user membuka app yang diblokir
 */
class BlockingOverlayService : Service() {

    companion object {
        const val ACTION_SHOW = "com.example.focumontimer.SHOW_OVERLAY"
        const val ACTION_HIDE = "com.example.focumontimer.HIDE_OVERLAY"
        const val EXTRA_BLOCKED_PACKAGE = "blocked_package"

        private const val TAG = "BlockingOverlayService"

        // Flag untuk track status overlay secara global
        @Volatile
        var isOverlayCurrentlyShowing = false
            private set
    }

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var isOverlayShowing = false
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        Log.d(TAG, "BlockingOverlayService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand: action = ${intent?.action}")

        when (intent?.action) {
            ACTION_SHOW -> {
                val blockedPackage = intent.getStringExtra(EXTRA_BLOCKED_PACKAGE) ?: ""
                if (blockedPackage.isNotEmpty()) {
                    mainHandler.post { showOverlay(blockedPackage) }
                }
            }
            ACTION_HIDE -> {
                mainHandler.post { hideOverlay() }
            }
            else -> {
                // Unknown action, hide overlay for safety
                mainHandler.post { hideOverlay() }
            }
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun showOverlay(blockedPackage: String) {
        if (isOverlayShowing) {
            // Update app name if overlay already showing
            updateOverlayContent(blockedPackage)
            return
        }

        try {
            // Create overlay view
            overlayView = createOverlayView(blockedPackage)

            // Setup window params
            val params = createWindowParams()

            // Add view to window
            windowManager?.addView(overlayView, params)
            isOverlayShowing = true
            isOverlayCurrentlyShowing = true

            Log.d(TAG, "Overlay shown for: $blockedPackage")
        } catch (e: Exception) {
            Log.e(TAG, "Error showing overlay", e)
            isOverlayShowing = false
            isOverlayCurrentlyShowing = false
        }
    }

    private fun hideOverlay() {
        if (!isOverlayShowing && overlayView == null) {
            Log.d(TAG, "Overlay already hidden")
            isOverlayCurrentlyShowing = false
            return
        }

        try {
            overlayView?.let { view ->
                windowManager?.removeView(view)
                Log.d(TAG, "Overlay removed from window")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error removing overlay view", e)
        } finally {
            overlayView = null
            isOverlayShowing = false
            isOverlayCurrentlyShowing = false
            Log.d(TAG, "Overlay hidden")
        }
    }

    private fun createOverlayView(blockedPackage: String): View {
        val inflater = LayoutInflater.from(this)
        val view = inflater.inflate(R.layout.overlay_blocked_app, null)

        // Set app name
        val appName = InstalledAppsHelper.getAppName(this, blockedPackage) ?: blockedPackage
        view.findViewById<TextView>(R.id.tvBlockedAppName)?.text = appName

        // Set app icon (optional)
        try {
            val appIcon = InstalledAppsHelper.getAppIcon(this, blockedPackage)
            view.findViewById<ImageView>(R.id.ivBlockedAppIcon)?.setImageDrawable(appIcon)
        } catch (e: Exception) {
            Log.e(TAG, "Error setting app icon", e)
        }

        // Back to Focumon button
        view.findViewById<Button>(R.id.btnBackToFocumon)?.setOnClickListener {
            hideOverlay()  // Hide overlay first
            openFocumonApp()
        }

        return view
    }

    private fun updateOverlayContent(blockedPackage: String) {
        try {
            val appName = InstalledAppsHelper.getAppName(this, blockedPackage) ?: blockedPackage
            overlayView?.findViewById<TextView>(R.id.tvBlockedAppName)?.text = appName

            val appIcon = InstalledAppsHelper.getAppIcon(this, blockedPackage)
            overlayView?.findViewById<ImageView>(R.id.ivBlockedAppIcon)?.setImageDrawable(appIcon)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating overlay content", e)
        }
    }

    private fun createWindowParams(): WindowManager.LayoutParams {
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            // Tambah FLAG_NOT_TOUCHABLE agar bisa interact dengan button
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }
    }

    private fun openFocumonApp() {
        try {
            val intent = packageManager.getLaunchIntentForPackage(packageName)
            intent?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error opening Focumon app", e)
        }
    }

    override fun onDestroy() {
        Log.d(TAG, "BlockingOverlayService destroyed")
        mainHandler.post { hideOverlay() }
        super.onDestroy()
    }
}