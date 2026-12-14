package com.ivaniolima.sudoku.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class RecordPeriodTest {

    private fun date(year: Int, monthOneBased: Int, day: Int): Calendar {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, monthOneBased - 1, day, 12, 0, 0)
        }
    }

    @Test
    fun weeklyPeriodEndsOnSaturdayAndResetsOnSunday() {
        // Sunday 2026-12-13 through Saturday 2026-12-19 all belong to the week ending Saturday 2026-12-19
        assertEquals("2026-12-19", RecordPeriod.currentWeekKey(date(2026, 12, 13)))
        assertEquals("2026-12-19", RecordPeriod.currentWeekKey(date(2026, 12, 14)))
        assertEquals("2026-12-19", RecordPeriod.currentWeekKey(date(2026, 12, 19)))

        // Sunday 2026-12-20 starts a brand new week ending Saturday 2026-12-26
        assertEquals("2026-12-26", RecordPeriod.currentWeekKey(date(2026, 12, 20)))
    }

    @Test
    fun weeklyPeriodHandlesYearBoundaryCleanly() {
        // Sunday 2025-12-28 through Saturday 2026-01-03
        assertEquals("2026-01-03", RecordPeriod.currentWeekKey(date(2025, 12, 28)))
        assertEquals("2026-01-03", RecordPeriod.currentWeekKey(date(2025, 12, 31)))
        assertEquals("2026-01-03", RecordPeriod.currentWeekKey(date(2026, 1, 1)))
        assertEquals("2026-01-03", RecordPeriod.currentWeekKey(date(2026, 1, 3)))
        // Next Sunday 2026-01-04
        assertEquals("2026-01-10", RecordPeriod.currentWeekKey(date(2026, 1, 4)))
    }

    @Test
    fun monthlyPeriodEndsOnLastDayOfMonthAndResetsOnFirst() {
        assertEquals("2026-12", RecordPeriod.currentMonthKey(date(2026, 12, 1)))
        assertEquals("2026-12", RecordPeriod.currentMonthKey(date(2026, 12, 31)))
        assertEquals("2027-01", RecordPeriod.currentMonthKey(date(2027, 1, 1)))
    }

    @Test
    fun recordsTrackOverallWeeklyAndMonthlyIndependently() {
        val week1 = "2026-12-19"
        val week2 = "2026-12-26"
        val month1 = "2026-12"
        val month2 = "2027-01"

        // First win ever: beats Geral, Semanal, and Mensal
        val win1 = DifficultyStats().recordWin(elapsedSeconds = 180L, currentWeekKey = week1, currentMonthKey = month1)
        assertTrue(win1.isNewOverallRecord)
        assertTrue(win1.isNewWeeklyRecord)
        assertTrue(win1.isNewMonthlyRecord)
        assertEquals(180L, win1.stats.bestTimeSeconds)
        assertEquals(180L, win1.stats.activeWeeklyBest(week1))
        assertEquals(180L, win1.stats.activeMonthlyBest(month1))

        // Next week (same month): weekly resets, monthly & overall remain 180s
        assertNull(win1.stats.activeWeeklyBest(week2))
        assertEquals(180L, win1.stats.activeMonthlyBest(month1))

        // Slower win (210s) in week 2: sets new weekly record, does NOT beat overall or monthly
        val win2 = win1.stats.recordWin(elapsedSeconds = 210L, currentWeekKey = week2, currentMonthKey = month1)
        assertFalse(win2.isNewOverallRecord)
        assertTrue(win2.isNewWeeklyRecord)
        assertFalse(win2.isNewMonthlyRecord)
        assertEquals(180L, win2.stats.bestTimeSeconds)
        assertEquals(210L, win2.stats.activeWeeklyBest(week2))
        assertEquals(180L, win2.stats.activeMonthlyBest(month1))

        // Next month: both weekly and monthly reset, overall stays 180s
        val win3 = win2.stats.recordWin(elapsedSeconds = 200L, currentWeekKey = "2027-01-02", currentMonthKey = month2)
        assertFalse(win3.isNewOverallRecord)
        assertTrue(win3.isNewWeeklyRecord)
        assertTrue(win3.isNewMonthlyRecord)
        assertEquals(180L, win3.stats.bestTimeSeconds)
        assertEquals(200L, win3.stats.activeWeeklyBest("2027-01-02"))
        assertEquals(200L, win3.stats.activeMonthlyBest(month2))
    }
}
