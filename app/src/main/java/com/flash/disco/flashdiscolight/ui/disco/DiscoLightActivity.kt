package com.flash.disco.flashdiscolight.ui.disco

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.content.ContextCompat
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityDiscoLightBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.activity.SettingActivity
import com.flash.disco.flashdiscolight.ui.fragment.dialog.PermissionMicroFragment

class DiscoLightActivity : BaseActivity<ActivityDiscoLightBinding>() {

    override fun getViewBinding(): ActivityDiscoLightBinding = ActivityDiscoLightBinding.inflate(layoutInflater)

    override fun setUpViews() {
        binding.disco.setOnClickListener {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)== PackageManager.PERMISSION_GRANTED){
                startActivity(Intent(this, DetailDiscoActivity::class.java))
            }
            else{
                val dialog = PermissionMicroFragment()
                dialog.show(supportFragmentManager, "PermissionMicroDialog")
            }
        }

        binding.siren.setOnClickListener {
            startActivity(Intent(this, DetailSirenActivity::class.java))
        }

        binding.tile.setOnClickListener {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)== PackageManager.PERMISSION_GRANTED){
                startActivity(Intent(this, DetailTilesActivity::class.java))
            }
            else{
                val dialog = PermissionMicroFragment()
                dialog.show(supportFragmentManager, "PermissionMicroDialog")
            }
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }
}