package com.fitness.personal.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseFilterTest {

    @Test
    fun muscle_filter_matches_primary_and_secondary_muscles() {
        val exercises = listOf(
            Exercise(id = 1, name = "站姿提踵", category = "力量", muscleGroup = "小腿"),
            Exercise(id = 2, name = "箭步蹲", category = "力量", muscleGroup = "腿", muscleSecondary = "臀,小腿"),
            Exercise(id = 3, name = "胸部拉伸", category = "拉伸", muscleGroup = "胸")
        )

        val result = filterExercises(exercises, query = "", category = "力量", muscle = "小腿")

        assertEquals(listOf("站姿提踵", "箭步蹲"), result.map { it.name })
    }

    @Test
    fun search_category_and_muscle_filters_compose() {
        val exercises = listOf(
            Exercise(id = 1, name = "上斜哑铃卧推", category = "力量", muscleGroup = "胸"),
            Exercise(id = 2, name = "上斜杠铃卧推", category = "力量", muscleGroup = "胸"),
            Exercise(id = 3, name = "胸部拉伸", category = "拉伸", muscleGroup = "胸")
        )

        val result = filterExercises(exercises, query = "哑铃", category = "力量", muscle = "胸")

        assertEquals(listOf("上斜哑铃卧推"), result.map { it.name })
    }
}
