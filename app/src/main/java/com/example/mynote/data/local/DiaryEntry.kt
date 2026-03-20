package com.example.mynote.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val timestamp: Long, // время создания/изменения в миллисекундах
    val synced: Boolean = false // флаг: синхронизировано ли с Яндекс.Диском
)
