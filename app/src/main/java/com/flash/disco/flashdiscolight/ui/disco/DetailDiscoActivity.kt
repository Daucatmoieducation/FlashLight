package com.flash.disco.flashdiscolight.ui.disco

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityDetailDiscoBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity

class DetailDiscoActivity : BaseActivity<ActivityDetailDiscoBinding>() {
    override fun getViewBinding(): ActivityDetailDiscoBinding = ActivityDetailDiscoBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
    }

    override fun setUpViews() {
        super.setUpViews()
    }
}