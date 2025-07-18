package com.flash.disco.flashdiscolight.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.flash.disco.flashdiscolight.databinding.ActivityLanguageBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.adapter.LanguageAdapter
import com.flash.disco.flashdiscolight.ui.data.LanguageDataProvider.languageList

class LanguageActivity : BaseActivity<ActivityLanguageBinding>() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setUpViews()

    }

    override fun setUpViews(){
        var selectedPos = -1
        val recyclerView = binding.languageRecyclerView
        val doneButton = binding.languageDone
        doneButton.isEnabled = false
        doneButton.alpha = 0.5f

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = LanguageAdapter(languageList) { selectedPosition ->
            selectedPos = selectedPosition
            doneButton.isEnabled = true
            doneButton.alpha = 1f
        }
        doneButton.setOnClickListener {
            if (selectedPos != -1) {
                if(intent.getIntExtra("first time?",-1)==1){
                    val intent = Intent(this, IntroActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                else{
                    finish()
                }

            }
        }
    }

    override fun getViewBinding(): ActivityLanguageBinding {
        return ActivityLanguageBinding.inflate(layoutInflater)
    }
}