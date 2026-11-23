package com.example.mff_chitato.Basket

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mff_chitato.Adapter.OrderAdapter
import com.example.mff_chitato.Data.Api.SupabaseClient
import com.example.mff_chitato.Data.Model.OrderEntity
import com.example.mff_chitato.databinding.FragmentBasketBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class BasketFragment : Fragment() {

    private var _binding: FragmentBasketBinding? = null
    private val binding get() = _binding!!

    private val orderList = mutableListOf<OrderEntity>()
    private lateinit var adapter: OrderAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBasketBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadOrdersFromSupabase()

        binding.btnCheckout.setOnClickListener {
            if (orderList.isNotEmpty()) {
                Toast.makeText(requireContext(), "Pesanan Berhasil Diproses!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Keranjang Anda masih kosong!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(
            orderList = orderList,
            onItemClick = { selectedOrder ->
                showEditOrderDialog(selectedOrder)
            },
            onDeleteClick = { selectedOrder ->
                showDeleteOrderDialog(selectedOrder)
            }
        )

        binding.rvOrderList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrderList.adapter = adapter
    }

    // 2. READ: Mengambil Daftar Pesanan Pengguna Aktif dari Supabase
    private fun loadOrdersFromSupabase() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        val activeUsername = sharedPref.getString("username", "Guest") ?: "Guest"

        lifecycleScope.launch {
            try {
                val ordersFromSupabase = SupabaseClient.apiService.getOrdersByUser("eq.$activeUsername")
                orderList.clear()
                if (ordersFromSupabase.isNotEmpty()) {
                    orderList.addAll(ordersFromSupabase)
                } else {
                    loadDefaultOrders(activeUsername)
                }
            } catch (e: Exception) {
                if (orderList.isEmpty()) {
                    loadDefaultOrders(activeUsername)
                }
            }
            adapter.notifyDataSetChanged()
            updatePaymentSummary()
        }
    }

    private fun loadDefaultOrders(username: String) {
        orderList.clear()
        orderList.addAll(
            listOf(
                OrderEntity(id = 1, userUsername = username, productName = "Rengginang Original", quantity = 1, totalPrice = "Rp25.000", status = "Diproses", imageUrl = "product_original"),
                OrderEntity(id = 2, userUsername = username, productName = "Rengginang Pedas", quantity = 2, totalPrice = "Rp28.000", status = "Diproses", imageUrl = "product_pedas")
            )
        )
    }

    private fun updatePaymentSummary() {
        var subtotal = 0
        for (order in orderList) {
            val digitsOnly = order.totalPrice.replace("[^0-9]".toRegex(), "")
            val unitPrice = digitsOnly.toIntOrNull() ?: 25000
            subtotal += (unitPrice * order.quantity)
        }
        val shipping = if (orderList.isNotEmpty()) 10000 else 0
        val total = subtotal + shipping

        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        binding.tvSubtotal.text = formatter.format(subtotal).replace(",00", "")
        binding.tvTotalPayment.text = formatter.format(total).replace(",00", "")
    }

    // 3. UPDATE: Edit Kuantitas Pesanan
    private fun showEditOrderDialog(order: OrderEntity) {
        val context = requireContext()
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 30)
        }

        val etQty = EditText(context).apply {
            hint = "Jumlah Kuantitas"
            setText(order.quantity.toString())
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        layout.addView(etQty)

        MaterialAlertDialogBuilder(context)
            .setTitle("Ubah Jumlah ${order.productName}")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val newQty = etQty.text.toString().trim().toIntOrNull() ?: order.quantity

                lifecycleScope.launch {
                    try {
                        val idFilter = "eq.${order.id ?: 1}"
                        val updateData = mapOf("quantity" to newQty.toString())
                        SupabaseClient.apiService.updateOrder(idFilter, updateData)
                        Toast.makeText(context, "Kuantitas diperbarui!", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val index = orderList.indexOfFirst { it.id == order.id }
                        if (index != -1) {
                            orderList[index] = order.copy(quantity = newQty)
                        }
                    }
                    loadOrdersFromSupabase()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // 4. DELETE: Hapus Pesanan
    private fun showDeleteOrderDialog(order: OrderEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Item Pesanan")
            .setMessage("Apakah Anda yakin ingin menghapus ${order.productName} dari Supabase?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val idFilter = "eq.${order.id ?: 1}"
                        SupabaseClient.apiService.deleteOrder(idFilter)
                        Toast.makeText(requireContext(), "Item dihapus dari Supabase!", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        orderList.remove(order)
                    }
                    loadOrdersFromSupabase()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}