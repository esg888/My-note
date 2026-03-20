package com.example.mynote.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object OAuthClient {
    private const val BASE_URL = "https://oauth.yandex.ru/"

    fun create(): YandexOAuthApi {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(YandexOAuthApi::class.java)
    }
}