package com.example.qalmy

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.*

data class CalendarDay(val date: Date, val isToday: Boolean)

class CalendarAdapter(private val days: List<CalendarDay>) : RecyclerView.Adapter<CalendarAdapter.ViewHolder>() {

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

        if (day.isToday) {
            holder.root.setBackgroundResource(R.drawable.bg_selected_date)
            holder.tvDayName.setTextColor(Color.WHITE)
            holder.tvDayNum.setTextColor(Color.WHITE)
        } else {
            holder.root.background = null
            holder.tvDayName.setTextColor(Color.parseColor("#A6A6A6"))
            holder.tvDayNum.setTextColor(Color.BLACK)
        }
    }

    override fun getItemCount(): Int = days.size
}
