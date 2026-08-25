package com.fitness.personal.core.model

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionSetPresentationTest {

    @Test
    fun strengthSetShowsWeightAndReps() {
        assertEquals(
            "52.5 kg \u00d7 8",
            SessionSetView(trackingType = "strength", weightKg = BigDecimal("52.5"), reps = 8).displayValue()
        )
    }

    @Test
    fun bodyweightSetShowsRepsOnly() {
        assertEquals("12 \u6b21", SessionSetView(trackingType = "reps", reps = 12).displayValue())
    }

    @Test
    fun timedSetShowsHumanReadableDurationOnly() {
        assertEquals("20 \u5206\u949f", SessionSetView(trackingType = "duration", durationSec = 1200).displayValue())
    }

    @Test
    fun cardioSetShowsDurationAndDistance() {
        assertEquals(
            "30 \u5206\u949f \u00b7 5 km",
            SessionSetView(trackingType = "cardio", durationSec = 1800, distanceKm = BigDecimal("5")).displayValue()
        )
    }

    @Test
    fun stretchSetShowsDurationOnlyEvenForLegacyDataWithReps() {
        assertEquals(
            "1 \u5206 30 \u79d2",
            SessionSetView(trackingType = "stretch", durationSec = 90, reps = 12).displayValue()
        )
    }

    @Test
    fun durationOnlyStretchDoesNotInventZeroReps() {
        assertEquals(
            "1 \u5206\u949f",
            SessionSetView(trackingType = "stretch", durationSec = 60).displayValue()
        )
    }

    @Test
    fun timedSessionUsesRecordedTimeInsteadOfZeroWeight() {
        val session = SessionDetail(
            id = 1,
            totalVolume = BigDecimal.ZERO,
            sets = listOf(SessionSetView(trackingType = "duration", durationSec = 1200))
        )

        assertEquals("20 \u5206\u949f", session.displayMetric())
    }
}
