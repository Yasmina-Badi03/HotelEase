package com.example.frontend.model

import com.google.gson.annotations.SerializedName

data class Review(
    @SerializedName("_id") val id: String,
    val clientId: User?,
    val hotelId: String,
    val rating: Double,
    val comment: String?,
    val date: String
)

data class CreateReviewRequest(
    val hotelId: String,
    val rating: Int,
    val comment: String
)
