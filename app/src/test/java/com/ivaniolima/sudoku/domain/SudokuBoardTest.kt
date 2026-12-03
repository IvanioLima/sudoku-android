package com.ivaniolima.sudoku.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SudokuBoardTest {

    @Test
    fun detectsPeerConflictsCorrectly() {
        val cells = List(81) { idx ->
            val r = idx / 9
            val c = idx % 9
            val value = when {
                r == 0 && c == 0 -> 7
                r == 0 && c == 5 -> 7
                r == 4 && c == 4 -> 3
                else -> 0
            }
            SudokuCell(row = r, col = c, value = value)
        }

        val conflicts = SudokuBoard.conflictingIndices(cells)
        assertTrue(SudokuBoard.indexOf(0, 0) in conflicts)
        assertTrue(SudokuBoard.indexOf(0, 5) in conflicts)
        assertFalse(SudokuBoard.indexOf(4, 4) in conflicts)
    }

    @Test
    fun calculatesRemainingDigitsAndVictory() {
        val generator = SudokuGenerator(Random(10))
        val puzzle = generator.generate(Difficulty.EASY)

        assertFalse(SudokuBoard.isSolved(puzzle.cells, puzzle.solution))

        val solvedCells = puzzle.cells.mapIndexed { idx, cell ->
            cell.copy(value = puzzle.solution[idx])
        }
        assertTrue(SudokuBoard.isSolved(solvedCells, puzzle.solution))

        val remaining = SudokuBoard.remainingCountByDigit(solvedCells, puzzle.solution)
        for (digit in 1..9) {
            assertEquals(0, remaining[digit])
        }
    }

    @Test
    fun formatsElapsedTimeCorrectly() {
        assertEquals("00:00", SudokuBoard.formatElapsedTime(0))
        assertEquals("00:09", SudokuBoard.formatElapsedTime(9))
        assertEquals("03:45", SudokuBoard.formatElapsedTime(225))
        assertEquals("1:02:05", SudokuBoard.formatElapsedTime(3725))
    }
}
