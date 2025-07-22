package com.flash.disco.flashdiscolight.ui.activity

import android.os.Bundle
import android.text.TextPaint
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.R.drawable.ic_down
import com.flash.disco.flashdiscolight.R.drawable.ic_up
import com.flash.disco.flashdiscolight.databinding.ActivityTextLightBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.google.android.material.bottomsheet.BottomSheetBehavior
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TextLightActivity : BaseActivity<ActivityTextLightBinding>() {

    private var blinkDelay: Long = 1000
    private var textSize: Int = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding.text.post {
            val textView = binding.text
            val container = binding.rotatedContainer

            val rotatedWidth = container.height
            val rotatedHeight = container.width

            textView.rotation = 90f

            val params = FrameLayout.LayoutParams(rotatedWidth, rotatedHeight)
            params.gravity = Gravity.CENTER
            textView.layoutParams = params
        }


    }

    override fun setUpViews() {
        textSize = binding.editTextLight.textSize.value.toInt()

        val bottomSheetBehavior: BottomSheetBehavior<FrameLayout> =
            BottomSheetBehavior.from(binding.standardBottomSheet)

        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED

        bottomSheetBehavior.isDraggable = false

        binding.toolBarBackButton.setOnClickListener {
            finish()
        }

        binding.preview.setOnClickListener {
            binding.standardBottomSheet.visibility = View.GONE
            binding.textLightBar.visibility = View.GONE
            startBlinking(blinkDelay, binding.text, R.color.black)
        }

        binding.dragHandle.setOnClickListener {
            if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_EXPANDED) {
                binding.topAppBar.visibility = View.GONE
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
                binding.dragHandle.setImageResource(ic_up)
                binding.editTextLight.editTextLight.visibility = View.GONE
            } else {
                binding.topAppBar.visibility = View.VISIBLE
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                binding.dragHandle.setImageResource(ic_down)
                binding.editTextLight.editTextLight.visibility = View.VISIBLE
            }
        }


        binding.editTextLight.textInput.addTextChangedListener {
            val text = it.toString()
            binding.text.text = text
            binding.text.post {
                val textSize = getTextSizeByPercentage(binding.text, text, textSize.toFloat())
                binding.text.textSize = textSize
            }

        }



        binding.editTextLight.textSize.addOnChangeListener { _, value, _ ->
            val text = binding.editTextLight.textInput.text.toString()
            binding.editTextLight.textSizeText.text = value.toInt().toString()
            textSize = value.toInt()
            binding.text.post {
                val textSize = getTextSizeByPercentage(binding.text, text, textSize.toFloat())
                binding.text.textSize = textSize
            }
        }


        binding.editTextLight.brightness.addOnChangeListener { _, value, _ ->
            binding.editTextLight.brightnessText.text = value.toInt().toString()
            val layoutParams = window.attributes
            layoutParams.screenBrightness = value * 0.01.toFloat()
            window.attributes = layoutParams
        }

        binding.editTextLight.speed.addOnChangeListener { _, value, _ ->
            binding.editTextLight.speedText.text = value.toInt().toString()
            blinkDelay = (value * 200).toLong()
        }


    }

    private fun getTextSizeByPercentage(
        textView: TextView,
        text: String,
        percentage: Float
    ): Float {

        val scaleFactor = 0.6f
        val availableLength = textView.height.toFloat() - textView.paddingTop - textView.paddingBottom
        if (availableLength <= 0 || text.isEmpty()) return 10f

        val targetLength = availableLength * (percentage / 10f)*scaleFactor

        val paint = TextPaint(textView.paint)

        var bestSize = 10f
        var testSize = 10f
        while (testSize <= 200f) {
            paint.textSize = testSize
            val measuredLength = paint.measureText(text)
            if (measuredLength > targetLength) {
                break
            }
            bestSize = testSize
            testSize += 1f
        }

        return bestSize
    }




    private var blinkJob: Job? = null

    private fun startBlinking(time: Long, textView: TextView, colorRes: Int) {
        blinkJob?.cancel()

        val primaryTextColor = ContextCompat.getColor(this, R.color.primary_text)
        val altColor = ContextCompat.getColor(this, colorRes)

        blinkJob = CoroutineScope(Dispatchers.Main).launch {
            var isPrimary = true
            while (isActive) {
                textView.setTextColor(if (isPrimary) primaryTextColor else altColor)
                isPrimary = !isPrimary
                delay(time)
            }
        }
    }


    override fun getViewBinding(): ActivityTextLightBinding {
        return ActivityTextLightBinding.inflate(layoutInflater)
    }
}