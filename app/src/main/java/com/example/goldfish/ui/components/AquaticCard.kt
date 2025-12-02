package com.example.goldfish.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


enum class SensorStatus {
    SAFE, WARNING, DANGER
}

fun getStatusColor(status: SensorStatus): Color {
    return when (status) {
        SensorStatus.SAFE -> Color(0xFFB9FBC0)    // Hijau muda
        SensorStatus.WARNING -> Color(0xFFFFF3B0) // Kuning muda
        SensorStatus.DANGER -> Color(0xFFFFADAD)  // Merah muda
    }
}

@Composable
fun AquaticCard(
    title: String,
    value: String,
    icon: ImageVector,
    status: SensorStatus,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = getStatusColor(status)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = Color.Black
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = value,
                    fontSize = 14.sp
                )
            }
        }
    }
}
