package com.example.weathercloud.ui.citymanage

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weathercloud.R
import com.example.weathercloud.data.local.entity.CityEntity

sealed class CityManageItem {
    data class Header(val province: String) : CityManageItem()
    data class City(val entity: CityEntity) : CityManageItem()
}

class CityManageAdapter(
    private val onCityClick: (CityEntity) -> Unit,
    private val onDeleteClick: (CityEntity) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_CITY = 1
    }

    private var items: List<CityManageItem> = emptyList()

    fun submitList(list: List<CityEntity>) {
        items = list.groupBy { it.province.ifBlank { "其他" } }
            .toSortedMap()
            .flatMap { (province, cities) ->
                listOf(CityManageItem.Header(province)) +
                        cities.map { CityManageItem.City(it) }
            }
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is CityManageItem.Header -> TYPE_HEADER
            is CityManageItem.City -> TYPE_CITY
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_city_manage_header, parent, false)
                HeaderViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_city_manage, parent, false)
                CityViewHolder(view, onCityClick, onDeleteClick)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is CityManageItem.Header -> (holder as HeaderViewHolder).bind(item.province)
            is CityManageItem.City -> (holder as CityViewHolder).bind(item.entity)
        }
    }

    override fun getItemCount(): Int = items.size

    fun getItemAt(position: Int): CityEntity? {
        return when (val item = items.getOrNull(position)) {
            is CityManageItem.City -> item.entity
            else -> null
        }
    }

    class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHeader: TextView = itemView.findViewById(R.id.tvHeader)

        fun bind(province: String) {
            tvHeader.text = province
        }
    }

    class CityViewHolder(itemView: View, private val onCityClick: (CityEntity) -> Unit, private val onDeleteClick: (CityEntity) -> Unit) : RecyclerView.ViewHolder(itemView) {
        private val tvCityName: TextView = itemView.findViewById(R.id.tvCityName)
        private val tvDefault: TextView = itemView.findViewById(R.id.tvDefault)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(city: CityEntity) {
            tvCityName.text = city.cityName
            tvDefault.visibility = if (city.isDefault == 1) View.VISIBLE else View.GONE

            itemView.setOnClickListener { onCityClick(city) }
            btnDelete.setOnClickListener { onDeleteClick(city) }
        }
    }
}
