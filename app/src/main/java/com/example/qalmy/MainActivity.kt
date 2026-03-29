package com.example.qalmy

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import android.view.View
import kotlin.math.abs

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        if (viewPager != null) {
            viewPager.isUserInputEnabled = false
            
            // Animasi Depth yang lebih stabil dan terlihat jelas
            viewPager.setPageTransformer { page, position ->
                when {
                    position < -1 -> { // [-Infinity,-1)
                        page.alpha = 0f
                    }
                    position <= 0 -> { // [-1,0]
                        page.alpha = 1f
                        page.translationX = 0f
                        page.translationZ = 0f
                        page.scaleX = 1f
                        page.scaleY = 1f
                    }
                    position <= 1 -> { // (0,1]
                        page.alpha = 1f - position
                        page.translationX = page.width * -position
                        page.translationZ = -1f
                        val scaleFactor = 0.75f + (1 - 0.75f) * (1 - abs(position))
                        page.scaleX = scaleFactor
                        page.scaleY = scaleFactor
                    }
                    else -> { // (1,+Infinity]
                        page.alpha = 0f
                    }
                }
            }

            val layouts = listOf(
                R.layout.onboarding_page_1,
                R.layout.onboarding_page_2,
                R.layout.home
            )
            
            viewPager.adapter = OnboardingAdapter(layouts) { currentPosition ->
                val nextItem = currentPosition + 1
                if (nextItem < layouts.size) {
                    // Paksa durasi sedikit agar animasi terlihat
                    viewPager.post {
                        viewPager.setCurrentItem(nextItem, true)
                    }
                }
            }

            ViewCompat.setOnApplyWindowInsetsListener(viewPager) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }
    }
}