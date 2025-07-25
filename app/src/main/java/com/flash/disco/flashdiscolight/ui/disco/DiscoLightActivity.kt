package com.flash.disco.flashdiscolight.ui.disco

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.flash.disco.flashdiscolight.databinding.ActivityDiscoLightBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import com.flash.disco.flashdiscolight.ui.fragment.dialog.PermissionMicroFragment

class DiscoLightActivity : BaseActivity<ActivityDiscoLightBinding>() {
    private var pendingActivityClass: Class<out Activity>? = null

    override fun getViewBinding(): ActivityDiscoLightBinding =
        ActivityDiscoLightBinding.inflate(layoutInflater)

    override fun setUpViews() {

        binding.flare.setOnClickListener {
            handleRecordAudioPermission(DetailFlareActivity::class.java)
        }

        binding.disco.setOnClickListener {
            handleRecordAudioPermission(DetailDiscoActivity::class.java)
        }

        binding.siren.setOnClickListener {
            startActivity(Intent(this, DetailSirenActivity::class.java))
        }

        binding.level.setOnClickListener {
            handleRecordAudioPermission(DetailLevelActivity::class.java)
        }

        binding.color.setOnClickListener {
            handleRecordAudioPermission(DetailColorActivity::class.java)
        }

        binding.smooth.setOnClickListener {
            handleRecordAudioPermission(DetailSmoothActivity::class.java)
        }

        binding.strobe.setOnClickListener {
            handleRecordAudioPermission(DetailStrobeActivity::class.java)
        }

        binding.shake.setOnClickListener{
            startActivity(Intent(this,DetailShakeActivity::class.java))
        }

        binding.gradient.setOnClickListener {
            handleRecordAudioPermission(DetailGradientActivity::class.java)
        }

        binding.tiles.setOnClickListener {
            handleRecordAudioPermission(DetailTilesActivity::class.java)
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun handleRecordAudioPermission(activityClass: Class<out Activity>) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startActivity(Intent(this, activityClass))
        } else {
            pendingActivityClass = activityClass
            val dialog = PermissionMicroFragment()
            dialog.show(supportFragmentManager, "PermissionMicroDialog")
        }
    }
}