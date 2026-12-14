package com.example.mff_chitato.Menu

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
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

    // null = urutan asli, true = harga termurah dulu, false = harga termahal dulu
    private var urutTermurah: Boolean? = null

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
        setupOptionMenu()
        loadProductsFromSupabase()
    }

    private fun setupOptionMenu() {
        binding.toolbar.inflateMenu(R.menu.menu_produk)
        // Ikon titik tiga dibuat putih agar terlihat di toolbar hijau
        binding.toolbar.overflowIcon?.mutate()?.setTint(ContextCompat.getColor(requireContext(), R.color.white))
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_sort_termurah -> {
                    urutTermurah = true
                    urutkanProduk()
                    true
                }
                R.id.action_sort_termahal -> {
                    urutTermurah = false
                    urutkanProduk()
                    true
                }
                R.id.action_refresh -> {
                    loadProductsFromSupabase(dariMenu = true)
                    true
                }
                else -> false
            }
        }
    }

    private fun urutkanProduk() {
        val termurah = urutTermurah ?: return
        // Harga disimpan sebagai teks ("Rp24.000"), jadi ambil angkanya saja
        val harga = { p: ProductEntity -> p.price.filter { it.isDigit() }.toLongOrNull() ?: 0L }
        if (termurah) productList.sortBy(harga) else productList.sortByDescending(harga)
        adapter.notifyDataSetChanged()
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

    private fun loadProductsFromSupabase(dariMenu: Boolean = false) {
        lifecycleScope.launch {
            var berhasil = true
            try {
                val itemsFromSupabase = SupabaseClient.apiService.getProducts()
                productList.clear()
                if (itemsFromSupabase.isNotEmpty()) {
                    productList.addAll(itemsFromSupabase)
                } else {
                    loadDefaultProducts()
                }
            } catch (e: Exception) {
                berhasil = false
                if (productList.isEmpty()) {
                    loadDefaultProducts()
                }
            }
            urutkanProduk()
            adapter.notifyDataSetChanged()
            if (dariMenu) {
                val pesan = if (berhasil) "Menu sudah diperbarui" else "Gagal memuat ulang menu"
                context?.let { Toast.makeText(it, pesan, Toast.LENGTH_SHORT).show() }
            }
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