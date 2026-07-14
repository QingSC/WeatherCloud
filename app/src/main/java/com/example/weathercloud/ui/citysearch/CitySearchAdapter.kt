package com.example.weathercloud.ui.citysearch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weathercloud.R
import com.example.weathercloud.data.remote.model.Location
import com.example.weathercloud.util.CitySearchItem

class CitySearchAdapter(
    private val onCityClick: (Location) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_CITY = 1
    }

    private var items: List<CitySearchItem> = emptyList()

    fun submitList(list: List<CitySearchItem>) {
        items = list
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is CitySearchItem.Header -> TYPE_HEADER
            is CitySearchItem.CityItem -> TYPE_CITY
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_city_search_header, parent, false)
                HeaderViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_city_search_result, parent, false)
                CityViewHolder(view, onCityClick)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is CitySearchItem.Header -> (holder as HeaderViewHolder).bind(item.title)
            is CitySearchItem.CityItem -> (holder as CityViewHolder).bind(item.location)
        }
    }

    override fun getItemCount(): Int = items.size

    class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHeader: TextView = itemView.findViewById(R.id.tvHeader)

        fun bind(title: String) {
            tvHeader.text = title
        }
    }

    class CityViewHolder(itemView: View, private val onCityClick: (Location) -> Unit) : RecyclerView.ViewHolder(itemView) {
        private val tvCityName: TextView = itemView.findViewById(R.id.tvSearchCityName)
        private val tvAdm: TextView = itemView.findViewById(R.id.tvSearchCityAdm)

        fun bind(location: Location) {
            tvCityName.text = location.name
            tvAdm.text = location.adm1
            itemView.setOnClickListener { onCityClick(location) }
        }
    }
}
