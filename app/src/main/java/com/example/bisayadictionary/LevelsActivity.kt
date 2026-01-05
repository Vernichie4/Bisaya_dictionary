package com.example.bisayadictionary

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.bisayadictionary.databinding.ActivityLevelsBinding

class LevelsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLevelsBinding
    private lateinit var progressManager: ProgressManager
    private lateinit var levelButtons: List<Button>

    // 🎨 NEW: Define an array of colors for the buttons
    private val buttonColors = listOf(
        R.color.bisayacolor, // You will need to define these colors in colors.xml
        R.color.completed_green,
        R.color.primary_blue
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLevelsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        progressManager = ProgressManager(this)

        levelButtons = listOf(
            binding.level1Btn,
            binding.level2Btn,
            binding.level3Btn
        )

        levelButtons.forEachIndexed { index, button ->
            val level = "level${index + 1}"
            button.setOnClickListener {
                if (progressManager.isLevelUnlocked(level)) {
                    val intent = Intent(this, CrosswordGameActivity::class.java).apply {
                        putExtra(CrosswordGameActivity.EXTRA_LEVEL, level)
                    }
                    startActivity(intent)
                }
            }
        }

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.resetProgressBtn.setOnClickListener {
            progressManager.resetProgress()
            Toast.makeText(this, "⚠️ ALL PROGRESS HAS BEEN RESET!", Toast.LENGTH_LONG).show()
            updateLevelsUI()
        }

        binding.infoButton.setOnClickListener {
            showInstructionsDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        updateLevelsUI()
    }

    private fun showInstructionsDialog() {
        AlertDialog.Builder(this)
            .setTitle("How to Play")
            .setMessage("1. Fill in the crossword using clues\n2. Use arrow keys to navigate\n3. Tap CHECK to verify answers\n4. Complete all words to finish level")
            .setPositiveButton("Got it") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun updateLevelsUI() {
        val completedCount = levelButtons.count {
            progressManager.isLevelCompleted("level${levelButtons.indexOf(it) + 1}")
        }
        binding.progressTextView.text = "Progress: $completedCount/3 completed"

        levelButtons.forEachIndexed { index, button ->
            val level = "level${index + 1}"
            val isUnlocked = progressManager.isLevelUnlocked(level)
            val isCompleted = progressManager.isLevelCompleted(level)
            // 🎨 Pass the index to the appearance function
            updateButtonAppearance(button, isUnlocked, isCompleted, "Level ${index + 1}", index)
        }
    }

    // ✅ UPDATED: The function now sets a unique color and still handles lock/completion state.
    private fun updateButtonAppearance(
        button: Button,
        isUnlocked: Boolean,
        isCompleted: Boolean,
        text: String,
        index: Int // 🎨 NEW: Pass the button's index
    ) {
        // Set the unique color for the button first
        // Make sure the index is within the bounds of our color list
        if (index < buttonColors.size) {
            button.setBackgroundColor(ContextCompat.getColor(this, buttonColors[index]))
        }

        if (isCompleted) {
            button.text = "$text ⭐⭐⭐" // Show completion status
            button.setTextColor(Color.WHITE)
            button.alpha = 1f
            button.isEnabled = true
        } else if (isUnlocked) {
            button.text = text // Just the level name
            button.setTextColor(Color.WHITE)
            button.alpha = 1f
            button.isEnabled = true
        } else { // Locked
            button.text = "🔒 $text" // Show lock icon
            button.setTextColor(Color.DKGRAY) // Dark text for readability on a lighter background
            button.alpha = 0.6f // Make it look faded
            button.isEnabled = false
            // For locked buttons, we can override the color to be a consistent gray
            button.setBackgroundColor(ContextCompat.getColor(this, R.color.locked_gray))
        }
    }
}