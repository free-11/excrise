package com.fitness.personal.feature.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitness.personal.FitnessState
import com.fitness.personal.FitnessViewModel
import com.fitness.personal.core.model.Exercise
import com.fitness.personal.core.ui.EmptyText
import com.fitness.personal.core.ui.appLeaf

private fun trackingLabel(type: String?): String = when (type) {
    "reps" -> "仅次数"
    "duration" -> "仅时长"
    "cardio" -> "时长+距离"
    "stretch" -> "拉伸"
    else -> "重量+次数"
}

@Composable
internal fun ExerciseManagerScreen(state: FitnessState, vm: FitnessViewModel, onBack: () -> Unit) {
    var editing by remember { mutableStateOf<Exercise?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Exercise?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "返回") }
                Text("动作库", style = MaterialTheme.typography.titleLarge)
            }
        }
        item { Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth()) { Text("新增自定义动作") } }
        item { Text("内置动作可以直接使用，自定义动作可以编辑和删除", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
        if (state.exercises.isEmpty()) item { EmptyText("动作库为空") }
        else items(state.exercises, key = { it.id }) { exercise ->
            val isCustom = exercise.isCustom == 1
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(exercise.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (isCustom) {
                            Box(modifier = Modifier.background(appLeaf(), MaterialTheme.shapes.extraSmall).padding(horizontal = 8.dp, vertical = 3.dp)) {
                                Text("自定义", color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Text(
                        buildList {
                            exercise.category?.takeIf { it.isNotBlank() }?.let { add(it) }
                            exercise.muscleGroup?.takeIf { it.isNotBlank() }?.let { add("肌群：$it") }
                            exercise.equipment?.takeIf { it.isNotBlank() }?.let { add(it) }
                            add("类型：${trackingLabel(exercise.trackingType)}")
                        }.joinToString(" · "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    exercise.description?.takeIf { it.isNotBlank() }?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                    if (isCustom) {
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { editing = exercise }) { Text("编辑") }
                            TextButton(onClick = { deleting = exercise }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        ExerciseEditorDialog(
            title = "新增自定义动作",
            initial = null,
            onDismiss = { showCreate = false },
            onSave = { name, category, muscleGroup, trackingType, equipment, description ->
                vm.createExercise(name, category, muscleGroup, trackingType, equipment, description)
                showCreate = false
            }
        )
    }
    editing?.let { exercise ->
        ExerciseEditorDialog(
            title = "编辑动作",
            initial = exercise,
            onDismiss = { editing = null },
            onSave = { name, category, muscleGroup, trackingType, equipment, description ->
                vm.updateExercise(exercise, name, category, muscleGroup, trackingType, equipment, description)
                editing = null
            }
        )
    }
    deleting?.let { exercise ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("删除动作") },
            text = { Text("确定删除“${exercise.name}”吗？这个操作不能撤销。") },
            confirmButton = { TextButton(onClick = { vm.deleteExercise(exercise); deleting = null }) { Text("删除", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("取消") } }
        )
    }
}

@Composable
private fun ExerciseEditorDialog(
    title: String,
    initial: Exercise?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, muscleGroup: String, trackingType: String, equipment: String, description: String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "") }
    var muscleGroup by remember { mutableStateOf(initial?.muscleGroup ?: "") }
    var trackingType by remember { mutableStateOf(initial?.trackingType ?: "strength") }
    var equipment by remember { mutableStateOf(initial?.equipment ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("名称 *") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("阶段分类：热身、训练或拉伸") }, singleLine = true)
                OutlinedTextField(muscleGroup, { muscleGroup = it }, label = { Text("主要肌群") }, singleLine = true)
                OutlinedTextField(equipment, { equipment = it }, label = { Text("器械") }, singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("动作说明") })
                Text("记录方式", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "strength" to "重量+次数",
                        "reps" to "仅次数",
                        "duration" to "仅时长",
                        "cardio" to "时长+距离",
                        "stretch" to "拉伸"
                    ).forEach { (value, label) ->
                        FilterChip(selected = trackingType == value, onClick = { trackingType = value }, label = { Text(label) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name, category, muscleGroup, trackingType, equipment, description) }) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
