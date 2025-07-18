package com.flash.disco.flashdiscolight.ui.activity

import android.content.Intent
import android.os.Bundle
import com.flash.disco.flashdiscolight.databinding.ActivityIntroBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.model.IntroPagerAdapter

class IntroActivity : BaseActivity<ActivityIntroBinding>() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setUpViews()
    }

    override fun setUpViews(){
        val viewPager = binding.viewPager
        val nextText = binding.nextIntro1
        val adapter = IntroPagerAdapter(this)
        viewPager.adapter = adapter
        binding.dotsIndicator.attachTo(viewPager)

        nextText.setOnClickListener {
            if (viewPager.currentItem < adapter.itemCount - 1) {
                viewPager.currentItem++
            } else {
                val intent = Intent(this@IntroActivity, GetStartedActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }


    override fun getViewBinding(): ActivityIntroBinding {
        return ActivityIntroBinding.inflate(layoutInflater)
    }


}