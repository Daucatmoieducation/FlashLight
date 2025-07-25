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
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

class DetailTilesActivity : BaseActivity<ActivityDetailTilesBinding>() {

    private val numBoxes = 50
    private lateinit var adapter : ColorAdapter
    private var audioRecord : AudioRecord?=null
    private var isListening = false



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
        adapter= ColorAdapter(generateRandomColors(numBoxes).toMutableList())
        binding.colorTiles.adapter=adapter

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startListeningToSound()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        }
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

        audioRecord=AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )

        val audioBuffer = ShortArray(bufferSize)
        audioRecord?.startRecording()

        Thread{
            while (isListening){
                val readCount = audioRecord?.read(audioBuffer,0,bufferSize) ?:0
                if(readCount>0){
                    val amplitude=audioBuffer.take(readCount).map { it.toInt()}.sumOf{it*it}/readCount
                    val volume=sqrt(amplitude.toDouble())

                    if(volume>1000){
                        runOnUiThread {
                            val newColors=generateRandomColors(numBoxes)
                            adapter.updateColors(newColors)
                        }

                    }
                }
                Thread.sleep(100)
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        isListening=false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord=null
    }
}
