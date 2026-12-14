package com.ivaniolima.sudoku.domain

object SudokuBoard {
    const val SIZE = 9
    const val CELL_COUNT = 81

    fun indexOf(row: Int, col: Int): Int = row * SIZE + col

    fun isRelated(r1: Int, c1: Int, r2: Int, c2: Int): Boolean {
        if (r1 == r2 && c1 == c2) return false
        val sameRow = r1 == r2
        val sameCol = c1 == c2
        val sameBox = (r1 / 3 == r2 / 3) && (c1 / 3 == c2 / 3)
        return sameRow || sameCol || sameBox
    }

    /**
     * Recalculates error flags for every cell. A non-fixed cell is marked as an error if:
     * - its value does not match the puzzle's unique solution, OR
     * - its value conflicts with another cell in the same row, column, or 3x3 box.
     */
    fun recalculateErrors(
        cells: List<SudokuCell>,
        solution: List<Int>,
        highlightConflicts: Boolean
    ): List<SudokuCell> {
        if (!highlightConflicts) {
            return cells.map { cell ->
                if (cell.isError) cell.copy(isError = false) else cell
            }
        }
        return cells.map { cell ->
            if (cell.value == 0 || cell.isFixed) {
                if (cell.isError) cell.copy(isError = false) else cell
            } else {
                val wrongAgainstSolution = solution.size == CELL_COUNT && cell.value != solution[cell.index]
                val hasPeerConflict = cells.any { other ->
                    other.index != cell.index &&
                        other.value == cell.value &&
                        isRelated(cell.row, cell.col, other.row, other.col)
                }
                cell.copy(isError = wrongAgainstSolution || hasPeerConflict)
            }
        }
    }

    /**
     * Returns a set of cell indices that share the same non-zero value with a peer
     * in the same row, column, or 3x3 box (including fixed cells that clash with a mistake).
     */
    fun conflictingIndices(cells: List<SudokuCell>): Set<Int> {
        val result = mutableSetOf<Int>()
        for (i in cells.indices) {
            val a = cells[i]
            if (a.value == 0) continue
            for (j in i + 1 until cells.size) {
                val b = cells[j]
                if (b.value == a.value && isRelated(a.row, a.col, b.row, b.col)) {
                    result.add(a.index)
                    result.add(b.index)
                }
            }
        }
        return result
    }

    /**
     * Counts how many remaining instances of each digit (1..9) are still needed on the board,
     * counting only cells whose value matches the solution (or valid non-error entries).
     */
    fun remainingCountByDigit(cells: List<SudokuCell>, solution: List<Int>): Map<Int, Int> {
        val counts = IntArray(10)
        for (cell in cells) {
            val v = cell.value
            if (v in 1..9) {
                val isCorrect = solution.size != CELL_COUNT || solution[cell.index] == v
                if (isCorrect) {
                    counts[v]++
                }
            }
        }
        return (1..9).associateWith { digit -> (9 - counts[digit]).coerceAtLeast(0) }
    }

    /**
     * Returns [currentDigit] if it still has remaining placements; otherwise advances to the
     * immediately following incomplete digit in cyclic order (e.g. 5 -> 6, ..., 9 -> 1).
     */
    fun nextIncompleteDigit(currentDigit: Int, remainingByDigit: Map<Int, Int>): Int {
        if (currentDigit !in 1..9) {
            return (1..9).firstOrNull { (remainingByDigit[it] ?: 0) > 0 } ?: 1
        }
        if ((remainingByDigit[currentDigit] ?: 0) > 0) return currentDigit
        for (offset in 1..8) {
            val candidate = ((currentDigit - 1 + offset) % 9) + 1
            if ((remainingByDigit[candidate] ?: 0) > 0) return candidate
        }
        return currentDigit
    }

    fun isSolved(cells: List<SudokuCell>, solution: List<Int>): Boolean {
        if (cells.size != CELL_COUNT || solution.size != CELL_COUNT) return false
        return cells.indices.all { idx -> cells[idx].value == solution[idx] }
    }

    fun filledProgress(cells: List<SudokuCell>): Float {
        if (cells.size != CELL_COUNT) return 0f
        val filled = cells.count { it.value != 0 }
        return filled.toFloat() / CELL_COUNT.toFloat()
    }

    fun formatElapsedTime(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }
}
