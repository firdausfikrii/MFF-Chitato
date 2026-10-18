package com.example.mff_chitato.Menu

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.FragmentMenuBinding

class MenuFragment : Fragment() {
    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.cardOriginal.setOnClickListener {
            val intent = Intent(requireContext(), DetailActivity::class.java)
            intent.putExtra("nama_produk", "Rengginang Original")
            intent.putExtra("harga_produk", "Rp25.000")
            startActivity(intent)
        }
        binding.cardPedas.setOnClickListener {

            val intent = Intent(requireContext(), DetailActivity::class.java)

            intent.putExtra("nama_produk", "Rengginang Pedas")
            intent.putExtra("harga_produk", "Rp28.000")

            startActivity(intent)
        }
    }
}