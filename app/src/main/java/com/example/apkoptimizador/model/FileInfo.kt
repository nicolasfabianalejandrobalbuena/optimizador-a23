package com.example.apkoptimizador.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FileInfo(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModified: Long
) {
    val sizeMb: Float get() = sizeBytes / (1024f * 1024f)

    val modifiedString: String get() =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(lastModified))
}