// ProgressManager.kt
package com.example.bisayadictionary

import android.content.Context
import android.content.SharedPreferences

class ProgressManager(private val context: Context) {

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("crossword_progress", Context.MODE_PRIVATE)
    }

    fun completeLevel(level: String) {
        val completedLevels = getCompletedLevels().toMutableSet()
        completedLevels.add(level)
        // VERIFIED: Using commit() to ensure data is saved immediately.
        prefs.edit().putStringSet("completed_levels", completedLevels).commit()
    }

    fun getCompletedLevels(): Set<String> {
        return prefs.getStringSet("completed_levels", mutableSetOf()) ?: mutableSetOf()
    }

    fun isLevelCompleted(level: String): Boolean {
        return getCompletedLevels().contains(level)
    }

    fun isLevelUnlocked(level: String): Boolean {
        if (level == "level1") return true
        val levelNumber = level.removePrefix("level").toIntOrNull() ?: return false
        val previousLevel = "level${levelNumber - 1}"
        return isLevelCompleted(previousLevel)
    }

    fun resetProgress() {
        // VERIFIED: Using commit() for consistency and immediate reset.
        prefs.edit().remove("completed_levels").commit()
    }
}
