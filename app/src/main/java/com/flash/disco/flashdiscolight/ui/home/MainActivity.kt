package com.flash.disco.flashdiscolight.ui.home

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityMainBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.activity.SettingActivity
import com.flash.disco.flashdiscolight.ui.textLight.TextLightActivity

class MainActivity : BaseActivity<ActivityMainBinding>() {

    override fun getViewBinding(): ActivityMainBinding = ActivityMainBinding.inflate(layoutInflater)

    override fun setUpViews() {
        super.setUpViews()

        binding.test.setOnClickListener {
            startActivity(Intent(this, SettingActivity::class.java))
        }
    }
}