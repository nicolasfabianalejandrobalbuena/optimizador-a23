@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.apkoptimizador.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.compose.runtime.collectAsState
import com.example.apkoptimizador.data.AUTO_MODE_ENABLED
import com.example.apkoptimizador.data.GAME_MODE_ENABLED
import com.example.apkoptimizador.data.dataStore
import com.example.apkoptimizador.data.read
import com.example.apkoptimizador.data.write
import com.example.apkoptimizador.model.DeviceStats
import com.example.apkoptimizador.model.FileInfo
import com.example.apkoptimizador.util.DeviceStatsCollector
import com.example.apkoptimizador.util.deleteAppCache
import com.example.apkoptimizador.util.openAppsSettings
import com.example.apkoptimizador.util.openBatterySettings
import com.example.apkoptimizador.util.openStorageSettings
import com.example.apkoptimizador.util.scanLargeFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val statsState = remember { mutableStateOf<DeviceStats?>(null) }
    val largeFilesState = remember { mutableStateOf<List<FileInfo>>(emptyList()) }
    val autoMode = context.rememberDataStoreValue(AUTO_MODE_ENABLED, true)
    val gameMode = context.rememberDataStoreValue(GAME_MODE_ENABLED, false)

    fun openGameBooster() {
        try {
            var intent = context.packageManager.getLaunchIntentForPackage("com.samsung.android.game.gamehome")
            if (intent == null) {
                intent = context.packageManager.getLaunchIntentForPackage("com.samsung.android.game.gametools")
            }
            if (intent == null) {
                intent = Intent(Settings.ACTION_APPLICATION_SETTINGS)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAIDiagnosis(stats: DeviceStats): String {
        try {
            val builder = StringBuilder()
            if (stats.ramAvailablePercent < 20f) {
                builder.append("⚠️ RAM crítica: ${String.format("%.0f", stats.ramAvailablePercent)}% libre. ")
                builder.append("Limpieza recomendada para jugar. ")
            } else if (stats.ramAvailablePercent < 40f) {
                builder.append("ℹ️ RAM moderada: ${String.format("%.0f", stats.ramAvailablePercent)}% libre. ")
                builder.append("Cierra apps en segundo plano para ganar rendimiento. ")
            } else {
                builder.append("✅ RAM óptima: ${String.format("%.0f", stats.ramAvailablePercent)}% libre para juegos. ")
            }
            if (stats.batteryTemperatureCelsius > 38f) {
                builder.append("🌡️ Temperatura alta: ${String.format("%.1f", stats.batteryTemperatureCelsius)}°C. ")
                builder.append("Espera a que se enfríe antes de jugar intenso. ")
            } else if (stats.batteryTemperatureCelsius > 32f) {
                builder.append("🌡️ Temperatura elevada: ${String.format("%.1f", stats.batteryTemperatureCelsius)}°C. ")
            }
            if (stats.storageFreePercent < 15f) {
                builder.append("💾 Almacenamiento bajo: ${String.format("%.0f", stats.storageFreePercent)}% libre. ")
                builder.append("Libera espacio para evitar lag. ")
            }
            if (builder.isEmpty()) {
                builder.append("🎯 Sistema listo para jugar. Rendimiento óptimo detectado.")
            }
            return builder.toString()
        } catch (e: Exception) {
            e.printStackTrace()
            return "Diagnóstico no disponible temporalmente."
        }
    }

    fun refrescar() = scope.launch {
        val stats = withContext(Dispatchers.Default) { DeviceStatsCollector.collect(context) }
        withContext(Dispatchers.Main) { statsState.value = stats }
        val files = withContext(Dispatchers.Default) { context.scanLargeFiles(100) }
        withContext(Dispatchers.Main) { largeFilesState.value = files }
    }

    LaunchedEffect(Unit) {
        try {
            refrescar()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val stats = statsState.value ?: DeviceStats()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Optimizador Samsung") },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Panel de Monitoreo en Tiempo Real",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )

            AutoModeToggle(
                checked = autoMode,
                onCheckedChange = { checked ->
                    scope.launch {
                        context.write(AUTO_MODE_ENABLED, checked)
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = gameMode,
                    onCheckedChange = { checked ->
                        scope.launch {
                            try {
                                context.write(GAME_MODE_ENABLED, checked)
                                if (checked) {
                                    context.deleteAppCache()
                                    refrescar()
                                    Toast.makeText(context, "Modo Gamer Activado", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedTrackColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Modo Gamer (Game Booster)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (gameMode) "Activo - Optimizado para juegos" else "Inactivo",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (gameMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = {
                        try {
                            openGameBooster()
                            Toast.makeText(context, "Abriendo Samsung Game Launcher...", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    content = { Text("Abrir Juegos") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StatsCards(stats = stats)

            Spacer(modifier = Modifier.height(20.dp))

            QuickActionsRow(
                onClearCache = {
                    try {
                        context.deleteAppCache()
                        refrescar()
                        Toast.makeText(context, "Optimizando RAM...", Toast.LENGTH_SHORT).show()
                        val loolIntent = context.packageManager.getLaunchIntentForPackage("com.samsung.android.lool")
                        if (loolIntent != null) {
                            loolIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(loolIntent)
                        } else {
                            val memIntent = Intent(Settings.ACTION_MEMORY_CARD_SETTINGS)
                            if (memIntent.resolveActivity(context.packageManager) != null) {
                                memIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(memIntent)
                            } else {
                                val settingsIntent = Intent(Settings.ACTION_SETTINGS)
                                settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(settingsIntent)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                onBattery = { context.openBatterySettings() },
                onApps = { context.openAppsSettings() },
                onStorage = { context.openStorageSettings() },
                onGameMode = {
                    scope.launch {
                        try {
                            val newMode = !gameMode
                            context.write(GAME_MODE_ENABLED, newMode)
                            if (newMode) {
                                context.deleteAppCache()
                                refrescar()
                                Toast.makeText(context, "Modo Gamer Activado", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🤖 Asistente IA Optimizador",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = getAIDiagnosis(stats),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (stats.ramAvailablePercent < 20f || stats.batteryTemperatureCelsius > 38f) {
                        FilledTonalButton(
                            onClick = {
                                try {
                                    context.deleteAppCache()
                                    refrescar()
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            },
                            content = { Text("Limpiar caché ahora") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Archivos grandes detectados (+100 MB)",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )

            if (largeFilesState.value.isEmpty()) {
                Text(
                    text = "No se encontraron archivos temporales grandes.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(largeFilesState.value) { file ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${String.format("%.2f", file.sizeMb)} MB • ${file.modifiedString}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        File(file.path).delete()
                                        refrescar()
                                    },
                                    content = { Text("Eliminar") }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun <T> Context.rememberDataStoreValue(key: Preferences.Key<T>, default: T): T {
    val valueFlow = dataStore.data.map { prefs -> prefs[key] ?: default }
    return valueFlow.collectAsState(initial = default).value
}