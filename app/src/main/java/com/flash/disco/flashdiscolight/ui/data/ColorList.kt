package com.flash.disco.flashdiscolight.ui.data

import android.graphics.Color
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.ui.model.ColorItem

object ColorList {
    val flashColors = listOf(
        Color.RED,
        Color.GREEN,
        Color.BLUE,
        Color.YELLOW,
        Color.CYAN,
        Color.MAGENTA
    )
    val gradientColors = intArrayOf(
        Color.RED,
        Color.GREEN,
        Color.BLUE,
        Color.YELLOW,
        Color.CYAN,
        Color.MAGENTA,
        Color.parseColor("#FFA500"),
        Color.parseColor("#800080"),
        Color.parseColor("#008080"),
        Color.parseColor("#FF03DAC5"),
        Color.parseColor("#FFBB86FC"),
        Color.parseColor("#FF018786")
    )
}
