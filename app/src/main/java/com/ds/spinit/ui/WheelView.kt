package com.ds.spinit.ui


import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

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
    private var onChoiceLongPressListener: ((Int) -> Unit)? = null

    private val colorPalette = listOf(
        Color.parseColor("#02010a"),
        Color.parseColor("#04052e"),
        Color.parseColor("#140152"),
        Color.parseColor("#22007c"),
        Color.parseColor("#0d00a4"),
        Color.parseColor("#59a5d8"),
        Color.parseColor("#84d2f6"),
        Color.parseColor("#3E78B2"),
        Color.parseColor("#9AC6C5")
    )
    private var segmentColors = listOf<Int>()

    private val gestureDetector =
        GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onLongPress(e: MotionEvent) {
                if (choices.isEmpty()) return

                val centerX = width / 2f
                val centerY = height / 2f
                val dx = e.x - centerX
                val dy = e.y - centerY
                val distance = sqrt(dx * dx + dy * dy)
                val radius = min(width, height) / 2f - 60f

                // Check if touch is within the wheel
                if (distance > radius || distance < 35f) return

                // Calculate the angle of touch
                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                angle = (angle + 360f) % 360f

                // Adjust for current rotation and pointer position (pointer is at top = 270 degrees)
                val adjustedAngle = (angle - currentRotation + 90f + 360f) % 360f

                // Calculate which segment was touched
                val degreesPerSection = 360f / choices.size
                val segmentIndex = (adjustedAngle / degreesPerSection).toInt() % choices.size

                onChoiceLongPressListener?.invoke(segmentIndex)
            }
        })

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
        segmentColors = generateDistinctColors(newChoices.size)
        invalidate()
    }

    fun addChoice(choice: String) {
        choices = choices + choice

        if (segmentColors.isEmpty()) {
            segmentColors = listOf(colorPalette[0])
        } else {
            val previousColor = segmentColors.last()
            val firstColor = segmentColors.first()

            // Avoid previous color and potentially the first color
            val options = colorPalette.filter {
                it != previousColor && (choices.size <= 2 || it != firstColor)
            }

            // Prefer unused colors
            val unusedColors = options.filter { it !in segmentColors }
            val nextColor = if (unusedColors.isNotEmpty()) {
                unusedColors.random()
            } else {
                options.random()
            }

            segmentColors = segmentColors + nextColor
        }

        invalidate()
    }

    fun removeChoice(index: Int) {
        if (index < 0 || index >= choices.size) return

        choices = choices.filterIndexed { i, _ -> i != index }
        segmentColors = segmentColors.filterIndexed { i, _ -> i != index }

        invalidate()
    }

    fun clearChoices() {
        choices = emptyList()
        segmentColors = emptyList()
        invalidate()
    }

    private fun generateDistinctColors(count: Int): List<Int> {
        if (count == 0) return emptyList()
        if (count == 1) return listOf(colorPalette[0])

        val colors = mutableListOf<Int>()

        // First color
        val firstColor = colorPalette.random()
        colors.add(firstColor)

        for (i in 1 until count) {
            val previousColor = colors[i - 1]

            // Remove previous color from available options
            val options = colorPalette.filter { it != previousColor }

            // If we're on the last segment, also avoid the first color
            val finalOptions = if (i == count - 1 && count > 2) {
                options.filter { it != firstColor }
            } else {
                options
            }

            // Pick a color, preferring unused colors
            val unusedColors = finalOptions.filter { it !in colors }
            val nextColor = if (unusedColors.isNotEmpty()) {
                unusedColors.random()
            } else {
                finalOptions.random()
            }

            colors.add(nextColor)
        }

        return colors
    }

    fun setOnChoiceLongPressListener(listener: (Int) -> Unit) {
        onChoiceLongPressListener = listener
    }

    override fun setRotation(degrees: Float) {
        currentRotation = degrees
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(event)
        return true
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
            paint.color = segmentColors[i]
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

            val text = choices[i]
            val displayText = if (text.length > 10) {
                text.substring(0, 10) + "..."
            } else {
                text
            }

            canvas.drawText(displayText, x, y + 12f, textPaint)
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