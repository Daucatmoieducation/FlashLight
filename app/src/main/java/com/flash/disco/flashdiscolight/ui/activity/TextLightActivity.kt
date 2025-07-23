package com.flash.disco.flashdiscolight.ui.activity

import android.graphics.Color
import android.os.Bundle
import android.text.TextPaint
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.R.drawable.ic_down
import com.flash.disco.flashdiscolight.R.drawable.ic_up
import com.flash.disco.flashdiscolight.databinding.ActivityTextLightBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.skydoves.colorpickerview.ColorPickerDialog
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TextLightActivity : BaseActivity<ActivityTextLightBinding>() {

    private var currentColor: Int = Color.parseColor("#FFFFFF")
    private var blinkDelay: Long = 1000
    private var textSize: Int = 0
    private var isShowing: Boolean = true
    private lateinit var textColorViews: List<View>
    private lateinit var bgColorViews: List<View>

    private lateinit var bottomSheetBehavior: BottomSheetBehavior<FrameLayout>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ViewCompat.setOnApplyWindowInsetsListener(binding.standardBottomSheet) { view, insets ->
            val topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            view.translationY = -topInset.toFloat()
            insets
        }

        bottomSheetBehavior = BottomSheetBehavior.from(binding.standardBottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        bottomSheetBehavior.isDraggable = false

        setToolBar()
        binding.text.post {
            rotateTextView()
        }

    }

    private fun setToolBar() {
        binding.toolBar.toolbarTitle.text = "Text Light"
        binding.toolBar.preview.visibility = View.VISIBLE
    }

    override fun setUpViews() {

        textColorViews = listOf(
            binding.editTextLight.firstTextColor,
            binding.editTextLight.secondTextColor,
            binding.editTextLight.thrTextColor,
            binding.editTextLight.fourTextColor,
            binding.editTextLight.fTextColor,
            binding.editTextLight.sixTextColor,
            binding.editTextLight.moreTextColor
        )
        bgColorViews = listOf(
            binding.editTextLight.firstBgColor,
            binding.editTextLight.secondBgColor,
            binding.editTextLight.thrBgColor,
            binding.editTextLight.fourBgColor,
            binding.editTextLight.fBgColor,
            binding.editTextLight.sixBgColor,
            binding.editTextLight.moreBgColor
        )

        textSize = binding.editTextLight.textSize.value.toInt()



        binding.toolBar.backButton.setOnClickListener {
            finish()
        }

        binding.toolBar.preview.setOnClickListener {
            startBlinking(blinkDelay, binding.text, currentColor)
        }

        binding.dragHandle.setOnClickListener {
            isShowing = !isShowing
            previewStarting(false, isShowing)
        }


        binding.editTextLight.textInput.addTextChangedListener {
            binding.text.text = it.toString()
            binding.text.post {
                updateAutoTextSize()
            }

        }



        binding.editTextLight.textSize.addOnChangeListener { _, value, _ ->
            binding.editTextLight.textSizeText.text = value.toInt().toString()
            textSize = value.toInt()
            binding.text.post {
                updateAutoTextSize()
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

        onClickColor()

    }

    private fun previewStarting(isPreview: Boolean = false, isShowing: Boolean = true) {
        if (isShowing) showBottomSheet() else hideBottomSheet(isPreview)
    }

    private fun showBottomSheet() {
        blinkJob?.cancel()
        binding.toolBarLayout.visibility = View.VISIBLE
        bottomSheetBehavior.state =
            BottomSheetBehavior.STATE_EXPANDED
        binding.dragHandle.setImageResource(ic_down)
        binding.editTextLight.editTextLight.visibility = View.VISIBLE
        binding.editTextLightLayout.setBackgroundResource(R.drawable.bg_edit_text_light)
    }

    private fun hideBottomSheet(isPreview: Boolean) {
        bottomSheetBehavior.state =
            BottomSheetBehavior.STATE_COLLAPSED
        binding.dragHandle.setImageResource(ic_up)
        binding.editTextLight.editTextLight.visibility = View.GONE
        if (isPreview) {
            binding.toolBarLayout.visibility = View.GONE
            binding.editTextLightLayout.setBackgroundResource(R.color.transparent)
        }
    }

    private fun getTextSizeByPercentage(
        textView: TextView,
        text: String,
        percentage: Float
    ): Float {

        val scaleFactor = 0.4f
        val availableLength =
            textView.height.toFloat() - textView.paddingTop - textView.paddingBottom
        if (availableLength <= 0 || text.isEmpty()) return 10f

        val targetLength = availableLength * (percentage / 10f) * scaleFactor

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

    private fun startBlinking(time: Long, textView: TextView, altColorInt: Int) {
        binding.toolBarLayout.visibility = View.GONE

        previewStarting(true, isShowing = false)

        blinkJob?.cancel()
        val primaryTextColor = ContextCompat.getColor(this, R.color.black)

        blinkJob = CoroutineScope(Dispatchers.Main).launch {
            var isPrimary = true
            while (isActive) {
                textView.setTextColor(if (isPrimary) primaryTextColor else altColorInt)
                isPrimary = !isPrimary
                delay(time)
            }
        }
        isShowing = false
    }

    private fun onClickColor() {
        (textColorViews + bgColorViews).forEach { view ->
            view.setOnClickListener {
                colorClicked(it)
            }
        }
    }

    private fun colorClicked(view: View) {
        when (view.id) {
            R.id.first_text_color -> applyColor(
                Color.parseColor("#FFFFFF"),
                binding.editTextLight.firstTextColor
            )

            R.id.second_text_color -> applyColor(
                Color.parseColor("#24FDAF"),
                binding.editTextLight.secondTextColor
            )

            R.id.thr_text_color -> applyColor(
                Color.parseColor("#0094FF"),
                binding.editTextLight.thrTextColor
            )

            R.id.four_text_color -> applyColor(
                Color.parseColor("#FFEA2C"),
                binding.editTextLight.fourTextColor
            )

            R.id.f_text_color -> applyColor(
                Color.parseColor("#E85EFE"),
                binding.editTextLight.fTextColor
            )

            R.id.six_text_color -> applyColor(
                Color.parseColor("#FF395D"),
                binding.editTextLight.sixTextColor
            )

            R.id.more_text_color -> showColorPicker()

            R.id.more_bg_color -> showColorPicker(true)
            R.id.first_bg_color -> applyColor(
                Color.parseColor("#000000"),
                binding.editTextLight.firstBgColor,
                true
            )

            R.id.second_bg_color -> applyColor(
                Color.parseColor("#410047"),
                binding.editTextLight.secondBgColor,
                true
            )

            R.id.thr_bg_color -> applyColor(
                Color.parseColor("#940000"),
                binding.editTextLight.thrBgColor,
                true
            )

            R.id.four_bg_color -> applyColor(
                Color.parseColor("#002B9B"),
                binding.editTextLight.fourBgColor,
                true
            )

            R.id.f_bg_color -> applyColor(
                Color.parseColor("#C6CA00"),
                binding.editTextLight.fBgColor,
                true
            )

            R.id.six_bg_color -> applyColor(
                Color.parseColor("#3E8C00"),
                binding.editTextLight.sixBgColor,
                true
            )
        }
    }

    private fun applyColor(color: Int, view: View, isBackground: Boolean = false) {
        if (!isBackground) {
            currentColor = color
            binding.text.setTextColor(color)
            clearClickedColor(textColorViews)
        } else {
            binding.main.setBackgroundColor(color)
            clearClickedColor(bgColorViews)
        }

        view.setPadding(4)
        view.setBackgroundResource(R.drawable.bg_color_clicked)
    }

    private fun clearClickedColor(views: List<View>) {
        for (view in views) {
            view.setPadding(0)
            view.background = null
        }
    }

    private fun View.setPadding(dp: Int) {
        val px = (dp * context.resources.displayMetrics.density + 0.5f).toInt()
        setPadding(px, px, px, px)
    }

    private fun showColorPicker(isBackground: Boolean = false) {
        ColorPickerDialog.Builder(this)
            .setTitle("ColorPickerDialog")
            .setPositiveButton("Confirm", ColorEnvelopeListener { envelope, _ ->
                val selectedColor = envelope.color
                if (!isBackground) binding.text.setTextColor(selectedColor)
                else binding.main.setBackgroundColor(selectedColor)
            })
            .setNegativeButton("Cancel") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .attachAlphaSlideBar(true)
            .attachBrightnessSlideBar(true)
            .setBottomSpace(12)
            .show()
    }

    private fun rotateTextView() {
        binding.text.rotation = 90f
        val rotateWith = binding.rotatedContainer.height
        val rotateHeight = binding.rotatedContainer.width

        val params = FrameLayout.LayoutParams(rotateWith, rotateHeight).apply {
            gravity = Gravity.CENTER
        }
        binding.text.layoutParams = params
    }

    private fun updateAutoTextSize() {
        val text = binding.editTextLight.textInput.text.toString()
        val size = getTextSizeByPercentage(binding.text, text, textSize.toFloat())
        binding.text.textSize = size
    }


    override fun getViewBinding(): ActivityTextLightBinding {
        return ActivityTextLightBinding.inflate(layoutInflater)
    }
}