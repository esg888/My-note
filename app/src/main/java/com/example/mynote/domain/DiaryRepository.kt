package com.example.mynote.domain

import com.example.mynote.data.local.DiaryEntry
import com.example.mynote.data.local.DiaryEntryDao
import kotlinx.coroutines.flow.Flow

class DiaryRepository(private val dao: DiaryEntryDao) {

    fun getAllEntries(): Flow<List<DiaryEntry>> = dao.getAllEntries()

    suspend fun insertEntry(entry: DiaryEntry) = dao.insert(entry)

    suspend fun updateEntry(entry: DiaryEntry) = dao.update(entry)

    suspend fun deleteEntry(entry: DiaryEntry) = dao.delete(entry)

    suspend fun getUnsyncedEntries(): List<DiaryEntry> = dao.getUnsyncedEntries()

    suspend fun getEntryById(id: Long): DiaryEntry? = dao.getEntryById(id)
}