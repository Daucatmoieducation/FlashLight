package com.flash.disco.flashdiscolight.ui.activity

import android.content.Context
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.view.View
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivitySettingBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.utils.FlashSettings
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

        restoreSwitchState()
    }

    override fun setUpViews() {
        binding.switchAutomatic.setOnClickListener {
            setSwitchUI(binding.switchAutomatic,binding.thumbAutomatic,!isAutomaticOn)
            if(isAutomaticOn){
                val cameraManager= getSystemService(Context.CAMERA_SERVICE) as CameraManager
                val cameraId=cameraManager.cameraIdList.first()
                cameraManager.setTorchMode(cameraId,false)
            }
            isAutomaticOn = !isAutomaticOn
            FlashSettings.save(this,"automatic",isAutomaticOn)
        }

        binding.switchStay.setOnClickListener {
            setSwitchUI(binding.switchStay,binding.thumbStay,!isStayOn)
            isStayOn = !isStayOn

            FlashSettings.save(this,"stay",isAutomaticOn)
        }
        binding.backButton.setOnClickListener { finish() }
    }

    private fun setSwitchUI(switch: View, thumb: View, isOn: Boolean){
        val distance = switch.width - thumb.width - 10.dp
        val toX = if (isOn) distance.toFloat() else 0f
        thumb.animate()
            .translationX(toX)
            .setDuration(200)
            .start()
        switch.setBackgroundResource(if (isOn) R.drawable.bg_switch_on else R.drawable.bg_switch_off)
    }

    private fun restoreSwitchState(){
        binding.root.post {
            isAutomaticOn = FlashSettings.get(this, "automatic")
            isStayOn = FlashSettings.get(this, "stay")
            setSwitchUI(binding.switchAutomatic, binding.thumbAutomatic, isAutomaticOn)
            setSwitchUI(binding.switchStay, binding.thumbStay, isStayOn)
        }
    }
}