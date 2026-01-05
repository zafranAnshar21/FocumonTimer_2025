package com.example.focumontimer.receiver



import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Receiver untuk handle BOOT_COMPLETED
 * Jika ada focus session yang masih aktif saat HP direstart,
 * bisa di-handle di sini untuk restart blocking service
 *
 * Note: Untuk saat ini, kita tidak auto-restart blocking setelah reboot
 * karena timer state akan hilang. User perlu start session baru.
 */
class BootReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {

            Log.d(TAG, "Boot completed received")

            // Untuk saat ini, tidak auto-restart blocking
            // karena timer state tidak di-persist

            // TODO: Jika nanti implement persistence dengan Room/Firebase,
            // bisa cek apakah ada session yang belum selesai dan restart blocking

            /*
            // Contoh jika mau auto-restart:
            val sharedPrefs = context.getSharedPreferences("focumon_prefs", Context.MODE_PRIVATE)
            val isSessionActive = sharedPrefs.getBoolean("is_session_active", false)

            if (isSessionActive) {
                val blockedPackages = sharedPrefs.getStringSet("blocked_packages", emptySet())?.toList() ?: emptyList()

                if (blockedPackages.isNotEmpty()) {
                    AppBlockerManager.startBlocking(context, blockedPackages)
                }
            }
            */
        }
    }
}