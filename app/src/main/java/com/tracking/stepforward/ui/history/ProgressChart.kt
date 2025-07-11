package com.tracking.stepforward.ui.history

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.tracking.stepforward.controller.IUserPreferenceController
import kotlin.math.min

/**
 * Custom View für animierte Schritt-Histogramme mit intelligenter Ziel-Integration.
 * Bietet dynamische Skalierung, visuelle Ziel-Indikatoren, Erfolgs-Markierungen und
 * Chart-Typ-spezifische Darstellung für verschiedene Zeiträume.
 *
 * Features:
 * - Animierte Balken mit Gradient-Effekten
 * - Grüne Häkchen bei Zielerreichung
 * - Gestrichelte Goal-Linie zur Orientierung
 * - Adaptive Skalierung basierend auf Daten und Zielen
 * - Schatten und moderne UI-Ästhetik
 *
 * @param context Android-Kontext
 * @param attrs XML-Attribut-Set oder null
 * @param defStyleAttr Standard-Style-Attribut
 */
class ProgressChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Paint-Objekte für UI-Elemente
    private val backgroundBarPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        color = Color.parseColor("#2A2A2A")
    }

    private val filledBarPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
    }

    private val shadowPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        color = Color.parseColor("#15000000")
    }

    private val checkmarkPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        color = Color.parseColor("#4CAF50")
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val goalLinePaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        color = Color.parseColor("#FF6B35")
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(12f, 6f), 0f)
    }

    private val barRect = RectF()
    private val shadowRect = RectF()

    // Daten und Animation
    private var chartData: IntArray = IntArray(0)
    private var animatedProgress: FloatArray = FloatArray(0)
    private var animator: ValueAnimator? = null
    private var chartType: ChartType = ChartType.DAY

    private var settingsController: IUserPreferenceController? = null

    // Design-Parameter
    private val barSpacingPercent = 0.2f
    private val cornerRadius = 12f
    private val shadowOffset = 6f
    private val checkmarkSize = 16f

    // Zielwerte für verschiedene Zeiträume
    private var currentDailyGoal = 10000
    private var currentWeeklyGoal = 70000
    private var currentMonthlyGoal = 300000
    private var currentYearlyGoal = currentDailyGoal * 365

    // Farbverläufe für Erfolgsstatus
    private val orangeColors = intArrayOf(
        Color.parseColor("#FF6B35"),
        Color.parseColor("#E55722")
    )
    private val greenColors = intArrayOf(
        Color.parseColor("#4CAF50"),
        Color.parseColor("#2E7D32")
    )

    /**
     * Enum für verschiedene Chart-Typen mit entsprechender Balkenanzahl.
     *
     * @param barCount Anzahl der Balken für den jeweiligen Chart-Typ
     */
    enum class ChartType(val barCount: Int) {
        DAY(24),    // 24 Stunden
        WEEK(7),    // 7 Tage
        MONTH(31),  // 31 Tage (max)
        YEAR(12)    // 12 Monate
    }

    /**
     * Setzt den Settings Controller für dynamischen Zugriff auf Benutzerziele.
     *
     * @param controller IUserPreferenceController für Goal-Abfragen
     */
    fun setSettingsController(controller: IUserPreferenceController) {
        settingsController = controller
        updateGoalsFromSettings()
    }

    /**
     * Aktualisiert Zielwerte aus den Benutzereinstellungen.
     */
    private fun updateGoalsFromSettings() {
        settingsController?.let {
            currentDailyGoal = it.getDailyStepGoal()
            currentWeeklyGoal = it.getWeeklyStepGoal()
            currentMonthlyGoal = it.getMonthlyStepGoal()
            currentYearlyGoal = currentDailyGoal * 365
        }
    }

    /**
     * Aktualisiert Zielwerte manuell von außen.
     *
     * @param dailyGoal Tägliches Schrittziel
     * @param weeklyGoal Wöchentliches Schrittziel
     * @param monthlyGoal Monatliches Schrittziel
     */
    fun updateGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
        currentDailyGoal = dailyGoal
        currentWeeklyGoal = weeklyGoal
        currentMonthlyGoal = monthlyGoal
        currentYearlyGoal = dailyGoal * 365
        invalidate()
    }

    /**
     * Setzt den Chart-Typ und passt Ziele entsprechend an.
     *
     * @param type ChartType für die Darstellung (DAY, WEEK, MONTH, YEAR)
     */
    fun setChartType(type: ChartType) {
        chartType = type
        updateGoalsFromSettings()
        if (chartData.isNotEmpty()) setChartData(chartData)
    }

    /**
     * Setzt neue Chart-Daten und startet Animations-Sequenz.
     * Passt Daten-Array an Chart-Typ an und initialisiert Animation.
     *
     * @param data IntArray mit Schrittdaten entsprechend dem Chart-Typ
     */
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

    /**
     * Berechnet das aktuelle Ziel basierend auf Chart-Typ.
     * Teilt Tagesziel für Stunden-Charts oder verwendet entsprechende Periode.
     *
     * @return Zielwert für eine Einheit des aktuellen Chart-Typs
     */
    private fun getCurrentGoalForType(): Int = when (chartType) {
        ChartType.DAY -> currentDailyGoal / 24      // Schritte pro Stunde
        ChartType.WEEK, ChartType.MONTH -> currentDailyGoal  // Schritte pro Tag
        ChartType.YEAR -> currentMonthlyGoal        // Schritte pro Monat
    }

    /**
     * Berechnet die Basis-Skalierung für optimale Chart-Darstellung.
     * Berücksichtigt sowohl Zielwerte als auch tatsächliche Maximalwerte.
     *
     * @return Skalierungs-Zielwert für Chart-Höhenberechnung
     */
    private fun getBaseTarget(): Int {
        val goal = getCurrentGoalForType()
        val maxVal = chartData.maxOrNull() ?: 0
        return when {
            maxVal > goal * 1.5 -> goal * 2
            maxVal > goal -> (goal * 1.5).toInt()
            else -> goal
        }
    }

    /**
     * Haupt-Zeichenmethode für Chart-Rendering.
     * Zeichnet Goal-Linie, Hintergrund-Balken, gefüllte Balken und Erfolgs-Markierungen.
     *
     * @param canvas Canvas für das Zeichnen
     */
    public override fun onDraw(canvas: Canvas) {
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

    /**
     * Zeichnet gestrichelte Goal-Linie zur visuellen Ziel-Orientierung.
     *
     * @param canvas Canvas für das Zeichnen
     * @param padding Padding-Wert
     * @param availW Verfügbare Breite
     * @param availH Verfügbare Höhe
     */
    private fun drawGoalLine(canvas: Canvas, padding: Float, availW: Float, availH: Float) {
        val goal = getCurrentGoalForType()
        val target = getBaseTarget()
        if (goal > 0 && target > 0) {
            val pct = goal.toFloat() / target
            val y = padding + availH - 24f - (availH - 48f) * pct
            canvas.drawLine(padding, y, padding + availW, y, goalLinePaint)
        }
    }

    /**
     * Zeichnet grünes Häkchen bei Zielerreichung.
     *
     * @param canvas Canvas für das Zeichnen
     * @param cx X-Koordinate des Zentrums
     * @param cy Y-Koordinate des Zentrums
     */
    private fun drawCheckmark(canvas: Canvas, cx: Float, cy: Float) {
        val path = Path().apply {
            moveTo(cx - checkmarkSize/2, cy)
            lineTo(cx - checkmarkSize/4, cy + checkmarkSize/2)
            lineTo(cx + checkmarkSize/2, cy - checkmarkSize/2)
        }
        canvas.drawPath(path, checkmarkPaint)
    }

    /**
     * Zeichnet Schatten-Effekt für Balken.
     *
     * @param canvas Canvas für das Zeichnen
     * @param l Linke Kante
     * @param t Obere Kante
     * @param r Rechte Kante
     * @param b Untere Kante
     */
    private fun drawBarShadow(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        shadowRect.set(l + shadowOffset, t + shadowOffset, r + shadowOffset, b + shadowOffset)
        canvas.drawRoundRect(shadowRect, cornerRadius, cornerRadius, shadowPaint)
    }

    /**
     * Zeichnet Hintergrund-Balken als Basis für gefüllte Balken.
     *
     * @param canvas Canvas für das Zeichnen
     * @param l Linke Kante
     * @param t Obere Kante
     * @param r Rechte Kante
     * @param b Untere Kante
     */
    private fun drawBackgroundBar(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        barRect.set(l, t, r, b)
        canvas.drawRoundRect(barRect, cornerRadius, cornerRadius, backgroundBarPaint)
    }

    /**
     * Zeichnet gefüllten Balken mit Gradient und Animation.
     * Verwendet verschiedene Farben für erreichte vs. nicht erreichte Ziele.
     *
     * @param canvas Canvas für das Zeichnen
     * @param l Linke Kante
     * @param t Obere Kante
     * @param r Rechte Kante
     * @param b Untere Kante
     * @param value Datenwert für den Balken
     * @param prog Animations-Fortschritt (0.0-1.0)
     * @param reached Ob das Ziel erreicht wurde
     */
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

            // Highlight-Effekt am oberen Rand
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

    /**
     * Cleanup-Methode beim Entfernen der View aus dem Window.
     * Stoppt laufende Animationen zur Ressourcen-Freigabe.
     */
    public override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator?.cancel()
    }
}