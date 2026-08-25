package com.fitness.personal.core.model

import java.math.BigDecimal

data class WeightTrendPoint(
    val date: String,
    val weightKg: BigDecimal
)

/** Converts the API's newest-first records into the chronological plot series. */
fun List<Weight>.trendPoints(maxPoints: Int = 30): List<WeightTrendPoint> {
    if (maxPoints <= 0) return emptyList()

    return asSequence()
        .mapNotNull { record ->
            record.recordDate
                ?.takeIf { it.isNotBlank() }
                ?.let { date -> WeightTrendPoint(date, record.weightKg) }
        }
        .sortedBy { it.date }
        .toList()
        .takeLast(maxPoints)
}
