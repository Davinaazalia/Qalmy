package com.example.qalmy

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HabitActivity : AppCompatActivity() {

    private lateinit var adapter: HabitAdapter
    private val habitList = mutableListOf<Habit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.kebiasaan)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        // Contoh data kebiasaan awal
        habitList.add(Habit("Membaca Al-Qur'an", "Satu hari satu juz"))
        habitList.add(Habit("Sedekah Subuh", "Sedekah setiap selesai subuh"))
        habitList.add(Habit("Shalat Duha", "Minimal 2 rakaat setiap pagi"))

        val recyclerView = findViewById<RecyclerView>(R.id.rv_habit_list)
        adapter = HabitAdapter(habitList) { selectedHabit ->
            // Logic saat habit diklik (jika perlu)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Setup Search
        val etSearch = findViewById<EditText>(R.id.et_search)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // FAB untuk menambah kebiasaan baru
        findViewById<FloatingActionButton>(R.id.fab_add_habit).setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_habit, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.et_habit_title)
        val etDesc = dialogView.findViewById<EditText>(R.id.et_habit_desc)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Tambah") { _, _ ->
                val title = etTitle.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                if (title.isNotEmpty()) {
                    val newHabit = Habit(title, if (desc.isEmpty()) "Kebiasaan saya" else desc)
                    habitList.add(0, newHabit)
                    adapter.notifyItemInserted(0)
                    findViewById<RecyclerView>(R.id.rv_habit_list).scrollToPosition(0)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
