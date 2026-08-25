package com.fitness.personal.feature.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.personal.FitnessState
import com.fitness.personal.FitnessViewModel
import com.fitness.personal.core.model.CalendarMonthSummary
import com.fitness.personal.core.model.DailyCalories
import com.fitness.personal.core.model.SessionDetail
import com.fitness.personal.core.model.calendarDaysForMonth
import com.fitness.personal.core.model.calendarMonthSummary
import com.fitness.personal.core.model.calendarRowCount
import com.fitness.personal.core.model.displayMetric
import com.fitness.personal.core.model.displayValue
import com.fitness.personal.core.ui.appInk
import com.fitness.personal.core.ui.appLeaf
import com.fitness.personal.core.ui.Numbers
import com.fitness.personal.core.ui.SectionTitle
import java.text.DecimalFormat
import java.util.Calendar

@Composable
internal fun StatsScreen(state: FitnessState, vm: FitnessViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("统计", style = MaterialTheme.typography.titleLarge)
            Text("从训练趋势里找到下一步", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { SectionTitle("训练日历") }
        item { TrainingCalendar(state, vm) }
    }
}

@Composable
private fun ChartCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { content() }
    }
}

@Composable
private fun TrainingCalendar(state: FitnessState, vm: FitnessViewModel) {
    val now = remember { Calendar.getInstance() }
    var year by rememberSaveable { mutableIntStateOf(now.get(Calendar.YEAR)) }
    var month by rememberSaveable { mutableIntStateOf(now.get(Calendar.MONTH) + 1) }
    var selected by remember { mutableStateOf<DailyCalories?>(null) }
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val calendarCellHeight = (104f * fontScale).dp
    val firstDay = remember(year, month) { Calendar.getInstance().apply { set(year, month - 1, 1) } }
    val daysInMonth = remember(firstDay) { firstDay.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val firstOffset = remember(firstDay) { (firstDay.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7 }
    val rowCount = calendarRowCount(firstOffset, daysInMonth)
    val dayData = remember(year, month, state.calendar) { calendarDaysForMonth(state.calendar, year, month) }
    val monthSummary = remember(year, month, state.calendar) { calendarMonthSummary(state.calendar, year, month) }

    LaunchedEffect(year, month) { vm.loadCalendar(year, month) }

    fun switchMonth(delta: Int) {
        var nextYear = year
        var nextMonth = month + delta
        if (nextMonth < 1) { nextMonth = 12; nextYear-- }
        if (nextMonth > 12) { nextMonth = 1; nextYear++ }
        year = nextYear
        month = nextMonth
        selected = null
    }

    ChartCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { switchMonth(-1) }) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "上个月") }
            Text(
                "$year 年 $month 月",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge.merge(Numbers)
            )
            IconButton(onClick = { switchMonth(1) }) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "下个月") }
        }

        MonthStatusBanner(monthSummary)
        MonthSummaryRow(monthSummary)

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日").forEach { weekday ->
                Text(
                    weekday,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        for (row in 0 until rowCount) {
            Row(modifier = Modifier.fillMaxWidth().height(calendarCellHeight)) {
                for (column in 0 until 7) {
                    val day = row * 7 + column - firstOffset + 1
                    Box(modifier = Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        if (day in 1..daysInMonth) {
                            val data = dayData[day]
                            CalendarDayCell(
                                year = year,
                                month = month,
                                day = day,
                                data = data,
                                isToday = year == now.get(Calendar.YEAR) &&
                                    month == now.get(Calendar.MONTH) + 1 &&
                                    day == now.get(Calendar.DAY_OF_MONTH),
                                onClick = { selected = data }
                            )
                        }
                    }
                }
            }
        }
    }

    selected?.let { data ->
        var daySessions by remember(data.date) { mutableStateOf<List<SessionDetail>?>(null) }
        var dayError by remember(data.date) { mutableStateOf<String?>(null) }
        LaunchedEffect(data.date) {
            daySessions = null
            dayError = null
            vm.loadDaySessions(
                date = data.date,
                onResult = { daySessions = it },
                onFailure = { dayError = "当天训练详情加载失败，请重试" }
            )
        }
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("${data.date} 训练详情") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        data.trainingNames.orEmpty()
                            .map(String::trim)
                            .filter(String::isNotEmpty)
                            .joinToString("、")
                            .ifBlank { "训练" }
                    )
                    Text("训练时长 ${data.durationMin ?: 0} 分钟 · 消耗 ${data.calories ?: 0} 千卡")
                    if (dayError != null) {
                        Text(dayError!!, color = MaterialTheme.colorScheme.error)
                    } else if (daySessions == null) {
                        Text("加载中…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else if (daySessions.orEmpty().isEmpty()) {
                        Text("当日无训练记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("当天训练记录", fontWeight = FontWeight.SemiBold)
                        daySessions.orEmpty().forEach { DaySessionDetailCard(it) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("知道了") } }
        )
    }
}

