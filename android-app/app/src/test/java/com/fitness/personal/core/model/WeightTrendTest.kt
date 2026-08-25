package com.fitness.personal.core.model

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightTrendTest {

    @Test
    fun pointsAreChronologicalWhenApiReturnsNewestFirst() {
        val records = listOf(
            Weight(3L, BigDecimal("71.8"), "2026-08-07"),
            Weight(2L, BigDecimal("72.4"), "2026-08-05"),
            Weight(1L, BigDecimal("73.0"), "2026-08-01")
        )

        assertEquals(
            listOf("2026-08-01", "2026-08-05", "2026-08-07"),
            records.trendPoints().map { it.date }
        )
    }

    @Test
    fun trendKeepsOnlyTheMostRecentRecords() {
        val records = listOf(
            Weight(4L, BigDecimal("71.0"), "2026-08-04"),
            Weight(3L, BigDecimal("71.5"), "2026-08-03"),
            Weight(2L, BigDecimal("72.0"), "2026-08-02"),
            Weight(1L, BigDecimal("72.5"), "2026-08-01")
        )

        assertEquals(
            listOf("2026-08-02", "2026-08-03", "2026-08-04"),
            records.trendPoints(maxPoints = 3).map { it.date }
        )
    }

    @Test
    fun blankDatesAndNonPositiveLimitsProduceNoPlotPoints() {
        val records = listOf(Weight(1L, BigDecimal("72.5"), ""))

        assertEquals(emptyList<WeightTrendPoint>(), records.trendPoints())
        assertEquals(emptyList<WeightTrendPoint>(), records.trendPoints(maxPoints = 0))
    }
}
