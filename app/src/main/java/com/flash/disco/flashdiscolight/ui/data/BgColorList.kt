package com.flash.disco.flashdiscolight.ui.data

import com.flash.disco.flashdiscolight.ui.model.ColorPicker
import androidx.core.graphics.toColorInt

object BgColorList {
    val colors = listOf(
        ColorPicker("#000000".toColorInt(),true),
        ColorPicker("#410047".toColorInt(),false),
        ColorPicker("#940000".toColorInt(),false),
        ColorPicker("#002B9B".toColorInt(),false),
        ColorPicker("#C6CA00".toColorInt(),false),
        ColorPicker("#3E8C00".toColorInt(),false),
        ColorPicker("#FFFFFF".toColorInt(),false),
    )
}