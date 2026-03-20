package com.example.mynote.domain

import com.example.mynote.data.local.DiaryEntry
import com.example.mynote.data.remote.DiskApiClient
import com.example.mynote.data.remote.YandexDiskApi
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class DiskRepository(private val token: String) {

    private val api: YandexDiskApi = DiskApiClient.create(token)

    suspend fun uploadEntry(entry: DiaryEntry): Boolean {
        val fileName = "entry_${entry.id}_${entry.timestamp}.txt"
        val path = "app:/$fileName" // если использовали app_folder, то путь будет "app:/"
        // Получаем ссылку для загрузки
        val uploadResponse = api.getUploadLink("OAuth $token", path)
        if (!uploadResponse.isSuccessful) return false
        val uploadUrl = uploadResponse.body()?.href ?: return false

        // Создаём тело запроса из текста
        val content = "${entry.title}\n\n${entry.content}"
        val requestBody = content.toRequestBody("text/plain".toMediaType())

        // Загружаем
        val uploadResult = api.uploadFile(uploadUrl, requestBody)
        return uploadResult.isSuccessful
    }

    suspend fun downloadEntry(remotePath: String): String? {
        // Получаем ссылку на скачивание
        val downloadLinkResponse = api.getDownloadLink("OAuth $token", remotePath)
        if (!downloadLinkResponse.isSuccessful) return null
        val downloadUrl = downloadLinkResponse.body()?.href ?: return null

        // Скачиваем
        val downloadResult = api.downloadFile(downloadUrl)
        return if (downloadResult.isSuccessful) {
            downloadResult.body()?.string()
        } else null
    }

    // Другие методы: получить список файлов, удалить и т.д.
}