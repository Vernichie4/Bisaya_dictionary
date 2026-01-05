package com.example.bisayadictionary

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

object RetrofitInstance {
    // Base URL for the OpenAI API
    private const val OPENAI_BASE_URL = "https://api.openai.com/"

    // Function to create a Retrofit instance
    private fun getInstance(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Instance for your existing dictionary API
    val dictionaryApi: DictionaryApi = getInstance("https://api.dictionaryapi.dev/api/v2/entries/")
        .create(DictionaryApi::class.java)

    // ✨ NEW: Instance for the OpenAI API
    val openAiApi: OpenAiApi = getInstance(OPENAI_BASE_URL)
        .create(OpenAiApi::class.java)
}

/**
 * Defines the API for OpenAI's Chat Completions.
 * This should be in its own file (OpenAiApi.kt), but placing it here works too.
 */
interface OpenAiApi {
    @POST("v1/chat/completions")
    suspend fun getChatCompletion(
        @Header("Authorization") apiKey: String,
        @Body request: OpenAiRequest
    ): Response<OpenAiResponse>
}