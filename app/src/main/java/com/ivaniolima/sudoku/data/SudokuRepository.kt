package com.ivaniolima.sudoku.data

import android.content.Context
import android.content.SharedPreferences
import com.ivaniolima.sudoku.domain.AppThemeMode
import com.ivaniolima.sudoku.domain.Difficulty
import com.ivaniolima.sudoku.domain.DifficultyStats
import com.ivaniolima.sudoku.domain.GameSettings
import com.ivaniolima.sudoku.domain.SavedGameState
import com.ivaniolima.sudoku.domain.SudokuCell
import org.json.JSONArray
import org.json.JSONObject

class SudokuRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ---- Settings ----

    fun loadSettings(): GameSettings {
        return GameSettings(
            themeMode = AppThemeMode.fromName(prefs.getString(KEY_THEME, AppThemeMode.LIGHT.name)),
            hapticEnabled = prefs.getBoolean(KEY_HAPTIC, true),
            autoRemoveNotes = prefs.getBoolean(KEY_AUTO_REMOVE_NOTES, true),
            highlightConflicts = prefs.getBoolean(KEY_HIGHLIGHT_CONFLICTS, true),
            highlightSameNumbers = prefs.getBoolean(KEY_HIGHLIGHT_SAME, true),
            mistakeLimitEnabled = prefs.getBoolean(KEY_MISTAKE_LIMIT_ENABLED, true),
            maxMistakes = prefs.getInt(KEY_MAX_MISTAKES, 3)
        )
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putString(KEY_THEME, settings.themeMode.name)
            .putBoolean(KEY_HAPTIC, settings.hapticEnabled)
            .putBoolean(KEY_AUTO_REMOVE_NOTES, settings.autoRemoveNotes)
            .putBoolean(KEY_HIGHLIGHT_CONFLICTS, settings.highlightConflicts)
            .putBoolean(KEY_HIGHLIGHT_SAME, settings.highlightSameNumbers)
            .putBoolean(KEY_MISTAKE_LIMIT_ENABLED, settings.mistakeLimitEnabled)
            .putInt(KEY_MAX_MISTAKES, settings.maxMistakes)
            .apply()
    }

    // ---- Saved Game ----

    fun loadSavedGame(): SavedGameState? {
        val raw = prefs.getString(KEY_SAVED_GAME, null) ?: return null
        return runCatching {
            val root = JSONObject(raw)
            val difficulty = Difficulty.fromName(root.getString("difficulty"))
            val elapsedSeconds = root.getLong("elapsedSeconds")
            val mistakes = root.getInt("mistakes")
            val maxMistakes = root.optInt("maxMistakes", 3)
            val hintsUsed = root.getInt("hintsUsed")

            val solutionJson = root.getJSONArray("solution")
            if (solutionJson.length() != 81) return null
            val solution = List(81) { solutionJson.getInt(it) }

            val cellsJson = root.getJSONArray("cells")
            if (cellsJson.length() != 81) return null
            val cells = List(81) { idx ->
                val obj = cellsJson.getJSONObject(idx)
                val notesJson = obj.optJSONArray("n")
                val notes = buildSet {
                    if (notesJson != null) {
                        for (i in 0 until notesJson.length()) {
                            add(notesJson.getInt(i))
                        }
                    }
                }
                SudokuCell(
                    row = idx / 9,
                    col = idx % 9,
                    value = obj.getInt("v"),
                    isFixed = obj.getBoolean("f"),
                    notes = notes,
                    isError = obj.optBoolean("e", false),
                    isHinted = obj.optBoolean("h", false)
                )
            }

            SavedGameState(
                difficulty = difficulty,
                cells = cells,
                solution = solution,
                elapsedSeconds = elapsedSeconds,
                mistakes = mistakes,
                maxMistakes = maxMistakes,
                hintsUsed = hintsUsed
            )
        }.getOrNull()
    }

    fun saveGame(state: SavedGameState) {
        val root = JSONObject().apply {
            put("difficulty", state.difficulty.name)
            put("elapsedSeconds", state.elapsedSeconds)
            put("mistakes", state.mistakes)
            put("maxMistakes", state.maxMistakes)
            put("hintsUsed", state.hintsUsed)

            val solArray = JSONArray()
            state.solution.forEach { solArray.put(it) }
            put("solution", solArray)

            val cellsArray = JSONArray()
            state.cells.forEach { cell ->
                val obj = JSONObject().apply {
                    put("v", cell.value)
                    put("f", cell.isFixed)
                    put("e", cell.isError)
                    put("h", cell.isHinted)
                    if (cell.notes.isNotEmpty()) {
                        val notesArr = JSONArray()
                        cell.notes.sorted().forEach { notesArr.put(it) }
                        put("n", notesArr)
                    }
                }
                cellsArray.put(obj)
            }
            put("cells", cellsArray)
        }
        prefs.edit().putString(KEY_SAVED_GAME, root.toString()).apply()
    }

    fun clearSavedGame() {
        prefs.edit().remove(KEY_SAVED_GAME).apply()
    }

    // ---- Statistics ----

    fun loadAllStats(): Map<Difficulty, DifficultyStats> {
        return Difficulty.entries.associateWith { loadStatsFor(it) }
    }

    private fun loadStatsFor(difficulty: Difficulty): DifficultyStats {
        val prefix = "stats_${difficulty.name}_"
        val bestRaw = prefs.getLong("${prefix}bestTime", -1L)
        val weeklyBestRaw = prefs.getLong("${prefix}weeklyBestTime", -1L)
        val monthlyBestRaw = prefs.getLong("${prefix}monthlyBestTime", -1L)
        return DifficultyStats(
            gamesStarted = prefs.getInt("${prefix}started", 0),
            gamesWon = prefs.getInt("${prefix}won", 0),
            bestTimeSeconds = if (bestRaw >= 0L) bestRaw else null,
            weeklyBestTimeSeconds = if (weeklyBestRaw >= 0L) weeklyBestRaw else null,
            weeklyPeriodKey = prefs.getString("${prefix}weeklyPeriodKey", null),
            monthlyBestTimeSeconds = if (monthlyBestRaw >= 0L) monthlyBestRaw else null,
            monthlyPeriodKey = prefs.getString("${prefix}monthlyPeriodKey", null),
            totalTimeSeconds = prefs.getLong("${prefix}totalTime", 0L),
            currentStreak = prefs.getInt("${prefix}currentStreak", 0),
            bestStreak = prefs.getInt("${prefix}bestStreak", 0)
        )
    }

    fun saveStatsFor(difficulty: Difficulty, stats: DifficultyStats) {
        val prefix = "stats_${difficulty.name}_"
        prefs.edit()
            .putInt("${prefix}started", stats.gamesStarted)
            .putInt("${prefix}won", stats.gamesWon)
            .putLong("${prefix}bestTime", stats.bestTimeSeconds ?: -1L)
            .putLong("${prefix}weeklyBestTime", stats.weeklyBestTimeSeconds ?: -1L)
            .putString("${prefix}weeklyPeriodKey", stats.weeklyPeriodKey)
            .putLong("${prefix}monthlyBestTime", stats.monthlyBestTimeSeconds ?: -1L)
            .putString("${prefix}monthlyPeriodKey", stats.monthlyPeriodKey)
            .putLong("${prefix}totalTime", stats.totalTimeSeconds)
            .putInt("${prefix}currentStreak", stats.currentStreak)
            .putInt("${prefix}bestStreak", stats.bestStreak)
            .apply()
    }

    fun resetAllStats() {
        val editor = prefs.edit()
        for (difficulty in Difficulty.entries) {
            val prefix = "stats_${difficulty.name}_"
            editor.remove("${prefix}started")
            editor.remove("${prefix}won")
            editor.remove("${prefix}bestTime")
            editor.remove("${prefix}weeklyBestTime")
            editor.remove("${prefix}weeklyPeriodKey")
            editor.remove("${prefix}monthlyBestTime")
            editor.remove("${prefix}monthlyPeriodKey")
            editor.remove("${prefix}totalTime")
            editor.remove("${prefix}currentStreak")
            editor.remove("${prefix}bestStreak")
        }
        editor.apply()
    }

    companion object {
        private const val PREFS_NAME = "sudoku_prefs_v1"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_HAPTIC = "haptic_enabled"
        private const val KEY_AUTO_REMOVE_NOTES = "auto_remove_notes"
        private const val KEY_HIGHLIGHT_CONFLICTS = "highlight_conflicts"
        private const val KEY_HIGHLIGHT_SAME = "highlight_same"
        private const val KEY_MISTAKE_LIMIT_ENABLED = "mistake_limit_enabled"
        private const val KEY_MAX_MISTAKES = "max_mistakes"
        private const val KEY_SAVED_GAME = "saved_game_json"
    }
}
