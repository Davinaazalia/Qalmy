package com.example.qalmy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HabitAdapter(
    private var fullList: MutableList<Habit>,
    private val onEditClick: (Habit) -> Unit,
    private val onDeleteClick: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.ViewHolder>() {

    private var filteredList = fullList.toMutableList()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvSubtitle: TextView = view.findViewById(R.id.tvSubtitle)
        val ivEdit: ImageView = view.findViewById(R.id.iv_edit)
        val ivDelete: ImageView = view.findViewById(R.id.iv_delete)
        val cbHabit: CheckBox = view.findViewById(R.id.cb_habit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val habit = filteredList[position]
        holder.tvTitle.text = habit.title
        
        if (habit.description.isNullOrBlank()) {
            holder.tvSubtitle.text = "-"
        } else {
            holder.tvSubtitle.text = habit.description
        }

        // Set status checkbox tanpa memicu listener saat binding
        holder.cbHabit.setOnCheckedChangeListener(null)
        holder.cbHabit.isChecked = habit.isDone

        holder.cbHabit.setOnCheckedChangeListener { _, isChecked ->
            habit.isDone = isChecked
        }

        holder.ivEdit.setOnClickListener {
            onEditClick(habit)
        }

        holder.ivDelete.setOnClickListener {
            onDeleteClick(habit)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun updateData(newList: List<Habit>) {
        fullList = newList.toMutableList()
        filteredList = fullList.toMutableList()
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            fullList.toMutableList()
        } else {
            fullList.filter {
                it.title.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }
}
