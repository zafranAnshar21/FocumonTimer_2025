# 🎮 Focumon Timer

<p align="center">
  <img src="app/src/main/res/drawable/focumon_grow1.png" alt="Focumon" width="150"/>
</p>

<p align="center">
  <b>Focus Timer App with Virtual Pet Companion</b><br>
  Tingkatkan produktivitas Anda dengan Focumon yang tumbuh bersama Anda!
</p>

---

## 📱 Tentang Aplikasi

**Focumon Timer** adalah aplikasi focus timer dengan konsep virtual pet. Semakin sering Anda menyelesaikan sesi fokus, semakin tinggi level Focumon Anda! Aplikasi ini membantu Anda tetap produktif dengan cara yang menyenangkan.

### ✨ Fitur Utama

| Fitur | Deskripsi |
|-------|-----------|
| 🔒 **Strict Mode** | Block semua aplikasi selama sesi fokus |
| 📝 **Blacklist Mode** | Pilih aplikasi tertentu untuk diblock |
| ⏱️ **Customizable Timer** | Atur durasi fokus sesuai kebutuhan (5 detik - 120 menit) |
| 🏷️ **Tag System** | Kategorikan sesi fokus (Work, Study, Exercise, dll) |
| 🌱 **Focumon Grow** | Virtual pet yang naik level berdasarkan poin |
| 📊 **Progress Tracking** | Lacak total jam fokus dan sesi harian |
| 🔥 **Firebase Integration** | Sinkronisasi data antar perangkat |

---

## 🎯 Sistem Poin & Level

### Perhitungan Poin

| Durasi | Poin yang Didapat |
|--------|-------------------|
| 5 detik (testing) | +10 poin |
| 1-5 menit | +1 poin |
| 6-10 menit | +2 poin |
| 11-15 menit | +3 poin |
| 16-20 menit | +4 poin |
| ... | +1 setiap 5 menit |
| **Cancel session** | **-3 poin** |

### Level Focumon

| Level | Poin Maksimal | Gambar |
|-------|---------------|--------|
| Level 1 | 10 poin | `focumon_grow1.png` |
| Level 2 | 20 poin | `focumon_grow2.png` |
| Level 3 | 30 poin (MAX) | `focumon_grow3.png` |

---

## 📂 Struktur Project

```
app/src/main/java/com/example/focumontimer/
│
├── 📁 data/
│   ├── 📁 model/
│   │   ├── Focumon.kt              # Model Focumon dengan level system
│   │   ├── FocusSession.kt         # Model sesi fokus
│   │   └── DailyFocusStats.kt      # Model statistik harian
│   │
│   └── 📁 repository/
│       ├── AuthRepository.kt        # Firebase Authentication
│       ├── FocumonRepository.kt     # CRUD Focumon ke Firestore
│       └── FocusSessionRepository.kt # CRUD sesi fokus ke Firestore
│
├── 📁 presentation/
│   ├── 📁 auth/
│   │   ├── 📁 login/
│   │   │   ├── LoginScreen.kt
│   │   │   ├── LoginState.kt
│   │   │   └── LoginViewModel.kt
│   │   │
│   │   └── 📁 register/
│   │       ├── RegisterScreen.kt
│   │       ├── RegisterState.kt
│   │       └── RegisterViewModel.kt
│   │
│   ├── 📁 home/
│   │   ├── HomeScreen.kt           # Halaman utama dengan Focumon
│   │   ├── HomeState.kt
│   │   └── HomeViewModel.kt
│   │
│   ├── 📁 navigation/
│   │   └── NavGraph.kt             # Navigation component
│   │
│   ├── 📁 permission/
│   │   └── PermissionScreen.kt     # Request permissions
│   │
│   ├── 📁 progress/
│   │   ├── ProgressScreen.kt       # Statistik & Focumon level
│   │   ├── ProgressState.kt
│   │   └── ProgressViewModel.kt
│   │
│   ├── 📁 settings/
│   │   ├── SettingsScreen.kt       # Profile & Sign out
│   │   ├── SettingsState.kt
│   │   └── SettingsViewModel.kt
│   │
│   └── 📁 timer/
│       ├── 📁 active/
│       │   ├── ActiveTimerScreen.kt    # Timer berjalan
│       │   ├── ActiveTimerState.kt
│       │   └── ActiveTimerViewModel.kt
│       │
│       ├── 📁 customize/
│       │   ├── CustomizeTimerScreen.kt # Atur durasi & tag
│       │   ├── CustomizeTimerState.kt
│       │   └── CustomizeTimerViewModel.kt
│       │
│       ├── 📁 failed/
│       │   └── FailedScreen.kt         # Sesi dibatalkan
│       │
│       ├── 📁 focus/
│       │   ├── FocusTimerScreen.kt     # Pilih app untuk diblock
│       │   ├── FocusTimerState.kt
│       │   └── FocusTimerViewModel.kt
│       │
│       └── 📁 success/
│           └── SuccessScreen.kt        # Sesi selesai
│
├── 📁 service/
│   ├── AppBlockerService.kt        # Foreground service untuk blocking
│   └── BlockingOverlayService.kt   # Overlay saat app diblokir
│
├── 📁 ui/
│   ├── 📁 components/
│   │   ├── BottomNavBar.kt         # Navigation bar 4 item
│   │   └── FocumonCharacter.kt     # Komponen animasi Focumon
│   │
│   └── 📁 theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
│
├── 📁 utils/
│   ├── AppBlockerManager.kt        # Manager untuk start/stop blocking
│   ├── InstalledAppsHelper.kt      # Helper get installed apps
│   └── PermissionHelper.kt         # Helper cek permissions
│
└── MainActivity.kt
```

