package com.example.bisayadictionary

import com.google.gson.annotations.SerializedName// This file contains all the data models for parsing chatbot_api.json

data class ChatbotConfig(
    @SerializedName("bot_name")
    val botName: String,

    @SerializedName("responses")
    val responses: List<BotResponse>
)

data class BotResponse(
    @SerializedName("intent")
    val intent: String,

    @SerializedName("user_examples")
    val userExamples: List<String>,

    @SerializedName("bot_reply")
    val botReply: BotReply
)

data class BotReply(
    @SerializedName("Bisaya")
    val bisaya: List<String>,

    @SerializedName("English")
    val english: List<String>,

    @SerializedName("Tagalog")
    val tagalog: List<String>,

    @SerializedName("Tag-lish")
    val taglish: List<String>
)

// --- OpenAI API Models ---

// Data sent TO the API
data class OpenAiRequest(
    val model: String,
    val messages: List<OpenAiMessage>
)

data class OpenAiMessage(
    val role: String, // "user" or "assistant"
    val content: String
)

// Data received FROM the API
data class OpenAiResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: OpenAiMessage
)
