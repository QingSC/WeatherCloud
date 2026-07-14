package com.example.weathercloud.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weathercloud.R
import com.example.weathercloud.data.remote.model.Daily
import com.example.weathercloud.util.TempFormatter

class DailyForecastAdapter : RecyclerView.Adapter<DailyForecastAdapter.ViewHolder>() {

    private var items: List<Daily> = emptyList()

    fun submitList(list: List<Daily>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_daily_forecast, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tvDailyDate)
        private val tvTemp: TextView = itemView.findViewById(R.id.tvDailyTemp)
        private val tvText: TextView = itemView.findViewById(R.id.tvDailyText)
        private val tvWind: TextView = itemView.findViewById(R.id.tvDailyWind)

        fun bind(daily: Daily) {
            tvDate.text = daily.fxDate.substring(5)
            tvTemp.text = "${TempFormatter.format(itemView.context, daily.tempMin)} / ${TempFormatter.format(itemView.context, daily.tempMax)}"
            tvText.text = daily.textDay
            tvWind.text = daily.windDirDay
        }
    }
}
