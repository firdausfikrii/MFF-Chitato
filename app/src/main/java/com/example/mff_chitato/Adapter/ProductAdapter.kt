package com.example.mff_chitato.Adapter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mff_chitato.Data.Model.ProductEntity
import com.example.mff_chitato.R
import com.example.mff_chitato.databinding.ItemProductBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

            val imgUrl = item.imageUrl
            if (!imgUrl.isNullOrEmpty()) {
                if (imgUrl.startsWith("content://") || imgUrl.startsWith("file://")) {
                    holder.itemView.tag = imgUrl
                    imgProduct.setImageResource(R.drawable.product_detail)

                    val uri = Uri.parse(imgUrl)
                    CoroutineScope(Dispatchers.IO).launch {
                        val bitmap = decodeSampledBitmapFromUri(context, uri, 300, 300)
                        withContext(Dispatchers.Main) {
                            if (holder.itemView.tag == imgUrl) {
                                if (bitmap != null) {
                                    imgProduct.setImageBitmap(bitmap)
                                } else {
                                    imgProduct.setImageResource(R.drawable.product_detail)
                                }
                            }
                        }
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

    private fun decodeSampledBitmapFromUri(context: Context, uri: Uri, reqWidth: Int, reqHeight: Int): Bitmap? {
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
            options.inJustDecodeBounds = false
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val height: Int = options.outHeight
        val width: Int = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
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