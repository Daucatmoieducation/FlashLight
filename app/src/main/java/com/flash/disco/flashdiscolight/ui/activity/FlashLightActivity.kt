package com.flash.disco.flashdiscolight.ui.activity

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityFlashLightBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

class FlashLightActivity : BaseActivity<ActivityFlashLightBinding>() , SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var gravity = FloatArray(3)
    private var currentDegree = 0f
    private var geomagnetic = FloatArray(3)

    private var selectedButton: ImageView? = null
    private var isBlinking = false
    private var blinkJob: Job? = null

    override fun getViewBinding(): ActivityFlashLightBinding =ActivityFlashLightBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume()
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_UI
        )
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD),
            SensorManager.SENSOR_DELAY_UI
        )
    }

    override fun setUpViews() {
        val buttons = listOf(binding.sos, binding.flash, binding.dj)

        for (button in buttons) {
            button.setOnClickListener {
                if (selectedButton == button) {
                    button.isSelected = false
                    binding.iconOnOff.setImageResource(R.drawable.ic_energy_off)
                    binding.unableFlashOn.visibility=View.GONE
                    binding.unableFlashOff.visibility=View.GONE
                    stopBlinking()
                    selectedButton = null
                } else {
                    selectedButton?.isSelected = false
                    button.isSelected = true
                    binding.iconOnOff.setImageResource(R.drawable.ic_energy_on)
                    selectedButton = button
                }

                updateButtonStyles(buttons)
            }
        }

        binding.sliderFlashOn.addOnChangeListener { slider, value, fromUser ->
            binding.valueFlashOn.text = value.toInt().toString() + " ms"
            if (isBlinking) {
                startBlinking(binding.sliderFlashOn.value.toLong(), binding.sliderFlashOff.value.toLong())
            }
        }

        binding.sliderFlashOff.addOnChangeListener { slider, value, fromUser ->
            binding.valueFlashOff.text = value.toInt().toString() + " ms"
            if (isBlinking) {
                startBlinking(binding.sliderFlashOn.value.toLong(), binding.sliderFlashOff.value.toLong())
            }
        }

        binding.backBtn.setOnClickListener {
            stopBlinking()
            finish()
        }

    }

    private fun updateButtonStyles(buttons: List<ImageView>) {
        var valueFlashOn = binding.sliderFlashOn.value
        var valueFlashOff = binding.sliderFlashOff.value

        for (btn in buttons) {
            if (btn.isSelected) {
                when (btn.id) {
                    R.id.sos -> {
                        btn.setImageResource(R.drawable.btn_sos_on)
                        binding.unableFlashOn.visibility=View.VISIBLE
                        binding.unableFlashOff.visibility=View.VISIBLE
                        binding.sliderFlashOn.value = 100f
                        binding.sliderFlashOff.value = 100f
                        startBlinking(100, 100)
                    }

                    R.id.flash -> {
                        binding.unableFlashOn.visibility=View.GONE
                        binding.unableFlashOff.visibility=View.GONE
                        btn.setImageResource(R.drawable.btn_flash_on)
                        startBlinking(valueFlashOn.toLong(), valueFlashOff.toLong())
                    }
                    R.id.dj -> {
                        btn.setImageResource(R.drawable.btn_dj_on)
                        binding.unableFlashOn.visibility=View.VISIBLE
                        binding.unableFlashOff.visibility=View.VISIBLE
                        binding.sliderFlashOn.value = 50f
                        binding.sliderFlashOff.value = 50f
                        startBlinking(50, 50)
                    }
                }
            } else {
                when (btn.id) {
                    R.id.sos -> btn.setImageResource(R.drawable.btn_sos_off)
                    R.id.flash -> btn.setImageResource(R.drawable.btn_flash_off)
                    R.id.dj -> btn.setImageResource(R.drawable.btn_dj_off)
                }
            }
        }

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

    override fun onSensorChanged(event: SensorEvent?) {
        when(event?.sensor?.type){
            Sensor.TYPE_ACCELEROMETER -> System.arraycopy(event.values, 0, gravity, 0, 3)
            Sensor.TYPE_MAGNETIC_FIELD -> System.arraycopy(event.values, 0, geomagnetic, 0, 3)
        }

        val R = FloatArray(9)
        val I = FloatArray(9)
        if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(R, orientation)
            val azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat().let{
                (it+360)%360
            }
            if (abs(azimuth - currentDegree) > 1) {
                binding.compassLayout.rotation = -azimuth
                binding.degree.text = "${azimuth.toInt()}°"
                binding.degreeText.text = getDirection(azimuth)
            }


        }
    }

    private fun getDirection(degree: Float) = when(degree){
        in 22.5..67.5 -> "NE"
        in 67.5..112.5 -> "E"
        in 112.5..157.5 -> "SE"
        in 157.5..202.5 -> "S"
        in 202.5..247.5 -> "SW"
        in 247.5..292.5 -> "W"
        in 292.5..337.5 -> "NW"
        else -> "N"
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}