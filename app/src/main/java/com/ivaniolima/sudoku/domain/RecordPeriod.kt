package com.ivaniolima.sudoku.domain

import java.util.Calendar
import java.util.Locale

/**
 * Computes period keys for time-bounded best-time records:
 * - Weekly: Sunday through Saturday (ending on Saturday), keyed by the ending Saturday's date (YYYY-MM-DD).
 * - Monthly: 1st through the last day of the calendar month, keyed by year-month (YYYY-MM).
 */
object RecordPeriod {

    fun currentWeekKey(now: Calendar = Calendar.getInstance()): String {
        val endOfWeek = now.clone() as Calendar
        val dayOfWeek = endOfWeek.get(Calendar.DAY_OF_WEEK)
        val daysUntilSaturday = Calendar.SATURDAY - dayOfWeek
        endOfWeek.add(Calendar.DAY_OF_MONTH, daysUntilSaturday)
        val year = endOfWeek.get(Calendar.YEAR)
        val month = endOfWeek.get(Calendar.MONTH) + 1
        val day = endOfWeek.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun currentMonthKey(now: Calendar = Calendar.getInstance()): String {
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1
        return String.format(Locale.US, "%04d-%02d", year, month)
    }
}
