package com.example.frontend.model

import com.google.gson.annotations.SerializedName


data class Hotel(
    @SerializedName("_id")
    val id: String? = null,

    @SerializedName("name")
    val name: String = "",

    @SerializedName("address")
    val address: String = "",

    @SerializedName("city")
    val city: String = "",

    @SerializedName("country")
    val country: String = "",

    @SerializedName("mainImage")
    val mainImage: String? = null,

    @SerializedName("images")
    val images: List<String> = emptyList(),

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("amenities")
    val amenities: List<String> = emptyList(),

    @SerializedName("ownerId")
    val ownerId: String? = null,

    @SerializedName("rating")
    val rating: Double = 0.0,

    @SerializedName("reviewCount")
    val reviewCount: Int = 0
)
