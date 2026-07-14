package com.example.weathercloud.ui.home

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class TemperatureChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class DayTemp(
        val date: String,
        val maxTemp: Int,
        val minTemp: Int,
        val weatherText: String
    )

    private var data: List<DayTemp> = emptyList()
    private var animatorProgress = 0f
    private var animator: ValueAnimator? = null

    private val maxLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF7043.toInt()
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val minLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF42A5F5.toInt()
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val pointStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 36f
        textAlign = Paint.Align.CENTER
    }

    private val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xB0FFFFFF.toInt()
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }

    private val selectedBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x30FFFFFF
        style = Paint.Style.FILL
    }

    private var selectedIndex = -1
    private var onDayClickListener: ((DayTemp) -> Unit)? = null

    private val pathMax = Path()
    private val pathMin = Path()
    private val fillPath = Path()

    private val paddingHorizontal = 60f
    private val paddingTop = 80f
    private val paddingBottom = 80f

    fun setData(list: List<DayTemp>) {
        data = list
        selectedIndex = -1
        animatorProgress = 0f
        invalidate()
        startAnimation()
    }

    fun setOnDayClickListener(listener: (DayTemp) -> Unit) {
        onDayClickListener = listener
    }

    private fun startAnimation() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1200
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animatorProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator?.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty()) return

        val width = width.toFloat()
        val height = height.toFloat()
        val chartWidth = width - paddingHorizontal * 2
        val chartHeight = height - paddingTop - paddingBottom

        val maxVal = data.maxOf { it.maxTemp } + 2
        val minVal = data.minOf { it.minTemp } - 2
        val range = max(maxVal - minVal, 1)

        val pointsMax = mutableListOf<PointF>()
        val pointsMin = mutableListOf<PointF>()

        data.forEachIndexed { index, dayTemp ->
            val x = paddingHorizontal + index * (chartWidth / (data.size - 1))
            val yMax = paddingTop + (1 - (dayTemp.maxTemp - minVal).toFloat() / range) * chartHeight
            val yMin = paddingTop + (1 - (dayTemp.minTemp - minVal).toFloat() / range) * chartHeight
            pointsMax.add(PointF(x, yMax))
            pointsMin.add(PointF(x, yMin))
        }

        // 画选中背景柱
        if (selectedIndex in data.indices) {
            val cx = pointsMax[selectedIndex].x
            val columnWidth = chartWidth / (data.size - 1) * 0.6f
            canvas.drawRoundRect(
                cx - columnWidth / 2, paddingTop - 20,
                cx + columnWidth / 2, height - paddingBottom + 20,
                16f, 16f, selectedBgPaint
            )
        }

        // 画最高温折线
        pathMax.reset()
        buildSmoothPath(pathMax, pointsMax)
        canvas.drawPathOnProgress(pathMax, maxLinePaint)

        // 画最低温折线
        pathMin.reset()
        buildSmoothPath(pathMin, pointsMin)
        canvas.drawPathOnProgress(pathMin, minLinePaint)

        // 画填充区域（最高温到最低温之间）
        if (animatorProgress > 0.9f) {
            fillPath.reset()
            fillPath.addPath(pathMax)
            for (i in pointsMin.size - 1 downTo 0) {
                val p = pointsMin[i]
                fillPath.lineTo(p.x, p.y)
            }
            fillPath.close()
            fillPaint.shader = LinearGradient(
                0f, paddingTop, 0f, height - paddingBottom,
                0x18FF7043, 0x1842A5F5, Shader.TileMode.CLAMP
            )
            fillPaint.alpha = ((animatorProgress - 0.9f) * 10 * 255).toInt().coerceIn(0, 255)
            canvas.drawPath(fillPath, fillPaint)
            fillPaint.alpha = 255
            fillPaint.shader = null
        }

        // 画点和文字
        pointsMax.forEachIndexed { index, p ->
            if (index.toFloat() / data.size <= animatorProgress) {
                // 最高温圆点
                canvas.drawCircle(p.x, p.y, 10f, pointPaint)
                pointStrokePaint.color = 0xFFFF7043.toInt()
                canvas.drawCircle(p.x, p.y, 16f, pointStrokePaint)
                // 最高温数值
                textPaint.color = Color.WHITE
                canvas.drawText("${data[index].maxTemp}°", p.x, p.y - 28f, textPaint)
            }
        }

        pointsMin.forEachIndexed { index, p ->
            if (index.toFloat() / data.size <= animatorProgress) {
                // 最低温圆点
                canvas.drawCircle(p.x, p.y, 10f, pointPaint)
                pointStrokePaint.color = 0xFF42A5F5.toInt()
                canvas.drawCircle(p.x, p.y, 16f, pointStrokePaint)
                // 最低温数值
                textPaint.color = Color.WHITE
                canvas.drawText("${data[index].minTemp}°", p.x, p.y + 52f, textPaint)
            }
        }

        // 画日期
        pointsMax.forEachIndexed { index, p ->
            if (index.toFloat() / data.size <= animatorProgress) {
                val dateText = formatDate(data[index].date)
                canvas.drawText(dateText, p.x, height - 24f, datePaint)
            }
        }
    }

    private fun Canvas.drawPathOnProgress(path: Path, paint: Paint) {
        if (animatorProgress >= 1f) {
            drawPath(path, paint)
            return
        }
        val measure = PathMeasure(path, false)
        val totalLength = measure.length
        val drawLength = totalLength * animatorProgress
        val dst = Path()
        measure.getSegment(0f, drawLength, dst, true)
        drawPath(dst, paint)
    }

    private fun buildSmoothPath(path: Path, points: List<PointF>) {
        if (points.isEmpty()) return
        path.moveTo(points[0].x, points[0].y)
        if (points.size == 1) return

        for (i in 0 until points.size - 1) {
            val p0 = points[max(0, i - 1)]
            val p1 = points[i]
            val p2 = points[min(points.size - 1, i + 1)]
            val p3 = points[min(points.size - 1, i + 2)]

            val cp1x = p1.x + (p2.x - p0.x) / 6f
            val cp1y = p1.y + (p2.y - p0.y) / 6f
            val cp2x = p2.x - (p3.x - p1.x) / 6f
            val cp2y = p2.y - (p3.y - p1.y) / 6f

            path.cubicTo(cp1x, cp1y, cp2x, cp2y, p2.x, p2.y)
        }
    }

    private fun formatDate(dateStr: String): String {
        return try {
            val parts = dateStr.split("-")
            if (parts.size >= 3) "${parts[1]}/${parts[2]}" else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (data.isEmpty()) return super.onTouchEvent(event)
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                val width = width.toFloat()
                val chartWidth = width - paddingHorizontal * 2
                val x = event.x
                val index = ((x - paddingHorizontal) / (chartWidth / (data.size - 1)))
                    .toInt()
                    .coerceIn(0, data.size - 1)

                if (selectedIndex != index) {
                    selectedIndex = index
                    invalidate()
                }
                onDayClickListener?.invoke(data[index])
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredHeight = (280 * resources.displayMetrics.density).toInt()
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)
        val height = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> min(desiredHeight, heightSize)
            else -> desiredHeight
        }
        setMeasuredDimension(
            MeasureSpec.getSize(widthMeasureSpec),
            height
        )
    }
}
