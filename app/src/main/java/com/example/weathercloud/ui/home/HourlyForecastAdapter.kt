package com.example.weathercloud.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weathercloud.R
import com.example.weathercloud.data.remote.model.Hourly
import com.example.weathercloud.util.TempFormatter

class HourlyForecastAdapter : RecyclerView.Adapter<HourlyForecastAdapter.ViewHolder>() {

    private var items: List<Hourly> = emptyList()

    fun submitList(list: List<Hourly>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hourly_forecast, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTime: TextView = itemView.findViewById(R.id.tvHourlyTime)
        private val tvTemp: TextView = itemView.findViewById(R.id.tvHourlyTemp)
        private val tvText: TextView = itemView.findViewById(R.id.tvHourlyText)

        fun bind(hourly: Hourly) {
            tvTime.text = hourly.fxTime.substring(11, 16)
            tvTemp.text = TempFormatter.format(itemView.context, hourly.temp)
            tvText.text = hourly.text
        }
    }
}
