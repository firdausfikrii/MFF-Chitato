package com.example.mff_chitato.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mff_chitato.Data.Model.LocationEntity
import com.example.mff_chitato.databinding.ItemLocationBinding

class LocationAdapter(
    private val locationList: List<LocationEntity>,
    private val isAdmin: Boolean = false,
    private val onMapClick: (LocationEntity) -> Unit
) : RecyclerView.Adapter<LocationAdapter.LocationViewHolder>() {

    inner class LocationViewHolder(val binding: ItemLocationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val binding = ItemLocationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LocationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        val item = locationList[position]
        with(holder.binding) {
            tvLocationName.text = item.name
            tvLocationAddress.text = "📍 ${item.address}"
            tvLocationHours.text = "🕒 ${item.hours}"

            if (isAdmin) {
                btnMapAction.text = "Kelola / Hapus Lokasi"
            } else {
                btnMapAction.text = "Petunjuk Arah"
            }

            btnMapAction.setOnClickListener {
                onMapClick(item)
            }
            root.setOnClickListener {
                onMapClick(item)
            }
        }
    }

    override fun getItemCount(): Int = locationList.size
}