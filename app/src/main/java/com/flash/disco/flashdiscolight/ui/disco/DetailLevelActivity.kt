package com.flash.disco.flashdiscolight.ui.disco

import android.Manifest
import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.widget.FrameLayout
import androidx.annotation.RequiresPermission
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.databinding.ActivityDetailLevelBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.data.ColorList.flashColors
import com.flash.disco.flashdiscolight.ui.manager.AudioAnalyzer

class DetailLevelActivity : BaseActivity<ActivityDetailLevelBinding>() {
    private lateinit var levelViews: List<FrameLayout>
    private lateinit var analyzer: AudioAnalyzer

    private var maxVolume = 3500
    private var minVolume = 300

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root, null)
        ViewCompat.setOnApplyWindowInsetsListener(binding.backButton) { v, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(0, statusBarInsets.top, 0, 0)
            insets
        }

        levelViews = listOf(
            binding.lv1, binding.lv2, binding.lv3, binding.lv4, binding.lv5,
            binding.lv6, binding.lv7, binding.lv8, binding.lv9, binding.lv10, binding.lv11
        ).reversed()

        analyzer = AudioAnalyzer { volume ->
            runOnUiThread{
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

    }

    private var currentColor: Int = flashColors.random()
    private var previousLevelCount: Int = 0

    private fun flashScreen(volume: Int) {
        if (volume < minVolume) {
            for (element in levelViews) {
                element.setBackgroundColor(Color.TRANSPARENT)
            }
            previousLevelCount = 0
        } else {
            val levelCount = ((volume - minVolume).toFloat() / (maxVolume - minVolume) * levelViews.size).toInt()
            val activeLevelCount = levelCount.coerceIn(1, levelViews.size)

            if (activeLevelCount != previousLevelCount) {
                currentColor = flashColors.random()
                previousLevelCount = activeLevelCount
            }

            for (i in levelViews.indices) {
                if (i < activeLevelCount) {
                    val alpha = (((activeLevelCount - i).toFloat() / activeLevelCount) * 500).toInt().coerceIn(50, 255)
                    val color = Color.argb(alpha, Color.red(currentColor), Color.green(currentColor), Color.blue(currentColor))
                    levelViews[i].setBackgroundColor(color)
                } else {
                    levelViews[i].setBackgroundColor(Color.TRANSPARENT)
                }
            }
        }
    }



    override fun getViewBinding(): ActivityDetailLevelBinding {
        return ActivityDetailLevelBinding.inflate(layoutInflater)
    }
}