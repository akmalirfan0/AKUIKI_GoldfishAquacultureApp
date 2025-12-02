package com.example.goldfish.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.goldfish.R
import com.example.goldfish.ui.theme.AppColors
import com.google.firebase.auth.FirebaseAuth


// KODE BARU (LEBIH CEPAT)
@Composable
fun SplashScreen(navController: NavController) {
    // LaunchedEffect akan langsung menjalankan pengecekan saat layar ini muncul
    LaunchedEffect(key1 = true) {
        // HAPUS JEDA WAKTU, LANGSUNG PERIKSA STATUS LOGIN
        val currentUser = FirebaseAuth.getInstance().currentUser

        // Hapus splash screen dari back stack agar pengguna tidak bisa kembali ke sini
        navController.popBackStack()

        if (currentUser != null && currentUser.isEmailVerified) {
            // Jika ada user yang login dan emailnya sudah terverifikasi, pergi ke dashboard
            navController.navigate("dashboard")
        } else {
            // Jika tidak, pergi ke halaman login
            navController.navigate("login")
        }
    }

    // Tampilan UI untuk splash screen (ini hanya akan terlihat sangat singkat)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
            .background(color = AppColors.BlueLight)
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "App Logo",
            modifier = Modifier.size(290.dp)
        )
    }
}