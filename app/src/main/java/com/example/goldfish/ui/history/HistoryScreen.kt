package com.example.goldfish.ui.history

import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.app.DatePickerDialog
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.viewinterop.AndroidView
import com.example.goldfish.ui.components.AquaticTopBar
import com.example.goldfish.ui.theme.AppColors
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.goldfish.viewmodel.HistoryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.TimeZone

// Data class tidak berubah
data class HistoryItem(
    val timestamp: Long = 0L,
    val temperature: Double = 0.0,
    val ph: Double = 0.0,
    val waterLevel: Double = 0.0,
    val feedRemaining: Double = 0.0,
    val formattedTime: String = ""
) {
    @Suppress("unused")
    constructor() : this(0L, 0.0, 0.0, 0.0, 0.0, "")
}


@Composable
fun HistoryScreen(navController: NavHostController, viewModel: HistoryViewModel = viewModel()) {
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val historyList by viewModel.historyList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var startDate by remember { mutableStateOf<Long?>(null) }
    var endDate by remember { mutableStateOf<Long?>(null) }
    var tempStartDate by remember { mutableStateOf<Long?>(null) }
    var tempEndDate by remember { mutableStateOf<Long?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (!isGranted) {
                scope.launch {
                    snackbarHostState.showSnackbar("Izin penyimpanan diperlukan untuk ekspor data.")
                }
            }
        }
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, startDate, endDate) {
        val observer = LifecycleEventObserver { _, event ->
            // Cek jika halaman ini 'RESUMED' (menjadi terlihat oleh pengguna)
            if (event == Lifecycle.Event.ON_RESUME) {
                // Hanya muat ulang jika kita benar-benar di tab 'history'
                // dan TIDAK sedang memfilter tanggal (agar tidak memuat 2x)
                if (navController.currentDestination?.route == "history") {
                    viewModel.loadHistoryData(startDate, endDate)
                }
            }
        }

        // Tambahkan observer
        lifecycleOwner.lifecycle.addObserver(observer)

        // Hapus observer saat composable dihancurkan
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false // Tutup dialog
                scope.launch {
                    try {
                        // Hapus data dari Firebase
                        val ref = FirebaseDatabase
                            .getInstance("https://goldfish-01-default-rtdb.asia-southeast1.firebasedatabase.app/")
                            .getReference("history")
                        ref.removeValue().await()

                        // Kosongkan state lokal
                        viewModel.loadHistoryData(null, null)
                        startDate = null; endDate = null
                        tempStartDate = null; tempEndDate = null

                        // Tampilkan notifikasi sukses
                        snackbarHostState.showSnackbar("Semua riwayat berhasil dihapus.")
                    } catch (e: Exception) {
                        e.printStackTrace()
                        snackbarHostState.showSnackbar("Gagal menghapus riwayat.")
                    }
                }
            }
        )
    }


    Scaffold(
        // -- BARU: Tambahkan SnackbarHost ke Scaffold --
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AquaticTopBar(
                title = "Riwayat Data",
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
        LazyColumn(
            modifier = Modifier
                .background(AppColors.SeaBackground)
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DateFilterSection(
                    tempStartDate = tempStartDate,
                    tempEndDate = tempEndDate,
                    activeStartDate = startDate,
                    activeEndDate = endDate,
                    onTempStartDateChange = { tempStartDate = it },
                    onTempEndDateChange = { tempEndDate = it },
                    onConfirm = {
                        var finalStartDate: Long? = null
                        var finalEndDate: Long? = null

                        // 1. Proses Tanggal Mulai (JIKA DIPILIH)
                        if (tempStartDate != null) {
                            val startCal = Calendar.getInstance().apply {
                                timeInMillis = tempStartDate!!
                                // --- INI PERBAIKANNYA: Setel ke AWAL HARI ---
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                            }
                            finalStartDate = startCal.timeInMillis
                        }

                        // 2. Proses Tanggal Selesai (JIKA DIPILIH)
                        if (tempEndDate != null) {
                            val endCal = Calendar.getInstance().apply {
                                timeInMillis = tempEndDate!!
                                // --- Ini sudah benar: Setel ke AKHIR HARI ---
                                set(Calendar.HOUR_OF_DAY, 23)
                                set(Calendar.MINUTE, 59)
                                set(Calendar.SECOND, 59)
                            }
                            finalEndDate = endCal.timeInMillis
                        }
                        startDate = finalStartDate
                        endDate = finalEndDate
                        viewModel.loadHistoryData(finalStartDate, finalEndDate)
                    },
                    onReset = {
                        tempStartDate = null; tempEndDate = null
                        startDate = null; endDate = null
                        viewModel.loadHistoryData(null, null)
                    },
                    onDeleteAllClick = {
                        showDeleteDialog = true
                    },
                    onExportPdfClick = {
                        requestPermissionAndExport(
                            context = context,
                            permissionLauncher = permissionLauncher,
                            exportFunction = HistoryExporter::createPdf,
                            data = historyList
                        )
                    },
                    onExportCsvClick = {
                        requestPermissionAndExport(
                            context = context,
                            permissionLauncher = permissionLauncher,
                            exportFunction = HistoryExporter::createCsv,
                            data = historyList
                        )

                    }
                )
            }

            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            item { ChartSection(historyList) }

            item {
                Text(
                    "Riwayat Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.DarkText
                )
            }

            // Tampilkan pesan jika tidak ada data
            if (!isLoading && historyList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "Tidak ada data riwayat.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AppColors.DarkText
                        )
                    }
                }
            } else {
                items(historyList.take(5)) { item ->
                    HistoryCard(item)
                }

                if (historyList.size > 5) {
                    item {
                        OutlinedButton(
                            onClick = {
                                val start = startDate ?: -1L
                                val end = endDate ?: -1L
                                navController.navigate("history_detail/$start/$end")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Lihat Semua Riwayat", color = AppColors.DeepText)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = AppColors.DeepText)
                        }
                    }
                }
            }
        }
    }
}

