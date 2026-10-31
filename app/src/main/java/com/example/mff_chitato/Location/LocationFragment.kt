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
import com.example.mff_chitato.databinding.FragmentLocationBinding

class LocationFragment : Fragment() {

    private var _binding: FragmentLocationBinding? = null
    private val binding get() = _binding!!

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

        // 1. Bolu Tipoek (Pekanbaru, Riau)
        binding.btnMap1.setOnClickListener {
            openGoogleMapsLocation(
                latitude = 0.4366203592198526,
                longitude = 101.45759612866266,
                label = "Bolu Tipoek Pekanbaru"
            )
        }

        // 2. Bolu Menara B.B Sudirman (Pekanbaru, Riau)
        binding.btnMap2.setOnClickListener {
            openGoogleMapsLocation(
                latitude = 0.48665215383690424,
                longitude = 101.49437089555218,
                label = "Bolu Menara B.B Pekanbaru"
            )
        }

        // 3. Mazaya Panam (Pekanbaru, Riau)
        binding.btnMap3.setOnClickListener {
            openGoogleMapsLocation(
                latitude = 0.46409199254041006,
                longitude = 101.39466326527481,
                label = "Mazaya Panam Pekanbaru"
            )
        }
    }

    /**
     * Membuka Google Maps Intent dengan titik koordinat asli (Latitude, Longitude) dan Label Nama Outlet.
     * Mengikuti panduan resmi Google Maps Intents:
     * https://developer.android.com/guide/components/google-maps-intents
     */
    private fun openGoogleMapsLocation(latitude: Double, longitude: Double, label: String) {
        // Format URI Google Maps Intent: geo:latitude,longitude?q=latitude,longitude(label)
        val geoUriString = "geo:$latitude,$longitude?q=$latitude,$longitude(" + Uri.encode(label) + ")"
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUriString.toUri())
        mapIntent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(mapIntent)
        } catch (e: Exception) {
            // Fallback jika aplikasi Google Maps tidak terpasang, buka lewat browser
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