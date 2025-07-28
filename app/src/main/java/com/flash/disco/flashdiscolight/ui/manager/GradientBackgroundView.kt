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
    private var gradientMode =0

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = Math.max(width, height) / 2f

        val shader: Shader=when(gradientMode){
            0->{
                SweepGradient(
                    centerX, centerY,
                    listColors,
                    floatArrayOf(0f,0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.86f, 0.9f,1f)
                )
            }
            1->{
                val radialColors = listColors.take(6).toIntArray()
                RadialGradient(
                    centerX, centerY,
                    radius,
                    radialColors,
                    floatArrayOf(0f,0.18f,0.36f,0.54f,0.72f,1f),
                    Shader.TileMode.CLAMP
                )
            }
            else->{
                val linearColors = listColors.take(6).toIntArray()
                LinearGradient(
                    width/2f, 0f,
                    width/2f, height.toFloat(),
                    linearColors,
                    floatArrayOf(0f, 0.2f, 0.4f,0.6f,0.8f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
        }


        paint.shader = shader
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    fun switchGradientMode() {
        gradientMode = (gradientMode + 1) % 3
        invalidate()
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