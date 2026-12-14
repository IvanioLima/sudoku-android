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

    @Test
    fun advancesToNextIncompleteDigitAndWrapsFromNineToOne() {
        // Completing 5 should move to 6 (not back to 1)
        val afterFive = mapOf(1 to 2, 2 to 1, 3 to 4, 4 to 1, 5 to 0, 6 to 3, 7 to 2, 8 to 1, 9 to 1)
        assertEquals(6, SudokuBoard.nextIncompleteDigit(5, afterFive))

        // Completing 5 when 6 is already complete should skip to 7
        val skipSix = mapOf(1 to 2, 2 to 1, 3 to 4, 4 to 1, 5 to 0, 6 to 0, 7 to 2, 8 to 1, 9 to 1)
        assertEquals(7, SudokuBoard.nextIncompleteDigit(5, skipSix))

        // Completing 9 should wrap around to 1 (or first incomplete after 9)
        val afterNine = mapOf(1 to 3, 2 to 2, 3 to 1, 4 to 0, 5 to 0, 6 to 0, 7 to 0, 8 to 0, 9 to 0)
        assertEquals(1, SudokuBoard.nextIncompleteDigit(9, afterNine))

        // Completing 8 when 9 is already complete should wrap around to 2 if 1 is also complete
        val wrapSkipOne = mapOf(1 to 0, 2 to 2, 3 to 1, 4 to 0, 5 to 0, 6 to 0, 7 to 0, 8 to 0, 9 to 0)
        assertEquals(2, SudokuBoard.nextIncompleteDigit(8, wrapSkipOne))

        // Still incomplete current digit stays selected
        val stillOpen = mapOf(1 to 2, 2 to 1, 3 to 4, 4 to 1, 5 to 1, 6 to 3, 7 to 2, 8 to 1, 9 to 1)
        assertEquals(5, SudokuBoard.nextIncompleteDigit(5, stillOpen))
    }
}
