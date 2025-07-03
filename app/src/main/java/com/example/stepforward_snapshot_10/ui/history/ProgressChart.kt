package com.example.stepforward_snapshot_10.ui.history

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.example.stepforward_snapshot_10.controller.IUserPreferenceController
import kotlin.math.min

/**
 * Moderne Custom View zur Darstellung von Schritt-Histogrammen mit Goal-Integration.
 * Features: Goal-basierte Skalierung, grüne Häkchen bei Zielerreichung, dynamische Targets
 */
class ProgressChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Paint-Objekte für verschiedene Elemente
    private val backgroundBarPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        color = Color.parseColor("#2A2A2A") // Dunklere Hintergrundbalken für besseren Kontrast
    }

    private val filledBarPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
    }

    private val shadowPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        color = Color.parseColor("#15000000") // Leichter Schatten
    }

    // Paint für grüne Häkchen
    private val checkmarkPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        color = Color.parseColor("#4CAF50")
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    // Paint für Goal-Linie
    private val goalLinePaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        color = Color.parseColor("#FF6B35")
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(12f, 6f), 0f)
    }

    // Rechtecke für Balken und Schatten
    private val barRect = RectF()
    private val shadowRect = RectF()

    // Daten und Animation
    private var chartData: IntArray = IntArray(0)
    private var animatedProgress: FloatArray = FloatArray(0)
    private var animator: ValueAnimator? = null
    private var chartType: ChartType = ChartType.DAY

    // Settings Controller für Goal-Zugriff
    private var settingsController: IUserPreferenceController? = null

    // Design-Parameter
    private val barSpacingPercent = 0.2f
    private val cornerRadius = 12f
    private val shadowOffset = 6f
    private val checkmarkSize = 16f

    // Goals
    private var currentDailyGoal = 10000
    private var currentWeeklyGoal = 70000
    private var currentMonthlyGoal = 300000
    private var currentYearlyGoal = currentDailyGoal * 365

    // Gradients
    private val orangeColors = intArrayOf(
        Color.parseColor("#FF6B35"),
        Color.parseColor("#E55722")
    )
    private val greenColors = intArrayOf(
        Color.parseColor("#4CAF50"),
        Color.parseColor("#2E7D32")
    )

    enum class ChartType(val barCount: Int) {
        DAY(24), WEEK(7), MONTH(31), YEAR(12)
    }

    /** Setzt den Settings Controller für Goal-Zugriff */
    fun setSettingsController(controller: IUserPreferenceController) {
        settingsController = controller
        updateGoalsFromSettings()
    }

    private fun updateGoalsFromSettings() {
        settingsController?.let {
            currentDailyGoal = it.getDailyStepGoal()
            currentWeeklyGoal = it.getWeeklyStepGoal()
            currentMonthlyGoal = it.getMonthlyStepGoal()
            currentYearlyGoal = currentDailyGoal * 365
        }
    }

    /** Aktualisiert Goals von außen */
    fun updateGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
        currentDailyGoal = dailyGoal
        currentWeeklyGoal = weeklyGoal
        currentMonthlyGoal = monthlyGoal
        currentYearlyGoal = dailyGoal * 365
        invalidate()
    }

    /** Setzt den Chart-Typ und passt Goals/Daten an */
    fun setChartType(type: ChartType) {
        chartType = type
        updateGoalsFromSettings()
        if (chartData.isNotEmpty()) setChartData(chartData)
    }

    /** Setzt Chart-Daten mit Animation */
    fun setChartData(data: IntArray) {
        chartData = IntArray(chartType.barCount)
        for (i in 0 until min(data.size, chartType.barCount)) chartData[i] = data[i]
        animatedProgress = FloatArray(chartType.barCount)
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1200
            addUpdateListener { animation ->
                val prog = animation.animatedValue as Float
                for (i in animatedProgress.indices) animatedProgress[i] = prog
                invalidate()
            }
            start()
        }
    }

    private fun getCurrentGoalForType(): Int = when (chartType) {
        ChartType.DAY -> currentDailyGoal / 24
        ChartType.WEEK, ChartType.MONTH -> currentDailyGoal
        ChartType.YEAR -> currentMonthlyGoal
    }

    private fun getBaseTarget(): Int {
        val goal = getCurrentGoalForType()
        val maxVal = chartData.maxOrNull() ?: 0
        return when {
            maxVal > goal * 1.5 -> goal * 2
            maxVal > goal -> (goal * 1.5).toInt()
            else -> goal
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val count = chartType.barCount
        val pad = 20f
        val availW = width - pad * 2
        val availH = height - pad * 2
        val totalSpacing = (count - 1) * barSpacingPercent
        val barW = availW / (count + totalSpacing)
        val space = barW * barSpacingPercent

        drawGoalLine(canvas, pad, availW, availH)

        for (i in 0 until count) {
            val value = if (i < chartData.size) chartData[i] else 0
            val progress = animatedProgress.getOrElse(i) { 1f }
            val left = pad + i * (barW + space)
            val right = left + barW
            val bottom = pad + availH - 24f
            val top = pad + 24f

            drawBarShadow(canvas, left, top, right, bottom)
            drawBackgroundBar(canvas, left, top, right, bottom)

            if (value > 0) {
                val reached = value >= getCurrentGoalForType()
                drawFilledBar(canvas, left, top, right, bottom, value, progress, reached)
                if (reached && progress > 0.8f) drawCheckmark(canvas, left + barW/2, top - 12f)
            }
        }
    }

    private fun drawGoalLine(canvas: Canvas, padding: Float, availW: Float, availH: Float) {
        val goal = getCurrentGoalForType()
        val target = getBaseTarget()
        if (goal > 0 && target > 0) {
            val pct = goal.toFloat() / target
            val y = padding + availH - 24f - (availH - 48f) * pct
            canvas.drawLine(padding, y, padding + availW, y, goalLinePaint)
        }
    }

    private fun drawCheckmark(canvas: Canvas, cx: Float, cy: Float) {
        val path = Path().apply {
            moveTo(cx - checkmarkSize/2, cy)
            lineTo(cx - checkmarkSize/4, cy + checkmarkSize/2)
            lineTo(cx + checkmarkSize/2, cy - checkmarkSize/2)
        }
        canvas.drawPath(path, checkmarkPaint)
    }

    private fun drawBarShadow(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        shadowRect.set(l + shadowOffset, t + shadowOffset, r + shadowOffset, b + shadowOffset)
        canvas.drawRoundRect(shadowRect, cornerRadius, cornerRadius, shadowPaint)
    }

    private fun drawBackgroundBar(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        barRect.set(l, t, r, b)
        canvas.drawRoundRect(barRect, cornerRadius, cornerRadius, backgroundBarPaint)
    }

    private fun drawFilledBar(
        canvas: Canvas, l: Float, t: Float, r: Float, b: Float,
        value: Int, prog: Float, reached: Boolean
    ) {
        val tgt = getBaseTarget()
        val fillPct = min(1f, value.toFloat() / tgt)
        val animPct = fillPct * prog
        val height = b - t
        val filledH = height * animPct
        val topFilled = b - filledH

        if (filledH > 0) {
            barRect.set(l, topFilled, r, b)
            val cols = if (reached) greenColors else orangeColors
            val grad = LinearGradient(l, topFilled, l, b, cols[0], cols[1], Shader.TileMode.CLAMP)
            filledBarPaint.shader = grad
            canvas.drawRoundRect(barRect, cornerRadius, cornerRadius, filledBarPaint)

            if (filledH > 6f) {
                Paint().apply {
                    isAntiAlias = true
                    color = Color.parseColor("#30FFFFFF")
                }.also { hl ->
                    val rect = RectF(l, topFilled, r, topFilled + 4f)
                    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, hl)
                }
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator?.cancel()
    }
}
