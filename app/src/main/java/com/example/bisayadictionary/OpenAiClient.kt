package com.example.bisayadictionary

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object OpenAiClient {
    private const val OPENAI_BASE_URL = "https://api.openai.com/"

    private val retrofit = Retrofit.Builder()
        .baseUrl(OPENAI_BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val openAiApi: OpenAiApi = retrofit.create(OpenAiApi::class.java)
}