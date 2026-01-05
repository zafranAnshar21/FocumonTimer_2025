package com.example.focumontimer



import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.focumontimer.presentation.navigation.NavGraph
import com.example.focumontimer.ui.theme.FocumonTimerTheme


class MainActivity : ComponentActivity() {

    /**
     ANGGOTA KELOMPOK:
     1. Muhammad Zafran Al Anshari  - 23523199
     2. Haikal Akmal Rabbani        - 23523158
     3. Khaila Azzahra Putri Nabila - 23523141
     4. Yuvita Indah AlThaffy       - 23523218

      AKUN LOGIN UNTUK TESTING:
      Email    : test5@gmail.com
      Password : 123456
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FocumonTimerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController)
                }
            }
        }
    }
}