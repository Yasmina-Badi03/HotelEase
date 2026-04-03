// HotelApi.kt
package com.example.frontend.api

import com.example.frontend.model.Hotel
import okhttp3.MultipartBody
import okhttp3.RequestBody

import retrofit2.http.*
import retrofit2.Response


interface HotelApi {

    @GET("hotels")
    suspend fun getHotels(): List<Hotel>

    @Multipart
    @POST("hotels")
    suspend fun addHotel(
        @Header("Authorization") token: String,
        @Part("name") name: RequestBody,
        @Part("address") address: RequestBody,
        @Part("city") city: RequestBody,
        @Part("country") country: RequestBody,
        @Part("description") description: RequestBody,
        @Part("amenities") amenities: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): Hotel

    @GET("hotels/my-hotels")
    suspend fun getMyHotels(
        @Header("Authorization") token: String
    ): List<Hotel>

    @DELETE("hotels/{id}")
    suspend fun deleteHotel(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Unit>

    @Multipart
    @PUT("hotels/{id}")
    suspend fun updateHotel(
        @Header("Authorization") token: String,
        @Path("id") hotelId: String,
        @Part("name") name: RequestBody,
        @Part("address") address: RequestBody,
        @Part("city") city: RequestBody,
        @Part("country") country: RequestBody,
        @Part("description") description: RequestBody,
        @Part("amenities") amenities: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): retrofit2.Response<Hotel>

}