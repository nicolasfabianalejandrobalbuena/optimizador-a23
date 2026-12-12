package com.example.apkoptimizador.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.apkoptimizador.App
import com.example.apkoptimizador.data.defaults
import com.example.apkoptimizador.ui.theme.ApkOptimizadorTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            (application as App).defaults()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        setContent {
            ApkOptimizadorTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainScreen()
                }
            }
        }
    }
}