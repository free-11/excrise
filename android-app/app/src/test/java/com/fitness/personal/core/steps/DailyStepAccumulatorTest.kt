package com.fitness.personal.core.steps

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyStepAccumulatorTest {

    @Test
    fun firstSensorReadingEstablishesTodayBaseline() {
        val result = DailyStepAccumulator().record("2026-08-07", 12_345)

        assertEquals(0L, result.todaySteps)
    }

    @Test
    fun sameDayReadingsAddOnlyTheSensorDelta() {
        var accumulator = DailyStepAccumulator()
        accumulator = accumulator.record("2026-08-07", 12_345).state
        accumulator = accumulator.record("2026-08-07", 12_500).state

        assertEquals(155L, accumulator.todaySteps)
    }

    @Test
    fun nextDayUsesTheCounterDeltaSinceTheLastReading() {
        var accumulator = DailyStepAccumulator()
        accumulator = accumulator.record("2026-08-06", 20_000).state
        accumulator = accumulator.record("2026-08-07", 20_120).state

        assertEquals(120L, accumulator.todaySteps)
    }

    @Test
    fun aLowerCounterAfterRebootStartsWithTheNewCounterValue() {
        var accumulator = DailyStepAccumulator()
        accumulator = accumulator.record("2026-08-07", 20_000).state
        accumulator = accumulator.record("2026-08-07", 80).state

        assertEquals(80L, accumulator.todaySteps)
    }
}
