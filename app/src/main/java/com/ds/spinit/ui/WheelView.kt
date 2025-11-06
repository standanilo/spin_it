package com.ds.spinit.ui


import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class WheelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pointerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var choices = listOf<String>()
    private var currentRotation = 0f

    private val colors = listOf(
        Color.parseColor("#FF6B9D"),
        Color.parseColor("#C44569"),
        Color.parseColor("#FFA07A"),
        Color.parseColor("#EE5A6F"),
        Color.parseColor("#F8B500"),
        Color.parseColor("#FDA085"),
        Color.parseColor("#F6D365"),
        Color.parseColor("#FFA62E")
    )

    init {
        textPaint.color = Color.WHITE
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = 44f
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        textPaint.setShadowLayer(4f, 0f, 2f, Color.parseColor("#40000000"))

        pointerPaint.color = Color.parseColor("#1A1A2E")
        pointerPaint.style = Paint.Style.FILL
        pointerPaint.setShadowLayer(8f, 0f, 4f, Color.parseColor("#80000000"))

        shadowPaint.color = Color.parseColor("#30000000")
        shadowPaint.style = Paint.Style.FILL
    }

    fun setChoices(newChoices: List<String>) {
        choices = newChoices
        invalidate()
    }

    override fun setRotation(degrees: Float) {
        currentRotation = degrees
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (choices.isEmpty()) {
            paint.color = Color.parseColor("#2D2D44")
            paint.style = Paint.Style.FILL
            val radius = min(width, height) / 2f - 60f

            canvas.drawCircle(width / 2f + 4f, height / 2f + 4f, radius, shadowPaint)
            canvas.drawCircle(width / 2f, height / 2f, radius, paint)

            paint.color = Color.parseColor("#3D3D54")
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f
            canvas.drawCircle(width / 2f, height / 2f, radius, paint)

            textPaint.color = Color.parseColor("#8F8FA8")
            textPaint.textSize = 48f
            canvas.drawText("Add choices", width / 2f, height / 2f - 10f, textPaint)
            textPaint.textSize = 36f
            canvas.drawText("to spin!", width / 2f, height / 2f + 40f, textPaint)
            return
        }

        val radius = min(width, height) / 2f - 60f
        val centerX = width / 2f
        val centerY = height / 2f
        val degreesPerSection = 360f / choices.size

        canvas.drawCircle(centerX + 6f, centerY + 6f, radius + 8f, shadowPaint)

        canvas.save()
        canvas.rotate(currentRotation, centerX, centerY)

        for (i in choices.indices) {
            paint.color = colors[i % colors.size]
            paint.style = Paint.Style.FILL

            val startAngle = i * degreesPerSection - 90f
            val rectF = RectF(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
            )
            canvas.drawArc(rectF, startAngle, degreesPerSection, true, paint)

            val angle = startAngle + degreesPerSection / 2
            val textRadius = radius * 0.65f
            val x = centerX + textRadius * cos(Math.toRadians(angle.toDouble())).toFloat()
            val y = centerY + textRadius * sin(Math.toRadians(angle.toDouble())).toFloat()

            canvas.save()
            canvas.rotate(angle + 90f, x, y)
            textPaint.color = Color.WHITE
            textPaint.textSize = 44f
            val text = if (choices[i].length > 10) choices[i].substring(0, 10) + "..." else choices[i]
            canvas.drawText(text, x, y + 12f, textPaint)
            canvas.restore()

            paint.color = Color.parseColor("#40FFFFFF")
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f
            val lineAngle = (i + 1) * degreesPerSection - 90f
            val lineEndX = centerX + radius * cos(Math.toRadians(lineAngle.toDouble())).toFloat()
            val lineEndY = centerY + radius * sin(Math.toRadians(lineAngle.toDouble())).toFloat()
            canvas.drawLine(centerX, centerY, lineEndX, lineEndY, paint)
        }

        canvas.restore()

        paint.color = Color.parseColor("#1A1A2E")
        paint.style = Paint.Style.FILL
        canvas.drawCircle(centerX, centerY, 35f, paint)

        paint.color = Color.parseColor("#FFD700")
        canvas.drawCircle(centerX, centerY, 28f, paint)

        val pointerPath = Path()
        pointerPath.moveTo(centerX, 20f)
        pointerPath.lineTo(centerX - 35f, 75f)
        pointerPath.lineTo(centerX + 35f, 75f)
        pointerPath.close()
        canvas.drawPath(pointerPath, pointerPaint)

        paint.color = Color.parseColor("#FFD700")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        canvas.drawPath(pointerPath, paint)
    }
}