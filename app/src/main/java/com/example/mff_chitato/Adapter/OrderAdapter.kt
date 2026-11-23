package com.example.mff_chitato.Adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mff_chitato.Data.Model.OrderEntity
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.ItemOrderBinding

class OrderAdapter(
    private val orderList: List<OrderEntity>,
    private val onItemClick: (OrderEntity) -> Unit,
    private val onDeleteClick: (OrderEntity) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val item = orderList[position]
        val context = holder.itemView.context

        with(holder.binding) {
            tvOrderProductName.text = item.productName
            tvOrderPrice.text = item.totalPrice
            tvOrderStatus.text = "Status: ${item.status}"
            tvOrderQty.text = "${item.quantity}x"

            // MEMUAT FOTO SESUAI PRODUK YANG DIPESAN (URI LOKAL / DRAWABLE)
            val imgUrl = item.imageUrl
            if (!imgUrl.isNullOrEmpty()) {
                if (imgUrl.startsWith("content://") || imgUrl.startsWith("file://")) {
                    try {
                        imgOrder.setImageURI(Uri.parse(imgUrl))
                    } catch (e: Exception) {
                        imgOrder.setImageResource(R.drawable.product_detail)
                    }
                } else {
                    val resId = context.resources.getIdentifier(imgUrl, "drawable", context.packageName)
                    if (resId != 0) {
                        imgOrder.setImageResource(resId)
                    } else {
                        imgOrder.setImageResource(getDefaultDrawable(item.productName))
                    }
                }
            } else {
                imgOrder.setImageResource(getDefaultDrawable(item.productName))
            }

            root.setOnClickListener {
                onItemClick(item)
            }

            btnDeleteOrder.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }

    private fun getDefaultDrawable(productName: String): Int {
        return when {
            productName.contains("Original", ignoreCase = true) -> R.drawable.product_original
            productName.contains("Pedas", ignoreCase = true) -> R.drawable.product_pedas
            productName.contains("Terasi", ignoreCase = true) -> R.drawable.product_terasi
            else -> R.drawable.product_detail
        }
    }

    override fun getItemCount(): Int = orderList.size
}