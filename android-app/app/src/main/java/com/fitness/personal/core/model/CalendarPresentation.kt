package com.fitness.personal.core.model

import java.util.Locale

internal data class CalendarMonthSummary(
    val trainingDays: Int,
    val totalMinutes: Int,
    val totalCalories: Int
)

internal fun calendarDaysForMonth(
    records: List<DailyCalories>,
    year: Int,
    month: Int
): Map<Int, DailyCalories> {
    val prefix = String.format(Locale.US, "%04d-%02d-", year, month)
    return records.asSequence()
        .filter { it.date.startsWith(prefix) }
        .mapNotNull { record ->
            record.date.substringAfter(prefix).take(2).toIntOrNull()?.let { day -> day to record }
        }
        .toMap()
}

internal fun calendarRowCount(firstOffset: Int, daysInMonth: Int): Int =
    if (firstOffset + daysInMonth > 35) 6 else 5

internal fun calendarMonthSummary(
    records: List<DailyCalories>,
    year: Int,
    month: Int
): CalendarMonthSummary {
    val days = calendarDaysForMonth(records, year, month).values
    return CalendarMonthSummary(
        trainingDays = days.size,
        totalMinutes = days.sumOf { it.durationMin ?: 0 },
        totalCalories = days.sumOf { it.calories ?: 0 }
    )
}
