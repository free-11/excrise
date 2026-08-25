package com.fitness.personal.core.steps

data class DailyStepAccumulator(
    val date: String? = null,
    val lastSensorSteps: Long? = null,
    val todaySteps: Long = 0
) {
    fun record(newDate: String, sensorSteps: Long): DailyStepReading {
        val current = sensorSteps.coerceAtLeast(0)
        val previous = lastSensorSteps
        val delta = when {
            previous == null -> 0
            current >= previous -> current - previous
            else -> current
        }
        val total = if (date == newDate) todaySteps + delta else delta
        val next = DailyStepAccumulator(newDate, current, total.coerceAtLeast(0))
        return DailyStepReading(next.todaySteps, next)
    }
}

data class DailyStepReading(
    val todaySteps: Long,
    val state: DailyStepAccumulator
)
