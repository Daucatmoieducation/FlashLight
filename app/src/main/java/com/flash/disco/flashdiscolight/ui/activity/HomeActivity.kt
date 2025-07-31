package com.flash.disco.flashdiscolight.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.ColorsActivity
import com.flash.disco.flashdiscolight.FlareActivity
import com.flash.disco.flashdiscolight.SmoothActivity
import com.flash.disco.flashdiscolight.StrobeActivity
import com.flash.disco.flashdiscolight.databinding.ActivityHomeBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.utils.AudioManager

class HomeActivity : BaseActivity<ActivityHomeBinding>() {

    private lateinit var audioManager: AudioManager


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
        super.setUpViews()
        binding.textLight.setOnClickListener {
            startActivity(Intent(this, TextLightActivity::class.java))
        }

        binding.discoLight.setOnClickListener {
            audioManager = AudioManager(this) {
                startActivity(Intent(this, StrobeActivity::class.java))
            }
            audioManager.checkAndRequestPermission()
        }


    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun getViewBinding(): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(layoutInflater)
    }
}
//        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

//    override fun onResume() {
//        super.onResume()
//        sensorManager?.registerListener(this,
//            sensorManager!!.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
//            SensorManager.SENSOR_DELAY_UI)
//        sensorManager?.registerListener(this,
//            sensorManager!!.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD),
//            SensorManager.SENSOR_DELAY_UI)
//    }
//
//    override fun onPause() {
//        super.onPause()
//        sensorManager?.unregisterListener(this)
//    }


//    @SuppressLint("SetTextI18n")
//    override fun onSensorChanged(event: SensorEvent?) {
//        when (event?.sensor?.type) {
//            Sensor.TYPE_ACCELEROMETER -> {
//                accelerometerReading = event.values.clone()
//            }
//            Sensor.TYPE_MAGNETIC_FIELD -> {
//                magnetometerReading = event.values.clone()
//            }
//        }
//
//        val rotationMatrix = FloatArray(9)
//        val success = SensorManager.getRotationMatrix(rotationMatrix, null,
//            accelerometerReading, magnetometerReading)
//
//        if (success) {
//            val orientationAngles = FloatArray(3)
//            SensorManager.getOrientation(rotationMatrix, orientationAngles)
//            val azimuthInRadians = orientationAngles[0]
//            val azimuthInDegrees = Math.toDegrees(azimuthInRadians.toDouble())
//            val degree = Math.round((((azimuthInDegrees.toInt() + 360) % 360).toDouble()))
//
//            binding.degree.text = "$degree°"
//
//            val rotationAnimation = RotateAnimation(
//                currentDegree,
//                -degree.toFloat(),
//                Animation.RELATIVE_TO_SELF, 0.5f,
//                Animation.RELATIVE_TO_SELF, 0.5f
//            )
//            rotationAnimation.duration = 210
//            rotationAnimation.fillAfter = true
//
//            binding.compass.startAnimation(rotationAnimation)
//            currentDegree = -degree.toFloat()
//        }
//    }


//    @SuppressLint("SetTextI18n")
//    override fun onSensorChanged(event: SensorEvent?) {
//        val degree = Math.round(event!!.values[0])
//        binding.degree.text = "$degree°"
//
//        val rotationAnimation = RotateAnimation(
//            currentDegree,
//            (-degree).toFloat(),
//            Animation.RELATIVE_TO_SELF,
//            0.5f,
//            Animation.RELATIVE_TO_SELF,
//            0.5f
//        )
//        rotationAnimation.duration = 210
//        rotationAnimation.fillAfter = true
//
//        binding.compass.startAnimation(rotationAnimation)
//        currentDegree = (-degree).toFloat()
//    }


//    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
//    }
