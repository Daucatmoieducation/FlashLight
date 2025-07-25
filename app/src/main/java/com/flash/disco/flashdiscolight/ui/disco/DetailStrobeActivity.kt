package com.flash.disco.flashdiscolight.ui.disco

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresPermission
import androidx.core.graphics.toColorInt
import com.flash.disco.flashdiscolight.databinding.ActivityDetailStrobeBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.data.ColorList.flashColors
import com.flash.disco.flashdiscolight.ui.manager.AudioAnalyzer

class DetailStrobeActivity : BaseActivity<ActivityDetailStrobeBinding>() {

    private lateinit var analyzer: AudioAnalyzer
    private lateinit var buttonColor: GradientDrawable
    private var isFlashing = false
    private var lastSoundTime = 0L
    private var selectedColor: Int = Color.TRANSPARENT


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun setUpViews() {
        super.setUpViews()

        binding.backButton.setOnClickListener {
            buttonColor.setColor("#929292".toColorInt())
            finish()
            analyzer.stop()
        }

        binding.color.setOnClickListener {
            selectedColor = flashColors.random()
            buttonColor = binding.color.background as GradientDrawable
            buttonColor.setColor(selectedColor)
            if (!::analyzer.isInitialized) {
                analyzer = AudioAnalyzer { volume ->
                    runOnUiThread {
                        flashScreen(volume)
                    }
                }
                analyzer.start()
            }
        }

    }

    @SuppressLint("ResourceType")
    private fun flashScreen(volume: Int) {
        val threshold = 1000

        if (volume > threshold) {
            lastSoundTime = System.currentTimeMillis()
            if (!isFlashing) {
                isFlashing = true
                startFlashing()
            }
        }
    }

    private fun startFlashing() {
        var toggle = true
        Handler(Looper.getMainLooper()).post(object : Runnable {
            override fun run() {
                val now = System.currentTimeMillis()

                if (now - lastSoundTime > 100) {
                    isFlashing = false
                    binding.background.setBackgroundColor(Color.TRANSPARENT)
                    return
                }

                val displayColor = if (toggle) selectedColor else Color.BLACK
                toggle = !toggle
                binding.background.setBackgroundColor(displayColor)

                Handler(Looper.getMainLooper()).postDelayed(this, 60)
            }
        })
    }


    override fun getViewBinding(): ActivityDetailStrobeBinding {
        return ActivityDetailStrobeBinding.inflate(layoutInflater)
    }
}