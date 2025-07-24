package com.flash.disco.flashdiscolight.ui.disco

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityDetailTilesBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.adapter.ColorAdapter
import kotlin.random.Random

class DetailTilesActivity : BaseActivity<ActivityDetailTilesBinding>() {

    private val numBoxes = 50
    private var recorder : MediaRecorder? =null
    private lateinit var soundCheckRunnable: Runnable


    override fun getViewBinding(): ActivityDetailTilesBinding {
        return ActivityDetailTilesBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
    }

    override fun setUpViews() {
        super.setUpViews()
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.colorTiles.setLayoutManager(GridLayoutManager(this, 5))
        val adapter= ColorAdapter(generateRandomColors(numBoxes).toMutableList())
        binding.colorTiles.adapter=adapter


    }

    private fun generateRandomColors(count:Int): List<Int>{
        return List(count){
            Color.argb(255, Random.nextInt(256), Random.nextInt(256), Random.nextInt(256))
        }

    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun startListeningToSound(){
        val sampleRate = 44100
        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        val audioRecord=AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )

        val audioBuffer = ShortArray(bufferSize)
        audioRecord.startRecording()

        Thread{
            while (true){
                val readSamples = audioRecord.read(audioBuffer,0,bufferSize)
        }
    }
}
