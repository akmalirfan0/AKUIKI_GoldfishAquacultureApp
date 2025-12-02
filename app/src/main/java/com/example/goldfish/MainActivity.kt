package com.example.goldfish

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen // <-- IMPORT BARU
import androidx.navigation.compose.rememberNavController
import com.example.goldfish.navigation.AppNavigation
import com.example.goldfish.ui.theme.GoldFishTheme
import com.example.goldfish.utils.NotificationHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // PANGGILAN FUNGSI SPLASH SCREEN (HARUS SEBELUM setContent)
        installSplashScreen()

        // Logika notifikasi dan izin tetap di sini
        NotificationHelper.createChannel(this)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
        }

        // HAPUS SEMUA LOGIKA PENENTUAN startDestination DARI SINI
        // Tugas ini sekarang dilakukan oleh SplashScreen.kt

        val startDestination = when (intent?.getStringExtra("navigate_to")) {
            "notification" -> "notification"
            else -> "splash" // Biarkan 'else' tetap ke 'splash'
        }

        setContent {
            val navController = rememberNavController()
            GoldFishTheme {
                // Panggil AppNavigation TANPA parameter startDestination
                AppNavigation(navController = navController, startDestination = startDestination)
            }
        }
    }

    // Fungsi checkIntentDestination tidak lagi dibutuhkan karena NavGraph akan menangani ini
}