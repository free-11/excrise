package com.fitness.personal.core.share

import com.fitness.personal.core.model.SessionDetail
import com.fitness.personal.core.model.SessionSetView
import com.fitness.personal.core.model.MuscleChartEntry
import com.fitness.personal.core.model.MuscleRole
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutPosterLayoutTest {

    @Test
    fun long_workout_expands_to_keep_every_exercise_visible() {
        val sets = (1L..10L).map { id ->
            SessionSetView(
                id = id,
                exerciseId = id,
                exerciseName = "Exercise $id",
                trackingType = "strength",
                reps = 10
            )
        }

        val layout = workoutPosterLayout(SessionDetail(id = 1, sets = sets))

        assertTrue(layout.height > 3500)
        assertTrue(layout.exerciseBlocks.last().bottom <= layout.height - layout.bottomSafeArea)
    }

    @Test
    fun time_range_uses_one_date_and_both_clock_times() {
        assertEquals(
            "2026/08/07 09:34-10:23",
            posterTimeRange("2026-08-07T09:34:12", "2026-08-07T10:23:50")
        )
    }

    @Test
    fun poster_title_falls_back_to_legacy_muscles() {
        assertEquals(
            "胸 · 背",
            posterWorkoutTitle(SessionDetail(id = 1, muscles = listOf("胸", "背")))
        )
    }

    @Test
    fun muscle_distribution_weights_primary_higher_than_secondary() {
        val percentages = weightedMusclePercentages(
            listOf(
                MuscleChartEntry("胸", primarySets = 1, secondarySets = 0, role = MuscleRole.PRIMARY),
                MuscleChartEntry("肩", primarySets = 0, secondarySets = 1, role = MuscleRole.SECONDARY),
                MuscleChartEntry("臂", primarySets = 0, secondarySets = 1, role = MuscleRole.SECONDARY)
            )
        )

        assertEquals(mapOf("胸" to 50, "肩" to 25, "臂" to 25), percentages)
    }

    @Test
    fun muscle_distribution_percentages_always_total_one_hundred() {
        val percentages = weightedMusclePercentages(
            listOf(
                MuscleChartEntry("胸", 1, 0, MuscleRole.PRIMARY),
                MuscleChartEntry("背", 1, 0, MuscleRole.PRIMARY),
                MuscleChartEntry("腿", 1, 0, MuscleRole.PRIMARY)
            )
        )

        assertEquals(100, percentages.values.sum())
        assertEquals(listOf(34, 33, 33), percentages.values.toList())
    }

    @Test
    fun poster_muscles_fall_back_to_legacy_muscles_for_old_sessions() {
        val entries = posterMuscleEntries(
            SessionDetail(
                id = 1,
                muscles = listOf("胸部", "肱三头肌"),
                primaryMuscles = emptyList()
            )
        )

        assertEquals(listOf("胸部", "肱三头肌"), entries.map { it.name })
        assertTrue(entries.all { it.role == MuscleRole.PRIMARY })
    }

    @Test
    fun poster_distribution_keeps_more_than_six_muscles() {
        val muscles = listOf("胸部", "背部", "肩部", "腹部", "臀部", "股四头肌", "腘绳肌")

        val items = posterMuscleDistributionItems(
            SessionDetail(id = 1, primaryMuscles = muscles)
        )

        assertEquals(muscles, items.map { it.entry.name })
    }

    @Test
    fun extra_distribution_rows_move_summary_and_exercises_down() {
        val detail = SessionDetail(
            id = 1,
            sets = listOf(SessionSetView(id = 1, exerciseName = "深蹲", reps = 10))
        )
        val twoRows = workoutPosterLayout(detail, muscleDistributionRowCount = 2)
        val fourRows = workoutPosterLayout(detail, muscleDistributionRowCount = 4)

        assertEquals(twoRows.summaryBottom + 86f, fourRows.summaryBottom)
        assertEquals(twoRows.exerciseCountBaseline + 86f, fourRows.exerciseCountBaseline)
        assertEquals(twoRows.exerciseBlocks.single().top + 86f, fourRows.exerciseBlocks.single().top)
    }
}
