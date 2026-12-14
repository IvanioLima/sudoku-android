package com.ivaniolima.sudoku.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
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
    onToggleFastMode: () -> Unit,
    onToggleFastPencil: () -> Unit,
    onTogglePencil: () -> Unit,
    onErase: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit,
    onDismissHint: () -> Unit,
    onTogglePause: () -> Unit,
    onRestartPuzzle: () -> Unit,
    onNewGame: (Difficulty) -> Unit,
    onContinueAfterGameOver: () -> Unit,
    onCycleTheme: () -> Unit,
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
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header + Status Strip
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
                                contentDescription = "Voltar",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.Medium
                                    )
                                ) {
                                    append("Sequência ")
                                }
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append("${state.currentStreak}")
                                }
                            },
                            fontSize = 18.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCycleTheme) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Alternar tema",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Configurações",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Mais opções",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Refazer jogada") },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = null)
                                    },
                                    enabled = state.canRedo && !state.isPaused,
                                    onClick = {
                                        showMenu = false
                                        onRedo()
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
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Status Strip: Mistakes (left) | Difficulty (center) | Timer + Pause (right)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp)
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

                    Text(
                        text = mistakeText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = mistakeColor,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    Text(
                        text = state.difficulty.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onTogglePause)
                            .padding(start = 6.dp, top = 2.dp, bottom = 2.dp)
                    ) {
                        Text(
                            text = SudokuBoard.formatElapsedTime(state.elapsedSeconds),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .border(
                                    width = 1.2.dp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = if (state.isPaused) "Continuar" else "Pausar",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Board Area + Fast Mode Selector directly below the grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SudokuGrid(
                    cells = state.cells,
                    selectedRow = state.selectedRow,
                    selectedCol = state.selectedCol,
                    highlightedDigit = state.activeHighlightedDigit,
                    isFastMode = state.isFastMode,
                    conflictingIndices = state.conflictingIndices,
                    highlightSameNumbers = state.settings.highlightSameNumbers,
                    isPaused = state.isPaused,
                    isGenerating = state.isGenerating,
                    onCellClick = onCellClick,
                    onResumeClick = onTogglePause
                )

                // Fast Mode selector bar directly below the board
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 2.dp, end = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                enabled = !state.isPaused && !state.isGenerating,
                                onClick = onToggleFastMode
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (state.isFastMode) {
                                boardColors.fastModeActive
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        val fastLabel = if (state.isFastMode && state.fastModeDigit != null) {
                            if (state.isPencilMode) {
                                "Modo rápido (Lápis): ${state.fastModeDigit}"
                            } else {
                                "Modo rápido: preencher ${state.fastModeDigit}"
                            }
                        } else {
                            "Modo rápido"
                        }
                        Text(
                            text = fastLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (state.isFastMode) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (state.isFastMode) {
                                boardColors.fastModeActive
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    FastModeToggleSwitch(
                        checked = state.isFastMode,
                        enabled = !state.isPaused && !state.isGenerating,
                        onToggle = onToggleFastMode
                    )
                }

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
                                .padding(top = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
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
                                        modifier = Modifier.size(16.dp),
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
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Fechar dica",
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Controls: 5-button Action Bar + Number Pad 1..9
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Action Toolbar matching inspiration layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionToolButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = "Desfazer",
                        enabled = state.canUndo && !state.isPaused,
                        onClick = onUndo,
                        modifier = Modifier.weight(1f)
                    )
                    ActionToolButton(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        label = "Apagar",
                        enabled = !state.isPaused && state.selectedCell?.isFixed == false,
                        onClick = onErase,
                        modifier = Modifier.weight(1f)
                    )
                    BadgedToolButton(
                        icon = Icons.Rounded.AutoFixHigh,
                        label = "Lápis rápido",
                        badgeText = if (state.isFastPencilActive) "ON" else "OFF",
                        isActive = state.isFastPencilActive,
                        enabled = !state.isPaused && !state.isGenerating,
                        onClick = onToggleFastPencil,
                        modifier = Modifier.weight(1f)
                    )
                    BadgedToolButton(
                        icon = Icons.Rounded.Edit,
                        label = "Lápis",
                        badgeText = if (state.isPencilMode) "ON" else "OFF",
                        isActive = state.isPencilMode,
                        enabled = !state.isPaused,
                        onClick = onTogglePencil,
                        modifier = Modifier.weight(1f)
                    )
                    BadgedToolButton(
                        icon = Icons.Rounded.Lightbulb,
                        label = "Dica",
                        badgeText = "∞",
                        isActive = false,
                        alwaysHighlightBadge = true,
                        enabled = !state.isPaused && !state.isGenerating,
                        onClick = onHint,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Number Pad 1..9
                val remainingMap = state.remainingByDigit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (digit in 1..9) {
                        val remaining = remainingMap[digit] ?: 0
                        val isCompleted = remaining == 0 && !state.isPencilMode
                        val isSelectedInFastMode = state.isFastMode && state.fastModeDigit == digit
                        NumberKeyButton(
                            digit = digit,
                            remaining = remaining,
                            isPencilMode = state.isPencilMode,
                            isSelectedInFastMode = isSelectedInFastMode,
                            isCompleted = isCompleted,
                            enabled = !state.isPaused && !state.isGenerating && (!isCompleted || state.isPencilMode),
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
        val beatenRecords = buildList {
            if (state.isNewRecord) add("Geral")
            if (state.isNewWeeklyRecord) add("Semanal")
            if (state.isNewMonthlyRecord) add("Mensal")
        }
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
                    text = if (beatenRecords.isNotEmpty()) "Novo Recorde!" else "Parabéns!",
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
                    if (beatenRecords.isNotEmpty()) {
                        Text(
                            text = "Recorde: ${beatenRecords.joinToString(" • ")}",
                            style = MaterialTheme.typography.labelLarge,
                            color = boardColors.accentGold,
                            textAlign = TextAlign.Center
                        )
                    }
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
private fun FastModeToggleSwitch(
    checked: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val boardColors = LocalSudokuBoardColors.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) {
            boardColors.fastModeActive
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        },
        label = "fastModeTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        label = "fastModeThumb"
    )

    Box(
        modifier = Modifier
            .width(48.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(trackColor)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = "Modo rápido",
                modifier = Modifier.size(15.dp),
                tint = if (checked) boardColors.fastModeActive else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun BadgedToolButton(
    icon: ImageVector,
    label: String,
    badgeText: String,
    isActive: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alwaysHighlightBadge: Boolean = false
) {
    val boardColors = LocalSudokuBoardColors.current
    val iconColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        isActive -> boardColors.fastModeActive
        else -> MaterialTheme.colorScheme.onBackground
    }
    val labelColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        isActive -> boardColors.fastModeActive
        else -> MaterialTheme.colorScheme.onBackground
    }
    val badgeBg = if (isActive || alwaysHighlightBadge) {
        boardColors.fastModeActive
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(width = 48.dp, height = 36.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(25.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1
        )
    }
}

@Composable
private fun NumberKeyButton(
    digit: Int,
    remaining: Int,
    isPencilMode: Boolean,
    isSelectedInFastMode: Boolean,
    isCompleted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardColors = LocalSudokuBoardColors.current
    val bgColor = when {
        isSelectedInFastMode -> boardColors.numberKeySelectedBg
        isCompleted -> boardColors.numberKeyCompletedBg
        else -> boardColors.numberKeyBg
    }
    val borderColor = when {
        isSelectedInFastMode -> boardColors.fastModeActive.copy(alpha = 0.65f)
        isPencilMode -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        else -> Color.Transparent
    }
    val elevation = if (isSelectedInFastMode) 5.dp else 0.dp

    Surface(
        modifier = modifier
            .height(62.dp)
            .alpha(if (isCompleted) 0.28f else 1f),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        shadowElevation = elevation
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .border(
                    width = if (isSelectedInFastMode) 1.5.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable(enabled = enabled, onClick = onClick)
                .padding(vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = digit.toString(),
                fontSize = if (isSelectedInFastMode) 26.sp else 23.sp,
                fontWeight = if (isSelectedInFastMode) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelectedInFastMode) {
                    boardColors.fastModeActive
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
            Text(
                text = if (remaining > 0) "$remaining" else "",
                fontSize = 11.sp,
                lineHeight = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
