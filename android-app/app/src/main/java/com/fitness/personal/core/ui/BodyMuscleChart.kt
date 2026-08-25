package com.fitness.personal.core.ui

import android.graphics.Canvas as AndroidCanvas
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fitness.personal.core.model.MuscleChartEntry
import com.fitness.personal.core.model.MuscleRole
import com.fitness.personal.core.model.SessionMuscleStat
import com.fitness.personal.core.model.buildMuscleChartEntries
import com.fitness.personal.core.model.splitMuscleNames

internal val MuscleAccent = Color(0xFFF47F9D)
internal val MuscleAccentEdge = Color(0xFFD85C7E)
internal val MuscleSecondaryAccent = Color(0xFFA49DE2)
internal val MuscleSecondaryEdge = Color(0xFF8178C9)
internal val MuscleBothAccent = Color(0xFFE2703A)
internal val MuscleBothEdge = Color(0xFFB9512C)

internal data class MuscleZone(
    val key: String,
    val names: List<String>,
    val frontSlugs: Set<String> = emptySet(),
    val backSlugs: Set<String> = emptySet()
)

internal val MuscleZones: List<MuscleZone> = listOf(
    MuscleZone(
        key = "shoulder",
        names = listOf("肩", "肩膀", "肩部", "三角肌"),
        frontSlugs = setOf("deltoids"),
        backSlugs = setOf("deltoids")
    ),
    MuscleZone(
        key = "chest",
        names = listOf("胸", "胸部", "胸肌"),
        frontSlugs = setOf("chest")
    ),
    MuscleZone(
        key = "arm",
        names = listOf("臂", "手臂", "上臂", "肱二头肌", "肱三头肌"),
        frontSlugs = setOf("biceps", "triceps"),
        backSlugs = setOf("triceps")
    ),
    MuscleZone(
        key = "forearm",
        names = listOf("前臂", "小臂"),
        frontSlugs = setOf("forearm"),
        backSlugs = setOf("forearm")
    ),
    MuscleZone(
        key = "core",
        names = listOf("核心", "腹部", "腹肌", "腰腹"),
        frontSlugs = setOf("abs", "obliques"),
        backSlugs = setOf("lower-back")
    ),
    MuscleZone(
        key = "back",
        names = listOf("背", "背部", "背阔肌", "斜方肌", "下背"),
        backSlugs = setOf("trapezius", "upper-back", "lower-back")
    ),
    MuscleZone(
        key = "glute",
        names = listOf("臀", "臀部", "臀肌"),
        backSlugs = setOf("gluteal")
    ),
    MuscleZone(
        key = "leg",
        names = listOf("腿", "腿部", "大腿", "股四头肌", "腘绳肌", "内收肌"),
        frontSlugs = setOf("quadriceps", "adductors"),
        backSlugs = setOf("hamstring", "adductors")
    ),
    MuscleZone(
        key = "calf",
        names = listOf("小腿", "腓肠肌"),
        frontSlugs = setOf("calves", "tibialis"),
        backSlugs = setOf("calves")
    )
)

internal fun muscleKeysForAnatomicalSlug(slug: String): Set<String> =
    MuscleZones.filter { slug in it.frontSlugs || slug in it.backSlugs }.mapTo(mutableSetOf()) { it.key }

internal fun hitMuscleKeys(muscles: List<String>?): Set<String> {
    val list = splitMuscleNames(muscles)
    if (list.isEmpty()) return emptySet()
    if (list.any { it == "全身" || it == "全身性" }) return MuscleZones.map { it.key }.toSet()
    val hit = mutableSetOf<String>()
    list.forEach { muscle ->
        val exact = MuscleZones.filter { zone -> zone.names.any { it == muscle } }
        if (exact.isNotEmpty()) {
            exact.forEach { hit.add(it.key) }
        } else {
            MuscleZones.forEach { zone ->
                if (zone.names.any { name -> name.length >= 2 && muscle.contains(name) }) hit.add(zone.key)
            }
        }
    }
    return hit
}

private data class MuscleVisualState(
    val entries: List<MuscleChartEntry>,
    val primaryKeys: Set<String>,
    val secondaryKeys: Set<String>
) {
    val hitKeys: Set<String> get() = primaryKeys + secondaryKeys
}

