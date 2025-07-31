package com.flash.disco.flashdiscolight.ui.data

import android.graphics.Color
import com.flash.disco.flashdiscolight.ui.model.ColorPicker
import androidx.core.graphics.toColorInt

object TextColorList {
    val colors = listOf(
        ColorPicker("#FFFFFF".toColorInt(),true),
        ColorPicker("#24FDAF".toColorInt(),false),
        ColorPicker("#0094FF".toColorInt(),false),
        ColorPicker("#FFEA2C".toColorInt(),false),
        ColorPicker("#E85EFE".toColorInt(),false),
        ColorPicker("#FF395D".toColorInt(),false),
        ColorPicker("#FFFFFF".toColorInt(),false),
        )
}