package com.flash.disco.flashdiscolight.ui.activity

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityFlashCallBinding
import com.flash.disco.flashdiscolight.service.FlashMonitorService
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.fragment.dialog.PermissionCallStateFragment
import com.flash.disco.flashdiscolight.utils.FlashSettings
import com.flash.disco.flashdiscolight.utils.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.jvm.java
import kotlin.reflect.KMutableProperty0
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat

class FlashCallActivity : BaseActivity<ActivityFlashCallBinding>() {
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

    override fun onResume() {
        super.onResume()
        restoreSwitchState()
        if(FlashMonitorService.isRunning){
            binding.onOffBtn.setImageResource(R.drawable.btn_activate_flash_call)
            binding.deactivateLayer.visibility=View.GONE
            binding.bgActivateBtn.visibility=View.VISIBLE
        }
    }


    override fun setUpViews() {
        binding.switchIncoming.setOnClickListener {
            setUpSwitch(binding.switchIncoming,binding.thumbImcomingPhone,::incomingPhoneOn,"incoming")
        }

        binding.switchVibrate.setOnClickListener {
            setUpSwitch(binding.switchVibrate,binding.thumbVibrate,::vibrateOn,"vibrate")
        }

        binding.switchBattery.setOnClickListener {
            setUpSwitch(binding.switchBattery,binding.thumbBattery,::batteryOn,"battery")
        }

        binding.switchMute.setOnClickListener {
            setUpSwitch(binding.switchMute,binding.thumbMute,::muteOn,"mute")
        }

        binding.switchAllDay.setOnClickListener {
            setUpSwitch(binding.switchAllDay,binding.thumbAllDay,::allDayOn,"allDay")
            if(allDayOn){
                binding.timeLayout.visibility=View.GONE
            }
            else{
                binding.timeLayout.visibility=View.VISIBLE
            }
        }

        binding.sliderFlashOn.addOnChangeListener { slider, value, fromUser ->
            binding.valueFlashOn.text = value.toInt().toString() + " ms"
            FlashSettings.save(this,"FlashOn",value.toInt())
        }

        binding.sliderFlashOff.addOnChangeListener { slider, value, fromUser ->
            binding.valueFlashOff.text = value.toInt().toString() + " ms"
            FlashSettings.save(this,"FlashOff",value.toInt())
        }

        binding.onOffBtn.setOnClickListener {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)== PackageManager.PERMISSION_GRANTED){
                if(!FlashMonitorService.isRunning){
                    binding.onOffBtn.setImageResource(R.drawable.btn_activate_flash_call)
                    binding.deactivateLayer.visibility=View.GONE
                    binding.bgActivateBtn.visibility=View.VISIBLE
                    ContextCompat.startForegroundService(this, Intent(this, FlashMonitorService::class.java))
                }
                else{
                    binding.onOffBtn.setImageResource(R.drawable.btn_deactivate_flash_call)
                    binding.deactivateLayer.visibility=View.VISIBLE
                    binding.bgActivateBtn.visibility=View.GONE
                    stopService(Intent(this,FlashMonitorService::class.java))
                }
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

        binding.timeStart.setOnClickListener {
            showTimePickerDialog(binding.timeStart){timeStart->
                FlashSettings.save(this,"timeStart",timeStart)
            }
        }

        binding.timeEnd.setOnClickListener {
            showTimePickerDialog(binding.timeEnd) { timeEnd ->
                FlashSettings.save(this, "timeEnd", timeEnd)
            }
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    fun setUpSwitch(switch: View, thumb: View,isOnRef: KMutableProperty0<Boolean>, key: String){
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
        FlashSettings.save(this,key,isOnRef.get())
    }

    fun startBlinking(flashOnDuration: Long, flashOffDuration: Long) {
        stopBlinking()
        isBlinking = true

        val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.first()

        if(flashOffDuration.toInt() == 0 ){
            cameraManager.setTorchMode(cameraId,true)
        }
        else{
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


    private fun restoreSwitchState(){
        binding.root.post {
            incomingPhoneOn = FlashSettings.get(this, "incoming")
            vibrateOn = FlashSettings.get(this, "vibrate")
            muteOn = FlashSettings.get(this, "mute")
            batteryOn = FlashSettings.get(this, "battery")
            allDayOn = FlashSettings.get(this, "allDay")
            val timeStart=FlashSettings.getTime(this,"timeStart")
            val timeEnd=FlashSettings.getTime(this,"timeEnd")

            setSwitchUI(binding.switchIncoming, binding.thumbImcomingPhone, incomingPhoneOn)
            setSwitchUI(binding.switchVibrate, binding.thumbVibrate, vibrateOn)
            setSwitchUI(binding.switchMute, binding.thumbMute, muteOn)
            setSwitchUI(binding.switchBattery, binding.thumbBattery, batteryOn)
            setSwitchUI(binding.switchAllDay, binding.thumbAllDay, allDayOn)

            binding.timeStart.text=timeStart
            binding.timeEnd.text=timeEnd

            if(allDayOn){
                binding.timeLayout.visibility=View.GONE
            }
            else {
                binding.timeLayout.visibility = View.VISIBLE
            }
        }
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

    private fun showTimePickerDialog(timeText: TextView, onTimeSelected: (String) -> Unit){
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(12)
            .setMinute(0)
            .setTitleText("Chọn thời gian")
            .build()

        var time = ""

        picker.show(supportFragmentManager, "MATERIAL_TIME_PICKER")

        picker.addOnPositiveButtonClickListener {
            val hour = picker.hour
            val minute = picker.minute
            time = String.format("%02d:%02d", hour, minute)
            timeText.text = time
            onTimeSelected(time)
        }
    }
}