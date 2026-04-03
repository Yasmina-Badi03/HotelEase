package com.example.frontend.repository

import com.example.frontend.api.RetrofitClient

class HotelierRepository {

    private val api = RetrofitClient.adminApi

    suspend fun getHoteliers() = api.getHoteliers()

    suspend fun addHotelier(data: Map<String, String>) = api.addHotelier(data)

    suspend fun updateHotelier(id: String, data: Map<String, String>) =
        api.updateHotelier(id, data)

    suspend fun deleteHotelier(id: String) = api.deleteHotelier(id)
}
