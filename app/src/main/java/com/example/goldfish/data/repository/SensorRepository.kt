package com.example.goldfish.data.repository

import com.example.goldfish.data.model.SensorData
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

object SensorRepository {

    private val historyRef = FirebaseDatabase.getInstance().getReference("history")

    fun saveSensorDataToHistory(data: SensorData) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
        historyRef.child(timestamp).setValue(data)
    }
}
