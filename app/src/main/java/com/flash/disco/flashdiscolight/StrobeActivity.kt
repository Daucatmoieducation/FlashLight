package com.flash.disco.flashdiscolight

import android.Manifest
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.databinding.ActivityStrobeBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.data.generateRandomColorList
import com.flash.disco.flashdiscolight.ui.utils.SoundDetector

class StrobeActivity : BaseActivity<ActivityStrobeBinding>() {

    private var isBlinking = false
    private val handler = Handler(Looper.getMainLooper())
    private var color = Color.WHITE

    private val flashRunnable = object : Runnable {
        override fun run() {
            binding.main.setBackgroundColor(color)
            handler.postDelayed({
                binding.main.setBackgroundColor(Color.BLACK)
            }, 50)
            handler.postDelayed(this, 80)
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
        binding.changeColorButton.setOnClickListener {
            color = generateRandomColorList(1).first()
            binding.changeColorButton.setCardBackgroundColor(color)
        }
    }


    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun backgroundBlinking() {
        val soundDetector = SoundDetector()

        soundDetector.startDetection { hasSound ->
            runOnUiThread {
                if (color != Color.WHITE && hasSound) {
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


    override fun getViewBinding(): ActivityStrobeBinding {
        return ActivityStrobeBinding.inflate(layoutInflater)
    }
}