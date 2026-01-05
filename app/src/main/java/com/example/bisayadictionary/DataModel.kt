package com.example.bisayadictionary

import com.google.gson.annotations.SerializedName

// ✅ IMPROVED: Better naming and structure
data class VocabularyEntry(
    @SerializedName("Category") val category: String,
    @SerializedName("Tagalog") val tagalog: String,
    @SerializedName("Bisaya") val bisaya: String,
    @SerializedName("English_Meaning") val englishMeaning: String,
    @SerializedName("Explanation") val explanation: String, // Added this field
    @SerializedName("Example_Bisaya") val exampleBisaya: String,
    @SerializedName("Example_English") val exampleEnglish: String,
    @SerializedName("Example_Tagalog") val exampleTagalog: String,
    @SerializedName("Synonyms") val synonyms: String,
    @SerializedName("Antonyms") val antonyms: String
) {
    // ✅ ADDED: Helper functions for better usability

    // Check if this entry matches a search query
    fun matchesQuery(query: String): Boolean {
        return bisaya.equals(query, ignoreCase = true) ||
                tagalog.equals(query, ignoreCase = true) ||
                englishMeaning.equals(query, ignoreCase = true) ||
                category.equals(query, ignoreCase = true) ||
                synonyms.contains(query, ignoreCase = true)
    }

    // Get all examples as a list
    fun getExamples(): List<ExampleItem> {
        val examples = mutableListOf<ExampleItem>()
        if (exampleBisaya.isNotBlank()) {
            examples.add(ExampleItem("Bisaya", exampleBisaya))
        }
        if (exampleEnglish.isNotBlank()) {
            examples.add(ExampleItem("English", exampleEnglish))
        }
        if (exampleTagalog.isNotBlank()) {
            examples.add(ExampleItem("Tagalog", exampleTagalog))
        }
        return examples
    }

    // Check if entry has examples
    fun hasExamples(): Boolean {
        return exampleBisaya.isNotBlank() || exampleEnglish.isNotBlank() || exampleTagalog.isNotBlank()
    }

    // Check if entry has thesaurus data
    fun hasThesaurusData(): Boolean {
        return synonyms.isNotBlank() || antonyms.isNotBlank()
    }

    // Get synonyms as list (split by semicolon)
    fun getSynonymsList(): List<String> {
        return synonyms.split(";").map { it.trim() }.filter { it.isNotBlank() }
    }

    // Get antonyms as list (split by semicolon)
    fun getAntonymsList(): List<String> {
        return antonyms.split(";").map { it.trim() }.filter { it.isNotBlank() }
    }
}

// ✅ IMPROVED: Better example item with language code
data class ExampleItem(
    val language: String,
    val example: String,
    val languageCode: String = when (language.lowercase()) {
        "bisaya" -> "ceb"
        "tagalog" -> "fil"
        else -> "en"
    }
)

// ✅ ADDED: Search result wrapper for better state management
sealed class SearchResult {
    data class OnlineSuccess(val wordResult: WordResult) : SearchResult()
    data class OfflineSuccess(val vocabularyEntry: VocabularyEntry) : SearchResult()
    object NotFound : SearchResult()
    data class Error(val message: String) : SearchResult()
}

// ✅ ADDED: Extension functions for WordResult (API responses)
fun WordResult.getDisplayName(): String = word
fun WordResult.getDisplayPhonetic(): String = phonetic ?: "No phonetic available"

// ✅ ADDED: Extension functions for VocabularyEntry (offline entries)
fun VocabularyEntry.getDisplayName(): String = bisaya
fun VocabularyEntry.getDisplayDescription(): String = "$englishMeaning (Tagalog: $tagalog)"

// ✅ ADDED: Language enum for better type safety
enum class Language {
    BISAYA, TAGALOG, ENGLISH;

    companion object {
        fun fromString(lang: String): Language {
            return when (lang.lowercase()) {
                "bisaya", "ceb" -> BISAYA
                "tagalog", "fil" -> TAGALOG
                else -> ENGLISH
            }
        }
    }
}