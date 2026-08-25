package com.fitness.personal.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MusclePresentationTest {

    @Test
    fun uses_server_counts_and_keeps_primary_and_secondary_roles_distinct() {
        val entries = buildMuscleChartEntries(
            stats = listOf(
                SessionMuscleStat("胸", 2, 0, 2),
                SessionMuscleStat("肩", 0, 2, 2)
            ),
            primary = listOf("胸"),
            secondary = listOf("肩")
        )

        assertEquals(
            listOf(
                MuscleChartEntry("胸", primarySets = 2, secondarySets = 0, role = MuscleRole.PRIMARY),
                MuscleChartEntry("肩", primarySets = 0, secondarySets = 2, role = MuscleRole.SECONDARY)
            ),
            entries
        )
    }

    @Test
    fun falls_back_to_roles_when_server_does_not_send_stats() {
        val entries = buildMuscleChartEntries(
            stats = emptyList(),
            primary = listOf("胸"),
            secondary = listOf("肩，臂")
        )

        assertEquals(listOf("胸", "肩", "臂"), entries.map { it.name })
        assertEquals(MuscleRole.PRIMARY, entries.first().role)
        assertEquals(MuscleRole.SECONDARY, entries[1].role)
    }

    @Test
    fun fallback_preserves_a_muscle_that_is_both_primary_and_secondary() {
        val entries = buildMuscleChartEntries(
            stats = emptyList(),
            primary = listOf("肩"),
            secondary = listOf("肩")
        )

        assertEquals(listOf(MuscleChartEntry("肩", 0, 0, MuscleRole.BOTH)), entries)
    }
}
