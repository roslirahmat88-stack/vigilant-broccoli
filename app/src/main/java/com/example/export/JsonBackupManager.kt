package com.example.export

import com.example.data.model.BackupData
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

object JsonBackupManager {
    private val writeMutex = Mutex()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(BackupData::class.java)

    suspend fun exportBackup(data: BackupData, targetFile: File): File = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            val jsonString = backupAdapter.toJson(data)
            val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
            tempFile.writeText(jsonString, Charsets.UTF_8)
            if (tempFile.exists()) {
                if (targetFile.exists()) targetFile.delete()
                tempFile.renameTo(targetFile)
            }
            targetFile
        }
    }

    suspend fun importBackup(sourceFile: File): BackupData? = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            runCatching {
                val jsonString = sourceFile.readText(Charsets.UTF_8)
                backupAdapter.fromJson(jsonString)
            }.getOrNull()
        }
    }
}
