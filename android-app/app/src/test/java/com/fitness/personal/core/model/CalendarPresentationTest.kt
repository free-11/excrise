package com.fitness.personal.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarPresentationTest {

    @Test
    fun ignores_stale_records_from_a_different_month() {
        val records = listOf(
            DailyCalories("2026-08-07", calories = 420),
            DailyCalories("2026-07-07", calories = 360)
        )

        val result = calendarDaysForMonth(records, 2026, 8)

        assertEquals(listOf(7), result.keys.toList())
        assertEquals(420, result.getValue(7).calories)
    }

    @Test
    fun uses_five_rows_when_month_fits_without_sixth_week() {
        assertEquals(5, calendarRowCount(firstOffset = 0, daysInMonth = 28))
        assertEquals(6, calendarRowCount(firstOffset = 6, daysInMonth = 31))
    }

    @Test
    fun month_summary_counts_training_days_and_totals_minutes_and_calories() {
        val records = listOf(
            DailyCalories("2026-08-01", calories = 596, durationMin = 84),
            DailyCalories("2026-08-03", calories = 469, durationMin = 68),
            DailyCalories("2026-07-31", calories = 900, durationMin = 120)
        )

        val summary = calendarMonthSummary(records, 2026, 8)

        assertEquals(CalendarMonthSummary(trainingDays = 2, totalMinutes = 152, totalCalories = 1065), summary)
    }
}
