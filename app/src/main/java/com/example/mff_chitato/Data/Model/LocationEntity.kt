package com.example.mff_chitato.Data.Model

import com.google.gson.annotations.SerializedName

data class LocationEntity(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("name")
    val name: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("hours")
    val hours: String = "08.00 - 21.00 WIB",

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("status")
    val status: String = "Buka",

    @SerializedName("created_at")
    val createdAt: String? = null
)