package com.example.apkoptimizador.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.apkoptimizador.model.DeviceStats

@Composable
fun StatsCards(stats: DeviceStats) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(title = "RAM libre", value = "${stats.ramAvailablePercent.toString("0")}%", subtitle = "${formatBytes(stats.ramAvailableBytes)} / ${formatBytes(stats.ramTotalBytes)}")
        StatCard(title = "Temp. batería", value = "${stats.batteryTemperatureCelsius.toString("0.0")}°C", subtitle = "Voltaje: ${stats.batteryVoltageMillivolts} mV")
        StatCard(title = "Salud", value = stats.batteryHealthDescription, subtitle = "Carga: ${stats.batteryLevelPercent}%")
        StatCard(title = "Almacenamiento", value = "${stats.storageFreePercent.toString("0")}% libre", subtitle = "${formatBytes(stats.storageFreeBytes)} / ${formatBytes(stats.storageTotalBytes)}")
    }
}

@Composable
private fun StatCard(title: String, value: String, subtitle: String) {
    Card(
        modifier = Modifier.weight(1f),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun formatBytes(bytes: Long): String {
    val mb = bytes / 1024f / 1024f
    return "${mb.toString("0.##")} MB"
}