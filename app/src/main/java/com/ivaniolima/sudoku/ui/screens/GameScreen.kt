package com.ivaniolima.sudoku.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivaniolima.sudoku.domain.Difficulty
import com.ivaniolima.sudoku.domain.SudokuBoard
import com.ivaniolima.sudoku.ui.components.SudokuGrid
import com.ivaniolima.sudoku.ui.theme.LocalSudokuBoardColors
import com.ivaniolima.sudoku.ui.viewmodel.SudokuUiState

@Composable
fun GameScreen(
    state: SudokuUiState,
    onBack: () -> Unit,
    onCellClick: (Int, Int) -> Unit,
    onNumberInput: (Int) -> Unit,
    onTogglePencil: () -> Unit,
    onErase: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit,
    onAutoNotes: () -> Unit,
    onDismissHint: () -> Unit,
    onTogglePause: () -> Unit,
    onRestartPuzzle: () -> Unit,
    onNewGame: (Difficulty) -> Unit,
    onContinueAfterGameOver: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val boardColors = LocalSudokuBoardColors.current
    var showMenu by remember { mutableStateOf(false) }
    var showRestartConfirm by remember { mutableStateOf(false) }
    var showNewGamePicker by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Voltar"
                            )
                        }
                        Text(
                            text = state.difficulty.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onTogglePause) {
                            Icon(
                                imageVector = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = if (state.isPaused) "Continuar" else "Pausar"
                            )
                        }

                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Mais opções"
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Preencher auto-notas") },
                                    leadingIcon = { Icon(Icons.Rounded.AutoFixHigh, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        onAutoNotes()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Reiniciar tabuleiro") },
                                    leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        showRestartConfirm = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Novo jogo") },
                                    leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        showNewGamePicker = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Configurações") },
                                    leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        onOpenSettings()
                                    }
                                )
                            }
                        }
                    }
                }

                // Status Strip: Mistakes | Hints | Timer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val mistakeText = if (state.settings.mistakeLimitEnabled) {
                        "Erros: ${state.mistakes}/${state.maxMistakes}"
                    } else {
                        "Erros: ${state.mistakes}"
                    }
                    val mistakeColor = if (state.mistakes > 0) {
                        boardColors.textError
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = mistakeColor
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = mistakeText,
                            style = MaterialTheme.typography.labelLarge,
                            color = mistakeColor
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Dicas: ${state.hintsUsed}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTogglePause)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = SudokuBoard.formatElapsedTime(state.elapsedSeconds),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Board Area
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SudokuGrid(
                    cells = state.cells,
                    selectedRow = state.selectedRow,
                    selectedCol = state.selectedCol,
                    conflictingIndices = state.conflictingIndices,
                    highlightSameNumbers = state.settings.highlightSameNumbers,
                    isPaused = state.isPaused,
                    isGenerating = state.isGenerating,
                    onCellClick = onCellClick,
                    onResumeClick = onTogglePause
                )

                // Smart Hint Banner
                AnimatedVisibility(
                    visible = state.hintMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    state.hintMessage?.let { msg ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                IconButton(
                                    onClick = onDismissHint,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Fechar dica",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Controls: Action Bar + Number Pad
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Action Toolbar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ActionToolButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = "Desfazer",
                        enabled = state.canUndo && !state.isPaused,
                        onClick = onUndo,
                        modifier = Modifier.weight(1f)
                    )
                    ActionToolButton(
                        icon = Icons.AutoMirrored.Rounded.Redo,
                        label = "Refazer",
                        enabled = state.canRedo && !state.isPaused,
                        onClick = onRedo,
                        modifier = Modifier.weight(1f)
                    )
                    ActionToolButton(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        label = "Apagar",
                        enabled = !state.isPaused && state.selectedCell?.isFixed == false,
                        onClick = onErase,
                        modifier = Modifier.weight(1f)
                    )
                    PencilToolButton(
                        isActive = state.isPencilMode,
                        enabled = !state.isPaused,
                        onClick = onTogglePencil,
                        modifier = Modifier.weight(1f)
                    )
                    ActionToolButton(
                        icon = Icons.Rounded.Lightbulb,
                        label = "Dica",
                        enabled = !state.isPaused && !state.isGenerating,
                        onClick = onHint,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Number Pad 1..9
                val remainingMap = state.remainingByDigit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (digit in 1..9) {
                        val remaining = remainingMap[digit] ?: 0
                        val isCompleted = remaining == 0 && !state.isPencilMode
                        NumberKeyButton(
                            digit = digit,
                            remaining = remaining,
                            isPencilMode = state.isPencilMode,
                            isCompleted = isCompleted,
                            enabled = !state.isPaused && !state.isGenerating,
                            onClick = { onNumberInput(digit) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // ---- Dialogs ----

    if (state.isWon) {
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = boardColors.accentGold,
                    modifier = Modifier.size(38.dp)
                )
            },
            title = {
                Text(
                    text = if (state.isNewRecord) "Novo Recorde!" else "Parabéns!",
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Você completou o Sudoku ${state.difficulty.displayName}!",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tempo: ${SudokuBoard.formatElapsedTime(state.elapsedSeconds)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Erros: ${state.mistakes} • Dicas usadas: ${state.hintsUsed}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { onNewGame(state.difficulty) }) {
                    Text("Jogar Novamente")
                }
            },
            dismissButton = {
                TextButton(onClick = onBack) {
                    Text("Início")
                }
            }
        )
    }

    if (state.isGameOver) {
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = boardColors.textError,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = { Text("Limite de Erros Atingido") },
            text = {
                Text(
                    text = "Você atingiu ${state.mistakes} erros nesta partida. Deseja uma segunda chance, reiniciar este tabuleiro ou começar um novo jogo?"
                )
            },
            confirmButton = {
                Button(onClick = onContinueAfterGameOver) {
                    Text("Segunda Chance (+1)")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = onRestartPuzzle) {
                        Text("Reiniciar")
                    }
                    TextButton(onClick = { onNewGame(state.difficulty) }) {
                        Text("Novo Jogo")
                    }
                }
            }
        )
    }

    if (showRestartConfirm) {
        AlertDialog(
            onDismissRequest = { showRestartConfirm = false },
            title = { Text("Reiniciar tabuleiro?") },
            text = {
                Text("Todas as suas jogadas, notas e o cronômetro desta partida serão zerados.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestartConfirm = false
                        onRestartPuzzle()
                    }
                ) {
                    Text("Reiniciar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showNewGamePicker) {
        AlertDialog(
            onDismissRequest = { showNewGamePicker = false },
            title = { Text("Novo Jogo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Escolha a dificuldade da nova partida:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Difficulty.entries.forEach { diff ->
                        OutlinedButton(
                            onClick = {
                                showNewGamePicker = false
                                onNewGame(diff)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(diff.displayName)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showNewGamePicker = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ActionToolButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onBackground
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun PencilToolButton(
    isActive: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardColors = LocalSudokuBoardColors.current
    val bgColor = if (isActive) boardColors.pencilActiveBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val contentColor = if (isActive) boardColors.pencilActiveContent else MaterialTheme.colorScheme.onBackground

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Modo Lápis",
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (isActive) "Lápis ON" else "Lápis",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun NumberKeyButton(
    digit: Int,
    remaining: Int,
    isPencilMode: Boolean,
    isCompleted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardColors = LocalSudokuBoardColors.current
    val bgColor = when {
        isCompleted -> boardColors.numberKeyCompletedBg
        isPencilMode -> boardColors.numberKeyBg.copy(alpha = 0.7f)
        else -> boardColors.numberKeyBg
    }
    val borderColor = if (isPencilMode) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    }

    Column(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .alpha(if (isCompleted) 0.35f else 1f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = digit.toString(),
            fontSize = if (isPencilMode) 19.sp else 22.sp,
            fontWeight = FontWeight.Bold,
            color = if (isPencilMode) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (remaining > 0) "$remaining" else "✓",
            fontSize = 10.sp,
            lineHeight = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
