package com.flash.disco.flashdiscolight.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.R.drawable.ic_down
import com.flash.disco.flashdiscolight.R.drawable.ic_light
import com.flash.disco.flashdiscolight.R.drawable.ic_up
import com.flash.disco.flashdiscolight.databinding.ActivityTextLightBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.google.android.material.bottomsheet.BottomSheetBehavior

class TextLightActivity : BaseActivity<ActivityTextLightBinding>() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun setUpViews() {
        val bottomSheetBehavior: BottomSheetBehavior<FrameLayout> = BottomSheetBehavior.from(binding.standardBottomSheet)

        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED

        bottomSheetBehavior.isDraggable = false

        binding.toolBarBackButton.setOnClickListener {
            finish()
        }

//        binding.preview.setOnClickListener {
//            binding.editTextLight.editTextLight.visibility = View.GONE
//            binding.textLightBar.visibility = View.GONE
//        }

        binding.dragHandle.setOnClickListener {
            if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_EXPANDED) {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
                binding.dragHandle.setImageResource(ic_up)
                binding.editTextLight.editTextLight.visibility = View.GONE
                binding.textLightBar.visibility = View.GONE
            } else {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                binding.dragHandle.setImageResource(ic_down)
                binding.editTextLight.editTextLight.visibility = View.VISIBLE
                binding.textLightBar.visibility = View.VISIBLE
            }
        }

    }

    override fun getViewBinding(): ActivityTextLightBinding {
        return ActivityTextLightBinding.inflate(layoutInflater)
    }
}