package com.example.bisayadictionary

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bisayadictionary.databinding.ActivityMainBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MeaningAdapter
    private lateinit var tts: TextToSpeech
    private var ttsInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize TTS engine
        tts = TextToSpeech(this, this)

        // ✅ IMPROVED: Initialize RecyclerView with enhanced adapter
        adapter = MeaningAdapter()

        // ✅ SET UP ALL CALLBACKS
        adapter.onSpeakButtonClick = { word ->
            speakWord(word)
        }

        adapter.onDefinitionClick = { meaning ->
            // Optional: Show detailed view or perform action when definition is clicked
            Toast.makeText(this, "Clicked: ${meaning.partOfSpeech}", Toast.LENGTH_SHORT).show()
        }

        adapter.onSynonymClick = { synonym ->
            // Auto-search when a synonym is clicked
            binding.searchInput.setText(synonym)
            getMeaningOnlineFirst(synonym)
        }

        binding.meaningRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.meaningRecyclerView.adapter = adapter

        // --- UNIFIED SEARCH BUTTON LOGIC ---
        binding.searchBtn.setOnClickListener {
            val word = binding.searchInput.text.toString().trim()
            if (word.isNotEmpty()) {
                // Always try to search online first for the best results.
                getMeaningOnlineFirst(word)
            } else {
                Toast.makeText(this, "Please enter a word", Toast.LENGTH_SHORT).show()
            }
        }

        // --- CLEAR BUTTON LOGIC ---
        binding.clearBtn.setOnClickListener {
            binding.searchInput.text.clear()
            clearUi()
        }

        // Show/hide clear button based on input
        binding.searchInput.addTextChangedListener {
            binding.clearBtn.visibility = if (it.isNullOrEmpty()) View.GONE else View.VISIBLE
        }

        // --- SPEAK BUTTON FUNCTIONALITY ---
        binding.speakButton.setOnClickListener {
            val wordToSpeak = binding.wordTextview.text.toString()
            if (wordToSpeak.isNotEmpty()) {
                speakWord(wordToSpeak)
            } else {
                Toast.makeText(this, "No word to speak", Toast.LENGTH_SHORT).show()
            }
        }

        // Navigation buttons remain the same
        binding.gameIcon.setOnClickListener {
            startActivity(Intent(this, LevelsActivity::class.java))
        }

        binding.chatbotIcon.setOnClickListener {
            startActivity(Intent(this, ChatbotActivity::class.java))
        }
    }

    // --- IMPROVED TTS INITIALIZATION WITH MULTI-LANGUAGE SUPPORT ---
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // *** Attempt to set Cebuano locale first ***
            val cebuanoLocale = Locale("ceb", "PH")
            var result = tts.setLanguage(cebuanoLocale)

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w("TTS", "Cebuano language not available, falling back to Filipino.")
                // If Cebuano is missing, try the more general Filipino/Tagalog locale as fallback
                result = tts.setLanguage(Locale("fil", "PH"))

                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Final fallback to US English
                    result = tts.setLanguage(Locale.US)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.e("TTS", "No supported TTS language found.")
                        Toast.makeText(this, "TTS language not supported", Toast.LENGTH_LONG).show()
                    } else {
                        Log.d("TTS", "TTS initialized with English fallback.")
                        ttsInitialized = true
                    }
                } else {
                    Log.d("TTS", "TTS initialized with Filipino fallback.")
                    ttsInitialized = true
                }
            } else {
                Log.d("TTS", "TTS initialized successfully with Cebuano.")
                ttsInitialized = true
            }
            binding.speakButton.isEnabled = ttsInitialized
        } else {
            Log.e("TTS", "TTS Initialization failed.")
            Toast.makeText(this, "TTS Initialization failed", Toast.LENGTH_LONG).show()
        }
    }

    // --- UNIFIED SEARCH FUNCTION ---
    private fun getMeaningOnlineFirst(word: String) {
        clearUi()
        setInProgress(true)

        // Use CoroutineScope for better lifecycle management
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Attempt online search
                val response = RetrofitInstance.dictionaryApi.getMeaning(word)
                if (response.isSuccessful && response.body() != null && response.body()!!.isNotEmpty()) {
                    setInProgress(false)
                    // If successful, display rich online data
                    response.body()?.first()?.let { setUiOnline(it) }
                } else {
                    // If online fails (not found, no internet), automatically try offline
                    searchOffline(word)
                }
            } catch (e: Exception) {
                // Any exception (like no internet) will also trigger an offline search
                Log.e("API_ERROR", "API call failed, trying offline. Error: ${e.message}")
                searchOffline(word)
            }
        }
    }

    // --- COMPREHENSIVE OFFLINE SEARCH ---
    private fun searchOffline(word: String) {
        try {
            val inputStream = assets.open("bisaya_vocab_master.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<VocabularyEntry>>() {}.type
            val vocabList: List<VocabularyEntry> = Gson().fromJson(json, listType)

            // ✅ CLEANER: Use the helper function
            val result = vocabList.find { it.matchesQuery(word) }

            setInProgress(false)

            if (result != null) {
                setUiOffline(result)
            } else {
                showEmptyState()
                Toast.makeText(this, "Word not found in any dictionary", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            setInProgress(false)
            showEmptyState()
            Log.e("OFFLINE_ERROR", "Error reading offline dictionary. Error: ${e.message}")
            Toast.makeText(this, "Error reading offline dictionary", Toast.LENGTH_SHORT).show()
        }
    }

    // --- UI UPDATE FOR ONLINE RESULTS ---
    private fun setUiOnline(response: WordResult) {
        binding.wordTextview.text = response.word
        binding.phoneticTextview.text = response.phonetic ?: ""
        binding.contentScrollView.visibility = View.VISIBLE
        binding.wordHeaderContainer.visibility = View.VISIBLE
        binding.meaningsContainer.visibility = View.VISIBLE // <--- NEW: Show the whole card
        binding.meaningsTitle.visibility = View.VISIBLE
        
        // ✅ IMPROVED: Update adapter with both meanings and the searched word
        adapter.updateNewData(response.meanings, response.word)

        binding.meaningRecyclerView.visibility = View.VISIBLE
        binding.explanationTextview.visibility = View.GONE
        binding.wordTextview.visibility = View.VISIBLE
        binding.phoneticTextview.visibility = View.VISIBLE
        binding.speakButton.visibility = View.VISIBLE

        binding.thesaurusContainer.visibility = View.GONE
        binding.examplesContainer.visibility = View.GONE
    }

    // --- COMPLETE UI UPDATE FOR OFFLINE RESULTS ---
    private fun setUiOffline(vocabularyEntry: VocabularyEntry) {
        binding.wordTextview.text = vocabularyEntry.getDisplayName()
        binding.phoneticTextview.text = vocabularyEntry.getDisplayDescription()
        binding.contentScrollView.visibility = View.VISIBLE
        binding.wordHeaderContainer.visibility = View.VISIBLE

        // Show explanation if available
        if (vocabularyEntry.explanation.isNotBlank()) {
            binding.meaningsContainer.visibility = View.VISIBLE // <--- NEW: Show Card
            binding.meaningsTitle.visibility = View.VISIBLE
            binding.explanationTextview.visibility = View.VISIBLE
            binding.explanationTextview.text = vocabularyEntry.explanation
        } else {
            binding.meaningsContainer.visibility = View.GONE // <--- NEW: Hide Card
        }

        // ✅ CLEANER: Use helper functions
        if (vocabularyEntry.hasThesaurusData()) {
            binding.thesaurusContainer.visibility = View.VISIBLE
            binding.synonymsTextView.text = if(vocabularyEntry.synonyms.isNotBlank())
                "Synonyms: ${vocabularyEntry.synonyms}" else ""
            binding.antonymsTextView.text = if(vocabularyEntry.antonyms.isNotBlank())
                "Antonyms: ${vocabularyEntry.antonyms}" else ""
        } else {
            binding.thesaurusContainer.visibility = View.GONE
        }

        // ✅ CLEANER: Use helper function for examples
        if (vocabularyEntry.hasExamples()) {
            binding.examplesContainer.visibility = View.VISIBLE
            // You could even create an adapter for these like in MainActivity2
            binding.exampleBisayaTextview.text = if (vocabularyEntry.exampleBisaya.isNotBlank())
                "Bisaya: ${vocabularyEntry.exampleBisaya}" else ""
            binding.exampleEnglishTextview.text = if (vocabularyEntry.exampleEnglish.isNotBlank())
                "English: ${vocabularyEntry.exampleEnglish}" else ""
            binding.exampleTagalogTextview.text = if (vocabularyEntry.exampleTagalog.isNotBlank())
                "Tagalog: ${vocabularyEntry.exampleTagalog}" else ""
        } else {
            binding.examplesContainer.visibility = View.GONE
        }

        binding.wordTextview.visibility = View.VISIBLE
        binding.phoneticTextview.visibility = View.VISIBLE
        binding.speakButton.visibility = View.VISIBLE
        binding.meaningRecyclerView.visibility = View.GONE
    }

    // --- SPEAK WORD FUNCTION ---
    private fun speakWord(text: String) {
        if (ttsInitialized) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        } else {
            Log.e("TTS", "TTS engine not ready.")
            Toast.makeText(this, "Speech engine not ready", Toast.LENGTH_SHORT).show()
        }
    }

    // --- UTILITY METHODS ---
    private fun clearUi() {
        binding.wordTextview.visibility = View.GONE
        binding.phoneticTextview.visibility = View.GONE
        binding.thesaurusContainer.visibility = View.GONE
        binding.meaningRecyclerView.visibility = View.GONE
        binding.explanationTextview.visibility = View.GONE
        binding.examplesContainer.visibility = View.GONE
        binding.speakButton.visibility = View.GONE
        binding.wordTextview.visibility = View.GONE
        binding.phoneticTextview.visibility = View.GONE
        binding.thesaurusContainer.visibility = View.GONE
        binding.meaningRecyclerView.visibility = View.GONE
        binding.examplesContainer.visibility = View.GONE
        binding.speakButton.visibility = View.GONE
        binding.contentScrollView.visibility = View.GONE
        binding.emptyStateContainer.visibility = View.GONE
        binding.meaningsContainer.visibility = View.GONE // <--- NEW: Hide Card
        binding.meaningsTitle.visibility = View.GONE
        binding.wordHeaderContainer.visibility = View.GONE


        // ✅ ADDED: Clear adapter data too
        adapter.clearData()
    }

    private fun setInProgress(inProgress: Boolean) {
        binding.progressBar.visibility = if (inProgress) View.VISIBLE else View.GONE
        binding.searchBtn.visibility = if (inProgress) View.GONE else View.VISIBLE
    }

    private fun showEmptyState() {
        binding.contentScrollView.visibility = View.GONE
        binding.emptyStateContainer.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
