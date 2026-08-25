package com.fitness.personal.core.ui

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.core.graphics.PathParser

internal enum class AnatomicalSide { FRONT, BACK }

internal data class AnatomicalPalette(
    val idleFill: Int = 0xFFF4F5F1.toInt(),
    val idleEdge: Int = 0xFFAFB7AC.toInt(),
    val primaryFill: Int = 0xFFF47F9D.toInt(),
    val primaryEdge: Int = 0xFFD85C7E.toInt(),
    val secondaryFill: Int = 0xFFA49DE2.toInt(),
    val secondaryEdge: Int = 0xFF8178C9.toInt(),
    val bothFill: Int = 0xFFE2703A.toInt(),
    val bothEdge: Int = 0xFFB9512C.toInt()
)

private data class ParsedRegion(val slug: String, val paths: List<Path>)

private data class ParsedFigure(
    val head: Path,
    val outline: Path,
    val regions: List<ParsedRegion>,
    val sourceBounds: RectF
)

private object ParsedAnatomicalBody {
    val front: ParsedFigure by lazy {
        parseFigure(
            regions = AnatomicalBodyData.front,
            head = AnatomicalBodyData.FRONT_HEAD,
            outline = AnatomicalBodyData.FRONT_OUTLINE,
            left = 0f
        )
    }

    val back: ParsedFigure by lazy {
        parseFigure(
            regions = AnatomicalBodyData.back,
            head = AnatomicalBodyData.BACK_HEAD,
            outline = AnatomicalBodyData.BACK_OUTLINE,
            left = AnatomicalBodyData.BACK_VIEWBOX_LEFT
        )
    }

    private fun parseFigure(
        regions: List<AnatomicalRegion>,
        head: String,
        outline: String,
        left: Float
    ): ParsedFigure = ParsedFigure(
        head = parsePath(head),
        outline = parsePath(outline),
        regions = regions.map { region ->
            ParsedRegion(region.slug, region.paths.map(::parsePath))
        },
        sourceBounds = RectF(
            left,
            0f,
            left + AnatomicalBodyData.VIEWBOX_WIDTH,
            AnatomicalBodyData.VIEWBOX_HEIGHT
        )
    )

    private fun parsePath(data: String): Path =
        requireNotNull(PathParser.createPathFromPathData(data)) { "Invalid anatomical SVG path" }
}

internal fun drawAnatomicalFigure(
    canvas: Canvas,
    side: AnatomicalSide,
    primaryKeys: Set<String>,
    secondaryKeys: Set<String>,
    target: RectF,
    palette: AnatomicalPalette = AnatomicalPalette()
) {
    val figure = when (side) {
        AnatomicalSide.FRONT -> ParsedAnatomicalBody.front
        AnatomicalSide.BACK -> ParsedAnatomicalBody.back
    }
    val matrix = Matrix().apply {
        setRectToRect(figure.sourceBounds, target, Matrix.ScaleToFit.CENTER)
    }
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    canvas.save()
    canvas.concat(matrix)

    fill.color = palette.idleFill
    edge.color = palette.idleEdge
    canvas.drawPath(figure.head, fill)
    canvas.drawPath(figure.head, edge)

    figure.regions.forEach { region ->
        val keys = muscleKeysForAnatomicalSlug(region.slug)
        val isPrimary = keys.any(primaryKeys::contains)
        val isSecondary = keys.any(secondaryKeys::contains)
        when {
            isPrimary && isSecondary -> {
                fill.color = palette.bothFill
                edge.color = palette.bothEdge
            }
            isPrimary -> {
                fill.color = palette.primaryFill
                edge.color = palette.primaryEdge
            }
            isSecondary -> {
                fill.color = palette.secondaryFill
                edge.color = palette.secondaryEdge
            }
            else -> {
                fill.color = palette.idleFill
                edge.color = palette.idleEdge
            }
        }
        region.paths.forEach { path ->
            canvas.drawPath(path, fill)
            canvas.drawPath(path, edge)
        }
    }

    edge.color = palette.idleEdge
    edge.strokeWidth = 3f
    canvas.drawPath(figure.outline, edge)
    canvas.restore()
}
