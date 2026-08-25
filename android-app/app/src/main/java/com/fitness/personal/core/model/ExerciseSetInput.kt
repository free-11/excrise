package com.fitness.personal.core.model

import java.math.BigDecimal

data class ExerciseSetInput(
    val weight: String = "",
    val reps: String = "",
    val durationMinutes: String = "",
    val distanceKm: String = ""
)

sealed interface AddSetValidation {
    data class Valid(val request: AddSetRequest) : AddSetValidation
    data class Invalid(val message: String) : AddSetValidation
}

fun ExerciseSetInput.toAddSetRequest(exercise: Exercise): AddSetValidation {
    val weightValue = weight.toBigDecimalOrNull()
    val repsValue = reps.toIntOrNull()
    val durationValue = durationMinutes.toBigDecimalOrNull()
        ?.multiply(BigDecimal.valueOf(60))
        ?.takeIf {
            it.stripTrailingZeros().scale() <= 0 &&
                it >= BigDecimal.ZERO &&
                it <= BigDecimal.valueOf(86_400)
        }
        ?.toInt()
    val distanceValue = distanceKm.toBigDecimalOrNull()

    return when (exercise.trackingType ?: "strength") {
        "cardio" -> {
            if ((durationMinutes.isNotBlank() && (durationValue == null || durationValue <= 0)) ||
                (distanceKm.isNotBlank() &&
                    (distanceValue == null || distanceValue < BigDecimal.ZERO || !distanceValue.hasServerDecimalFormat())) ||
                (durationValue == null || distanceValue == null)
            ) {
                AddSetValidation.Invalid("请输入有效的时长或距离")
            } else {
                AddSetValidation.Valid(
                    AddSetRequest(exerciseId = exercise.id, durationSec = durationValue, distanceKm = distanceValue)
                )
            }
        }
        "duration", "stretch" -> {
            if (durationValue == null || durationValue <= 0) {
                AddSetValidation.Invalid("请输入有效的时长")
            } else {
                AddSetValidation.Valid(AddSetRequest(exerciseId = exercise.id, durationSec = durationValue))
            }
        }
        "reps" -> {
            if (repsValue == null || repsValue <= 0) {
                AddSetValidation.Invalid("请输入有效的次数")
            } else if (repsValue > 1_000) {
                AddSetValidation.Invalid("次数不能超过 1000")
            } else {
                AddSetValidation.Valid(AddSetRequest(exerciseId = exercise.id, reps = repsValue))
            }
        }
        else -> {
            if ((weight.isNotBlank() &&
                    (weightValue == null || weightValue < BigDecimal.ZERO || !weightValue.hasServerDecimalFormat())) ||
                (reps.isNotBlank() && (repsValue == null || repsValue <= 0 || repsValue > 1_000)) ||
                (weightValue == null || repsValue == null)
            ) {
                AddSetValidation.Invalid("请输入有效的重量或次数")
            } else {
                AddSetValidation.Valid(
                    AddSetRequest(exerciseId = exercise.id, weightKg = weightValue, reps = repsValue)
                )
            }
        }
    }
}

private fun BigDecimal.hasServerDecimalFormat(): Boolean {
    val normalized = stripTrailingZeros()
    val fractionDigits = maxOf(normalized.scale(), 0)
    val integerDigits = maxOf(normalized.precision() - normalized.scale(), 0)
    return integerDigits <= 4 && fractionDigits <= 2
}
