// api/RoomApi.kt
package com.example.frontend.api

import com.example.frontend.model.Room
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface RoomApi {

    @GET("hotels/{hotelId}/rooms")
    suspend fun getRoomsByHotel(
        @Header("Authorization") token: String,
        @Path("hotelId") hotelId: String
    ): List<Room>

    @Multipart
    @POST("hotels/{hotelId}/rooms")
    suspend fun addRoom(
        @Header("Authorization") token: String,
        @Path("hotelId") hotelId: String,
        @Part("number") number: RequestBody,
        @Part("type") type: RequestBody,
        @Part("price") price: RequestBody,
        @Part("capacity") capacity: RequestBody,
        @Part("description") description: RequestBody?,
        @Part images: List<MultipartBody.Part>
    ): Room

    @Multipart
    @PUT("hotels/{hotelId}/rooms/{roomId}")
    suspend fun updateRoom(
        @Header("Authorization") token: String,
        @Path("hotelId") hotelId: String,
        @Path("roomId") roomId: String,
        @Part("number") number: RequestBody,
        @Part("type") type: RequestBody,
        @Part("price") price: RequestBody,
        @Part("capacity") capacity: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("isAvailable") isAvailable: RequestBody,
        @Part("keepExistingImages") keepExistingImages: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): Room

    @DELETE("hotels/{hotelId}/rooms/{roomId}")
    suspend fun deleteRoom(
        @Header("Authorization") token: String,
        @Path("hotelId") hotelId: String,
        @Path("roomId") roomId: String
    )

    @PATCH("hotels/{hotelId}/rooms/{roomId}/availability")
    suspend fun updateRoomAvailability(
        @Header("Authorization") token: String,
        @Path("hotelId") hotelId: String,
        @Path("roomId") roomId: String,
        @Body body: Map<String, Boolean>
    ): Room


    @GET("hotels/rooms/public/hotel/{hotelId}")
    suspend fun getPublicRoomsByHotel(
        @Path("hotelId") hotelId: String
    ): List<Room>

}