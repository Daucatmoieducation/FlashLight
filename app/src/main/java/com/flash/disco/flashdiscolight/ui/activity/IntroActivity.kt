package com.flash.disco.flashdiscolight.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import com.flash.disco.flashdiscolight.databinding.ActivityIntroBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.adapter.IntroAdapter

class IntroActivity : BaseActivity<ActivityIntroBinding>() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setUpViews()
    }

    override fun setUpViews() {
        val viewPager = binding.viewPager
        val adapter = IntroAdapter(this)
        viewPager.adapter = adapter
        binding.dotsIndicator.attachTo(viewPager)

        binding.nextButton.setOnClickListener {
            if (viewPager.currentItem < adapter.itemCount - 1) viewPager.currentItem += 1
            else {
                startActivity(Intent(this, GetStartedActivity::class.java))
                finish()
            }
        }
    }


    override fun getViewBinding(): ActivityIntroBinding {
        return ActivityIntroBinding.inflate(layoutInflater)
    }
}