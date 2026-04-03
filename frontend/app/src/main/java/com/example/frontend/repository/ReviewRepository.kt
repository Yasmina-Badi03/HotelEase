package com.example.frontend.repository

import android.content.Context
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.CreateReviewRequest
import com.example.frontend.model.Review

class ReviewRepository(context: Context) {
    private val api = RetrofitClient.getReviewService(context)

    suspend fun createReview(hotelId: String, rating: Int, comment: String): Result<Review> {
        return try {
            val response = api.createReview(CreateReviewRequest(hotelId, rating, comment))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Erreur: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHotelReviews(hotelId: String): Result<List<Review>> {
        return try {
            val response = api.getHotelReviews(hotelId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Erreur: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