---

## 🔧 Tech Stack

| Teknologi | Kegunaan |
|-----------|----------|
| **Kotlin** | Bahasa pemrograman utama |
| **Jetpack Compose** | Modern UI toolkit |
| **MVVM Architecture** | Pattern arsitektur |
| **Firebase Auth** | Autentikasi pengguna |
| **Firebase Firestore** | Database cloud |
| **Navigation Compose** | Navigasi antar screen |
| **Coroutines & Flow** | Asynchronous programming |
| **Material 3** | Design system |

---

## 🔥 Firebase Structure

```
users/
  └── {userId}/
        ├── focumon/
        │     ├── name: string
        │     ├── level: number
        │     ├── currentPoints: number
        │     └── totalPoints: number
        │
        └── focusSessions/
              └── {sessionId}/
                    ├── durationSeconds: number
                    ├── completedAt: timestamp
                    ├── tag: string
                    └── date: string
```

---

## 📋 Permissions Required

Aplikasi membutuhkan beberapa permission khusus untuk fitur app blocking:

| Permission | Kegunaan |
|------------|----------|
| `SYSTEM_ALERT_WINDOW` | Menampilkan overlay blocking |
| `PACKAGE_USAGE_STATS` | Mendeteksi app yang sedang aktif |
| `FOREGROUND_SERVICE` | Menjalankan service di background |
| `POST_NOTIFICATIONS` | Menampilkan notifikasi saat fokus |

---

## 🚀 Cara Menjalankan

### Prerequisites
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17
- Android SDK 34
- Firebase project dengan Authentication & Firestore enabled

### Setup

1. **Clone repository**
   ```bash
   git clone https://github.com/username/focumon-timer.git
   cd focumon-timer
   ```

2. **Setup Firebase**
   - Buat project di [Firebase Console](https://console.firebase.google.com/)
   - Enable Authentication (Email/Password)
   - Enable Cloud Firestore
   - Download `google-services.json`
   - Letakkan di folder `app/`

3. **Sync & Build**
   ```bash
   ./gradlew build
   ```

4. **Run di Emulator/Device**
   - Gunakan emulator dengan Google Play Services
   - Atau device Android fisik (API 26+)

---

## 📱 Screenshots

| Home | Focus Timer | Progress | Settings |
|------|-------------|----------|----------|
| ![Home](screenshots/home.png) | ![Timer](screenshots/timer.png) | ![Progress](screenshots/progress.png) | ![Settings](screenshots/settings.png) |

---

## 🎨 Assets Required

Pastikan file berikut ada di `res/drawable/`:

| File | Deskripsi |
|------|-----------|
| `focumon_grow1.png` | Focumon Level 1 |
| `focumon_grow2.png` | Focumon Level 2 |
| `focumon_grow3.png` | Focumon Level 3 |
| `focumon_happy.png` | Focumon saat success |
| `focumon_sad.png` | Focumon saat failed |
| `focumon_bar.png` | Bar untuk grafik |

---

## 📄 Dependencies

```kotlin
// build.gradle.kts (app)
dependencies {
    // Compose
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")
    
    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    
    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:32.7.2"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
}
```

---

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**Zafran** - Universitas Islam Indonesia

---

## 🙏 Acknowledgments

- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Firebase](https://firebase.google.com/)
- [Material Design 3](https://m3.material.io/)

---

<p align="center">
  Made with ❤️ and ☕
</p>
