package com.flash.disco.flashdiscolight

import android.Manifest
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.databinding.ActivityColorsBinding
import com.flash.disco.flashdiscolight.databinding.ActivitySmoothBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.data.generateRandomColorList
import com.flash.disco.flashdiscolight.ui.utils.SoundDetector

class SmoothActivity : BaseActivity<ActivitySmoothBinding>() {

    private var isBlinking = false
    private val handler = Handler(Looper.getMainLooper())
    private val flashRunnable = object : Runnable {
        override fun run() {
            val color = generateRandomColorList(1).first()
            binding.main.setBackgroundColor(color)
            handler.postDelayed(this, 200)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun setUpViews() {
        super.setUpViews()

        binding.backButton.setOnClickListener { finish() }
        backgroundBlinking()
    }


    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun backgroundBlinking() {
        val soundDetector = SoundDetector()

        soundDetector.startDetection { hasSound ->
            runOnUiThread {
                if (hasSound) {
                    if (!isBlinking) startBlinking()
                } else {
                    if (isBlinking) stopBlinking()
                }
            }
        }
    }

    private fun startBlinking() {
        handler.post(flashRunnable)
        isBlinking = true
    }

    private fun stopBlinking() {
        handler.removeCallbacks(flashRunnable)
        isBlinking = false
    }


    override fun getViewBinding(): ActivitySmoothBinding {
        return ActivitySmoothBinding.inflate(layoutInflater)
    }
}