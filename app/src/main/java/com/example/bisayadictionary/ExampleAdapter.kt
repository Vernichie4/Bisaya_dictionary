package com.example.bisayadictionary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bisayadictionary.R
import com.example.bisayadictionary.ExampleItem

class ExampleAdapter(private var examples: List<ExampleItem>) :
    RecyclerView.Adapter<ExampleAdapter.ExampleViewHolder>() {

    // ViewHolder class to hold references to the views for each item
    class ExampleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val languageTextView: TextView = itemView.findViewById(R.id.languageTextView)
        val exampleTextView: TextView = itemView.findViewById(R.id.exampleTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExampleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_example, parent, false)
        return ExampleViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExampleViewHolder, position: Int) {
        val currentItem = examples[position]
        holder.languageTextView.text = currentItem.language ?: ""
        holder.exampleTextView.text = currentItem.example ?: ""
    }

    override fun getItemCount(): Int = examples.size

    fun updateExamples(newExamples: List<ExampleItem>) {
        examples = newExamples
        notifyDataSetChanged()
    }
}
