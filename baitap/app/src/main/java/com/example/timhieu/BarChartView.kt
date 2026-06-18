package com.example.timhieu

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class BarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4A4A4A")
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#666666")
        textSize = 32f
        textAlign = Paint.Align.CENTER
    }

    private val labels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    private var values = listOf(0, 0, 0, 0, 0, 0, 0)

    fun setData(data: Map<String, Int>) {
        values = labels.map { data[it] ?: 0 }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        val labelHeight = 50f
        val chartHeight = h - labelHeight - 16f
        val maxVal = values.max().takeIf { it > 0 } ?: 1

        val totalBars = labels.size
        val barWidth = w / (totalBars * 2f)
        val gap = barWidth

        labels.forEachIndexed { i, label ->
            val value = values[i]
            val centerX = gap + i * (barWidth + gap) + barWidth / 2f
            val barHeight = if (value > 0) (value.toFloat() / maxVal) * chartHeight else 0f

            if (barHeight > 0) {
                val top = chartHeight - barHeight + 16f
                val left = centerX - barWidth / 2f
                val right = centerX + barWidth / 2f
                val bottom = chartHeight + 16f

                val rect = RectF(left, top, right, bottom)
                val radius = barWidth * 0.15f
                canvas.drawRoundRect(rect, radius, radius, barPaint)
            }

            // Label
            canvas.drawText(label, centerX, h - 4f, labelPaint)
        }
    }
}