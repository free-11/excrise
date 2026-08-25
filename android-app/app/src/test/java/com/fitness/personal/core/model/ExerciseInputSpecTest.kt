package com.fitness.personal.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseInputSpecTest {

    @Test
    fun stairClimberRequestsDurationOnly() {
        assertEquals(
            listOf(ExerciseInputField.DURATION_MINUTES),
            ExerciseInputSpec.forTrackingType("duration").fields
        )
    }

    @Test
    fun runningRequestsDurationAndDistance() {
        assertEquals(
            listOf(ExerciseInputField.DURATION_MINUTES, ExerciseInputField.DISTANCE_KM),
            ExerciseInputSpec.forTrackingType("cardio").fields
        )
    }

    @Test
    fun bodyweightMovementRequestsRepsOnly() {
        assertEquals(
            listOf(ExerciseInputField.REPS),
            ExerciseInputSpec.forTrackingType("reps").fields
        )
    }

    @Test
    fun stretchRequestsDurationOnly() {
        assertEquals(
            listOf(ExerciseInputField.DURATION_MINUTES),
            ExerciseInputSpec.forTrackingType("stretch").fields
        )
    }

    @Test
    fun weightedStrengthRequestsWeightAndReps() {
        assertEquals(
            listOf(ExerciseInputField.WEIGHT_KG, ExerciseInputField.REPS),
            ExerciseInputSpec.forTrackingType("strength").fields
        )
    }
}
