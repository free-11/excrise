package com.fitness.personal.core.model

import java.math.BigDecimal

/** Shared display rules for recorded sets and session summary metrics. */
fun SessionSetView.displayValue(): String {
    val type = trackingType ?: "strength"
    return when (type) {
        "reps" -> repsValue(reps)
        "duration" -> durationValue(durationSec)
        "cardio" -> joinValues(durationSec?.let(::durationValue), distanceValue(distanceKm))
        "stretch" -> durationValue(durationSec)
        else -> {
            val weight = weightKg?.let { "${numberValue(it)} kg" }
            val count = reps?.toString()
            when {
                weight != null && count != null -> "$weight \u00d7 $count"
                weight != null -> weight
                count != null -> count
                else -> joinValues(durationSec?.let(::durationValue), distanceValue(distanceKm))
            }
        }
    }
}

fun SessionDetail.displayMetric(): String {
    val volume = totalVolume?.takeIf { it.signum() != 0 }
    if (volume != null) return "${numberValue(volume)} kg"

    val recordedSets = sets.orEmpty()
    val duration = recordedSets.sumOf { it.durationSec ?: 0 }
    val distance = recordedSets.fold(BigDecimal.ZERO) { total, set ->
        total.add(set.distanceKm ?: BigDecimal.ZERO)
    }
    val reps = recordedSets.sumOf { it.reps ?: 0 }

    return when {
        duration > 0 && distance.signum() != 0 -> joinValues(durationValue(duration), distanceValue(distance))
        duration > 0 -> durationValue(duration)
        distance.signum() != 0 -> distanceValue(distance) ?: "0 km"
        reps > 0 -> repsValue(reps)
        else -> "0 kg"
    }
}

private fun joinValues(vararg values: String?): String = values.filterNot { it.isNullOrBlank() }.joinToString(" \u00b7 ")

private fun repsValue(reps: Int?): String = "${reps ?: 0} \u6b21"

private fun durationValue(seconds: Int?): String {
    val totalSeconds = (seconds ?: 0).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val remainingSeconds = totalSeconds % 60
    return when {
        minutes > 0 && remainingSeconds > 0 -> "$minutes \u5206 $remainingSeconds \u79d2"
        minutes > 0 -> "$minutes \u5206\u949f"
        else -> "$totalSeconds \u79d2"
    }
}

private fun distanceValue(distance: BigDecimal?): String? = distance?.let { "${numberValue(it)} km" }

private fun numberValue(value: BigDecimal): String = value.stripTrailingZeros().toPlainString()
