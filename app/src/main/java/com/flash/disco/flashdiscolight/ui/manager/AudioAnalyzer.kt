package com.flash.disco.flashdiscolight.ui.manager

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import kotlin.concurrent.thread
import kotlin.math.sqrt

class AudioAnalyzer(
    private val onLevelChanged: (volume: Int) -> Unit
) {
    private var isRecording = false
    private lateinit var audioRecord: AudioRecord

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun start() {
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

        audioRecord.startRecording()
        isRecording = true

        thread(start = true) {
            val buffer = ShortArray(bufferSize)
            while (isRecording) {
                val read = audioRecord.read(buffer, 0, buffer.size)
                if (read > 0) {
                    var sum = 0.0
                    for (i in 0 until read) {
                        sum += buffer[i] * buffer[i]
                    }
                    val rms = sqrt(sum / read)
                    val volume = rms.toInt()
                    onLevelChanged(volume)
                }

                Thread.sleep(10) 
            }
        }
    }

    fun stop() {
        isRecording = false
        audioRecord.stop()
        audioRecord.release()
    }
}
