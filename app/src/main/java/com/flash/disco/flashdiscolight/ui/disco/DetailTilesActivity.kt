package com.flash.disco.flashdiscolight.ui.disco

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import com.flash.disco.flashdiscolight.ui.data.ColorList
import com.flash.disco.flashdiscolight.ui.manager.AudioAnalyzer
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

class DetailTilesActivity : BaseActivity<ActivityDetailTilesBinding>() {

    private val numBoxes = 50
    private lateinit var adapter : ColorAdapter
    private lateinit var analyzer: AudioAnalyzer
    private var lastFlashTime = 0L
    private val flashCooldown = 200L




    override fun getViewBinding(): ActivityDetailTilesBinding {
        return ActivityDetailTilesBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root, null)
        ViewCompat.setOnApplyWindowInsetsListener(binding.backBtn) { v, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val navigationBar = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            v.setPadding(0, statusBarInsets.top, 0, 0)
            insets
        }
        window.attributes.screenBrightness = 1f

    }


    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun setUpViews() {
        super.setUpViews()
        binding.backBtn.setOnClickListener {
            finish()
            analyzer.stop()
        }

        val layoutManager=object : GridLayoutManager(this, 5){
            override fun canScrollVertically(): Boolean {
                return false
            }
        }

        binding.colorTiles.setLayoutManager(layoutManager)
        adapter= ColorAdapter(List(numBoxes) { Color.BLACK }.toMutableList())
        binding.colorTiles.adapter=adapter

        analyzer = AudioAnalyzer { volume ->
            val now = System.currentTimeMillis()
            if (volume > 1000 && now - lastFlashTime > flashCooldown) {
                lastFlashTime=now
                runOnUiThread {
                    adapter.flashRandomColors(volume.toDouble())
                }
            }
        }
        analyzer.start()
    }


}
