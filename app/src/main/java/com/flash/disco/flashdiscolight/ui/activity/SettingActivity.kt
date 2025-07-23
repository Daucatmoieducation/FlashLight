package com.flash.disco.flashdiscolight.ui.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivitySettingBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.utils.dp

class SettingActivity : BaseActivity<ActivitySettingBinding>() {

    private var isAutomaticOn = false
    private var isStayOn=false

    override fun getViewBinding(): ActivitySettingBinding {
        return  ActivitySettingBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
    }

    override fun setUpViews() {
        binding.switchAutomatic.setOnClickListener {
            val distance = binding.switchAutomatic.width - binding.thumbAutomatic.width - 10.dp

            val toX = if (!isAutomaticOn) distance.toFloat() else 0f

            binding.thumbAutomatic.animate()
                .translationX(toX)
                .setDuration(200)
                .start()

            binding.switchAutomatic.setBackgroundResource(
                if(!isAutomaticOn) R.drawable.bg_switch_on else R.drawable.bg_switch_off
            )
            isAutomaticOn = !isAutomaticOn
        }

        binding.switchStay.setOnClickListener {
            val distance = binding.switchStay.width - binding.thumbStay.width - 10.dp

            val toX = if (!isStayOn) distance.toFloat() else 0f

            binding.thumbStay.animate()
                .translationX(toX)
                .setDuration(200)
                .start()

            binding.switchStay.setBackgroundResource(
                if(!isStayOn) R.drawable.bg_switch_on else R.drawable.bg_switch_off
            )
            isStayOn = !isStayOn
        }
        binding.backButton.setOnClickListener { finish() }
    }
}