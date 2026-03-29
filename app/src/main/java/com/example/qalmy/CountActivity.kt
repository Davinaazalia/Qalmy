package com.example.qalmy

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class CountActivity : AppCompatActivity() {

    private var count = 0
    private var target = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.count)

        val dhikir = intent.getSerializableExtra("dhikir") as? Dhikir

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        val tvArabic = findViewById<TextView>(R.id.tv_arabic)
        val tvTransliteration = findViewById<TextView>(R.id.tv_transliteration)
        val tvTranslation = findViewById<TextView>(R.id.tv_translation)
        val tvCurrentCount = findViewById<TextView>(R.id.tv_current_count)
        val tvTarget = findViewById<TextView>(R.id.tv_target)

        dhikir?.let {
            tvArabic.text = it.arabic
            tvTransliteration.text = it.transliteration
            tvTranslation.text = it.translation
        }

        tvTarget.text = target.toString()
        updateCountUI(tvCurrentCount)

        findViewById<MaterialCardView>(R.id.btn_tap).setOnClickListener {
            if (count < target) {
                count++
                updateCountUI(tvCurrentCount)
            }
        }

        findViewById<MaterialCardView>(R.id.btn_reset).setOnClickListener {
            count = 0
            updateCountUI(tvCurrentCount)
        }
    }

    private fun updateCountUI(textView: TextView) {
        textView.text = "$count / $target"
    }
}