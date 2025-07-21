package com.flash.disco.flashdiscolight.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityGetStartedBinding
import com.flash.disco.flashdiscolight.databinding.ActivityHomeBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.disco.DiscoLightActivity

class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
    }
    override fun setUpViews(){
        binding.textLight.setOnClickListener{
            val intent = Intent(this,TextLightActivity::class.java)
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
        return  ActivityHomeBinding.inflate(layoutInflater)
    }
}