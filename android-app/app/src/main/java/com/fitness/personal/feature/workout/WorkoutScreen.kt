package com.fitness.personal.feature.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitness.personal.FitnessState
import com.fitness.personal.FitnessViewModel
import com.fitness.personal.core.model.Exercise
import com.fitness.personal.core.model.ExerciseInputField
import com.fitness.personal.core.model.ExerciseInputSpec
import com.fitness.personal.core.model.SessionSetView
import com.fitness.personal.core.model.displayMetric
import com.fitness.personal.core.model.displayValue
import com.fitness.personal.core.ui.EmptyText
import com.fitness.personal.core.ui.ExercisePickerDialog
import com.fitness.personal.core.ui.SectionTitle
import com.fitness.personal.core.ui.appSoftGreen
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun WorkoutScreen(state: FitnessState, vm: FitnessViewModel, onManagePlan: () -> Unit = {}) {
    state.finishedWorkout?.let {
        WorkoutCompleteScreen(state = state, onDone = vm::clearFinishedWorkout)
        return
    }

    val current = state.current
    val plannedDay = state.activePlan?.let { plan ->
        plan.days.firstOrNull { it.dayNo == (plan.currentDayNo ?: 1) } ?: plan.days.firstOrNull()
    }
    val plannedExercises = plannedDay?.items.orEmpty().mapNotNull { item ->
        state.exercises.firstOrNull { it.id == item.exerciseId }
    }.distinctBy { it.id }

    var selectedId by remember { mutableStateOf<Long?>(null) }
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("10") }
    var durationMinutes by remember { mutableStateOf("") }
    var distanceKm by remember { mutableStateOf("") }
    var pickerOpen by remember { mutableStateOf(false) }
    var finishConfirmOpen by remember { mutableStateOf(false) }
    var restSecondsLeft by remember { mutableStateOf(0) }
    var nameInputOpen by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var editingSet by remember { mutableStateOf<SessionSetView?>(null) }
    var deletingSet by remember { mutableStateOf<SessionSetView?>(null) }
    var clockMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val selected = state.exercises.firstOrNull { it.id == selectedId }
        ?: plannedExercises.firstOrNull()
        ?: state.exercises.firstOrNull()
    val inputSpec = ExerciseInputSpec.forTrackingType(selected?.trackingType)

    LaunchedEffect(state.setSaveVersion) {
        if (state.setSaveVersion > 0) {
            weight = ""
            reps = "10"
            durationMinutes = ""
            distanceKm = ""
            restSecondsLeft = 90
        }
    }
    LaunchedEffect(restSecondsLeft) {
        if (restSecondsLeft > 0) {
            delay(1000)
            restSecondsLeft -= 1
        }
    }
    LaunchedEffect(current?.id) {
        if (current != null) {
            while (true) {
                clockMillis = System.currentTimeMillis()
                delay(1000)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (current == null) MaterialTheme.colorScheme.surface else appSoftGreen())
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(
                        if (current == null) "准备开始训练"
                        else current.note?.takeIf { it.isNotBlank() }?.let { "训练进行中 · $it" } ?: "训练进行中",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        if (current == null) "从今天的计划开始，或从动作库选择动作"
                        else "已记录 ${current.totalSets ?: 0} 组  ·  ${current.displayMetric()}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (current != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("训练时长", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                formatWorkoutDuration(elapsedWorkoutSeconds(current.startedAt, clockMillis)),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (current == null) {
                        plannedDay?.let { day ->
                            Text(
                                "${state.activePlan?.name ?: "当前计划"}  ·  ${day.name ?: "第 ${day.dayNo} 天"}",
                                fontWeight = FontWeight.SemiBold
                            )
                            day.items.take(5).forEach { item ->
                                Text(
                                    "${item.exerciseName ?: "动作"}  ·  ${item.sets ?: 0} 组 × ${item.repsTarget ?: 0}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Button(onClick = { nameInputOpen = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Outlined.PlayArrow, null)
                            Spacer(Modifier.width(6.dp))
                            Text("开始训练")
                        }
                    } else {
                        Button(onClick = { finishConfirmOpen = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Outlined.Check, null)
                            Spacer(Modifier.width(6.dp))
                            Text("结束训练")
                        }
                    }
                }
            }
        }
        if (current == null) {
            myPlansSection(state, onManagePlan)
        }
        if (current != null && !plannedDay?.items.isNullOrEmpty()) {
            item { SectionTitle("今日计划") }
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${state.activePlan?.name ?: "当前计划"}  ·  ${plannedDay?.name ?: "第 ${plannedDay?.dayNo} 天"}", fontWeight = FontWeight.SemiBold)
                        plannedDay!!.items.forEachIndexed { index, planItem ->
                            val completedSets = current.sets.orEmpty().count { it.exerciseId == planItem.exerciseId }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("$completedSets/${planItem.sets ?: 0}", color = MaterialTheme.colorScheme.primary)
                                Text("${index + 1}. ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${planItem.exerciseName ?: "动作"}", modifier = Modifier.weight(1f))
                                Text("${planItem.sets ?: 0} 组 × ${planItem.repsTarget ?: 0}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        if (current != null) {
            item { SectionTitle("记录一组") }
            item {
                OutlinedButton(onClick = { pickerOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(selected?.name ?: "选择动作", modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.KeyboardArrowDown, null)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    inputSpec.fields.forEach { field ->
                        when (field) {
                            ExerciseInputField.WEIGHT_KG -> OutlinedTextField(
                                weight,
                                { weight = it },
                                label = { Text("重量 kg") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            ExerciseInputField.REPS -> OutlinedTextField(
                                reps,
                                { reps = it },
                                label = { Text("次数") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            ExerciseInputField.DURATION_MINUTES -> OutlinedTextField(
                                durationMinutes,
                                { durationMinutes = it },
                                label = { Text("时长 分钟") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            ExerciseInputField.DISTANCE_KM -> OutlinedTextField(
                                distanceKm,
                                { distanceKm = it },
                                label = { Text("距离 km") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = { selected?.let { vm.addSet(it, weight, reps, durationMinutes, distanceKm) } },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selected != null && !state.loading
                ) {
                    Icon(Icons.Outlined.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("添加一组")
                }
            }
            if (restSecondsLeft > 0) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = appSoftGreen())) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("组间休息", fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(formatRest(restSecondsLeft), fontWeight = FontWeight.Bold)
                                TextButton(onClick = { restSecondsLeft = 0 }) { Text("跳过") }
                            }
                        }
                    }
                }
            }
            item { SectionTitle("本次记录") }
            if (current.sets.isNullOrEmpty()) item { EmptyText("还没有记录") }
            items(groupSets(current.sets.orEmpty()), key = { it.key }) { group ->
                var expanded by remember(group.key) { mutableStateOf(false) }
                SetGroupCard(
                    group = group,
                    expanded = expanded,
                    onToggle = { expanded = !expanded },
                    onEdit = { editingSet = it },
                    onDelete = { deletingSet = it }
                )
            }
        }
    }

    if (pickerOpen) {
        ExercisePickerDialog(
            exercises = state.exercises,
            onDismiss = { pickerOpen = false },
            onPick = { exercise -> selectedId = exercise.id; pickerOpen = false }
        )
    }

    if (finishConfirmOpen) {
        AlertDialog(
            onDismissRequest = { finishConfirmOpen = false },
            title = { Text("结束本次训练？") },
            text = { Text("结束后会生成训练总结，当前记录会保存到历史。") },
            confirmButton = { TextButton(onClick = { finishConfirmOpen = false; vm.finishWorkout() }) { Text("确认结束") } },
            dismissButton = { TextButton(onClick = { finishConfirmOpen = false }) { Text("继续训练") } }
        )
    }

    if (nameInputOpen) {
        AlertDialog(
            onDismissRequest = { nameInputOpen = false },
            title = { Text("开始训练") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("给这次训练起个名字（可选，例如“腿部日”），留空则使用默认名称。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        nameInput,
                        { nameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("训练名称") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { nameInputOpen = false; vm.startWorkout(nameInput) }) { Text("开始") }
            },
            dismissButton = { TextButton(onClick = { nameInputOpen = false }) { Text("取消") } }
        )
    }

    editingSet?.let { set ->
        val exercise = state.exercises.firstOrNull { it.id == set.exerciseId }
        if (exercise != null) {
            EditSetDialog(
                set = set,
                exercise = exercise,
                onDismiss = { editingSet = null },
                onSave = { weightValue, repsValue, durationValue, distanceValue ->
                    editingSet = null
                    vm.updateSet(set, exercise, weightValue, repsValue, durationValue, distanceValue)
                }
            )
        }
    }

    deletingSet?.let { set ->
        AlertDialog(
            onDismissRequest = { deletingSet = null },
            title = { Text("删除训练组") },
            text = { Text("确定删除第 ${set.setNo ?: ""} 组记录吗？") },
            confirmButton = {
                TextButton(onClick = {
                    deletingSet = null
                    set.id?.let(vm::deleteSet)
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deletingSet = null }) { Text("取消") } }
        )
    }
}

private data class SetGroup(
    val key: String,
    val exerciseName: String,
    val sets: List<SessionSetView>
)
private fun groupSets(sets: List<SessionSetView>): List<SetGroup> {
    return sets
        .groupBy { "${it.exerciseId ?: "unknown"}:${it.groupType ?: "training"}" }
        .map { (key, grouped) ->
            SetGroup(
                key = key,
                exerciseName = grouped.firstOrNull()?.exerciseName ?: "动作",
                sets = grouped.sortedWith(compareBy(nullsLast()) { it.setNo })
            )
        }
}

@Composable
private fun SetGroupCard(
    group: SetGroup,
    expanded: Boolean,
    onToggle: () -> Unit,
    onEdit: (SessionSetView) -> Unit,
    onDelete: (SessionSetView) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(group.exerciseName, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${group.sets.size} 组  ·  ${group.sets.lastOrNull()?.displayValue().orEmpty()}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Icon(
                    if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起训练组" else "展开训练组"
                )
            }
            if (expanded) {
                group.sets.forEach { set ->
                    SetRow(set, onEdit = { onEdit(set) }, onDelete = { onDelete(set) })
                }
            }
        }
    }
}

@Composable
private fun SetRow(set: SessionSetView, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text("第${set.setNo ?: ""}组", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
        Text(set.displayValue(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, contentDescription = "调整训练组") }
        IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, contentDescription = "删除训练组", tint = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun EditSetDialog(
    set: SessionSetView,
    exercise: Exercise,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var weight by remember(set.id) { mutableStateOf(set.weightKg?.toPlainString().orEmpty()) }
    var reps by remember(set.id) { mutableStateOf(set.reps?.toString().orEmpty()) }
    var durationMinutes by remember(set.id) { mutableStateOf(set.durationSec?.let { (it / 60.0).toString() }.orEmpty()) }
    var distanceKm by remember(set.id) { mutableStateOf(set.distanceKm?.toPlainString().orEmpty()) }
    val inputSpec = ExerciseInputSpec.forTrackingType(exercise.trackingType)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("调整第 ${set.setNo ?: ""} 组") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                inputSpec.fields.forEach { field ->
                    when (field) {
                        ExerciseInputField.WEIGHT_KG -> OutlinedTextField(weight, { weight = it }, label = { Text("重量 kg") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        ExerciseInputField.REPS -> OutlinedTextField(reps, { reps = it }, label = { Text("次数") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        ExerciseInputField.DURATION_MINUTES -> OutlinedTextField(durationMinutes, { durationMinutes = it }, label = { Text("时长 分钟") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        ExerciseInputField.DISTANCE_KM -> OutlinedTextField(distanceKm, { distanceKm = it }, label = { Text("距离 km") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(weight, reps, durationMinutes, distanceKm) }) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

private fun formatRest(seconds: Int): String = String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)

internal fun elapsedWorkoutSeconds(startedAt: String?, nowMillis: Long): Long {
    val started = startedAt?.let { raw ->
        listOf(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
        ).asSequence()
            .mapNotNull { formatter -> runCatching { LocalDateTime.parse(raw, formatter) }.getOrNull() }
            .firstOrNull()
    } ?: return 0
    val now = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), ZoneId.systemDefault())
    return Duration.between(started, now).seconds.coerceAtLeast(0)
}

internal fun formatWorkoutDuration(seconds: Long): String {
    val safeSeconds = seconds.coerceAtLeast(0)
    val hours = safeSeconds / 3600
    val minutes = (safeSeconds % 3600) / 60
    val remainingSeconds = safeSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, remainingSeconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, remainingSeconds)
    }
}

private fun LazyListScope.myPlansSection(state: FitnessState, onManagePlan: () -> Unit) {
    item { SectionTitle("我的训练计划") }
    val active = state.activePlan
    val others = state.plans.filter { it.id != active?.id }
    if (active == null && others.isEmpty()) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("还没有训练计划", fontWeight = FontWeight.SemiBold)
                    Text(
                        "制定一个属于自己的训练计划，然后在训练页按计划开始训练。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onManagePlan, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Add, null)
                        Spacer(Modifier.width(6.dp))
                        Text("去制定计划")
                    }
                }
            }
        }
        return
    }
    active?.let { plan ->
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(plan.name, fontWeight = FontWeight.SemiBold)
                        Text(
                            "每周 ${plan.frequencyPerWeek ?: 0} 次  ·  当前第 ${plan.currentDayNo ?: 1} / ${plan.days.size} 天",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilterChip(selected = true, onClick = {}, label = { Text("当前使用") })
                }
            }
        }
        items(plan.days, key = { it.id }) { day ->
            val isCurrent = day.dayNo == (plan.currentDayNo ?: 1)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (isCurrent) appSoftGreen() else MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(day.name ?: "第 ${day.dayNo} 天", fontWeight = FontWeight.SemiBold)
                        if (isCurrent) {
                            Text("今日", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (day.items.isEmpty()) {
                        Text("还没有安排动作", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        day.items.forEach { planItem ->
                            Text(
                                "${planItem.exerciseName ?: "动作"}  ·  ${planItem.sets ?: 0} 组 × ${planItem.repsTarget ?: 0}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
    others.forEach { plan ->
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(plan.name, fontWeight = FontWeight.SemiBold)
                        Text("每周 ${plan.frequencyPerWeek ?: 0} 次", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("未启用", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    item {
        OutlinedButton(onClick = onManagePlan, modifier = Modifier.fillMaxWidth()) {
            Text("管理训练计划")
        }
    }
}
