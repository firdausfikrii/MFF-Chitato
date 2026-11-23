package com.example.mff_chitato.Data.Model

import com.google.gson.annotations.SerializedName

data class UserModel(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("nama")
    val nama: String,

    @SerializedName("no_hp")
    val noHp: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("created_at")
    val createdAt: String? = null
)