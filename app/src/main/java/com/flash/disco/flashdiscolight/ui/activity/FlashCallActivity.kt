package com.flash.disco.flashdiscolight.ui.activity

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityFlashCallBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.fragment.dialog.PermissionCallStateFragment
import com.flash.disco.flashdiscolight.utils.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.reflect.KMutableProperty0

class FlashCallActivity : BaseActivity<ActivityFlashCallBinding>() {
    private var activate = false

    private var incomingPhoneOn=false
    private var vibrateOn=false
    private var muteOn=false
    private var batteryOn=false
    private var allDayOn=false

    private var isBlinking = false
    private var blinkJob: Job? = null

    override fun getViewBinding(): ActivityFlashCallBinding = ActivityFlashCallBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

    }

    override fun setUpViews() {
        binding.switchIncoming.setOnClickListener {
            setUpSwitch(binding.switchIncoming,binding.thumbImcomingPhone,::incomingPhoneOn)
        }

        binding.switchVibrate.setOnClickListener {
            setUpSwitch(binding.switchVibrate,binding.thumbVibrate,::vibrateOn)
        }

        binding.switchBattery.setOnClickListener {
            setUpSwitch(binding.switchBattery,binding.thumbBattery,::batteryOn)
        }

        binding.switchMute.setOnClickListener {
            setUpSwitch(binding.switchMute,binding.thumbMute,::muteOn)
        }

        binding.switchAllDay.setOnClickListener {
            setUpSwitch(binding.switchAllDay,binding.thumbAllDay,::allDayOn)
        }

        binding.sliderFlashOn.addOnChangeListener { slider, value, fromUser ->
            binding.valueFlashOn.text = value.toInt().toString() + " ms"
        }

        binding.sliderFlashOff.addOnChangeListener { slider, value, fromUser ->
            binding.valueFlashOff.text = value.toInt().toString() + " ms"
        }

        binding.onOffBtn.setOnClickListener {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)== PackageManager.PERMISSION_GRANTED){
                if(!activate){
                    binding.onOffBtn.setImageResource(R.drawable.btn_activate_flash_call)
                    binding.deactivateLayer.visibility=View.GONE
                    binding.bgActivateBtn.visibility=View.VISIBLE
                }
                else{
                    binding.onOffBtn.setImageResource(R.drawable.btn_deactivate_flash_call)
                    binding.deactivateLayer.visibility=View.VISIBLE
                    binding.bgActivateBtn.visibility=View.GONE
                }
                activate=!activate
            }
            else{
                val dialog = PermissionCallStateFragment()
                dialog.show(supportFragmentManager, "PermissionCallStateDialog")
            }
        }

        binding.testBtn.setOnClickListener {
            if (!isBlinking){
                startBlinking(binding.sliderFlashOn.value.toLong(),binding.sliderFlashOff.value.toLong())
                binding.testBtn.text= getString(R.string.stop)
                binding.sliderFlashOn.isEnabled = false
                binding.sliderFlashOff.isEnabled = false
            }
            else{
                stopBlinking()
                binding.sliderFlashOn.isEnabled = true
                binding.sliderFlashOff.isEnabled = true

                binding.testBtn.text= getString(R.string.test)
            }

        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    fun setUpSwitch(switch: View, thumb: View,isOnRef: KMutableProperty0<Boolean>){
        val distance = switch.width - thumb.width - 10.dp
        val toX = if (!isOnRef.get()) distance.toFloat() else 0f

        thumb.animate()
            .translationX(toX)
            .setDuration(200)
            .start()

        switch.setBackgroundResource(
            if (!isOnRef.get()) R.drawable.bg_switch_on else R.drawable.bg_switch_off
        )

        isOnRef.set(!isOnRef.get())
    }

    fun startBlinking(flashOnDuration: Long, flashOffDuration: Long) {
        stopBlinking()
        isBlinking = true

        val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.first()

        blinkJob = CoroutineScope(Dispatchers.Default).launch {
            try {
                while (isBlinking) {
                    cameraManager.setTorchMode(cameraId, true)
                    delay(flashOnDuration)
                    cameraManager.setTorchMode(cameraId, false)
                    delay(flashOffDuration)
                }
            } catch (e: CameraAccessException) {
                e.printStackTrace()
            }
        }
    }

    fun stopBlinking() {
        isBlinking = false
        blinkJob?.cancel()

        try {
            val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.first()
            cameraManager.setTorchMode(cameraId, false)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopBlinking()
    }
}