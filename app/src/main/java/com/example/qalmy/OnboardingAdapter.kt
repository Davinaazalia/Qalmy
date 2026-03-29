package com.example.qalmy

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class OnboardingAdapter(
    private val layouts: List<Int>,
    private val onNextPage: (Int) -> Unit
) : RecyclerView.Adapter<OnboardingAdapter.ViewHolder>() {

    private var userName: String = ""
    private var userLocation: String = ""
    private var cityId: String? = null

    // Status untuk Daily Routine
    private var isDhikirsDone: Boolean = false
    private var isHabitsDone: Boolean = false

    private var currentCalendar: Calendar = Calendar.getInstance()

    // Daftar hari dalam Bahasa Indonesia
    private val indonesianDays = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    companion object {
        private var cityList: List<City> = emptyList()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val layoutId = layouts[position]

        // Penting: Gunakan holder.itemView.post agar UI siap sebelum dimanipulasi
        holder.itemView.post {
            val lifecycleOwner = holder.itemView.findViewTreeLifecycleOwner()

            when (layoutId) {
                R.layout.onboarding_page_2 -> {
                    val etName = holder.itemView.findViewById<EditText>(R.id.et_name)
                    val acLocation = holder.itemView.findViewById<AutoCompleteTextView>(R.id.ac_location)

                    fun setupAdapter() {
                        if (cityList.isNotEmpty() && acLocation != null) {
                            val adapter = ArrayAdapter(
                                holder.itemView.context,
                                android.R.layout.simple_spinner_dropdown_item,
                                cityList.map { it.lokasi }
                            )
                            acLocation.setAdapter(adapter)
                            acLocation.setOnClickListener { acLocation.showDropDown() }
                            acLocation.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) acLocation.showDropDown() }
                        }
                    }

                    if (cityList.isEmpty()) {
                        lifecycleOwner?.lifecycleScope?.launch {
                            try {
                                val response = withContext(Dispatchers.IO) { RetrofitClient.instance.getAllCities() }
                                if (response.status) {
                                    cityList = response.data
                                    setupAdapter()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    } else {
                        setupAdapter()
                    }

                    holder.itemView.findViewById<View>(R.id.btn_next)?.setOnClickListener {
                        val nameInput = etName?.text?.toString()?.trim()
                        val locationInput = acLocation?.text?.toString()?.trim()

                        if (!nameInput.isNullOrBlank() && !locationInput.isNullOrBlank()) {
                            userName = nameInput
                            userLocation = locationInput
                            cityId = cityList.find { it.lokasi.equals(userLocation, ignoreCase = true) }?.id
                            if (cityId != null) {
                                // Reset kalender ke hari ini setiap kali pindah ke Home
                                currentCalendar = Calendar.getInstance()
                                onNextPage(position)
                                notifyDataSetChanged()
                            } else {
                                Toast.makeText(holder.itemView.context, "Pilih kota dari daftar", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                R.layout.home -> {
                    val tvName = holder.itemView.findViewById<TextView>(R.id.tv_halo_name)
                    val tvLocation = holder.itemView.findViewById<TextView>(R.id.tv_home_location)
                    val tvPrayerTime = holder.itemView.findViewById<TextView>(R.id.tv_prayer_time)

                    tvName?.text = if (userName.isBlank()) "Halo!" else "Halo, $userName"
                    tvLocation?.text = if (userLocation.isBlank()) "Lokasi belum dipilih" else userLocation

                    // Inisialisasi kalender segera
                    setupCalendar(holder.itemView)
                    setupDailyRoutine(holder.itemView)

                    cityId?.let { id ->
                        val now = Date()
                        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(now).toInt()
                        val month = SimpleDateFormat("MM", Locale.getDefault()).format(now).toInt()
                        val day = SimpleDateFormat("dd", Locale.getDefault()).format(now).toInt()

                        lifecycleOwner?.lifecycleScope?.launch {
                            try {
                                val response = withContext(Dispatchers.IO) {
                                    RetrofitClient.instance.getPrayerSchedule(id, year, month, day)
                                }
                                if (response.status) {
                                    updatePrayerTimeUI(tvPrayerTime, response.data.jadwal)
                                }
                            } catch (e: Exception) {
                                tvPrayerTime?.text = "Gagal memuat jadwal"
                            }
                        }
                    }

                    setupFab(holder.itemView)
                }
                R.layout.onboarding_page_1 -> {
                    holder.itemView.setOnClickListener { onNextPage(position) }
                }
            }
        }
    }

    private fun setupDailyRoutine(view: View) {
        val cardDhikirs = view.findViewById<View>(R.id.card_dhikirs)
        val cardHabits = view.findViewById<View>(R.id.card_habits)

        fun updateUI() {
            val strikeD = view.findViewById<View>(R.id.strikeD)
            val statusD = view.findViewById<View>(R.id.statusD)
            val strikeH = view.findViewById<View>(R.id.strikeH)
            val statusH = view.findViewById<View>(R.id.statusH)

            // Update Dhikirs
            strikeD?.visibility = if (isDhikirsDone) View.VISIBLE else View.GONE
            statusD?.backgroundTintList = ColorStateList.valueOf(
                if (isDhikirsDone) Color.parseColor("#2E7D32") else Color.parseColor("#D9D9D9")
            )

            // Update Habits
            strikeH?.visibility = if (isHabitsDone) View.VISIBLE else View.GONE
            statusH?.backgroundTintList = ColorStateList.valueOf(
                if (isHabitsDone) Color.parseColor("#2E7D32") else Color.parseColor("#D9D9D9")
            )
        }

        cardDhikirs?.setOnClickListener {
            isDhikirsDone = !isDhikirsDone
            updateUI()
            val message = if (isDhikirsDone) "Alhamdulillah, Dzikir selesai! ✨" else "Dzikir dibatalkan"
            Toast.makeText(view.context, message, Toast.LENGTH_SHORT).show()
        }

        cardHabits?.setOnClickListener {
            isHabitsDone = !isHabitsDone
            updateUI()
            val message = if (isHabitsDone) "Keren! Kebiasaan hari ini tercapai! 🚀" else "Kebiasaan dibatalkan"
            Toast.makeText(view.context, message, Toast.LENGTH_SHORT).show()
        }

        updateUI()
    }

    private fun setupCalendar(view: View) {
        val tvMonthYear = view.findViewById<TextView>(R.id.tv_month_year)

        // Format bulan dan tahun dalam Bahasa Indonesia
        val localeID = Locale("id", "ID")
        val sdfMonthYear = SimpleDateFormat("MMMM, yyyy", localeID)
        tvMonthYear?.text = sdfMonthYear.format(currentCalendar.time)

        // Navigasi Bulan (Paksa update tampilan kalender)
        view.findViewById<View>(R.id.btnPrev)?.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            setupCalendar(view)
        }
        view.findViewById<View>(R.id.btnNext)?.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            setupCalendar(view)
        }

        val dayContainer = view.findViewById<LinearLayout>(R.id.calendar_row) ?: findCalendarRow(view)

        dayContainer?.let { container ->
            // Clone calendar untuk menghitung minggu ini
            val tempCal = currentCalendar.clone() as Calendar
            
            // Set ke hari Senin di minggu yang sedang ditampilkan
            tempCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

            val today = Calendar.getInstance()

            for (i in 0 until 7) {
                val dayLayout = container.getChildAt(i) as? LinearLayout
                val tvDayName = dayLayout?.getChildAt(0) as? TextView
                val tvDayNum = dayLayout?.getChildAt(1) as? TextView

                tvDayName?.text = indonesianDays[i]

                val dayOfMonth = tempCal.get(Calendar.DAY_OF_MONTH)
                tvDayNum?.text = dayOfMonth.toString()

                // Cek apakah tempCal sama dengan hari ini (Real Today)
                val isRealToday = tempCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                                 tempCal.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                                 tempCal.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH)

                if (isRealToday) {
                    dayLayout?.setBackgroundResource(R.drawable.bg_selected_date)
                    tvDayName?.setTextColor(Color.WHITE)
                    tvDayNum?.setTextColor(Color.WHITE)
                } else {
                    dayLayout?.background = null
                    tvDayName?.setTextColor(Color.parseColor("#A6A6A6"))
                    tvDayNum?.setTextColor(Color.BLACK)
                }

                tempCal.add(Calendar.DAY_OF_MONTH, 1)
            }
        }
    }

    private fun findCalendarRow(view: View): LinearLayout? {
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                val child = view.getChildAt(i)
                if (child is LinearLayout && child.weightSum == 7f) {
                    return child
                }
                val found = findCalendarRow(child)
                if (found != null) return found
            }
        }
        return null
    }

    private fun setupFab(view: View) {
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fab_add)
        val fabHabit = view.findViewById<FloatingActionButton>(R.id.fab_habit)
        val fabDhikirs = view.findViewById<FloatingActionButton>(R.id.fab_dhikirs)

        var isMenuOpen = false
        fabAdd?.setOnClickListener {
            isMenuOpen = !isMenuOpen
            if (isMenuOpen) {
                fabHabit?.visibility = View.VISIBLE
                fabDhikirs?.visibility = View.VISIBLE
                fabAdd.animate().rotation(45f).setDuration(200).start()
            } else {
                fabHabit?.visibility = View.GONE
                fabDhikirs?.visibility = View.GONE
                fabAdd.animate().rotation(0f).setDuration(200).start()
            }
        }

        fabDhikirs?.setOnClickListener {
            val intent = Intent(view.context, DhikirActivity::class.java)
            view.context.startActivity(intent)
        }
    }

    private fun updatePrayerTimeUI(textView: TextView?, jadwal: Jadwal) {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val nowStr = sdf.format(Date())

        val nextPrayer = when {
            nowStr < jadwal.subuh -> "Subuh jam ${jadwal.subuh}"
            nowStr < jadwal.dzuhur -> "Dzuhur jam ${jadwal.dzuhur}"
            nowStr < jadwal.ashar -> "Ashar jam ${jadwal.ashar}"
            nowStr < jadwal.maghrib -> "Maghrib jam ${jadwal.maghrib}"
            nowStr < jadwal.isya -> "Isya jam ${jadwal.isya}"
            else -> "Isya sudah lewat (${jadwal.isya})"
        }
        textView?.text = nextPrayer
    }

    override fun getItemCount(): Int = layouts.size

    override fun getItemViewType(position: Int): Int = layouts[position]
}
