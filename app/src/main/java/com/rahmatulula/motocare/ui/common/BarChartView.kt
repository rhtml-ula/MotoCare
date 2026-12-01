package com.rahmatulula.motocare.ui.common

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import com.rahmatulula.motocare.R
import java.util.Locale

/** Diagram batang sederhana (tanpa library) untuk biaya servis per bulan. */
class BarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Bar(val label: String, val value: Long)

    private var bars: List<Bar> = emptyList()
    private val d = resources.displayMetrics.density
    private val rect = RectF()

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_bar)
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_line)
        strokeWidth = d
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_text)
        textAlign = Paint.Align.CENTER
        textSize = sp(12f)
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_text)
        textAlign = Paint.Align.CENTER
        textSize = sp(11f)
        isFakeBoldText = true
    }

    private fun sp(v: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics)

    fun setData(list: List<Bar>) {
        bars = list
        contentDescription = list.joinToString(", ") { "${it.label}: ${it.value} rupiah" }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (bars.isEmpty()) return
        val w = width.toFloat()
        val h = height.toFloat()
        val labelArea = 26 * d
        val topArea = 24 * d
        val baseY = h - labelArea
        val chartH = baseY - topArea
        val max = bars.maxOf { it.value }.coerceAtLeast(1L)
        val slot = w / bars.size
        val barW = slot * 0.5f

        canvas.drawLine(0f, baseY, w, baseY, linePaint)
        bars.forEachIndexed { i, bar ->
            val cx = slot * i + slot / 2
            val bh = if (bar.value == 0L) 2 * d else chartH * (bar.value.toFloat() / max.toFloat())
            rect.set(cx - barW / 2, baseY - bh, cx + barW / 2, baseY)
            barPaint.alpha = if (bar.value == 0L) 70 else 255
            canvas.drawRoundRect(rect, 6 * d, 6 * d, barPaint)
            if (bar.value > 0) canvas.drawText(compact(bar.value), cx, baseY - bh - 6 * d, valuePaint)
            canvas.drawText(bar.label, cx, h - 8 * d, labelPaint)
        }
    }

    private fun compact(v: Long): String = when {
        v >= 1_000_000 -> String.format(Locale("id", "ID"), "%.1fjt", v / 1_000_000.0).replace(",0jt", "jt")
        v >= 1_000 -> "${v / 1_000}rb"
        else -> v.toString()
    }
}
