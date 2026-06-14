package com.example.a209895_tanzubin_drnazatul_lab05.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * NETWORK MODULE
 * Provides a singleton Retrofit instance configured for the Gemini API.
 *
 * Equivalent role to PlantDatabase.getInstance() but for network access
 * instead of local storage.
 */
object NetworkModule {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    // Logging interceptor — useful for the Live Q&A to show raw request/response in Logcat.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)   // Vision requests can take longer
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val geminiApi: GeminiApiService by lazy {
        retrofit.create(GeminiApiService::class.java)
    }
}
