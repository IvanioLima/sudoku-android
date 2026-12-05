package com.ivaniolima.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ivaniolima.sudoku.ui.screens.GameScreen
import com.ivaniolima.sudoku.ui.screens.HomeScreen
import com.ivaniolima.sudoku.ui.screens.SettingsScreen
import com.ivaniolima.sudoku.ui.screens.StatsScreen
import com.ivaniolima.sudoku.ui.theme.SudokuTheme
import com.ivaniolima.sudoku.ui.viewmodel.AppScreen
import com.ivaniolima.sudoku.ui.viewmodel.SudokuViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SudokuViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SudokuApp(viewModel = viewModel)
        }
    }
}

@Composable
fun SudokuApp(viewModel: SudokuViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler(enabled = state.currentScreen != AppScreen.HOME) {
        viewModel.navigateBack()
    }

    SudokuTheme(themeMode = state.settings.themeMode) {
        when (state.currentScreen) {
            AppScreen.HOME -> HomeScreen(
                themeMode = state.settings.themeMode,
                savedGame = state.savedGamePreview,
                stats = state.stats,
                onContinueGame = { viewModel.continueSavedGame() },
                onStartNewGame = { viewModel.startNewGame(it) },
                onOpenStats = { viewModel.navigateTo(AppScreen.STATS) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                onCycleTheme = { viewModel.cycleThemeQuickly() }
            )

            AppScreen.GAME -> GameScreen(
                state = state,
                onBack = { viewModel.navigateBack() },
                onCellClick = { r, c -> viewModel.selectCell(r, c) },
                onNumberInput = { digit -> viewModel.inputNumber(digit) },
                onToggleFastMode = { viewModel.toggleFastMode() },
                onToggleFastPencil = { viewModel.toggleFastPencil() },
                onTogglePencil = { viewModel.togglePencilMode() },
                onErase = { viewModel.eraseSelectedCell() },
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onHint = { viewModel.useHint() },
                onDismissHint = { viewModel.dismissHintMessage() },
                onTogglePause = { viewModel.togglePause() },
                onRestartPuzzle = { viewModel.restartCurrentPuzzle() },
                onNewGame = { viewModel.startNewGame(it) },
                onContinueAfterGameOver = { viewModel.continueAfterMistakeLimit() },
                onCycleTheme = { viewModel.cycleThemeQuickly() },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) }
            )

            AppScreen.STATS -> StatsScreen(
                stats = state.stats,
                onBack = { viewModel.navigateBack() },
                onResetStats = { viewModel.resetStatistics() }
            )

            AppScreen.SETTINGS -> SettingsScreen(
                settings = state.settings,
                onBack = { viewModel.navigateBack() },
                onSelectTheme = { viewModel.setThemeMode(it) },
                onToggleHaptic = { viewModel.setHapticEnabled(it) },
                onToggleAutoRemoveNotes = { viewModel.setAutoRemoveNotes(it) },
                onToggleHighlightConflicts = { viewModel.setHighlightConflicts(it) },
                onToggleHighlightSameNumbers = { viewModel.setHighlightSameNumbers(it) },
                onToggleMistakeLimit = { viewModel.setMistakeLimitEnabled(it) }
            )
        }
    }
}
