package com.example.goldfish.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.SetMeal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Tune
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.goldfish.ui.components.AquaticTopBar
import com.example.goldfish.ui.theme.AppColor
import com.example.goldfish.ui.theme.AppColors
import com.example.goldfish.viewmodel.DashboardViewModel
import com.google.firebase.auth.FirebaseAuth
import com.example.goldfish.data.model.SensorData
import com.example.goldfish.viewmodel.SystemConfig
import java.util.Locale

@Composable
fun DashboardScreen(navController: NavHostController, viewModel: DashboardViewModel = viewModel()) {
    val sensorData by viewModel.sensorData.collectAsState()
    val configData by viewModel.configState.collectAsState()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val username = currentUser?.displayName ?: currentUser?.email?.substringBefore("@") ?: "Pengguna"
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            AquaticTopBar(
                title = "AKUIKI",
                showBack = false,
                onBackClick = null,
                actions = {
                    IconButton(onClick = { navController.navigate("notification") }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifikasi")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = AppColors.BlueLight) {
                val navLogic: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Dashboard", tint = Color.Black) },
                    label = { Text("Dashboard", color = AppColors.DarkText) },
                    selected = currentRoute == "dashboard",
                    onClick = { navLogic("dashboard") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Kontrol", tint = Color.Black) },
                    label = { Text("Kontrol", color = AppColors.DarkText) },
                    selected = currentRoute == "control",
                    onClick = { navLogic("control") }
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
                    onClick = { navLogic("history") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil", tint = Color.Black) },
                    label = { Text("Profil", color = AppColors.DarkText) },
                    selected = currentRoute == "profile",
                    onClick = { navLogic("profile") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .background(AppColors.SeaBackground)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "👋 Selamat datang, $username",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AppColors.DeepText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )

            Text(
                text = "📊 Kondisi air dan pakan terkini:",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AppColors.DarkText
                ),
                modifier = Modifier
                    .padding(top = 30.dp, bottom = 14.dp)
            )

            // 📈 Monitoring Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                userScrollEnabled = false
            ) {
                item { SensorCard("Suhu", sensorData.temperature, "°C", Icons.Outlined.DeviceThermostat, configData) }
                item { SensorCard("pH", sensorData.ph, "", Icons.Outlined.Science, configData) }
                item { SensorCard("Tinggi Air", sensorData.waterLevel, "cm", Icons.Outlined.WaterDrop, configData) }
                item { SensorCard("Ketersediaan Pakan", sensorData.feedRemaining, "%", Icons.Outlined.SetMeal, configData) }
            }

            WaveDivider(
                color = Color(0xFF81D4FA), // biru lembut
                amplitude = 6f,
                frequency = 80f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .padding(vertical = 4.dp)
            )

            WarningBox(
                sensorData = sensorData, // <-- Ubah ini
                configData = configData
            )
        }
    }
}

// 🌊 Divider bergelombang (wave divider)
@Composable
fun WaveDivider(
    color: Color,
    amplitude: Float,
    frequency: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height / 2
        val path = androidx.compose.ui.graphics.Path()

        var currentX = 0f
        path.moveTo(0f, canvasHeight)

        while (currentX <= canvasWidth) {
            val y = canvasHeight + amplitude * kotlin.math.sin((currentX / frequency) * (2 * Math.PI)).toFloat()
            path.lineTo(currentX, y)
            currentX += 1f
        }

        drawPath(path, color = color, style = Stroke(width = 3f))
    }
}


// SensorCard tetap sama seperti sebelumnya
@Composable
fun SensorCard(
    title: String,
    value: Double,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    configData: SystemConfig,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (title) {
        "Suhu" -> when {
            // Ganti configData.tempMin -> configData.safeTempMin
            value < configData.safeTempMin || value > configData.safeTempMax -> AppColor.Danger
            else -> AppColor.Safe
        }
        "pH" -> when {
            // Ganti configData.phMin -> configData.safePhMin
            value < configData.safePhMin || value > configData.safePhMax -> AppColor.Danger
            else -> AppColor.Safe
        }
        "Tinggi Air" -> when {
            // Ganti configData.waterLevelMin -> configData.safeWaterLevelMin
            value < configData.safeWaterLevelMin || value > configData.safeWaterLevelMax -> AppColor.Danger
            else -> AppColor.Safe
        }
        "Ketersediaan Pakan" -> when {
            value < 30f -> AppColor.Danger
            else -> AppColor.Safe
        }
        else -> AppColor.Default
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .border(5.dp, Color.Black.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.Black,
                modifier = Modifier.size(36.dp)
            )
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(color = Color.Black))
                Spacer(modifier = Modifier.height(4.dp))
                val formattedValue = String.format(Locale.US, "%.2f", value)
                Text(
                    "$formattedValue $unit", // <-- Gunakan nilai yang sudah diformat
                    style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AppColors.DeepText
                )
            }
        }
    }
}

@Composable
fun WarningBox(
    sensorData: SensorData, // <-- Ubah parameter ini
    configData: SystemConfig
) {
    val warnings = mutableListOf<String>()

    if (sensorData.temperature < configData.safeTempMin || sensorData.temperature > configData.safeTempMax) warnings.add("🔥 Suhu berada di luar batas normal.")
    if (sensorData.ph < configData.safePhMin || sensorData.ph > configData.safePhMax) warnings.add("🧪 pH berada di luar batas aman.")
    if (sensorData.waterLevel < configData.safeWaterLevelMin || sensorData.waterLevel > configData.safeWaterLevelMax) warnings.add("💧 Tinggi air di luar batas aman.")
    if (sensorData.feedRemaining <  30f) warnings.add("🐟 Ketersediaan pakan sangat sedikit.")
    if (warnings.isNotEmpty()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "⚠️ Peringatan!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AppColor.Danger
                )
                Spacer(modifier = Modifier.height(8.dp))
                warnings.forEach {
                    Text("• $it", style = MaterialTheme.typography.bodyMedium, color = AppColors.DeepText)
                }
            }
        }
    } else {
        Text(
            "✅ Semua parameter dalam kondisi normal.",
            style = MaterialTheme.typography.bodyMedium,
            color = AppColor.Safe
        )
    }
}
