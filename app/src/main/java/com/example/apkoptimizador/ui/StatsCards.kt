package com.example.apkoptimizador.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apkoptimizador.model.DeviceStats

@Composable
fun StatsCards(stats: DeviceStats) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(title = "RAM libre", value = "${String.format("%.0f", stats.ramAvailablePercent)}%", subtitle = "${formatBytes(stats.ramAvailableBytes)} / ${formatBytes(stats.ramTotalBytes)}", modifier = Modifier.weight(1f))
            StatCard(title = "Temp. batería", value = "${String.format("%.1f", stats.batteryTemperatureCelsius)}°C", subtitle = "Voltaje: ${stats.batteryVoltageMillivolts} mV", modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(title = "Salud", value = stats.batteryHealthDescription, subtitle = "Carga: ${stats.batteryLevelPercent}%", modifier = Modifier.weight(1f))
            StatCard(title = "Almacenamiento", value = "${String.format("%.0f", stats.storageFreePercent)}% libre", subtitle = "${formatBytes(stats.storageFreeBytes)} / ${formatBytes(stats.storageTotalBytes)}", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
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
    return "${String.format("%.1f", mb)} MB"
}