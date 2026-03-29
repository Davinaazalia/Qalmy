package com.example.qalmy

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class AllRoutineActivity : AppCompatActivity() {

    private lateinit var rvAllRoutines: RecyclerView
    private lateinit var pbRoutine: ProgressBar
    private lateinit var tvProgressStatus: TextView
    private lateinit var ivBack: ImageView

    private var masterHabitList: ArrayList<Habit> = arrayListOf()
    private var activeDhikirs: ArrayList<ActiveDhikir> = arrayListOf()
    private var selectedDateStr: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_routine)

        rvAllRoutines = findViewById(R.id.rv_all_routines)
        pbRoutine = findViewById(R.id.pb_routine)
        tvProgressStatus = findViewById(R.id.tv_progress_status)
        ivBack = findViewById(R.id.iv_back)

        ivBack.setOnClickListener { finish() }

        masterHabitList = intent.getSerializableExtra("habit_list") as? ArrayList<Habit> ?: arrayListOf()
        activeDhikirs = intent.getSerializableExtra("active_dhikirs") as? ArrayList<ActiveDhikir> ?: arrayListOf()
        selectedDateStr = intent.getStringExtra("selected_date_str") ?: ""

        setupRecyclerView()
        updateProgress()
    }

    private fun setupRecyclerView() {
        val allRoutines = mutableListOf<RoutineItem>()
        
        // Add Dhikirs
        activeDhikirs.forEach {
            allRoutines.add(RoutineItem.DhikrItem(it))
        }

        // Add Habits for today
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val selectedDate = sdf.parse(selectedDateStr) ?: Date()
        val cal = Calendar.getInstance().apply { time = selectedDate }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

        val habitsForToday = masterHabitList.filter { habit ->
            habit.repeatDays.contains(dayOfWeek) || habit.specificDates.contains(selectedDateStr)
        }

        habitsForToday.forEach {
            allRoutines.add(RoutineItem.HabitItem(it))
        }

        rvAllRoutines.layoutManager = LinearLayoutManager(this)
        rvAllRoutines.adapter = AllRoutineAdapter(allRoutines)
    }

    private fun updateProgress() {
        val total = activeDhikirs.size + masterHabitList.count { habit ->
             val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
             val selectedDate = sdf.parse(selectedDateStr) ?: Date()
             val cal = Calendar.getInstance().apply { time = selectedDate }
             val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
             habit.repeatDays.contains(dayOfWeek) || habit.specificDates.contains(selectedDateStr)
        }
        
        val completedDhikirs = activeDhikirs.count { it.isDone }
        val completedHabits = masterHabitList.count { habit ->
             val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
             val selectedDate = sdf.parse(selectedDateStr) ?: Date()
             val cal = Calendar.getInstance().apply { time = selectedDate }
             val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
             (habit.repeatDays.contains(dayOfWeek) || habit.specificDates.contains(selectedDateStr)) && habit.isDone
        }
        
        val completed = completedDhikirs + completedHabits
        
        pbRoutine.max = if (total == 0) 100 else total
        pbRoutine.progress = completed
        tvProgressStatus.text = "$completed dari $total rutinitas selesai"
    }

    sealed class RoutineItem {
        data class DhikrItem(val activeDhikir: ActiveDhikir) : RoutineItem()
        data class HabitItem(val habit: Habit) : RoutineItem()
    }

    inner class AllRoutineAdapter(private val items: List<RoutineItem>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_routine, parent, false)
            return object : RecyclerView.ViewHolder(view) {}
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val item = items[position]
            val tvTitle = holder.itemView.findViewById<TextView>(R.id.tvTitle)
            val tvSubtitle = holder.itemView.findViewById<TextView>(R.id.tvSubtitle)
            val cbRoutine = holder.itemView.findViewById<CheckBox>(R.id.cbRoutine)
            val iconContainer = holder.itemView.findViewById<View>(R.id.iconContainer)
            val ivIcon = holder.itemView.findViewById<ImageView>(R.id.ivIcon)

            when (item) {
                is RoutineItem.DhikrItem -> {
                    tvTitle.text = item.activeDhikir.dhikir.title
                    tvSubtitle.text = "Target: ${item.activeDhikir.currentCount}/${item.activeDhikir.targetCount}"
                    cbRoutine.isChecked = item.activeDhikir.isDone
                    cbRoutine.isEnabled = false
                    iconContainer.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#2E7D32"))
                    ivIcon.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
                    ivIcon.setImageResource(android.R.drawable.ic_menu_preferences)
                }
                is RoutineItem.HabitItem -> {
                    tvTitle.text = item.habit.title
                    tvSubtitle.text = item.habit.description
                    cbRoutine.isChecked = item.habit.isDone
                    cbRoutine.setOnCheckedChangeListener { _, isChecked ->
                        item.habit.isDone = isChecked
                        updateProgress()
                    }
                    iconContainer.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F5F5F5"))
                    ivIcon.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#A6A6A6"))
                    ivIcon.setImageResource(android.R.drawable.ic_menu_today)
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
