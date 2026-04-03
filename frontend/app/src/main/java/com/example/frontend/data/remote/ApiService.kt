package com.example.frontend.data.remote

import com.example.frontend.api.HotelApi
import com.example.frontend.api.RetrofitClient

object ApiService {
    val hotelApi: HotelApi = RetrofitClient.instance.create(HotelApi::class.java)
}