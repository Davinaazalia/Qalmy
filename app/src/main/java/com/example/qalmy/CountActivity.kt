package com.example.qalmy

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import java.util.*

class CountActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var count = 0
    private var target = 100
    private var tts: TextToSpeech? = null
    private var currentDhikir: Dhikir? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.count)

        currentDhikir = intent.getSerializableExtra("dhikir") as? Dhikir
        count = intent.getIntExtra("initial_count", 0)
        target = intent.getIntExtra("initial_target", 100)

        tts = TextToSpeech(this, this)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            saveAndExit()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                saveAndExit()
            }
        })

        val tvArabic = findViewById<TextView>(R.id.tv_arabic)
        val tvTransliteration = findViewById<TextView>(R.id.tv_transliteration)
        val tvTranslation = findViewById<TextView>(R.id.tv_translation)
        val tvCurrentCount = findViewById<TextView>(R.id.tv_current_count)
        val etTarget = findViewById<EditText>(R.id.et_target)

        currentDhikir?.let {
            tvArabic.text = it.arabic
            tvTransliteration.text = it.transliteration
            tvTranslation.text = it.translation
        }

        etTarget.setText(target.toString())
        updateCountUI(tvCurrentCount)

        etTarget.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val input = s.toString()
                if (input.isNotEmpty()) {
                    try {
                        target = input.toInt()
                        updateCountUI(tvCurrentCount)
                    } catch (e: Exception) {
                        target = 1
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<MaterialCardView>(R.id.btn_tap).setOnClickListener {
            if (count < target) {
                count++
                updateCountUI(tvCurrentCount)
                if (count == target) {
                    Toast.makeText(this, "Alhamdulillah, target tercapai!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Target sudah tercapai. Ganti target jika ingin lanjut.", Toast.LENGTH_LONG).show()
            }
        }

        findViewById<MaterialCardView>(R.id.btn_reset).setOnClickListener {
            count = 0
            updateCountUI(tvCurrentCount)
        }

        findViewById<MaterialCardView>(R.id.btn_sound).setOnClickListener {
            speakDhikir()
        }
    }

    private fun saveAndExit() {
        val resultIntent = Intent()
        resultIntent.putExtra("final_count", count)
        resultIntent.putExtra("final_target", target)
        resultIntent.putExtra("dhikir_obj", currentDhikir)
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // Mengubah bahasa TTS ke Arab
            val result = tts?.setLanguage(Locale("ar"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Bahasa Arab tidak didukung di perangkat ini")
                Toast.makeText(this, "Bahasa Arab tidak didukung", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun speakDhikir() {
        // Mengucapkan teks Arab, bukan transliterasi
        val textToSpeak = currentDhikir?.arabic ?: ""
        if (textToSpeak.isNotEmpty()) {
            tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "")
        }
    }

    private fun updateCountUI(textView: TextView) {
        textView.text = "$count / $target"
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
