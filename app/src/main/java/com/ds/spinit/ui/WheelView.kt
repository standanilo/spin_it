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
    private var choices = listOf<String>()
    private var currentRotation = 0f

    private val colors = listOf(
        Color.parseColor("#FF6B6B"),
        Color.parseColor("#4ECDC4"),
        Color.parseColor("#45B7D1"),
        Color.parseColor("#FFA07A"),
        Color.parseColor("#98D8C8"),
        Color.parseColor("#F7DC6F"),
        Color.parseColor("#BB8FCE"),
        Color.parseColor("#85C1E2")
    )

    init {
        textPaint.color = Color.WHITE
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = 40f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

        pointerPaint.color = Color.parseColor("#2C3E50")
        pointerPaint.style = Paint.Style.FILL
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
            // Draw empty state
            paint.color = Color.parseColor("#E0E0E0")
            val radius = min(width, height) / 2f - 50f
            canvas.drawCircle(width / 2f, height / 2f, radius, paint)

            textPaint.color = Color.parseColor("#757575")
            canvas.drawText("Add choices to spin!", width / 2f, height / 2f, textPaint)
            return
        }

        val radius = min(width, height) / 2f - 50f
        val centerX = width / 2f
        val centerY = height / 2f
        val degreesPerSection = 360f / choices.size

        canvas.save()
        canvas.rotate(currentRotation, centerX, centerY)

        // Draw wheel sections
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

            // Draw text
            val angle = startAngle + degreesPerSection / 2
            val textRadius = radius * 0.7f
            val x = centerX + textRadius * cos(Math.toRadians(angle.toDouble())).toFloat()
            val y = centerY + textRadius * sin(Math.toRadians(angle.toDouble())).toFloat()

            canvas.save()
            canvas.rotate(angle + 90f, x, y)
            textPaint.color = Color.WHITE
            val text = if (choices[i].length > 12) choices[i].substring(0, 12) + "..." else choices[i]
            canvas.drawText(text, x, y + 10f, textPaint)
            canvas.restore()

            // Draw separator lines
            paint.color = Color.WHITE
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f
            val lineAngle = (i + 1) * degreesPerSection - 90f
            val lineEndX = centerX + radius * cos(Math.toRadians(lineAngle.toDouble())).toFloat()
            val lineEndY = centerY + radius * sin(Math.toRadians(lineAngle.toDouble())).toFloat()
            canvas.drawLine(centerX, centerY, lineEndX, lineEndY, paint)
        }

        canvas.restore()

        // Draw center circle
        paint.color = Color.parseColor("#2C3E50")
        paint.style = Paint.Style.FILL
        canvas.drawCircle(centerX, centerY, 30f, paint)

        // Draw pointer at top
        val pointerPath = Path()
        pointerPath.moveTo(centerX, 30f)
        pointerPath.lineTo(centerX - 30f, 80f)
        pointerPath.lineTo(centerX + 30f, 80f)
        pointerPath.close()
        canvas.drawPath(pointerPath, pointerPaint)
    }
}