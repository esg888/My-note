package com.example.mynote.data.remote

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface YandexDiskApi {
    @GET("resources/files")
    suspend fun getFiles(
        @Header("Authorization") authHeader: String,
        @Query("limit") limit: Int = 100
    ): Response<FilesResourceResponse>

    @GET("resources/download")
    suspend fun getDownloadLink(
        @Header("Authorization") authHeader: String,
        @Query("path") path: String
    ): Response<LinkResponse>

    @GET("resources/upload")
    suspend fun getUploadLink(
        @Header("Authorization") authHeader: String,
        @Query("path") path: String,
        @Query("overwrite") overwrite: Boolean = true
    ): Response<LinkResponse>

    @PUT
    suspend fun uploadFile(
        @Url url: String,
        @Body body: RequestBody
    ): Response<ResponseBody>

    @Streaming
    @GET
    suspend fun downloadFile(
        @Url url: String
    ): Response<ResponseBody>
}

data class LinkResponse(val href: String, val method: String)
data class FilesResourceResponse(val items: List<YandexFile>)
data class YandexFile(val name: String, val path: String, val modified: String)