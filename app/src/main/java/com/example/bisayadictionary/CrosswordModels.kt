// CrosswordModels.kt
package com.example.bisayadictionary

import com.google.gson.annotations.SerializedName

data class CrosswordPuzzle(
    val level: String = "",
    val title: String,
    @SerializedName("grid_size")
    val gridSize: Int, // Kotlin name with JSON mapping
    val words: List<CrosswordWord>
)

data class CrosswordWord(
    val word: String,
    val clue: String,
    @SerializedName("start_row")
    val startRow: Int,
    @SerializedName("start_col")
    val startCol: Int,
    val direction: String,
    val number: Int
) {
    val length: Int get() = word.length

    // For backward compatibility with existing code
    val startX: Int get() = startCol
    val startY: Int get() = startRow
}

data class CrosswordCell(
    var letter: Char? = null,
    var number: Int? = null,
    var isWordCell: Boolean = false
)

