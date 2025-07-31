package com.flash.disco.flashdiscolight.ui.data

fun generateRandomColorList(count: Int): List<Int> {
    val random = java.util.Random()
    val colors = mutableListOf<Int>()
    repeat(count) {
        val color = android.graphics.Color.rgb(
            random.nextInt(256),
            random.nextInt(256),
            random.nextInt(256)
        )
        colors.add(color)
    }
    return colors
}