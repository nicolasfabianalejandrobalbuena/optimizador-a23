package com.example.apkoptimizador.model

import android.os.BatteryManager

data class DeviceStats(
    val ramTotalBytes: Long = 0,
    val ramAvailableBytes: Long = 0,
    val ramUsedPercent: Float = 0f,
    val ramAvailablePercent: Float = 0f,
    val batteryTemperatureCelsius: Float = 0f,
    val batteryVoltageMillivolts: Int = 0,
    val batteryLevelPercent: Int = 0,
    val batteryHealth: Int = BatteryManager.BATTERY_HEALTH_UNKNOWN,
    val batteryHealthDescription: String = "Desconocida",
    val storageTotalBytes: Long = 0,
    val storageFreeBytes: Long = 0,
    val storageUsedPercent: Float = 0f,
    val storageFreePercent: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun ramUsedBytes(): Long = ramTotalBytes - ramAvailableBytes
}