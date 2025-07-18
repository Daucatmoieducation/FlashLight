package com.flash.disco.flashdiscolight.ui.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityFlashLightBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity

class FlashLightActivity : BaseActivity<ActivityFlashLightBinding>() {

    override fun getViewBinding(): ActivityFlashLightBinding =ActivityFlashLightBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
    }

    override fun setUpViews() {

    }

}