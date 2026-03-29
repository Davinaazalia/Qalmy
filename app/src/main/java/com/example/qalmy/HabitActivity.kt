package com.example.qalmy

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.*

class HabitActivity : AppCompatActivity() {

    private lateinit var adapter: HabitAdapter
    private val habitList = mutableListOf<Habit>()
    private var selectedDateStr: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.kebiasaan)

        selectedDateStr = intent.getStringExtra("selected_date_str")

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            saveAndExit()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                saveAndExit()
            }
        })

        val existingHabits = intent.getSerializableExtra("habit_list") as? ArrayList<Habit>
        if (existingHabits != null && existingHabits.isNotEmpty()) {
            habitList.addAll(existingHabits)
        } else {
            habitList.add(Habit("Duha", "Shalat sunnah di pagi hari"))
            habitList.add(Habit("Tahajud", "Shalat sunnah di sepertiga malam"))
            habitList.add(Habit("Sadaqah", "Berbagi ke sesama"))
            habitList.add(Habit("Read Quran", "Membaca kitab suci Al-Qur'an"))
        }

        val recyclerView = findViewById<RecyclerView>(R.id.rv_habit_list)
        adapter = HabitAdapter(
            habitList,
            onEditClick = { habit -> showEditHabitDialog(habit) },
            onDeleteClick = { habit -> showDeleteConfirmDialog(habit) }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val etSearch = findViewById<EditText>(R.id.et_search)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<FloatingActionButton>(R.id.fab_add_habit).setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun saveAndExit() {
        val resultIntent = Intent()
        resultIntent.putExtra("updated_habit_list", ArrayList(habitList))
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_habit, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.et_habit_title)
        val etDesc = dialogView.findViewById<EditText>(R.id.et_habit_desc)
        val cgDays = dialogView.findViewById<ChipGroup>(R.id.cg_days)
        val swNotify = dialogView.findViewById<SwitchMaterial>(R.id.sw_notification)
        val btnPickTime = dialogView.findViewById<Button>(R.id.btn_pick_time)

        var selectedTime: String? = null

        swNotify.setOnCheckedChangeListener { _, isChecked ->
            btnPickTime.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (isChecked && selectedTime == null) {
                showTimePicker { time -> 
                    selectedTime = time
                    btnPickTime.text = "Waktu: $time"
                }
            }
        }

        btnPickTime.setOnClickListener {
            showTimePicker { time -> 
                selectedTime = time
                btnPickTime.text = "Waktu: $time"
            }
        }

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Tambah") { _, _ ->
                val title = etTitle.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                if (title.isNotEmpty()) {
                    val days = getSelectedDays(cgDays)
                    val newHabit = Habit(title, desc, false, days, swNotify.isChecked, selectedTime)
                    
                    // OTOMATIS TAMBAHKAN TANGGAL SAAT INI AGAR MUNCUL DI HOME
                    selectedDateStr?.let { newHabit.specificDates.add(it) }
                    
                    habitList.add(0, newHabit)
                    adapter.updateData(habitList)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_habit, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.et_habit_title)
        val etDesc = dialogView.findViewById<EditText>(R.id.et_habit_desc)
        val cgDays = dialogView.findViewById<ChipGroup>(R.id.cg_days)
        val swNotify = dialogView.findViewById<SwitchMaterial>(R.id.sw_notification)
        val btnPickTime = dialogView.findViewById<Button>(R.id.btn_pick_time)

        etTitle.setText(habit.title)
        etDesc.setText(habit.description)
        swNotify.isChecked = habit.isNotificationOn
        var selectedTime = habit.notificationTime
        
        if (habit.isNotificationOn) {
            btnPickTime.visibility = View.VISIBLE
            btnPickTime.text = "Waktu: ${habit.notificationTime ?: "Pilih"}"
        }

        for (i in 0 until cgDays.childCount) {
            (cgDays.getChildAt(i) as? Chip)?.isChecked = false
        }
        setSelectedDays(cgDays, habit.repeatDays)

        swNotify.setOnCheckedChangeListener { _, isChecked ->
            btnPickTime.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (isChecked && selectedTime == null) {
                showTimePicker { time -> 
                    selectedTime = time
                    btnPickTime.text = "Waktu: $time"
                }
            }
        }

        btnPickTime.setOnClickListener {
            showTimePicker { time -> 
                selectedTime = time
                btnPickTime.text = "Waktu: $time"
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Kebiasaan")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val newTitle = etTitle.text.toString().trim()
                val newDesc = etDesc.text.toString().trim()
                if (newTitle.isNotEmpty()) {
                    habit.title = newTitle
                    habit.description = newDesc
                    habit.repeatDays = getSelectedDays(cgDays)
                    habit.isNotificationOn = swNotify.isChecked
                    habit.notificationTime = selectedTime
                    
                    // OTOMATIS TAMBAHKAN TANGGAL SAAT INI AGAR MUNCUL DI HOME
                    selectedDateStr?.let { habit.specificDates.add(it) }

                    adapter.updateData(habitList)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showTimePicker(onTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, h, m ->
            val time = String.format("%02d:%02d", h, m)
            onTimeSelected(time)
        }, hour, minute, true).show()
    }

    private fun getSelectedDays(chipGroup: ChipGroup): List<Int> {
        val days = mutableListOf<Int>()
        val dayMap = mapOf(
            R.id.chip_sun to 1, R.id.chip_mon to 2, R.id.chip_tue to 3,
            R.id.chip_wed to 4, R.id.chip_thu to 5, R.id.chip_fri to 6, R.id.chip_sat to 7
        )
        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as Chip
            if (chip.isChecked) {
                dayMap[chip.id]?.let { days.add(it) }
            }
        }
        return days
    }

    private fun setSelectedDays(chipGroup: ChipGroup, days: List<Int>) {
        val dayMap = mapOf(
            1 to R.id.chip_sun, 2 to R.id.chip_mon, 3 to R.id.chip_tue,
            4 to R.id.chip_wed, 5 to R.id.chip_thu, 6 to R.id.chip_fri, 7 to R.id.chip_sat
        )
        days.forEach { day ->
            dayMap[day]?.let { id ->
                chipGroup.findViewById<Chip>(id)?.isChecked = true
            }
        }
    }

    private fun showDeleteConfirmDialog(habit: Habit) {
        AlertDialog.Builder(this)
            .setTitle("Hapus")
            .setMessage("Apakah Anda yakin ingin menghapus kebiasaan ini?")
            .setPositiveButton("Ya") { _, _ ->
                habitList.remove(habit)
                adapter.updateData(habitList)
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}