// -- BARU: Composable untuk Dialog Konfirmasi Hapus --
@Composable
fun DeleteConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hapus Semua Riwayat?") },
        text = { Text("Tindakan ini tidak dapat diurungkan. Seluruh data riwayat akan dihapus secara permanen dari database.") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Hapus")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}


@Composable
fun DateFilterSection(
    tempStartDate: Long?,
    tempEndDate: Long?,
    activeStartDate: Long?,
    activeEndDate: Long?,
    onTempStartDateChange: (Long) -> Unit,
    onTempEndDateChange: (Long) -> Unit,
    onConfirm: () -> Unit,
    onReset: () -> Unit,
    onDeleteAllClick: () -> Unit, // -- BARU: Tambahkan parameter callback --
    onExportPdfClick: () -> Unit,
    onExportCsvClick: () -> Unit
) {
    val context = LocalContext.current
    val isConfirmEnabled = tempStartDate != null || tempEndDate != null

    fun showDatePicker(isStartDate: Boolean) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(context, { _, year, month, dayOfMonth ->
            val selectedCal = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
            if (isStartDate) onTempStartDateChange(selectedCal.timeInMillis) else onTempEndDateChange(selectedCal.timeInMillis)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    Card(elevation = CardDefaults.cardElevation(2.dp), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Filter Tanggal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                // -- BARU: Tombol untuk hapus semua dan reset filter --
                Row (
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    if (activeStartDate != null || activeEndDate != null) {
                        IconButton(onClick = onReset, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Refresh, "Reset Filter")
                        }
                    }
                    IconButton(onClick = onDeleteAllClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.DeleteForever, "Hapus Semua Riwayat", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Rentang Aktif: ${activeStartDate.toFormattedDate()} - ${activeEndDate.toFormattedDate()}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                DateDisplayBox("Mulai", tempStartDate.toFormattedDate("Pilih Tanggal"), { showDatePicker(true) }, Modifier.weight(1f))
                DateDisplayBox("Selesai", tempEndDate.toFormattedDate("Pilih Tanggal"), { showDatePicker(false) }, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onConfirm, enabled = isConfirmEnabled, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Konfirmasi Rentang")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onExportPdfClick, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ekspor PDF")
                }
                OutlinedButton(onClick = onExportCsvClick, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.TableChart, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ekspor CSV")
                }
            }
        }
    }
}

@Composable
fun DateDisplayBox(label: String, date: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(date, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ChartSection(list: List<HistoryItem>) {
    val sorted = list.sortedBy { it.timestamp }
    LineChartBox("Suhu (°C)", sorted.map { it.temperature }, sorted.map { it.timestamp })
    Spacer(modifier = Modifier.height(8.dp))
    LineChartBox("pH", sorted.map { it.ph }, sorted.map { it.timestamp })
}

@Composable
fun LineChartBox(title: String, values: List<Double>, timestamps: List<Long>) {
    val sortedPairs = timestamps.zip(values).sortedBy { it.first }
    val entries = if (sortedPairs.isEmpty()) listOf(Entry(0f, 0f)) else {
        sortedPairs.mapIndexed { index, pair -> Entry(index.toFloat(), pair.second.toFloat()) }
    }
    val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
    // PAKSA zona waktu UTC
    sdf.timeZone = TimeZone.getTimeZone("UTC")

    val labels = sortedPairs.map { ts -> sdf.format(Date(ts.first)) }
    val lineChartColor = when (title) {
        "pH" -> android.graphics.Color.RED
        else -> android.graphics.Color.BLUE
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = AppColors.DarkText)
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(220.dp),
            factory = { context ->
                LineChart(context).apply {
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    description = Description().apply { text = "" }
                    setTouchEnabled(true); setPinchZoom(true); axisRight.isEnabled = false
                    xAxis.apply {
                        valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels)
                        granularity = 1f; position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM; labelRotationAngle = -30f
                    }

                    axisLeft.removeAllLimitLines()
                    when (title) {
                        "Suhu (°C)" -> {
                            axisLeft.axisMinimum = 10f
                            axisLeft.axisMaximum = 40f
                        }
                        "pH" -> {
                            axisLeft.axisMinimum = 0f
                            axisLeft.axisMaximum = 14f
                        }
                        // --- PERBAIKAN 1: PANGGIL FUNGSI TANPA LABEL ---
                        "Tinggi Air (cm)" -> {
                            axisLeft.axisMinimum = 0f; axisLeft.axisMaximum = 40f
                            axisLeft.addLimitLine(createLimitLine(15f))
                        }
                        "Ketersediaan Pakan (%)" -> {
                            axisLeft.axisMinimum = 0f
                            axisLeft.axisMaximum = 100f
                            axisLeft.addLimitLine(createLimitLine(20f))
                        }
                        // --- AKHIR PERBAIKAN 1 ---
                    }

                    data = LineData(LineDataSet(entries, title).apply {
                        setDrawValues(false)
                        color = lineChartColor
                        lineWidth = 1.5f
                        setDrawCircles(false)
                        setDrawCircleHole(false)
                        mode = LineDataSet.Mode.CUBIC_BEZIER
                        setDrawFilled(true)
                        fillColor = lineChartColor
                        fillAlpha = 40
                    })
                }
            },
            update = { chart ->
                val dataSet = LineDataSet(entries, title).apply {
                    setDrawValues(false)
                    color = lineChartColor
                    lineWidth = 1.5f
                    setDrawCircles(false)
                    setDrawCircleHole(false)
                    mode = LineDataSet.Mode.CUBIC_BEZIER
                    setDrawFilled(true)
                    fillColor = lineChartColor
                    fillAlpha = 40
                }
                chart.data = LineData(dataSet)
                chart.xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels)

                chart.axisLeft.removeAllLimitLines()
                when (title) {
                    "Suhu (°C)" -> { chart.axisLeft.axisMinimum = 10f; chart.axisLeft.axisMaximum = 40f }
                    "pH" -> { chart.axisLeft.axisMinimum = 0f; chart.axisLeft.axisMaximum = 14f }
                    // --- PERBAIKAN 2: PANGGIL FUNGSI TANPA LABEL ---
                    "Tinggi Air (cm)" -> {
                        chart.axisLeft.axisMinimum = 0f; chart.axisLeft.axisMaximum = 40f
                        chart.axisLeft.addLimitLine(createLimitLine(15f))
                    }
                    "Ketersediaan Pakan (%)" -> {
                        chart.axisLeft.axisMinimum = 0f; chart.axisLeft.axisMaximum = 100f
                        chart.axisLeft.addLimitLine(createLimitLine(20f))
                    }
                    // --- AKHIR PERBAIKAN 2 ---
                }

                chart.invalidate()
            }
        )
        if (entries.size <= 1 && entries.getOrNull(0)?.y == 0f) {
            Text("Belum ada data", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

private fun createLimitLine(value: Float): LimitLine {
    return LimitLine(value, "Min Aman").apply {
        lineWidth = 2f
        textSize = 10f
        enableDashedLine(10f, 10f, 0f)
        lineColor = android.graphics.Color.RED
        textColor = android.graphics.Color.RED
    }
}

private fun Long?.toFormattedDate(defaultText: String = "-"): String {
    if (this == null) return defaultText
    val date = Date(this)
    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return format.format(date)
}

private fun requestPermissionAndExport(
    context: Context,
    permissionLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    exportFunction: (Context, List<HistoryItem>) -> Unit,
    data: List<HistoryItem>
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        exportFunction(context, data)
    } else {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            exportFunction(context, data)
        } else {
            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }
}

@Composable
fun HistoryCard(item: HistoryItem) {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    sdf.timeZone = TimeZone.getTimeZone("UTC")

    val date = remember(item.timestamp) { sdf.format(Date(item.timestamp)) }
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Waktu: $date", style = MaterialTheme.typography.bodyMedium)
            Text("Suhu: ${String.format(Locale.US, "%.1f", item.temperature)} °C")
            Text("pH: ${String.format(Locale.US, "%.1f", item.ph)}")
            Text("Tinggi Air: ${String.format(Locale.US, "%.1f", item.waterLevel)} cm")
            Text("Ketersediaan Pakan: ${String.format(Locale.US, "%.1f", item.feedRemaining)} %")
        }
    }
}

