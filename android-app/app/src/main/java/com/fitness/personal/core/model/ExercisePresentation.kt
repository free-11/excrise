package com.fitness.personal.core.model

internal fun filterExercises(
    exercises: List<Exercise>,
    query: String,
    category: String,
    muscle: String
): List<Exercise> {
    val term = query.trim()
    return exercises.filter { exercise ->
        val muscleNames = splitMuscleNames(
            listOfNotNull(exercise.muscleGroup, exercise.muscleSecondary)
        )
        (category == "全部" || exercise.category == category) &&
            (muscle == "全部" || muscle in muscleNames) &&
            (term.isBlank() || exercise.name.contains(term, ignoreCase = true))
    }
}
