package com.example.mff_chitato.Data.Model

import com.google.gson.annotations.SerializedName

data class OrderEntity(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("user_username")
    val userUsername: String,

    @SerializedName("product_name")
    val productName: String,

    @SerializedName("quantity")
    val quantity: Int,

    @SerializedName("total_price")
    val totalPrice: String,

    @SerializedName("status")
    val status: String = "Diproses",

    @SerializedName("image_url")
    val imageUrl: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
)