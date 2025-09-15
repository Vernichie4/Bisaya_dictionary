// app/src/main/java/com/your_package_name/dictionaryapp/data/WordEntry.kt
package com.example.bisayadictionary

import com.google.gson.annotations.SerializedName

// Data class to match the structure of your JSON file
data class WordEntry(
    @SerializedName("Tagalog") val tagalog: String,
    @SerializedName("Bisaya") val bisaya: String,
    @SerializedName("English_Meaning") val englishMeaning: String,
    @SerializedName("Example_Bisaya") val exampleBisaya: String,
    @SerializedName("Example_English") val exampleEnglish: String,
    @SerializedName("Example_Tagalog") val exampleTagalog: String
)

// Data class to define a word in the crossword puzzle
data class CrosswordWord(
    val word: String, // The Bisaya word
    val clue: String, // The English meaning as the clue
    val startX: Int,  // Column index (0-based)
    val startY: Int,  // Row index (0-based)
    val direction: String, // "across" or "down"
    val number: Int // The number for the word in the puzzle
)

// Data class to represent a single cell in the crossword grid
data class CrosswordCell(
    var letter: Char? = null, // The correct letter for the cell
    var number: Int? = null,  // The starting number for a word, if any
    var isWordCell: Boolean = false // True if this cell is part of a word
)



// Data class for displaying individual example sentences in the RecyclerView
data class ExampleItem(
    val language: String,
    val example: String
)
