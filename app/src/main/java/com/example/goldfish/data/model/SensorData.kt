package com.example.goldfish.data.model

data class SensorData(
    val temperature: Double = 0.0,
    val ph: Double = 0.0,
    //val turbidity: Double = 0.0,
    val waterLevel: Double = 0.0,
    val feedRemaining: Double = 0.0,
    val timestamp: Long = 0L,
    val formattedTime: String = ""
)
