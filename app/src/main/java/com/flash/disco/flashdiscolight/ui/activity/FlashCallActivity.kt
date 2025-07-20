package com.flash.disco.flashdiscolight.ui.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityFlashCallBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.disco.DetailDiscoActivity
import com.flash.disco.flashdiscolight.ui.fragment.dialog.PermissionCallStateFragment
import com.flash.disco.flashdiscolight.ui.fragment.dialog.PermissionMicroFragment

class FlashCallActivity : BaseActivity<ActivityFlashCallBinding>() {

    override fun getViewBinding(): ActivityFlashCallBinding = ActivityFlashCallBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

    }

    override fun setUpViews() {
        binding.onOffBtn.setOnClickListener {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)== PackageManager.PERMISSION_GRANTED){

            }
            else{
                val dialog = PermissionCallStateFragment()
                dialog.show(supportFragmentManager, "PermissionCallStateDialog")
            }
        }
    }
}