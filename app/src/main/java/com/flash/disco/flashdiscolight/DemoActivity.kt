package com.flash.disco.flashdiscolight

import android.os.Bundle
import androidx.recyclerview.widget.GridLayoutManager
import com.flash.disco.flashdiscolight.databinding.ActivityDemoBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.adapter.ColorAdapter
import com.flash.disco.flashdiscolight.ui.data.TextLightColorList.textLightColorList

class DemoActivity : BaseActivity<ActivityDemoBinding>() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun setUpViews() {
        val recyclerView = binding.recyclerViewDemo
        super.setUpViews()

        recyclerView.layoutManager = GridLayoutManager(this,7)
        recyclerView.adapter = ColorAdapter(textLightColorList){         }

    }

    override fun getViewBinding(): ActivityDemoBinding {
        return ActivityDemoBinding.inflate(layoutInflater)
    }
}