package com.ivaniolima.sudoku.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivaniolima.sudoku.domain.SudokuBoard
import com.ivaniolima.sudoku.domain.SudokuCell
import com.ivaniolima.sudoku.ui.theme.LocalSudokuBoardColors

@Composable
fun SudokuGrid(
    cells: List<SudokuCell>,
    selectedRow: Int?,
    selectedCol: Int?,
    highlightedDigit: Int,
    isFastMode: Boolean,
    conflictingIndices: Set<Int>,
    highlightSameNumbers: Boolean,
    isPaused: Boolean,
    isGenerating: Boolean,
    onCellClick: (Int, Int) -> Unit,
    onResumeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardColors = LocalSudokuBoardColors.current
    val effectiveHighlightedDigit = if (highlightSameNumbers || isFastMode) highlightedDigit else 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        shape = RoundedCornerShape(6.dp),
        tonalElevation = 0.dp,
        shadowElevation = 2.dp,
        color = boardColors.boardBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(6.dp))
        ) {
            if (isGenerating || cells.size != 81) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Gerando tabuleiro...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // 9x9 Cells Grid
                Column(modifier = Modifier.fillMaxSize()) {
                    for (row in 0 until 9) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            for (col in 0 until 9) {
                                val index = SudokuBoard.indexOf(row, col)
                                val cell = cells[index]
                                val isSelected = !isFastMode && row == selectedRow && col == selectedCol
                                val isRelated = !isFastMode && selectedRow != null && selectedCol != null &&
                                    SudokuBoard.isRelated(row, col, selectedRow, selectedCol)
                                val isSameNumber = effectiveHighlightedDigit != 0 &&
                                    cell.value == effectiveHighlightedDigit
                                val isConflicting = index in conflictingIndices || cell.isError

                                val cellBg = when {
                                    isConflicting && cell.isError -> boardColors.cellErrorBackground
                                    isSameNumber -> boardColors.cellSameNumber
                                    isSelected -> boardColors.cellSelected
                                    isConflicting -> boardColors.cellErrorBackground.copy(alpha = 0.7f)
                                    isRelated -> boardColors.cellRelated
                                    else -> boardColors.cellDefault
                                }

                                SudokuCellItem(
                                    cell = cell,
                                    backgroundColor = cellBg,
                                    isHighlightedCell = isSameNumber,
                                    highlightedDigit = effectiveHighlightedDigit,
                                    hideContent = isPaused,
                                    onClick = { onCellClick(row, col) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                // Crisp grid borders drawn on top
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellWidth = size.width / 9f
                    val cellHeight = size.height / 9f
                    val thinStroke = 0.85.dp.toPx()
                    val thickStroke = 2.dp.toPx()
                    val outerStroke = 2.2.dp.toPx()

                    for (i in 1..8) {
                        val isThick = i % 3 == 0
                        val color = if (isThick) boardColors.gridThickLine else boardColors.gridThinLine
                        val stroke = if (isThick) thickStroke else thinStroke

                        // Vertical lines
                        val x = cellWidth * i
                        drawLine(
                            color = color,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = stroke
                        )

                        // Horizontal lines
                        val y = cellHeight * i
                        drawLine(
                            color = color,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = stroke
                        )
                    }

                    // Outer border frame
                    val half = outerStroke / 2f
                    drawLine(boardColors.gridThickLine, Offset(0f, half), Offset(size.width, half), outerStroke)
                    drawLine(boardColors.gridThickLine, Offset(0f, size.height - half), Offset(size.width, size.height - half), outerStroke)
                    drawLine(boardColors.gridThickLine, Offset(half, 0f), Offset(half, size.height), outerStroke)
                    drawLine(boardColors.gridThickLine, Offset(size.width - half, 0f), Offset(size.width - half, size.height), outerStroke)
                }

                // Pause veil so player cannot inspect the board while timer is stopped
                if (isPaused) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onResumeClick
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Jogo Pausado",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "O cronômetro está parado",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onResumeClick,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Continuar",
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SudokuCellItem(
    cell: SudokuCell,
    backgroundColor: Color,
    isHighlightedCell: Boolean,
    highlightedDigit: Int,
    hideContent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardColors = LocalSudokuBoardColors.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (hideContent) return@Box

        if (cell.value != 0) {
            val textColor = when {
                cell.isError -> boardColors.textError
                cell.isFixed -> boardColors.textFixed
                cell.isHinted -> boardColors.textHint
                isHighlightedCell -> boardColors.textFixed
                else -> boardColors.textUser
            }
            Text(
                text = cell.value.toString(),
                fontSize = 23.sp,
                fontWeight = if (cell.isFixed) FontWeight.Medium else FontWeight.SemiBold,
                color = textColor,
                textAlign = TextAlign.Center
            )
        } else if (cell.notes.isNotEmpty()) {
            // Classic 3x3 pencil notes micro-grid (1..9 in fixed slots)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.5.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (noteRow in 0 until 3) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (noteCol in 0 until 3) {
                            val digit = noteRow * 3 + noteCol + 1
                            val hasNote = digit in cell.notes
                            val isHighlightedNote = hasNote && digit == highlightedDigit
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .then(
                                        if (isHighlightedNote) {
                                            Modifier
                                                .padding(0.5.dp)
                                                .clip(RoundedCornerShape(2.5.dp))
                                                .background(boardColors.noteHighlightBg)
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (hasNote) {
                                    Text(
                                        text = digit.toString(),
                                        fontSize = 9.5.sp,
                                        lineHeight = 9.5.sp,
                                        fontWeight = if (isHighlightedNote) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isHighlightedNote) {
                                            boardColors.noteHighlightText
                                        } else {
                                            boardColors.textNote
                                        },
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
