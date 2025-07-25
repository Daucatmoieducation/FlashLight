package com.flash.disco.flashdiscolight

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.databinding.ActivityDetailFlareBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.data.ColorList.flashColors
import com.flash.disco.flashdiscolight.ui.manager.AudioAnalyzer

class DetailFlareActivity : BaseActivity<ActivityDetailFlareBinding>() {

    private lateinit var analyzer: AudioAnalyzer
    private var isFlashing = false
    private var lastSoundTime = 0L


    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        analyzer = AudioAnalyzer { volume ->
            runOnUiThread{
                if(volume>1000) flashScreen(volume)
            }
        }
        analyzer.start()
    }

    override fun setUpViews() {
        super.setUpViews()

        binding.backButton.setOnClickListener {
            finish()
            analyzer.stop()
        }

    }

    @SuppressLint("ResourceType")
    private fun flashScreen(volume:Int){
        val threshold = 2000

        if(volume>threshold){
            lastSoundTime = System.currentTimeMillis()
            if (!isFlashing){
                isFlashing = true
                startFlashing()
            }
        }
    }

    private fun startFlashing() {
        Handler(Looper.getMainLooper()).post(object : Runnable {
            override fun run() {
                val now = System.currentTimeMillis()

                if (now - lastSoundTime > 500) {
                    binding.background.setBackgroundColor(Color.TRANSPARENT)
                    isFlashing = false
                    return
                }

                val color = flashColors.random()
                binding.background.setBackgroundColor(color)

                Handler(Looper.getMainLooper()).postDelayed(this, 100)
            }
        })
    }

    override fun getViewBinding(): ActivityDetailFlareBinding {
        return ActivityDetailFlareBinding.inflate(layoutInflater)
    }
}