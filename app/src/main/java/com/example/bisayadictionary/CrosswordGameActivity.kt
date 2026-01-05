package com.example.bisayadictionary

import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.os.Bundle
import android.text.InputFilter
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.bisayadictionary.databinding.ActivityCrosswordUiBinding

class CrosswordGameActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_LEVEL = "level"
    }

    private lateinit var binding: ActivityCrosswordUiBinding
    private lateinit var crosswordGrid: GridLayout
    private lateinit var checkButton: Button
    private lateinit var resetButton: Button
    private lateinit var backButton: Button
    private lateinit var acrossCluesContainer: LinearLayout
    private lateinit var downCluesContainer: LinearLayout

    private lateinit var puzzle: CrosswordPuzzle
    private lateinit var progressManager: ProgressManager
    private lateinit var puzzleLoader: CrosswordPuzzleLoader

    private var GRID_SIZE = 7
    private lateinit var gridCells: Array<Array<CrosswordCell?>>
    private val inputCellMap = mutableMapOf<Pair<Int, Int>, EditText>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCrosswordUiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        progressManager = ProgressManager(this)
        puzzleLoader = CrosswordPuzzleLoader(this)

        initializeUI()
        loadPuzzle()
    }

    private fun initializeUI() {
        crosswordGrid = binding.crosswordGrid
        checkButton = binding.checkButton
        resetButton = binding.resetButton
        backButton = binding.backButton
        acrossCluesContainer = binding.acrossCluesContainer
        downCluesContainer = binding.downCluesContainer

        checkButton.setOnClickListener { checkAnswers() }
        resetButton.setOnClickListener { resetPuzzle() }
        backButton.setOnClickListener { finish() } // Added this line
    }

    private fun loadPuzzle() {
        val level = intent.getStringExtra(EXTRA_LEVEL) ?: "level1"
        puzzle = puzzleLoader.loadPuzzle(level) ?: run {
            Toast.makeText(this, "Failed to load puzzle", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        GRID_SIZE = puzzle.gridSize
        crosswordGrid.columnCount = GRID_SIZE
        crosswordGrid.rowCount = GRID_SIZE

        // Update title
        binding.bisayaTexview.text = "Bisaya Crossword - ${puzzle.title}"

        initializeGrid()
        populateClues()
    }

    private fun initializeGrid() {
        gridCells = Array(GRID_SIZE) { arrayOfNulls<CrosswordCell>(GRID_SIZE) }
        inputCellMap.clear()
        crosswordGrid.removeAllViews()

        // Initialize empty grid
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                gridCells[r][c] = CrosswordCell(isWordCell = false)
            }
        }

        // Place words from puzzle
        puzzle.words.forEach { wordObj ->
            placeWordInGrid(wordObj)
        }

        // Create visual grid
        createVisualGrid()
    }

    private fun placeWordInGrid(wordObj: CrosswordWord) {
        val word = wordObj.word
        val startRow = wordObj.startRow
        val startCol = wordObj.startCol
        val direction = wordObj.direction

        for (i in word.indices) {
            val row = if (direction == "down") startRow + i else startRow
            val col = if (direction == "across") startCol + i else startCol

            if (row < GRID_SIZE && col < GRID_SIZE) {
                val cell = gridCells[row][col] ?: CrosswordCell()
                cell.letter = word[i]
                cell.isWordCell = true
                if (i == 0) {
                    cell.number = wordObj.number
                }
                gridCells[row][col] = cell
            }
        }
    }

    private fun createVisualGrid() {
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                val cellContainer = FrameLayout(this).apply {
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = dpToPx(40)
                        height = dpToPx(40)
                        setMargins(dpToPx(1), dpToPx(1), dpToPx(1), dpToPx(1))
                    }
                    setBackgroundColor(Color.parseColor("#E2E8F0"))
                    setPadding(0, 0, 0, 0)
                }

                val cellData = gridCells[r][c]
                if (cellData != null && cellData.isWordCell) {
                    // Create input field for word cells
                    val editText = EditText(this).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        ).apply {
                            gravity = Gravity.CENTER
                        }
                        filters = arrayOf(InputFilter.LengthFilter(1))
                        inputType = android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                        setBackgroundColor(Color.TRANSPARENT)
                        setTextColor(Color.parseColor("#1E3A8A"))
                        textSize = 20f
                        setPadding(0, 0, 0, 0)
                        tag = Pair(r, c)
                    }

                    // Add navigation
                    setupEditTextNavigation(editText, r, c)
                    cellContainer.addView(editText)
                    inputCellMap[Pair(r, c)] = editText

                    // Add number if this is the start of a word
                    if (cellData.number != null) {
                        val numberTextView = TextView(this).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply {
                                gravity = Gravity.TOP or Gravity.START
                                setMargins(dpToPx(2), dpToPx(2), 0, 0)
                            }
                            text = cellData.number.toString()
                            textSize = 10f
                            setTextColor(Color.parseColor("#3B82F6"))
                        }
                        cellContainer.addView(numberTextView)
                    }
                } else {
                    // Empty cell
                    cellContainer.setBackgroundColor(Color.parseColor("#94A3B8"))
                }
                crosswordGrid.addView(cellContainer)
            }
        }
    }

    private fun setupEditTextNavigation(editText: EditText, row: Int, col: Int) {
        editText.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_RIGHT -> navigateToCell(row, col + 1)
                    KeyEvent.KEYCODE_DPAD_LEFT -> navigateToCell(row, col - 1)
                    KeyEvent.KEYCODE_DPAD_DOWN -> navigateToCell(row + 1, col)
                    KeyEvent.KEYCODE_DPAD_UP -> navigateToCell(row - 1, col)
                }
            }
            false
        }
    }

    private fun navigateToCell(row: Int, col: Int): Boolean {
        if (row in 0 until GRID_SIZE && col in 0 until GRID_SIZE) {
            val editText = inputCellMap[Pair(row, col)]
            editText?.requestFocus()
            return editText != null
        }
        return false
    }

    private fun populateClues() {
        acrossCluesContainer.removeAllViews()
        downCluesContainer.removeAllViews()

        puzzle.words.forEach { wordObj ->
            val clueTextView = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, dpToPx(8))
                }
                val clueText = "• ${wordObj.number}. ${wordObj.clue}"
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

    private fun checkAnswers() {
        var allCorrect = true

        puzzle.words.forEach { wordObj ->
            val word = wordObj.word
            val startRow = wordObj.startRow
            val startCol = wordObj.startCol
            val direction = wordObj.direction

            var currentWordIsCorrect = true
            for (i in word.indices) {
                val row = if (direction == "down") startRow + i else startRow
                val col = if (direction == "across") startCol + i else startCol

                val editText = inputCellMap[Pair(row, col)]
                if (editText != null) {
                    val enteredLetter = editText.text.toString().uppercase()
                    val correctLetter = word[i].toString().uppercase()

                    if (enteredLetter == correctLetter) {
                        editText.setTextColor(Color.parseColor("#16A34A")) // Green
                    } else {
                        editText.setTextColor(Color.parseColor("#DC2626")) // Red
                        currentWordIsCorrect = false
                        allCorrect = false
                    }
                }
            }

            if (currentWordIsCorrect) {
                // Highlight correct word
                for (i in word.indices) {
                    val row = if (direction == "down") startRow + i else startRow
                    val col = if (direction == "across") startCol + i else startCol
                    inputCellMap[Pair(row, col)]?.setBackgroundColor(Color.parseColor("#BFDBFE"))
                }
            }
        }

        if (allCorrect) {
            Toast.makeText(this, "Congratulations! Puzzle completed!", Toast.LENGTH_LONG).show()
            progressManager.completeLevel(puzzle.level)

            // 🌟 RECOMMENDATION: Add a slight delay before finishing
            // This allows the progress save and the Toast message to complete gracefully.
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                finish()
            }, 500) // Delay by 500 milliseconds (0.5 seconds)

        } else {
            Toast.makeText(this, "Some answers are incorrect. Keep trying!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetPuzzle() {
        inputCellMap.values.forEach { editText ->
            editText.setText("")
            editText.setTextColor(Color.parseColor("#1E3A8A"))
            editText.setBackgroundColor(Color.TRANSPARENT)
        }
        Toast.makeText(this, "Puzzle reset!", Toast.LENGTH_SHORT).show()
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}