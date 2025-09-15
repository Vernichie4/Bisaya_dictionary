// app/src/main/java/com/your_package_name/dictionaryapp/adapter/ExampleAdapter.kt
package com.example.bisayadictionary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bisayadictionary.R// Make sure this points to your R file
import com.example.bisayadictionary.ExampleItem

class ExampleAdapter(private var examples: List<ExampleItem>) :
    RecyclerView.Adapter<ExampleAdapter.ExampleViewHolder>() {

    // ViewHolder class to hold references to the views for each item
    class ExampleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val languageTextView: TextView = itemView.findViewById(R.id.languageTextView)
        val exampleTextView: TextView = itemView.findViewById(R.id.exampleTextView)
    }

    // Creates new ViewHolders (invoked by the layout manager)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExampleViewHolder {
        // Inflate the layout for a single example item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_example, parent, false) // We'll create item_example.xml next
        return ExampleViewHolder(view)
    }

    // Replaces the content of a view (invoked by the layout manager)
    override fun onBindViewHolder(holder: ExampleViewHolder, position: Int) {
        val currentItem = examples[position]
        holder.languageTextView.text = currentItem.language
        holder.exampleTextView.text = currentItem.example
    }

    // Returns the size of your dataset (invoked by the layout manager)
    override fun getItemCount(): Int {
        return examples.size
    }

    // Method to update the data in the adapter and refresh the RecyclerView
    fun updateExamples(newExamples: List<ExampleItem>) {
        examples = newExamples
        notifyDataSetChanged() // Notifies the adapter that the data has changed
    }
}
