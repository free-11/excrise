package com.fitness.personal.core.steps

import java.math.BigDecimal
import kotlin.math.roundToInt

enum class StepSource {
    HEALTH_CONNECT,
    VIVO_HEALTH,
    SENSOR
}

data class StepReading(
    val steps: Int,
    val source: StepSource
)

internal fun bestStepReading(vararg readings: StepReading?): StepReading? {
    val valid = readings
        .filterNotNull()
        .filter { it.steps >= 0 }
    val systemTotals = valid.filter { it.source != StepSource.SENSOR }
    return (systemTotals.ifEmpty { valid })
        .maxWithOrNull(compareBy<StepReading> { it.steps }.thenBy { it.source.priority })
}

private val StepSource.priority: Int
    get() = when (this) {
        StepSource.SENSOR -> 0
        StepSource.VIVO_HEALTH -> 1
        StepSource.HEALTH_CONNECT -> 2
    }

internal fun estimatedWalkingCalories(steps: Int, weightKg: BigDecimal?): Int {
    val weight = weightKg?.toDouble()?.takeIf { it > 0.0 } ?: 70.0
    return (steps.coerceAtLeast(0) * weight * CALORIES_PER_STEP_PER_KG)
        .roundToInt()
        .coerceAtLeast(0)
}

internal fun totalTodayCalories(
    trainingCalories: Int?,
    steps: Int,
    weightKg: BigDecimal?
): Int = (trainingCalories ?: 0).coerceAtLeast(0) + estimatedWalkingCalories(steps, weightKg)

private const val CALORIES_PER_STEP_PER_KG = 0.0005
