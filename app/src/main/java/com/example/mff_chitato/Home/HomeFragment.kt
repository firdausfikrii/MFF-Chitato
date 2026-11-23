package com.example.mff_chitato.Home

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mff_chitato.Adapter.ProductAdapter
import com.example.mff_chitato.AuthActivity
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.Data.Model.ProductEntity
import com.example.mff_chitato.Menu.DetailActivity
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val homeProductList = mutableListOf<ProductEntity>()
    private lateinit var adapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)

        setupRecyclerView()
        loadHomeProductsFromSupabase()

        // Tombol Logout
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { dialog, _ ->
                    val editor = sharedPref.edit()
                    editor.remove("isLogin")
                    editor.apply()

                    dialog.dismiss()
                    val intent = Intent(requireContext(), AuthActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton("Tidak") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            productList = homeProductList,
            onItemClick = { selectedProduct ->
                val intent = Intent(requireContext(), DetailActivity::class.java)
                intent.putExtra("nama_produk", selectedProduct.name)
                intent.putExtra("harga_produk", selectedProduct.price)
                intent.putExtra("foto_produk", selectedProduct.imageUrl)
                intent.putExtra("deskripsi_produk", selectedProduct.description)
                startActivity(intent)
            }
        )

        binding.rvHomeProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvHomeProducts.adapter = adapter
    }

    private fun loadHomeProductsFromSupabase() {
        lifecycleScope.launch {
            try {
                val itemsFromSupabase = SupabaseClient.apiService.getProducts()
                homeProductList.clear()
                if (itemsFromSupabase.isNotEmpty()) {
                    homeProductList.addAll(itemsFromSupabase)
                } else {
                    loadDefaultHomeProducts()
                }
            } catch (e: Exception) {
                if (homeProductList.isEmpty()) {
                    loadDefaultHomeProducts()
                }
            }
            adapter.notifyDataSetChanged()
        }
    }

    private fun loadDefaultHomeProducts() {
        homeProductList.clear()
        homeProductList.addAll(
            listOf(
                ProductEntity(id = 1, name = "Rengginang Original", price = "Rp25.000", description = "Rengginang gurih original renyah", imageUrl = "product_original"),
                ProductEntity(id = 2, name = "Rengginang Pedas", price = "Rp28.000",  description = "Rengginang pedas dengan bumbu balado spesial", imageUrl = "product_pedas"),
                ProductEntity(id = 3, name = "Rengginang Terasi", price = "Rp27.000",  description = "Rengginang khas dengan paduan terasi udang pilihan", imageUrl = "product_terasi"),
                ProductEntity(id = 4, name = "Rengginang Keju", price = "Rp30.000",  description = "Rengginang gurih bertabur keju premium", imageUrl = "product_detail")
            )
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}