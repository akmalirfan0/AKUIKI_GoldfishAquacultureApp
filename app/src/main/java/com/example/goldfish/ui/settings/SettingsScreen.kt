package com.example.goldfish.ui.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.goldfish.ui.components.AquaticTopBar
import com.example.goldfish.ui.theme.AppColors
import com.example.goldfish.viewmodel.SettingsViewModel
import com.example.goldfish.viewmodel.SystemConfig
import java.util.Locale

@Composable
fun SettingsScreen(navController: NavHostController, viewModel: SettingsViewModel = viewModel()) {

    val configData by viewModel.configState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var kolamHeight by remember(configData) { mutableStateOf(String.format(Locale.US, "%.1f", configData.safeKolamHeight)) }
    var phMin by remember(configData) { mutableStateOf(String.format(Locale.US, "%.1f", configData.safePhMin)) }
    var phMax by remember(configData) { mutableStateOf(String.format(Locale.US, "%.1f", configData.safePhMax)) }
    var tempMin by remember(configData) { mutableStateOf(String.format(Locale.US, "%.1f", configData.safeTempMin)) }
    var tempMax by remember(configData) { mutableStateOf(String.format(Locale.US, "%.1f", configData.safeTempMax)) }
    var waterLevelMin by remember(configData) { mutableStateOf(String.format(Locale.US, "%.1f", configData.safeWaterLevelMin)) }
    var waterLevelMax by remember(configData) { mutableStateOf(String.format(Locale.US, "%.1f", configData.safeWaterLevelMax)) }
    var scheduleIntervalDays by remember(configData) { mutableStateOf(configData.safeScheduleIntervalDays.toString()) }
    var scheduleHour by remember(configData) { mutableStateOf(configData.safeScheduleHour.toString()) }
    var scheduleMinute by remember(configData) { mutableStateOf(configData.safeScheduleMinute.toString()) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            AquaticTopBar(title = "Pengaturan Parameter", showBack = false)
        },
        bottomBar = {
            NavigationBar(containerColor = AppColors.BlueLight) {

                val navLogic: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Dashboard", tint = Color.Black) },
                    label = { Text("Dashboard", color = AppColors.DarkText) },
                    selected = currentRoute == "dashboard",
                    onClick = { if (currentRoute != "dashboard") navLogic("dashboard") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Kontrol", tint = Color.Black) },
                    label = { Text("Kontrol", color = AppColors.DarkText) },
                    selected = currentRoute == "control",
                    onClick = { if (currentRoute != "control") navLogic("control") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Tune, contentDescription = "Parameter", tint = Color.Black) },
                    label = { Text("Parameter", color = AppColors.DarkText) },
                    selected = currentRoute == "settings",
                    onClick = { if (currentRoute != "settings") navLogic("settings") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "Riwayat", tint = Color.Black) },
                    label = { Text("Riwayat", color = AppColors.DarkText) },
                    selected = currentRoute == "history",
                    onClick = { if (currentRoute != "history") navLogic("history") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil", tint = Color.Black) },
                    label = { Text("Profil", color = AppColors.DarkText) },
                    selected = currentRoute == "profile",
                    onClick = { if (currentRoute != "profile") navLogic("profile") }
                )
            }
        }

    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .background(AppColors.SeaBackground)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    // Warna container (latar belakang) saat tidak difokus
                    unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                    // Warna container saat difokus
                    focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),

                    // Warna teks saat difokus
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    // Warna teks saat tidak difokus
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,

                    // Warna label saat difokus
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    // Warna label saat tidak difokus
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,

                    // Warna border saat difokus
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    // Warna border saat tidak difokus
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Parameter Kolam",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = kolamHeight,
                            onValueChange = { kolamHeight = it },
                            label = { Text("Tinggi Kolam (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Parameter Kualitas Air",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = phMin, onValueChange = { phMin = it }, label = { Text("pH Min") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = textFieldColors)
                            OutlinedTextField(value = phMax, onValueChange = { phMax = it }, label = { Text("pH Max") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = textFieldColors)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = tempMin, onValueChange = { tempMin = it }, label = { Text("Suhu Min (°C)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = textFieldColors)
                            OutlinedTextField(value = tempMax, onValueChange = { tempMax = it }, label = { Text("Suhu Max (°C)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = textFieldColors)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = waterLevelMin, onValueChange = { waterLevelMin = it }, label = { Text("Level Air Min (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = textFieldColors)
                            OutlinedTextField(value = waterLevelMax, onValueChange = { waterLevelMax = it }, label = { Text("Level Air Max (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = textFieldColors)
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Penjadwalan Water Change",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = scheduleIntervalDays,
                            onValueChange = { scheduleIntervalDays = it },
                            label = { Text("Interval (Hari)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = scheduleHour, onValueChange = { scheduleHour = it }, label = { Text("Jam (0-23)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = textFieldColors)
                            OutlinedTextField(value = scheduleMinute, onValueChange = { scheduleMinute = it }, label = { Text("Menit (0-59)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = textFieldColors)
                        }
                    }
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        val newConfig = SystemConfig(
                            kolamHeight = kolamHeight.replace(',', '.').toDoubleOrNull() ?: configData.safeKolamHeight,
                            phMin = phMin.replace(',', '.').toDoubleOrNull() ?: configData.safePhMin,
                            phMax = phMax.replace(',', '.').toDoubleOrNull() ?: configData.safePhMax,
                            tempMin = tempMin.replace(',', '.').toDoubleOrNull() ?: configData.safeTempMin,
                            tempMax = tempMax.replace(',', '.').toDoubleOrNull() ?: configData.safeTempMax,
                            waterLevelMin = waterLevelMin.replace(',', '.').toDoubleOrNull() ?: configData.safeWaterLevelMin,
                            waterLevelMax = waterLevelMax.replace(',', '.').toDoubleOrNull() ?: configData.safeWaterLevelMax,
                            scheduleIntervalDays = scheduleIntervalDays.toLongOrNull() ?: configData.scheduleIntervalDays,
                            scheduleHour = scheduleHour.toLongOrNull() ?: configData.scheduleHour,
                            scheduleMinute = scheduleMinute.toLongOrNull() ?: configData.scheduleMinute
                        )

                        viewModel.saveSettings(newConfig) { _, message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Pengaturan")
                }
            }
        }
    }
}