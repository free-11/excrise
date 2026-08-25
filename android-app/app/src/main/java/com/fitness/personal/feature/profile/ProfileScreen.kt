package com.fitness.personal.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.personal.FitnessState
import com.fitness.personal.FitnessViewModel
import com.fitness.personal.core.model.User
import com.fitness.personal.core.model.trendPoints
import com.fitness.personal.core.steps.totalTodayCalories
import com.fitness.personal.core.ui.Numbers
import com.fitness.personal.core.ui.SectionTitle
import com.fitness.personal.core.ui.WeightTrendChart
import com.fitness.personal.core.ui.pretty

@Composable
internal fun ProfileScreen(
    state: FitnessState,
    vm: FitnessViewModel,
    onManageExercises: () -> Unit,
    onManagePlan: () -> Unit,
    onShareApp: () -> Unit
) {
    val user = state.user
    var nickname by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var profileEditorOpen by remember { mutableStateOf(false) }
    val trendPoints = state.weights.trendPoints()
    val todayCalories = totalTodayCalories(
        state.dashboard?.todayCalories,
        state.todaySteps ?: 0,
        state.dashboard?.weightKg
    )
    LaunchedEffect(user) {
        nickname = user?.nickname.orEmpty()
        height = user?.heightCm?.pretty().orEmpty()
        goal = user?.targetGoal.orEmpty()
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("个人资料", style = MaterialTheme.typography.titleLarge)
            Text("这些信息只用于你的训练记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TodayMetricCard("今日步数", "${state.todaySteps ?: 0}", "步", Modifier.weight(1f))
                TodayMetricCard("今日锻炼时长", "${state.dashboard?.todayDurationMin ?: 0}", "分钟", Modifier.weight(1f))
                TodayMetricCard("今日总消耗", "$todayCalories", "千卡", Modifier.weight(1f))
            }
        }
        item { ProfileSummaryCard(user, onEdit = { profileEditorOpen = true }) }
        item { OutlinedButton(onClick = onManagePlan, modifier = Modifier.fillMaxWidth()) { Text("训练计划管理") } }
        item { OutlinedButton(onClick = onManageExercises, modifier = Modifier.fillMaxWidth()) { Text("动作库管理") } }
        item {
            OutlinedButton(onClick = onShareApp, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("\u5206\u4eab MyLife \u5e94\u7528")
            }
        }
        item { HorizontalDivider() }
        item { SectionTitle("体重趋势") }
        item { WeightTrendChart(trendPoints) }
        item { SectionTitle("体重记录") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(weight, { weight = it }, label = { Text("体重 kg") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { if (vm.addWeight(weight)) weight = "" }) { Text("添加") }
            }
        }
        items(state.weights, key = { it.id ?: it.hashCode().toLong() }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(14.dp)
            ) {
                Text(item.recordDate ?: "最近", modifier = Modifier.weight(1f))
                Text("${item.weightKg.pretty()} kg", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge.merge(Numbers))
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = vm::logout, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.AutoMirrored.Outlined.Logout, null)
                Spacer(Modifier.width(6.dp))
                Text("退出登录")
            }
        }
    }

    if (profileEditorOpen) {
        AlertDialog(
            onDismissRequest = { profileEditorOpen = false },
            title = { Text("编辑个人信息") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(nickname, { nickname = it }, label = { Text("昵称") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(height, { height = it }, label = { Text("身高 cm") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(goal, { goal = it }, label = { Text("训练目标") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (vm.updateProfile(nickname, height, goal)) profileEditorOpen = false
                }) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = { profileEditorOpen = false }) { Text("取消") } }
        )
    }
}

@Composable
private fun ProfileSummaryCard(user: User?, onEdit: () -> Unit) {
    val details = buildList {
        user?.heightCm?.let { add("身高 ${it.pretty()} cm") }
        user?.targetGoal?.takeIf { it.isNotBlank() }?.let { add("目标 $it") }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(user?.nickname?.takeIf { it.isNotBlank() } ?: "训练者", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    details.ifEmpty { listOf("还没有补充身高和训练目标") }.joinToString(" · "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            OutlinedButton(onClick = onEdit) {
                Icon(Icons.Outlined.Edit, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("个人信息")
            }
        }
    }
}

@Composable
private fun TodayMetricCard(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                style = Numbers
            )
            Text(unit, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
