package com.example.mff_chitato.Data.Model

import com.google.gson.annotations.SerializedName

data class ProductEntity(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("name")
    val name: String,

    @SerializedName("price")
    val price: String,

    @SerializedName("description")
    val description: String = "Rengginang gurih renyah",

    @SerializedName("image_url")
    val imageUrl: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
)