private fun visualState(
    primaryMuscles: List<String>?,
    secondaryMuscles: List<String>?,
    muscleStats: List<SessionMuscleStat>?
): MuscleVisualState {
    val entries = buildMuscleChartEntries(muscleStats, primaryMuscles, secondaryMuscles)
    val primaryNames = entries
        .filter { it.role == MuscleRole.PRIMARY || it.role == MuscleRole.BOTH }
        .map { it.name }
    val secondaryNames = entries
        .filter { it.role == MuscleRole.SECONDARY || it.role == MuscleRole.BOTH }
        .map { it.name }
    return MuscleVisualState(entries, hitMuscleKeys(primaryNames), hitMuscleKeys(secondaryNames))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BodyMuscleChart(muscles: List<String>?, modifier: Modifier = Modifier) {
    BodyMuscleChart(
        primaryMuscles = muscles,
        secondaryMuscles = emptyList(),
        muscleStats = emptyList(),
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BodyMuscleChart(
    primaryMuscles: List<String>?,
    secondaryMuscles: List<String>?,
    muscleStats: List<SessionMuscleStat>?,
    modifier: Modifier = Modifier
) {
    val state = visualState(primaryMuscles, secondaryMuscles, muscleStats)
    Column(
        modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BodyFigure(AnatomicalSide.FRONT, state, "正面", Modifier.weight(1f))
            BodyFigure(AnatomicalSide.BACK, state, "背面", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            LegendDot(MuscleAccent, "主练")
            LegendDot(MuscleSecondaryAccent, "辅助")
            LegendDot(MuscleBothAccent, "主练+辅助")
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (state.entries.isEmpty()) {
                Text(
                    "未识别到训练部位",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                state.entries.forEach { entry -> MuscleEntryChip(entry) }
            }
        }
    }
}

@Composable
private fun BodyFigure(
    side: AnatomicalSide,
    state: MuscleVisualState,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(230.dp)
                .semantics {
                    val active = state.entries.joinToString("、") { it.name }
                    contentDescription = if (active.isBlank()) "$label，未识别到训练部位" else "$label，训练部位：$active"
                }
        ) {
            drawIntoCanvas { composeCanvas ->
                drawAnatomicalFigure(
                    canvas = composeCanvas.nativeCanvas,
                    side = side,
                    primaryKeys = state.primaryKeys,
                    secondaryKeys = state.secondaryKeys,
                    target = RectF(0f, 0f, size.width, size.height)
                )
            }
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MuscleEntryChip(entry: MuscleChartEntry) {
    val accent = when (entry.role) {
        MuscleRole.PRIMARY -> MuscleAccent
        MuscleRole.SECONDARY -> MuscleSecondaryAccent
        MuscleRole.BOTH -> MuscleBothAccent
    }
    val edge = when (entry.role) {
        MuscleRole.PRIMARY -> MuscleAccentEdge
        MuscleRole.SECONDARY -> MuscleSecondaryEdge
        MuscleRole.BOTH -> MuscleBothEdge
    }
    Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = .15f), contentColor = edge) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(Modifier.size(7.dp).background(accent, CircleShape))
            Text(text = "${entry.name} · ${entryLabel(entry)}", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun entryLabel(entry: MuscleChartEntry): String {
    val role = when (entry.role) {
        MuscleRole.PRIMARY -> "主练"
        MuscleRole.SECONDARY -> "辅助"
        MuscleRole.BOTH -> "主练+辅助"
    }
    return if (entry.totalSets > 0) "$role ${entry.totalSets}组" else role
}

internal fun drawBodyChartOn(
    canvas: AndroidCanvas,
    muscles: List<String>?,
    left: Float,
    top: Float,
    scale: Float
) {
    drawBodyChartOn(canvas, muscles, emptyList(), emptyList(), left, top, scale)
}

internal fun drawBodyChartOn(
    canvas: AndroidCanvas,
    primaryMuscles: List<String>?,
    secondaryMuscles: List<String>?,
    muscleStats: List<SessionMuscleStat>?,
    left: Float,
    top: Float,
    scale: Float
) {
    val state = visualState(primaryMuscles, secondaryMuscles, muscleStats)
    val figureHeight = 100f * scale
    val figureWidth = figureHeight / 2f
    val gap = 4f * scale
    drawAnatomicalFigure(
        canvas,
        AnatomicalSide.FRONT,
        state.primaryKeys,
        state.secondaryKeys,
        RectF(left, top, left + figureWidth, top + figureHeight)
    )
    drawAnatomicalFigure(
        canvas,
        AnatomicalSide.BACK,
        state.primaryKeys,
        state.secondaryKeys,
        RectF(left + figureWidth + gap, top, left + figureWidth * 2f + gap, top + figureHeight)
    )
}
