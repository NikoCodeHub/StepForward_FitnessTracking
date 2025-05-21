package com.example.stepforward_snapshot_10.ui.history

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.stepforward_snapshot_10.R

/**
 * Custom View zur Darstellung von Schritt-Histogrammen.
 * Zeigt die Schrittzahlen als vertikale Balken an.
 */
class HistoryChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Paint-Objekt für das Zeichnen der Balken
    private val barPaint = Paint().apply {
        color = context.getColor(R.color.chart_bar_color) // Grüne Farbe für Balken
        isAntiAlias = true
    }

    // Rechteck für die Balken
    private val barRect = RectF()

    // Daten, die angezeigt werden sollen
    private var chartData: IntArray = IntArray(0)

    // Abstand zwischen den Balken (in Prozent der Balkenbreite)
    private val barSpacingPercent = 0.3f

    /**
     * Setzt die Daten für das Diagramm
     * @param data Array mit den anzuzeigenden Werten
     */
    fun setChartData(data: IntArray) {
        chartData = data
        invalidate() // View neu zeichnen
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (chartData.isEmpty()) return

        val barCount = chartData.size
        val maxValue = chartData.maxOrNull() ?: 1
        val safeMaxValue = if (maxValue > 0) maxValue else 1

        // Verfügbare Breite und Höhe
        val availableWidth = width.toFloat()
        val availableHeight = height.toFloat()

        // Balkenbreite berechnen (mit Abstand)
        val totalSpacing = (barCount - 1) * barSpacingPercent
        val barWidth = availableWidth / (barCount + totalSpacing)
        val spaceWidth = barWidth * barSpacingPercent

        // Jetzt jeden Balken zeichnen
        for (i in chartData.indices) {
            val value = chartData[i]

            // Höhe des Balkens im Verhältnis zum maximalen Wert
            val barHeight = if (value > 0) {
                (value.toFloat() / safeMaxValue.toFloat()) * availableHeight
            } else {
                0f
            }

            // Position und Größe des Balkens
            val left = i * (barWidth + spaceWidth)
            val top = availableHeight - barHeight
            val right = left + barWidth
            val bottom = availableHeight

            barRect.set(left, top, right, bottom)
            canvas.drawRect(barRect, barPaint)
        }
    }
}