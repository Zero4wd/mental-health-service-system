package com.mentalhealth.app.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.mentalhealth.app.R
import com.mentalhealth.app.model.MoodTrendItem
import com.mentalhealth.app.ui.theme.ThemeColors

/**
 * 简易情绪趋势柱状图（无第三方图表库）。
 * 按 mood 值 1-5 映射不同颜色与高度。
 */
class MoodTrendChart @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ThemeColors.of(context, R.attr.mhColorTextSecondary)
        textSize = 28f
    }
    private val colors = intArrayOf(
        ThemeColors.of(context, R.attr.mhColorAccent),
        ThemeColors.of(context, R.attr.mhColorPrimary),
        context.getColor(R.color.mood_anxious),
        context.getColor(R.color.mood_low),
        context.getColor(R.color.mood_angry)
    )

    private var data: List<MoodTrendItem> = emptyList()

    fun setData(list: List<MoodTrendItem>) {
        data = list.takeLast(14)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty()) return

        val n = data.size
        val barArea = width - paddingLeft - paddingRight
        val barWidth = barArea / n.toFloat() * 0.6f
        val gap = barArea / n.toFloat()
        val maxBar = height * 0.7f

        data.forEachIndexed { i, item ->
            val mood = item.mood.coerceIn(1, 5)
            val barHeight = maxBar * mood / 5f
            val left = paddingLeft + gap * i + (gap - barWidth) / 2f
            val top = height * 0.1f + (maxBar - barHeight)
            barPaint.color = colors[mood - 1]
            canvas.drawRoundRect(left, top, left + barWidth, top + barHeight, 8f, 8f, barPaint)
            // 日期（MM-dd）
            val date = item.date.takeLast(5)
            canvas.drawText(date, left, height * 0.88f, axisPaint)
        }
    }
}
