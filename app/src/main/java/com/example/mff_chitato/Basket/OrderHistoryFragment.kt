package com.example.mff_chitato.Basket

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mff_chitato.Adapter.OrderAdapter
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.Data.Model.OrderEntity
import com.example.mff_chitato.databinding.FragmentOrderHistoryBinding
import kotlinx.coroutines.launch

class OrderHistoryFragment : Fragment() {

    private var _binding: FragmentOrderHistoryBinding? = null
    private val binding get() = _binding!!

    private val historyList = mutableListOf<OrderEntity>()
    private lateinit var adapter: OrderAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbarOrderHistory.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        setupRecyclerView()
        loadOrderHistory()
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(
            orderList = historyList,
            onItemClick = { item ->
                Toast.makeText(requireContext(), "Pesanan ${item.productName} (${item.status})", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { item ->
                Toast.makeText(requireContext(), "Detail riwayat transaksi ${item.productName}", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvOrderHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrderHistory.adapter = adapter
    }

    private fun loadOrderHistory() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        val activeUsername = sharedPref.getString("username", "Guest") ?: "Guest"

        lifecycleScope.launch {
            try {
                val items = SupabaseClient.apiService.getOrdersByUser("eq.$activeUsername")
                historyList.clear()
                if (items.isNotEmpty()) {
                    historyList.addAll(items)
                }
            } catch (e: Exception) {
                // Jangan isi data dummy default jika kosong/offline
            }
            adapter.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}