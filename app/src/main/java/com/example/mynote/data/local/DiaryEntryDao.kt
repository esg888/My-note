package com.example.mynote.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryEntryDao {
    @Insert
    suspend fun insert(entry: DiaryEntry)

    @Update
    suspend fun update(entry: DiaryEntry)

    @Delete
    suspend fun delete(entry: DiaryEntry)

    @Query("SELECT * FROM entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<DiaryEntry>> // Flow позволяет автоматически обновлять UI

    @Query("SELECT * FROM entries WHERE synced = 0")
    suspend fun getUnsyncedEntries(): List<DiaryEntry>

    @Query("SELECT * FROM entries WHERE id = :id")
    suspend fun getEntryById(id: Long): DiaryEntry?
}