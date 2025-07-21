package com.flash.disco.flashdiscolight.ui.activity

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.animation.ValueAnimator
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.databinding.ActivityHomeBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import kotlin.math.abs
import com.flash.disco.flashdiscolight.ui.disco.DiscoLightActivity

class HomeActivity : BaseActivity<ActivityHomeBinding>(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var gravity = FloatArray(3)
    private var currentDegree = 0f
    private var geomagnetic = FloatArray(3)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    //Compass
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
                binding.degree.text = "${azimuth.toInt()}"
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

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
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
    }

    override fun getViewBinding(): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(layoutInflater)
    }



}