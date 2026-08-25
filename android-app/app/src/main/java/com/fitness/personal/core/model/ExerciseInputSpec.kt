package com.fitness.personal.core.model

enum class ExerciseInputField {
    WEIGHT_KG,
    REPS,
    DURATION_MINUTES,
    DISTANCE_KM
}

data class ExerciseInputSpec(val fields: List<ExerciseInputField>) {
    companion object {
        fun forTrackingType(trackingType: String?): ExerciseInputSpec = when (trackingType) {
            "reps" -> ExerciseInputSpec(listOf(ExerciseInputField.REPS))
            "duration", "stretch" -> ExerciseInputSpec(listOf(ExerciseInputField.DURATION_MINUTES))
            "cardio" -> ExerciseInputSpec(listOf(ExerciseInputField.DURATION_MINUTES, ExerciseInputField.DISTANCE_KM))
            else -> ExerciseInputSpec(listOf(ExerciseInputField.WEIGHT_KG, ExerciseInputField.REPS))
        }
    }
}
