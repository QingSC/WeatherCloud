package com.example.weathercloud.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weathercloud.R
import com.example.weathercloud.data.remote.model.LifestyleDaily

class LifestyleAdapter : RecyclerView.Adapter<LifestyleAdapter.ViewHolder>() {

    private var items: List<LifestyleDaily> = emptyList()

    fun submitList(list: List<LifestyleDaily>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lifestyle, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvLifestyleName)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvLifestyleCategory)
        private val tvText: TextView = itemView.findViewById(R.id.tvLifestyleText)

        fun bind(daily: LifestyleDaily) {
            tvName.text = daily.name
            tvCategory.text = daily.category
            tvText.text = daily.text
        }
    }
}
