package com.example.mff_chitato.Menu

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mff_chitato.Adapter.ProductAdapter
import com.example.mff_chitato.Model.ProductModel
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.FragmentMenuBinding

class MenuFragment : Fragment() {
    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val productList = listOf(
            ProductModel("Rengginang Original", "Rp25.000", "★★★★★ 4.8", R.drawable.product_original),
            ProductModel("Rengginang Pedas", "Rp28.000", "★★★★★ 4.7", R.drawable.product_pedas),
            ProductModel("Rengginang Terasi", "Rp27.000", "★★★★★ 4.9", R.drawable.product_terasi),
            ProductModel("Rengginang Keju", "Rp30.000", "★★★★★ 4.6", R.drawable.product_detail)
        )

        val adapter = ProductAdapter(productList) { selectedProduct ->
            val intent = Intent(requireContext(), DetailActivity::class.java)
            intent.putExtra("nama_produk", selectedProduct.name)
            intent.putExtra("harga_produk", selectedProduct.price)
            startActivity(intent)
        }

        binding.rvMenuList.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvMenuList.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}