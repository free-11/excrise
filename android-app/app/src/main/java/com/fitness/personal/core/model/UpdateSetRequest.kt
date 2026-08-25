package com.fitness.personal.core.model

import java.math.BigDecimal

data class UpdateSetRequest(
    val weightKg: BigDecimal? = null,
    val reps: Int? = null,
    val rpe: BigDecimal? = null,
    val durationSec: Int? = null,
    val distanceKm: BigDecimal? = null,
    val note: String? = null
)
