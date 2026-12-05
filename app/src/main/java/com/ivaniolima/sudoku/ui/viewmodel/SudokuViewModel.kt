package com.ivaniolima.sudoku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ivaniolima.sudoku.data.SudokuRepository
import com.ivaniolima.sudoku.domain.AppThemeMode
import com.ivaniolima.sudoku.domain.Difficulty
import com.ivaniolima.sudoku.domain.DifficultyStats
import com.ivaniolima.sudoku.domain.GameSettings
import com.ivaniolima.sudoku.domain.SavedGameState
import com.ivaniolima.sudoku.domain.SudokuBoard
import com.ivaniolima.sudoku.domain.SudokuCell
import com.ivaniolima.sudoku.domain.SudokuGenerator
import com.ivaniolima.sudoku.ui.util.HapticHelper
import com.ivaniolima.sudoku.ui.util.HapticPattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
    HOME,
    GAME,
    STATS,
    SETTINGS
}

data class SudokuUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val previousScreen: AppScreen = AppScreen.HOME,
    val isGenerating: Boolean = false,
    val difficulty: Difficulty = Difficulty.EASY,
    val cells: List<SudokuCell> = emptyList(),
    val solution: List<Int> = emptyList(),
    val selectedRow: Int? = null,
    val selectedCol: Int? = null,
    val isPencilMode: Boolean = false,
    val isFastMode: Boolean = false,
    val fastModeDigit: Int? = null,
    val isFastPencilActive: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val isPaused: Boolean = false,
    val mistakes: Int = 0,
    val maxMistakes: Int = 3,
    val hintsUsed: Int = 0,
    val isWon: Boolean = false,
    val isNewRecord: Boolean = false,
    val isGameOver: Boolean = false,
    val hintMessage: String? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val savedGamePreview: SavedGameState? = null,
    val settings: GameSettings = GameSettings(),
    val stats: Map<Difficulty, DifficultyStats> = Difficulty.entries.associateWith { DifficultyStats() }
) {
    val selectedCell: SudokuCell?
        get() {
            val r = selectedRow ?: return null
            val c = selectedCol ?: return null
            val idx = SudokuBoard.indexOf(r, c)
            return cells.getOrNull(idx)
        }

    val remainingByDigit: Map<Int, Int>
        get() = SudokuBoard.remainingCountByDigit(cells, solution)

    val conflictingIndices: Set<Int>
        get() = if (settings.highlightConflicts) SudokuBoard.conflictingIndices(cells) else emptySet()

    val activeHighlightedDigit: Int
        get() = when {
            isFastMode && fastModeDigit != null -> fastModeDigit
            else -> selectedCell?.value ?: 0
        }

    val currentStreak: Int
        get() = stats[difficulty]?.currentStreak ?: 0
}

class SudokuViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SudokuRepository(application)
    private val generator = SudokuGenerator()
    private val haptics = HapticHelper(application)

    private val _uiState = MutableStateFlow(SudokuUiState())
    val uiState: StateFlow<SudokuUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<List<SudokuCell>>()
    private val redoStack = ArrayDeque<List<SudokuCell>>()
    private var timerJob: Job? = null

    init {
        val settings = repository.loadSettings()
        val stats = repository.loadAllStats()
        val savedGame = repository.loadSavedGame()
        _uiState.value = SudokuUiState(
            settings = settings,
            stats = stats,
            savedGamePreview = savedGame,
            maxMistakes = settings.maxMistakes
        )
    }

    // ---- Navigation ----

    fun navigateTo(screen: AppScreen) {
        val current = _uiState.value.currentScreen
        if (current == AppScreen.GAME && screen != AppScreen.GAME) {
            pauseTimerAndPersist()
        }
        _uiState.update { state ->
            state.copy(
                previousScreen = if (screen == AppScreen.SETTINGS || screen == AppScreen.STATS) current else AppScreen.HOME,
                currentScreen = screen,
                savedGamePreview = if (screen == AppScreen.HOME) repository.loadSavedGame() else state.savedGamePreview
            )
        }
        if (screen == AppScreen.GAME) {
            val state = _uiState.value
            if (!state.isPaused && !state.isWon && !state.isGameOver && state.cells.isNotEmpty()) {
                startTimer()
            }
        }
    }

    fun navigateBack() {
        val state = _uiState.value
        when (state.currentScreen) {
            AppScreen.GAME -> {
                pauseTimerAndPersist()
                _uiState.update {
                    it.copy(
                        currentScreen = AppScreen.HOME,
                        isPaused = false,
                        savedGamePreview = repository.loadSavedGame()
                    )
                }
            }
            AppScreen.SETTINGS, AppScreen.STATS -> {
                val target = if (state.previousScreen == AppScreen.GAME && state.cells.isNotEmpty()) {
                    AppScreen.GAME
                } else {
                    AppScreen.HOME
                }
                navigateTo(target)
            }
            AppScreen.HOME -> Unit
        }
    }

    fun onAppBackgrounded() {
        val state = _uiState.value
        if (state.currentScreen == AppScreen.GAME && state.cells.isNotEmpty() && !state.isWon && !state.isGameOver) {
            stopTimer()
            persistCurrentGame()
            _uiState.update { it.copy(isPaused = true) }
        }
    }

    // ---- Game Lifecycle ----

    fun startNewGame(difficulty: Difficulty) {
        stopTimer()
        undoStack.clear()
        redoStack.clear()

        _uiState.update {
            it.copy(
                currentScreen = AppScreen.GAME,
                isGenerating = true,
                difficulty = difficulty,
                hintMessage = null,
                isPaused = false,
                isWon = false,
                isNewRecord = false,
                isGameOver = false
            )
        }

        viewModelScope.launch {
            val puzzle = withContext(Dispatchers.Default) {
                generator.generate(difficulty)
            }
            val currentSettings = _uiState.value.settings
            val updatedStats = recordGameStarted(difficulty)

            val firstEmpty = puzzle.cells.firstOrNull { it.isEmpty }
            _uiState.update { state ->
                val remaining = SudokuBoard.remainingCountByDigit(puzzle.cells, puzzle.solution)
                val initialFastDigit = if (state.isFastMode) {
                    (1..9).firstOrNull { (remaining[it] ?: 0) > 0 } ?: 1
                } else {
                    null
                }
                state.copy(
                    isGenerating = false,
                    difficulty = difficulty,
                    cells = puzzle.cells,
                    solution = puzzle.solution,
                    selectedRow = firstEmpty?.row,
                    selectedCol = firstEmpty?.col,
                    isPencilMode = false,
                    fastModeDigit = initialFastDigit,
                    isFastPencilActive = false,
                    elapsedSeconds = 0L,
                    isPaused = false,
                    mistakes = 0,
                    maxMistakes = currentSettings.maxMistakes,
                    hintsUsed = 0,
                    isWon = false,
                    isNewRecord = false,
                    isGameOver = false,
                    hintMessage = null,
                    canUndo = false,
                    canRedo = false,
                    stats = updatedStats
                )
            }
            persistCurrentGame()
            startTimer()
        }
    }

    fun continueSavedGame() {
        val saved = repository.loadSavedGame() ?: return
        stopTimer()
        undoStack.clear()
        redoStack.clear()

        val settings = _uiState.value.settings
        val recalculated = SudokuBoard.recalculateErrors(
            cells = saved.cells,
            solution = saved.solution,
            highlightConflicts = settings.highlightConflicts
        )
        val firstEmpty = recalculated.firstOrNull { it.isEmpty }

        _uiState.update { state ->
            val remaining = SudokuBoard.remainingCountByDigit(recalculated, saved.solution)
            val initialFastDigit = if (state.isFastMode) {
                (1..9).firstOrNull { (remaining[it] ?: 0) > 0 } ?: 1
            } else {
                null
            }
            state.copy(
                currentScreen = AppScreen.GAME,
                isGenerating = false,
                difficulty = saved.difficulty,
                cells = recalculated,
                solution = saved.solution,
                selectedRow = firstEmpty?.row,
                selectedCol = firstEmpty?.col,
                isPencilMode = false,
                fastModeDigit = initialFastDigit,
                isFastPencilActive = false,
                elapsedSeconds = saved.elapsedSeconds,
                isPaused = false,
                mistakes = saved.mistakes,
                maxMistakes = saved.maxMistakes,
                hintsUsed = saved.hintsUsed,
                isWon = false,
                isNewRecord = false,
                isGameOver = settings.mistakeLimitEnabled && saved.mistakes >= saved.maxMistakes,
                hintMessage = null,
                canUndo = false,
                canRedo = false
            )
        }

        if (!_uiState.value.isGameOver) {
            startTimer()
        }
    }

    fun restartCurrentPuzzle() {
        val state = _uiState.value
        if (state.cells.isEmpty()) return
        stopTimer()
        undoStack.clear()
        redoStack.clear()

        val resetCells = state.cells.map { cell ->
            if (cell.isFixed) {
                cell.copy(isError = false, notes = emptySet())
            } else {
                cell.copy(value = 0, notes = emptySet(), isError = false, isHinted = false)
            }
        }
        val firstEmpty = resetCells.firstOrNull { it.isEmpty }

        _uiState.update {
            val remaining = SudokuBoard.remainingCountByDigit(resetCells, it.solution)
            val initialFastDigit = if (it.isFastMode) {
                (1..9).firstOrNull { d -> (remaining[d] ?: 0) > 0 } ?: 1
            } else {
                null
            }
            it.copy(
                cells = resetCells,
                selectedRow = firstEmpty?.row,
                selectedCol = firstEmpty?.col,
                fastModeDigit = initialFastDigit,
                isFastPencilActive = false,
                elapsedSeconds = 0L,
                isPaused = false,
                mistakes = 0,
                maxMistakes = it.settings.maxMistakes,
                hintsUsed = 0,
                isWon = false,
                isNewRecord = false,
                isGameOver = false,
                hintMessage = null,
                canUndo = false,
                canRedo = false
            )
        }
        persistCurrentGame()
        startTimer()
    }

    fun continueAfterMistakeLimit() {
        val state = _uiState.value
        if (!state.isGameOver) return
        _uiState.update {
            it.copy(
                isGameOver = false,
                maxMistakes = it.mistakes + 1,
                isPaused = false
            )
        }
        persistCurrentGame()
        startTimer()
    }

    // ---- Board Interactions ----

    fun selectCell(row: Int, col: Int) {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver || state.isGenerating) return
        val idx = SudokuBoard.indexOf(row, col)
        val cell = state.cells.getOrNull(idx) ?: return

        if (state.isFastMode) {
            val activeDigit = state.fastModeDigit
            // Tapping an empty cell (or an erroneous cell) in Fast Mode immediately fills it with the selected digit
            if (!cell.isFixed && (cell.value == 0 || (cell.isError && !state.isPencilMode)) && activeDigit != null) {
                _uiState.update { it.copy(selectedRow = row, selectedCol = col) }
                applyDigitToCell(row, col, activeDigit)
                return
            }
            // Tapping a filled cell in Fast Mode selects that cell and switches the active fast digit to its value
            haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
            val newFastDigit = if (cell.value in 1..9) cell.value else activeDigit
            _uiState.update {
                it.copy(
                    selectedRow = row,
                    selectedCol = col,
                    fastModeDigit = newFastDigit
                )
            }
            return
        }

        haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
        _uiState.update {
            it.copy(
                selectedRow = row,
                selectedCol = col
            )
        }
    }

    fun toggleFastMode() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver || state.isGenerating) return
        haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
        val enabling = !state.isFastMode
        val chosenDigit = if (enabling) {
            val remaining = state.remainingByDigit
            val fromSelected = state.selectedCell?.value?.takeIf { it in 1..9 && (state.isPencilMode || (remaining[it] ?: 0) > 0) }
            val fromPrevious = state.fastModeDigit?.takeIf { it in 1..9 && (state.isPencilMode || (remaining[it] ?: 0) > 0) }
            fromSelected ?: fromPrevious ?: (1..9).firstOrNull { (remaining[it] ?: 0) > 0 } ?: 1
        } else {
            null
        }
        _uiState.update {
            it.copy(
                isFastMode = enabling,
                fastModeDigit = chosenDigit
            )
        }
    }

    fun togglePencilMode() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver) return
        haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
        _uiState.update { it.copy(isPencilMode = !it.isPencilMode) }
    }

    fun inputNumber(digit: Int) {
        if (digit !in 1..9) return
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver || state.isGenerating) return

        // In Fast Mode, tapping a number on the pad selects/arms that digit for tap-to-fill on empty cells
        if (state.isFastMode) {
            haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
            _uiState.update {
                it.copy(
                    fastModeDigit = digit,
                    hintMessage = null
                )
            }
            return
        }

        val row = state.selectedRow ?: return
        val col = state.selectedCol ?: return
        applyDigitToCell(row, col, digit)
    }

    private fun applyDigitToCell(row: Int, col: Int, digit: Int) {
        val state = _uiState.value
        val idx = SudokuBoard.indexOf(row, col)
        val cell = state.cells.getOrNull(idx) ?: return
        if (cell.isFixed) return

        if (state.isPencilMode) {
            if (cell.value != 0) return
            pushUndoSnapshot(state.cells)
            val updatedNotes = if (digit in cell.notes) cell.notes - digit else cell.notes + digit
            val updatedCells = state.cells.toMutableList().apply {
                this[idx] = cell.copy(notes = updatedNotes)
            }
            haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
            _uiState.update {
                it.copy(
                    cells = updatedCells,
                    hintMessage = null,
                    canUndo = undoStack.isNotEmpty(),
                    canRedo = redoStack.isNotEmpty()
                )
            }
            persistCurrentGame()
            return
        }

        // Normal value input
        if (cell.value == digit && !cell.isError) return

        pushUndoSnapshot(state.cells)
        val isCorrect = state.solution.getOrNull(idx) == digit
        var updatedCells = state.cells.toMutableList().apply {
            this[idx] = cell.copy(
                value = digit,
                notes = emptySet(),
                isHinted = false
            )
        }.toList()

        if (isCorrect && state.settings.autoRemoveNotes) {
            updatedCells = generator.removeNotesForDigit(updatedCells, row, col, digit)
        }

        updatedCells = SudokuBoard.recalculateErrors(
            cells = updatedCells,
            solution = state.solution,
            highlightConflicts = state.settings.highlightConflicts
        )

        var newMistakes = state.mistakes
        var newGameOver = false

        if (!isCorrect) {
            newMistakes++
            haptics.trigger(HapticPattern.ERROR, state.settings.hapticEnabled)
            if (state.settings.mistakeLimitEnabled && newMistakes >= state.maxMistakes) {
                newGameOver = true
                stopTimer()
                recordStreakBroken(state.difficulty)
            }
        } else {
            haptics.trigger(HapticPattern.INPUT, state.settings.hapticEnabled)
        }

        val solved = SudokuBoard.isSolved(updatedCells, state.solution)
        if (solved) {
            handleVictory(updatedCells, newMistakes)
            return
        }

        // If in Fast Mode and the current digit is now completed (0 remaining), advance to the next incomplete digit
        val nextFastDigit = if (state.isFastMode) {
            val remaining = SudokuBoard.remainingCountByDigit(updatedCells, state.solution)
            if ((remaining[digit] ?: 0) == 0) {
                (1..9).firstOrNull { (remaining[it] ?: 0) > 0 } ?: digit
            } else {
                digit
            }
        } else {
            state.fastModeDigit
        }

        _uiState.update {
            it.copy(
                cells = updatedCells,
                mistakes = newMistakes,
                isGameOver = newGameOver,
                fastModeDigit = nextFastDigit,
                hintMessage = null,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        persistCurrentGame()
    }

    fun eraseSelectedCell() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver || state.isGenerating) return
        val row = state.selectedRow ?: return
        val col = state.selectedCol ?: return
        val idx = SudokuBoard.indexOf(row, col)
        val cell = state.cells.getOrNull(idx) ?: return
        if (cell.isFixed || (cell.value == 0 && cell.notes.isEmpty())) return

        pushUndoSnapshot(state.cells)
        val updatedCells = state.cells.toMutableList().apply {
            this[idx] = cell.copy(value = 0, notes = emptySet(), isError = false, isHinted = false)
        }
        val recalculated = SudokuBoard.recalculateErrors(
            cells = updatedCells,
            solution = state.solution,
            highlightConflicts = state.settings.highlightConflicts
        )

        haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
        _uiState.update {
            it.copy(
                cells = recalculated,
                isFastPencilActive = recalculated.any { c -> c.notes.isNotEmpty() } && it.isFastPencilActive,
                hintMessage = null,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        persistCurrentGame()
    }

    fun undo() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver || undoStack.isEmpty()) return
        redoStack.addLast(state.cells)
        val previous = undoStack.removeLast()
        val recalculated = SudokuBoard.recalculateErrors(
            cells = previous,
            solution = state.solution,
            highlightConflicts = state.settings.highlightConflicts
        )
        haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
        _uiState.update {
            it.copy(
                cells = recalculated,
                isFastPencilActive = recalculated.any { c -> c.notes.isNotEmpty() } && it.isFastPencilActive,
                hintMessage = null,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        persistCurrentGame()
    }

    fun redo() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver || redoStack.isEmpty()) return
        undoStack.addLast(state.cells)
        val next = redoStack.removeLast()
        val recalculated = SudokuBoard.recalculateErrors(
            cells = next,
            solution = state.solution,
            highlightConflicts = state.settings.highlightConflicts
        )
        haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
        _uiState.update {
            it.copy(
                cells = recalculated,
                hintMessage = null,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        persistCurrentGame()
    }

    fun useHint() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver || state.isGenerating) return

        val hint = generator.findSmartHint(
            cells = state.cells,
            solution = state.solution,
            selectedRow = state.selectedRow,
            selectedCol = state.selectedCol
        ) ?: return

        pushUndoSnapshot(state.cells)
        val idx = SudokuBoard.indexOf(hint.row, hint.col)
        var updatedCells = state.cells.toMutableList().apply {
            this[idx] = this[idx].copy(
                value = hint.value,
                notes = emptySet(),
                isError = false,
                isHinted = true
            )
        }.toList()

        if (state.settings.autoRemoveNotes) {
            updatedCells = generator.removeNotesForDigit(updatedCells, hint.row, hint.col, hint.value)
        }

        updatedCells = SudokuBoard.recalculateErrors(
            cells = updatedCells,
            solution = state.solution,
            highlightConflicts = state.settings.highlightConflicts
        )

        haptics.trigger(HapticPattern.INPUT, state.settings.hapticEnabled)

        val newHintsUsed = state.hintsUsed + 1
        if (SudokuBoard.isSolved(updatedCells, state.solution)) {
            _uiState.update {
                it.copy(
                    selectedRow = hint.row,
                    selectedCol = hint.col,
                    hintsUsed = newHintsUsed
                )
            }
            handleVictory(updatedCells, state.mistakes)
            return
        }

        _uiState.update {
            it.copy(
                cells = updatedCells,
                selectedRow = hint.row,
                selectedCol = hint.col,
                hintsUsed = newHintsUsed,
                hintMessage = hint.explanation,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        persistCurrentGame()
    }

    fun toggleFastPencil() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver || state.isGenerating) return

        val autoFilled = generator.fillAllAutoNotes(state.cells)
        val alreadyHasAllCandidates = state.cells.indices.all { i ->
            state.cells[i].value != 0 || state.cells[i].notes == autoFilled[i].notes
        }

        pushUndoSnapshot(state.cells)
        if (state.isFastPencilActive && alreadyHasAllCandidates) {
            val cleared = state.cells.map { cell ->
                if (cell.value == 0) cell.copy(notes = emptySet()) else cell
            }
            haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
            _uiState.update {
                it.copy(
                    cells = cleared,
                    isFastPencilActive = false,
                    hintMessage = null,
                    canUndo = undoStack.isNotEmpty(),
                    canRedo = redoStack.isNotEmpty()
                )
            }
        } else {
            haptics.trigger(HapticPattern.INPUT, state.settings.hapticEnabled)
            _uiState.update {
                it.copy(
                    cells = autoFilled,
                    isFastPencilActive = true,
                    hintMessage = null,
                    canUndo = undoStack.isNotEmpty(),
                    canRedo = redoStack.isNotEmpty()
                )
            }
        }
        persistCurrentGame()
    }

    fun fillAllAutoNotes() {
        toggleFastPencil()
    }

    fun dismissHintMessage() {
        _uiState.update { it.copy(hintMessage = null) }
    }

    fun togglePause() {
        val state = _uiState.value
        if (state.isWon || state.isGameOver || state.isGenerating) return
        val nowPaused = !state.isPaused
        haptics.trigger(HapticPattern.TAP, state.settings.hapticEnabled)
        if (nowPaused) {
            stopTimer()
            persistCurrentGame()
        } else {
            startTimer()
        }
        _uiState.update { it.copy(isPaused = nowPaused) }
    }

    // ---- Settings & Stats ----

    fun setThemeMode(mode: AppThemeMode) {
        updateSettings { it.copy(themeMode = mode) }
    }

    fun cycleThemeQuickly() {
        val modes = AppThemeMode.entries
        val currentIdx = modes.indexOf(_uiState.value.settings.themeMode)
        val next = modes[(currentIdx + 1) % modes.size]
        setThemeMode(next)
    }

    fun setHapticEnabled(enabled: Boolean) {
        updateSettings { it.copy(hapticEnabled = enabled) }
        if (enabled) haptics.trigger(HapticPattern.TAP, true)
    }

    fun setAutoRemoveNotes(enabled: Boolean) {
        updateSettings { it.copy(autoRemoveNotes = enabled) }
    }

    fun setHighlightConflicts(enabled: Boolean) {
        updateSettings { it.copy(highlightConflicts = enabled) }
    }

    fun setHighlightSameNumbers(enabled: Boolean) {
        updateSettings { it.copy(highlightSameNumbers = enabled) }
    }

    fun setMistakeLimitEnabled(enabled: Boolean) {
        updateSettings { it.copy(mistakeLimitEnabled = enabled) }
    }

    fun resetStatistics() {
        repository.resetAllStats()
        _uiState.update {
            it.copy(stats = Difficulty.entries.associateWith { DifficultyStats() })
        }
    }

    private fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val updated = transform(_uiState.value.settings)
        repository.saveSettings(updated)
        _uiState.update { state ->
            val updatedCells = if (state.cells.isNotEmpty()) {
                SudokuBoard.recalculateErrors(
                    cells = state.cells,
                    solution = state.solution,
                    highlightConflicts = updated.highlightConflicts
                )
            } else {
                state.cells
            }
            val clearedGameOver = if (!updated.mistakeLimitEnabled) false else state.isGameOver
            state.copy(
                settings = updated,
                cells = updatedCells,
                isGameOver = clearedGameOver
            )
        }
    }

    // ---- Internal Helpers ----

    private fun handleVictory(solvedCells: List<SudokuCell>, mistakesCount: Int) {
        stopTimer()
        haptics.trigger(HapticPattern.VICTORY, _uiState.value.settings.hapticEnabled)
        repository.clearSavedGame()

        val state = _uiState.value
        val difficulty = state.difficulty
        val currentStats = state.stats[difficulty] ?: DifficultyStats()
        val elapsed = state.elapsedSeconds
        val isNewRecord = currentStats.bestTimeSeconds == null || elapsed < currentStats.bestTimeSeconds
        val newStreak = currentStats.currentStreak + 1
        val updatedDifficultyStats = currentStats.copy(
            gamesWon = currentStats.gamesWon + 1,
            bestTimeSeconds = if (isNewRecord) elapsed else currentStats.bestTimeSeconds,
            totalTimeSeconds = currentStats.totalTimeSeconds + elapsed,
            currentStreak = newStreak,
            bestStreak = maxOf(currentStats.bestStreak, newStreak)
        )
        repository.saveStatsFor(difficulty, updatedDifficultyStats)
        val allStats = state.stats.toMutableMap().apply { put(difficulty, updatedDifficultyStats) }

        _uiState.update {
            it.copy(
                cells = solvedCells,
                mistakes = mistakesCount,
                isWon = true,
                isNewRecord = isNewRecord,
                isPaused = false,
                isGameOver = false,
                hintMessage = null,
                savedGamePreview = null,
                stats = allStats,
                canUndo = false,
                canRedo = false
            )
        }
    }

    private fun recordGameStarted(difficulty: Difficulty): Map<Difficulty, DifficultyStats> {
        val current = _uiState.value.stats[difficulty] ?: DifficultyStats()
        val updated = current.copy(gamesStarted = current.gamesStarted + 1)
        repository.saveStatsFor(difficulty, updated)
        return _uiState.value.stats.toMutableMap().apply { put(difficulty, updated) }
    }

    private fun recordStreakBroken(difficulty: Difficulty) {
        val current = _uiState.value.stats[difficulty] ?: DifficultyStats()
        if (current.currentStreak == 0) return
        val updated = current.copy(currentStreak = 0)
        repository.saveStatsFor(difficulty, updated)
        _uiState.update { state ->
            state.copy(stats = state.stats.toMutableMap().apply { put(difficulty, updated) })
        }
    }

    private fun pushUndoSnapshot(snapshot: List<SudokuCell>) {
        if (undoStack.size >= MAX_HISTORY) {
            undoStack.removeFirst()
        }
        undoStack.addLast(snapshot)
        redoStack.clear()
    }

    private fun startTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val state = _uiState.value
                if (state.currentScreen == AppScreen.GAME &&
                    !state.isPaused &&
                    !state.isWon &&
                    !state.isGameOver &&
                    !state.isGenerating
                ) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
                    if ((state.elapsedSeconds + 1L) % 10L == 0L) {
                        persistCurrentGame()
                    }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun pauseTimerAndPersist() {
        stopTimer()
        persistCurrentGame()
    }

    private fun persistCurrentGame() {
        val state = _uiState.value
        if (state.cells.size != 81 || state.solution.size != 81 || state.isWon) return
        val saved = SavedGameState(
            difficulty = state.difficulty,
            cells = state.cells,
            solution = state.solution,
            elapsedSeconds = state.elapsedSeconds,
            mistakes = state.mistakes,
            maxMistakes = state.maxMistakes,
            hintsUsed = state.hintsUsed
        )
        repository.saveGame(saved)
    }

    override fun onCleared() {
        pauseTimerAndPersist()
        super.onCleared()
    }

    companion object {
        private const val MAX_HISTORY = 100
    }
}
