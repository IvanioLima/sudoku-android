package com.ivaniolima.sudoku.domain

import kotlin.random.Random

class SudokuGenerator(
    private val random: Random = Random.Default
) {
    /**
     * Generates a brand-new Sudoku puzzle with a guaranteed unique solution.
     */
    fun generate(difficulty: Difficulty): GeneratedPuzzle {
        val solutionGrid = IntArray(81)
        fillBoard(solutionGrid, 0)

        val puzzleGrid = solutionGrid.copyOf()
        val targetClues = difficulty.cluesTarget
        var currentClues = 81

        val candidatePositions = (0 until 81).toMutableList().apply { shuffle(random) }

        for (pos in candidatePositions) {
            if (currentClues <= targetClues) break
            val backup = puzzleGrid[pos]
            if (backup == 0) continue

            puzzleGrid[pos] = 0
            val copy = puzzleGrid.copyOf()
            if (countSolutions(copy, limit = 2) == 1) {
                currentClues--
            } else {
                puzzleGrid[pos] = backup
            }
        }

        val cells = List(81) { index ->
            val row = index / 9
            val col = index % 9
            val value = puzzleGrid[index]
            SudokuCell(
                row = row,
                col = col,
                value = value,
                isFixed = value != 0
            )
        }

        return GeneratedPuzzle(
            difficulty = difficulty,
            cells = cells,
            solution = solutionGrid.toList()
        )
    }

    /**
     * Generates a complete valid 9x9 Sudoku solution grid.
     */
    fun generateCompleteGrid(): IntArray {
        val grid = IntArray(81)
        fillBoard(grid, 0)
        return grid
    }

    /**
     * Counts solutions up to [limit] using Minimum Remaining Values (MRV) heuristic for speed.
     */
    fun countSolutions(grid: IntArray, limit: Int = 2): Int {
        var bestPos = -1
        var bestMask = 0
        var bestCount = 10

        for (pos in 0 until 81) {
            if (grid[pos] != 0) continue
            val mask = validCandidateMask(grid, pos / 9, pos % 9)
            val count = Integer.bitCount(mask)
            if (count == 0) return 0
            if (count < bestCount) {
                bestCount = count
                bestPos = pos
                bestMask = mask
                if (count == 1) break
            }
        }

        if (bestPos == -1) return 1

        var solutions = 0
        for (digit in 1..9) {
            if ((bestMask and (1 shl digit)) != 0) {
                grid[bestPos] = digit
                solutions += countSolutions(grid, limit - solutions)
                grid[bestPos] = 0
                if (solutions >= limit) return solutions
            }
        }
        return solutions
    }

    fun computeCandidates(cells: List<SudokuCell>, row: Int, col: Int): Set<Int> {
        val idx = SudokuBoard.indexOf(row, col)
        if (cells[idx].value != 0) return emptySet()
        val grid = IntArray(81) { cells[it].value }
        val mask = validCandidateMask(grid, row, col)
        return (1..9).filter { (mask and (1 shl it)) != 0 }.toSet()
    }

    /**
     * Removes [digit] from pencil notes of all cells sharing the same row, column, or 3x3 box.
     */
    fun removeNotesForDigit(
        cells: List<SudokuCell>,
        row: Int,
        col: Int,
        digit: Int
    ): List<SudokuCell> {
        if (digit !in 1..9) return cells
        return cells.map { cell ->
            if (digit in cell.notes && SudokuBoard.isRelated(row, col, cell.row, cell.col)) {
                cell.copy(notes = cell.notes - digit)
            } else {
                cell
            }
        }
    }

    /**
     * Fills every empty cell's pencil notes with currently valid candidates.
     */
    fun fillAllAutoNotes(cells: List<SudokuCell>): List<SudokuCell> {
        val grid = IntArray(81) { cells[it].value }
        return cells.map { cell ->
            if (cell.value != 0) {
                cell
            } else {
                val mask = validCandidateMask(grid, cell.row, cell.col)
                val candidates = (1..9).filter { (mask and (1 shl it)) != 0 }.toSet()
                cell.copy(notes = candidates)
            }
        }
    }

    /**
     * Produces a smart hint: prioritizes the currently selected empty/incorrect cell,
     * otherwise chooses the most constrained empty cell (Naked Single / MRV).
     */
    fun findSmartHint(
        cells: List<SudokuCell>,
        solution: List<Int>,
        selectedRow: Int?,
        selectedCol: Int?
    ): HintResult? {
        if (cells.size != 81 || solution.size != 81) return null

        val targetCell = if (selectedRow != null && selectedCol != null) {
            val selected = cells[SudokuBoard.indexOf(selectedRow, selectedCol)]
            if (!selected.isFixed && selected.value != solution[selected.index]) {
                selected
            } else {
                pickMostConstrainedCell(cells, solution)
            }
        } else {
            pickMostConstrainedCell(cells, solution)
        } ?: return null

        val correctValue = solution[targetCell.index]
        val cleanGrid = IntArray(81) { i ->
            val v = cells[i].value
            if (v == solution[i]) v else 0
        }
        val mask = validCandidateMask(cleanGrid, targetCell.row, targetCell.col)
        val candidateCount = Integer.bitCount(mask)
        val coordLabel = "L${targetCell.row + 1}C${targetCell.col + 1}"

        val explanation = when {
            targetCell.value != 0 && targetCell.value != correctValue ->
                "$coordLabel tinha um conflito — o valor correto é $correctValue."
            candidateCount == 1 ->
                "Único candidato possível em $coordLabel: $correctValue."
            isHiddenSingleInBox(cleanGrid, targetCell.row, targetCell.col, correctValue) ->
                "No bloco 3×3, o $correctValue só cabe em $coordLabel."
            isHiddenSingleInRow(cleanGrid, targetCell.row, targetCell.col, correctValue) ->
                "Na linha ${targetCell.row + 1}, o $correctValue só cabe em $coordLabel."
            isHiddenSingleInCol(cleanGrid, targetCell.row, targetCell.col, correctValue) ->
                "Na coluna ${targetCell.col + 1}, o $correctValue só cabe em $coordLabel."
            else ->
                "Dica aplicada em $coordLabel: o número correto é $correctValue."
        }

        return HintResult(
            row = targetCell.row,
            col = targetCell.col,
            value = correctValue,
            explanation = explanation
        )
    }

    private fun pickMostConstrainedCell(
        cells: List<SudokuCell>,
        solution: List<Int>
    ): SudokuCell? {
        val cleanGrid = IntArray(81) { i ->
            val v = cells[i].value
            if (v == solution[i]) v else 0
        }
        var bestCell: SudokuCell? = null
        var minCandidates = 10

        for (cell in cells) {
            if (cell.isFixed || cell.value == solution[cell.index]) continue
            val count = Integer.bitCount(validCandidateMask(cleanGrid, cell.row, cell.col))
            if (count < minCandidates) {
                minCandidates = count
                bestCell = cell
                if (count == 1) break
            }
        }
        return bestCell
    }

    private fun isHiddenSingleInBox(grid: IntArray, row: Int, col: Int, digit: Int): Boolean {
        val br = (row / 3) * 3
        val bc = (col / 3) * 3
        for (r in br until br + 3) {
            for (c in bc until bc + 3) {
                if (r == row && c == col) continue
                if (grid[r * 9 + c] == 0 && (validCandidateMask(grid, r, c) and (1 shl digit)) != 0) {
                    return false
                }
            }
        }
        return true
    }

    private fun isHiddenSingleInRow(grid: IntArray, row: Int, col: Int, digit: Int): Boolean {
        for (c in 0 until 9) {
            if (c == col) continue
            if (grid[row * 9 + c] == 0 && (validCandidateMask(grid, row, c) and (1 shl digit)) != 0) {
                return false
            }
        }
        return true
    }

    private fun isHiddenSingleInCol(grid: IntArray, row: Int, col: Int, digit: Int): Boolean {
        for (r in 0 until 9) {
            if (r == row) continue
            if (grid[r * 9 + col] == 0 && (validCandidateMask(grid, r, col) and (1 shl digit)) != 0) {
                return false
            }
        }
        return true
    }

    private fun fillBoard(grid: IntArray, pos: Int): Boolean {
        if (pos == 81) return true
        val row = pos / 9
        val col = pos % 9
        val mask = validCandidateMask(grid, row, col)
        if (mask == 0) return false

        val digits = (1..9).filter { (mask and (1 shl it)) != 0 }.shuffled(random)
        for (digit in digits) {
            grid[pos] = digit
            if (fillBoard(grid, pos + 1)) return true
            grid[pos] = 0
        }
        return false
    }

    private fun validCandidateMask(grid: IntArray, row: Int, col: Int): Int {
        var used = 0
        val rowStart = row * 9
        for (c in 0 until 9) {
            val v = grid[rowStart + c]
            if (v != 0) used = used or (1 shl v)
        }
        for (r in 0 until 9) {
            val v = grid[r * 9 + col]
            if (v != 0) used = used or (1 shl v)
        }
        val boxRow = (row / 3) * 3
        val boxCol = (col / 3) * 3
        for (r in boxRow until boxRow + 3) {
            val rs = r * 9
            for (c in boxCol until boxCol + 3) {
                val v = grid[rs + c]
                if (v != 0) used = used or (1 shl v)
            }
        }
        // Bits 1..9 correspond to digits 1..9
        return 0x3FE and used.inv()
    }
}
