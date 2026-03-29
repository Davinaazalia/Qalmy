package com.example.qalmy

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.*

data class CalendarDay(val date: Date, val isToday: Boolean, var isSelected: Boolean = false)

class CalendarAdapter(
    private val days: List<CalendarDay>,
    private val onDateSelected: (Date) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.ViewHolder>() {

    private var selectedPosition: Int = -1

    init {
        // Default selected is today
        selectedPosition = days.indexOfFirst { it.isToday }
        if (selectedPosition != -1) {
            days[selectedPosition].isSelected = true
        }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDayName: TextView = view.findViewById(R.id.tvDayName)
        val tvDayNum: TextView = view.findViewById(R.id.tvDayNum)
        val root: View = view.findViewById(R.id.rootLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_calendar_day, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val day = days[position]
        val cal = Calendar.getInstance()
        cal.time = day.date

        val dayNames = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
        holder.tvDayName.text = dayNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
        holder.tvDayNum.text = cal.get(Calendar.DAY_OF_MONTH).toString()

        if (day.isSelected) {
            holder.root.setBackgroundResource(R.drawable.bg_selected_date)
            holder.tvDayName.setTextColor(Color.WHITE)
            holder.tvDayNum.setTextColor(Color.WHITE)
        } else if (day.isToday) {
            // Outline or subtle indicator for today if not selected
            holder.root.background = null
            holder.tvDayName.setTextColor(Color.parseColor("#2E7D32"))
            holder.tvDayNum.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            holder.root.background = null
            holder.tvDayName.setTextColor(Color.parseColor("#A6A6A6"))
            holder.tvDayNum.setTextColor(Color.BLACK)
        }

        holder.itemView.setOnClickListener {
            val oldPos = selectedPosition
            selectedPosition = holder.adapterPosition

            if (oldPos != -1) {
                days[oldPos].isSelected = false
                notifyItemChanged(oldPos)
            }

            days[selectedPosition].isSelected = true
            notifyItemChanged(selectedPosition)

            onDateSelected(day.date)
        }
    }

    override fun getItemCount(): Int = days.size
}
