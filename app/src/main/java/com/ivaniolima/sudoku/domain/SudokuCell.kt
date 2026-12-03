package com.ivaniolima.sudoku.domain

data class SudokuCell(
    val row: Int,
    val col: Int,
    val value: Int = 0,
    val isFixed: Boolean = false,
    val notes: Set<Int> = emptySet(),
    val isError: Boolean = false,
    val isHinted: Boolean = false
) {
    val boxIndex: Int
        get() = (row / 3) * 3 + (col / 3)

    val index: Int
        get() = row * 9 + col

    val isEmpty: Boolean
        get() = value == 0
}
