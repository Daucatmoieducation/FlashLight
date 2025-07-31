package com.flash.disco.flashdiscolight.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityLanguageBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.adapter.LanguageAdapter
import com.flash.disco.flashdiscolight.ui.data.Language

class LanguageActivity : BaseActivity<ActivityLanguageBinding>() {
    private var selectedLanguagePosition = -1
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
        setToolBar()
        setUpItemLanguage()

        binding.toolBar.nextIcon.setOnClickListener {
            if (selectedLanguagePosition != -1)
                startActivity(Intent(this, IntroActivity::class.java))
        }

    }

    private fun setUpItemLanguage() {

        val languageAdapter = LanguageAdapter(Language.languages) { position ->
            selectedLanguagePosition = position
            if (selectedLanguagePosition != -1)
                binding.toolBar.nextIcon.setImageResource(R.drawable.ic_done)
            else
                binding.toolBar.nextIcon.setImageResource(R.drawable.ic_not_done)

        }
        val recyclerView = binding.languageList
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = languageAdapter


    }

    private fun setToolBar() {
        binding.toolBar.nextIcon.visibility = View.VISIBLE
    }

    override fun getViewBinding(): ActivityLanguageBinding {
        return ActivityLanguageBinding.inflate(layoutInflater)
    }
}