package com.flash.disco.flashdiscolight.ui.disco

import android.Manifest
import android.annotation.SuppressLint
import android.os.Bundle
import androidx.annotation.RequiresPermission
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.databinding.ActivityDetailGradientBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.manager.AudioAnalyzer
import com.flash.disco.flashdiscolight.ui.manager.GradientBackgroundView

class DetailGradientActivity : BaseActivity<ActivityDetailGradientBinding>() {

    private lateinit var gradientBackgroundView: GradientBackgroundView
    private lateinit var analyzer: AudioAnalyzer
    private var isFlashing = false
    private var lastSoundTime = 0L
    private var gradientMode =0


    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root, null)
        ViewCompat.setOnApplyWindowInsetsListener(binding.backButton) { v, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(0, statusBarInsets.top, 0, 0)
            insets
        }
        gradientBackgroundView = binding.gradientBackgroundView

        analyzer = AudioAnalyzer { volume ->
            runOnUiThread {
                flashScreen(volume)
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

        binding.gradientModeTxt.setOnClickListener {
            gradientMode = (gradientMode + 1) % 3
            binding.gradientModeTxt.text="${gradientMode+1}"
            gradientBackgroundView.switchGradientMode()
        }

    }

    @SuppressLint("ResourceType")
    private fun flashScreen(volume: Int) {
        val threshold = 1000

        if (volume > threshold) {
            lastSoundTime = System.currentTimeMillis()
            isFlashing = true
            gradientBackgroundView.generateGradientColors()
        }
    }

    override fun getViewBinding(): ActivityDetailGradientBinding {
        return ActivityDetailGradientBinding.inflate(layoutInflater)
    }

}