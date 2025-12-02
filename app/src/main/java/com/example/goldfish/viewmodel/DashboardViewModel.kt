package com.example.goldfish.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.goldfish.data.model.SensorData
import com.example.goldfish.utils.NotificationHelper
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.google.firebase.database.ValueEventListener
import com.example.goldfish.viewmodel.SystemConfig

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val _sensorData = MutableStateFlow(SensorData())
    val sensorData: StateFlow<SensorData> = _sensorData

    private val _configState = MutableStateFlow(SystemConfig()) // Data config default
    val configState: StateFlow<SystemConfig> = _configState

    private val databaseRef: DatabaseReference =
        FirebaseDatabase.getInstance("https://goldfish-01-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("sensors")

    private val configRef: DatabaseReference =
        FirebaseDatabase.getInstance("https://goldfish-01-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("autoControl/config")
    private var listenerAttached = false
    private var isConfigLoaded = false

    // Simpan status dan nilai sebelumnya
    companion object {
        private val alertStatus = mutableMapOf(
            "temperature" to false,
            "ph" to false,
            "waterLevel" to false,
            "feedRemaining" to false
        )
    }

    init {
        fetchSensorData()
        loadConfigData()
    }
    private fun loadConfigData() {
        // Gunakan addValueEventListener agar pengaturan berubah secara real-time
        configRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val config = snapshot.getValue(SystemConfig::class.java)
                    if (config != null) {
                        _configState.value = config
                        isConfigLoaded = true
                    }
                } catch (e: Exception) {
                    //Log.e("DashboardViewModel", "Gagal parsing config: ${e.message}")
                }
            }
            override fun onCancelled(error: DatabaseError) {
                //Log.w("DashboardViewModel", "Gagal memuat config: ${error.message}")
            }
        })
    }

    private fun fetchSensorData() {
        if (listenerAttached) return
        listenerAttached = true

        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val temperature = (snapshot.child("temperature").value as? Number)?.toDouble() ?: 0.0
                val ph = (snapshot.child("ph").value as? Number)?.toDouble() ?: 0.0
                //Log.d("LatencyTest", "END_MONITOR: " + System.currentTimeMillis())
                val waterLevel = (snapshot.child("waterLevel").value as? Number)?.toDouble() ?: 0.0
                val feedRemaining = (snapshot.child("feedRemaining").value as? Number)?.toDouble() ?: 0.0
                val currentData = _sensorData.value

                val newData = currentData.copy(
                    temperature = temperature,
                    ph = ph,
                    waterLevel = waterLevel,
                    feedRemaining = feedRemaining
                )

                viewModelScope.launch {
                    _sensorData.emit(newData)
                    checkForAlerts(newData)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                //Log.e("FirebaseError", "Error reading Firebase: ${error.message}")
            }
        })
    }

    private fun checkForAlerts(data: SensorData) {
        if (!isConfigLoaded) return
        val context = getApplication<Application>()
        val config = _configState.value

        val rules = listOf(
            Triple("temperature", data.temperature, config.safeTempMin..config.safeTempMax),
            Triple("ph", data.ph, config.safePhMin..config.safePhMax),
            Triple("waterLevel", data.waterLevel, config.safeWaterLevelMin..config.safeWaterLevelMax),
            Triple("feedRemaining", data.feedRemaining, 30.0..100.0)
        )

        val messages = mutableListOf<String>()
        var shouldSendNotification = false

        for ((key, value, safeRange) in rules) {
            val isSafe = value in safeRange
            val wasAlerting = alertStatus[key] ?: false

            if (!isSafe) {
                if (!wasAlerting) {
                    shouldSendNotification = true
                    val message = when (key) {
                        "temperature" -> "Suhu: %.2f°C".format(value)
                        "ph" -> "pH: %.2f".format(value)
                        "waterLevel" -> "Tinggi air: %.2f cm".format(value)
                        "feedRemaining" -> "Ketersediaan pakan: %.1f%%".format(value)
                        else -> "$key: %.2f".format(value)
                    }
                    messages.add("- $message")
                }
                alertStatus[key] = true
            } else {
                alertStatus[key] = false
            }
        }

        if (shouldSendNotification && messages.isNotEmpty()) {
            val title = "⚠️ ${messages.size} parameter tidak normal"
            val body = messages.joinToString("\n")
            NotificationHelper.showNotification(context, title, body)
        }
    }
}
