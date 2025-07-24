package com.flash.disco.flashdiscolight.ui.activity

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.os.Bundle
import com.flash.disco.flashdiscolight.DemoActivity
import com.flash.disco.flashdiscolight.databinding.ActivityHomeBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.disco.DiscoLightActivity
import com.flash.disco.flashdiscolight.ui.manager.CompassManager
import com.flash.disco.flashdiscolight.utils.FlashSettings

class HomeActivity : BaseActivity<ActivityHomeBinding>() {

    private lateinit var compassManager: CompassManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        compassManager = CompassManager(this){ azimuth, direction ->
            binding.compassLayout.rotation = -azimuth
            binding.degree.text = "${azimuth.toInt()}°"
            binding.degreeText.text = direction
        }
    }

    //Compass
    override fun onResume() {
        super.onResume()
        compassManager.start()
        checkSwitchState()
    }


    override fun onPause() {
        super.onPause()
        compassManager.stop()
    }

    //OnClick
    override fun setUpViews() {
        binding.textLight.setOnClickListener {
            val intent = Intent(this, TextLightActivity::class.java)
            startActivity(intent)
        }
        binding.morseCode.setOnClickListener{
            startActivity(Intent(this,MorseCodeActivity::class.java))
        }
        binding.discoLight.setOnClickListener{
            startActivity(Intent(this,DiscoLightActivity::class.java))
        }
        binding.homeSetting.setOnClickListener{
            startActivity(Intent(this,SettingActivity::class.java))
        }
        binding.flashCall.setOnClickListener{
            startActivity(Intent(this,FlashCallActivity::class.java))
        }
        binding.flashLight.setOnClickListener{
            startActivity(Intent(this,FlashLightActivity::class.java))
        }
        binding.fluidSimulation.setOnClickListener{
            startActivity(Intent(this,DemoActivity::class.java))
        }
    }

    override fun getViewBinding(): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(layoutInflater)
    }

    private fun checkSwitchState(){
        val isAutomaticOn = FlashSettings.get(this, "automatic")
        if(isAutomaticOn){
            val cameraManager= getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId=cameraManager.cameraIdList.first()
            cameraManager.setTorchMode(cameraId,true)
        }
    }
}