package com.example.apkoptimizador.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.example.apkoptimizador.data.defaults
import com.example.apkoptimizador.worker.OptimizationWorker
import java.util.concurrent.TimeUnit

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED) {
            context.defaults()
            scheduleOptimizationWork(context)
        }
    }

    private fun scheduleOptimizationWork(context: Context) {
        val request = PeriodicWorkRequest.Builder(
            OptimizationWorker::class.java,
            30,
            TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "optimization_periodic",
                ExistingPeriodicWorkPolicy.REPLACE,
                request
            )
    }
}