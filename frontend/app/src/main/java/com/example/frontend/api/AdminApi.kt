package com.example.frontend.api

import com.example.frontend.model.User
import retrofit2.Response
import retrofit2.http.*

interface AdminApi {

    @GET("hoteliers")
    suspend fun getHoteliers(): Response<List<User>>

    @POST("hoteliers")
    suspend fun addHotelier(@Body body: Map<String, String>): Response<User>

    @PUT("hoteliers/{id}")
    suspend fun updateHotelier(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Response<User>

    @DELETE("hoteliers/{id}")
    suspend fun deleteHotelier(@Path("id") id: String): Response<Map<String, String>>
}
