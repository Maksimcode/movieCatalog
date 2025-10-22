package com.example.moviecatalog.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val BASE_URL = "https://react-midterm.kreosoft.space/api/"
private val json = Json { ignoreUnknownKeys = true }
private val jsonMediaType = "application/json".toMediaType()

class AppNetworkProvider(private val okHttpClient: OkHttpClient) {


    private val retrofit = Retrofit.Builder()
        .client(okHttpClient)
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory(jsonMediaType))
        .build()

    val appApi: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

}