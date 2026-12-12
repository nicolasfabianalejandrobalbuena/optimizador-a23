package com.example.apkoptimizador.util

import android.content.Context
import com.example.apkoptimizador.model.FileInfo
import java.io.File

fun Context.deleteAppCache() {
    deleteDirRecursively(cacheDir)
    codeCacheDir?.let { deleteDirRecursively(it) }
}

fun Context.scanLargeFiles(thresholdMb: Long): List<FileInfo> {
    val thresholdBytes = thresholdMb * 1024 * 1024
    val files = mutableListOf<FileInfo>()

    val dirs = mutableListOf<File>()
    dirs.add(cacheDir)
    dirs.add(filesDir)
    noBackupFilesDir?.let { dirs.add(it) }
    externalCacheDir?.let { dirs.add(it) }
    getExternalFilesDirs(null)?.filterNotNull()?.forEach { dirs.add(it) }

    dirs.filter { it.exists() }.forEach { collectLargeFiles(it, thresholdBytes, files) }
    return files.sortedByDescending { it.sizeBytes }
}

private fun collectLargeFiles(dir: File, threshold: Long, sink: MutableList<FileInfo>) {
    dir.listFiles()?.forEach { file ->
        if (file.isDirectory) {
            collectLargeFiles(file, threshold, sink)
        } else if (file.length() > threshold) {
            sink.add(FileInfo(file.name, file.path, file.length(), file.lastModified()))
        }
    }
}

private fun deleteDirRecursively(dir: File?) {
    dir?.let {
        if (it.isDirectory) it.listFiles()?.forEach { deleteDirRecursively(it) }
        it.delete()
    }
}