package com.fitness.personal.core.share

import com.fitness.personal.core.model.MuscleChartEntry
import com.fitness.personal.core.model.MuscleRole
import com.fitness.personal.core.model.SessionDetail
import com.fitness.personal.core.model.SessionSetView
import com.fitness.personal.core.model.buildMuscleChartEntries
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

internal const val POSTER_MUSCLE_DISTRIBUTION_ROW_HEIGHT = 43f

internal data class PosterExerciseBlock(
    val name: String,
    val sets: List<SessionSetView>,
    val top: Float,
    val height: Float
) {
    val bottom: Float get() = top + height
}

internal data class WorkoutPosterLayout(
    val width: Int,
    val height: Int,
    val summaryBottom: Float,
    val exerciseCountBaseline: Float,
    val exerciseDividerY: Float,
    val exerciseBlocks: List<PosterExerciseBlock>,
    val bottomSafeArea: Float
)

internal data class PosterMuscleDistributionItem(
    val entry: MuscleChartEntry,
    val percent: Int,
    val label: String
)

internal fun posterMuscleEntries(detail: SessionDetail): List<MuscleChartEntry> =
    buildMuscleChartEntries(
        stats = detail.muscleStats,
        primary = detail.primaryMuscles?.takeIf { it.isNotEmpty() } ?: detail.muscles,
        secondary = detail.secondaryMuscles
    )

internal fun posterMuscleDistributionItems(detail: SessionDetail): List<PosterMuscleDistributionItem> {
    val entries = posterMuscleEntries(detail)
    val percentages = weightedMusclePercentages(entries)
    return entries.map { entry ->
        val role = when (entry.role) {
            MuscleRole.PRIMARY -> "主练"
            MuscleRole.SECONDARY -> "辅助"
            MuscleRole.BOTH -> "综合"
        }
        val percent = percentages[entry.name] ?: 0
        PosterMuscleDistributionItem(entry, percent, "${entry.name} $percent% · $role")
    }
}

internal fun posterMuscleDistributionRows(
    items: List<PosterMuscleDistributionItem>,
    maxWidth: Float,
    measureWidth: (String) -> Float
): List<List<PosterMuscleDistributionItem>> {
    if (items.isEmpty()) return emptyList()
    val rows = mutableListOf<MutableList<PosterMuscleDistributionItem>>()
    var current = mutableListOf<PosterMuscleDistributionItem>()
    var usedWidth = 0f
    items.forEach { item ->
        val width = measureWidth(item.label).coerceAtMost(maxWidth)
        if (current.isNotEmpty() && usedWidth + width > maxWidth) {
            rows += current
            current = mutableListOf()
            usedWidth = 0f
        }
        current += item
        usedWidth += width
    }
    if (current.isNotEmpty()) rows += current
    return rows
}

internal fun workoutPosterLayout(
    detail: SessionDetail,
    muscleDistributionRowCount: Int = 0
): WorkoutPosterLayout {
    val groups = detail.sets.orEmpty()
        .groupBy { it.exerciseName?.ifBlank { "动作" } ?: "动作" }
    val blocks = mutableListOf<PosterExerciseBlock>()
    val gap = 24f
    val summaryBottom = 1162f +
        max(0, muscleDistributionRowCount - 2) * POSTER_MUSCLE_DISTRIBUTION_ROW_HEIGHT
    val exerciseCountBaseline = summaryBottom + 88f
    val exerciseDividerY = summaryBottom + 126f
    var top = summaryBottom + 158f

    groups.forEach { (name, sets) ->
        val blockHeight = max(250f, 138f + sets.size * 52f)
        blocks += PosterExerciseBlock(name, sets, top, blockHeight)
        top += blockHeight + gap
    }

    val bottomSafeArea = 120f
    val contentBottom = blocks.lastOrNull()?.bottom ?: 1420f
    val height = max(1800, ceil(contentBottom + bottomSafeArea).toInt())
    return WorkoutPosterLayout(
        width = 1080,
        height = height,
        summaryBottom = summaryBottom,
        exerciseCountBaseline = exerciseCountBaseline,
        exerciseDividerY = exerciseDividerY,
        exerciseBlocks = blocks,
        bottomSafeArea = bottomSafeArea
    )
}

internal fun weightedMusclePercentages(entries: List<MuscleChartEntry>): Map<String, Int> {
    val scores = entries.map { entry ->
        val score = if (entry.totalSets > 0) {
            entry.primarySets + entry.secondarySets * 0.5f
        } else {
            when (entry.role) {
                MuscleRole.PRIMARY -> 1f
                MuscleRole.SECONDARY -> 0.5f
                MuscleRole.BOTH -> 1.5f
            }
        }
        entry.name to score
    }
    val total = scores.sumOf { it.second.toDouble() }.takeIf { it > 0.0 } ?: return emptyMap()
    val allocations = scores.mapIndexed { index, (name, score) ->
        val exact = score * 100.0 / total
        PercentageAllocation(name, floor(exact).toInt(), exact - floor(exact), index)
    }
    val remaining = 100 - allocations.sumOf { it.percent }
    val recipients = allocations.sortedWith(
        compareByDescending<PercentageAllocation> { it.fraction }.thenBy { it.index }
    )
    val bonuses = recipients.take(remaining).mapTo(mutableSetOf()) { it.index }
    return allocations.associateTo(linkedMapOf()) { allocation ->
        allocation.name to allocation.percent + if (allocation.index in bonuses) 1 else 0
    }
}

private data class PercentageAllocation(
    val name: String,
    val percent: Int,
    val fraction: Double,
    val index: Int
)

internal fun posterWorkoutTitle(detail: SessionDetail): String =
    detail.note?.trim()?.takeIf(String::isNotEmpty)
        ?: (detail.primaryMuscles?.takeIf { it.isNotEmpty() } ?: detail.muscles)
            .orEmpty()
            .take(3)
            .joinToString(" · ")
            .ifBlank { "本次训练" }

internal fun posterTimeRange(startedAt: String?, endedAt: String?): String {
    val start = startedAt?.takeIf { it.length >= 16 } ?: return "本次训练"
    val date = start.take(10).replace('-', '/')
    val startTime = start.substring(11, 16)
    val end = endedAt?.takeIf { it.length >= 16 }
    if (end == null) return "$date $startTime"

    val endDate = end.take(10)
    val endTime = end.substring(11, 16)
    return if (endDate == start.take(10)) {
        "$date $startTime-$endTime"
    } else {
        "$date $startTime-${endDate.replace('-', '/')} $endTime"
    }
}
