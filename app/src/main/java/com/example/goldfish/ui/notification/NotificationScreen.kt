package com.example.goldfish.ui.notification

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goldfish.viewmodel.NotificationViewModel
import com.example.goldfish.utils.NotificationHelper.formatDateTime
import androidx.navigation.NavHostController
import com.example.goldfish.ui.components.AquaticTopBar

@Composable
fun NotificationScreen(navController: NavHostController, viewModel: NotificationViewModel = viewModel()) {
    val notifications by viewModel.notifications.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadNotifications()
    }

    Scaffold(
        topBar = {
            AquaticTopBar(
                title = "Notifikasi",
                showBack = true,
                // --- PERBAIKAN DI SINI ---
                // Gunakan popBackStack() untuk kembali ke layar sebelumnya
                onBackClick = { navController.popBackStack() }
            )
        }
        // Tidak perlu bottomBar di halaman ini
    ) { innerPadding ->
        Column(modifier = Modifier
            .padding(innerPadding)
            .padding(16.dp)
        ) {
            if (notifications.isEmpty()) {
                Text("Belum ada notifikasi.", style = MaterialTheme.typography.bodyMedium)
            } else {
                Button(
                    onClick = { viewModel.clearNotifications() },
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Text("Hapus Semua Notifikasi")
                }

                LazyColumn {
                    items(notifications) { notif ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    // Nanti bisa arahkan ke detail screen jika perlu
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(notif.title, style = MaterialTheme.typography.titleMedium)
                                Text(notif.message, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    formatDateTime(notif.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
