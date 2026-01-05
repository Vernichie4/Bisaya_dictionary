// CrosswordPuzzleLoader.kt
package com.example.bisayadictionary

import android.content.Context
import com.google.gson.Gson

class CrosswordPuzzleLoader(private val context: Context) {

    fun loadPuzzle(level: String): CrosswordPuzzle? {
        return try {
            val json = loadJsonFromAssets("crossword_puzzles.json")
            val puzzleData = Gson().fromJson(json, CrosswordPuzzleData::class.java)

            // Get the puzzle object for the requested level
            val puzzle = puzzleData.levels[level]

            // *** FIX: Manually assign the level ID to the puzzle object ***
            // This ensures the puzzle knows its own level ("level1", "level2", etc.)
            // The 'copy()' function creates a new object with the updated property.
            puzzle?.copy(level = level)

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun loadJsonFromAssets(fileName: String): String {
        return context.assets.open(fileName).bufferedReader().use { it.readText() }
    }
}

// This part remains the same
data class CrosswordPuzzleData(val levels: Map<String, CrosswordPuzzle>)
