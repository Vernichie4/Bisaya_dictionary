package com.example.bisayadictionary

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bisayadictionary.adapter.ChatAdapter
import com.example.bisayadictionary.adapter.ChatMessage
import com.example.bisayadictionary.databinding.ActivityChatbotBinding
import kotlinx.coroutines.launch

class ChatbotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatbotBinding
    private lateinit var chatAdapter: ChatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatbotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupUI()

        // Add initial greeting only if the chat is empty
        if (ChatRepository.messages.isEmpty()) {
            addBotMessage("Kamústa! I'm UnsaBot, your Bisaya language assistant. How can I help you today?")
        }
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(ChatRepository.messages) // Use repository messages
        binding.chatRecyclerview.apply {
            layoutManager = LinearLayoutManager(this@ChatbotActivity)
            adapter = chatAdapter
        }
    }

    private fun setupUI() {
        // Handle Enter key to send
        binding.messageInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                handleUserInput()
                true
            } else {
                false
            }
        }

        // Setup send button
        binding.sendButton.setOnClickListener {
            handleUserInput()
        }

        // Setup clear button
        binding.clearButton.setOnClickListener {
            clearChat()
        }

        // Setup back button
        binding.backButton.setOnClickListener {
            finish()
        }

        // Show/hide empty state
        updateEmptyState()
    }

    private fun handleUserInput() {
        val userInput = binding.messageInput.text.toString().trim()
        if (userInput.isNotEmpty()) {
            addUserMessage(userInput)
            binding.messageInput.text.clear()

            // Show typing indicator
            showTypingIndicator()

            // Call API
            getBackendResponse(userInput)
        }
    }

    private fun showTypingIndicator() {
        binding.typingIndicator.visibility = View.VISIBLE
        scrollToBottom()
    }

    private fun getBackendResponse(userInput: String) {
        // Show typing indicator
        binding.typingIndicator.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val request = OpenAiRequest(
                    model = "gpt-3.5-turbo",
                    messages = listOf(
                        OpenAiMessage(
                            role = "system",
                            content = "You are UnsaBot, a helpful assistant for learning the Bisaya language. You are knowledgeable about Bisaya words, phrases, grammar, and culture. Respond in a friendly, educational manner."
                        ),
                        OpenAiMessage(role = "user", content = userInput)
                    )
                )

                val response = OpenAiClient.openAiApi.getChatCompletion(
                    apiKey = "Bearer ${BuildConfig.OPENAI_API_KEY}",
                    request = request
                )

                if (response.isSuccessful && response.body() != null) {
                    val botReply = response.body()!!.choices.firstOrNull()?.message?.content
                    addBotMessage(botReply ?: "Sorry, I couldn't generate a response.")
                } else {
                    showErrorDialog("Sorry, I'm having trouble connecting right now. Please try again. (Error code: ${response.code()})")
                }
            } catch (e: Exception) {
                showErrorDialog("Network error. Please check your internet connection and try again.")
            } finally {
                // Hide typing indicator
                binding.typingIndicator.visibility = View.GONE
            }
        }
    }

    private fun addUserMessage(text: String) {
        val message = ChatMessage(text, isUser = true)
        ChatRepository.addMessage(message)
        chatAdapter.notifyItemInserted(ChatRepository.messages.size - 1)
        scrollToBottom()
        updateEmptyState()
    }

    private fun addBotMessage(text: String) {
        val message = ChatMessage(text, isUser = false)
        ChatRepository.addMessage(message)
        chatAdapter.notifyItemInserted(ChatRepository.messages.size - 1)
        scrollToBottom()
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (ChatRepository.messages.isEmpty()) {
            binding.emptyState.visibility = View.VISIBLE
            binding.chatRecyclerview.visibility = View.GONE
        } else {
            binding.emptyState.visibility = View.GONE
            binding.chatRecyclerview.visibility = View.VISIBLE
        }
    }

    private fun clearChat() {
        ChatRepository.clearMessages()
        chatAdapter.notifyDataSetChanged()
        updateEmptyState()
        // Add initial greeting again
        addBotMessage("Kamústa! I'm UnsaBot. How can I help you learn Bisaya today?")
    }

    private fun scrollToBottom() {
        binding.chatRecyclerview.post {
            if (ChatRepository.messages.isNotEmpty()) {
                binding.chatRecyclerview.scrollToPosition(ChatRepository.messages.size - 1)
            }
        }
    }

    private fun showErrorDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Chatbot Error")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}