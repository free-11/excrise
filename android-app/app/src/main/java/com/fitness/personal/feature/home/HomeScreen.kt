package com.fitness.personal.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitness.personal.FitnessState
import com.fitness.personal.FitnessViewModel
import com.fitness.personal.core.model.SessionDetail
import com.fitness.personal.core.steps.StepStatus
import com.fitness.personal.core.steps.StepSource
import com.fitness.personal.core.steps.totalTodayCalories
import com.fitness.personal.core.ui.EmptyText
import com.fitness.personal.core.ui.appInk
import com.fitness.personal.core.ui.appLeaf
import com.fitness.personal.core.ui.MetricCard
import com.fitness.personal.core.ui.Numbers
import com.fitness.personal.core.ui.SectionTitle
import com.fitness.personal.core.ui.SessionRow
import com.fitness.personal.core.ui.pretty

@Composable
internal fun HomeScreen(
    state: FitnessState,
    vm: FitnessViewModel,
    onRequestStepPermission: () -> Unit,
    onRequestHealthConnectPermission: () -> Unit,
    onManagePlan: () -> Unit
) {
    val overview = state.overview
    val dashboard = state.dashboard
    val todayCalories = totalTodayCalories(
        dashboard?.todayCalories,
        state.todaySteps ?: 0,
        dashboard?.weightKg
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("你好，${state.user?.nickname?.ifBlank { "训练者" } ?: "训练者"}", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = appLeaf()), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("今日状态", color = Color.White.copy(alpha = .78f), style = MaterialTheme.typography.labelLarge)
                    Text("$todayCalories kcal", color = Color.White, style = MaterialTheme.typography.displaySmall.merge(Numbers))
                    Text(
                        "今日消耗热量  ·  体重 ${dashboard?.weightKg?.pretty() ?: "--"} kg",
                        color = Color.White.copy(alpha = .9f),
                        style = MaterialTheme.typography.bodyMedium.merge(Numbers)
                    )
                    Text(
                        "累计训练 ${overview?.totalSessions ?: 0} 次  ·  本周 ${overview?.weekSessions ?: 0} 次",
                        color = Color.White.copy(alpha = .9f),
                        style = MaterialTheme.typography.bodyMedium.merge(Numbers)
                    )
                }
            }
        }
        item {
            when (state.stepStatus) {
                StepStatus.NEEDS_PERMISSION -> Button(onClick = onRequestStepPermission, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.AutoMirrored.Outlined.DirectionsRun, null)
                    Text("允许读取步数", modifier = Modifier.padding(start = 8.dp))
                }
                StepStatus.SENSOR_UNAVAILABLE -> EmptyText("当前设备不支持计步传感器")
                else -> Unit
            }
        }
        if (
            state.vivoHealthAuthorizationRequired ||
            (state.healthConnectAvailable &&
                !state.healthConnectPermissionGranted &&
                state.stepSource != StepSource.VIVO_HEALTH)
        ) {
            item {
                OutlinedButton(
                    onClick = onRequestHealthConnectPermission,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("\u8bfb\u53d6\u7cfb\u7edf\u6b65\u6570")
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard("训练容量", "${overview?.totalVolume?.pretty() ?: "0"} kg", Modifier.weight(1f))
                    MetricCard("训练时长", "${overview?.totalDurationMin ?: 0} 分钟", Modifier.weight(1f))
                }
                MetricCard("今日步数", state.todaySteps?.toString() ?: "--", Modifier.fillMaxWidth())
            }
        }
        item { SectionTitle("当前计划") }
        item {
            val plan = state.activePlan
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(plan?.name ?: "还没有启用计划", style = MaterialTheme.typography.titleMedium)
                    Text(
                        plan?.let { "每周 ${it.frequencyPerWeek ?: 0} 次  ·  今天是第 ${it.currentDayNo ?: 1} 天" }
                            ?: "建立计划后，训练会自动从今天开始",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val todayDay = plan?.days?.firstOrNull { it.dayNo == (plan.currentDayNo ?: 1) } ?: plan?.days?.firstOrNull()
                    todayDay?.items?.take(3)?.forEach { item ->
                        Text(
                            "${item.exerciseName ?: "动作"}  ·  ${item.sets ?: 0} 组 × ${item.repsTarget ?: 0} 次",
                            style = MaterialTheme.typography.bodySmall,
                            color = appInk()
                        )
                    }
                    OutlinedButton(onClick = onManagePlan, modifier = Modifier.fillMaxWidth()) { Text("管理训练计划") }
                }
            }
        }
        item { SectionTitle("最近训练") }
        if (state.history.isEmpty()) item { EmptyText("还没有训练记录") }
        items(state.history.take(5), key = { it.id }) { session: SessionDetail -> SessionRow(session) }
    }
}
