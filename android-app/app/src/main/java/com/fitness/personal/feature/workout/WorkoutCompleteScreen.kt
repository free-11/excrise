package com.fitness.personal.feature.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitness.personal.FitnessState
import com.fitness.personal.core.model.SessionSetView
import com.fitness.personal.core.model.displayValue
import com.fitness.personal.core.ui.BodyMuscleChart
import com.fitness.personal.core.ui.EmptyText
import com.fitness.personal.core.ui.appLeaf
import com.fitness.personal.core.ui.MetricCard
import com.fitness.personal.core.ui.Numbers
import com.fitness.personal.core.ui.SectionTitle
import com.fitness.personal.core.share.WorkoutPosterGenerator
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun WorkoutCompleteScreen(state: FitnessState, onDone: () -> Unit) {
    val detail = state.finishedWorkout ?: return
    val context = LocalContext.current
    val nickname = state.user?.nickname?.ifBlank { "训练者" } ?: "训练者"
    val exerciseGroups = detail.sets.orEmpty().groupBy { it.exerciseName?.ifBlank { "动作" } ?: "动作" }.entries.toList()
    val scope = rememberCoroutineScope()
    var posterBusy by remember { mutableStateOf(false) }
    val generatePoster: (Boolean) -> Unit = { shareAfterSave ->
        if (!posterBusy) {
            posterBusy = true
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) { WorkoutPosterGenerator.save(context, detail, nickname) }
                }.onSuccess { uri ->
                    if (shareAfterSave) {
                        runCatching { WorkoutPosterGenerator.share(context, uri) }
                            .onFailure { Toast.makeText(context, "没有可用的分享应用", Toast.LENGTH_SHORT).show() }
                    } else {
                        Toast.makeText(context, "训练海报已保存到相册", Toast.LENGTH_SHORT).show()
                    }
                }.onFailure {
                    val message = if (shareAfterSave) "生成海报失败" else "保存海报失败"
                    Toast.makeText(context, it.message ?: message, Toast.LENGTH_SHORT).show()
                }
                posterBusy = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = appLeaf())) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = .18f), contentColor = Color.White) {
                        Text(nickname.firstOrNull()?.toString() ?: "训", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, null, tint = Color.White)
                            Text(
                                detail.note?.takeIf { it.isNotBlank() }?.let { "训练完成 · $it" } ?: "训练完成",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Text("${nickname} 的本次训练总结", color = Color.White.copy(alpha = .86f))
                        Text(detail.startedAt?.replace("T", " ")?.take(16) ?: "本次训练", color = Color.White.copy(alpha = .75f))
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard("消耗热量", "${detail.calories ?: 0} kcal", Modifier.weight(1f))
                    MetricCard("训练时长", "${detail.durationMin ?: 0} 分钟", Modifier.weight(1f))
                }
                MetricCard("完成组数", "${detail.totalSets ?: 0} 组", Modifier.fillMaxWidth())
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                androidx.compose.material3.OutlinedButton(
                    onClick = { generatePoster(false) },
                    enabled = !posterBusy,
                    modifier = Modifier.weight(1f)
                ) {
                    if (posterBusy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Outlined.SaveAlt, null)
                    Text("保存海报", modifier = Modifier.padding(start = 6.dp))
                }
                Button(
                    onClick = { generatePoster(true) },
                    enabled = !posterBusy,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Share, null)
                    Text("分享海报", modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
        item { SectionTitle("锻炼部位") }
        item {
            val primaryMuscles = detail.primaryMuscles?.takeIf { it.isNotEmpty() } ?: detail.muscles
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                BodyMuscleChart(
                    primaryMuscles = primaryMuscles,
                    secondaryMuscles = detail.secondaryMuscles,
                    muscleStats = detail.muscleStats,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        item { SectionTitle("对应动作") }
        if (exerciseGroups.isEmpty()) item { EmptyText("本次没有记录动作") }
        else items(exerciseGroups, key = { it.key }) { (exerciseName, sets) -> ExerciseSummaryCard(exerciseName, sets) }
        item { Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("返回训练") } }
    }
}

@Composable
private fun ExerciseSummaryCard(name: String, sets: List<SessionSetView>) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(name, fontWeight = FontWeight.SemiBold)
            Text("${sets.size} 组", color = appLeaf(), style = MaterialTheme.typography.bodySmall.merge(Numbers))
            Text(sets.joinToString(" · ") { it.displayValue() }, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall.merge(Numbers))
        }
    }
}

