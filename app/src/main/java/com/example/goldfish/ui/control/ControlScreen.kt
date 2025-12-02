package com.example.goldfish.ui.control

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Info
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goldfish.ui.components.AquaticTopBar
import com.example.goldfish.ui.theme.AppColors
import com.example.goldfish.viewmodel.ControlViewModel
import com.example.goldfish.viewmodel.Jadwal
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import android.app.TimePickerDialog
import java.util.Calendar
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Tune
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ControlScreen(navController: NavHostController) {
    var emergencyStop by remember { mutableStateOf(false) }
    var isFeedingManually by remember { mutableStateOf(false) }
    var isChangingWater by remember { mutableStateOf(false) }
    var beratPakan by remember { mutableStateOf("0") }
    var jadwalList by remember { mutableStateOf(List(4) { Jadwal() }) }
    val context = LocalContext.current
    val viewModel: ControlViewModel = viewModel()
    val focusManager = LocalFocusManager.current // Mendapatkan instance FocusManager

    val db = FirebaseDatabase.getInstance("https://goldfish-01-default-rtdb.asia-southeast1.firebasedatabase.app/")
    val systemRef = db.getReference("system")
    val autoControlRef = db.getReference("autoControl/autoFeeding")
    val manualControlRef = db.getReference("manualControl")

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    DisposableEffect(Unit) {
        val systemListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                emergencyStop = snapshot.child("emergencyStop").getValue(Boolean::class.java) ?: false
            }
            override fun onCancelled(error: DatabaseError) {
                println("Firebase listener (system) cancelled: ${error.message}")
            }
        }

        val autoControlListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                beratPakan = snapshot.child("berat").getValue(Double::class.java)?.toInt()?.toString() ?: "0"
                val newJadwalList = mutableListOf<Jadwal>()
                for (i in 1..4) {
                    val jadwalSnapshot = snapshot.child("jadwal$i")
                    val jamValue = jadwalSnapshot.child("jam").getValue(Long::class.java)
                    val isEnabled = jamValue != 99L
                    val jam = if (isEnabled) jamValue?.toString() ?: "07" else "07"
                    val menit = if (isEnabled) jadwalSnapshot.child("menit").getValue(Long::class.java)?.toString() ?: "00" else "00"
                    newJadwalList.add(Jadwal(jam, menit, isEnabled))
                }
                jadwalList = newJadwalList
            }
            override fun onCancelled(error: DatabaseError) { println("Firebase listener (autoControl) cancelled: ${error.message}") }
        }

        val manualControlListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                isFeedingManually = snapshot.child("feedNow").getValue(Boolean::class.java) ?: false
            }
            override fun onCancelled(error: DatabaseError) {
                println("Firebase listener (manualControl) cancelled: ${error.message}")
            }
        }

        val waterChangeListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                isChangingWater = snapshot.child("changeWaterNow").getValue(Boolean::class.java) ?: false
            }
            override fun onCancelled(error: DatabaseError) {
                println("Firebase listener (waterChange) cancelled: ${error.message}")
            }
        }

        systemRef.addValueEventListener(systemListener)
        autoControlRef.addValueEventListener(autoControlListener)
        manualControlRef.addValueEventListener(manualControlListener)
        manualControlRef.addValueEventListener(waterChangeListener)

        onDispose {
            systemRef.removeEventListener(systemListener)
            autoControlRef.removeEventListener(autoControlListener)
            manualControlRef.removeEventListener(manualControlListener)
            manualControlRef.removeEventListener(waterChangeListener)
        }
    }

    Scaffold(
        topBar = {
            AquaticTopBar(
                title = "Kontrol Aktuator",
                showBack = true,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = AppColors.BlueLight) {
                // Logika onClick yang sudah diperbaiki dari sebelumnya
                val navLogic: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                // Contoh untuk Dashboard Item
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Dashboard", tint = Color.Black) },
                    label = { Text("Dashboard", color = AppColors.DarkText) },
                    // Bandingkan rute saat ini dengan rute item ini
                    selected = currentRoute == "dashboard",
                    onClick = { navLogic("dashboard") }
                )
                // Contoh untuk Control Item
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
                // Contoh untuk History Item
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "Riwayat", tint = Color.Black) },
                    label = { Text("Riwayat", color = AppColors.DarkText) },
                    selected = currentRoute == "history",
                    onClick = { navLogic("history") }
                )
                // Contoh untuk Profile Item
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil", tint = Color.Black) },
                    label = { Text("Profil", color = AppColors.DarkText) },
                    selected = currentRoute == "profile",
                    onClick = { navLogic("profile") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .background(AppColors.SeaBackground)
                .padding(padding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text("Mode Darurat", style = MaterialTheme.typography.titleMedium, color = AppColors.DarkText)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Emergency Stop", color = AppColors.DarkText)
                Switch(
                    checked = emergencyStop,
                    onCheckedChange = { viewModel.triggerEmergencyStop(it) }
                )
            }

            HorizontalDivider(thickness = 1.dp, color = Color.LightGray)

            Text("Kontrol Manual", style = MaterialTheme.typography.titleMedium, color = AppColors.DarkText)
            Button(
                onClick = { viewModel.triggerWaterChange() },
                enabled = !isChangingWater && !emergencyStop,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    disabledContentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                Text(if (isChangingWater) "Proses Water Change..." else "Mulai Water Change")
            }

            Spacer(modifier = Modifier.height(5.dp))

            Button(
                onClick = { viewModel.triggerManualFeeding() },
                enabled = !isFeedingManually && !emergencyStop,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    disabledContentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                Text(if (isFeedingManually) "Sedang Memberi Pakan..." else "Beri Pakan Sekarang")
            }

            HorizontalDivider(thickness = 1.dp, color = Color.LightGray)

            Text("Penjadwalan Pemberian Pakan", style = MaterialTheme.typography.titleMedium, color = AppColors.DarkText)

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                OutlinedTextField(
                    value = beratPakan,
                    onValueChange = { beratPakan = it },
                    label = { Text("Berat Pakan per Sesi (gram)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }

            PanduanPakanCard(
                onBeratPakanCalculated = { hasil ->
                    beratPakan = hasil
                }
            )

            jadwalList.forEachIndexed { index, jadwal ->
                JadwalInputCard(
                    jadwalNum = index + 1,
                    jadwal = jadwal,
                    onJadwalChange = { newJadwal ->
                        jadwalList = jadwalList.toMutableList().also { it[index] = newJadwal }
                    }
                )
            }

            Button(
                onClick = {
                    viewModel.updateSchedule(beratPakan, jadwalList)
                    Toast.makeText(context, "Jadwal berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    focusManager.clearFocus()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Jadwal")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanduanPakanCard(onBeratPakanCalculated: (String) -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    var jumlahIkan by remember { mutableStateOf("") }

    // Tambahan State untuk Berat Sampel
    var beratSampel by remember { mutableStateOf("") }

    var umurExpanded by remember { mutableStateOf(false) }
    val umurOptions = listOf("10 - 30 Hari", "30 - 60 Hari", "> 60 Hari")
    var pilihanUmur by remember { mutableStateOf(umurOptions[1]) }

    var frekuensiPakan by remember { mutableStateOf("2") }

    var hasilHarian by remember { mutableStateOf<Double?>(null) }
    var hasilPerSesi by remember { mutableStateOf<Double?>(null) }

    var infoPakanAlami by remember { mutableStateOf("") }
    var infoWaktu by remember { mutableStateOf("") }

    fun updateInfoBerdasarkanUmur(umur: String) {
        when (umur) {
            "10 - 30 Hari" -> {
                infoPakanAlami = "Pelet Halus"
                infoWaktu = "Pagi, Siang, Sore (3x)"
                frekuensiPakan = "3"
            }
            "30 - 60 Hari" -> {
                infoPakanAlami = "Pelet"
                infoWaktu = "Pagi dan Sore (2x)"
                frekuensiPakan = "2"
            }
            "> 60 Hari" -> {
                infoPakanAlami = "Pelet"
                infoWaktu = "2 Kali Sehari"
                frekuensiPakan = "2"
            }
        }
    }

    LaunchedEffect(Unit) { updateInfoBerdasarkanUmur(pilihanUmur) }

    fun hitungPakan() {
        val jumlah = jumlahIkan.toIntOrNull() ?: 0
        val frekuensi = frekuensiPakan.toIntOrNull() ?: 1

        // Ambil input berat sampel
        val inputBerat = beratSampel.toDoubleOrNull()

        if (jumlah == 0 || frekuensi == 0) return

        var estimasiBobotPerEkor = 0.0
        var persentasePakan = 0.0

        when (pilihanUmur) {
            "10 - 30 Hari" -> {
                estimasiBobotPerEkor = 2.0
                persentasePakan = 0.08
            }
            "30 - 60 Hari" -> {
                estimasiBobotPerEkor = 15.0
                persentasePakan = 0.05
            }
            "> 60 Hari" -> {
                estimasiBobotPerEkor = 40.0
                persentasePakan = 0.03
            }
        }

        // LOGIKA PENTING: Gunakan input user jika ada, jika tidak pakai estimasi
        val bobotFinal = inputBerat ?: estimasiBobotPerEkor

        val totalBobotBiomassa = jumlah * bobotFinal
        val kebutuhanHarian = totalBobotBiomassa * persentasePakan
        val kebutuhanPerSesi = kebutuhanHarian / frekuensi

        hasilHarian = kebutuhanHarian
        hasilPerSesi = kebutuhanPerSesi
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Panduan & Rekomendasi Pakan", style = MaterialTheme.typography.titleMedium)
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                    contentDescription = if (isExpanded) "Tutup" else "Buka"
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = jumlahIkan,
                    onValueChange = { jumlahIkan = it },
                    label = { Text("Jumlah Ikan (Ekor)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Dropdown Umur Ikan
                ExposedDropdownMenuBox(
                    expanded = umurExpanded,
                    onExpandedChange = { umurExpanded = !umurExpanded }, // <-- Perbaikan variabel toggle
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = pilihanUmur,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Umur Ikan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = umurExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = umurExpanded,
                        onDismissRequest = { umurExpanded = false }
                    ) {
                        umurOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    pilihanUmur = option
                                    updateInfoBerdasarkanUmur(option)
                                    umurExpanded = false
                                }
                            )
                        }
                    }
                }

                // Info Rekomendasi (Card Kecil)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rekomendasi:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• Pakan: $infoPakanAlami", fontSize = 12.sp)
                        Text("• Waktu: $infoWaktu", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Input Berat Sampel (Opsional)
                OutlinedTextField(
                    value = beratSampel,
                    onValueChange = { beratSampel = it },
                    label = { Text("Berat Sampel (gram/ekor) - Opsional") },
                    placeholder = { Text("Kosongkan untuk estimasi otomatis") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = frekuensiPakan,
                    onValueChange = { frekuensiPakan = it },
                    label = { Text("Frekuensi Pakan per Hari") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = { hitungPakan() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Hitung Gramasi")
                }

                if (hasilHarian != null && hasilPerSesi != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Hasil Perhitungan (Estimasi):", fontWeight = FontWeight.Bold)
                    Text(String.format(Locale.US, "- Total Harian: %.1f gram", hasilHarian))
                    Text(String.format(Locale.US, "- Per Jadwal: %.1f gram", hasilPerSesi))

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val beratBulat = hasilPerSesi!!.roundToInt()
                            onBeratPakanCalculated(beratBulat.toString())
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan ke Jadwal")
                    }
                }
            }
        }
    }
}

@Composable
fun JadwalInputCard(
    jadwalNum: Int,
    jadwal: Jadwal,
    onJadwalChange: (Jadwal) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Jadwal $jadwalNum", style = MaterialTheme.typography.titleMedium, color = AppColors.WhiteText)
                Switch(
                    checked = jadwal.isEnabled,
                    onCheckedChange = { onJadwalChange(jadwal.copy(isEnabled = it)) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                // Tombol pilih waktu (tetap berupa tombol agar TimePicker tidak rusak)
                OutlinedButton(
                    onClick = {
                        val hour = jadwal.jam.toIntOrNull() ?: calendar.get(Calendar.HOUR_OF_DAY)
                        val minute = jadwal.menit.toIntOrNull() ?: calendar.get(Calendar.MINUTE)

                        TimePickerDialog(
                            context,
                            { _, selectedHour: Int, selectedMinute: Int ->
                                onJadwalChange(
                                    jadwal.copy(
                                        jam = selectedHour.toString().padStart(2, '0'),
                                        menit = selectedMinute.toString().padStart(2, '0')
                                    )
                                )
                            },
                            hour,
                            minute,
                            true
                        ).show()
                    },
                    enabled = jadwal.isEnabled,
                    modifier = Modifier
                        .weight(2f)
                        .heightIn(min = 56.dp) // supaya tingginya konsisten dengan OutlinedTextField
                ) {
                    // Teks pada tombol waktu: meredup jika jadwal dimatikan
                    val timeTextColor = if (jadwal.isEnabled)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

                    Text(
                        text = "${jadwal.jam.padStart(2, '0')}:${jadwal.menit.padStart(2, '0')}",
                        color = timeTextColor
                    )
                }
            }
        }
    }
}


