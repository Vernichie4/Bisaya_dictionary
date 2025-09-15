// app/src/main/java/com/example/bisayadictionary/MainActivity.kt
package com.example.bisayadictionary

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

import com.example.bisayadictionary.databinding.ActivityMainBinding // Import your binding class


import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import java.io.IOException
import java.nio.charset.Charset

class MainActivity2 : AppCompatActivity() {

    // Use ViewBinding for UI elements
    private lateinit var binding: ActivityMainBinding

    // Adapter for displaying examples
    private lateinit var adapter: ExampleAdapter // Changed to ExampleAdapter

    // List to hold all vocabulary loaded from JSON
    private var vocabList: List<WordEntry> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inflate the layout using ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize ExampleAdapter with an empty list initially
        adapter = ExampleAdapter(emptyList()) // Initialize with ExampleAdapter
        binding.meaningRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.meaningRecyclerView.adapter = adapter

        // Load vocabulary data from assets when the activity is created
        loadBisayaVocab()

        // Set up search button click listener using ViewBinding
        binding.searchBtn.setOnClickListener {
            val word = binding.searchInput.text.toString()
            searchWord(word) // Call searchWord for JSON lookup
        }

        // Optional: Set up search on Enter key press in the search input
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                searchWord(binding.searchInput.text.toString())
                true
            } else {
                false
            }
        }

        // Set up the listener for the 'pwdsinipa' button (assuming this navigates to CrosswordUI)
        binding.pwdsinipa.setOnClickListener {
            val intent = Intent(this, CrosswordUI::class.java)
            startActivity(intent)
        }

        // Listener for the 'savedIconButton' (if it's a separate button)
        // If 'pwdsinipa' is meant to be the savedIconButton, you can remove this block.

    }

    /**
     * Loads the Bisaya vocabulary from the JSON asset file asynchronously.
     */
    private fun loadBisayaVocab() {
        setInProgress(true) // Show progress bar during loading
        GlobalScope.launch(Dispatchers.IO) { // Perform I/O operation on a background thread
            var json: String? = null
            try {
                // Read JSON from assets
                val inputStream = assets.open("bisaya_vocab_master.json")
                val size = inputStream.available()
                val buffer = ByteArray(size)
                inputStream.read(buffer)
                inputStream.close()
                json = String(buffer, Charset.forName("UTF-8"))

                // Parse JSON using Gson
                val listType = object : TypeToken<List<WordEntry>>() {}.type
                vocabList = Gson().fromJson(json, listType)

                withContext(Dispatchers.Main) {
                    setInProgress(false) // Hide progress bar
                    Toast.makeText(applicationContext, "Vocabulary loaded successfully!", Toast.LENGTH_SHORT).show()
                }

            } catch (ex: IOException) {
                Log.e("MainActivity", "Error loading vocabulary: ${ex.message}", ex)
                withContext(Dispatchers.Main) {
                    setInProgress(false) // Hide progress bar
                    Toast.makeText(applicationContext, "Error loading vocabulary: ${ex.message}", Toast.LENGTH_LONG).show()
                }
            } catch (ex: Exception) {
                Log.e("MainActivity", "Error parsing vocabulary JSON: ${ex.message}", ex)
                withContext(Dispatchers.Main) {
                    setInProgress(false) // Hide progress bar
                    Toast.makeText(applicationContext, "Error parsing vocabulary data.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * Searches for a word in the loaded vocabulary and displays its details.
     * @param query The word entered by the user.
     */
    private fun searchWord(query: String) {
        val normalizedQuery = query.trim().lowercase() // Normalize search query

        if (normalizedQuery.isEmpty()) {
            Toast.makeText(this, "Please enter a word to search.", Toast.LENGTH_SHORT).show()
            clearDisplay()
            return
        }

        // Find the matching word (case-insensitive search on Bisaya word)
        val foundWord = vocabList.find { it.bisaya.lowercase() == normalizedQuery }

        if (foundWord != null) {
            setUi(foundWord) // Display the found word and its details
        } else {
            // Word not found
            clearDisplay()
            binding.wordTextview.text = "Word not found."
            binding.wordTextview.setTextColor(Color.RED)
            Toast.makeText(this, "Word not found in dictionary.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Updates the UI elements with the word definition from the JSON data.
     * @param wordEntry The WordEntry object containing the word and its examples.
     */
    private fun setUi(wordEntry: WordEntry) {
        binding.wordTextview.text = wordEntry.bisaya // Display the Bisaya word
        binding.wordTextview.setTextColor(Color.parseColor("#2196F3")) // Reset color if it was red

        // Using phoneticTextView for English Meaning as per previous layout
        binding.phoneticTextview.text = wordEntry.englishMeaning
        binding.phoneticTextview.setTextColor(Color.parseColor("#808080")) // Neutral color for meaning

        // Prepare example items for RecyclerView
        val examples = mutableListOf<ExampleItem>()
        examples.add(ExampleItem("Bisaya Example:", wordEntry.exampleBisaya))
        examples.add(ExampleItem("English Example:", wordEntry.exampleEnglish))
        examples.add(ExampleItem("Tagalog Example:", wordEntry.exampleTagalog))

        // Update the RecyclerView adapter
        adapter.updateExamples(examples) // Using updateExamples method of ExampleAdapter
    }

    /**
     * Controls the visibility of the search button and progress bar.
     * @param inProgress True to show progress bar and hide search button, false otherwise.
     */
    private fun setInProgress(inProgress: Boolean) {
        if (inProgress) {
            binding.searchBtn.visibility = View.INVISIBLE
            binding.progressBar.visibility = View.VISIBLE
            // Optionally clear previous results when loading starts
            clearDisplay()
        } else {
            binding.searchBtn.visibility = View.VISIBLE
            binding.progressBar.visibility = View.INVISIBLE
        }
    }

    /**
     * Clears the displayed word, phonetic, and meanings.
     */
    private fun clearDisplay() {
        binding.wordTextview.text = ""
        binding.phoneticTextview.text = ""
        adapter.updateExamples(emptyList()) // Clear RecyclerView data
    }
}
