package com.example.mff_chitato.Menu

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mff_chitato.Adapter.ProductAdapter
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.Data.Model.ProductEntity
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.FragmentMenuBinding
import kotlinx.coroutines.launch

class MenuFragment : Fragment() {
    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!

    private val productList = mutableListOf<ProductEntity>()
    private lateinit var adapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadProductsFromSupabase()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            productList = productList,
            onItemClick = { selectedProduct ->
                val intent = Intent(requireContext(), DetailActivity::class.java)
                intent.putExtra("nama_produk", selectedProduct.name)
                intent.putExtra("harga_produk", selectedProduct.price)
                intent.putExtra("foto_produk", selectedProduct.imageUrl)
                intent.putExtra("deskripsi_produk", selectedProduct.description)
                startActivity(intent)
            }
        )

        binding.rvMenuList.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvMenuList.adapter = adapter
    }

    private fun loadProductsFromSupabase() {
        lifecycleScope.launch {
            try {
                val itemsFromSupabase = SupabaseClient.apiService.getProducts()
                productList.clear()
                if (itemsFromSupabase.isNotEmpty()) {
                    productList.addAll(itemsFromSupabase)
                } else {
                    loadDefaultProducts()
                }
            } catch (e: Exception) {
                if (productList.isEmpty()) {
                    loadDefaultProducts()
                }
            }
            adapter.notifyDataSetChanged()
        }
    }

    private fun loadDefaultProducts() {
        productList.clear()
        productList.addAll(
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