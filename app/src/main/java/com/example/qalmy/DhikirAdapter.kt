package com.example.qalmy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.*

class DhikirAdapter(
    private var fullList: List<Dhikir>,
    private val onItemClick: (Dhikir) -> Unit
) : RecyclerView.Adapter<DhikirAdapter.ViewHolder>() {

    private var filteredList: MutableList<Dhikir> = fullList.toMutableList()
    private var isAscending = true

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dhikir, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dhikir = filteredList[position]
        holder.tvTitle.text = dhikir.title
        holder.itemView.setOnClickListener { onItemClick(dhikir) }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        val lowerCaseQuery = query.lowercase(Locale.getDefault())
        filteredList = if (lowerCaseQuery.isEmpty()) {
            fullList.toMutableList()
        } else {
            fullList.filter {
                it.title.lowercase(Locale.getDefault()).contains(lowerCaseQuery)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun sortList() {
        if (isAscending) {
            filteredList.sortByDescending { it.title }
        } else {
            filteredList.sortBy { it.title }
        }
        isAscending = !isAscending
        notifyDataSetChanged()
    }
}