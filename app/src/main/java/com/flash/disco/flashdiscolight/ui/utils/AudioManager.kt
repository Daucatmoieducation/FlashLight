package com.flash.disco.flashdiscolight.ui.utils

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class AudioManager(
    private val activity: Activity,
    private val onPermissionGranted: () -> Unit
) {
    companion object {
        const val REQUEST_CODE_MICROPHONE = 123
    }

    fun checkAndRequestPermission() {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_CODE_MICROPHONE
            )
        } else {
            onPermissionGranted()
        }
    }

    fun handleResult(
        requestCode: Int,
        grantResults: IntArray
    ) {
        if (requestCode == REQUEST_CODE_MICROPHONE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            onPermissionGranted()
        } else {
            Toast.makeText(activity, "Not have permission", Toast.LENGTH_SHORT).show()
        }
    }
}
