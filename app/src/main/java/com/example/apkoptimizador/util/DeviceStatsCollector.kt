package com.example.apkoptimizador.util

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.example.apkoptimizador.model.DeviceStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DeviceStatsCollector {

    suspend fun collect(context: Context): DeviceStats = withContext(Dispatchers.Default) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 0
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val temp = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0f
        val voltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val health = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN) ?: BatteryManager.BATTERY_HEALTH_UNKNOWN

        val statFs = StatFs(Environment.getDataDirectory().path)
        val blockSize = statFs.blockSizeLong
        val totalBytes = blockSize * statFs.blockCountLong
        val freeBytes = blockSize * statFs.availableBlocksLong

        DeviceStats(
            ramTotalBytes = memInfo.totalMem,
            ramAvailableBytes = memInfo.availMem,
            ramUsedPercent = (1f - (memInfo.availMem.toFloat() / memInfo.totalMem.coerceAtLeast(1))) * 100f,
            ramAvailablePercent = (memInfo.availMem.toFloat() / memInfo.totalMem.coerceAtLeast(1)) * 100f,
            batteryTemperatureCelsius = temp,
            batteryVoltageMillivolts = voltage,
            batteryLevelPercent = if (scale > 0) level * 100 / scale else 0,
            batteryHealth = health,
            batteryHealthDescription = healthDescription(health),
            storageTotalBytes = totalBytes,
            storageFreeBytes = freeBytes,
            storageUsedPercent = if (totalBytes > 0) (1f - (freeBytes.toFloat() / totalBytes)) * 100f else 0f,
            storageFreePercent = if (totalBytes > 0) (freeBytes.toFloat() / totalBytes) * 100f else 0f
        )
    }

    private fun healthDescription(health: Int): String = when (health) {
        BatteryManager.BATTERY_HEALTH_GOOD -> "Buena"
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Sobrecalentada"
        BatteryManager.BATTERY_HEALTH_DEAD -> "Muerta"
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Sobrevoltaje"
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Falla no especificada"
        BatteryManager.BATTERY_HEALTH_COLD -> "Fría"
        BatteryManager.BATTERY_HEALTH_UNKNOWN -> "Desconocida"
        else -> "Desconocida"
    }
}