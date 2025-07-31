package com.flash.disco.flashdiscolight

import android.Manifest
import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.databinding.ActivityFlareBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.data.generateRandomColorList
import com.flash.disco.flashdiscolight.ui.utils.SoundDetector

class FlareActivity : BaseActivity<ActivityFlareBinding>() {

    private var isBlinking = false
    private val handler = Handler(Looper.getMainLooper())
    private val flashRunnable = object : Runnable {
        override fun run() {
            val color = generateRandomColorList(1).first()
            binding.main.setBackgroundColor(color)
            handler.postDelayed(this, 100)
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
//        val colors = listOf(Color.BLACK) + generateRandomColorList(10) //random color
//        backgroundAnimator = ObjectAnimator.ofArgb(
//            binding.main,
//            "backgroundColor",
//            *colors.toIntArray()
//        ).apply {
//            duration = 200
//            repeatCount = ObjectAnimator.INFINITE
//            repeatMode = ObjectAnimator.RESTART
//            start()
//        }
        handler.post(flashRunnable)
        isBlinking = true

    }

    private fun stopBlinking() {
        handler.removeCallbacks(flashRunnable)
        binding.main.setBackgroundColor(Color.BLACK)
        isBlinking = false
    }


    override fun getViewBinding(): ActivityFlareBinding {
        return ActivityFlareBinding.inflate(layoutInflater)
    }
}