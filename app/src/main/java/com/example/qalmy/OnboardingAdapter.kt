package com.example.qalmy

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

data class ActiveDhikir(
    val dhikir: Dhikir,
    var currentCount: Int = 0,
    var targetCount: Int = 100,
    var isDone: Boolean = false
) : java.io.Serializable

data class DailyProgress(
    var activeDhikirs: MutableList<ActiveDhikir> = mutableListOf(),
    var isHabitsDone: Boolean = false
)

class OnboardingAdapter(
    private val layouts: List<Int>,
    private val onNextPage: (Int) -> Unit,
    private val activityLauncher: ActivityResultLauncher<Intent>
) : RecyclerView.Adapter<OnboardingAdapter.ViewHolder>() {

    private lateinit var sharedPref: SharedPreferences
    private val gson = Gson()
    
    private var userName: String = ""
    private var userLocation: String = ""
    private var cityId: String? = null

    private var selectedDate: Date = Date()
    private val dailyDataMap = mutableMapOf<String, DailyProgress>()
    private var masterHabitList = mutableListOf<Habit>()

    private var currentCalendar: Calendar = Calendar.getInstance()
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    companion object {
        private var cityList: List<City> = emptyList()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        sharedPref = parent.context.getSharedPreferences("QalmyPrefs", Context.MODE_PRIVATE)
        
        loadAllSavedData()
        
        return ViewHolder(view)
    }

    private fun loadAllSavedData() {
        userName = sharedPref.getString("user_name", "") ?: ""
        userLocation = sharedPref.getString("user_location", "") ?: ""
        cityId = sharedPref.getString("city_id", null)

        // Load Master Habits
        val habitsJson = sharedPref.getString("master_habits", null)
        if (habitsJson != null) {
            val type = object : TypeToken<MutableList<Habit>>() {}.type
            masterHabitList = gson.fromJson(habitsJson, type)
        }

        // Load Daily Data (Dhikirs)
        val dailyDataJson = sharedPref.getString("daily_data_map", null)
        if (dailyDataJson != null) {
            val type = object : TypeToken<MutableMap<String, DailyProgress>>() {}.type
            val loadedMap: MutableMap<String, DailyProgress> = gson.fromJson(dailyDataJson, type)
            dailyDataMap.clear()
            dailyDataMap.putAll(loadedMap)
        }
    }

    private fun saveAllData() {
        sharedPref.edit().apply {
            putString("master_habits", gson.toJson(masterHabitList))
            putString("daily_data_map", gson.toJson(dailyDataMap))
            apply()
        }
    }

    private fun getProgressForDate(date: Date): DailyProgress {
        val key = dateFormatter.format(date)
        return dailyDataMap.getOrPut(key) { DailyProgress() }
    }

    fun updateDhikirsStatus(dhikir: Dhikir?, count: Int, target: Int) {
        val progress = getProgressForDate(selectedDate)
        if (dhikir != null) {
            val existing = progress.activeDhikirs.find { it.dhikir.title == dhikir.title }
            if (existing != null) {
                existing.currentCount = count
                existing.targetCount = target
                existing.isDone = count >= target
            } else {
                progress.activeDhikirs.add(ActiveDhikir(dhikir, count, target, count >= target))
            }
        }
        saveAllData()
        notifyDataSetChanged()
    }

    fun updateHabitsList(newList: ArrayList<Habit>) {
        masterHabitList.clear()
        masterHabitList.addAll(newList)
        saveAllData()
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val layoutId = layouts[position]

        holder.itemView.post {
            val lifecycleOwner = holder.itemView.findViewTreeLifecycleOwner()

            when (layoutId) {
                R.layout.onboarding_page_2 -> {
                    val etName = holder.itemView.findViewById<EditText>(R.id.et_name)
                    val acLocation = holder.itemView.findViewById<AutoCompleteTextView>(R.id.ac_location)
                    etName?.setText(userName)
                    acLocation?.setText(userLocation)

                    fun setupAdapter() {
                        if (cityList.isNotEmpty() && acLocation != null) {
                            val adapter = ArrayAdapter(
                                holder.itemView.context,
                                android.R.layout.simple_spinner_dropdown_item,
                                cityList.map { it.lokasi }
                            )
                            acLocation.setAdapter(adapter)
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
                            } catch (e: Exception) {}
                        }
                    } else { setupAdapter() }

                    holder.itemView.findViewById<View>(R.id.btn_next)?.setOnClickListener {
                        val nameInput = etName?.text?.toString()?.trim()
                        val locationInput = acLocation?.text?.toString()?.trim()

                        if (!nameInput.isNullOrBlank() && !locationInput.isNullOrBlank()) {
                            val selectedCity = cityList.find { it.lokasi.equals(locationInput, ignoreCase = true) }
                            if (selectedCity != null) {
                                sharedPref.edit().apply {
                                    putString("user_name", nameInput)
                                    putString("user_location", locationInput)
                                    putString("city_id", selectedCity.id)
                                    putBoolean("is_onboarded", true)
                                    apply()
                                }
                                userName = nameInput
                                userLocation = locationInput
                                cityId = selectedCity.id
                                onNextPage(position)
                                notifyDataSetChanged()
                            }
                        }
                    }
                }
                R.layout.home -> {
                    val tvName = holder.itemView.findViewById<TextView>(R.id.tv_halo_name)
                    val tvLocation = holder.itemView.findViewById<TextView>(R.id.tv_home_location)
                    val tvPrayerTime = holder.itemView.findViewById<TextView>(R.id.tv_prayer_time)
                    val tvSeeAll = holder.itemView.findViewById<TextView>(R.id.tv_see_all_routine)

                    tvName?.text = if (userName.isBlank()) "Halo!" else "Halo, $userName"
                    tvLocation?.text = if (userLocation.isBlank()) "Lokasi belum dipilih" else userLocation

                    setupCalendar(holder.itemView, lifecycleOwner, tvPrayerTime)
                    setupDailyRoutine(holder.itemView)

                    tvSeeAll?.setOnClickListener {
                        val progress = getProgressForDate(selectedDate)
                        val intent = Intent(holder.itemView.context, AllRoutineActivity::class.java)
                        intent.putExtra("habit_list", ArrayList(masterHabitList))
                        intent.putExtra("active_dhikirs", ArrayList(progress.activeDhikirs))
                        intent.putExtra("selected_date_str", dateFormatter.format(selectedDate))
                        activityLauncher.launch(intent)
                    }

                    holder.itemView.findViewById<View>(R.id.btn_start_ali)?.setOnClickListener {
                        holder.itemView.context.startActivity(Intent(holder.itemView.context, AliActivity::class.java))
                    }

                    cityId?.let { id ->
                        val cal = Calendar.getInstance().apply { time = selectedDate }
                        lifecycleOwner?.lifecycleScope?.launch {
                            try {
                                val response = RetrofitClient.instance.getPrayerSchedule(id, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
                                if (response.status) updatePrayerTimeUI(tvPrayerTime, response.data.jadwal)
                            } catch (e: Exception) {}
                        }
                    }
                    setupFab(holder.itemView)
                }
            }
        }
    }

    private fun setupDailyRoutine(view: View) {
        val progress = getProgressForDate(selectedDate)
        val habitsContainer = view.findViewById<LinearLayout>(R.id.ll_habits_container)
        habitsContainer?.removeAllViews()

        val cardDhikirsPlaceholder = view.findViewById<View>(R.id.card_dhikirs)
        cardDhikirsPlaceholder?.visibility = if (progress.activeDhikirs.isEmpty()) View.VISIBLE else View.GONE
        cardDhikirsPlaceholder?.setOnClickListener {
            activityLauncher.launch(Intent(view.context, DhikirActivity::class.java))
        }

        val inflater = LayoutInflater.from(view.context)
        progress.activeDhikirs.forEach { active ->
            val dhikirView = inflater.inflate(R.layout.item_routine, habitsContainer, false)
            dhikirView.findViewById<TextView>(R.id.tvTitle).text = active.dhikir.title
            dhikirView.findViewById<TextView>(R.id.tvSubtitle).text = "Target: ${active.currentCount}/${active.targetCount}"
            dhikirView.findViewById<CheckBox>(R.id.cbRoutine).isChecked = active.isDone
            dhikirView.findViewById<CheckBox>(R.id.cbRoutine).isEnabled = false
            dhikirView.setOnClickListener {
                val intent = Intent(view.context, CountActivity::class.java)
                intent.putExtra("dhikir", active.dhikir)
                intent.putExtra("initial_count", active.currentCount)
                intent.putExtra("initial_target", active.targetCount)
                activityLauncher.launch(intent)
            }
            habitsContainer?.addView(dhikirView)
        }

        val cardHabitsPlaceholder = view.findViewById<View>(R.id.card_habits)
        cardHabitsPlaceholder?.visibility = View.GONE

        val selectedCal = Calendar.getInstance().apply { time = selectedDate }
        val dayOfWeek = selectedCal.get(Calendar.DAY_OF_WEEK)
        val dateString = dateFormatter.format(selectedDate)

        val habitsForToday = masterHabitList.filter { it.repeatDays.contains(dayOfWeek) || it.specificDates.contains(dateString) }

        habitsForToday.forEach { habit ->
            val habitView = inflater.inflate(R.layout.item_routine, habitsContainer, false)
            habitView.findViewById<TextView>(R.id.tvTitle).text = habit.title
            habitView.findViewById<TextView>(R.id.tvSubtitle).text = habit.description
            val cb = habitView.findViewById<CheckBox>(R.id.cbRoutine)
            cb.isChecked = habit.isDone
            cb.setOnCheckedChangeListener { _, isChecked -> 
                habit.isDone = isChecked
                saveAllData()
            }
            habitsContainer?.addView(habitView)
        }

        if (habitsForToday.isEmpty()) {
            cardHabitsPlaceholder.visibility = View.VISIBLE
            cardHabitsPlaceholder.setOnClickListener {
                val intent = Intent(view.context, HabitActivity::class.java)
                intent.putExtra("habit_list", ArrayList(masterHabitList))
                intent.putExtra("selected_date_str", dateString)
                activityLauncher.launch(intent)
            }
        }
    }

    private fun setupCalendar(view: View, lifecycleOwner: LifecycleOwner?, tvPrayerTime: TextView?) {
        val tvMonthYear = view.findViewById<TextView>(R.id.tv_month_year)
        val rvCalendar = view.findViewById<RecyclerView>(R.id.rvCalendar)
        tvMonthYear?.text = SimpleDateFormat("MMMM, yyyy", Locale("id", "ID")).format(currentCalendar.time)

        val calendarDays = mutableListOf<CalendarDay>()
        val tempCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -15) }
        for (i in 0 until 31) {
            calendarDays.add(CalendarDay(tempCal.time, isSameDay(tempCal, Calendar.getInstance()), isSameDay(tempCal, Calendar.getInstance().apply { time = selectedDate })))
            tempCal.add(Calendar.DAY_OF_YEAR, 1)
        }

        rvCalendar?.layoutManager = LinearLayoutManager(view.context, LinearLayoutManager.HORIZONTAL, false)
        rvCalendar?.adapter = CalendarAdapter(calendarDays) { date ->
            selectedDate = date
            notifyDataSetChanged()
        }
    }

    private fun isSameDay(c1: Calendar, c2: Calendar) = c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)

    private fun setupFab(view: View) {
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fab_add)
        val fabHabit = view.findViewById<FloatingActionButton>(R.id.fab_habit)
        val fabDhikirs = view.findViewById<FloatingActionButton>(R.id.fab_dhikirs)
        var isOpen = false
        fabAdd?.setOnClickListener {
            isOpen = !isOpen
            fabHabit?.visibility = if (isOpen) View.VISIBLE else View.GONE
            fabDhikirs?.visibility = if (isOpen) View.VISIBLE else View.GONE
        }
        fabDhikirs?.setOnClickListener { activityLauncher.launch(Intent(view.context, DhikirActivity::class.java)) }
        fabHabit?.setOnClickListener {
            val intent = Intent(view.context, HabitActivity::class.java)
            intent.putExtra("habit_list", ArrayList(masterHabitList))
            intent.putExtra("selected_date_str", dateFormatter.format(selectedDate))
            activityLauncher.launch(intent)
        }
    }

    private fun updatePrayerTimeUI(tv: TextView?, j: Jadwal) {
        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        tv?.text = when {
            now < j.subuh -> "Subuh jam ${j.subuh}"
            now < j.dzuhur -> "Dzuhur jam ${j.dzuhur}"
            now < j.ashar -> "Ashar jam ${j.ashar}"
            now < j.maghrib -> "Maghrib jam ${j.maghrib}"
            else -> "Isya jam ${j.isya}"
        }
    }

    override fun getItemCount() = layouts.size
    override fun getItemViewType(pos: Int) = layouts[pos]
}
