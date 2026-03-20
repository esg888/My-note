package com.example.mynote.domain

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SyncManager(
    private val repository: DiaryRepository,
    private val diskRepository: DiskRepository
) {
    suspend fun sync() {
        // Получаем несинхронизированные записи
        val unsynced = repository.getUnsyncedEntries()
        for (entry in unsynced) {
            val success = diskRepository.uploadEntry(entry)
            if (success) {
                // Обновляем флаг synced
                repository.updateEntry(entry.copy(synced = true))
            }
        }
        // Здесь также можно реализовать скачивание новых файлов с диска
    }
}