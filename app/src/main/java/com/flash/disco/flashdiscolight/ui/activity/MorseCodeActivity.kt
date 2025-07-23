package com.flash.disco.flashdiscolight.ui.activity

import android.content.Context
import android.graphics.Color
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.Toast
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.ActivityMorseCodeBinding
import com.flash.disco.flashdiscolight.ui.BaseActivity
import kotlinx.coroutines.*
import kotlin.text.uppercase

class MorseCodeActivity : BaseActivity<ActivityMorseCodeBinding>() {

    override fun getViewBinding() = ActivityMorseCodeBinding.inflate(layoutInflater)

    private val morseCodeMap = mapOf(
        'A' to ".-",    'B' to "-...",  'C' to "-.-.",  'D' to "-..",   'E' to ".",
        'F' to "..-.",  'G' to "--.",   'H' to "....",  'I' to "..",    'J' to ".---",
        'K' to "-.-",   'L' to ".-..",  'M' to "--",    'N' to "-.",    'O' to "---",
        'P' to ".--.",  'Q' to "--.-",  'R' to ".-.",   'S' to "...",   'T' to "-",
        'U' to "..-",   'V' to "...-",  'W' to ".--",   'X' to "-..-",  'Y' to "-.--",
        'Z' to "--..",
        '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
        '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.",
        ' ' to ""
    )

    private var transmissionJob: Job? = null

    private var isTransmitting = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
    }

    override fun setUpViews() {
        binding.backBtn.setOnClickListener {
            transmissionJob?.cancel()
            val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.first()
            cameraManager.setTorchMode(cameraId, false)
            finish()
        }

        binding.textInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && isTransmitting) {
                transmissionJob?.cancel()
                transmissionJob = null
                isTransmitting = false

                val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
                val cameraId = cameraManager.cameraIdList.first()
                cameraManager.setTorchMode(cameraId, false)

                binding.morseCode.text=""
                binding.transmitTxt.text=getString(R.string.transmit)
                binding.deactivateLayer.visibility = View.GONE
            }
        }

        binding.textInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val isEmpty = s.isNullOrBlank()

                if (!isTransmitting) {
                    if (isEmpty)
                        binding.deactivateLayer.visibility = View.VISIBLE
                    else
                        binding.deactivateLayer.visibility = View.GONE
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.transmitBtn.setOnClickListener {
            val inputText = binding.textInput.text.toString()

            if (inputText.isBlank()) {
                Toast.makeText(this, "Invalid morse", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val invalidChars = inputText.uppercase().filter { it !in morseCodeMap.keys }

            if (invalidChars.isNotEmpty()) {
                Toast.makeText(this, "Invalid morse", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val morseCodeList = convertToMorseList(inputText.uppercase())
            val morseCode = morseCodeList.joinToString("")
            binding.morseCode.text = morseCode
            binding.transmitTxt.text = getString(R.string.transmitted)
            binding.deactivateLayer.visibility = View.VISIBLE

            isTransmitting = true
            transmissionJob?.cancel()
            transmissionJob = transmitMorseCode(inputText, morseCodeList){
                isTransmitting = false
            }
        }
    }

    private fun convertToMorseList(input: String): List<String> {
        return input.mapNotNull { morseCodeMap[it] }
    }

    private fun transmitMorseCode(originalText: String, morseCodeList: List<String>, onDone: () -> Unit) = CoroutineScope(Dispatchers.IO).launch {
        val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.first()

        var morseCharIndex = 0

        val upperOriginal=originalText.uppercase()

        for ((charIndex, letter) in upperOriginal.withIndex()) {
            val morseSymbols = morseCodeMap[letter] ?: continue

            withContext(Dispatchers.Main) {
                highlightCharacter(originalText, charIndex)
                highlightMorse(morseCodeList.joinToString(""), morseCharIndex, morseCharIndex + morseSymbols.length)
            }

            for (symbol in morseSymbols) {
                when (symbol) {
                    '.' -> {
                        flashOn(cameraManager, cameraId)
                        delay(200)
                        flashOff(cameraManager, cameraId)
                    }
                    '-' -> {
                        flashOn(cameraManager, cameraId)
                        delay(600)
                        flashOff(cameraManager, cameraId)
                    }
                }
                delay(100)
            }

            morseCharIndex += morseSymbols.length
            delay(400)
        }
        withContext(Dispatchers.Main) {
            onDone()
        }
    }

    private suspend fun flashOn(cm: CameraManager, id: String) {
        withContext(Dispatchers.Main) {
            cm.setTorchMode(id, true)
        }
    }

    private suspend fun flashOff(cm: CameraManager, id: String) {
        withContext(Dispatchers.Main) {
            cm.setTorchMode(id, false)
        }
    }

    private suspend fun highlightCharacter(text: String, currentIndex: Int) {
        withContext(Dispatchers.Main) {
            val spannable = SpannableString(text)
            spannable.setSpan(
                ForegroundColorSpan(Color.GREEN),
                currentIndex,
                currentIndex + 1,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            binding.textInput.setText(spannable)
        }
    }

    private suspend fun highlightMorse(morse: String, start: Int, end: Int) {
        withContext(Dispatchers.Main) {
            val spannable = SpannableString(morse)
            spannable.setSpan(
                ForegroundColorSpan(Color.GREEN),
                start,
                end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            binding.morseCode.text = spannable
        }
    }
}
