package com.fitness.personal.feature.workout

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutDurationTest {

    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals("12:05", formatWorkoutDuration(725))
    }

    @Test
    fun formatsHoursWhenWorkoutIsLong() {
        assertEquals("01:02:03", formatWorkoutDuration(3723))
    }

    @Test
    fun calculatesElapsedTimeFromSessionStart() {
        val start = LocalDateTime.of(2026, 8, 10, 10, 0)
        val now = start.plusMinutes(12).plusSeconds(5)
        val nowMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        assertEquals(725, elapsedWorkoutSeconds(start.toString(), nowMillis))
    }

    @Test
    fun parsesServerDateTimeFormatWithSpace() {
        val start = LocalDateTime.of(2026, 8, 10, 10, 0)
        val now = start.plusMinutes(2)
        val nowMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        assertEquals(120, elapsedWorkoutSeconds("2026-08-10 10:00:00", nowMillis))
    }
}
