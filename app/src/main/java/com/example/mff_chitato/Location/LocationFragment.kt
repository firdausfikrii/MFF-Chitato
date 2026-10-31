package com.example.mff_chitato.Location

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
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

        binding.btnMap1.setOnClickListener {
            openMap("Bolu Tipoek Pekanbaru")
        }

        binding.btnMap2.setOnClickListener {
            openMap("Bolu Menara BB Pekanbaru")
        }

        binding.btnMap3.setOnClickListener {
            openMap("Mazaya Panam Pekanbaru")
        }
    }

    private fun openMap(locationQuery: String) {
        val gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(locationQuery))
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")
        if (mapIntent.resolveActivity(requireActivity().packageManager) != null) {
            startActivity(mapIntent)
        } else {
            Toast.makeText(requireContext(), "Petunjuk arah ke $locationQuery", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}