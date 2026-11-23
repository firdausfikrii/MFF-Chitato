package com.example.mff_chitato.Location

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mff_chitato.Adapter.LocationAdapter
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.Data.Model.LocationEntity
import com.example.mff_chitato.databinding.FragmentLocationBinding
import kotlinx.coroutines.launch

class LocationFragment : Fragment() {

    private var _binding: FragmentLocationBinding? = null
    private val binding get() = _binding!!

    private val locationList = mutableListOf<LocationEntity>()
    private lateinit var adapter: LocationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadLocationsFromSupabase()
    }

    private fun setupRecyclerView() {
        adapter = LocationAdapter(
            locationList = locationList,
            onMapClick = { location ->
                openGoogleMapsLocation(location.latitude, location.longitude, location.name)
            }
        )
        binding.rvLocations.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLocations.adapter = adapter
    }

    private fun loadLocationsFromSupabase() {
        lifecycleScope.launch {
            try {
                val items = SupabaseClient.apiService.getLocations()
                locationList.clear()
                if (items.isNotEmpty()) {
                    locationList.addAll(items)
                } else {
                    loadDefaultLocations()
                }
            } catch (e: Exception) {
                if (locationList.isEmpty()) {
                    loadDefaultLocations()
                }
            }
            adapter.notifyDataSetChanged()
        }
    }

    private fun loadDefaultLocations() {
        locationList.clear()
        locationList.addAll(
            listOf(
                LocationEntity(id = 1, name = "1. Bolu Tipoek", address = "Jl. HR. Soebrantas No. 12, Panam, Pekanbaru", hours = "08.00 - 22.00 WIB", latitude = 0.436620, longitude = 101.457596),
                LocationEntity(id = 2, name = "2. Bolu Menara B.B", address = "Jl. Jend. Sudirman No. 88, Pekanbaru", hours = "07.30 - 21.30 WIB", latitude = 0.486652, longitude = 101.494370),
                LocationEntity(id = 3, name = "3. Mazaya Panam", address = "Jl. Tabek Gadang No. 45, Panam, Pekanbaru", hours = "08.00 - 21.00 WIB", latitude = 0.464091, longitude = 101.394663)
            )
        )
    }

    private fun openGoogleMapsLocation(latitude: Double, longitude: Double, label: String) {
        val geoUriString = "geo:$latitude,$longitude?q=$latitude,$longitude(" + Uri.encode(label) + ")"
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUriString.toUri())
        mapIntent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(mapIntent)
        } catch (e: Exception) {
            val webUriString = "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"
            val webIntent = Intent(Intent.ACTION_VIEW, webUriString.toUri())
            try {
                startActivity(webIntent)
            } catch (ex: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Tidak dapat membuka peta untuk $label",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}