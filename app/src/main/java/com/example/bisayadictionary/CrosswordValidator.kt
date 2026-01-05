// CrosswordValidator.kt
package com.example.bisayadictionary

class CrosswordValidator(private val puzzle: CrosswordPuzzle) {

    fun validate(): ValidationResult {
        val grid = Array(puzzle.gridSize) { Array(puzzle.gridSize) { CrosswordCell() } }
        val errors = mutableListOf<String>()

        // Place words and check for conflicts
        puzzle.words.forEach { word ->
            if (!placeWord(word, grid, errors)) {
                // The error message is now added inside placeWord or isWithinBounds
            }
        }

        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }

    private fun placeWord(word: CrosswordWord, grid: Array<Array<CrosswordCell>>, errors: MutableList<String>): Boolean {
        // Check bounds
        if (!isWithinBounds(word)) {
            errors.add("Word '${word.word}' goes out of bounds")
            return false
        }

        // Check letter conflicts
        for (i in word.word.indices) {
            val (row, col) = getCellPosition(word, i)
            val currentCell = grid[row][col]
            val currentLetter = word.word[i]

            if (currentCell.letter != null && currentCell.letter != currentLetter) {
                errors.add("Letter conflict at ($row,$col): '${currentCell.letter}' vs '$currentLetter' in word '${word.word}'")
                return false
            }
        }

        // Place the word if no conflicts
        for (i in word.word.indices) {
            val (row, col) = getCellPosition(word, i)
            grid[row][col].letter = word.word[i]
            grid[row][col].isWordCell = true
            if (i == 0) {
                grid[row][col].number = word.number
            }
        }

        return true
    }

    private fun isWithinBounds(word: CrosswordWord): Boolean {
        val endRow = if (word.direction == "down") word.startRow + word.length - 1 else word.startRow
        val endCol = if (word.direction == "across") word.startCol + word.length - 1 else word.startCol

        return endRow < puzzle.gridSize && endCol < puzzle.gridSize &&
                word.startRow >= 0 && word.startCol >= 0
    }

    private fun getCellPosition(word: CrosswordWord, index: Int): Pair<Int, Int> {
        return if (word.direction == "across") {
            Pair(word.startRow, word.startCol + index)
        } else {
            Pair(word.startRow + index, word.startCol)
        }
    }

    data class ValidationResult(val isValid: Boolean, val errors: List<String>)
}
