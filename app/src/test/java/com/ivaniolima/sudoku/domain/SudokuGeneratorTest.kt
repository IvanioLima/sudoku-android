package com.ivaniolima.sudoku.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SudokuGeneratorTest {

    @Test
    fun generateCompleteGridProducesValidSudoku() {
        val generator = SudokuGenerator(Random(42))
        val grid = generator.generateCompleteGrid()

        assertEquals(81, grid.size)
        for (row in 0 until 9) {
            val rowDigits = (0 until 9).map { col -> grid[row * 9 + col] }.toSet()
            assertEquals("Row $row must contain 1..9", (1..9).toSet(), rowDigits)
        }
        for (col in 0 until 9) {
            val colDigits = (0 until 9).map { row -> grid[row * 9 + col] }.toSet()
            assertEquals("Col $col must contain 1..9", (1..9).toSet(), colDigits)
        }
        for (box in 0 until 9) {
            val br = (box / 3) * 3
            val bc = (box % 3) * 3
            val boxDigits = mutableSetOf<Int>()
            for (r in br until br + 3) {
                for (c in bc until bc + 3) {
                    boxDigits.add(grid[r * 9 + c])
                }
            }
            assertEquals("Box $box must contain 1..9", (1..9).toSet(), boxDigits)
        }
    }

    @Test
    fun generatedPuzzlesHaveUniqueSolutionAcrossAllDifficulties() {
        val generator = SudokuGenerator(Random(1234))

        for (difficulty in Difficulty.entries) {
            val puzzle = generator.generate(difficulty)
            val clues = puzzle.cells.count { it.value != 0 }

            assertEquals(81, puzzle.cells.size)
            assertEquals(81, puzzle.solution.size)
            assertTrue("Expected at least ${difficulty.cluesTarget} clues for $difficulty, got $clues", clues >= difficulty.cluesTarget)

            // Every clue matches solution and is marked fixed
            puzzle.cells.forEachIndexed { idx, cell ->
                if (cell.value != 0) {
                    assertTrue(cell.isFixed)
                    assertEquals(puzzle.solution[idx], cell.value)
                } else {
                    assertFalse(cell.isFixed)
                }
            }

            // Verify puzzle has strictly 1 unique solution
            val gridCopy = IntArray(81) { puzzle.cells[it].value }
            assertEquals(
                "Puzzle for $difficulty must have a unique solution",
                1,
                generator.countSolutions(gridCopy, limit = 2)
            )
        }
    }

    @Test
    fun removeNotesForDigitClearsRelatedRowColAndBoxOnly() {
        val generator = SudokuGenerator(Random(7))
        val cells = List(81) { idx ->
            SudokuCell(row = idx / 9, col = idx % 9, notes = setOf(1, 5, 9))
        }

        val updated = generator.removeNotesForDigit(cells, row = 0, col = 0, digit = 5)

        // Same row (0, 8) should lose 5
        assertFalse(5 in updated[SudokuBoard.indexOf(0, 8)].notes)
        // Same col (8, 0) should lose 5
        assertFalse(5 in updated[SudokuBoard.indexOf(8, 0)].notes)
        // Same 3x3 box (2, 2) should lose 5
        assertFalse(5 in updated[SudokuBoard.indexOf(2, 2)].notes)
        // Unrelated cell (4, 4) should keep 5
        assertTrue(5 in updated[SudokuBoard.indexOf(4, 4)].notes)
        // Other notes in related cells remain intact
        assertTrue(1 in updated[SudokuBoard.indexOf(0, 8)].notes)
        assertTrue(9 in updated[SudokuBoard.indexOf(2, 2)].notes)
    }

    @Test
    fun findSmartHintTargetsSelectedOrMostConstrainedCell() {
        val generator = SudokuGenerator(Random(99))
        val puzzle = generator.generate(Difficulty.EASY)
        val emptyCell = puzzle.cells.first { it.isEmpty }

        val targetedHint = generator.findSmartHint(
            cells = puzzle.cells,
            solution = puzzle.solution,
            selectedRow = emptyCell.row,
            selectedCol = emptyCell.col
        )
        assertNotNull(targetedHint)
        assertEquals(emptyCell.row, targetedHint!!.row)
        assertEquals(emptyCell.col, targetedHint.col)
        assertEquals(puzzle.solution[emptyCell.index], targetedHint.value)
        assertTrue(targetedHint.explanation.isNotBlank())

        val autoHint = generator.findSmartHint(
            cells = puzzle.cells,
            solution = puzzle.solution,
            selectedRow = null,
            selectedCol = null
        )
        assertNotNull(autoHint)
        assertEquals(puzzle.solution[SudokuBoard.indexOf(autoHint!!.row, autoHint.col)], autoHint.value)
    }
}
