package com.ivaniolima.sudoku.domain

enum class AppThemeMode(val displayName: String, val subtitle: String) {
    LIGHT("Claro", "Visual limpo em papel branco"),
    DARK("Escuro", "Confortável para jogar à noite"),
    SEPIA("Sépia", "Estilo caderno clássico de Sudoku");

    companion object {
        fun fromName(name: String?): AppThemeMode =
            entries.firstOrNull { it.name == name } ?: LIGHT
    }
}

data class GameSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val hapticEnabled: Boolean = true,
    val autoRemoveNotes: Boolean = true,
    val highlightConflicts: Boolean = true,
    val highlightSameNumbers: Boolean = true,
    val mistakeLimitEnabled: Boolean = true,
    val maxMistakes: Int = 3
)

data class DifficultyStats(
    val gamesStarted: Int = 0,
    val gamesWon: Int = 0,
    val bestTimeSeconds: Long? = null,
    val totalTimeSeconds: Long = 0L,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
) {
    val winRatePercent: Int
        get() = if (gamesStarted == 0) 0 else ((gamesWon * 100.0) / gamesStarted).toInt()

    val averageTimeSeconds: Long?
        get() = if (gamesWon == 0) null else totalTimeSeconds / gamesWon
}

data class HintResult(
    val row: Int,
    val col: Int,
    val value: Int,
    val explanation: String
)

data class GeneratedPuzzle(
    val difficulty: Difficulty,
    val cells: List<SudokuCell>,
    val solution: List<Int>
)

data class SavedGameState(
    val difficulty: Difficulty,
    val cells: List<SudokuCell>,
    val solution: List<Int>,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val maxMistakes: Int,
    val hintsUsed: Int
)
