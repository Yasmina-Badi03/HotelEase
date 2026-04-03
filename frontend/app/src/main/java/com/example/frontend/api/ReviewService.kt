package com.example.frontend.api

import com.example.frontend.model.CreateReviewRequest
import com.example.frontend.model.Review
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ReviewService {
    @POST("reviews")
    suspend fun createReview(@Body request: CreateReviewRequest): Response<Review>

    @GET("reviews/{hotelId}")
    suspend fun getHotelReviews(@Path("hotelId") hotelId: String): Response<List<Review>>
}
