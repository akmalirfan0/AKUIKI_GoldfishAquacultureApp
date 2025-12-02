package com.example.goldfish.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.goldfish.ui.components.AquaticTopBar
import com.example.goldfish.ui.theme.AppColors
import com.example.goldfish.viewmodel.HistoryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HistoryDetailScreen(
    navController: NavController,
    startDateMillis: Long,
    endDateMillis: Long,
    viewModel: HistoryViewModel = viewModel()
) {
    val historyList by viewModel.historyList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    // Ambil data dari Firebase sekali saja saat layar dibuat
    LaunchedEffect(true) {
        val startDate = if (startDateMillis == -1L) null else startDateMillis
        val endDate = if (endDateMillis == -1L) null else endDateMillis
        // Panggil ViewModel untuk memuat data sesuai rentang
        viewModel.loadHistoryData(startDate, endDate)
    }

    Scaffold(
        topBar = {
            AquaticTopBar(
                title = "Semua Riwayat",
                showBack = true,
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.SeaBackground)
                .padding(padding)
        ) {
            if (isLoading) {
                // Tampilkan loading indicator saat data sedang diambil
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (historyList.isEmpty()) {
                // Tampilkan pesan jika tidak ada data
                Text("Tidak ada data riwayat.", modifier = Modifier.align(Alignment.Center))
            } else {
                // Tampilkan daftar lengkap yang bisa di-scroll
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(historyList) { item ->
                        HistoryCard(item) // Menggunakan kembali Composable yang sama
                    }
                }
            }
        }
    }
}
