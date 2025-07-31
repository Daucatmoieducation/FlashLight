package com.flash.disco.flashdiscolight.ui.utils

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission

class SoundDetector {

    private var audioRecord: AudioRecord? = null
    private var isDetecting = false

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun startDetection(onSoundDetected: (Boolean) -> Unit) {
        val sampleRate = 44100
        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )

        val buffer = ShortArray(bufferSize)
        isDetecting = true
        audioRecord?.startRecording()

        Thread {
            while (isDetecting) {
                val readSize = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (readSize > 0) {
                    // Tính độ lớn biên độ
                    val maxAmplitude = buffer.take(readSize).maxOrNull()?.toInt() ?: 0
                    val hasSound = maxAmplitude > 3000
                    onSoundDetected(hasSound)
                }
                Thread.sleep(50)
            }
        }.start()
    }

    fun stopDetection() {
        isDetecting = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
}
