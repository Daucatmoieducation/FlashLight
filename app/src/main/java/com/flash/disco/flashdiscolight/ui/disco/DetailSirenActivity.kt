package com.flash.disco.flashdiscolight.ui.disco

import android.graphics.Color
import android.os.Bundle
import android.os.Looper
import android.view.View
import com.flash.disco.flashdiscolight.databinding.ActivityDetailSirenBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import android.os.Handler
import android.view.WindowManager
import android.widget.ImageView

class DetailSirenActivity : BaseActivity<ActivityDetailSirenBinding>() {

    private var blinkHandler: Handler? = null
    private var blinkRunnable: Runnable? = null
    private var isBlinkingColor = false
    private var previousBtn:ImageView? = null

    override fun getViewBinding(): ActivityDetailSirenBinding = ActivityDetailSirenBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        window.apply {
            // Cho phép layout tràn lên status bar
            decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    )
            // Làm status bar trong suốt
            statusBarColor = Color.TRANSPARENT
        }
//        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

    }

    override fun setUpViews() {
        super.setUpViews()
        val red = Color.RED
        val blue = Color.BLUE
        val black=Color.BLACK
        val yellow=Color.YELLOW
        val green=Color.GREEN
        val orange=Color.rgb(255, 165, 0)

        binding.alertBtn.setOnClickListener {
            stopBlinkingColorFade()
            previousBtn?.visibility = View.GONE
            previousBtn = binding.dotAlert
            previousBtn?.visibility = View.VISIBLE
            startBlinkingColorFade(red, black, 1000, 100)
        }

        binding.carBtn.setOnClickListener {
            stopBlinkingColorFade()
            previousBtn?.visibility = View.GONE
            previousBtn = binding.dotCar
            previousBtn?.visibility = View.VISIBLE
            startBlinkingColorFade(red,blue, 400, 20)
        }
        binding.cautionBtn.setOnClickListener {
            stopBlinkingColorFade()
            previousBtn?.visibility = View.GONE
            previousBtn = binding.dotCaution
            previousBtn?.visibility = View.VISIBLE
            startBlinkingColorFade(black, yellow, 600, 200)
        }
        binding.nuclearBtn.setOnClickListener {
            stopBlinkingColorFade()
            previousBtn?.visibility = View.GONE
            previousBtn = binding.dotNuclear
            previousBtn?.visibility = View.VISIBLE
            startBlinkingColorFade(black, green, 1000, 300)
        }
        binding.fireBtn.setOnClickListener {
            stopBlinkingColorFade()
            previousBtn?.visibility = View.GONE
            previousBtn = binding.dotFire
            previousBtn?.visibility = View.VISIBLE
            startBlinkingColorFade(red, orange, 200, 10)
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    fun startBlinkingColorFade(
        color1: Int,
        color2: Int,
        duration: Long,
        interval: Long
    ) {
        val view1=binding.viewColor1
        val view2=binding.viewColor2
        isBlinkingColor = true

        view1.setBackgroundColor(color1)
        view2.setBackgroundColor(color2)

        view1.alpha = 1f
        view2.alpha = 0f

        view1.visibility = View.VISIBLE
        view2.visibility = View.VISIBLE

        var showingFirst = true

        blinkHandler = Handler(Looper.getMainLooper())
        blinkRunnable = object : Runnable {
            override fun run() {
                if (!isBlinkingColor) {
                    view1.animate().cancel()
                    view2.animate().cancel()
                    view1.alpha = 0f
                    view2.alpha = 0f
                    view1.visibility = View.GONE
                    view2.visibility = View.GONE
                    return
                }

                val currentView = if (showingFirst) view1 else view2
                val nextView = if (showingFirst) view2 else view1

                nextView.animate().cancel()
                nextView.alpha = 0f

                val fadeIn = nextView.animate()
                    .alpha(0.8f)
                    .setDuration(duration / 2)

                val fadeOut = currentView.animate()
                    .alpha(0f)
                    .setDuration(duration / 2)
                    .withEndAction {
                        showingFirst = !showingFirst
                        blinkHandler?.postDelayed(this, interval)
                    }

                fadeIn.start()
                fadeOut.start()
            }
        }

        blinkHandler?.post(blinkRunnable!!)
    }

    fun stopBlinkingColorFade() {
        isBlinkingColor = false
        blinkHandler?.removeCallbacksAndMessages(null)
    }
}