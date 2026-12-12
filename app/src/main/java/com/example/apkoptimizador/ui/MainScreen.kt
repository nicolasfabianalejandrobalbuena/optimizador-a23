@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.apkoptimizador.ui

import android.content.Context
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
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.compose.runtime.collectAsState
import com.example.apkoptimizador.data.AUTO_MODE_ENABLED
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

            Spacer(modifier = Modifier.height(16.dp))

            StatsCards(stats = stats)

            Spacer(modifier = Modifier.height(20.dp))

            QuickActionsRow(
                onClearCache = {
                    context.deleteAppCache()
                    refrescar()
                },
                onBattery = { context.openBatterySettings() },
                onApps = { context.openAppsSettings() },
                onStorage = { context.openStorageSettings() }
            )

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