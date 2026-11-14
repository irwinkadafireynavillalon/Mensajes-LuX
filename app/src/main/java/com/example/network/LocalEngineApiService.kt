package com.example.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class LocalPromptRequest(
    val prompt: String,
    val model: String = "kdf-lux-local",
    val stream: Boolean = false
)

data class LocalPromptResponse(
    val response: String?,
    val reply: String?,
    val translation: String?,
    val status: String?
)

interface LocalEngineApi {
    @GET("health")
    suspend fun checkHealth(): LocalPromptResponse

    @POST("api/generate")
    suspend fun generate(@Body request: LocalPromptRequest): LocalPromptResponse

    @POST("api/smart_reply")
    suspend fun smartReply(@Body request: LocalPromptRequest): LocalPromptResponse
}

object LocalEngineClient {
    var baseUrl: String = "http://127.0.0.1:8080/"
        private set

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()

    private var retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    fun updateBaseUrl(newUrl: String) {
        baseUrl = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    val api: LocalEngineApi
        get() = retrofit.create(LocalEngineApi::class.java)
}
