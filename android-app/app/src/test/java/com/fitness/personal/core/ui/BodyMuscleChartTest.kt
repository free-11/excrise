package com.fitness.personal.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyMuscleChartTest {

    @Test
    fun maps_calf_without_accidentally_highlighting_thigh() {
        assertEquals(setOf("calf"), hitMuscleKeys(listOf("小腿")))
        assertEquals(setOf("leg"), hitMuscleKeys(listOf("大腿")))
    }

    @Test
    fun expands_full_body_and_mixed_delimiters() {
        assertEquals(setOf("chest", "shoulder"), hitMuscleKeys(listOf("胸，肩")))
        assertEquals(MuscleZones.map { it.key }.toSet(), hitMuscleKeys(listOf("全身")))
    }

    @Test
    fun maps_anatomical_regions_to_app_muscle_groups() {
        assertEquals(setOf("chest"), muscleKeysForAnatomicalSlug("chest"))
        assertEquals(setOf("core", "back"), muscleKeysForAnatomicalSlug("lower-back"))
        assertEquals(setOf("leg"), muscleKeysForAnatomicalSlug("hamstring"))
        assertTrue(muscleKeysForAnatomicalSlug("hands").isEmpty())
    }

    @Test
    fun anatomical_data_uses_dense_curved_paths_instead_of_coarse_polygons() {
        val paths = (AnatomicalBodyData.front + AnatomicalBodyData.back).flatMap { it.paths }

        assertTrue("Expected detailed anatomical regions", paths.size >= 150)
        assertTrue("Expected curved SVG commands", paths.count { it.contains('c') || it.contains('C') } >= 140)
        assertTrue(AnatomicalBodyData.FRONT_OUTLINE.length > 5_000)
        assertTrue(AnatomicalBodyData.BACK_OUTLINE.length > 5_000)
        assertFalse(paths.any { it.contains(Regex("[Aa][^AaCcHhLlMmQqSsTtVvZz]*\\s[01][01][+.-]")) })
        assertFalse(paths.any { it.matches(Regex("M(?:\\d+(?:\\.\\d+)?[ ,]?){8}Z", RegexOption.IGNORE_CASE)) })
    }
}
