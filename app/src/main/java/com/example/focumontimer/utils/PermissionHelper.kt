package com.example.focumontimer.utils



import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings

/**
 * Helper untuk mengecek dan meminta permissions khusus
 * yang dibutuhkan untuk app blocking
 */
object PermissionHelper {

    /**
     * Cek apakah Usage Access permission sudah diberikan
     * Permission ini dibutuhkan untuk mendeteksi app yang sedang aktif
     */
    fun hasUsageAccessPermission(context: Context): Boolean {
        return try {
            val appOpsManager = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOpsManager.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOpsManager.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Buka Settings untuk Usage Access permission
     */
    fun openUsageAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    /**
     * Cek apakah Overlay (Display over other apps) permission sudah diberikan
     * Permission ini dibutuhkan untuk menampilkan overlay blocker
     */
    fun hasOverlayPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true // Tidak perlu permission di bawah Android M
        }
    }

    /**
     * Buka Settings untuk Overlay permission
     */
    fun openOverlaySettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            ).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        }
    }

    /**
     * Cek apakah semua permission yang dibutuhkan sudah diberikan
     */
    fun hasAllRequiredPermissions(context: Context): Boolean {
        return hasUsageAccessPermission(context) && hasOverlayPermission(context)
    }

    /**
     * Get list of missing permissions
     */
    fun getMissingPermissions(context: Context): List<String> {
        val missing = mutableListOf<String>()

        if (!hasUsageAccessPermission(context)) {
            missing.add("Usage Access")
        }

        if (!hasOverlayPermission(context)) {
            missing.add("Display Over Other Apps")
        }

        return missing
    }

    /**
     * Open appropriate settings based on missing permission
     */
    fun openNextMissingPermissionSetting(context: Context) {
        when {
            !hasUsageAccessPermission(context) -> openUsageAccessSettings(context)
            !hasOverlayPermission(context) -> openOverlaySettings(context)
        }
    }
}