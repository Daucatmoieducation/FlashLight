package com.flash.disco.flashdiscolight.ui.activity

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.GridLayoutManager
import com.flash.disco.flashdiscolight.databinding.ActivityTextLightBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.adapter.TextColorAdapter
import com.flash.disco.flashdiscolight.ui.data.BgColorList
import com.flash.disco.flashdiscolight.ui.data.TextColorList
import com.google.android.material.bottomsheet.BottomSheetBehavior

class TextLightActivity : BaseActivity<ActivityTextLightBinding>() {

    private lateinit var bottomSheet: BottomSheetBehavior<FrameLayout>
    private lateinit var colorAnimator: ObjectAnimator

    private var speed = 0
    private var isBlinking = false
    private var currentColor = Color.WHITE


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setToolBarAndBottomSheet()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun setUpViews() {
        super.setUpViews()


        binding.dragHandle.setOnClickListener {
            if (bottomSheet.state == BottomSheetBehavior.STATE_COLLAPSED)
                showBottomSheet()
            else
                hideBottomSheet()
        }

        preview()

        //show and setup click color
        setUpTextColor()
        setUpBgColor()

        updateTextSize() // update text size
        setUpText()// update text after input
        updateBrightness() // update brightness
        speedBlinking()//update speed

    }

    private fun setUpText() {
        binding.textInput.addTextChangedListener {
            binding.yourText.text = it.toString()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun updateTextSize() {
        //scale follow default slider value
        var ratio = 0.5f + (binding.textSizeSlider.value - 1f) / 18f
        binding.yourText.scaleX = ratio
        binding.yourText.scaleY = ratio

        //update text size
        binding.textSizeSlider.addOnChangeListener { _, value, _ ->
            ratio = 0.5f + (value - 1f) / 18f

            val minSize = (12f * ratio).toInt().coerceAtLeast(12)
            val maxSize = (120f * ratio).toInt().coerceAtLeast(minSize + 1)

            binding.yourText.setAutoSizeTextTypeUniformWithConfiguration(
                minSize, maxSize, 2, TypedValue.COMPLEX_UNIT_SP
            )
            binding.yourText.scaleX = ratio
            binding.yourText.scaleY = ratio

            binding.textSizeValue.text = value.toInt().toString() //update text size
        }

    }

    private fun showBottomSheet() {
        bottomSheet.state = BottomSheetBehavior.STATE_EXPANDED
        binding.dragHandle.rotation = 0f

        binding.toolBarLayout.visibility = View.VISIBLE // show toolbar after preview
        if (isBlinking) {
            colorAnimator.cancel() // stop blinking
            binding.yourText.setTextColor(currentColor) //reset color
        }

    }

    private fun hideBottomSheet() {
        bottomSheet.state = BottomSheetBehavior.STATE_COLLAPSED
        binding.dragHandle.rotation = 180f
    }

    private fun preview() {
        binding.toolBar.preview.setOnClickListener {
            hideBottomSheet()
            binding.toolBarLayout.visibility = View.GONE

            //start blinking
            blinkYourText()
            isBlinking = true
        }
    }


    private fun setToolBarAndBottomSheet() {
        binding.toolBar.preview.visibility = View.VISIBLE
        binding.toolBar.titleBar.text = "Text Light"
        binding.toolBar.backButton.visibility = View.VISIBLE
        bottomSheet = BottomSheetBehavior.from(binding.bottomSheet)
        bottomSheet.isDraggable = false

        bottomSheet.state = BottomSheetBehavior.STATE_EXPANDED

        binding.toolBar.backButton.setOnClickListener {
            finish()
        }
    }


    private fun setUpTextColor() {
        val recyclerView = binding.textColorRecycler

        recyclerView.layoutManager = GridLayoutManager(this, 7)

        recyclerView.adapter = TextColorAdapter(TextColorList.colors) { color ->
            binding.yourText.setTextColor(color)
            currentColor = color
        }
    }

    private fun setUpBgColor() {
        val recyclerView = binding.bgColorRecycler

        recyclerView.layoutManager = GridLayoutManager(this, 7)

        recyclerView.adapter = TextColorAdapter(BgColorList.colors) { color ->
            binding.main.setBackgroundColor(color)
        }
    }

    private fun updateBrightness() {
        val layoutParams = window.attributes

        binding.brightnessSlider.addOnChangeListener { _, value, _ ->
            layoutParams.screenBrightness = value / 100f
            window.attributes = layoutParams

            binding.brightnessValue.text = value.toInt().toString()
        }
    }

    private fun speedBlinking() {
        speed = binding.speedSlider.value.toInt()
        binding.speedSlider.addOnChangeListener { _, value, _ ->
            speed = value.toInt()
            binding.speedValue.text = value.toInt().toString()
        }
    }

    @SuppressLint("Recycle", "ObjectAnimatorBinding")
    private fun blinkYourText() {
        val colorFrom = currentColor
        val colorTo = Color.BLACK
        colorAnimator = ObjectAnimator.ofArgb(
            binding.yourText,
            "textColor",
            colorFrom,
            colorTo
        ).apply {
            duration = 100 * speed.toLong()
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }
        colorAnimator.start()
    }


    override fun getViewBinding(): ActivityTextLightBinding {
        return ActivityTextLightBinding.inflate(layoutInflater)
    }
}