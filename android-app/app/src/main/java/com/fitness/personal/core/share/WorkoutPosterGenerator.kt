package com.fitness.personal.core.share

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.fitness.personal.core.model.MuscleRole
import com.fitness.personal.core.model.SessionDetail
import com.fitness.personal.core.model.SessionSetView
import com.fitness.personal.core.model.displayValue
import com.fitness.personal.core.ui.drawBodyChartOn
import java.text.SimpleDateFormat
import java.text.DecimalFormat
import java.util.Date
import java.util.Locale

object WorkoutPosterGenerator {
    private val background = Color.rgb(248, 248, 255)
    private val surface = Color.rgb(255, 255, 255)
    private val ink = Color.rgb(35, 35, 63)
    private val muted = Color.rgb(137, 137, 160)
    private val divider = Color.rgb(232, 232, 242)
    private val brand = Color.rgb(63, 107, 75)
    private val blush = Color.rgb(246, 134, 163)
    private val lilac = Color.rgb(164, 157, 226)
    private val warm = Color.rgb(226, 112, 58)
    private val chip = Color.rgb(246, 246, 251)

    fun render(detail: SessionDetail, nickname: String): Bitmap {
        val brandName = textPaint(brand, 48f, Typeface.BOLD_ITALIC)
        val brandLabel = textPaint(ink, 34f, Typeface.BOLD)
        val title = textPaint(ink, 54f, Typeface.BOLD)
        val small = textPaint(muted, 30f)
        val metricLabel = textPaint(muted, 29f, Typeface.BOLD)
        val metricValue = textPaint(ink, 62f, Typeface.BOLD)
        val exerciseTitle = textPaint(ink, 42f, Typeface.BOLD)
        val setText = textPaint(muted, 30f)
        val tagText = textPaint(muted, 27f)
        val muscleEntries = posterMuscleEntries(detail)
        val muscleRows = posterMuscleDistributionRows(
            items = posterMuscleDistributionItems(detail),
            maxWidth = 904f,
            measureWidth = { label -> tagText.measureText(label) + 40f }
        )
        val layout = workoutPosterLayout(detail, muscleRows.size)
        val bitmap = Bitmap.createBitmap(layout.width, layout.height, Bitmap.Config.ARGB_8888)
        return try {
        val canvas = Canvas(bitmap)
        canvas.drawColor(background)

        canvas.drawText("MyLife", 56f, 86f, brandName)
        canvas.drawText("训练记录", 218f, 84f, brandLabel)
        drawLine(canvas, 56f, 132f, 1024f, 132f)

        val workoutTitle = posterWorkoutTitle(detail)
        canvas.drawText(fitText(workoutTitle, 690f, title), 56f, 226f, title)
        canvas.drawText(posterTimeRange(detail.startedAt, detail.endedAt), 56f, 294f, small)
        drawProfileBadge(canvas, nickname)

        val summaryCard = RectF(48f, 352f, 1032f, layout.summaryBottom)
        canvas.drawRoundRect(summaryCard, 52f, 52f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surface })

        drawMetric(
            canvas,
            "总容量（公斤）",
            DecimalFormat("#,##0.##").format(detail.totalVolume ?: 0),
            112f,
            446f,
            metricLabel,
            metricValue
        )
        drawMetric(canvas, "时长（分钟）", "${detail.durationMin ?: 0}", 112f, 650f, metricLabel, metricValue)
        drawMetric(canvas, "卡路里消耗（千卡）", "${detail.calories ?: 0}", 112f, 854f, metricLabel, metricValue)

        drawBodyChartOn(
            canvas,
            muscleEntries.filter { it.role != MuscleRole.SECONDARY }.map { it.name },
            muscleEntries.filter { it.role != MuscleRole.PRIMARY }.map { it.name },
            emptyList(),
            left = 582f,
            top = 406f,
            scale = 4.15f
        )
        val figureLabel = textPaint(muted, 23f, Typeface.BOLD)
        canvas.drawText("正面", 666f, 858f, figureLabel)
        canvas.drawText("背面", 890f, 858f, figureLabel)

        drawLine(canvas, 88f, 944f, 992f, 944f)
        canvas.drawText("肌群分布", 88f, 1000f, metricLabel)
        drawMuscleDistribution(canvas, muscleRows, tagText)

        val exerciseCount = layout.exerciseBlocks.size
        val setCount = detail.sets.orEmpty().size
        canvas.drawText(
            "共 $exerciseCount 个动作   $setCount 组",
            72f,
            layout.exerciseCountBaseline,
            textPaint(muted, 31f)
        )
        drawLine(canvas, 72f, layout.exerciseDividerY, 1008f, layout.exerciseDividerY)

        layout.exerciseBlocks.forEachIndexed { index, block ->
            drawExerciseBlock(
                canvas = canvas,
                block = block,
                index = index,
                exerciseTitle = exerciseTitle,
                setText = setText,
                tagText = tagText
            )
        }

        canvas.drawText(
            "MyLife · 每一次训练都值得记录",
            72f,
            layout.height - 42f,
            textPaint(muted, 25f)
        )
        bitmap
        } catch (error: Throwable) {
            bitmap.recycle()
            throw error
        }
    }

    fun save(context: Context, detail: SessionDetail, nickname: String): Uri {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            error("当前 Android 版本不支持无权限保存到相册")
        }
        val bitmap = render(detail, nickname)
        val resolver = context.contentResolver
        var uri: Uri? = null
        try {
            val fileName = "MyLife_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MyLife")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val outputUri = resolver.insert(collection, values) ?: error("无法创建相册文件")
            uri = outputUri
            resolver.openOutputStream(outputUri)?.use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) { "图片保存失败" }
            } ?: error("无法写入图片")
            check(
                resolver.update(
                    outputUri,
                    ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                    null,
                    null
                ) == 1
            ) { "无法完成相册文件保存" }
            return outputUri
        } catch (error: Throwable) {
            uri?.let { resolver.delete(it, null, null) }
            throw error
        } finally {
            bitmap.recycle()
        }
    }

    fun share(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "分享训练海报"))
    }

    private fun drawProfileBadge(canvas: Canvas, nickname: String) {
        val centerX = 932f
        val centerY = 220f
        canvas.drawCircle(centerX, centerY, 58f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(232, 239, 232) })
        val initial = nickname.trim().firstOrNull()?.toString() ?: "练"
        val initialPaint = textPaint(brand, 46f, Typeface.BOLD).apply { textAlign = Paint.Align.CENTER }
        val baseline = centerY - (initialPaint.ascent() + initialPaint.descent()) / 2f
        canvas.drawText(initial, centerX, baseline, initialPaint)

        val badge = RectF(846f, 282f, 1018f, 328f)
        canvas.drawRoundRect(badge, 23f, 23f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blush })
        val badgeText = textPaint(Color.WHITE, 24f, Typeface.BOLD).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText(fitText(nickname.ifBlank { "训练达人" }, 144f, badgeText), 932f, 313f, badgeText)
    }

    private fun drawMetric(
        canvas: Canvas,
        label: String,
        value: String,
        x: Float,
        y: Float,
        labelPaint: Paint,
        valuePaint: Paint
    ) {
        canvas.drawText(label, x, y, labelPaint)
        canvas.drawText(fitText(value, 390f, valuePaint), x, y + 82f, valuePaint)
    }

    private fun drawMuscleDistribution(
        canvas: Canvas,
        rows: List<List<PosterMuscleDistributionItem>>,
        paint: Paint
    ) {
        if (rows.isEmpty()) {
            canvas.drawText("暂无部位数据", 88f, 1060f, paint)
            return
        }

        rows.forEachIndexed { rowIndex, row ->
            var x = 88f
            val baseline = 1062f + rowIndex * POSTER_MUSCLE_DISTRIBUTION_ROW_HEIGHT
            row.forEach { item ->
                val text = fitText(item.label, 864f, paint)
                val itemWidth = (paint.measureText(text) + 40f).coerceAtMost(904f)
                val color = when (item.entry.role) {
                    MuscleRole.PRIMARY -> blush
                    MuscleRole.SECONDARY -> lilac
                    MuscleRole.BOTH -> warm
                }
                canvas.drawCircle(
                    x + 7f,
                    baseline - 9f,
                    7f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
                )
                canvas.drawText(text, x + 23f, baseline, paint)
                x += itemWidth
            }
        }
    }

    private fun drawExerciseBlock(
        canvas: Canvas,
        block: PosterExerciseBlock,
        index: Int,
        exerciseTitle: Paint,
        setText: Paint,
        tagText: Paint
    ) {
        val top = block.top
        val iconRect = RectF(72f, top + 28f, 202f, top + 158f)
        canvas.drawRoundRect(iconRect, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surface })
        canvas.drawRoundRect(iconRect, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = divider
            style = Paint.Style.STROKE
            strokeWidth = 2f
        })
        drawDumbbell(canvas, 137f, top + 93f, index)

        canvas.drawText(fitText(block.name, 748f, exerciseTitle), 238f, top + 72f, exerciseTitle)
        block.sets.forEachIndexed { setIndex, set ->
            val baseline = top + 130f + setIndex * 52f
            val value = fitText(set.displayValue(), 500f, setText)
            val valueWidth = setText.measureText(value)
            val valueRect = RectF(226f, baseline - 34f, 226f + valueWidth + 26f, baseline + 8f)
            canvas.drawRoundRect(valueRect, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = chip })
            canvas.drawText(value, 239f, baseline - 3f, setText)

            val tagLeft = valueRect.right + 14f
            val tag = fitText(setMuscleTag(set), (984f - tagLeft).coerceAtLeast(40f), tagText)
            val tagWidth = tagText.measureText(tag)
            val tagRect = RectF(tagLeft, baseline - 34f, tagLeft + tagWidth + 24f, baseline + 8f)
            canvas.drawRoundRect(tagRect, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = chip })
            canvas.drawText(tag, tagLeft + 12f, baseline - 4f, tagText)
        }
        drawLine(canvas, 72f, block.bottom + 12f, 1008f, block.bottom + 12f)
    }

    private fun drawDumbbell(canvas: Canvas, centerX: Float, centerY: Float, index: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (index % 3) {
                0 -> blush
                1 -> brand
                else -> lilac
            }
            strokeWidth = 9f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(centerX - 30f, centerY, centerX + 30f, centerY, paint)
        canvas.drawRoundRect(RectF(centerX - 42f, centerY - 22f, centerX - 29f, centerY + 22f), 5f, 5f, paint)
        canvas.drawRoundRect(RectF(centerX + 29f, centerY - 22f, centerX + 42f, centerY + 22f), 5f, 5f, paint)
    }

    private fun setMuscleTag(set: SessionSetView): String {
        val muscle = set.muscleGroup
            ?.split(Regex("[,，、/|]"))
            ?.map(String::trim)
            ?.firstOrNull(String::isNotEmpty)
        if (muscle != null) return muscle
        return when (set.trackingType) {
            "cardio", "duration" -> "有氧"
            "stretch" -> "拉伸"
            "reps" -> "次数"
            else -> "力量"
        }
    }

    private fun textPaint(color: Int, size: Float, style: Int = Typeface.NORMAL): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = Typeface.create("sans-serif", style)
        }

    private fun drawLine(canvas: Canvas, startX: Float, y: Float, endX: Float, endY: Float) {
        canvas.drawLine(startX, y, endX, endY, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = divider
            strokeWidth = 2f
        })
    }

    private fun fitText(text: String, maxWidth: Float, paint: Paint): String {
        if (paint.measureText(text) <= maxWidth) return text
        val suffix = "…"
        var result = text
        while (result.isNotEmpty() && paint.measureText(result + suffix) > maxWidth) {
            result = result.dropLast(1)
        }
        return result + suffix
    }
}
