package com.example.goldfish.viewmodel

import android.util.Log
import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.PropertyName
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.google.firebase.database.Exclude

@Keep
data class SystemConfig(
    @get:PropertyName("kolamHeight") @set:PropertyName("kolamHeight")
    var kolamHeight: Any = 50.0,

    @get:PropertyName("phMin") @set:PropertyName("phMin")
    var phMin: Any = 6.0,

    @get:PropertyName("phMax") @set:PropertyName("phMax")
    var phMax: Any = 7.0,

    @get:PropertyName("tempMin") @set:PropertyName("tempMin")
    var tempMin: Any = 25.0,

    @get:PropertyName("tempMax") @set:PropertyName("tempMax")
    var tempMax: Any = 27.0,

    @get:PropertyName("waterLevelMin") @set:PropertyName("waterLevelMin")
    var waterLevelMin: Any = 40.0,

    @get:PropertyName("waterLevelMax") @set:PropertyName("waterLevelMax")
    var waterLevelMax: Any = 50.0,

    @get:PropertyName("scheduleIntervalDays") @set:PropertyName("scheduleIntervalDays")
    var scheduleIntervalDays: Any = 7L,

    @get:PropertyName("scheduleHour") @set:PropertyName("scheduleHour")
    var scheduleHour: Any = 18L,

    @get:PropertyName("scheduleMinute") @set:PropertyName("scheduleMinute")
    var scheduleMinute: Any = 0L
) {
    @Suppress("unused")
    constructor() : this(
        50.0, 6.0, 7.0, 25.0, 27.0, 40.0, 50.0, 7L, 18L, 0L
    )

    @get:Exclude
    val safeKolamHeight: Double get() = (kolamHeight as? Number)?.toDouble() ?: 50.0

    @get:Exclude
    val safePhMin: Double get() = (phMin as? Number)?.toDouble() ?: 6.0

    @get:Exclude
    val safePhMax: Double get() = (phMax as? Number)?.toDouble() ?: 7.0

    @get:Exclude
    val safeTempMin: Double get() = (tempMin as? Number)?.toDouble() ?: 25.0

    @get:Exclude
    val safeTempMax: Double get() = (tempMax as? Number)?.toDouble() ?: 27.0

    @get:Exclude
    val safeWaterLevelMin: Double get() = (waterLevelMin as? Number)?.toDouble() ?: 40.0

    @get:Exclude
    val safeWaterLevelMax: Double get() = (waterLevelMax as? Number)?.toDouble() ?: 50.0

    @get:Exclude
    val safeScheduleIntervalDays: Long get() = (scheduleIntervalDays as? Number)?.toLong() ?: 7L

    @get:Exclude
    val safeScheduleHour: Long get() = (scheduleHour as? Number)?.toLong() ?: 18L

    @get:Exclude
    val safeScheduleMinute: Long get() = (scheduleMinute as? Number)?.toLong() ?: 0L}


class SettingsViewModel : ViewModel() {

    private val configRef = FirebaseDatabase
        .getInstance("https://goldfish-01-default-rtdb.asia-southeast1.firebasedatabase.app/")
        .getReference("autoControl/config")

    private val _configState = MutableStateFlow(SystemConfig())
    val configState: StateFlow<SystemConfig> = _configState

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadSettings()
    }

    private fun loadSettings() {
        _isLoading.value = true
        configRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val config = snapshot.getValue(SystemConfig::class.java)
                    if (config != null) {
                        _configState.value = config
                    }
                } catch (e: Exception) {
                    Log.e("SettingsViewModel", "Gagal mem-parsing config: ${e.message}", e)
                }
                _isLoading.value = false
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("SettingsViewModel", "Gagal memuat config: ${error.message}")
                _isLoading.value = false
            }
        })
    }

    fun saveSettings(newConfig: SystemConfig, onComplete: (Boolean, String) -> Unit) {
        configRef.setValue(newConfig)
            .addOnSuccessListener {
                onComplete(true, "Pengaturan berhasil disimpan!")
            }
            .addOnFailureListener { e ->
                onComplete(false, "Gagal menyimpan: ${e.message}")
            }
    }
}