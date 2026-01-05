package com.example.bisayadictionary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bisayadictionary.databinding.MeaningRecyclerRowBinding

// ✅ IMPROVED: Using ListAdapter with DiffUtil for better performance
class MeaningAdapter : ListAdapter<Meaning, MeaningAdapter.MeaningViewHolder>(MeaningDiffCallback()) {

    private var currentWord: String = ""

    // ✅ ADDED: Click listeners for better architecture
    var onSpeakButtonClick: ((String) -> Unit)? = null
    var onDefinitionClick: ((Meaning) -> Unit)? = null
    var onSynonymClick: ((String) -> Unit)? = null

    // ✅ IMPROVED: ViewHolder with better separation of concerns
    class MeaningViewHolder(private val binding: MeaningRecyclerRowBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(meaning: Meaning, wordToSpeak: String, onSpeakClick: ((String) -> Unit)?, onDefinitionClick: ((Meaning) -> Unit)?, onSynonymClick: ((String) -> Unit)?) {
            // Update binding references based on new XML layout
            binding.bisayaWordTextview.text = wordToSpeak
            
            bindPartOfSpeech(meaning.partOfSpeech)
            bindDefinitions(meaning.definitions)
            bindSynonyms(meaning.synonyms, onSynonymClick)
            bindAntonyms(meaning.antonyms)
            bindSpeakButton(wordToSpeak, onSpeakClick)

            // ✅ ADDED: Click listener for the entire item
            binding.root.setOnClickListener {
                onDefinitionClick?.invoke(meaning)
            }
        }

        private fun bindPartOfSpeech(partOfSpeech: String) {
            if (partOfSpeech.isBlank()) {
                binding.partOfSpeechTextview.visibility = View.GONE
            } else {
                binding.partOfSpeechTextview.visibility = View.VISIBLE
                binding.partOfSpeechTextview.text = partOfSpeech
            }
        }

        private fun bindDefinitions(definitions: List<Definition>) {
            if (definitions.isEmpty()) {
                binding.definitionsTextview.visibility = View.GONE
            } else {
                binding.definitionsTextview.visibility = View.VISIBLE
                binding.definitionsTextview.text = definitions.mapIndexed { index, def ->
                    "${index + 1}. ${def.definition}"
                }.joinToString("\n\n")
            }
        }

        private fun bindSynonyms(synonyms: List<String>, onSynonymClick: ((String) -> Unit)?) {
            if (synonyms.isEmpty()) {
                binding.synonymsContainer.visibility = View.GONE
            } else {
                binding.synonymsContainer.visibility = View.VISIBLE
                binding.SynonymsTextview.text = formatList(synonyms)
                
                // Make entire synonyms section clickable
                binding.synonymsContainer.setOnClickListener {
                    if (synonyms.size == 1) {
                        onSynonymClick?.invoke(synonyms.first())
                    }
                }
            }
        }

        private fun bindAntonyms(antonyms: List<String>) {
            if (antonyms.isEmpty()) {
                binding.antonymsContainer.visibility = View.GONE
            } else {
                binding.antonymsContainer.visibility = View.VISIBLE
                binding.AntonymsTextview.text = formatList(antonyms)
            }
        }

        private fun bindSpeakButton(wordToSpeak: String, onSpeakClick: ((String) -> Unit)?) {
            // ✅ IMPROVED: Only show speak button if we have a word to speak
            if (wordToSpeak.isNotBlank()) {
                binding.speakButton.visibility = View.VISIBLE
                binding.speakButton.setOnClickListener {
                    onSpeakClick?.invoke(wordToSpeak)
                }
            } else {
                binding.speakButton.visibility = View.GONE
            }
        }

        // ✅ ADDED: Helper function for formatting lists
        private fun formatList(items: List<String>): String {
            return items.joinToString(", ") { it.trim() }
        }
    }

    // ✅ IMPROVED: Better update function with word parameter
    fun updateNewData(newMeaningList: List<Meaning>, searchedWord: String = "") {
        currentWord = searchedWord
        submitList(newMeaningList) // Uses DiffUtil for optimal updates
    }

    // ✅ ADDED: Clear function
    fun clearData() {
        currentWord = ""
        submitList(emptyList())
    }

    // ✅ ADDED: Get current word
    fun getCurrentWord(): String = currentWord

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeaningViewHolder {
        val binding = MeaningRecyclerRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MeaningViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MeaningViewHolder, position: Int) {
        val meaning = getItem(position)
        holder.bind(meaning, currentWord, onSpeakButtonClick, onDefinitionClick, onSynonymClick)
    }

    // ✅ ADDED: Get item at position
    fun getMeaningAt(position: Int): Meaning? {
        return if (position in 0 until itemCount) getItem(position) else null
    }
}

// ✅ ADDED: DiffUtil callback for efficient list updates
class MeaningDiffCallback : DiffUtil.ItemCallback<Meaning>() {
    override fun areItemsTheSame(oldItem: Meaning, newItem: Meaning): Boolean {
        return oldItem.partOfSpeech == newItem.partOfSpeech
    }

    override fun areContentsTheSame(oldItem: Meaning, newItem: Meaning): Boolean {
        return oldItem == newItem
    }
}

// ✅ ADDED: Extension functions for Meaning class
fun Meaning.hasSynonyms(): Boolean = synonyms.isNotEmpty()
fun Meaning.hasAntonyms(): Boolean = antonyms.isNotEmpty()
fun Meaning.hasDefinitions(): Boolean = definitions.isNotEmpty()
fun Meaning.getFirstDefinition(): String = definitions.firstOrNull()?.definition ?: "No definition available"