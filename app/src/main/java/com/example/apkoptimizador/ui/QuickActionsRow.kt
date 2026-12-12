package com.example.apkoptimizador.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun QuickActionsRow(
    onClearCache: () -> Unit,
    onBattery: () -> Unit,
    onApps: () -> Unit,
    onStorage: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActionButton(text = "Liberar RAM", onClick = onClearCache)
        ActionButton(text = "Batería", onClick = onBattery)
        ActionButton(text = "Aplicaciones", onClick = onApps)
        ActionButton(text = "Almacenamiento", onClick = onStorage)
    }
}

@Composable
private fun ActionButton(text: String, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.weight(1f)
    ) {
        Text(text = text)
    }
}