package com.fitness.personal.core.model

private val muscleSeparator = Regex("[,，、/|]")

enum class MuscleRole {
    PRIMARY,
    SECONDARY,
    BOTH
}

data class MuscleChartEntry(
    val name: String,
    val primarySets: Int,
    val secondarySets: Int,
    val role: MuscleRole
) {
    val totalSets: Int get() = primarySets + secondarySets
}

/** Normalizes server muscle labels so custom actions cannot create duplicate visual chips. */
internal fun splitMuscleNames(values: List<String>?): List<String> = values.orEmpty()
    .flatMap { value -> value.split(muscleSeparator) }
    .map(String::trim)
    .filter(String::isNotEmpty)
    .distinct()

internal fun buildMuscleChartEntries(
    stats: List<SessionMuscleStat>?,
    primary: List<String>?,
    secondary: List<String>?
): List<MuscleChartEntry> {
    val primaryNames = splitMuscleNames(primary).toSet()
    val secondaryNames = splitMuscleNames(secondary).toSet()
    val entries = linkedMapOf<String, Pair<Int, Int>>()

    stats.orEmpty().forEach { stat ->
        val names = splitMuscleNames(listOfNotNull(stat.name))
        names.forEach { name ->
            val current = entries[name] ?: (0 to 0)
            entries[name] = current.first + (stat.primarySets ?: 0) to
                current.second + (stat.secondarySets ?: 0)
        }
    }

    if (entries.isEmpty()) {
        primaryNames.forEach { entries.putIfAbsent(it, 0 to 0) }
        secondaryNames.forEach { entries.putIfAbsent(it, 0 to 0) }
    }

    return entries.map { (name, counts) ->
        val primarySets = counts.first
        val secondarySets = counts.second
        val isPrimary = primarySets > 0 || name in primaryNames
        val isSecondary = secondarySets > 0 || name in secondaryNames
        val role = when {
            isPrimary && isSecondary -> MuscleRole.BOTH
            isPrimary -> MuscleRole.PRIMARY
            isSecondary -> MuscleRole.SECONDARY
            else -> MuscleRole.SECONDARY
        }
        MuscleChartEntry(name, primarySets, secondarySets, role)
    }
}
