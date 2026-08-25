package com.fitness.personal.core.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitness.personal.core.model.Exercise
import com.fitness.personal.core.model.filterExercises
import com.fitness.personal.core.model.splitMuscleNames

/**
 * 动作选择对话框：支持搜索、按类别/肌群筛选。
 * 供训练记录页和计划制定页复用。
 */
@Composable
fun ExercisePickerDialog(
    exercises: List<Exercise>,
    onDismiss: () -> Unit,
    onPick: (Exercise) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("全部") }
    var muscle by remember { mutableStateOf("全部") }
    val categories = remember(exercises) { listOf("全部") + exercises.mapNotNull { it.category }.distinct() }
    val muscles = remember(exercises) {
        listOf("全部") + splitMuscleNames(
            exercises.flatMap { listOfNotNull(it.muscleGroup, it.muscleSecondary) }
        )
    }
    val filtered = remember(query, category, muscle, exercises) {
        filterExercises(exercises, query, category, muscle)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择动作") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    query,
                    { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("搜索动作") },
                    singleLine = true
                )
                FilterRow("类别", categories, category) { category = it; muscle = "全部" }
                FilterRow("肌群", muscles, muscle) { muscle = it }
                if (filtered.isEmpty()) {
                    EmptyText("没有匹配的动作")
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                        items(filtered, key = { it.id }) { exercise ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(exercise.name)
                                        Text(
                                            listOfNotNull(
                                                exercise.category,
                                                exercise.muscleGroup,
                                                exercise.muscleSecondary
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = { onPick(exercise) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
    )
}

@Composable
private fun FilterRow(label: String, values: List<String>, selected: String, onSelected: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, modifier = Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall)
        values.forEach { value ->
            FilterChip(selected = value == selected, onClick = { onSelected(value) }, label = { Text(value) })
        }
    }
}