@Composable
private fun DaySessionDetailCard(session: SessionDetail) {
    val sessionName = session.note?.trim()?.takeIf(String::isNotEmpty)
        ?: session.sets.orEmpty().firstOrNull()?.exerciseName?.trim()?.takeIf(String::isNotEmpty)
        ?: "训练记录"
    val exerciseGroups = session.sets.orEmpty()
        .groupBy { it.exerciseName?.trim().orEmpty().ifBlank { "动作" } }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(sessionName, fontWeight = FontWeight.SemiBold)
            Text(
                "${session.startedAt?.replace("T", " ")?.take(16) ?: "训练记录"} · ${session.durationMin ?: 0} 分钟 · ${session.totalSets ?: 0} 组",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall.merge(Numbers)
            )
            Text(
                "消耗 ${session.calories ?: 0} 千卡 · ${session.displayMetric()}",
                color = appLeaf(),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall.merge(Numbers)
            )
            exerciseGroups.forEach { (exerciseName, sets) ->
                Text(exerciseName, fontWeight = FontWeight.Medium)
                Text(
                    sets.sortedBy { it.setNo ?: Int.MAX_VALUE }
                        .joinToString(" · ") { it.displayValue() },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall.merge(Numbers)
                )
            }
        }
    }
}

@Composable
private fun MonthStatusBanner(summary: CalendarMonthSummary) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFF4F5F3)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.LocalFireDepartment,
                contentDescription = null,
                tint = if (summary.trainingDays > 0) Color(0xFFFF8A00) else MaterialTheme.colorScheme.outline
            )
            Text(
                if (summary.trainingDays > 0) "本月已训练 ${summary.trainingDays} 天" else "本月尚未训练",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MonthSummaryRow(summary: CalendarMonthSummary) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        MonthSummaryMetric(
            icon = Icons.Outlined.FitnessCenter,
            value = "${summary.trainingDays}天",
            description = "本月训练天数",
            background = Color(0xFFECE9FF),
            foreground = Color(0xFF695AD9),
            modifier = Modifier.weight(1f)
        )
        MonthSummaryMetric(
            icon = Icons.Outlined.Schedule,
            value = "${DecimalFormat("#,##0").format(summary.totalMinutes)}分钟",
            description = "本月训练时长",
            background = Color(0xFFDDF2FF),
            foreground = Color(0xFF0788D7),
            modifier = Modifier.weight(1f)
        )
        MonthSummaryMetric(
            icon = Icons.Outlined.LocalFireDepartment,
            value = "${DecimalFormat("#,##0").format(summary.totalCalories)}千卡",
            description = "本月消耗热量",
            background = Color(0xFFFFF1DC),
            foreground = Color(0xFFFF8500),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MonthSummaryMetric(
    icon: ImageVector,
    value: String,
    description: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.heightIn(min = 58.dp).semantics { contentDescription = "$description，$value" },
        shape = RoundedCornerShape(8.dp),
        color = background,
        contentColor = foreground
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
            Text(
                value,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = appInk(),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                style = Numbers
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    year: Int,
    month: Int,
    day: Int,
    data: DailyCalories?,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val calories = data?.calories ?: 0
    val minutes = data?.durationMin ?: 0
    val trainingName = data?.trainingNames.orEmpty()
        .firstOrNull()
        ?.trim()
        ?.takeIf(String::isNotEmpty)
        ?: "训练"
    val description = if (data == null) {
        "$year 年 $month 月 $day 日，无训练"
    } else {
        "$year 年 $month 月 $day 日，$calories 千卡，$minutes 分钟，$trainingName，点击查看详情"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 1.dp, vertical = 2.dp)
            .semantics { contentDescription = description }
            .clickable(enabled = data != null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(25.dp)
                .clip(CircleShape)
                .background(if (isToday) appLeaf() else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "$day",
                color = if (isToday) Color.White else appInk(),
                style = MaterialTheme.typography.bodySmall.merge(Numbers),
                fontWeight = FontWeight.SemiBold
            )
        }
        if (data != null) {
            CalendarDayTag("${calories}千卡", Color(0xFFFFF1DC), Color(0xFFFF8500))
            CalendarDayTag("${minutes}分钟", Color(0xFFDDF2FF), Color(0xFF0788D7))
            CalendarDayTag(trainingName, Color(0xFFECE9FF), Color(0xFF695AD9))
        }
    }
}

@Composable
private fun CalendarDayTag(text: String, background: Color, foreground: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 19.dp),
        shape = RoundedCornerShape(4.dp),
        color = background,
        contentColor = foreground
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                modifier = Modifier.padding(horizontal = 2.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                style = Numbers
            )
        }
    }
}
