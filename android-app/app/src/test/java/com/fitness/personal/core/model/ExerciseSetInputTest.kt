package com.fitness.personal.core.model

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseSetInputTest {

    @Test
    fun strengthRequestContainsOnlyWeightAndReps() {
        val result = ExerciseSetInput(weight = "32.5", reps = "8").toAddSetRequest(
            Exercise(id = 1, name = "上斜哑铃卧推", trackingType = "strength")
        ) as AddSetValidation.Valid

        assertEquals(BigDecimal("32.5"), result.request.weightKg)
        assertEquals(8, result.request.reps)
        assertNull(result.request.durationSec)
        assertNull(result.request.distanceKm)
    }

    @Test
    fun repsRequestIgnoresHiddenWeightAndDurationValues() {
        val result = ExerciseSetInput(weight = "20", reps = "12", durationMinutes = "5")
            .toAddSetRequest(Exercise(id = 2, name = "健腹轮", trackingType = "reps")) as AddSetValidation.Valid

        assertEquals(12, result.request.reps)
        assertNull(result.request.weightKg)
        assertNull(result.request.durationSec)
        assertNull(result.request.distanceKm)
    }

    @Test
    fun durationRequestContainsOnlyDuration() {
        val result = ExerciseSetInput(reps = "10", durationMinutes = "1.5", distanceKm = "2")
            .toAddSetRequest(Exercise(id = 3, name = "跑步机爬坡", trackingType = "duration")) as AddSetValidation.Valid

        assertEquals(90, result.request.durationSec)
        assertNull(result.request.weightKg)
        assertNull(result.request.reps)
        assertNull(result.request.distanceKm)
    }

    @Test
    fun cardioRequestContainsDurationAndDistance() {
        val result = ExerciseSetInput(durationMinutes = "20", distanceKm = "3.2")
            .toAddSetRequest(Exercise(id = 4, name = "健走", trackingType = "cardio")) as AddSetValidation.Valid

        assertEquals(1200, result.request.durationSec)
        assertEquals(BigDecimal("3.2"), result.request.distanceKm)
        assertNull(result.request.weightKg)
        assertNull(result.request.reps)
    }

    @Test
    fun stretchRequestRequiresDurationAndIgnoresLingeringReps() {
        val valid = ExerciseSetInput(reps = "10", durationMinutes = "2")
            .toAddSetRequest(Exercise(id = 5, name = "儿童式拉伸", trackingType = "stretch")) as AddSetValidation.Valid
        val invalid = ExerciseSetInput(reps = "10")
            .toAddSetRequest(Exercise(id = 5, name = "儿童式拉伸", trackingType = "stretch"))

        assertEquals(120, valid.request.durationSec)
        assertNull(valid.request.reps)
        assertTrue(invalid is AddSetValidation.Invalid)
        assertEquals("请输入有效的时长", (invalid as AddSetValidation.Invalid).message)
    }

    @Test
    fun strengthRejectsValuesOutsideServerLimits() {
        val exercise = Exercise(id = 6, name = "卧推", trackingType = "strength")

        assertTrue(ExerciseSetInput(weight = "10000").toAddSetRequest(exercise) is AddSetValidation.Invalid)
        assertTrue(ExerciseSetInput(weight = "10.123").toAddSetRequest(exercise) is AddSetValidation.Invalid)
        assertTrue(ExerciseSetInput(reps = "0").toAddSetRequest(exercise) is AddSetValidation.Invalid)
        assertTrue(ExerciseSetInput(reps = "1001").toAddSetRequest(exercise) is AddSetValidation.Invalid)
    }

    @Test
    fun strengthRequiresBothWeightAndReps() {
        val exercise = Exercise(id = 9, name = "卧推", trackingType = "strength")

        assertTrue(ExerciseSetInput(weight = "60").toAddSetRequest(exercise) is AddSetValidation.Invalid)
        assertTrue(ExerciseSetInput(reps = "8").toAddSetRequest(exercise) is AddSetValidation.Invalid)
    }

    @Test
    fun cardioRequiresBothDurationAndDistance() {
        val exercise = Exercise(id = 10, name = "跑步", trackingType = "cardio")

        assertTrue(ExerciseSetInput(durationMinutes = "20").toAddSetRequest(exercise) is AddSetValidation.Invalid)
        assertTrue(ExerciseSetInput(distanceKm = "3").toAddSetRequest(exercise) is AddSetValidation.Invalid)
    }

    @Test
    fun durationRejectsMoreThanOneDay() {
        val result = ExerciseSetInput(durationMinutes = "1440.1")
            .toAddSetRequest(Exercise(id = 7, name = "爬坡", trackingType = "duration"))

        assertTrue(result is AddSetValidation.Invalid)
    }

    @Test
    fun cardioRejectsDistanceOutsideServerPrecision() {
        val exercise = Exercise(id = 8, name = "跑步", trackingType = "cardio")

        assertTrue(ExerciseSetInput(distanceKm = "10000").toAddSetRequest(exercise) is AddSetValidation.Invalid)
        assertTrue(ExerciseSetInput(distanceKm = "3.141").toAddSetRequest(exercise) is AddSetValidation.Invalid)
    }
}
