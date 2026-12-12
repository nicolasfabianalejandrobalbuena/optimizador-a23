package com.example.apkoptimizador.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

fun Context.openBatterySettings() {
    val intent = Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } else {
        startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

fun Context.openAppsSettings() {
    val intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
    if (intent.resolveActivity(packageManager) == null) {
        intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
        intent.data = Uri.fromParts("package", packageName, null)
    }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

fun Context.openStorageSettings() {
    startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}