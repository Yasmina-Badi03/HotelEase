package com.example.frontend.repository

import com.example.frontend.api.HotelApi
import com.example.frontend.database.dao.HotelDao
import com.example.frontend.database.entities.HotelEntity
import com.example.frontend.model.Hotel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

class HotelRepository(
    private val api: HotelApi,
    private val hotelDao: HotelDao
) {
    // Single Source of Truth: UI observe Room
    fun getHotels(): Flow<List<Hotel>> {
        return hotelDao.getAllHotels().map { entities ->
            entities.map { it.toHotel() }
        }
    }

    suspend fun refreshHotels() {
        try {
            val hotels = api.getHotels()
            hotelDao.insertHotels(hotels.map { HotelEntity.fromHotel(it) })
        } catch (e: Exception) {
            // Handle error (maybe log it or propagate)
            throw e
        }
    }
}
