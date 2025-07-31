package com.flash.disco.flashdiscolight.ui.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.databinding.ActivitySplashBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity

class SplashActivity : BaseActivity<ActivitySplashBinding>() {

    private lateinit var handler: Handler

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

        handler = Handler(Looper.getMainLooper())
        handler.postDelayed(
            {
                startActivity(Intent(this, LanguageActivity::class.java))
                finish()
            }, 2000
        )

    }

    override fun getViewBinding(): ActivitySplashBinding {
        return ActivitySplashBinding.inflate(layoutInflater)
    }
}