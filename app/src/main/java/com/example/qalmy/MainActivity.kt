package com.example.qalmy

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import android.view.View
import kotlin.math.abs

class MainActivity : AppCompatActivity() {
    
    private lateinit var adapter: OnboardingAdapter
    private lateinit var viewPager: ViewPager2

    private val resultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            
            if (data?.hasExtra("final_count") == true) {
                val finalCount = data.getIntExtra("final_count", 0)
                val finalTarget = data.getIntExtra("final_target", 100)
                val dhikirObj = data.getSerializableExtra("dhikir_obj") as? Dhikir
                adapter.updateDhikirsStatus(dhikirObj, finalCount, finalTarget)
            }
            
            if (data?.hasExtra("updated_habit_list") == true) {
                val newList = data.getSerializableExtra("updated_habit_list") as? ArrayList<Habit>
                if (newList != null) {
                    adapter.updateHabitsList(newList)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        val sharedPref = getSharedPreferences("QalmyPrefs", Context.MODE_PRIVATE)
        val isOnboarded = sharedPref.getBoolean("is_onboarded", false)

        viewPager = findViewById(R.id.viewPager)
        if (viewPager != null) {
            viewPager.isUserInputEnabled = false
            
            viewPager.setPageTransformer { page, position ->
                when {
                    position < -1 -> page.alpha = 0f
                    position <= 0 -> {
                        page.alpha = 1f
                        page.translationX = 0f
                        page.translationZ = 0f
                        page.scaleX = 1f
                        page.scaleY = 1f
                    }
                    position <= 1 -> {
                        page.alpha = 1f - position
                        page.translationX = page.width * -position
                        page.translationZ = -1f
                        val scaleFactor = 0.75f + (1 - 0.75f) * (1 - abs(position))
                        page.scaleX = scaleFactor
                        page.scaleY = scaleFactor
                    }
                    else -> page.alpha = 0f
                }
            }

            val layouts = listOf(
                R.layout.onboarding_page_1,
                R.layout.onboarding_page_2,
                R.layout.home
            )
            
            adapter = OnboardingAdapter(layouts, { currentPosition ->
                if (currentPosition == -2) {
                    // Kembali ke halaman input nama/kota
                    viewPager.setCurrentItem(1, true)
                } else {
                    val nextItem = currentPosition + 1
                    if (nextItem < layouts.size) {
                        viewPager.post {
                            viewPager.setCurrentItem(nextItem, true)
                        }
                    }
                }
            }, resultLauncher)

            viewPager.adapter = adapter

            // Jika sudah pernah onboard, langsung ke Home (halaman index ke-2)
            if (isOnboarded) {
                viewPager.post {
                    viewPager.setCurrentItem(2, false)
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
