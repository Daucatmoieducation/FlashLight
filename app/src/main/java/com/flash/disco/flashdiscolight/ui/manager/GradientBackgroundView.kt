package com.flash.disco.flashdiscolight.ui.manager

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.flash.disco.flashdiscolight.ui.data.ColorList.gradientColors

class GradientBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var listColors = gradientColors
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f

        val sweepGradient = SweepGradient(
            centerX, centerY,
            listColors,
            floatArrayOf(0f,0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.86f, 0.9f,1f)
        )

        paint.shader = sweepGradient
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    fun generateGradientColors() {
        val tempList = listColors.sliceArray(0 until listColors.size - 1)
        var lastItem=listColors[listColors.size-1]
        tempList.shuffle()
        lastItem=tempList[0]
        listColors=tempList.plus(lastItem)
        invalidate()
    }
}