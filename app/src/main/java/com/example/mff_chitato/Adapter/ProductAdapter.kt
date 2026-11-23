package com.example.mff_chitato.Adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mff_chitato.Data.Model.ProductEntity
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.ItemProductBinding

class ProductAdapter(
    private val productList: List<ProductEntity>,
    private val onItemClick: (ProductEntity) -> Unit,
    private val onDetailClick: ((ProductEntity) -> Unit)? = null,
    private val onEditClick: ((ProductEntity) -> Unit)? = null,
    private val onDeleteClick: ((ProductEntity) -> Unit)? = null
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val item = productList[position]
        val context = holder.itemView.context

        with(holder.binding) {
            tvProductName.text = item.name
            tvProductPrice.text = item.price

            // MEMUAT FOTO LOKAL (Penyimpanan Galeri HP / Drawable Lokal)
            val imgUrl = item.imageUrl
            if (!imgUrl.isNullOrEmpty()) {
                if (imgUrl.startsWith("content://") || imgUrl.startsWith("file://")) {
                    try {
                        imgProduct.setImageURI(Uri.parse(imgUrl))
                    } catch (e: Exception) {
                        imgProduct.setImageResource(R.drawable.product_detail)
                    }
                } else {
                    val resId = context.resources.getIdentifier(imgUrl, "drawable", context.packageName)
                    if (resId != 0) {
                        imgProduct.setImageResource(resId)
                    } else {
                        imgProduct.setImageResource(getDefaultDrawable(item.name))
                    }
                }
            } else {
                imgProduct.setImageResource(getDefaultDrawable(item.name))
            }

            btnDetail.setOnClickListener {
                if (onDetailClick != null) {
                    onDetailClick.invoke(item)
                } else {
                    onItemClick(item)
                }
            }

            root.setOnClickListener {
                onItemClick(item)
            }

            root.setOnLongClickListener {
                onEditClick?.invoke(item)
                true
            }
        }
    }

    private fun getDefaultDrawable(name: String): Int {
        return when {
            name.contains("Original", ignoreCase = true) -> R.drawable.product_original
            name.contains("Pedas", ignoreCase = true) -> R.drawable.product_pedas
            name.contains("Terasi", ignoreCase = true) -> R.drawable.product_terasi
            else -> R.drawable.product_detail
        }
    }

    override fun getItemCount(): Int = productList.size
}