package com.example.frontend.repository

import com.example.frontend.api.BookingApi
import com.example.frontend.database.dao.BookingDao
import com.example.frontend.database.entities.BookingEntity
import com.example.frontend.model.BookingWithDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BookingRepository(
    private val api: BookingApi,
    private val bookingDao: BookingDao
) {
    fun getBookings(): Flow<List<BookingWithDetails>> {
        return bookingDao.getAllBookings().map { entities ->
            entities.map { it.toBookingWithDetails() }
        }
    }

    suspend fun refreshClientBookings() {
        val response = api.getClientBookings()
        if (response.isSuccessful && response.body() != null) {
            val bookings = response.body()!!
            bookingDao.insertBookings(bookings.map { BookingEntity.fromBookingWithDetails(it) })
        } else {
            throw Exception("Failed to fetch bookings: ${response.code()}")
        }
    }
}
