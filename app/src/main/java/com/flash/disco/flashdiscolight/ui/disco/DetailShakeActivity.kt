package com.flash.disco.flashdiscolight.ui.disco


import android.Manifest
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.annotation.RequiresPermission
import com.flash.disco.flashdiscolight.databinding.ActivityDetailShakeBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.data.ColorList.flashColors
import com.flash.disco.flashdiscolight.ui.manager.startShakeDetection

class DetailShakeActivity : BaseActivity<ActivityDetailShakeBinding>() {
    private var isFlashing = false
    private var isShaking = false
    private lateinit var shakeListener: SensorEventListener

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)





        binding.notificationShake.alpha = 1f
        binding.notificationShake.visibility =  View.VISIBLE

    }

    override fun setUpViews() {
        super.setUpViews()

        binding.notificationShake.post {
            binding.notificationShake.animate()
                .alpha(0f)
                .setDuration(500)
                .setStartDelay(3000)
                .withEndAction {
                    binding.notificationShake.visibility = View.GONE
                }
                .start()
        }

        shakeListener = startShakeDetection(this) {
            isShaking = true

            Handler(Looper.getMainLooper()).postDelayed({
                isShaking = false
            }, 300)

            startFlashing()
        }

        binding.backButton.setOnClickListener {
            finish()
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        val sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensorManager.unregisterListener(shakeListener)
    }


    private fun startFlashing() {
        if (isFlashing) return
        isFlashing = true

        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                if (!isShaking) {
                    fadeOutAlpha()
                    isFlashing = false
                    return
                }

                val color = flashColors.random()
                binding.background.alpha = 1f
                binding.background.setBackgroundColor(color)
                handler.postDelayed(this, 70)
            }
        }

        handler.post(runnable)
    }



    private fun fadeOutAlpha() {
        val animator = ObjectAnimator.ofFloat(binding.background, "alpha", 1f, 0f)
        animator.duration = 500
        animator.start()
    }


    override fun getViewBinding(): ActivityDetailShakeBinding {
        return ActivityDetailShakeBinding.inflate(layoutInflater)
    }
}