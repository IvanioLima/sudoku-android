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

data class WinRecordResult(
    val stats: DifficultyStats,
    val isNewOverallRecord: Boolean,
    val isNewWeeklyRecord: Boolean,
    val isNewMonthlyRecord: Boolean
) {
    val hasAnyNewRecord: Boolean
        get() = isNewOverallRecord || isNewWeeklyRecord || isNewMonthlyRecord
}

data class DifficultyStats(
    val gamesStarted: Int = 0,
    val gamesWon: Int = 0,
    val bestTimeSeconds: Long? = null,
    val weeklyBestTimeSeconds: Long? = null,
    val weeklyPeriodKey: String? = null,
    val monthlyBestTimeSeconds: Long? = null,
    val monthlyPeriodKey: String? = null,
    val totalTimeSeconds: Long = 0L,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
) {
    val winRatePercent: Int
        get() = if (gamesStarted == 0) 0 else ((gamesWon * 100.0) / gamesStarted).toInt()

    val averageTimeSeconds: Long?
        get() = if (gamesWon == 0) null else totalTimeSeconds / gamesWon

    fun activeWeeklyBest(currentWeekKey: String = RecordPeriod.currentWeekKey()): Long? =
        if (weeklyPeriodKey == currentWeekKey) weeklyBestTimeSeconds else null

    fun activeMonthlyBest(currentMonthKey: String = RecordPeriod.currentMonthKey()): Long? =
        if (monthlyPeriodKey == currentMonthKey) monthlyBestTimeSeconds else null

    fun recordWin(
        elapsedSeconds: Long,
        currentWeekKey: String = RecordPeriod.currentWeekKey(),
        currentMonthKey: String = RecordPeriod.currentMonthKey()
    ): WinRecordResult {
        val isNewOverall = bestTimeSeconds == null || elapsedSeconds < bestTimeSeconds
        val currentWeekly = activeWeeklyBest(currentWeekKey)
        val isNewWeekly = currentWeekly == null || elapsedSeconds < currentWeekly
        val currentMonthly = activeMonthlyBest(currentMonthKey)
        val isNewMonthly = currentMonthly == null || elapsedSeconds < currentMonthly
        val newStreak = currentStreak + 1

        val updated = copy(
            gamesWon = gamesWon + 1,
            bestTimeSeconds = if (isNewOverall) elapsedSeconds else bestTimeSeconds,
            weeklyBestTimeSeconds = if (isNewWeekly) elapsedSeconds else currentWeekly,
            weeklyPeriodKey = currentWeekKey,
            monthlyBestTimeSeconds = if (isNewMonthly) elapsedSeconds else currentMonthly,
            monthlyPeriodKey = currentMonthKey,
            totalTimeSeconds = totalTimeSeconds + elapsedSeconds,
            currentStreak = newStreak,
            bestStreak = maxOf(bestStreak, newStreak)
        )
        return WinRecordResult(
            stats = updated,
            isNewOverallRecord = isNewOverall,
            isNewWeeklyRecord = isNewWeekly,
            isNewMonthlyRecord = isNewMonthly
        )
    }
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
