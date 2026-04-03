package com.example.frontend.model
import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("_id") val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String?,
    val role: String
)
