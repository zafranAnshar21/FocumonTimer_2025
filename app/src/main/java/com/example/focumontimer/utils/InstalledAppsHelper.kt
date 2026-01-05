package com.example.focumontimer.utils



import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build

/**
 * Data class untuk menyimpan info aplikasi
 */
data class InstalledAppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable?,
    val isSystemApp: Boolean
)

/**
 * Helper untuk mendapatkan list aplikasi yang terinstall di device
 */
object InstalledAppsHelper {

    // Package names yang harus di-exclude (system essentials)
    private val excludedPackages = setOf(
        "com.android.systemui",
        "com.android.settings",
        "com.android.phone",
        "com.android.dialer",
        "com.android.contacts",
        "com.android.providers.contacts",
        "com.android.providers.media",
        "com.android.providers.downloads",
        "com.android.launcher",
        "com.android.launcher3",
        "com.google.android.apps.nexuslauncher",
        "com.example.focumontimer"  // Exclude our own app
    )

    /**
     * Get all installed non-system apps
     * @param context Application context
     * @return List of InstalledAppInfo
     */
    fun getInstalledApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        return apps
            .filter { resolveInfo ->
                val packageName = resolveInfo.activityInfo.packageName
                !excludedPackages.contains(packageName)
            }
            .map { resolveInfo ->
                val appInfo = resolveInfo.activityInfo.applicationInfo
                InstalledAppInfo(
                    name = resolveInfo.loadLabel(pm).toString(),
                    packageName = resolveInfo.activityInfo.packageName,
                    icon = try {
                        resolveInfo.loadIcon(pm)
                    } catch (e: Exception) {
                        null
                    },
                    isSystemApp = isSystemApp(appInfo)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }

    /**
     * Get only user-installed apps (non-system)
     */
    fun getUserInstalledApps(context: Context): List<InstalledAppInfo> {
        return getInstalledApps(context).filter { !it.isSystemApp }
    }

    /**
     * Get only system apps that might be distracting
     * (Chrome, YouTube, Gmail, etc.)
     */
    fun getDistractingSystemApps(context: Context): List<InstalledAppInfo> {
        val distractingSystemPackages = setOf(
            "com.android.chrome",
            "com.google.android.youtube",
            "com.google.android.gm",
            "com.google.android.apps.photos",
            "com.google.android.apps.maps",
            "com.google.android.apps.docs",
            "com.android.vending",
            "com.google.android.apps.messaging",
            "com.google.android.calendar"
        )

        return getInstalledApps(context).filter {
            distractingSystemPackages.contains(it.packageName)
        }
    }

    /**
     * Get all potentially distracting apps (user apps + distracting system apps)
     */
    fun getAllDistractingApps(context: Context): List<InstalledAppInfo> {
        val userApps = getUserInstalledApps(context)
        val distractingSystem = getDistractingSystemApps(context)
        return (userApps + distractingSystem).distinctBy { it.packageName }.sortedBy { it.name.lowercase() }
    }

    /**
     * Check if an app is a system app
     */
    private fun isSystemApp(appInfo: ApplicationInfo): Boolean {
        return (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
    }

    /**
     * Get app name by package name
     */
    fun getAppName(context: Context, packageName: String): String? {
        return try {
            val pm = context.packageManager
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            pm.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get app icon by package name
     */
    fun getAppIcon(context: Context, packageName: String): Drawable? {
        return try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Check if app is installed
     */
    fun isAppInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
}