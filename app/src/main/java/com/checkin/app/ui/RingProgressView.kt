package com.checkin.app.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.checkin.app.R

/** 白色圆环进度，绘制在蓝色进度卡上。 */
class RingProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#47FFFFFF")
    }
    private val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.WHITE
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        textSize = 30f
        isFakeBoldText = true
    }

    private var progress = 0
    private val oval = RectF()

    fun setProgress(value: Int) {
        progress = value.coerceIn(0, 100)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val stroke = 7f
        oval.set(stroke, stroke, w - stroke, h - stroke)
        bgPaint.strokeWidth = stroke
        fgPaint.strokeWidth = stroke
        canvas.drawArc(oval, -90f, 360f, false, bgPaint)
        val sweep = 360f * progress / 100f
        if (sweep > 0f) canvas.drawArc(oval, -90f, sweep, false, fgPaint)

        val text = "$progress%"
        val fm = textPaint.fontMetrics
        val baseline = h / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, w / 2f, baseline, textPaint)
    }
}
