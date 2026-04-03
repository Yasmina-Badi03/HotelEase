package com.example.frontend.api

import com.example.frontend.model.Booking
import com.example.frontend.model.BookingResponse
import com.example.frontend.model.BookingWithDetails
import com.example.frontend.model.CreateBookingRequest
import com.example.frontend.model.HotelierBooking
import com.example.frontend.model.UpdateBookingStatusRequest
import retrofit2.Response
import retrofit2.http.*

interface BookingApi {

    @POST("bookings")
    suspend fun createBooking(
        @Body request: CreateBookingRequest
    ): Response<BookingResponse>

    @GET("bookings/me")
    suspend fun getClientBookings(): Response<List<BookingWithDetails>>

    @GET("bookings/hotelier")
    suspend fun getHotelierBookings(): Response<List<HotelierBooking>>

    @PATCH("bookings/{id}/status")
    suspend fun updateBookingStatus(
        @Path("id") id: String,
        @Body request: UpdateBookingStatusRequest
    ): Response<BookingResponse> // Returns the updated booking (wrapped in object)
}