package com.example.apkoptimizador.worker

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.apkoptimizador.data.AUTO_MODE_ENABLED
import com.example.apkoptimizador.data.BATTERY_LOW_PERCENT
import com.example.apkoptimizador.data.LARGE_FILE_THRESHOLD_MB
import com.example.apkoptimizador.data.LAST_OPTIMIZATION_TIMESTAMP
import com.example.apkoptimizador.data.RAM_THRESHOLD_PERCENT
import com.example.apkoptimizador.data.TEMP_THRESHOLD_CELSIUS
import com.example.apkoptimizador.data.read
import com.example.apkoptimizador.data.write
import com.example.apkoptimizador.model.DeviceStats
import com.example.apkoptimizador.model.FileInfo
import com.example.apkoptimizador.util.DeviceStatsCollector
import com.example.apkoptimizador.util.deleteAppCache
import com.example.apkoptimizador.util.scanLargeFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OptimizationWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val autoEnabled = context.read(AUTO_MODE_ENABLED) ?: true
        if (!autoEnabled) return Result.success()

        val ramThreshold = context.read(RAM_THRESHOLD_PERCENT) ?: 15
        val tempThreshold = context.read(TEMP_THRESHOLD_CELSIUS) ?: 40
        val batteryLow = context.read(BATTERY_LOW_PERCENT) ?: 20
        val largeFileThresholdMb = context.read(LARGE_FILE_THRESHOLD_MB) ?: 100

        val stats = withContext(Dispatchers.Default) { DeviceStatsCollector.collect(context) }

        if (stats.ramAvailablePercent < ramThreshold.toFloat()) {
            context.deleteAppCache()
            sendNotification(
                context,
                "Memoria RAM baja",
                "Memoria disponible: ${stats.ramAvailablePercent.toInt()}%. Se limpió la caché de la app.",
                "LIBERAR_RAM"
            )
        }

        if (stats.batteryTemperatureCelsius > tempThreshold.toFloat() || stats.batteryLevelPercent < batteryLow) {
            sendNotification(
                context,
                "Atención: batería",
                "Temperatura ${stats.batteryTemperatureCelsius.toInt()}°C o carga ${stats.batteryLevelPercent}%. Abre ahorro de energía.",
                "OPEN_BATTERY_SETTINGS"
            )
        }

        try {
            val shouldClean = stats.ramAvailablePercent < 20f || stats.batteryTemperatureCelsius > 38f
            if (shouldClean) {
                context.deleteAppCache()
            }
            val aiDiagnosis = buildString {
                if (stats.ramAvailablePercent < 20f) {
                    append("⚠️ IA: RAM crítica (${String.format("%.0f", stats.ramAvailablePercent)}%). Limpieza automática ejecutada. ")
                } else if (stats.ramAvailablePercent < 40f) {
                    append("ℹ️ IA: RAM moderada (${String.format("%.0f", stats.ramAvailablePercent)}%). Cierra apps en segundo plano. ")
                }
                if (stats.batteryTemperatureCelsius > 38f) {
                    append("🌡️ IA: Temperatura alta (${String.format("%.1f", stats.batteryTemperatureCelsius)}°C). Espera a enfriar. ")
                } else if (stats.batteryTemperatureCelsius > 32f) {
                    append("🌡️ IA: Temperatura elevada (${String.format("%.1f", stats.batteryTemperatureCelsius)}°C). ")
                }
                if (stats.storageFreePercent < 15f) {
                    append("💾 IA: Almacenamiento bajo (${String.format("%.0f", stats.storageFreePercent)}%). Libera espacio. ")
                }
                if (isEmpty()) {
                    append("🎯 IA: Sistema óptimo para juegos. ")
                }
            }
            sendNotification(context, "Asistente IA Optimizador", aiDiagnosis, "IA_DIAGNOSIS")
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val largeFiles = withContext(Dispatchers.Default) { context.scanLargeFiles(largeFileThresholdMb) }
        if (largeFiles.isNotEmpty()) {
            saveLargeFiles(context, largeFiles)
        }

        context.write(LAST_OPTIMIZATION_TIMESTAMP, System.currentTimeMillis())
        return Result.success()
    }

    private suspend fun saveLargeFiles(context: Context, files: List<FileInfo>) {
        val json = files.joinToString(";") { "${it.name}|${it.path}|${it.sizeBytes}|${it.lastModified}" }
        context.write(com.example.apkoptimizador.data.LARGE_FILES_JSON, json)
    }

    private fun sendNotification(
        context: Context,
        title: String,
        body: String,
        actionId: String
    ) {
        val channelId = "apk_optimizer_channel"
        val manager = NotificationManagerCompat.from(context)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                android.app.NotificationChannel(channelId, "Monitoreo", android.app.NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Notificaciones del optimizador"
                }
            )
        }

        val mainIntent = Intent(context, com.example.apkoptimizador.ui.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("action_id", actionId)
        }

        val pendingIntent = android.app.PendingIntent.getActivity(
            context,
            0,
            mainIntent,
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        manager.notify(actionId.hashCode(), builder.build())
    }
}