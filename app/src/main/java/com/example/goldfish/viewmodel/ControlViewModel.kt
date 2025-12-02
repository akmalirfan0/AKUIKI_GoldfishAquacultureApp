package com.example.goldfish.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase

// Data class untuk mempermudah pengelolaan data jadwal di UI
data class Jadwal(
    val jam: String = "07",
    val menit: String = "00",
    val isEnabled: Boolean = false // Penanda apakah jadwal ini aktif
)

class ControlViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance("https://goldfish-01-default-rtdb.asia-southeast1.firebasedatabase.app/")
    private val manualControlRef = database.getReference("manualControl")
    private val systemRef = database.getReference("system")
    private val autoControlRef = database.getReference("autoControl")

    fun triggerManualFeeding() {
        //Log.d("LatencyTest", "START_CONTROL: " + System.currentTimeMillis())
        manualControlRef.child("feedNow").setValue(true)
    }

    fun triggerWaterChange() {
        manualControlRef.child("changeWaterNow").setValue(true)
    }

    fun triggerEmergencyStop(isEmergency: Boolean) {
        systemRef.child("emergencyStop").setValue(isEmergency)
    }

    fun updateSchedule(berat: String, jadwalList: List<Jadwal>) {
        val scheduleMap = mutableMapOf<String, Any>()
        scheduleMap["berat"] = berat.toDoubleOrNull() ?: 200.0

        jadwalList.forEachIndexed { index, jadwal ->
            val jadwalData = if (jadwal.isEnabled) {
                mapOf(
                    "jam" to (jadwal.jam.toIntOrNull() ?: 7),
                    "menit" to (jadwal.menit.toIntOrNull() ?: 0)
                )
            } else {
                mapOf(
                    "jam" to 99,
                    "menit" to 0
                )
            }
            scheduleMap["jadwal${index + 1}"] = jadwalData
        }

        autoControlRef.child("autoFeeding").setValue(scheduleMap)
    }
}
