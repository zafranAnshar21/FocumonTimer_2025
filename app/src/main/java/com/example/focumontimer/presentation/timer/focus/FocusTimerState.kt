package com.example.focumontimer.presentation.timer.focus

import com.example.focumontimer.presentation.home.FocusMode

data class FocusTimerState(
    val focusDurationSeconds: Int = 25 * 60,  // Default 25 menit dalam detik
    val focusDuration: Int = 25,  // Untuk display (dalam menit)
    val selectedTag: String = "Work",  // Tag yang dipilih
    val restDuration: Int = 5,
    val cycles: Int = 1,
    val isCustomizeEnabled: Boolean = false,
    val focusMode: FocusMode = FocusMode.STRICT,
    val distractionApps: List<DistractionApp> = getDefaultDistractionApps(FocusMode.STRICT)
) {
    // Display waktu dalam format yang readable
    val durationDisplay: String
        get() = if (focusDurationSeconds < 60) {
            "$focusDurationSeconds seconds"
        } else {
            "${focusDurationSeconds / 60} mins"
        }
}

data class DistractionApp(
    val name: String,
    val packageName: String,
    val isBlocked: Boolean = true,
    val isToggleEnabled: Boolean = true
)

fun getDefaultDistractionApps(mode: FocusMode): List<DistractionApp> {
    val isStrictMode = mode == FocusMode.STRICT

    return listOf(
        DistractionApp(
            name = "Chrome",
            packageName = "com.android.chrome",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "YouTube",
            packageName = "com.google.android.youtube",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Gmail",
            packageName = "com.google.android.gm",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Google Maps",
            packageName = "com.google.android.apps.maps",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Google Photos",
            packageName = "com.google.android.apps.photos",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Google Drive",
            packageName = "com.google.android.apps.docs",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Play Store",
            packageName = "com.android.vending",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Messages",
            packageName = "com.google.android.apps.messaging",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Calendar",
            packageName = "com.google.android.calendar",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Files",
            packageName = "com.google.android.apps.nbu.files",
            isBlocked = true,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Calculator",
            packageName = "com.google.android.calculator",
            isBlocked = false,
            isToggleEnabled = !isStrictMode
        ),
        DistractionApp(
            name = "Clock",
            packageName = "com.google.android.deskclock",
            isBlocked = false,
            isToggleEnabled = !isStrictMode
        )
    )
}

val popularAppsPackages = listOf(
    "com.instagram.android",
    "com.facebook.katana",
    "com.facebook.orca",
    "com.twitter.android",
    "com.zhiliaoapp.musically",
    "com.snapchat.android",
    "com.linkedin.android",
    "com.pinterest",
    "com.whatsapp",
    "org.telegram.messenger",
    "com.discord",
    "com.Slack",
    "com.google.android.youtube",
    "com.netflix.mediaclient",
    "com.spotify.music",
    "tv.twitch.android.app",
    "com.supercell.clashofclans",
    "com.supercell.clashroyale",
    "com.mojang.minecraftpe",
    "com.riotgames.league.wildrift",
    "com.shopee.id",
    "com.tokopedia.tkpd",
    "com.lazada.android",
    "id.gojek.app",
    "com.grabtaxi.passenger"
)