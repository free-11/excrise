package com.fitness.personal.feature.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitness.personal.FitnessState
import com.fitness.personal.FitnessViewModel
import com.fitness.personal.core.model.CreatePlanDayRequest
import com.fitness.personal.core.model.CreatePlanItemRequest
import com.fitness.personal.core.model.CreatePlanRequest
import com.fitness.personal.core.model.Exercise
import com.fitness.personal.core.model.PlanDetail
import com.fitness.personal.core.ui.EmptyText
import com.fitness.personal.core.ui.ExercisePickerDialog

private data class ItemDraft(
    val exerciseId: Long?,
    val sets: String = "3",
    val reps: String = "8"
)

private data class DayDraft(
    val name: String,
    val items: List<ItemDraft>
)

@Composable
internal fun PlanManagerScreen(
    state: FitnessState,
    vm: FitnessViewModel,
    onBack: () -> Unit
) {
    var editorOpen by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var pendingEditId by remember { mutableStateOf<Long?>(null) }
    var deleteId by remember { mutableStateOf<Long?>(null) }
    var observedSaveVersion by remember { mutableIntStateOf(state.planSaveVersion) }

    LaunchedEffect(state.planEditor, pendingEditId) {
        if (pendingEditId != null && state.planEditor?.id == pendingEditId) {
            editorOpen = true
            pendingEditId = null
        }
    }
    LaunchedEffect(state.planSaveVersion) {
        if (state.planSaveVersion > observedSaveVersion) {
            observedSaveVersion = state.planSaveVersion
            editorOpen = false
            editingId = null
            pendingEditId = null
            vm.clearPlanEditor()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("返回") }
            Text("训练计划", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = {
                editingId = null
                vm.clearPlanEditor()
                editorOpen = true
            }) { Text("新建") }
        }
        Text("按计划开始训练，完成后自动轮到下一训练日", color = Color(0xFF5F695E))
        if (state.plans.isEmpty()) {
            EmptyText("还没有训练计划")
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.plans.forEach { plan ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(plan.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                if (plan.isActive == 1) {
                                    FilterChip(selected = true, onClick = {}, label = { Text("当前使用") })
                                }
                            }
                            Text(
                                "每周 ${plan.frequencyPerWeek ?: 0} 次",
                                color = Color(0xFF5F695E),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                if (plan.isActive != 1) {
                                    TextButton(onClick = { vm.activatePlan(plan.id) }) { Text("启用") }
                                }
                                TextButton(onClick = {
                                    editingId = plan.id
                                    pendingEditId = plan.id
                                    vm.loadPlanForEdit(plan.id)
                                }) { Text("编辑") }
                                TextButton(onClick = { deleteId = plan.id }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editorOpen) {
        PlanEditorDialog(
            initial = if (editingId == null) null else state.planEditor,
            exercises = state.exercises,
            onDismiss = {
                editorOpen = false
                pendingEditId = null
                vm.clearPlanEditor()
            },
            onSave = { request ->
                vm.savePlan(editingId, request)
            }
        )
    }

    deleteId?.let { id ->
        val planName = state.plans.firstOrNull { it.id == id }?.name ?: "这个计划"
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("删除训练计划") },
            text = { Text("确定删除“$planName”？其中的训练日和动作也会删除。") },
            confirmButton = {
                TextButton(onClick = { vm.deletePlan(id); deleteId = null }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text("取消") } }
        )
    }
}

@Composable
private fun PlanEditorDialog(
    initial: PlanDetail?,
    exercises: List<Exercise>,
    onDismiss: () -> Unit,
    onSave: (CreatePlanRequest) -> Unit
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember(initial?.id) { mutableStateOf(initial?.description.orEmpty()) }
    var frequency by remember(initial?.id) { mutableStateOf(initial?.frequencyPerWeek?.toString() ?: "3") }
    var days by remember(initial?.id) {
        mutableStateOf(
            initial?.days?.map { day ->
                DayDraft(
                    name = day.name ?: "第${day.dayNo}天",
                    items = day.items.map { ItemDraft(it.exerciseId, it.sets?.toString() ?: "3", it.repsTarget?.toString() ?: "8") }
                )
            } ?: listOf(DayDraft("第1天", emptyList()))
        )
    }
    var validationMessage by remember(initial?.id) { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "新建训练计划" else "编辑训练计划") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("计划名称") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("计划说明") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(
                    frequency,
                    { frequency = it.filter(Char::isDigit).take(2) },
                    label = { Text("每周训练次数") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                validationMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                days.forEachIndexed { dayIndex, day ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F6F1))) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    day.name,
                                    { value -> days = days.replace(dayIndex, day.copy(name = value)) },
                                    label = { Text("第 ${dayIndex + 1} 天") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                if (days.size > 1) {
                                    TextButton(onClick = { days = days.filterIndexed { index, _ -> index != dayIndex } }) { Text("移除") }
                                }
                            }
                            day.items.forEachIndexed { itemIndex, item ->
                                PlanItemEditor(
                                    item = item,
                                    exercises = exercises,
                                    onChange = { updated ->
                                        val updatedItems = day.items.replace(itemIndex, updated)
                                        days = days.replace(dayIndex, day.copy(items = updatedItems))
                                    },
                                    onRemove = {
                                        days = days.replace(dayIndex, day.copy(items = day.items.filterIndexed { index, _ -> index != itemIndex }))
                                    }
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val firstExercise = exercises.firstOrNull()?.id
                                    days = days.replace(dayIndex, day.copy(items = day.items + ItemDraft(firstExercise)))
                                },
                                enabled = exercises.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("添加动作") }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { days = days + DayDraft("第${days.size + 1}天", emptyList()) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("添加训练日") }
            }
        },
        confirmButton = {
            Button(onClick = {
                val frequencyValue = frequency.toIntOrNull()
                val invalid = when {
                    name.isBlank() -> "请输入计划名称"
                    frequencyValue == null || frequencyValue < 1 -> "请输入每周训练次数"
                    days.isEmpty() -> "至少添加一个训练日"
                    days.any { it.name.isBlank() } -> "训练日名称不能为空"
                    days.any { it.items.isEmpty() } -> "每个训练日至少添加一个动作"
                    days.any { day -> day.items.any { item ->
                        item.exerciseId == null || item.sets.toIntOrNull()?.let { it < 1 } != false ||
                            item.reps.toIntOrNull()?.let { it < 1 } != false
                    } } -> "动作、组数和目标次数都不能为空"
                    else -> null
                }
                if (invalid != null) {
                    validationMessage = invalid
                } else {
                    validationMessage = null
                onSave(
                    CreatePlanRequest(
                        name = name.trim(),
                        description = description.trim().ifBlank { null },
                        frequencyPerWeek = frequencyValue,
                        days = days.map { day ->
                            CreatePlanDayRequest(
                                name = day.name.trim(),
                                items = day.items.map { item ->
                                    CreatePlanItemRequest(item.exerciseId!!, item.sets.toInt(), item.reps.toInt())
                                }
                            )
                        }
                    )
                )
                }
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun PlanItemEditor(
    item: ItemDraft,
    exercises: List<Exercise>,
    onChange: (ItemDraft) -> Unit,
    onRemove: () -> Unit
) {
    var pickerOpen by remember { mutableStateOf(false) }
    val selected = exercises.firstOrNull { it.id == item.exerciseId }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(onClick = { pickerOpen = true }, modifier = Modifier.fillMaxWidth()) {
            Text(selected?.name ?: "选择动作", modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(item.sets, { onChange(item.copy(sets = it.filter(Char::isDigit).take(2))) }, label = { Text("组数") }, modifier = Modifier.weight(1f), singleLine = true)
            OutlinedTextField(item.reps, { onChange(item.copy(reps = it.filter(Char::isDigit).take(3))) }, label = { Text("目标次数") }, modifier = Modifier.weight(1f), singleLine = true)
            TextButton(onClick = onRemove) { Text("移除") }
        }
    }
    if (pickerOpen) {
        ExercisePickerDialog(
            exercises = exercises,
            onDismiss = { pickerOpen = false },
            onPick = { exercise -> onChange(item.copy(exerciseId = exercise.id)); pickerOpen = false }
        )
    }
}

private fun <T> List<T>.replace(index: Int, value: T): List<T> = toMutableList().also { it[index] = value }
