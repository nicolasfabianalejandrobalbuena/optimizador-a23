package com.example.apkoptimizador

import android.app.Application
import com.example.apkoptimizador.data.defaults

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        defaults()
    }
}