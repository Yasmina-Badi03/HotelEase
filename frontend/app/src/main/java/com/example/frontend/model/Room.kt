// model/Room.kt
package com.example.frontend.model

import com.google.gson.annotations.SerializedName

data class Room(
    @SerializedName("_id")
    val id: String,

    @SerializedName("number")
    val number: String = "",

    @SerializedName("type")
    val type: String = "double",

    @SerializedName("price")
    val price: Double = 0.0,

    @SerializedName("images")
    val images: List<String> = emptyList(),

    @SerializedName("capacity")
    val capacity: Int = 2,

    @SerializedName("hotelId")
    val hotelId: String = "",

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("isAvailable")
    val isAvailable: Boolean = true,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
)