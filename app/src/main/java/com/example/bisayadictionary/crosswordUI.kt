package com.example.bisayadictionary

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.bisayadictionary.CrosswordCell
import com.example.bisayadictionary.CrosswordWord
import com.example.bisayadictionary.WordEntry
import java.io.IOException
import java.nio.charset.Charset
import android.widget.FrameLayout // Import FrameLayout

class CrosswordUI : AppCompatActivity() {

    private lateinit var crosswordGrid: GridLayout
    private lateinit var checkButton: Button
    private lateinit var resetButton: Button
    private lateinit var acrossCluesContainer: LinearLayout
    private lateinit var downCluesContainer: LinearLayout

    // Define the fixed crossword puzzle layout
    private val crosswordWords = listOf(
        CrosswordWord("SALAMAT", "thank you", 0, 0, "across", 1),
        CrosswordWord("KAMUSTA", "how are you?", 1, 0, "down", 2),
        CrosswordWord("UNSA", "what", 1, 3, "across", 3),
        CrosswordWord("DILI", "no; not", 6, 0, "down", 4) // Intersects 'T' of SALAMAT
    )

    private val GRID_SIZE = 7 // Max size to accommodate all words
    private lateinit var gridCells: Array<Array<CrosswordCell?>>
    private val inputCellMap = mutableMapOf<Pair<Int, Int>, EditText>() // Map to store EditText references

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crossword_ui)

        // Initialize UI elements
        crosswordGrid = findViewById(R.id.crosswordGrid)
        checkButton = findViewById(R.id.checkButton)
        resetButton = findViewById(R.id.resetButton)
        acrossCluesContainer = findViewById(R.id.acrossCluesContainer)
        downCluesContainer = findViewById(R.id.downCluesContainer)

        // Set up the grid dimensions
        crosswordGrid.columnCount = GRID_SIZE
        crosswordGrid.rowCount = GRID_SIZE

        initializeGrid()
        populateClues()

        // Set up button listeners
        checkButton.setOnClickListener { checkAnswers() }
        resetButton.setOnClickListener { resetPuzzle() }
    }

    // Function to initialize the crossword grid with empty or word cells
    private fun initializeGrid() {
        gridCells = Array(GRID_SIZE) { arrayOfNulls<CrosswordCell>(GRID_SIZE) }
        inputCellMap.clear() // Clear previous input references

        // Populate gridCells based on crosswordWords
        crosswordWords.forEach { wordObj ->
            val word = wordObj.word
            val startX = wordObj.startX
            val startY = wordObj.startY
            val direction = wordObj.direction
            val number = wordObj.number

            for (i in word.indices) {
                var r = startY
                var c = startX

                if (direction == "across") {
                    c = startX + i
                } else { // down
                    r = startY + i
                }

                if (r < GRID_SIZE && c < GRID_SIZE) {
                    if (gridCells[r][c] == null) {
                        gridCells[r][c] = CrosswordCell(letter = word[i], isWordCell = true)
                    } else {
                        // If it's an intersection, ensure the letter matches
                        if (gridCells[r][c]?.letter != word[i]) {
                            // This indicates a conflict in the puzzle definition
                            // For a fixed puzzle, this should ideally not happen if designed correctly
                            println("Conflict at ($r, $c): ${gridCells[r][c]?.letter} vs ${word[i]}")
                        }
                    }
                    // Assign the word number to the starting cell
                    if (i == 0) {
                        gridCells[r][c]?.number = number
                    }
                }
            }
        }

        // Dynamically add views to the GridLayout
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                // Changed from LinearLayout to FrameLayout
                val cellContainer = FrameLayout(this).apply {
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = dpToPx(40) // Cell width
                        height = dpToPx(40) // Cell height
                        setMargins(dpToPx(1), dpToPx(1), dpToPx(1), dpToPx(1)) // Cell spacing
                    }
                    // No need for gravity or orientation here as FrameLayout stacks its children
                    setBackgroundColor(Color.parseColor("#E2E8F0")) // Default empty cell background
                    setPadding(0,0,0,0) // Remove default padding
                }

                val cellData = gridCells[r][c]
                if (cellData != null && cellData.isWordCell) {
                    // This is a word cell, add an EditText
                    val editText = EditText(this).apply {
                        layoutParams = FrameLayout.LayoutParams( // Changed to FrameLayout.LayoutParams
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        ).apply {
                            gravity = Gravity.CENTER // Center the text within the EditText
                        }
                        filters = arrayOf(InputFilter.LengthFilter(1)) // Max 1 character
                        inputType = EditorInfo.TYPE_TEXT_FLAG_CAP_CHARACTERS // Uppercase input
                        setBackgroundColor(Color.TRANSPARENT) // No background
                        setTextColor(Color.parseColor("#1E3A8A")) // Dark blue text
                        textSize = 20f // Larger text size
                        setPadding(0,0,0,0) // Remove default padding
                        tag = Pair(r, c) // Store row and column in tag
                    }

                    // Add TextWatcher for auto-advance
                    editText.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                        override fun afterTextChanged(s: Editable?) {
                            if (s?.length == 1) {
                                // Auto-advance to the next input field
                                val currentTag = editText.tag as Pair<Int, Int>
                                val currentRow = currentTag.first
                                val currentCol = currentTag.second

                                var nextInput: EditText? = null
                                // Try moving right first
                                for (col in currentCol + 1 until GRID_SIZE) {
                                    val nextCellKey = Pair(currentRow, col)
                                    if (inputCellMap.containsKey(nextCellKey)) {
                                        nextInput = inputCellMap[nextCellKey]
                                        break
                                    }
                                }
                                // If no cell to the right, try moving down from the start of the next row
                                if (nextInput == null) {
                                    for (row in currentRow until GRID_SIZE) {
                                        val startCol = if (row == currentRow) currentCol + 1 else 0
                                        for (col in startCol until GRID_SIZE) {
                                            val nextCellKey = Pair(row, col)
                                            if (inputCellMap.containsKey(nextCellKey)) {
                                                nextInput = inputCellMap[nextCellKey]
                                                break
                                            }
                                        }
                                        if (nextInput != null) break
                                    }
                                }
                                nextInput?.requestFocus()
                            }
                        }
                    })

                    // Handle arrow key navigation (more robust than auto-advance for user control)
                    editText.setOnKeyListener { v, keyCode, event ->
                        if (event.action == KeyEvent.ACTION_DOWN) {
                            val currentTag = v.tag as Pair<Int, Int>
                            val currentRow = currentTag.first
                            val currentCol = currentTag.second
                            var nextInput: EditText? = null

                            when (keyCode) {
                                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                    for (col in currentCol + 1 until GRID_SIZE) {
                                        val nextCellKey = Pair(currentRow, col)
                                        if (inputCellMap.containsKey(nextCellKey)) {
                                            nextInput = inputCellMap[nextCellKey]
                                            break
                                        }
                                    }
                                }
                                KeyEvent.KEYCODE_DPAD_LEFT -> {
                                    for (col in currentCol - 1 downTo 0) {
                                        val nextCellKey = Pair(currentRow, col)
                                        if (inputCellMap.containsKey(nextCellKey)) {
                                            nextInput = inputCellMap[nextCellKey]
                                            break
                                        }
                                    }
                                }
                                KeyEvent.KEYCODE_DPAD_DOWN -> {
                                    for (row in currentRow + 1 until GRID_SIZE) {
                                        val nextCellKey = Pair(row, currentCol)
                                        if (inputCellMap.containsKey(nextCellKey)) {
                                            nextInput = inputCellMap[nextCellKey]
                                            break
                                        }
                                    }
                                }
                                KeyEvent.KEYCODE_DPAD_UP -> {
                                    for (row in currentRow - 1 downTo 0) {
                                        val nextCellKey = Pair(row, currentCol)
                                        if (inputCellMap.containsKey(nextCellKey)) {
                                            nextInput = inputCellMap[nextCellKey]
                                            break
                                        }
                                    }
                                }
                            }
                            nextInput?.requestFocus()
                            return@setOnKeyListener nextInput != null // Consume event if navigation happened
                        }
                        false // Do not consume other key events
                    }

                    cellContainer.addView(editText)
                    inputCellMap[Pair(r, c)] = editText // Store reference to EditText

                    // Add word number if applicable
                    if (cellData.number != null) {
                        val numberTextView = TextView(this).apply {
                            layoutParams = FrameLayout.LayoutParams( // Changed to FrameLayout.LayoutParams
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply {
                                gravity = Gravity.TOP or Gravity.START // Position in top-left
                                setMargins(dpToPx(2), dpToPx(2), 0, 0)
                            }
                            text = cellData.number.toString()
                            textSize = 10f
                            setTextColor(Color.parseColor("#3B82F6")) // Blue number
                            // No need for bringToFront() explicitly, FrameLayout handles stacking
                        }
                        cellContainer.addView(numberTextView)
                    }

                } else {
                    // This is an empty cell, set a different background
                    cellContainer.setBackgroundColor(Color.parseColor("#94A3B8")) // Darker gray for empty cells
                }
                crosswordGrid.addView(cellContainer)
            }
        }
    }

    // Function to populate the clues section
    private fun populateClues() {
        acrossCluesContainer.removeAllViews()
        downCluesContainer.removeAllViews()

        crosswordWords.forEach { wordObj ->
            val clueTextView = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, dpToPx(8))
                }
                val clueText = "• ${wordObj.number}. ${wordObj.clue.capitalize()}"
                text = clueText
                textSize = 16f
                setTextColor(Color.parseColor("#475569"))
            }

            if (wordObj.direction == "across") {
                acrossCluesContainer.addView(clueTextView)
            } else {
                downCluesContainer.addView(clueTextView)
            }
        }
    }

    // Function to check the user's answers
    private fun checkAnswers() {
        var allCorrect = true
        crosswordWords.forEach { wordObj ->
            val word = wordObj.word
            val startX = wordObj.startX
            val startY = wordObj.startY
            val direction = wordObj.direction

            var currentWordIsCorrect = true
            for (i in word.indices) {
                var r = startY
                var c = startX

                if (direction == "across") {
                    c = startX + i
                } else { // down
                    r = startY + i
                }

                val editText = inputCellMap[Pair(r, c)]
                if (editText != null) {
                    val enteredLetter = editText.text.toString().uppercase()
                    val correctLetter = word[i].toString().uppercase()

                    if (enteredLetter == correctLetter) {
                        editText.setTextColor(Color.parseColor("#16A34A")) // Green for correct
                    } else {
                        editText.setTextColor(Color.parseColor("#DC2626")) // Red for incorrect
                        currentWordIsCorrect = false
                        allCorrect = false
                    }
                }
            }
            if (currentWordIsCorrect) {
                // Optionally highlight the entire word if correct
                for (i in word.indices) {
                    var r = startY
                    var c = startX
                    if (direction == "across") c = startX + i else r = startY + i
                    inputCellMap[Pair(r, c)]?.setBackgroundColor(Color.parseColor("#BFDBFE")) // Light blue for solved word
                }
            }
        }

        if (allCorrect) {
            Toast.makeText(this, "Congratulations! You solved the puzzle!", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Keep trying! Some answers are incorrect.", Toast.LENGTH_SHORT).show()
        }
    }

    // Function to reset the puzzle
    private fun resetPuzzle() {
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                val editText = inputCellMap[Pair(r, c)]
                editText?.apply {
                    setText("") // Clear text
                    setTextColor(Color.parseColor("#1E3A8A")) // Reset text color
                    setBackgroundColor(Color.TRANSPARENT) // Reset background
                }
            }
        }
        Toast.makeText(this, "Puzzle reset!", Toast.LENGTH_SHORT).show()
    }

    // Helper function to convert dp to pixels
    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    // Function to load JSON from assets (for future dynamic puzzle generation)
    private fun loadJsonFromAssets(fileName: String): String? {
        var json: String? = null
        try {
            val inputStream = assets.open(fileName)
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            json = String(buffer, Charset.forName("UTF-8"))
        } catch (ex: IOException) {
            ex.printStackTrace()
            return null
        }
        return json
    }

    // Example of how you would parse the Bisaya vocabulary (not directly used for fixed puzzle)
    private fun parseBisayaVocab() {
        val jsonString = loadJsonFromAssets("bisaya_vocab_master.json")
        jsonString?.let {
            val listType = object : TypeToken<List<WordEntry>>() {}.type
            val vocabList: List<WordEntry> = Gson().fromJson(it, listType)
            // You can now use vocabList to potentially generate puzzles dynamically
            println("Loaded ${vocabList.size} Bisaya words.")
            // For example, to get a random word:
            // val randomWord = vocabList.random()
            // println("Random word: ${randomWord.bisaya}, Meaning: ${randomWord.englishMeaning}")
        }
    }
}