package com.example.bisayadictionary.adapter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.bisayadictionary.R
import java.text.SimpleDateFormat
import java.util.*

// Data class to hold our message content and type
data class ChatMessage(val text: String, val isUser: Boolean, val timestamp: Long = System.currentTimeMillis())

class ChatAdapter(private val messages: MutableList<ChatMessage>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // Define constants for the view types
    private val VIEW_TYPE_USER = 1
    private val VIEW_TYPE_BOT = 2

    // ViewHolder for User messages
    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userMessage: TextView = itemView.findViewById(R.id.user_message_textview)
        val userTimestamp: TextView = itemView.findViewById(R.id.user_timestamp)
    }

    // ViewHolder for Bot messages
    inner class BotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val botMessage: TextView = itemView.findViewById(R.id.bot_message_textview)
        val copyIcon: ImageView = itemView.findViewById(R.id.copy_icon)
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) {
            VIEW_TYPE_USER
        } else {
            VIEW_TYPE_BOT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_USER) {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_item_user, parent, false)
            UserViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_item_bot, parent, false)
            BotViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        val formattedTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp))

        if (holder is UserViewHolder) {
            holder.userMessage.text = message.text
            holder.userTimestamp.text = formattedTime
        } else if (holder is BotViewHolder) {
            holder.botMessage.text = message.text
            holder.copyIcon.setOnClickListener {
                val clipboard = holder.itemView.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Copied Text", message.text)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(holder.itemView.context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int {
        return messages.size
    }
}