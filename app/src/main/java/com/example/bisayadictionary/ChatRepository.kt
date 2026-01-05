package com.example.bisayadictionary

import com.example.bisayadictionary.adapter.ChatMessage

// Simple in-memory singleton to hold chat messages
// This will persist as long as the app is running
object ChatRepository {
    val messages = mutableListOf<ChatMessage>()

    fun addMessage(message: ChatMessage) {
        messages.add(message)
    }

    fun clearMessages() {
        messages.clear()
    }
}