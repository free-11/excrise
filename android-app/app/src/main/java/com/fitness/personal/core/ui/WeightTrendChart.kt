package com.fitness.personal.core.ui

import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import com.fitness.personal.core.model.WeightTrendPoint

@Composable
internal fun WeightTrendChart(
    points: List<WeightTrendPoint>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("体重趋势", fontWeight = FontWeight.SemiBold)
                points.lastOrNull()?.let { latest ->
                    Text(
                        "最新 ${latest.weightKg.stripTrailingZeros().toPlainString()} kg",
                        color = appLeaf(),
                        style = MaterialTheme.typography.bodySmall.merge(Numbers)
                    )
                }
            }
            when {
                points.isEmpty() -> Text("记录体重后显示趋势", color = MaterialTheme.colorScheme.onSurfaceVariant)
                points.size == 1 -> Text("再记录一次体重即可看到变化曲线", color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> WeightTrendPlot(points, Modifier.fillMaxWidth().height(210.dp))
            }
        }
    }
}

@Composable
private fun WeightTrendPlot(points: List<WeightTrendPoint>, modifier: Modifier) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val lineColor = appLeaf()
    val description = buildString {
        append("体重变化曲线，从 ")
        append(points.first().date)
        append(" ")
        append(points.first().weightKg.stripTrailingZeros().toPlainString())
        append(" 千克到 ")
        append(points.last().date)
        append(" ")
        append(points.last().weightKg.stripTrailingZeros().toPlainString())
        append(" 千克")
    }

    Canvas(
        modifier = modifier.semantics { contentDescription = description }
    ) {
        val left = 44.dp.toPx()
        val right = 10.dp.toPx()
        val top = 12.dp.toPx()
        val bottom = 26.dp.toPx()
        val plotWidth = (size.width - left - right).coerceAtLeast(1f)
        val plotHeight = (size.height - top - bottom).coerceAtLeast(1f)
        val values = points.map { it.weightKg.toFloat() }
        val rawMin = values.minOrNull() ?: 0f
        val rawMax = values.maxOrNull() ?: 1f
        val rawRange = (rawMax - rawMin).coerceAtLeast(0.1f)
        val padding = (rawRange * 0.12f).coerceAtLeast(0.5f)
        val minValue = rawMin - padding
        val maxValue = rawMax + padding
        val valueRange = (maxValue - minValue).coerceAtLeast(0.1f)
        val labelPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = labelColor.toArgb()
            textSize = 11.dp.toPx()
        }

        for (index in 0..4) {
            val fraction = index / 4f
            val y = top + plotHeight * fraction
            drawLine(
                color = gridColor.copy(alpha = 0.42f),
                start = Offset(left, y),
                end = Offset(size.width - right, y),
                strokeWidth = 1.dp.toPx()
            )
            drawIntoCanvas { canvas ->
                labelPaint.textAlign = AndroidPaint.Align.LEFT
                canvas.nativeCanvas.drawText(
                    formatWeight(maxValue - valueRange * fraction),
                    0f,
                    y + labelPaint.textSize / 3f,
                    labelPaint
                )
            }
        }

        val path = Path()
        val coordinates = points.mapIndexed { index, point ->
            val x = if (points.size == 1) {
                left + plotWidth / 2f
            } else {
                left + plotWidth * index / (points.size - 1).toFloat()
            }
            val normalized = (point.weightKg.toFloat() - minValue) / valueRange
            val y = top + plotHeight * (1f - normalized)
            Offset(x, y)
        }
        coordinates.forEachIndexed { index, point ->
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx()))
        coordinates.forEach { point ->
            drawCircle(lineColor, radius = 4.dp.toPx(), center = point)
        }

        drawIntoCanvas { canvas ->
            labelPaint.textSize = 10.dp.toPx()
            labelPaint.textAlign = AndroidPaint.Align.LEFT
            canvas.nativeCanvas.drawText(shortDate(points.first().date), left, size.height - 4.dp.toPx(), labelPaint)
            labelPaint.textAlign = AndroidPaint.Align.RIGHT
            canvas.nativeCanvas.drawText(shortDate(points.last().date), size.width - right, size.height - 4.dp.toPx(), labelPaint)
        }
    }
}

private fun formatWeight(value: Float): String = String.format(Locale.US, "%.1f", value)

private fun shortDate(date: String): String = date.takeLast(5)
